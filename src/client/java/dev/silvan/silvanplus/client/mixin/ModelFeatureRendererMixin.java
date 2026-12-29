package dev.silvan.silvanplus.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.silvan.silvanplus.client.dance.DanceAnimator;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Poses the main model and every layer model (armor, collars, wool...) right after vanilla did. */
@Mixin(ModelFeatureRenderer.class)
public abstract class ModelFeatureRendererMixin {
	@WrapOperation(method = "prepareModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V"))
	private void silvanplus$dance(final Model<?> model, final Object state, final Operation<Void> original) {
		original.call(model, state);
		DanceAnimator.apply(model, state);
	}
}
