package io.betterclearglass.mixin;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.render.GlassState;
import io.betterclearglass.util.GlassBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HalfTransparentBlock.class)
public class HalfTransparentBlockMixin {
	@Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
	private void betterclearglass$seamlessCulling(
		BlockState state,
		BlockState adjacentState,
		Direction direction,
		CallbackInfoReturnable<Boolean> cir
	) {
		Block self = state.getBlock();
		if (!GlassBlocks.isFullGlassBlock(self) && !GlassBlocks.isIceFamily(self)) {
			return;
		}

		GlassConfig cfg = GlassConfig.get();

		if (GlassState.isGhostMode() || (cfg.zoomPiercesGlass && GlassState.isZooming())) {
			cir.setReturnValue(true);
			return;
		}

		if (cfg.oneWayMirror) {
			Minecraft mc = Minecraft.getInstance();
			if (mc != null && mc.player != null && mc.level != null) {
				BlockPos eye = BlockPos.containing(mc.player.getEyePosition());
				int light = mc.level.getMaxLocalRawBrightness(eye);
				if (light <= cfg.oneWayLightThreshold) {
					cir.setReturnValue(true);
					return;
				}
			}
		}

		if (!cfg.crossBlockSeamless) {
			return;
		}

		Block other = adjacentState.getBlock();
		if (GlassBlocks.isFullGlassBlock(self) && (GlassBlocks.isFullGlassBlock(other) || GlassBlocks.isIceFamily(other))) {
			cir.setReturnValue(true);
		} else if (GlassBlocks.isIceFamily(self) && (GlassBlocks.isIceFamily(other) || GlassBlocks.isFullGlassBlock(other))) {
			cir.setReturnValue(true);
		}
	}
}
