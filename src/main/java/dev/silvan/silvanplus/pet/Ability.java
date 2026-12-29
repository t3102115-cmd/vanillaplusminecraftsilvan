package dev.silvan.silvanplus.pet;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/** Something a tamed mob does for its owner. Stateless; cooldowns are derived from the pet's age. */
public abstract class Ability {
	private final String key;
	/** Ticks between two calls of {@link #tick} or {@link #fight}. */
	final int period;

	protected Ability(final String key, final int period) {
		this.key = "ability.silvanplus." + key;
		this.period = period;
	}

	public Component description() {
		return Component.translatable(this.key);
	}

	/** @param owner null while the owner is offline or too far away */
	protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
	}

	/** Called while the pet has a target it can see. */
	protected void fight(final ServerLevel level, final Mob pet, final LivingEntity target) {
	}

	/** Called after the pet dealt damage. */
	protected void hit(final ServerLevel level, final Mob pet, final LivingEntity target) {
	}
}
