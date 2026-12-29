package dev.silvan.silvanplus.pet;

import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.SilvanPlus;
import dev.silvan.silvanplus.mixin.GhastAccessor;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Who owns what, and the taming itself. Covers both our own pets and those vanilla can tame. */
public final class Pets {
	private static final Identifier HEALTH_BONUS = SilvanPlus.id("pet_health");
	public static final double HEALTH_BONUS_AMOUNT = 0.5;

	private Pets() {
	}

	/** Vanilla has its own way to tame these; we leave it alone and only add the extras. */
	private static boolean isVanillaTameable(final Mob mob) {
		return mob instanceof TamableAnimal
			|| mob instanceof AbstractHorse && !(mob instanceof Camel) && !(mob instanceof SkeletonHorse) && !(mob instanceof ZombieHorse);
	}

	public static boolean canBeTamed(final Mob mob) {
		return !isVanillaTameable(mob) && !(mob instanceof EnderDragon) && !(mob instanceof WitherBoss) && !(mob instanceof AbstractVillager);
	}

	public static @Nullable PetData data(final Entity mob) {
		return mob.getAttached(ModAttachments.PET);
	}

	public static @Nullable UUID ownerId(final Entity entity) {
		PetData data = data(entity);
		if (data != null) {
			return data.owner();
		}

		if (entity instanceof OwnableEntity ownable && !(entity instanceof AbstractHorse horse && !horse.isTamed())) {
			EntityReference<LivingEntity> reference = ownable.getOwnerReference();
			return reference == null ? null : reference.getUUID();
		}

		return null;
	}

	public static boolean isPet(final Entity entity) {
		return ownerId(entity) != null;
	}

	public static boolean isOwnedBy(final Entity entity, final Player player) {
		return player.getUUID().equals(ownerId(entity));
	}

	/** The owner, if they are online and in the same dimension. */
	public static @Nullable LivingEntity ownerOf(final Mob mob) {
		UUID id = ownerId(mob);
		return id == null ? null : mob.level().getPlayerByUUID(id);
	}

	/** Not told to stay or sit. */
	public static boolean wantsToFollow(final Mob mob) {
		PetData data = data(mob);
		return data != null ? !data.staying() : mob instanceof TamableAnimal animal && !animal.isOrderedToSit();
	}

	/** Pets only ever attack what their owner's fight justifies, no matter what the vanilla AI fancies. */
	public static boolean forbidsAttack(final Mob mob, final LivingEntity target) {
		UUID owner = ownerId(mob);
		if (owner != null && (owner.equals(target.getUUID()) || owner.equals(ownerId(target)))) {
			return true;
		}

		if (data(mob) != null) {
			return ((PetHolder)mob).silvanplus$pet().target() != target;
		}

		// Village and snow golems would otherwise hunt down tamed monsters.
		return owner == null && mob instanceof AbstractGolem && data(target) != null;
	}

	/** Stops arrows, fireballs and the like from hurting the family. */
	public static boolean allowDamage(final LivingEntity victim, final DamageSource source) {
		Entity attacker = source.getEntity();
		if (!(attacker instanceof Mob) || attacker == victim) {
			return true;
		}

		UUID owner = ownerId(attacker);
		return owner == null || !owner.equals(victim.getUUID()) && !owner.equals(ownerId(victim));
	}

	public static void tame(final ServerLevel level, final Mob mob, final Player player) {
		mob.setAttached(ModAttachments.PET, new PetData(player.getUUID(), false));
		mob.setPersistenceRequired();
		calm(mob);
		if (mob instanceof Ghast) {
			((GhastAccessor)mob).silvanplus$setExplosionPower(0);
		}

		strengthen(mob);
		level.sendParticles(ParticleTypes.HEART, mob.getX(), mob.getY(0.8), mob.getZ(), 8, mob.getBbWidth() * 0.6, mob.getBbHeight() * 0.3, mob.getBbWidth() * 0.6, 0.02);
		mob.playSound(SoundEvents.PLAYER_LEVELUP, 0.4F, 1.6F);
	}

