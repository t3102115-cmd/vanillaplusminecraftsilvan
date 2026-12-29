package dev.silvan.silvanplus.mixin;

import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Ghast.class)
public interface GhastAccessor {
	@Accessor("explosionPower")
	void silvanplus$setExplosionPower(int power);
}
