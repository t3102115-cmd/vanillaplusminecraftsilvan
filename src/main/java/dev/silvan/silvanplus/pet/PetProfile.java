package dev.silvan.silvanplus.pet;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** How one kind of mob is tamed and what it is good for. */
public final class PetProfile {
	enum Combat {
		/** Never fights. */
		NONE,
		/** Has its own way of attacking (bow, fireballs, fangs...), it only needs a target. */
		OWN,
		/** Runs up and hits, driven by {@link PetController}. */
		MELEE
	}

	enum Travel {
		/** Walks, swims or flies with its normal navigation. */
		PATH,
		FLY,
		HOP,
		/** Cannot follow on its own, only teleports. */
		TELEPORT
	}

	final List<Item> treats;
	final List<Ability> abilities = new ArrayList<>();
	float tameChance = 1.0F / 3.0F;
	Combat combat = Combat.NONE;
	float damage;
	Travel travel = Travel.PATH;
	double speed = 1.25;
	/** Vanilla idle behaviour would harm the owner or make the mob vanish, so it is replaced completely. */
	boolean ownMind = true;
	/** Will also attack creepers. */
	boolean fearless;

	PetProfile(final Item... treats) {
		this.treats = List.of(treats);
	}

	PetProfile chance(final float chance) {
		this.tameChance = chance;
		return this;
	}

	PetProfile melee(final float damage) {
		this.combat = Combat.MELEE;
		this.damage = damage;
		return this;
	}

	PetProfile ownAttack() {
		this.combat = Combat.OWN;
		return this;
	}

	PetProfile travel(final Travel travel) {
		this.travel = travel;
		return this;
	}

	PetProfile speed(final double speed) {
		this.speed = speed;
		return this;
	}

	PetProfile controlled() {
		this.ownMind = false;
		return this;
	}

	PetProfile fearless() {
		this.fearless = true;
		return this;
	}

	PetProfile with(final Ability... abilities) {
		this.abilities.addAll(List.of(abilities));
		return this;
	}

	public boolean isTreat(final ItemStack stack) {
		return this.treats.stream().anyMatch(stack::is);
	}

	public List<Item> treats() {
		return this.treats;
	}

	public List<Ability> abilities() {
		return this.abilities;
	}
}
