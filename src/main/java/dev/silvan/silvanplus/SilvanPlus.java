package dev.silvan.silvanplus;

import dev.silvan.silvanplus.dance.Dance;
import dev.silvan.silvanplus.dance.DanceCommand;
import dev.silvan.silvanplus.dance.DanceManager;
import dev.silvan.silvanplus.dance.DancePayload;
import dev.silvan.silvanplus.pet.PetController;
import dev.silvan.silvanplus.pet.Pets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class SilvanPlus implements ModInitializer {
	public static final String MOD_ID = "silvanplus";

	public static Identifier id(final String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModAttachments.init();
		Dance.registerSounds();

		PayloadTypeRegistry.serverboundPlay().register(DancePayload.TYPE, DancePayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DancePayload.TYPE, (payload, context) -> {
			if (payload.dance().isEmpty()) {
				DanceManager.stopAll(context.player());
			} else if (DanceManager.start(context.player(), payload.dance().get(), payload.who()) == 0) {
				context.player().sendOverlayMessage(Component.translatable("message.silvanplus.nobody"));
			}
		});
		CommandRegistrationCallback.EVENT.register((dispatcher, registries, selection) -> DanceCommand.register(dispatcher));
		ServerTickEvents.END_SERVER_TICK.register(DanceManager::tickPlayers);

		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> Pets.interact(player, level, hand, entity));
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) -> Pets.allowDamage(victim, source));
		ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, base, taken, blocked) -> {
			if (taken > 0.0F) {
				DanceManager.stop(victim);
				if (source.getEntity() instanceof Mob attacker) {
					PetController.afterHit(attacker, victim);
				}
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> Pets.onDeath(entity));
		ServerLivingEntityEvents.MOB_CONVERSION.register((from, to, params) -> Pets.onConversion(from, to));
	}
}
