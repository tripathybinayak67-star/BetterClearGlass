package io.betterclearglass.render;

import io.betterclearglass.config.GlassConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public final class GlassHudOverlay {
	private GlassHudOverlay() {}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.player == null || mc.gui.hud.isHidden()) return;
		if (mc.gui.screen() != null) return;

		Font font = mc.font;
		int screenW = mc.getWindow().getGuiScaledWidth();
		int screenH = mc.getWindow().getGuiScaledHeight();
		GlassConfig cfg = GlassConfig.get();

		renderProximityEdge(graphics, screenW, screenH);
		renderActiveModePills(graphics, font, cfg);
		renderScannerCard(graphics, font, screenW, cfg);
		renderSilkWarning(graphics, font, screenW, screenH);
	}

	private static void renderProximityEdge(GuiGraphicsExtractor g, int w, int h) {
		float alpha = GlassState.getProximityAlpha();
		if (alpha < 0.04f) return;

		int a = Math.min(130, Math.round(alpha * 115));
		int color = (a << 24) | 0x6EE7FF;
		int thickness = 2;
		g.fill(0, 0, w, thickness, color);
		g.fill(0, h - thickness, w, h, color);
		g.fill(0, thickness, thickness, h - thickness, color);
		g.fill(w - thickness, thickness, w, h - thickness, color);
	}

	private static void renderActiveModePills(GuiGraphicsExtractor g, Font font, GlassConfig cfg) {
		List<String> pills = new ArrayList<>();
		if (GlassState.isGhostMode()) pills.add("GHOST X-RAY");
		if (GlassState.isZooming()) pills.add(String.format("OPTICAL ZOOM %.1fx", GlassState.getZoomMultiplier()));
		if (cfg.neonBlueprintMode) pills.add("BLUEPRINT");
		if (cfg.oneWayMirror) pills.add("ONE-WAY MIRROR");
		if (GlassState.isRainShimmerActive()) pills.add("RAIN SHIMMER");
		if (GlassState.isNightContrastActive()) pills.add("NIGHT CONTRAST");

		if (pills.isEmpty()) return;

		int x = 8;
		int y = 8;
		for (String pill : pills) {
			int tw = font.width(pill);
			g.fill(x, y, x + tw + 10, y + 14, 0xA8101826);
			g.outline(x, y, tw + 10, 14, 0xCC5CE1E6);
			g.text(font, pill, x + 5, y + 3, 0xFFE6FAFF, false);
			y += 17;
		}
	}

	private static void renderScannerCard(GuiGraphicsExtractor g, Font font, int screenW, GlassConfig cfg) {
		if (!cfg.glassScannerHud || !GlassState.hasScannerTarget()) return;

		String title = GlassState.getLastBlockLabel();
		String cluster = "Cluster: " + GlassState.getLastClusterSize() + (GlassState.getLastClusterSize() >= 256 ? "+" : "") + " blocks";
		String light = "Light Behind: " + GlassState.getLastLightBehind() + "/15";
		String silk = GlassState.isLastSilkSafe() ? "Silk Touch: SAFE" : "Silk Touch: MISSING";

		int width = Math.max(
			Math.max(font.width(title), font.width(cluster)),
			Math.max(font.width(light), font.width(silk))
		) + 16;
		int height = 50;
		int x = screenW - width - 8;
		int y = 8;

		g.fill(x, y, x + width, y + height, 0xB40E1724);
		g.outline(x, y, width, height, 0xCC5CE1E6);

		g.text(font, title, x + 8, y + 6, 0xFF7BE8FF, false);
		g.text(font, cluster, x + 8, y + 17, 0xFFE2E8F0, false);
		g.text(font, light, x + 8, y + 28, 0xFFCBD5E1, false);
		g.text(font, silk, x + 8, y + 39, GlassState.isLastSilkSafe() ? 0xFF4ADE80 : 0xFFF87171, false);
	}

	private static void renderSilkWarning(GuiGraphicsExtractor g, Font font, int screenW, int screenH) {
		int ticks = GlassState.getSilkWarnTicks();
		if (ticks <= 0) return;

		String msg = "Silk Touch Guard: Hold a Silk Touch tool (or sneak if allowed)";
		int tw = font.width(msg);
		int x = (screenW - tw) / 2;
		int y = screenH - 64;
		g.fill(x - 8, y - 4, x + tw + 8, y + 13, 0xCC3B1117);
		g.outline(x - 8, y - 4, tw + 16, 17, 0xFFFF6B6B);
		g.text(font, msg, x, y, 0xFFFFD6D6, false);
	}
}
