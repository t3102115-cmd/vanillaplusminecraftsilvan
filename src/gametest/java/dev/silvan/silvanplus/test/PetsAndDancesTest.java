package dev.silvan.silvanplus.test;

import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.client.SilvanPlusClient;
import dev.silvan.silvanplus.client.dance.DanceMusic;
import dev.silvan.silvanplus.client.dance.DanceScreen;
import dev.silvan.silvanplus.dance.Dance;
import dev.silvan.silvanplus.dance.DanceManager;
import dev.silvan.silvanplus.pet.PetHolder;
import dev.silvan.silvanplus.pet.Pets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Guardian;

/** Plays through the features in a real client: taming by hand, following, fighting, scaring, dancing, saving. */
public class PetsAndDancesTest implements FabricClientGameTest {
	private static final List<String> FAILURES = new ArrayList<>();

	@Override
	public void runTest(final ClientGameTestContext context) {
		if (!System.getProperty("silvanplus.shots", "").isEmpty()) {
			return;
		}

		DanceManager.spontaneousChance = 0.0F;
		TestWorldSave save;
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getServer().runCommand("gamerule minecraft:spawn_mobs false");
			game.getServer().runCommand("difficulty normal");
			game.getServer().runCommand("time set noon");
			game.getServer().runCommand("gamerule minecraft:advance_time false");
			game.getServer().runCommand("gamerule minecraft:advance_weather false");
			game.getServer().runCommand("gamemode survival @a");
			game.getServer().runCommand("tp @a 0 -60 0 180 0");
			this.tameByHand(context, game);
			this.followAndFight(context, game);
			this.scare(context, game);
			this.dance(context, game);
			this.everyMob(context, game);
			save = game.getWorldSave();
		}

		try (TestSingleplayerContext game = save.open()) {
			check("pets are still tamed after reloading the world", on(game, player -> pets(player).size() > 40 && pets(player).stream().allMatch(PetsAndDancesTest::hasBonus)));
		}

