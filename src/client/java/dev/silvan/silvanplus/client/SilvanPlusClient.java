package dev.silvan.silvanplus.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.SilvanPlus;
import dev.silvan.silvanplus.client.dance.DanceMusic;
import dev.silvan.silvanplus.client.dance.DanceScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class SilvanPlusClient implements ClientModInitializer {
	public static final KeyMapping OPEN_DANCES = new KeyMapping(
		"key.silvanplus.dances", InputConstants.KEY_B, KeyMapping.Category.register(SilvanPlus.id("silvanplus"))
	);
	/** The view was switched to third person because the player started to dance. */
	private static boolean cameraMoved;

	@Override
	public void onInitializeClient() {
		KeyMappingHelper.registerKeyMapping(OPEN_DANCES);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_DANCES.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					client.gui.setScreen(new DanceScreen());
				}
			}

			moveCamera(client);
			DanceMusic.tick(client);
		});
	}

	private static void moveCamera(final Minecraft client) {
		boolean dancing = client.player != null && client.player.hasAttached(ModAttachments.DANCE);
		if (dancing && !cameraMoved && client.options.getCameraType().isFirstPerson()) {
			client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			cameraMoved = true;
		} else if (!dancing && cameraMoved) {
			client.options.setCameraType(CameraType.FIRST_PERSON);
			cameraMoved = false;
		}
	}
}
