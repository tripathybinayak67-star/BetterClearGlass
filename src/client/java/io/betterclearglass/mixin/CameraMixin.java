package io.betterclearglass.mixin;

import io.betterclearglass.render.GlassState;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void betterclearglass$applyOpticalZoom(CallbackInfoReturnable<Float> cir) {
		float divisor = GlassState.getCurrentZoomDivisor();
		if (divisor > 1.01f) {
			float base = cir.getReturnValue();
			cir.setReturnValue(Math.max(4.0f, base / divisor));
		}
	}
}
