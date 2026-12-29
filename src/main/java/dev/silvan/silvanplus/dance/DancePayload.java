package dev.silvan.silvanplus.dance;

import dev.silvan.silvanplus.SilvanPlus;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: start a dance, or stop if none is given. */
public record DancePayload(Optional<Dance> dance, DanceManager.Who who) implements CustomPacketPayload {
	public static final Type<DancePayload> TYPE = new Type<>(SilvanPlus.id("dance"));
	public static final StreamCodec<ByteBuf, DancePayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.optional(Dance.STREAM_CODEC), DancePayload::dance,
		ByteBufCodecs.VAR_INT.map(i -> DanceManager.Who.values()[Math.floorMod(i, DanceManager.Who.values().length)], Enum::ordinal), DancePayload::who,
		DancePayload::new
	);

	@Override
	public Type<DancePayload> type() {
		return TYPE;
	}
}
