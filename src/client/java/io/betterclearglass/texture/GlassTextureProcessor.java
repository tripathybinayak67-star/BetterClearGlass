package io.betterclearglass.texture;

import com.mojang.blaze3d.platform.NativeImage;
import io.betterclearglass.config.GlassConfig;
import net.minecraft.resources.Identifier;

public final class GlassTextureProcessor {
	private GlassTextureProcessor() {}

	public enum SurfaceKind {
		NONE,
		CLEAR_GLASS,
		STAINED_GLASS,
		TINTED_GLASS,
		GLASS_PANE_TOP,
		ICE,
		DESTROY_STAGE
	}

	public static SurfaceKind classify(Identifier id) {
		if (id == null) return SurfaceKind.NONE;
		String path = id.getPath();
		if (path.startsWith("block/destroy_stage_")) {
			return SurfaceKind.DESTROY_STAGE;
		}
		if (!path.startsWith("block/")) {
			return SurfaceKind.NONE;
		}
		String name = path.substring("block/".length());

		if (name.equals("glass")) return SurfaceKind.CLEAR_GLASS;
		if (name.equals("tinted_glass")) return SurfaceKind.TINTED_GLASS;
		if (name.endsWith("_stained_glass")) return SurfaceKind.STAINED_GLASS;
		if (name.equals("glass_pane_top") || name.endsWith("_stained_glass_pane_top")) {
			return SurfaceKind.GLASS_PANE_TOP;
		}
		if (name.equals("ice")
			|| name.equals("packed_ice")
			|| name.equals("blue_ice")
			|| name.startsWith("frosted_ice")) {
			return SurfaceKind.ICE;
		}
		if (GlassConfig.get().deepFreezeIceSuite
			&& (name.equals("brittle_ice")
				|| name.equals("packed_ice_bricks")
				|| name.equals("chiseled_packed_ice"))) {
			return SurfaceKind.ICE;
		}
		return SurfaceKind.NONE;
	}

