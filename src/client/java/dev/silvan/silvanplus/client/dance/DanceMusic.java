package dev.silvan.silvanplus.client.dance;

import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.dance.Dance;
import dev.silvan.silvanplus.dance.DanceState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Plays the tune of the closest dancer. One tune at a time, so a whole pack of pets does not turn into noise. */
public final class DanceMusic {
	private static final double HEARING_RANGE = 24.0;
	private static @Nullable Tune playing;

	private DanceMusic() {
	}

	/** Whether a tune can actually be heard right now. */
	public static boolean isPlaying(final Minecraft client) {
		return playing != null && client.getSoundManager().isActive(playing);
	}

	public static void tick(final Minecraft client) {
		ClientLevel level = client.level;
		if (level == null || client.player == null) {
			playing = null;
			return;
		}

		LivingEntity closest = null;
		double best = HEARING_RANGE * HEARING_RANGE;
		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof LivingEntity living && living.getAttached(ModAttachments.DANCE) instanceof DanceState state && living.isAlive()) {
				double distance = living.distanceToSqr(client.player);
				if (distance < best) {
					best = distance;
					closest = living;
				}

				if (!client.isPaused() && distance < 32.0 * 32.0 && Math.floorMod(level.getGameTime() - state.start(), state.dance().ticksPerBeat * 2) == 0) {
					double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
					double radius = living.getBbWidth() * 0.7;
					level.addParticle(
						ParticleTypes.NOTE,
						living.getX() + Math.cos(angle) * radius,
						living.getY() + living.getBbHeight() * 1.05,
						living.getZ() + Math.sin(angle) * radius,
						level.getRandom().nextInt(25) / 24.0,
						0.0,
						0.0
					);
				}
			}
		}

		DanceState state = closest == null ? null : closest.getAttached(ModAttachments.DANCE);
		if (playing != null && (state == null || playing.dance != state.dance() || playing.start != state.start())) {
			playing.fadeOut();
			playing = null;
		}

		if (state == null) {
			return;
		}

		if (playing == null) {
			// Whoever walks in later joins on the next bar line, so the music still fits the steps.
			long elapsed = level.getGameTime() - state.start();
			if (elapsed < 4 || elapsed % (state.dance().ticksPerBeat * Dance.BEATS_PER_BAR) == 0) {
				client.getMusicManager().stopPlaying();
				playing = new Tune(state.dance(), state.start(), closest);
				client.getSoundManager().play(playing);
			}
		} else {
			playing.dancer = closest;
		}
	}

	private static final class Tune extends AbstractTickableSoundInstance {
		private final Dance dance;
		private final long start;
		private LivingEntity dancer;
		private boolean fading;

		private Tune(final Dance dance, final long start, final LivingEntity dancer) {
			super(dance.music, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
			this.dance = dance;
			this.start = start;
			this.dancer = dancer;
			this.looping = true;
			this.volume = 0.8F;
			this.follow();
		}

		private void fadeOut() {
			this.fading = true;
		}

		private void follow() {
			this.x = this.dancer.getX();
			this.y = this.dancer.getEyeY();
			this.z = this.dancer.getZ();
		}

		@Override
		public void tick() {
			if (this.fading || Minecraft.getInstance().level != this.dancer.level()) {
				this.volume -= 0.16F;
				if (this.volume <= 0.0F) {
					this.stop();
				}
			} else {
				this.follow();
			}
		}
	}
}
