package dev.silvan.silvanplus.dance;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What an entity is currently dancing, synced to everyone who can see it.
 *
 * @param start game time of beat zero
 * @param end   game time at which it stops by itself, or {@link #UNTIL_STOPPED}
 */
public record DanceState(Dance dance, long start, long end) {
	public static final long UNTIL_STOPPED = -1L;

	public static final StreamCodec<ByteBuf, DanceState> STREAM_CODEC = StreamCodec.composite(
		Dance.STREAM_CODEC, DanceState::dance,
		ByteBufCodecs.VAR_LONG, DanceState::start,
		ByteBufCodecs.VAR_LONG, DanceState::end,
		DanceState::new
	);

	public float beat(final long gameTime, final float partialTick) {
		return (gameTime - this.start + partialTick) / this.dance.ticksPerBeat;
	}
}