	public static void process(Identifier id, NativeImage image) {
		if (image == null) return;
		SurfaceKind kind = classify(id);
		if (kind == SurfaceKind.NONE) return;

		GlassConfig cfg = GlassConfig.get();
		if (kind == SurfaceKind.DESTROY_STAGE) {
			if (cfg.enhanceMiningCracks) {
				boostMiningCracks(image);
			}
			return;
		}

		if (!shouldModify(kind, cfg)) return;

		int w = image.getWidth();
		int h = image.getHeight();
		if (w < 4 || h < 4) return;

		if (cfg.neonBlueprintMode && kind != SurfaceKind.GLASS_PANE_TOP) {
			applyBlueprintWireframe(image, w, h, cfg.blueprintColor);
			return;
		}

		int borderDepth = Math.max(1, Math.min(2, cfg.borderThickness));
		int innerSample = sampleInteriorColor(image, w, h, borderDepth);
		int sampleR = (innerSample >> 16) & 0xFF;
		int sampleG = (innerSample >> 8) & 0xFF;
		int sampleB = innerSample & 0xFF;

		float targetOpacity = opacityFor(kind, cfg);

		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int abgr = image.getPixel(x, y);
				int a = (abgr >>> 24) & 0xFF;
				int b = (abgr >>> 16) & 0xFF;
				int g = (abgr >>> 8) & 0xFF;
				int r = abgr & 0xFF;

				boolean onEdge = x < borderDepth || y < borderDepth
					|| x >= w - borderDepth || y >= h - borderDepth;

				if (onEdge) {
					float keep = 1.0f - clamp01(cfg.borderFadeStrength);
					if (kind == SurfaceKind.CLEAR_GLASS) {
						a = Math.round(a * keep * targetOpacity);
					} else {
						r = lerpInt(sampleR, r, keep);
						g = lerpInt(sampleG, g, keep);
						b = lerpInt(sampleB, b, keep);
						a = Math.round(lerpInt(Math.round(255 * targetOpacity), a, keep));
					}
				} else {
					if (cfg.scrubInnerStreaks && isStreakPixel(kind, r, g, b, a)) {
						if (kind == SurfaceKind.CLEAR_GLASS) {
							a = Math.round(a * 0.12f * targetOpacity);
						} else {
							r = lerpInt(r, sampleR, 0.78f);
							g = lerpInt(g, sampleG, 0.78f);
							b = lerpInt(b, sampleB, 0.78f);
							a = Math.round(a * targetOpacity);
						}
					} else if (kind != SurfaceKind.ICE || targetOpacity < 0.99f) {
						a = Math.round(a * targetOpacity);
					}
				}

				if (cfg.colorTheme != GlassConfig.ColorTheme.NONE && a > 0) {
					int themed = applyColorTheme(r, g, b, x, y, w, h, cfg.colorTheme);
					r = (themed >> 16) & 0xFF;
					g = (themed >> 8) & 0xFF;
					b = themed & 0xFF;
				}

				if (cfg.tintedLightLockOverlay && kind == SurfaceKind.TINTED_GLASS) {
					boolean checker = ((x + y) & 3) == 0;
					if (checker) {
						r = lerpInt(r, 170, 0.45f);
						g = lerpInt(g, 80, 0.45f);
						b = lerpInt(b, 255, 0.55f);
						a = Math.max(a, 130);
					}
				}

				if (cfg.prismaticEdgeShimmer && (x == 0 || y == 0 || x == w - 1 || y == h - 1)) {
					float hue = ((x + y) / (float) (w + h)) % 1.0f;
					int rgb = hsvToRgb(hue, 0.85f, 1.0f);
					r = (rgb >> 16) & 0xFF;
					g = (rgb >> 8) & 0xFF;
					b = rgb & 0xFF;
					a = Math.max(a, 155);
				}

				if (cfg.dynamicFrostEdges && isFrostEdgePixel(x, y, w, h)) {
					r = lerpInt(r, 215, 0.72f);
					g = lerpInt(g, 242, 0.72f);
					b = lerpInt(b, 255, 0.80f);
					a = Math.max(a, 145);
				}

				if (cfg.microCornerGlint && isCornerGlint(x, y, w, h)) {
					r = 235;
					g = 248;
					b = 255;
					a = Math.max(a, Math.round(255 * clamp01(cfg.cornerGlintAlpha)));
				}

				image.setPixel(x, y, packAbgr(a, b, g, r));
			}
		}
	}

	private static boolean shouldModify(SurfaceKind kind, GlassConfig cfg) {
		return switch (kind) {
			case CLEAR_GLASS -> cfg.removeGlassBorders;
			case STAINED_GLASS -> cfg.removeStainedGlassBorders;
			case TINTED_GLASS -> cfg.removeTintedGlassBorders;
			case GLASS_PANE_TOP -> cfg.removeGlassPaneBorders;
			case ICE -> cfg.removeIceBorders;
			default -> false;
		};
	}

	private static float opacityFor(SurfaceKind kind, GlassConfig cfg) {
		return switch (kind) {
			case CLEAR_GLASS, GLASS_PANE_TOP -> clamp01(cfg.clearGlassOpacity);
			case STAINED_GLASS -> clamp01(cfg.stainedGlassOpacity);
			case TINTED_GLASS -> clamp01(cfg.tintedGlassOpacity);
			case ICE -> clamp01(cfg.iceOpacity);
			default -> 1.0f;
		};
	}

	private static int sampleInteriorColor(NativeImage img, int w, int h, int margin) {
		long rSum = 0, gSum = 0, bSum = 0;
		int count = 0;
		for (int y = margin; y < h - margin; y++) {
			for (int x = margin; x < w - margin; x++) {
				int abgr = img.getPixel(x, y);
				int a = (abgr >>> 24) & 0xFF;
				if (a > 24) {
					rSum += abgr & 0xFF;
					gSum += (abgr >>> 8) & 0xFF;
					bSum += (abgr >>> 16) & 0xFF;
					count++;
				}
			}
		}
		if (count == 0) return 0xDCEEFF;
		int r = (int) (rSum / count);
		int g = (int) (gSum / count);
		int b = (int) (bSum / count);
		return (r << 16) | (g << 8) | b;
	}

	private static boolean isStreakPixel(SurfaceKind kind, int r, int g, int b, int a) {
		if (a < 20) return false;
		int lum = (r * 3 + g * 6 + b) / 10;
		if (kind == SurfaceKind.CLEAR_GLASS) {
			return lum > 175 && a > 60;
		}
		if (kind == SurfaceKind.ICE) {
			return lum > 222;
		}
		return lum > 215 && Math.abs(r - g) < 18 && Math.abs(g - b) < 18;
	}

	private static boolean isCornerGlint(int x, int y, int w, int h) {
		return (x == 1 && y == 1) || (x == w - 2 && y == h - 2);
	}

	private static boolean isFrostEdgePixel(int x, int y, int w, int h) {
		int dist = Math.min(Math.min(x, w - 1 - x), Math.min(y, h - 1 - y));
		if (dist > 2) return false;
		int hash = (x * 73856093 ^ y * 19349663) & 15;
		return dist == 0 ? hash < 11 : (dist == 1 ? hash < 6 : hash < 3);
	}

	private static void applyBlueprintWireframe(NativeImage image, int w, int h, int rgb) {
		int r = (rgb >> 16) & 0xFF;
		int g = (rgb >> 8) & 0xFF;
		int b = rgb & 0xFF;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				boolean edge = x == 0 || y == 0 || x == w - 1 || y == h - 1;
				boolean centerTick = (x == w / 2 && y == h / 2);
				if (edge) {
					image.setPixel(x, y, packAbgr(230, b, g, r));
				} else if (centerTick) {
					image.setPixel(x, y, packAbgr(110, b, g, r));
				} else {
					image.setPixel(x, y, packAbgr(16, b, g, r));
				}
			}
		}
	}

	private static void boostMiningCracks(NativeImage image) {
		int w = image.getWidth();
		int h = image.getHeight();
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int abgr = image.getPixel(x, y);
				int a = (abgr >>> 24) & 0xFF;
				if (a > 12) {
					int boosted = Math.min(255, (int) (a * 1.45f) + 35);
					int r = Math.min(255, (abgr & 0xFF) + 18);
					int g = Math.min(255, ((abgr >>> 8) & 0xFF) + 22);
					int b = Math.min(255, ((abgr >>> 16) & 0xFF) + 28);
					image.setPixel(x, y, packAbgr(boosted, b, g, r));
				}
			}
		}
	}

	private static int applyColorTheme(int r, int g, int b, int x, int y, int w, int h, GlassConfig.ColorTheme theme) {
		return switch (theme) {
			case NORDIC_FROST -> packRgb(lerpInt(r, 175, 0.45f), lerpInt(g, 228, 0.45f), lerpInt(b, 255, 0.55f));
			case WARM_AMBER -> packRgb(lerpInt(r, 255, 0.45f), lerpInt(g, 198, 0.45f), lerpInt(b, 118, 0.45f));
			case OBSIDIAN_SMOKE -> packRgb(lerpInt(r, 42, 0.55f), lerpInt(g, 38, 0.55f), lerpInt(b, 58, 0.55f));
			case EMERALD_LAB -> packRgb(lerpInt(r, 92, 0.45f), lerpInt(g, 238, 0.45f), lerpInt(b, 176, 0.45f));
			case PRISM_SHIFT -> {
				float hue = ((x * 0.7f + y * 1.1f) / (float) (w + h)) % 1.0f;
				int rgb = hsvToRgb(hue, 0.65f, 0.95f);
				yield packRgb(
					lerpInt(r, (rgb >> 16) & 0xFF, 0.48f),
					lerpInt(g, (rgb >> 8) & 0xFF, 0.48f),
					lerpInt(b, rgb & 0xFF, 0.48f)
				);
			}
			case NONE -> packRgb(r, g, b);
		};
	}

	private static int hsvToRgb(float h, float s, float v) {
		float c = v * s;
		float hp = h * 6.0f;
		float x = c * (1.0f - Math.abs(hp % 2.0f - 1.0f));
		float r1 = 0, g1 = 0, b1 = 0;
		if (hp < 1) { r1 = c; g1 = x; }
		else if (hp < 2) { r1 = x; g1 = c; }
		else if (hp < 3) { g1 = c; b1 = x; }
		else if (hp < 4) { g1 = x; b1 = c; }
		else if (hp < 5) { r1 = x; b1 = c; }
		else { r1 = c; b1 = x; }
		float m = v - c;
		return packRgb(
			Math.round((r1 + m) * 255),
			Math.round((g1 + m) * 255),
			Math.round((b1 + m) * 255)
		);
	}

	private static int packRgb(int r, int g, int b) {
		return ((clamp255(r) & 0xFF) << 16) | ((clamp255(g) & 0xFF) << 8) | (clamp255(b) & 0xFF);
	}

	// NativeImage stores pixels in ABGR byte order
	private static int packAbgr(int a, int b, int g, int r) {
		return ((clamp255(a) & 0xFF) << 24)
			| ((clamp255(b) & 0xFF) << 16)
			| ((clamp255(g) & 0xFF) << 8)
			| (clamp255(r) & 0xFF);
	}

	private static int lerpInt(int a, int b, float t) {
		return Math.round(a + (b - a) * clamp01(t));
	}

	private static float clamp01(float v) {
		return Math.max(0.0f, Math.min(1.0f, v));
	}

	private static int clamp255(int v) {
		return Math.max(0, Math.min(255, v));
	}
}
