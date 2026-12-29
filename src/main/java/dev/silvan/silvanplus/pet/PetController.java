package dev.silvan.silvanplus.pet;

import dev.silvan.silvanplus.dance.DanceManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Sits in front of the vanilla AI of a tamed mob: follows, stays and fights for the owner, and hands control
 * back whenever there is nothing to do. Works the same for goal based and brain based mobs.
 */
public final class PetController {
	private static final double FOLLOW_START = 7.0;
	private static final double FOLLOW_STOP = 3.5;
	private static final double TELEPORT_DISTANCE = 20.0;
	private static final double ABILITY_RANGE = 16.0;
	private static final double MAX_FIGHT_DISTANCE = 20.0;
	/** An attack on or by the owner is remembered this long. */
	private static final int GRUDGE_TICKS = 100;

	private final Mob mob;
	private @Nullable LivingEntity target;
	private boolean following;
	private boolean settled;
	private int repath;
	private int attackCooldown;
	private int stuckTicks;

	public PetController(final Mob mob) {
		this.mob = mob;
	}

	public @Nullable LivingEntity target() {
		return this.target;
	}

	/** @return true if vanilla AI must not run this tick */
	public boolean tick(final ServerLevel level) {
		Mob mob = this.mob;
		if (DanceManager.tickPet(level, mob)) {
			this.hold();
			return true;
		}

		int age = mob.tickCount + mob.getId();
		if (age % 5 != 0 && Pets.data(mob) == null || !Pets.isPet(mob)) {
			return false;
		}

		LivingEntity owner = Pets.ownerOf(mob);
		if (age % 20 == 0) {
			Pets.strengthen(mob);
			DanceManager.maybeDance(level, mob);
		}

		PetProfile profile = PetProfiles.of(mob);
		LivingEntity near = owner != null && owner.isAlive() && !owner.isSpectator() && mob.closerThan(owner, ABILITY_RANGE) ? owner : null;
		for (Ability ability : profile.abilities) {
			if (age % ability.period == 0) {
				ability.tick(level, mob, near);
			}
		}

		PetData data = Pets.data(mob);
		if (data == null) {
			return false;
		}

		if (!this.settled) {
			// Wild foxes, ocelots and rabbits run from players, pets must not.
			this.settled = true;
			mob.getGoalSelector().removeAllGoals(goal -> goal instanceof AvoidEntityGoal<?>);
		}

		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}

		if (mob.isPassenger() || mob.isVehicle() || mob.isLeashed()) {
			this.setTarget(null);
			return !profile.ownMind;
		}

		if (data.staying()) {
			this.setTarget(null);
			this.hold();
			return true;
		}

		if (owner == null || owner.isSpectator()) {
			this.setTarget(null);
			return !profile.ownMind;
		}

		if (profile.combat != PetProfile.Combat.NONE && age % 5 == 0) {
			this.setTarget(this.chooseTarget(level, owner, profile));
		}

		if (this.target != null) {
			this.following = false;
			return this.fight(level, profile, this.target, age);
		}

