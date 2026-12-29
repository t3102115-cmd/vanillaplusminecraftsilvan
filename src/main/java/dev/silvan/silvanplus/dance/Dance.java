package dev.silvan.silvanplus.dance;

import com.mojang.serialization.Codec;
import dev.silvan.silvanplus.SilvanPlus;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

/**
 * Every dance. {@code ticksPerBeat} is a whole number of game ticks so the animation, which runs on
 * game time, stays locked to the music. tools/make_music.py must use the same values.
 */
public enum Dance implements StringRepresentable {
	GRIDDY("griddy", 8, true),
	FLOSS("floss", 9, false),
	CITRUS_SHUFFLE("citrus_shuffle", 9, false),
	LOSER_KICK("loser_kick", 8, false),
	CLASSIC_GROOVE("classic_groove", 11, false),
	ROBOT("robot", 10, false),
	FRESH_SWING("fresh_swing", 11, false),
	HYPE_HOP("hype_hop", 8, false),
	PONY_RIDE("pony_ride", 9, false),
	AIR_GUITAR("air_guitar", 8, false),
	BREAK_SPIN("break_spin", 10, false),
	DISCO_POINT("disco_point", 10, false),
	MOONWALK("moonwalk", 10, true),
	MACARENA("macarena", 12, false),
	CHICKEN_DANCE("chicken_dance", 10, false),
	COSSACK_KICK("cossack_kick", 8, false),
	SPRINKLER("sprinkler", 11, false),
	WORM("worm", 10, false),
	RUNNING_MAN("running_man", 9, true),
	SHUFFLE("shuffle", 8, true),
	BUNNY_HIPS("bunny_hips", 7, false),
	ZOMBIE_SHUFFLE("zombie_shuffle", 10, true),
	CAN_CAN("can_can", 8, false),
	DAB("dab", 9, false),
	SIX_SEVEN("67", 10, false),
	SIGMA("sigma", 9, false),
	MEWING("mewing", 12, false),
	AURA_FARM("aura_farm", 11, false),
	JACKPOT("jackpot", 8, false),
	BALLERINA("ballerina", 10, false),
	PAW_POP("paw_pop", 10, false),
	WIGGLE_BUTT("wiggle_butt", 9, false),
	ZOOMIES("zoomies", 7, false);

	public static final Codec<Dance> CODEC = StringRepresentable.fromEnum(Dance::values);
	public static final StreamCodec<ByteBuf, Dance> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Dance::byIndex, Dance::ordinal);

	/** Music loops after this many beats, so a late listener can join on a bar line. */
	public static final int BEATS_PER_BAR = 4;

	private final String id;
	public final int ticksPerBeat;
	/** The dancer may keep walking while performing this dance. */
	public final boolean canTravel;
	public final SoundEvent music;

	Dance(final String id, final int ticksPerBeat, final boolean canTravel) {
		this.id = id;
		this.ticksPerBeat = ticksPerBeat;
		this.canTravel = canTravel;
		this.music = SoundEvent.createVariableRangeEvent(SilvanPlus.id("dance." + id));
	}

	private static Dance byIndex(final int index) {
		Dance[] all = values();
		return all[Math.floorMod(index, all.length)];
	}

	public static @Nullable Dance byName(final String name) {
		for (Dance dance : values()) {
			if (dance.id.equals(name)) {
				return dance;
			}
		}

		return null;
	}

	public Component title() {
		return Component.translatable("dance.silvanplus." + this.id);
	}

	@Override
	public String getSerializedName() {
		return this.id;
	}

	public static void registerSounds() {
		for (Dance dance : values()) {
			Identifier key = dance.music.location();
			Registry.register(BuiltInRegistries.SOUND_EVENT, key, dance.music);
		}
	}
}
