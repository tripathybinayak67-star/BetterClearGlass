package io.betterclearglass.mixin;

import io.betterclearglass.render.GlassState;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void betterclearglass$scrollZoom(long window, double horizontal, double vertical, CallbackInfo ci) {
		if (GlassState.onMouseScroll(vertical)) {
			ci.cancel();
		}
	}
}
