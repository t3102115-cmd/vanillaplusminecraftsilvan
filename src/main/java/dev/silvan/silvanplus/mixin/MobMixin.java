package dev.silvan.silvanplus.mixin;

import dev.silvan.silvanplus.pet.PetController;
import dev.silvan.silvanplus.pet.PetHolder;
import dev.silvan.silvanplus.pet.Pets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity implements PetHolder {
	@Shadow
	protected LookControl lookControl;
	@Shadow
	protected MoveControl moveControl;
	@Shadow
	protected JumpControl jumpControl;
	@Shadow
	protected PathNavigation navigation;

	@Unique
	private PetController silvanplus$controller;

	protected MobMixin(final EntityType<? extends LivingEntity> type, final Level level) {
		super(type, level);
	}

	@Override
	public PetController silvanplus$pet() {
		// Created lazily: canAttack can be called before this class is fully constructed.
		if (this.silvanplus$controller == null) {
			this.silvanplus$controller = new PetController((Mob)(Object)this);
		}

		return this.silvanplus$controller;
	}

	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void silvanplus$petAi(final CallbackInfo ci) {
		PetController controller = this.silvanplus$pet();
		if (!controller.tick((ServerLevel)this.level())) {
			return;
		}

		this.navigation.tick();
		if (controller.drivesMoveControl()) {
			this.moveControl.tick();
		}

		this.lookControl.tick();
		if (controller.shouldSwimUp()) {
			this.jumpControl.jump();
		}

		this.jumpControl.tick();
		ci.cancel();
	}

	@Inject(method = "canAttack", at = @At("HEAD"), cancellable = true)
	private void silvanplus$onlyRealFoes(final LivingEntity target, final CallbackInfoReturnable<Boolean> cir) {
		if (Pets.forbidsAttack((Mob)(Object)this, target)) {
			cir.setReturnValue(false);
		}
	}

	/** Pets survive peaceful difficulty and never despawn. */
	@Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
	private void silvanplus$keepPets(final CallbackInfo ci) {
		if (Pets.data(this) != null) {
			ci.cancel();
		}
	}

	@Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
	private void silvanplus$sunscreen(final CallbackInfoReturnable<Boolean> cir) {
		if (Pets.data(this) != null) {
			cir.setReturnValue(false);
		}
	}
}
