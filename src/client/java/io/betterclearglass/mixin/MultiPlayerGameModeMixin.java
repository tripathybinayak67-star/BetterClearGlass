package io.betterclearglass.mixin;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.render.GlassState;
import io.betterclearglass.util.GlassBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
	private void betterclearglass$guardStartBreak(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
		if (shouldBlockBreak(pos)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
	private void betterclearglass$guardContinueBreak(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
		if (shouldBlockBreak(pos)) {
			cir.setReturnValue(false);
		}
	}

	@Unique
	private boolean shouldBlockBreak(BlockPos pos) {
		GlassConfig.SilkTouchGuard mode = GlassConfig.get().silkTouchGuard;
		if (mode == GlassConfig.SilkTouchGuard.OFF) return false;
		if (minecraft == null || minecraft.player == null || minecraft.level == null) return false;
		if (minecraft.player.isCreative()) return false;

		BlockState state = minecraft.level.getBlockState(pos);
		if (!GlassBlocks.isAnyGlassOrIce(state)) return false;
		if (GlassBlocks.hasSilkTouch(minecraft.player.getMainHandItem())) return false;

		GlassState.triggerSilkWarning();
		return switch (mode) {
			case WARN -> false;
			case SNEAK_OVERRIDE -> !minecraft.player.isShiftKeyDown();
			case STRICT_BLOCK -> true;
			default -> false;
		};
	}
}
