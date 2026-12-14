package io.betterclearglass.gui;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.render.GlassState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

public class ConfigScreen extends Screen {
	private final Screen parent;
	private int activeTab = 0;
	private int initialTextureHash;

	private static final String[] TABS = {
		"Clarity",
		"Vision",
		"Creative",
		"Tools & Presets"
	};

	public ConfigScreen(Screen parent) {
		super(Component.translatable("screen.betterclearglass.title"));
		this.parent = parent;
		this.initialTextureHash = GlassConfig.get().textureFingerprint();
	}

	@Override
	protected void init() {
		clearWidgets();
		GlassConfig cfg = GlassConfig.get();

		int tabWidth = 100;
		int totalTabW = TABS.length * (tabWidth + 4) - 4;
		int tabStartX = (width - totalTabW) / 2;
		int tabY = 26;

		for (int i = 0; i < TABS.length; i++) {
			final int idx = i;
			String label = (i == activeTab ? "[ " : "") + TABS[i] + (i == activeTab ? " ]" : "");
			addRenderableWidget(Button.builder(Component.literal(label), b -> {
				activeTab = idx;
				init();
			}).bounds(tabStartX + i * (tabWidth + 4), tabY, tabWidth, 20).build());
		}

		int leftX = width / 2 - 155;
		int rightX = width / 2 + 5;
		int rowY = 58;
		int rowStep = 24;

		switch (activeTab) {
			case 0 -> buildClarityTab(cfg, leftX, rightX, rowY, rowStep);
			case 1 -> buildVisionTab(cfg, leftX, rightX, rowY, rowStep);
			case 2 -> buildCreativeTab(cfg, leftX, rightX, rowY, rowStep);
			case 3 -> buildToolsAndPresetsTab(cfg, leftX, rightX, rowY, rowStep);
		}

		int footerY = height - 28;
		addRenderableWidget(Button.builder(Component.literal("Reload Textures"), b -> {
			GlassConfig.save();
			initialTextureHash = cfg.textureFingerprint();
			Minecraft.getInstance().reloadResourcePacks();
		}).bounds(width / 2 - 155, footerY, 148, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Save & Close"), b -> onClose())
			.bounds(width / 2 + 7, footerY, 148, 20).build());
	}

	private void buildClarityTab(GlassConfig cfg, int lx, int rx, int y, int step) {
		addToggle(lx, y, "Clear Glass Borders", () -> cfg.removeGlassBorders, v -> cfg.removeGlassBorders = v);
		addToggle(rx, y, "Stained Glass Borders", () -> cfg.removeStainedGlassBorders, v -> cfg.removeStainedGlassBorders = v);

		addToggle(lx, y + step, "Tinted Glass Borders", () -> cfg.removeTintedGlassBorders, v -> cfg.removeTintedGlassBorders = v);
		addToggle(rx, y + step, "Ice & Deep Freeze", () -> cfg.removeIceBorders, v -> cfg.removeIceBorders = v);

		addToggle(lx, y + step * 2, "Scrub Inner Streaks", () -> cfg.scrubInnerStreaks, v -> cfg.scrubInnerStreaks = v);
		addToggle(rx, y + step * 2, "Cross-Block Culling", () -> cfg.crossBlockSeamless, v -> cfg.crossBlockSeamless = v);

		addToggle(lx, y + step * 3, "Pane-to-Block Seamless", () -> cfg.paneToBlockSeamless, v -> cfg.paneToBlockSeamless = v);
		addToggle(rx, y + step * 3, "Micro Corner Glint", () -> cfg.microCornerGlint, v -> cfg.microCornerGlint = v);

		addPercentSlider(lx, y + step * 4, "Clear Opacity", cfg.clearGlassOpacity, v -> cfg.clearGlassOpacity = (float) v);
		addPercentSlider(rx, y + step * 4, "Stained Opacity", cfg.stainedGlassOpacity, v -> cfg.stainedGlassOpacity = (float) v);

		addPercentSlider(lx, y + step * 5, "Ice Opacity", cfg.iceOpacity, v -> cfg.iceOpacity = (float) v);
		addPercentSlider(rx, y + step * 5, "Border Fade", cfg.borderFadeStrength, v -> cfg.borderFadeStrength = (float) v);
	}

	private void buildVisionTab(GlassConfig cfg, int lx, int rx, int y, int step) {
		addToggle(lx, y, "Zoom Pierces Glass", () -> cfg.zoomPiercesGlass, v -> cfg.zoomPiercesGlass = v);
		addToggle(rx, y, "Aquarium Water Clarity", () -> cfg.aquariumMode, v -> cfg.aquariumMode = v);

		addToggle(lx, y + step, "One-Way Mirror Mode", () -> cfg.oneWayMirror, v -> cfg.oneWayMirror = v);
		addToggle(rx, y + step, "Anti-Walk-In Proximity", () -> cfg.antiWalkInProximity, v -> cfg.antiWalkInProximity = v);

		addToggle(lx, y + step * 2, "Night Contrast Tint", () -> cfg.nightContrastTint, v -> cfg.nightContrastTint = v);
		addToggle(rx, y + step * 2, "Raindrop Shimmer", () -> cfg.raindropShimmer, v -> cfg.raindropShimmer = v);

		addPercentSlider(lx, y + step * 3, "Zoom Base", (cfg.defaultZoomMultiplier - 1.5f) / 6.5f,
			v -> cfg.defaultZoomMultiplier = 1.5f + (float) (v * 6.5));
		addPercentSlider(rx, y + step * 3, "Aquarium Clarity", (cfg.aquariumFogMultiplier - 1.0f) / 7.0f,
			v -> cfg.aquariumFogMultiplier = 1.0f + (float) (v * 7.0));

		addPercentSlider(lx, y + step * 4, "Corner Glint Alpha", cfg.cornerGlintAlpha, v -> cfg.cornerGlintAlpha = (float) v);
		addPercentSlider(rx, y + step * 4, "Tinted Opacity", cfg.tintedGlassOpacity, v -> cfg.tintedGlassOpacity = (float) v);
	}

	private void buildCreativeTab(GlassConfig cfg, int lx, int rx, int y, int step) {
		addRenderableWidget(Button.builder(Component.literal("Theme: " + cfg.colorTheme.label), b -> {
			cfg.colorTheme = cfg.colorTheme.next();
			b.setMessage(Component.literal("Theme: " + cfg.colorTheme.label));
		}).bounds(lx, y, 150, 20).build());

		addToggle(rx, y, "Prismatic Edge Shimmer", () -> cfg.prismaticEdgeShimmer, v -> cfg.prismaticEdgeShimmer = v);

		addToggle(lx, y + step, "Dynamic Frost Edges", () -> cfg.dynamicFrostEdges, v -> cfg.dynamicFrostEdges = v);
		addToggle(rx, y + step, "Neon Blueprint Mode", () -> cfg.neonBlueprintMode, v -> cfg.neonBlueprintMode = v);

		addToggle(lx, y + step * 2, "Tinted Light-Lock", () -> cfg.tintedLightLockOverlay, v -> cfg.tintedLightLockOverlay = v);
		addToggle(rx, y + step * 2, "Boost Mining Cracks", () -> cfg.enhanceMiningCracks, v -> cfg.enhanceMiningCracks = v);

		addToggle(lx, y + step * 3, "Deep Freeze Ice Suite", () -> cfg.deepFreezeIceSuite, v -> cfg.deepFreezeIceSuite = v);
		addRenderableWidget(Button.builder(Component.literal("Border Depth: " + cfg.borderThickness + "px"), b -> {
			cfg.borderThickness = cfg.borderThickness == 1 ? 2 : 1;
			b.setMessage(Component.literal("Border Depth: " + cfg.borderThickness + "px"));
		}).bounds(rx, y + step * 3, 150, 20).build());
	}

	private void buildToolsAndPresetsTab(GlassConfig cfg, int lx, int rx, int y, int step) {
		addRenderableWidget(Button.builder(Component.literal("Silk Guard: " + cfg.silkTouchGuard.label), b -> {
			cfg.silkTouchGuard = cfg.silkTouchGuard.next();
			b.setMessage(Component.literal("Silk Guard: " + cfg.silkTouchGuard.label));
		}).bounds(lx, y, 150, 20).build());

		addToggle(rx, y, "Glass Scanner HUD", () -> cfg.glassScannerHud, v -> cfg.glassScannerHud = v);
		addToggle(lx, y + step, "Auto Hot-Reload", () -> cfg.autoHotReload, v -> cfg.autoHotReload = v);

		GlassConfig.Preset[] presets = GlassConfig.Preset.values();
		for (int i = 0; i < presets.length; i++) {
			final GlassConfig.Preset p = presets[i];
			int px = (i % 2 == 0) ? lx : rx;
			int py = y + step * (2 + i / 2);
			String tag = (cfg.activePreset == p ? "* " : "") + p.label;
			addRenderableWidget(Button.builder(Component.literal(tag), b -> {
				cfg.applyPreset(p);
				init();
			}).bounds(px, py, 150, 20).build());
		}
	}

	private void addToggle(int x, int y, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
		addRenderableWidget(Button.builder(Component.literal(label + ": " + (getter.getAsBoolean() ? "ON" : "OFF")), b -> {
			boolean next = !getter.getAsBoolean();
			setter.accept(next);
			b.setMessage(Component.literal(label + ": " + (next ? "ON" : "OFF")));
		}).bounds(x, y, 150, 20).build());
	}

	private void addPercentSlider(int x, int y, String label, double initial, DoubleConsumer setter) {
		double clamped = Math.max(0.0, Math.min(1.0, initial));
		addRenderableWidget(new PercentSlider(x, y, 150, 20, label, clamped, setter));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		graphics.fill(0, 0, width, height, 0xAA0B1220);
		graphics.text(font, title, (width - font.width(title)) / 2, 10, 0xFF7BE8FF, false);
		super.extractRenderState(graphics);
	}

	@Override
	public void onClose() {
		GlassConfig cfg = GlassConfig.get();
		GlassConfig.save();
		Minecraft mc = Minecraft.getInstance();
		if (cfg.autoHotReload && cfg.textureFingerprint() != initialTextureHash) {
			mc.reloadResourcePacks();
		} else {
			GlassState.rebuildVisibleChunks(mc);
		}
		mc.gui.setScreen(parent);
	}

	private static final class PercentSlider extends AbstractSliderButton {
		private final String label;
		private final DoubleConsumer onChange;

		PercentSlider(int x, int y, int w, int h, String label, double initial, DoubleConsumer onChange) {
			super(x, y, w, h, Component.empty(), initial);
			this.label = label;
			this.onChange = onChange;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(label + ": " + Math.round(value * 100) + "%"));
		}

		@Override
		protected void applyValue() {
			onChange.accept(value);
		}
	}
}
