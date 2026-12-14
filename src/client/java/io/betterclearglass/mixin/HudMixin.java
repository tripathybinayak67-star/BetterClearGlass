package io.betterclearglass.mixin;

import io.betterclearglass.render.GlassHudOverlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void betterclearglass$renderHud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		GlassHudOverlay.render(graphics);
	}
}