		System.out.println("TEST finished, " + FAILURES.size() + " failure(s)");
		if (!FAILURES.isEmpty()) {
			throw new AssertionError(String.join("; ", FAILURES));
		}
	}

	private void tameByHand(final ClientGameTestContext context, final TestSingleplayerContext game) {
		game.getServer().runCommand("item replace entity @a weapon.mainhand with gunpowder 64");
		game.getServer().runCommand("summon creeper 0 -60 -2 {NoAI:1b,Tags:[\"hand\"]}");
		context.waitTicks(10);
		context.getInput().holdKey(options -> options.keyShift);
		context.waitTicks(5);
		context.getInput().lookAt(180.0F, 25.0F);
		int clicks = 0;
		while (clicks < 60 && !on(game, player -> pets(player).size() == 1)) {
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(3);
			clicks++;
		}

		check("creeper tamed with gunpowder after " + clicks + " clicks", on(game, player -> pets(player).size() == 1 && pets(player).getFirst() instanceof Creeper));
		check("treats are used up", on(game, player -> player.getMainHandItem().getCount() < 64));
		check("tamed creeper has 30 instead of 20 health", on(game, player -> pets(player).getFirst().getMaxHealth() == 30.0F && pets(player).getFirst().getHealth() == 30.0F));
		check("client knows about the pet", context.computeOnClient(client -> client.level.getEntitiesOfClass(Creeper.class, client.player.getBoundingBox().inflate(8)).stream().anyMatch(c -> Pets.isOwnedBy(c, client.player))));
		game.getServer().runCommand("item replace entity @a weapon.mainhand with air");
		context.waitTicks(3);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(3);
		check("empty hand tells the pet to stay", on(game, player -> Pets.data(pets(player).getFirst()).staying()));
		context.getInput().releaseKey(options -> options.keyShift);
		game.getServer().runCommand("kill @e[type=!player]");
	}

	private void followAndFight(final ClientGameTestContext context, final TestSingleplayerContext game) {
		on(game, player -> tamed(player, EntityTypes.ZOMBIE, 2, 0));
		on(game, player -> tamed(player, EntityTypes.WARDEN, -3, 0));
		on(game, player -> tamed(player, EntityTypes.SLIME, 4, 3));
		context.waitTicks(40);
		check("tamed zombie does not burn at noon", on(game, player -> pets(player).stream().noneMatch(Entity::isOnFire)));
		game.getServer().runCommand("tp @a 14 -60 0");
		context.waitTicks(120);
		check("pets walk after their owner: " + distances(game), on(game, player -> pets(player).size() == 3 && pets(player).stream().allMatch(m -> m.distanceTo(player) < 9.0F)));
		game.getServer().runCommand("tp @a 80 -60 0");
		context.waitTicks(60);
		check("pets teleport when far away: " + distances(game), on(game, player -> pets(player).stream().allMatch(m -> m.distanceTo(player) < 12.0F)));

		on(game, player -> {
			pets(player).stream().filter(m -> m.is(EntityTypes.WARDEN)).forEach(Entity::discard);
			Mob husk = spawn(player, EntityTypes.HUSK, 6, 0);
			husk.setTarget(player);
			return null;
		});
		context.waitTicks(200);
		check("zombie and slime defended their owner", on(game, player -> husks(player) == 0));

		on(game, player -> {
			pets(player).forEach(Entity::discard);
			tamed(player, EntityTypes.WARDEN, -3, 0);
			Mob cow = spawn(player, EntityTypes.IRON_GOLEM, 8, 0);
			cow.setTarget(player);
			player.setLastHurtMob(cow);
			return null;
		});
		game.getServer().runCommand("effect give @a resistance infinite 4");
		context.waitTicks(260);
		check("warden beat an iron golem", on(game, player -> player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(30), m -> m.is(EntityTypes.IRON_GOLEM) && m.isAlive()).isEmpty()));
		check("warden stayed and is calm", on(game, player -> pets(player).size() == 1 && ((PetHolder)pets(player).getFirst()).silvanplus$pet().target() == null));
		game.getServer().runCommand("kill @e[type=!player]");
	}

	private void scare(final ClientGameTestContext context, final TestSingleplayerContext game) {
		game.getServer().runCommand("effect clear @a");
		game.getServer().runCommand("effect give @a instant_health 1 5");
		on(game, player -> {
			tamed(player, EntityTypes.OCELOT, 1, 0);
			spawn(player, EntityTypes.CREEPER, 4, 0).setTarget(player);
			return null;
		});
		context.waitTicks(100);
		System.out.println("TEST info " + on(game, player -> player.level().getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(40)).stream().map(c -> c.distanceTo(player)).toList() + " health " + player.getHealth()));
		check("creeper ran away from the ocelot instead of exploding", on(game, player -> {
			List<Creeper> creepers = player.level().getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(40));
			return creepers.size() == 1 && creepers.getFirst().distanceTo(player) > 6.0F && player.getHealth() == player.getMaxHealth();
		}));
		game.getServer().runCommand("kill @e[type=!player]");
	}

	private void dance(final ClientGameTestContext context, final TestSingleplayerContext game) {
		on(game, player -> {
			tamed(player, EntityTypes.FOX, 2, 0);
			for (EntityType<? extends TamableAnimal> type : List.of(EntityTypes.WOLF, EntityTypes.CAT)) {
				TamableAnimal animal = (TamableAnimal)spawn(player, type, type == EntityTypes.CAT ? -1.7 : -3.2, 0);
				animal.tame(player);
				animal.setOrderedToSit(true);
			}

			return null;
		});
		context.waitTicks(40);
		check("vanilla pets get the health bonus too", on(game, player -> pets(player).size() == 3 && pets(player).stream().allMatch(PetsAndDancesTest::hasBonus)));
		context.getInput().pressKey(SilvanPlusClient.OPEN_DANCES);
		context.waitForScreen(DanceScreen.class);
		context.getInput().setCursorPos(300, 200);
		context.waitTicks(4);
		context.takeScreenshot(TestScreenshotOptions.of("menu").disableCounterPrefix());
		context.clickScreenButton("dance.silvanplus.griddy");
		context.waitTicks(20);
		check("player and all pets dance", on(game, player -> isDancing(player) && pets(player).stream().allMatch(PetsAndDancesTest::isDancing)));
		check("dance is visible on the client in third person", context.computeOnClient(client -> client.player.getAttached(ModAttachments.DANCE).dance() == Dance.GRIDDY && !client.options.getCameraType().isFirstPerson()));
		check("music is playing", context.computeOnClient(DanceMusic::isPlaying));
		context.takeScreenshot(TestScreenshotOptions.of("party").disableCounterPrefix());
		context.getInput().holdKeyFor(options -> options.keyUp, 15);
		check("the griddy works while walking", on(game, player -> isDancing(player)));
		context.waitTicks(5);
		game.getServer().runCommand("execute as @a run dance floss");
		context.waitTicks(10);
		check("floss started by command", on(game, player -> isDancing(player) && DanceManager.get(player).dance() == Dance.FLOSS));
		context.getInput().holdKeyFor(options -> options.keyUp, 5);
		context.waitTicks(5);
		check("walking ends the floss for everyone", on(game, player -> !isDancing(player) && pets(player).stream().noneMatch(PetsAndDancesTest::isDancing)));
		context.waitTicks(20);
		check("music stopped", !context.computeOnClient(DanceMusic::isPlaying));
		int spontaneous = on(game, player -> {
			Mob pet = pets(player).getFirst();
			DanceManager.spontaneousChance = DanceManager.SPONTANEOUS_CHANCE;
			int count = 0;
			for (int second = 0; second < 100_000; second++) {
				DanceManager.maybeDance(player.level(), pet);
				count += isDancing(pet) ? 1 : 0;
				DanceManager.stop(pet);
			}

			DanceManager.spontaneousChance = 0.0F;
			return count;
		});
		check("pets dance by themselves in about 1% of all seconds: " + spontaneous + " of 100000", spontaneous > 850 && spontaneous < 1150);
		game.getServer().runCommand("execute as @a run dance robot pets");
		context.waitTicks(10);
		check("pets dance without their owner", on(game, player -> !isDancing(player) && pets(player).stream().allMatch(PetsAndDancesTest::isDancing)));
		on(game, player -> {
			player.setLastHurtByMob(spawn(player, EntityTypes.HUSK, 9, 0));
			return null;
		});
		context.waitTicks(5);
		check("pets stop dancing when their owner is attacked", on(game, player -> pets(player).stream().noneMatch(PetsAndDancesTest::isDancing)));
		check("camera is back in first person", context.computeOnClient(client -> client.options.getCameraType().isFirstPerson()));
		game.getServer().runCommand("kill @e[type=!player]");
	}

	/** Tames one of everything at once and lets the whole zoo loose around its owner. */
	private void everyMob(final ClientGameTestContext context, final TestSingleplayerContext game) {
		game.getServer().runCommand("effect give @a instant_health 1 5");
		List<String> untameable = new ArrayList<>();
		int count = on(game, player -> {
			int tamed = 0;
			for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
				Entity entity = type.create(player.level(), EntitySpawnReason.COMMAND);
				if (!(entity instanceof Mob mob)) {
					continue;
				}

				if (!Pets.canBeTamed(mob)) {
					untameable.add(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
					continue;
				}

				double angle = tamed * 0.6;
				mob.snapTo(player.getX() + Math.cos(angle) * (4 + tamed * 0.1), -60, player.getZ() + Math.sin(angle) * (4 + tamed * 0.1), 0, 0);
				player.level().addFreshEntity(mob);
				Pets.tame(player.level(), mob, player);
				tamed++;
			}

			return tamed;
		});
		System.out.println("TEST tamed " + count + " kinds, keep vanilla taming or cannot be tamed: " + untameable);
		check("dragon and wither cannot be tamed", untameable.contains("ender_dragon") && untameable.contains("wither"));
		check("warden can be tamed", !untameable.contains("warden"));
		check("all have 50% more health", on(game, player -> pets(player).stream().allMatch(PetsAndDancesTest::hasBonus)));
		for (int i = 0; i < 6; i++) {
			context.waitTicks(40);
			int step = i;
			check("owner is safe among the pets, second " + (step + 1) * 2, on(game, player -> player.getHealth() == player.getMaxHealth()));
		}

		List<String> lost = on(game, player -> {
			List<String> names = new ArrayList<>();
			for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
				boolean alive = pets(player).stream().anyMatch(m -> m.getType() == type);
				Entity sample = type.create(player.level(), EntitySpawnReason.COMMAND);
				if (!alive && sample instanceof Mob mob && Pets.canBeTamed(mob) && !(mob instanceof WaterAnimal) && !(mob instanceof Guardian)) {
					names.add(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
				}
			}

			return names;
		});
		check("no land pet died, vanished or changed: " + lost, lost.isEmpty());
		game.getServer().runCommand("execute as @a run dance classic_groove");
		context.waitTicks(30);
		context.takeScreenshot(TestScreenshotOptions.of("everyone").disableCounterPrefix());
		check("the whole zoo dances", on(game, player -> pets(player).stream().filter(m -> m.distanceTo(player) < 14.0F).allMatch(PetsAndDancesTest::isDancing)));
	}

	// --- helpers ----------------------------------------------------------------------------------------------

	private static void check(final String what, final boolean ok) {
		System.out.println("TEST " + (ok ? "ok   " : "FAIL ") + what);
		if (!ok) {
			FAILURES.add(what);
		}
	}

	private static <T> T on(final TestSingleplayerContext game, final Function<ServerPlayer, T> action) {
		return game.getServer().computeOnServer(server -> action.apply(server.getPlayerList().getPlayers().getFirst()));
	}

	private static List<Mob> pets(final ServerPlayer player) {
		return player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(100), m -> m.isAlive() && Pets.isOwnedBy(m, player));
	}

	private static long husks(final ServerPlayer player) {
		return player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(60), m -> m.is(EntityTypes.HUSK) && m.isAlive()).size();
	}

	private static String distances(final TestSingleplayerContext game) {
		return on(game, player -> pets(player).stream().map(m -> BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath() + " " + Math.round(m.distanceTo(player))).toList()).toString();
	}

	private static boolean hasBonus(final Mob mob) {
		return Math.abs(mob.getMaxHealth() - mob.getAttributeBaseValue(Attributes.MAX_HEALTH) * 1.5) < 0.01;
	}

	private static boolean isDancing(final LivingEntity entity) {
		return entity.hasAttached(ModAttachments.DANCE);
	}

	private static Mob spawn(final ServerPlayer player, final EntityType<? extends Mob> type, final double dx, final double dz) {
		ServerLevel level = player.level();
		Mob mob = type.create(level, EntitySpawnReason.COMMAND);
		mob.snapTo(player.getX() + dx, player.getY(), player.getZ() + dz, 0.0F, 0.0F);
		level.addFreshEntity(mob);
		return mob;
	}

	private static Mob tamed(final ServerPlayer player, final EntityType<? extends Mob> type, final double dx, final double dz) {
		Mob mob = spawn(player, type, dx, dz);
		Pets.tame(player.level(), mob, player);
		return mob;
	}
}
