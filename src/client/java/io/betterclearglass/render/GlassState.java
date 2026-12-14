package io.betterclearglass.render;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.gui.ConfigScreen;
import io.betterclearglass.input.GlassKeybinds;
import io.betterclearglass.util.GlassBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class GlassState {
	private static boolean ghostMode = false;
	private static boolean zooming = false;
	private static float zoomMultiplier = 3.0f;
	private static float smoothZoom = 1.0f;

	private static int silkWarnTicks = 0;
	private static float proximityAlpha = 0.0f;
	private static boolean inRainShimmer = false;
	private static boolean nearHeat = false;
	private static boolean nightContrastActive = false;

	private static BlockPos lastScannedPos = null;
	private static int lastClusterSize = 0;
	private static String lastBlockLabel = "";
	private static int lastLightBehind = 0;
	private static boolean lastSilkSafe = false;
	private static int scanCooldown = 0;

	private GlassState() {}

	public static void rebuildVisibleChunks(Minecraft mc) {
		if (mc == null || mc.levelRenderer == null) return;
		for (SectionRenderDispatcher.RenderSection section : mc.levelRenderer.visibleSections()) {
			section.reset();
		}
	}

	public static boolean isGhostMode() {
		return ghostMode;
	}

	public static boolean isZooming() {
		return zooming;
	}

	public static float getCurrentZoomDivisor() {
		return smoothZoom;
	}

	public static float getZoomMultiplier() {
		return zoomMultiplier;
	}

	public static int getSilkWarnTicks() {
		return silkWarnTicks;
	}

	public static void triggerSilkWarning() {
		silkWarnTicks = 50;
	}

	public static float getProximityAlpha() {
		return proximityAlpha;
	}

	public static boolean isRainShimmerActive() {
		return inRainShimmer;
	}

	public static boolean isNearHeat() {
		return nearHeat;
	}

	public static boolean isNightContrastActive() {
		return nightContrastActive;
	}

	public static boolean hasScannerTarget() {
		return lastScannedPos != null && !lastBlockLabel.isEmpty();
	}

	public static String getLastBlockLabel() {
		return lastBlockLabel;
	}

	public static int getLastClusterSize() {
		return lastClusterSize;
	}

	public static int getLastLightBehind() {
		return lastLightBehind;
	}

	public static boolean isLastSilkSafe() {
		return lastSilkSafe;
	}

	public static boolean onMouseScroll(double verticalDelta) {
		if (!zooming) return false;
		zoomMultiplier = Math.max(1.5f, Math.min(12.0f, zoomMultiplier + (float) (verticalDelta * 0.45)));
		return true;
	}

	public static void tick(Minecraft mc) {
		if (mc == null) return;
		GlassConfig cfg = GlassConfig.get();

		if (silkWarnTicks > 0) {
			silkWarnTicks--;
		}

		if (mc.player == null || mc.level == null) {
			zooming = false;
			smoothZoom = 1.0f;
			proximityAlpha = 0.0f;
			lastScannedPos = null;
			return;
		}

		if (GlassKeybinds.OPEN_CONFIG != null && GlassKeybinds.OPEN_CONFIG.consumeClick()) {
			mc.gui.setScreen(new ConfigScreen(mc.gui.screen()));
		}

		if (GlassKeybinds.GHOST_XRAY != null && GlassKeybinds.GHOST_XRAY.consumeClick()) {
			ghostMode = !ghostMode;
			rebuildVisibleChunks(mc);
			mc.gui.hud.setOverlayMessage(
				Component.literal("BetterClearGlass: Ghost X-Ray " + (ghostMode ? "ON" : "OFF")),
				false
			);
		}

		if (GlassKeybinds.CYCLE_PRESET != null && GlassKeybinds.CYCLE_PRESET.consumeClick()) {
			GlassConfig.Preset next = cfg.activePreset.next();
			cfg.applyPreset(next);
			if (cfg.autoHotReload) {
				mc.reloadResourcePacks();
			}
			mc.gui.hud.setOverlayMessage(
				Component.literal("BetterClearGlass Preset: " + next.label),
				false
			);
		}

		if (GlassKeybinds.TOGGLE_SCANNER != null && GlassKeybinds.TOGGLE_SCANNER.consumeClick()) {
			cfg.glassScannerHud = !cfg.glassScannerHud;
			GlassConfig.save();
			mc.gui.hud.setOverlayMessage(
				Component.literal("Glass Scanner HUD: " + (cfg.glassScannerHud ? "ON" : "OFF")),
				false
			);
		}

		boolean wantZoom = GlassKeybinds.GLASS_ZOOM != null && GlassKeybinds.GLASS_ZOOM.isDown() && mc.gui.screen() == null;
		if (wantZoom && !zooming) {
			zoomMultiplier = Math.max(1.5f, cfg.defaultZoomMultiplier);
			zooming = true;
			if (cfg.zoomPiercesGlass) {
				rebuildVisibleChunks(mc);
			}
		} else if (!wantZoom && zooming) {
			zooming = false;
			if (cfg.zoomPiercesGlass) {
				rebuildVisibleChunks(mc);
			}
		}

		float targetZoom = zooming ? zoomMultiplier : 1.0f;
		smoothZoom += (targetZoom - smoothZoom) * 0.35f;
		if (Math.abs(smoothZoom - targetZoom) < 0.01f) {
			smoothZoom = targetZoom;
		}

		BlockPos eyePos = BlockPos.containing(mc.player.getEyePosition());
		boolean closeToGlass = cfg.antiWalkInProximity
			&& (cfg.clearGlassOpacity <= 0.35f || ghostMode)
			&& GlassBlocks.isNearGlassOrIce(mc.level, eyePos, Math.max(1, Math.round(cfg.proximityRadius)));

		float targetProx = closeToGlass ? 1.0f : 0.0f;
		proximityAlpha += (targetProx - proximityAlpha) * 0.18f;

		inRainShimmer = cfg.raindropShimmer && mc.level.isRainingAt(eyePos.above());
		nearHeat = cfg.dynamicFrostEdges && GlassBlocks.isNearHeatSource(mc.level, eyePos, 4);
		nightContrastActive = cfg.nightContrastTint && mc.level.getMaxLocalRawBrightness(eyePos) <= 5;

		updateScanner(mc, cfg);
	}

	private static void updateScanner(Minecraft mc, GlassConfig cfg) {
		if (!cfg.glassScannerHud) {
			lastScannedPos = null;
			return;
		}
		HitResult hit = mc.hitResult;
		if (!(hit instanceof BlockHitResult bhr) || hit.getType() != HitResult.Type.BLOCK) {
			lastScannedPos = null;
			return;
		}
		BlockPos pos = bhr.getBlockPos();
		BlockState state = mc.level.getBlockState(pos);
		if (!GlassBlocks.isAnyGlassOrIce(state)) {
			lastScannedPos = null;
			return;
		}

		if (scanCooldown > 0 && pos.equals(lastScannedPos)) {
			scanCooldown--;
			lastSilkSafe = GlassBlocks.hasSilkTouch(mc.player.getMainHandItem());
			return;
		}

		lastScannedPos = pos.immutable();
		lastBlockLabel = state.getBlock().getName().getString();
		lastClusterSize = GlassBlocks.countConnectedCluster(mc.level, pos, 256);
		BlockPos behind = pos.relative(bhr.getDirection().getOpposite());
		lastLightBehind = mc.level.getMaxLocalRawBrightness(behind);
		lastSilkSafe = GlassBlocks.hasSilkTouch(mc.player.getMainHandItem());
		scanCooldown = 8;
	}
}
