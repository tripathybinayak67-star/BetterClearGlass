package io.betterclearglass.mixin;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.util.GlassBlocks;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WaterFogEnvironment.class)
public class WaterFogEnvironmentMixin {
	@Inject(method = "setupFog", at = @At("TAIL"))
	private void betterclearglass$aquariumClarity(
		FogData fogData,
		Camera camera,
		ClientLevel level,
		float renderDistance,
		DeltaTracker deltaTracker,
		CallbackInfo ci
	) {
		GlassConfig cfg = GlassConfig.get();
		if (!cfg.aquariumMode || level == null || camera == null) return;

		BlockPos pos = BlockPos.containing(camera.position());
		if (GlassBlocks.isNearGlassOrIce(level, pos, 3)) {
			float mult = Math.max(1.0f, cfg.aquariumFogMultiplier);
			fogData.environmentalEnd = Math.min(renderDistance, fogData.environmentalEnd * mult);
			fogData.renderDistanceEnd = Math.min(renderDistance, fogData.renderDistanceEnd * mult);
		}
	}
}
