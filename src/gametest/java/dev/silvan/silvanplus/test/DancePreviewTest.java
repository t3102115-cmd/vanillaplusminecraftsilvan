package dev.silvan.silvanplus.test;

import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.dance.Dance;
import dev.silvan.silvanplus.dance.DanceState;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Films dances frame by frame. -Pshots=dances|zoo|dance ids, tools/contact_sheet.py makes sheets out of it. */
public class DancePreviewTest implements FabricClientGameTest {
	private static final int FRAMES = 12;

	@Override
	public void runTest(final ClientGameTestContext context) {
		String shots = System.getProperty("silvanplus.shots", "");
		if (shots.isEmpty()) {
			return;
		}

		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			var server = game.getServer();
			server.runCommand("gamerule minecraft:spawn_mobs false");
			server.runCommand("time set noon");
			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 0 -59.6 9.5 180 5");
			context.runOnClient(client -> {
				client.gui.hud.toggle();
				client.options.fov().set(30);
			});
			boolean zoo = shots.equals("zoo");
			String[] cast = {"mannequin", "wolf", "cat", "wolf{Age:-9999}", "pig", "chicken"};
			if (!zoo) {
				summonRow(game, cast, 1.35);
				context.waitTicks(20);
				for (Dance dance : Dance.values()) {
					if (shots.equals("dances") || List.of(shots.split(",")).contains(dance.getSerializedName())) {
						film(context, game, dance, dance.getSerializedName(), FRAMES);
					}
				}
			} else {
				String[][] groups = {
					{"cow", "sheep", "horse", "rabbit", "fox", "goat"},
					{"polar_bear", "panda", "turtle", "frog", "axolotl", "armadillo"},
					{"camel", "llama", "sniffer", "parrot", "bee", "allay"},
					{"zombie", "skeleton", "creeper", "spider", "enderman", "witch"},
					{"warden", "iron_golem", "ravager", "hoglin", "strider", "piglin"},
					{"vindicator", "pillager", "breeze", "blaze", "slime", "phantom"},
					{"cat{Age:-9999}", "cow{Age:-9999}", "fox{Age:-9999}", "zombie{IsBaby:1b}", "ocelot", "snow_golem"},
					{"squid", "dolphin", "cod", "guardian", "ghast", "copper_golem"}
				};
				server.runCommand("tp @a 0 -59.4 17 180 2");
				for (int i = 0; i < groups.length; i++) {
					server.runCommand("kill @e[type=!player]");
					context.waitTicks(25);
					summonRow(game, groups[i], 2.6);
					context.waitTicks(20);
					film(context, game, Dance.CLASSIC_GROOVE, "zoo" + i, 4);
				}
			}
		}
	}

	private static void summonRow(final TestSingleplayerContext game, final String[] cast, final double gap) {
		for (int i = 0; i < cast.length; i++) {
			String type = cast[i];
			int brace = type.indexOf('{');
			String nbt = brace < 0 ? "" : "," + type.substring(brace + 1, type.length() - 1);
			String id = brace < 0 ? type : type.substring(0, brace);
			double x = (i - (cast.length - 1) / 2.0) * gap;
			String ai = id.equals("mannequin") ? "" : ",NoAI:1b,NoGravity:1b";
			game.getServer().runCommand("summon " + id + " " + x + " -60 0 {Rotation:[20f,0f],Silent:1b" + ai + nbt + "}");
		}
	}

	private static void film(final ClientGameTestContext context, final TestSingleplayerContext game, final Dance dance, final String name, final int frames) {
		game.getServer().runOnServer(server -> {
			ServerLevel level = server.overworld();
			long start = level.getGameTime() - 6L * dance.ticksPerBeat;
			for (Entity entity : level.getAllEntities()) {
				if (entity instanceof LivingEntity living && (living instanceof Mob || living.getType().toString().contains("mannequin"))) {
					living.setYHeadRot(living.getYRot());
					living.setYBodyRot(living.getYRot());
					living.setAttached(ModAttachments.DANCE, new DanceState(dance, start, DanceState.UNTIL_STOPPED));
				}
			}
		});
		context.waitTicks(8);
		for (int i = 0; i < frames; i++) {
			context.takeScreenshot(TestScreenshotOptions.of(name + "_" + String.format("%02d", i)).disableCounterPrefix().withSize(960, 400));
			// Uneven step, so the frames do not always land on the same part of the beat.
			context.waitTicks(frames == FRAMES ? 3 : 7);
		}
	}
}