	static void calm(final Mob mob) {
		mob.setTarget(null);
		mob.setAggressive(false);
		mob.setLastHurtByMob(null);
		mob.getNavigation().stop();
		if (mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
			mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
		}

		if (mob instanceof NeutralMob neutral) {
			neutral.stopBeingAngry();
		}
	}

	/** Gives the 50% health bonus once, also to wolves, cats and horses tamed the vanilla way. */
	static void strengthen(final Mob mob) {
		AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
		if (health != null && !health.hasModifier(HEALTH_BONUS)) {
			health.addPermanentModifier(new AttributeModifier(HEALTH_BONUS, HEALTH_BONUS_AMOUNT, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
			mob.setHealth(mob.getMaxHealth());
		}
	}

	/** Sneak + right click: treats tame and heal, an empty hand gives orders or shows what the mob likes. */
	public static InteractionResult interact(final Player player, final Level level, final InteractionHand hand, final Entity entity) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || player.isSpectator() || !(entity instanceof Mob mob) || !mob.isAlive() || !canBeTamed(mob)) {
			return InteractionResult.PASS;
		}

		ItemStack stack = player.getItemInHand(hand);
		PetProfile profile = PetProfiles.of(mob);
		PetData data = data(mob);
		boolean treat = profile.isTreat(stack);
		if (data != null && !data.owner().equals(player.getUUID()) || !treat && !stack.isEmpty()) {
			return InteractionResult.PASS;
		}

		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}

		if (data == null) {
			if (treat) {
				stack.consume(1, player);
				if (mob.getRandom().nextFloat() < profile.tameChance) {
					tame(serverLevel, mob, player);
					serverPlayer.sendOverlayMessage(Component.translatable("message.silvanplus.tamed", mob.getDisplayName()));
					serverPlayer.sendSystemMessage(describe(mob, profile, "message.silvanplus.abilities"));
				} else {
					serverLevel.sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY(0.8), mob.getZ(), 7, mob.getBbWidth() * 0.5, 0.2, mob.getBbWidth() * 0.5, 0.02);
				}
			} else {
				MutableComponent treats = Component.empty();
				for (Item item : profile.treats()) {
					treats.append(treats.getSiblings().isEmpty() ? "" : ", ").append(new ItemStack(item).getHoverName());
				}

				serverPlayer.sendOverlayMessage(Component.translatable("message.silvanplus.likes", mob.getDisplayName(), treats));
			}
		} else if (treat) {
			if (mob.getHealth() >= mob.getMaxHealth()) {
				return InteractionResult.PASS;
			}

			stack.consume(1, player);
			mob.heal(Math.max(4.0F, mob.getMaxHealth() * 0.2F));
			Abilities.puff(serverLevel, mob, ParticleTypes.HEART, 4);
		} else {
			boolean stay = !data.staying();
			mob.setAttached(ModAttachments.PET, new PetData(data.owner(), stay));
			calm(mob);
			serverPlayer.sendOverlayMessage(Component.translatable(stay ? "message.silvanplus.stay" : "message.silvanplus.follow", mob.getDisplayName()));
		}

		return InteractionResult.SUCCESS;
	}

	private static Component describe(final Mob mob, final PetProfile profile, final String key) {
		MutableComponent list = Component.empty();
		for (Ability ability : profile.abilities()) {
			list.append("\n - ").append(ability.description());
		}

		return Component.translatable(key, mob.getDisplayName(), list);
	}

	public static void onDeath(final LivingEntity entity) {
		if (entity instanceof Mob mob && data(mob) != null && ownerOf(mob) instanceof ServerPlayer owner) {
			owner.sendSystemMessage(mob.getCombatTracker().getDeathMessage());
		}
	}

	/** A tamed zombie that drowns stays tamed as a drowned. */
	public static void onConversion(final Mob from, final Mob to) {
		PetData data = data(from);
		if (data != null && canBeTamed(to)) {
			to.setAttached(ModAttachments.PET, data);
			to.setPersistenceRequired();
			strengthen(to);
		}
	}
}
