package dev.silvan.silvanplus.pet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Marks a mob as tamed by a player. */
public record PetData(UUID owner, boolean staying) {
	public static final Codec<PetData> CODEC = RecordCodecBuilder.create(
		i -> i.group(UUIDUtil.CODEC.fieldOf("owner").forGetter(PetData::owner), Codec.BOOL.optionalFieldOf("staying", false).forGetter(PetData::staying))
			.apply(i, PetData::new)
	);
	public static final StreamCodec<ByteBuf, PetData> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC, PetData::owner, ByteBufCodecs.BOOL, PetData::staying, PetData::new
	);
}
