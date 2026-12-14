package io.betterclearglass.mixin;

import io.betterclearglass.render.GlassState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void betterclearglass$onClientTick(CallbackInfo ci) {
		GlassState.tick((Minecraft) (Object) this);
	}
}
