package dev.silvan.silvanplus.pet;

import static dev.silvan.silvanplus.pet.Abilities.aura;
import static dev.silvan.silvanplus.pet.Abilities.cleanse;
import static dev.silvan.silvanplus.pet.Abilities.fetch;
import static dev.silvan.silvanplus.pet.Abilities.gift;
import static dev.silvan.silvanplus.pet.Abilities.ignite;
import static dev.silvan.silvanplus.pet.Abilities.natural;
import static dev.silvan.silvanplus.pet.Abilities.nurse;
import static dev.silvan.silvanplus.pet.Abilities.reveal;
import static dev.silvan.silvanplus.pet.Abilities.scare;
import static dev.silvan.silvanplus.pet.Abilities.shockwave;
import static dev.silvan.silvanplus.pet.Abilities.sonicBoom;
import static dev.silvan.silvanplus.pet.Abilities.venom;

import dev.silvan.silvanplus.pet.PetProfile.Travel;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Favourite treats and talents of every tameable mob. Anything not listed gets {@link #FALLBACK}. */
public final class PetProfiles {
	private static final Map<EntityType<?>, PetProfile> ALL = new HashMap<>();
	private static final PetProfile FALLBACK = new PetProfile(Items.GOLDEN_APPLE).melee(4.0F).with(natural("guard"));
	private static final Predicate<Mob> UNDEAD = mob -> mob.is(EntityTypeTags.UNDEAD) && mob instanceof Enemy;

	private PetProfiles() {
	}

	public static PetProfile of(final Mob mob) {
		return ALL.getOrDefault(mob.getType(), FALLBACK);
	}

	private static PetProfile add(final EntityType<?> type, final Item... treats) {
		PetProfile profile = new PetProfile(treats);
		ALL.put(type, profile);
		return profile;
	}

	static {
		Ability guard = natural("guard");
		Ability scareCreepers = scare("scare_creepers", m -> m instanceof Creeper || m instanceof Phantom);

		// Already tameable in vanilla: they keep their own behaviour and only gain the extras.
		add(EntityTypes.WOLF).with(guard, scare("scare_skeletons", m -> m.is(EntityTypeTags.SKELETONS)));
		add(EntityTypes.CAT).with(scareCreepers);
		add(EntityTypes.PARROT).with(reveal("alarm", 16.0));
		add(EntityTypes.HORSE).with(aura("swift", MobEffects.SPEED, 0));
		add(EntityTypes.DONKEY).with(aura("sturdy", MobEffects.HASTE, 0));
		add(EntityTypes.MULE).with(aura("sturdy", MobEffects.HASTE, 0));
		add(EntityTypes.LLAMA).with(natural("spit"), scare("scare_wolves", m -> m.is(EntityTypes.WOLF)));
		add(EntityTypes.TRADER_LLAMA).with(natural("spit"), scare("scare_wolves", m -> m.is(EntityTypes.WOLF)));
		add(EntityTypes.NAUTILUS).with(aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.ZOMBIE_NAUTILUS).with(aura("breath", MobEffects.WATER_BREATHING, 0));

		// Farm
		add(EntityTypes.COW, Items.WHEAT).with(cleanse("cleanse"));
		add(EntityTypes.MOOSHROOM, Items.WHEAT, Items.RED_MUSHROOM).with(cleanse("cleanse"), gift("gift_mushroom", 240, Items.RED_MUSHROOM, Items.BROWN_MUSHROOM));
		add(EntityTypes.PIG, Items.CARROT, Items.POTATO, Items.BEETROOT).with(gift("gift_truffle", 240, Items.BROWN_MUSHROOM, Items.POTATO, Items.CARROT, Items.GOLDEN_CARROT));
		add(EntityTypes.SHEEP, Items.WHEAT).with(gift("gift_wool", 200, Items.WOOL.pick(DyeColor.WHITE)), aura("cozy", MobEffects.RESISTANCE, 0));
		add(EntityTypes.CHICKEN, Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS)
			.with(gift("gift_egg", 150, Items.EGG, Items.FEATHER), aura("feather_fall", MobEffects.SLOW_FALLING, 0));
		add(EntityTypes.RABBIT, Items.CARROT, Items.DANDELION).with(aura("jumpy", MobEffects.JUMP_BOOST, 1));
		add(EntityTypes.GOAT, Items.WHEAT).melee(4.0F).with(guard, shockwave("ram", 80, 4.0F, 2.5, ParticleTypes.EXPLOSION, SoundEvents.GOAT_RAM_IMPACT));
		add(EntityTypes.BEE, Items.DANDELION, Items.POPPY, Items.CORNFLOWER, Items.SUNFLOWER).with(nurse("nurse"), gift("gift_honey", 300, Items.HONEYCOMB));
		add(EntityTypes.SNIFFER, Items.TORCHFLOWER_SEEDS).with(gift("gift_ancient", 300, Items.TORCHFLOWER_SEEDS, Items.PITCHER_POD));

		// Wild
		add(EntityTypes.OCELOT, Items.COD, Items.SALMON).melee(4.0F).with(scareCreepers, guard);
		add(EntityTypes.FOX, Items.SWEET_BERRIES, Items.GLOW_BERRIES).melee(3.0F).with(guard, fetch("fetch"));
		add(EntityTypes.POLAR_BEAR, Items.SALMON, Items.COD).melee(8.0F).with(guard, scare("scare_undead", UNDEAD));
		add(EntityTypes.PANDA, Items.BAMBOO).melee(6.0F).with(guard, aura("cozy", MobEffects.RESISTANCE, 0));
		add(EntityTypes.CAMEL, Items.CACTUS).with(scare("scare_spiders", m -> m instanceof Spider), aura("swift", MobEffects.SPEED, 0));
		add(EntityTypes.CAMEL_HUSK, Items.RABBIT_FOOT, Items.ROTTEN_FLESH).with(aura("swift", MobEffects.SPEED, 0));
		add(EntityTypes.ARMADILLO, Items.SPIDER_EYE).with(scare("scare_spiders", m -> m instanceof Spider), aura("armored", MobEffects.RESISTANCE, 0));
		add(EntityTypes.TURTLE, Items.SEAGRASS).with(aura("armored", MobEffects.RESISTANCE, 1));
		add(EntityTypes.FROG, Items.SLIME_BALL).with(aura("jumpy", MobEffects.JUMP_BOOST, 1), scare("scare_slimes", m -> m.is(EntityTypes.SLIME) || m.is(EntityTypes.MAGMA_CUBE)));
		add(EntityTypes.TADPOLE, Items.SLIME_BALL).with(aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.BAT, Items.MELON_SLICE, Items.APPLE, Items.GLOW_BERRIES).travel(Travel.FLY).with(aura("night_eyes", MobEffects.NIGHT_VISION, 0), reveal("echo", 20.0));
		add(EntityTypes.ALLAY, Items.AMETHYST_SHARD, Items.COOKIE).with(fetch("fetch"), nurse("nurse"));
		add(EntityTypes.HAPPY_GHAST, Items.SNOWBALL).travel(Travel.FLY).with(aura("feather_fall", MobEffects.SLOW_FALLING, 0));
		add(EntityTypes.STRIDER, Items.WARPED_FUNGUS).with(aura("fireproof", MobEffects.FIRE_RESISTANCE, 0));
		add(EntityTypes.SKELETON_HORSE, Items.BONE_MEAL, Items.GOLDEN_CARROT).with(aura("swift", MobEffects.SPEED, 1));
		add(EntityTypes.ZOMBIE_HORSE, Items.ROTTEN_FLESH, Items.RED_MUSHROOM).with(aura("swift", MobEffects.SPEED, 1));

		// Water
		add(EntityTypes.DOLPHIN, Items.COD, Items.SALMON).melee(4.0F).with(guard, aura("dolphin", MobEffects.DOLPHINS_GRACE, 0));
		add(EntityTypes.AXOLOTL, Items.TROPICAL_FISH_BUCKET, Items.TROPICAL_FISH).melee(3.0F).with(guard, nurse("nurse"), scare("scare_drowned", m -> m.is(EntityTypes.DROWNED)));
		add(EntityTypes.SQUID, Items.COD, Items.KELP).travel(Travel.TELEPORT).with(aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.GLOW_SQUID, Items.COD, Items.GLOW_BERRIES).travel(Travel.TELEPORT).with(aura("night_eyes", MobEffects.NIGHT_VISION, 0));
		add(EntityTypes.COD, Items.KELP, Items.SEAGRASS).with(aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.SALMON, Items.KELP, Items.SEAGRASS).with(aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.TROPICAL_FISH, Items.KELP, Items.SEAGRASS).with(aura("lucky", MobEffects.LUCK, 0));
		add(EntityTypes.PUFFERFISH, Items.KELP, Items.SEAGRASS).with(scare("scare_drowned", m -> m.is(EntityTypes.DROWNED)));

		// Golems
		add(EntityTypes.IRON_GOLEM, Items.IRON_INGOT).melee(12.0F).speed(1.1).with(guard, scare("scare_undead", UNDEAD));
		add(EntityTypes.SNOW_GOLEM, Items.SNOWBALL, Items.CARROT).ownAttack().with(natural("snowballs"));
		add(EntityTypes.COPPER_GOLEM, Items.COPPER_INGOT).with(fetch("fetch"));

		// Undead
		add(EntityTypes.ZOMBIE, Items.ROTTEN_FLESH).ownAttack().chance(0.25F).with(guard);
		add(EntityTypes.ZOMBIE_VILLAGER, Items.ROTTEN_FLESH).ownAttack().chance(0.25F).with(guard);
		add(EntityTypes.HUSK, Items.ROTTEN_FLESH).ownAttack().chance(0.25F).with(guard, venom("hunger", MobEffects.HUNGER, 8, 1));
		add(EntityTypes.DROWNED, Items.ROTTEN_FLESH, Items.COD).ownAttack().chance(0.25F).with(guard, aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.FROSTBITE, Items.ROTTEN_FLESH, Items.SNOWBALL).ownAttack().chance(0.25F).with(guard, venom("chill", MobEffects.SLOWNESS, 5, 1));
		add(EntityTypes.ZOMBIFIED_PIGLIN, Items.GOLD_NUGGET, Items.ROTTEN_FLESH).ownAttack().chance(0.25F).with(guard);
		add(EntityTypes.SKELETON, Items.BONE).ownAttack().chance(0.25F).with(natural("archer"));
		add(EntityTypes.STRAY, Items.BONE).ownAttack().chance(0.25F).with(natural("archer"), venom("chill", MobEffects.SLOWNESS, 5, 1));
		add(EntityTypes.BOGGED, Items.BONE, Items.RED_MUSHROOM).ownAttack().chance(0.25F).with(natural("archer"), venom("poison", MobEffects.POISON, 5, 0));
		add(EntityTypes.PARCHED, Items.BONE).ownAttack().chance(0.25F).with(natural("archer"), venom("weaken", MobEffects.WEAKNESS, 8, 0));
		add(EntityTypes.WITHER_SKELETON, Items.BONE, Items.COAL).ownAttack().chance(0.2F).with(guard, venom("wither", MobEffects.WITHER, 6, 1));
		add(EntityTypes.PHANTOM, Items.PHANTOM_MEMBRANE, Items.RABBIT).melee(5.0F).travel(Travel.FLY).controlled().chance(0.25F)
			.with(guard, aura("feather_fall", MobEffects.SLOW_FALLING, 0));

		// Overworld monsters
		add(EntityTypes.CREEPER, Items.GUNPOWDER).melee(3.0F).fearless().chance(0.25F)
			.with(shockwave("mini_blast", 60, 12.0F, 3.0, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE.value()));
		add(EntityTypes.SPIDER, Items.SPIDER_EYE, Items.BEEF).ownAttack().chance(0.25F).with(guard, venom("web", MobEffects.SLOWNESS, 4, 2));
		add(EntityTypes.CAVE_SPIDER, Items.SPIDER_EYE, Items.FERMENTED_SPIDER_EYE).ownAttack().chance(0.25F).with(guard, venom("poison", MobEffects.POISON, 7, 1));
		add(EntityTypes.ENDERMAN, Items.CHORUS_FRUIT, Items.ENDER_PEARL).melee(7.0F).chance(0.2F).with(guard, gift("gift_pearl", 420, Items.ENDER_PEARL));
		add(EntityTypes.ENDERMITE, Items.ENDER_PEARL).melee(3.0F).with(guard);
		add(EntityTypes.SILVERFISH, Items.COBBLESTONE, Items.STONE).melee(2.0F).controlled().with(guard, aura("miner", MobEffects.HASTE, 1));
		add(EntityTypes.SLIME, Items.SLIME_BALL).melee(3.0F).travel(Travel.HOP).with(guard, aura("jumpy", MobEffects.JUMP_BOOST, 1));
		add(EntityTypes.SULFUR_CUBE, Items.SLIME_BALL).travel(Travel.HOP).with(aura("jumpy", MobEffects.JUMP_BOOST, 1));
		add(EntityTypes.WITCH, Items.GLASS_BOTTLE, Items.REDSTONE, Items.GLOWSTONE_DUST).chance(0.2F).with(nurse("nurse"), cleanse("cleanse"));
		add(EntityTypes.GUARDIAN, Items.PRISMARINE_SHARD, Items.COD).ownAttack().chance(0.25F).with(natural("laser"), aura("breath", MobEffects.WATER_BREATHING, 0));
		add(EntityTypes.ELDER_GUARDIAN, Items.PRISMARINE_CRYSTALS, Items.WET_SPONGE).ownAttack().chance(0.1F).with(natural("laser"), aura("conduit", MobEffects.CONDUIT_POWER, 0));
		add(EntityTypes.CREAKING, Items.RESIN_CLUMP).melee(6.0F).controlled().chance(0.2F).with(guard, aura("night_eyes", MobEffects.NIGHT_VISION, 0));
		add(EntityTypes.BREEZE, Items.WIND_CHARGE, Items.BREEZE_ROD).melee(3.0F).controlled().chance(0.2F)
			.with(shockwave("gust", 50, 5.0F, 4.0, ParticleTypes.GUST_EMITTER_SMALL, SoundEvents.BREEZE_WIND_CHARGE_BURST.value()), aura("jumpy", MobEffects.JUMP_BOOST, 1));
		add(EntityTypes.SHULKER, Items.CHORUS_FRUIT).ownAttack().travel(Travel.TELEPORT).chance(0.2F).with(natural("bullets"), aura("armored", MobEffects.RESISTANCE, 0));
		add(EntityTypes.WARDEN, Items.ECHO_SHARD).melee(20.0F).speed(1.2).controlled().fearless().chance(0.1F)
			.with(guard, sonicBoom("sonic_boom"), scare("terror", m -> m instanceof Enemy && !(m instanceof Warden) && m.getMaxHealth() < 60.0F), reveal("echo", 24.0));

		// Illagers
		add(EntityTypes.PILLAGER, Items.EMERALD).ownAttack().chance(0.2F).with(natural("archer"));
		add(EntityTypes.VINDICATOR, Items.EMERALD).ownAttack().chance(0.2F).with(guard);
		add(EntityTypes.EVOKER, Items.EMERALD_BLOCK).ownAttack().chance(0.1F).with(natural("fangs"));
		add(EntityTypes.ILLUSIONER, Items.EMERALD).ownAttack().chance(0.2F).with(natural("archer"));
		add(EntityTypes.VEX, Items.EMERALD, Items.IRON_NUGGET).melee(5.0F).travel(Travel.FLY).controlled().chance(0.25F).with(guard);
		add(EntityTypes.RAVAGER, Items.BEEF, Items.HAY_BLOCK).melee(12.0F).controlled().fearless().chance(0.1F)
			.with(guard, shockwave("roar", 100, 6.0F, 4.0, ParticleTypes.EXPLOSION, SoundEvents.RAVAGER_ROAR));

		// Nether
		add(EntityTypes.BLAZE, Items.BLAZE_POWDER).ownAttack().chance(0.2F).with(natural("fireballs"), aura("fireproof", MobEffects.FIRE_RESISTANCE, 0));
		add(EntityTypes.GHAST, Items.GHAST_TEAR, Items.SNOWBALL).ownAttack().travel(Travel.FLY).chance(0.2F).with(natural("fireballs"));
		add(EntityTypes.MAGMA_CUBE, Items.MAGMA_CREAM).melee(4.0F).travel(Travel.HOP).chance(0.25F).with(guard, ignite("ignite"), aura("fireproof", MobEffects.FIRE_RESISTANCE, 0));
		add(EntityTypes.PIGLIN, Items.GOLD_INGOT).melee(6.0F).controlled().chance(0.25F).with(guard, gift("gift_barter", 300, Items.GOLD_NUGGET, Items.QUARTZ, Items.STRING, Items.OBSIDIAN));
		add(EntityTypes.PIGLIN_BRUTE, Items.GOLD_BLOCK).melee(12.0F).controlled().fearless().chance(0.1F).with(guard);
		add(EntityTypes.HOGLIN, Items.CRIMSON_FUNGUS).melee(7.0F).controlled().chance(0.2F).with(guard, shockwave("ram", 80, 5.0F, 2.5, ParticleTypes.EXPLOSION, SoundEvents.HOGLIN_ATTACK));
		add(EntityTypes.ZOGLIN, Items.CRIMSON_FUNGUS, Items.ROTTEN_FLESH).melee(7.0F).controlled().chance(0.2F)
			.with(guard, scare("scare_piglins", m -> m instanceof AbstractPiglin || m instanceof Hoglin || m instanceof Silverfish));
	}
}
