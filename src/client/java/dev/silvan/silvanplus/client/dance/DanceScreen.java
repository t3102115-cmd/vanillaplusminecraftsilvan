package dev.silvan.silvanplus.client.dance;

import dev.silvan.silvanplus.dance.Dance;
import dev.silvan.silvanplus.dance.DanceManager;
import dev.silvan.silvanplus.dance.DancePayload;
import dev.silvan.silvanplus.pet.Pets;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Pick a dance and who joins in. Hovering a dance shows it on the player and on the closest pet. */
public class DanceScreen extends Screen {
	private static final int COLUMNS = 3;
	private static final int BUTTON_HEIGHT = 15;
	private static final int GAP = 2;
	private static final int PREVIEW_WIDTH = 100;

	/** Remembered while the game runs. */
	private static DanceManager.Who who = DanceManager.Who.EVERYONE;
	private static Dance shown = Dance.GRIDDY;

	private final Map<Dance, Button> buttons = new EnumMap<>(Dance.class);
	private int left;
	private int buttonWidth;
	private int top;
	private int bodyHeight;

	public DanceScreen() {
		super(Component.translatable("screen.silvanplus.dances"));
	}

	@Override
	protected void init() {
		Dance[] dances = Dance.values();
		int rows = (dances.length + COLUMNS - 1) / COLUMNS;
		this.buttonWidth = Math.min(92, (this.width - PREVIEW_WIDTH - 8) / COLUMNS - GAP);
		int gridWidth = COLUMNS * (this.buttonWidth + GAP);
		this.bodyHeight = rows * (BUTTON_HEIGHT + GAP) - GAP;
		this.left = (this.width - gridWidth - PREVIEW_WIDTH) / 2;
		this.top = Math.max(18, (this.height - this.bodyHeight - 24) / 2);
		this.buttons.clear();
		for (int i = 0; i < dances.length; i++) {
			Dance dance = dances[i];
			int x = this.left + i % COLUMNS * (this.buttonWidth + GAP);
			int y = this.top + i / COLUMNS * (BUTTON_HEIGHT + GAP);
			this.buttons.put(dance, this.addRenderableWidget(
				Button.builder(dance.title(), button -> this.send(Optional.of(dance))).bounds(x, y, this.buttonWidth, BUTTON_HEIGHT).build()
			));
		}

		int bottom = this.top + this.bodyHeight + 5;
		this.addRenderableWidget(
			CycleButton.<DanceManager.Who>builder(value -> Component.translatable("screen.silvanplus.who." + value.name().toLowerCase(Locale.ROOT)), who)
				.withValues(List.of(DanceManager.Who.values()))
				.create(this.left, bottom, gridWidth - GAP, 20, Component.translatable("screen.silvanplus.who"), (button, value) -> who = value)
		);
		this.addRenderableWidget(
			Button.builder(Component.translatable("screen.silvanplus.stop"), button -> this.send(Optional.empty())).bounds(this.left + gridWidth, bottom, PREVIEW_WIDTH, 20).build()
		);
	}

	private void send(final Optional<Dance> dance) {
		ClientPlayNetworking.send(new DancePayload(dance, who));
		this.onClose();
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, this.top - 12, 0xFFFFFFFF);
		this.buttons.forEach((dance, button) -> {
			if (button.isHovered() || button.isFocused()) {
				shown = dance;
			}
		});
		int x = this.left + COLUMNS * (this.buttonWidth + GAP);
		graphics.fill(x, this.top, x + PREVIEW_WIDTH, this.top + this.bodyHeight, 0x90000000);
		graphics.outline(x, this.top, PREVIEW_WIDTH, this.bodyHeight, 0xFF6B6B6B);
		LivingEntity player = this.minecraft.player;
		if (player == null) {
			return;
		}

		List<Mob> pets = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(DanceManager.PET_RANGE), m -> Pets.isOwnedBy(m, this.minecraft.player));
		Mob pet = pets.stream().min((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player))).orElse(null);
		float beat = (float)(Util.getMillis() % 1_000_000L) / (shown.ticksPerBeat * 50.0F);
		int split = pet == null ? PREVIEW_WIDTH : PREVIEW_WIDTH * 11 / 20;
		this.previewEntity(graphics, player, x + 1, x + split, 40.0F, beat);
		if (pet != null) {
			// Big pets have to shrink to fit in.
			float size = Math.min(40.0F, 60.0F / Math.max(0.5F, Math.max(pet.getBbHeight(), pet.getBbWidth() * 1.3F)));
			this.previewEntity(graphics, pet, x + split, x + PREVIEW_WIDTH - 1, size, beat);
		}
	}

	private void previewEntity(final GuiGraphicsExtractor graphics, final LivingEntity entity, final int x0, final int x1, final float size, final float beat) {
		EntityRenderState state = this.minecraft.getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 1.0F);
		if (!(state instanceof LivingEntityRenderState living)) {
			return;
		}

		living.bodyRot = 200.0F;
		living.yRot = 0.0F;
		living.xRot = 0.0F;
		living.nameTag = null;
		living.scoreText = null;
		living.lightCoords = 0xF000F0;
		living.shadowPieces.clear();
		living.outlineColor = 0;
		DanceAnimator.preview(living, shown, beat);
		Vector3f offset = new Vector3f(0.0F, 1.0F, 0.0F);
		graphics.entity(living, size, offset, new Quaternionf().rotateZ((float)Math.PI), null, x0, this.top + 1, x1, this.top + this.bodyHeight - 1);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		// Keep the world visible instead of blurring it.
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