		return this.follow(level, profile, owner) || !profile.ownMind && this.idle(owner, profile);
	}

	// --- fighting ---------------------------------------------------------------------------------------------

	private void setTarget(final @Nullable LivingEntity next) {
		if (this.target != next) {
			this.target = next;
			// Also resets whatever the vanilla goals were aiming at.
			this.mob.setTarget(next);
			this.mob.setAggressive(next != null);
		}
	}

	private @Nullable LivingEntity chooseTarget(final ServerLevel level, final LivingEntity owner, final PetProfile profile) {
		if (this.target != null && this.mayFight(owner, this.target, profile)) {
			return this.target;
		}

		if (owner.tickCount - owner.getLastHurtByMobTimestamp() < GRUDGE_TICKS && this.mayFight(owner, owner.getLastHurtByMob(), profile)) {
			return owner.getLastHurtByMob();
		}

		if (owner.tickCount - owner.getLastHurtMobTimestamp() < GRUDGE_TICKS && this.mayFight(owner, owner.getLastHurtMob(), profile)) {
			return owner.getLastHurtMob();
		}

		if (this.mayFight(owner, this.mob.getLastHurtByMob(), profile)) {
			return this.mob.getLastHurtByMob();
		}

		// Watch out for anything that is about to attack the owner.
		return level.getNearestEntity(
			level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(12.0), m -> m.getTarget() == owner && this.mayFight(owner, m, profile)),
			TargetingConditions.forNonCombat(),
			this.mob,
			this.mob.getX(),
			this.mob.getY(),
			this.mob.getZ()
		);
	}

	private boolean mayFight(final LivingEntity owner, final @Nullable LivingEntity foe, final PetProfile profile) {
		if (foe == null || !foe.isAlive() || foe == owner || foe == this.mob || foe instanceof ArmorStand || foe.level() != this.mob.level()) {
			return false;
		}

		if (!foe.canBeSeenAsEnemy() || !foe.closerThan(owner, MAX_FIGHT_DISTANCE) || foe instanceof Creeper && !profile.fearless) {
			return false;
		}

		if (foe instanceof Player other) {
			return !other.isCreative() && owner instanceof Player player && player.canHarmPlayer(other);
		}

		return !owner.getUUID().equals(Pets.ownerId(foe));
	}

	private boolean fight(final ServerLevel level, final PetProfile profile, final LivingEntity foe, final int age) {
		Mob mob = this.mob;
		for (Ability ability : profile.abilities) {
			if (age % ability.period == 0) {
				ability.fight(level, mob, foe);
			}
		}

		if (profile.combat == PetProfile.Combat.OWN) {
			if (mob.getTarget() != foe) {
				mob.setTarget(foe);
			}

			return false;
		}

		mob.getLookControl().setLookAt(foe, 30.0F, 30.0F);
		boolean inReach = mob.getBoundingBox().inflate(1.0, 0.6, 1.0).intersects(foe.getBoundingBox());
		if (!inReach) {
			this.moveTowards(profile, foe.position(), profile.speed, foe.getBbHeight() * 0.5);
		} else if (this.attackCooldown == 0) {
			this.attackCooldown = 20;
			mob.swingForAttack(InteractionHand.MAIN_HAND);
			if (foe.hurtServer(level, level.damageSources().mobAttack(mob), profile.damage)) {
				foe.knockback(0.4, mob.getX() - foe.getX(), mob.getZ() - foe.getZ(), level.damageSources().mobAttack(mob), profile.damage);
			}
		}

		return true;
	}

	// --- moving -----------------------------------------------------------------------------------------------

	private boolean follow(final ServerLevel level, final PetProfile profile, final LivingEntity owner) {
		Mob mob = this.mob;
		double distance = mob.distanceTo(owner);
		if (distance > TELEPORT_DISTANCE || this.stuckTicks > 60 && distance > FOLLOW_START) {
			this.stuckTicks = 0;
			this.teleportTo(level, owner, profile);
			return true;
		}

		if (!this.following && distance > FOLLOW_START) {
			this.following = true;
		} else if (this.following && distance < FOLLOW_STOP) {
			this.following = false;
			this.stuckTicks = 0;
			mob.getNavigation().stop();
		}

		if (!this.following) {
			return false;
		}

		mob.getLookControl().setLookAt(owner, 10.0F, mob.getMaxHeadXRot());
		this.moveTowards(profile, owner.position(), profile.speed, 1.5);
		this.stuckTicks = mob.getDeltaMovement().horizontalDistanceSqr() < 0.0004 ? this.stuckTicks + 1 : Math.max(0, this.stuckTicks - 2);
		return true;
	}

	private void moveTowards(final PetProfile profile, final Vec3 goal, final double speed, final double hover) {
		Mob mob = this.mob;
		switch (profile.travel) {
			case PATH -> {
				if (--this.repath <= 0) {
					this.repath = 8 + mob.getRandom().nextInt(5);
					mob.getNavigation().moveTo(goal.x, goal.y, goal.z, speed);
				}
			}
			case FLY -> {
				Vec3 delta = goal.add(0.0, hover, 0.0).subtract(mob.position());
				double length = delta.length();
				if (length > 0.3) {
					Vec3 wanted = delta.scale(Math.min(0.42, length * 0.1) / length);
					mob.setDeltaMovement(mob.getDeltaMovement().lerp(wanted, 0.15));
					this.face(delta);
				}
			}
			case HOP -> {
				Vec3 delta = goal.subtract(mob.position()).multiply(1.0, 0.0, 1.0);
				this.face(delta);
				if (mob.onGround() && --this.repath <= 0 && delta.lengthSqr() > 0.01) {
					this.repath = 6;
					Vec3 push = delta.normalize().scale(0.45);
					mob.setDeltaMovement(push.x, 0.45, push.z);
				}
			}
			case TELEPORT -> {
			}
		}
	}

	private void face(final Vec3 delta) {
		float yaw = (float)(Mth.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG) - 90.0F;
		this.mob.setYRot(Mth.rotLerp(0.3F, this.mob.getYRot(), yaw));
		this.mob.yBodyRot = this.mob.getYRot();
		this.mob.setYHeadRot(this.mob.getYRot());
	}

	private boolean idle(final LivingEntity owner, final PetProfile profile) {
		Mob mob = this.mob;
		if (profile.travel == PetProfile.Travel.FLY) {
			// Drift around the owner's head.
			double angle = mob.tickCount * 0.05 + mob.getId();
			this.moveTowards(profile, owner.position().add(Math.cos(angle) * 3.0, 2.0, Math.sin(angle) * 3.0), 1.0, 0.0);
		} else if (mob.getNavigation().isDone() && mob.getRandom().nextInt(120) == 0) {
			Vec3 near = mob.position().add(mob.getRandom().nextInt(9) - 4, 0.0, mob.getRandom().nextInt(9) - 4);
			mob.getNavigation().moveTo(near.x, near.y, near.z, 0.8);
		} else if (mob.getRandom().nextInt(4) == 0) {
			mob.getLookControl().setLookAt(owner, 10.0F, mob.getMaxHeadXRot());
		}

		return true;
	}

	/** Stop right here, but keep breathing. */
	private void hold() {
		Mob mob = this.mob;
		mob.getNavigation().stop();
		mob.setZza(0.0F);
		mob.setXxa(0.0F);
		mob.setSpeed(0.0F);
		mob.setJumping(false);
		if (mob.isNoGravity() || PetProfiles.of(mob).travel == PetProfile.Travel.FLY) {
			mob.setDeltaMovement(mob.getDeltaMovement().scale(0.6));
		}
	}

	private void teleportTo(final ServerLevel level, final LivingEntity owner, final PetProfile profile) {
		Mob mob = this.mob;
		boolean aquatic = mob instanceof WaterAnimal || mob instanceof Guardian;
		boolean flying = profile.travel == PetProfile.Travel.FLY;
		if (!owner.onGround() && !flying && !owner.isInWater()) {
			return;
		}

		for (int attempt = 0; attempt < 12; attempt++) {
			BlockPos pos = owner.blockPosition().offset(mob.getRandom().nextInt(7) - 3, mob.getRandom().nextInt(3) - 1, mob.getRandom().nextInt(7) - 3);
			boolean fits = aquatic ? level.getFluidState(pos).is(FluidTags.WATER) : flying || WalkNodeEvaluator.getPathTypeStatic(mob, pos) == PathType.WALKABLE;
			if (fits && level.noCollision(mob, mob.getBoundingBox().move(Vec3.atBottomCenterOf(pos).subtract(mob.position())))) {
				mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, mob.getYRot(), mob.getXRot());
				mob.getNavigation().stop();
				mob.setDeltaMovement(Vec3.ZERO);
				return;
			}
		}
	}

	/** Runs the parts of the vanilla AI step that carry out what was decided here. */
	public boolean drivesMoveControl() {
		return switch (PetProfiles.of(this.mob).travel) {
			case PATH, TELEPORT -> true;
			case FLY, HOP -> false;
		};
	}

	/** Used in place of a FloatGoal while vanilla goals are paused. */
	public boolean shouldSwimUp() {
		Mob mob = this.mob;
		return !(mob instanceof WaterAnimal) && !mob.canBreatheUnderwater() && (mob.isInWater() && mob.getFluidHeight(FluidTags.WATER) > mob.getFluidJumpThreshold() || mob.isInLava());
	}

	/** Lets melee and ranged damage trigger the on-hit abilities. */
	public static void afterHit(final Mob pet, final LivingEntity victim) {
		if (pet.level() instanceof ServerLevel level && Pets.isPet(pet)) {
			for (Ability ability : PetProfiles.of(pet).abilities) {
				ability.hit(level, pet, victim);
			}
		}
	}
}
