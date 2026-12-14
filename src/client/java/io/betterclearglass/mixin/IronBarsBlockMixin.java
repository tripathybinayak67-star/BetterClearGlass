package io.betterclearglass.mixin;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.render.GlassState;
import io.betterclearglass.util.GlassBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IronBarsBlock.class)
public class IronBarsBlockMixin {
	@Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
	private void betterclearglass$seamlessPaneCulling(
		BlockState state,
		BlockState adjacentState,
		Direction direction,
		CallbackInfoReturnable<Boolean> cir
	) {
		Block self = state.getBlock();
		if (!GlassBlocks.isGlassPane(self)) return;

		GlassConfig cfg = GlassConfig.get();
		if (GlassState.isGhostMode() || (cfg.zoomPiercesGlass && GlassState.isZooming())) {
			cir.setReturnValue(true);
			return;
		}

		Block other = adjacentState.getBlock();
		if (cfg.paneToBlockSeamless && GlassBlocks.isFullGlassBlock(other)) {
			cir.setReturnValue(true);
			return;
		}
		if (cfg.crossBlockSeamless && GlassBlocks.isGlassPane(other) && direction.getAxis().isVertical()) {
			cir.setReturnValue(true);
		}
	}
}
