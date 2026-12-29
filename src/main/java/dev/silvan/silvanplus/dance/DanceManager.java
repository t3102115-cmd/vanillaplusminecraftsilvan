package dev.silvan.silvanplus.dance;

import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.pet.Pets;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Input;
import org.jspecify.annotations.Nullable;

/** Starts and stops dances on the server. */
public final class DanceManager {
	public enum Who {
		ME, PETS, EVERYONE
	}

	public static final double PET_RANGE = 16.0;
	/** How long pets dance when their owner is only watching. */
	private static final int SOLO_PET_TICKS = 45 * 20;

	/** Now and then a pet just feels like it: 1% every second, so about every 100 seconds. */
	public static final float SPONTANEOUS_CHANCE = 0.01F;
	/** Only changed by tests, which cannot use surprises. */
	public static float spontaneousChance = SPONTANEOUS_CHANCE;
	private static final int SPONTANEOUS_TICKS = 12 * 20;

	private DanceManager() {
	}

	public static @Nullable DanceState get(final LivingEntity entity) {
		return entity.getAttached(ModAttachments.DANCE);
	}

	public static void stop(final LivingEntity entity) {
		if (entity.hasAttached(ModAttachments.DANCE)) {
			entity.removeAttached(ModAttachments.DANCE);
		}
	}

	/** @return how many dancers started */
	public static int start(final ServerPlayer player, final Dance dance, final Who who) {
		long now = player.level().getGameTime();
		int dancers = 0;
		if (who != Who.PETS && canDance(player, dance)) {
			player.setAttached(ModAttachments.DANCE, new DanceState(dance, now, DanceState.UNTIL_STOPPED));
			dancers++;
		}

		if (who != Who.ME) {
			// Pets that dance with their owner stop with them, see tickPet.
			long end = dancers > 0 ? DanceState.UNTIL_STOPPED : now + SOLO_PET_TICKS;
			for (Mob pet : petsNear(player)) {
				pet.setAttached(ModAttachments.DANCE, new DanceState(dance, now, end));
				dancers++;
			}
		}

		return dancers;
	}

	public static void stopAll(final ServerPlayer player) {
		stop(player);
		petsNear(player).forEach(DanceManager::stop);
	}

	/** Called once a second for every pet that has nothing better to do. */
	public static void maybeDance(final ServerLevel level, final Mob pet) {
		if (pet.getRandom().nextFloat() < spontaneousChance && !pet.isPassenger() && !pet.isVehicle() && !pet.isSleeping() && pet.getTarget() == null && !(Pets.ownerOf(pet) instanceof LivingEntity owner && isFighting(owner))) {
			Dance[] all = Dance.values();
			long now = level.getGameTime();
			pet.setAttached(ModAttachments.DANCE, new DanceState(all[pet.getRandom().nextInt(all.length)], now, now + SPONTANEOUS_TICKS));
		}
	}

	private static List<Mob> petsNear(final ServerPlayer player) {
		return player.level().getEntitiesOfClass(
			Mob.class, player.getBoundingBox().inflate(PET_RANGE), mob -> mob.isAlive() && !mob.isPassenger() && !mob.isVehicle() && Pets.isOwnedBy(mob, player)
		);
	}

	private static boolean canDance(final ServerPlayer player, final Dance dance) {
		return player.isAlive()
			&& !player.isSpectator()
			&& !player.isPassenger()
			&& !player.isSleeping()
			&& !player.isFallFlying()
			&& !player.isSwimming()
			&& !player.getAbilities().flying
			&& !wantsToMove(player.getLastClientInput(), dance);
	}

	private static boolean wantsToMove(final Input input, final Dance dance) {
		boolean walking = input.forward() || input.backward() || input.left() || input.right();
		return input.jump() || input.shift() || walking && !dance.canTravel;
	}

	public static void tickPlayers(final MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			DanceState state = get(player);
			if (state != null && !canDance(player, state.dance())) {
				stop(player);
			}
		}
	}

	private static boolean isFighting(final LivingEntity entity) {
		return entity.getLastHurtByMob() != null && entity.tickCount - entity.getLastHurtByMobTimestamp() < 60;
	}

	/** @return true while the mob is dancing and should do nothing else */
	public static boolean tickPet(final ServerLevel level, final Mob mob) {
		DanceState state = get(mob);
		if (state == null) {
			return false;
		}

		boolean withOwner = state.end() == DanceState.UNTIL_STOPPED;
		boolean over = !withOwner && level.getGameTime() >= state.end();
		if (Pets.ownerOf(mob) instanceof LivingEntity owner) {
			if (withOwner) {
				DanceState leading = get(owner);
				over = leading == null || leading.start() != state.start();
			} else {
				// Duty calls: the owner is leaving or in a fight.
				over |= Pets.wantsToFollow(mob) && !mob.closerThan(owner, PET_RANGE) || isFighting(owner);
			}
		}

		if (over || mob.isPassenger() || mob.isVehicle()) {
			stop(mob);
			return false;
		}

		return true;
	}
}
