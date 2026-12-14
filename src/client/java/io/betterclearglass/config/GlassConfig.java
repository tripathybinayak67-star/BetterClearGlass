package io.betterclearglass.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.betterclearglass.BetterClearGlass;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GlassConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
		.getConfigDir()
		.resolve("betterclearglass.json");

	private static GlassConfig instance = new GlassConfig();

	public boolean removeGlassBorders = true;
	public boolean removeStainedGlassBorders = true;
	public boolean removeTintedGlassBorders = true;
	public boolean removeIceBorders = true;
	public boolean removeGlassPaneBorders = true;
	public int borderThickness = 1;
	public float borderFadeStrength = 1.0f;
	public boolean scrubInnerStreaks = true;

	public float clearGlassOpacity = 0.25f;
	public float stainedGlassOpacity = 0.65f;
	public float tintedGlassOpacity = 0.55f;
	public float iceOpacity = 0.72f;

	public boolean crossBlockSeamless = true;
	public boolean paneToBlockSeamless = true;
	public boolean deepFreezeIceSuite = true;
	public boolean microCornerGlint = true;
	public float cornerGlintAlpha = 0.35f;

	public boolean zoomPiercesGlass = true;
	public float defaultZoomMultiplier = 3.0f;
	public boolean aquariumMode = true;
	public float aquariumFogMultiplier = 4.5f;
	public boolean oneWayMirror = false;
	public int oneWayLightThreshold = 10;
	public boolean antiWalkInProximity = true;
	public float proximityRadius = 2.5f;
	public boolean nightContrastTint = false;

	public ColorTheme colorTheme = ColorTheme.NONE;
	public boolean prismaticEdgeShimmer = false;
	public boolean dynamicFrostEdges = false;
	public boolean raindropShimmer = true;
	public boolean tintedLightLockOverlay = false;
	public boolean enhanceMiningCracks = true;
	public boolean neonBlueprintMode = false;
	public int blueprintColor = 0x38E8FF;

	public SilkTouchGuard silkTouchGuard = SilkTouchGuard.WARN;
	public boolean glassScannerHud = true;
	public boolean autoHotReload = true;
	public Preset activePreset = Preset.VANILLA_CLEAN;

	public enum ColorTheme {
		NONE("Vanilla"),
		NORDIC_FROST("Nordic Frost"),
		WARM_AMBER("Warm Amber"),
		OBSIDIAN_SMOKE("Obsidian Smoke"),
		EMERALD_LAB("Emerald Lab"),
		PRISM_SHIFT("Prism Shift");

		public final String label;

		ColorTheme(String label) {
			this.label = label;
		}

		public ColorTheme next() {
			ColorTheme[] vals = values();
			return vals[(ordinal() + 1) % vals.length];
		}
	}

	public enum SilkTouchGuard {
		OFF("Off"),
		WARN("HUD Warn"),
		SNEAK_OVERRIDE("Sneak to Break"),
		STRICT_BLOCK("Block Break");

		public final String label;

		SilkTouchGuard(String label) {
			this.label = label;
		}

		public SilkTouchGuard next() {
			SilkTouchGuard[] vals = values();
			return vals[(ordinal() + 1) % vals.length];
		}
	}

	public enum Preset {
		VANILLA_CLEAN("Vanilla Clean"),
		ULTRA_INVISIBLE("Ultra Invisible"),
		ARCHITECT_BLUEPRINT("Architect Blueprint"),
		AQUARIUM_DOME("Aquarium Dome"),
		ARCTIC_FROST("Arctic Frost"),
		PRISMATIC_CHAOS("Prismatic Chaos");

		public final String label;

		Preset(String label) {
			this.label = label;
		}

		public Preset next() {
			Preset[] vals = values();
			return vals[(ordinal() + 1) % vals.length];
		}
	}

	public static GlassConfig get() {
		return instance;
	}

	public void applyPreset(Preset preset) {
		this.activePreset = preset;
		switch (preset) {
			case VANILLA_CLEAN -> {
				removeGlassBorders = true;
				removeStainedGlassBorders = true;
				removeTintedGlassBorders = true;
				removeIceBorders = true;
				removeGlassPaneBorders = true;
				borderThickness = 1;
				borderFadeStrength = 1.0f;
				scrubInnerStreaks = true;
				clearGlassOpacity = 0.25f;
				stainedGlassOpacity = 0.65f;
				tintedGlassOpacity = 0.55f;
				iceOpacity = 0.72f;
				crossBlockSeamless = true;
				paneToBlockSeamless = true;
				microCornerGlint = true;
				cornerGlintAlpha = 0.35f;
				colorTheme = ColorTheme.NONE;
				prismaticEdgeShimmer = false;
				dynamicFrostEdges = false;
				neonBlueprintMode = false;
				tintedLightLockOverlay = false;
				oneWayMirror = false;
			}
			case ULTRA_INVISIBLE -> {
				removeGlassBorders = true;
				removeStainedGlassBorders = true;
				removeTintedGlassBorders = true;
				removeIceBorders = true;
				removeGlassPaneBorders = true;
				borderThickness = 2;
				borderFadeStrength = 1.0f;
				scrubInnerStreaks = true;
				clearGlassOpacity = 0.04f;
				stainedGlassOpacity = 0.28f;
				tintedGlassOpacity = 0.30f;
				iceOpacity = 0.35f;
				crossBlockSeamless = true;
				paneToBlockSeamless = true;
				microCornerGlint = false;
				antiWalkInProximity = true;
				colorTheme = ColorTheme.NONE;
				prismaticEdgeShimmer = false;
				dynamicFrostEdges = false;
				neonBlueprintMode = false;
			}
			case ARCHITECT_BLUEPRINT -> {
				removeGlassBorders = true;
				removeStainedGlassBorders = true;
				removeIceBorders = true;
				scrubInnerStreaks = true;
				clearGlassOpacity = 0.12f;
				stainedGlassOpacity = 0.35f;
				iceOpacity = 0.45f;
				neonBlueprintMode = true;
				blueprintColor = 0x38E8FF;
				tintedLightLockOverlay = true;
				glassScannerHud = true;
				prismaticEdgeShimmer = false;
				dynamicFrostEdges = false;
				colorTheme = ColorTheme.NONE;
			}
			case AQUARIUM_DOME -> {
				removeGlassBorders = true;
				removeStainedGlassBorders = true;
				removeIceBorders = true;
				scrubInnerStreaks = true;
				clearGlassOpacity = 0.10f;
				stainedGlassOpacity = 0.40f;
				iceOpacity = 0.50f;
				crossBlockSeamless = true;
				aquariumMode = true;
				aquariumFogMultiplier = 6.0f;
				microCornerGlint = true;
				cornerGlintAlpha = 0.22f;
				colorTheme = ColorTheme.NORDIC_FROST;
				neonBlueprintMode = false;
				prismaticEdgeShimmer = false;
			}
			case ARCTIC_FROST -> {
				removeGlassBorders = true;
				removeIceBorders = true;
				deepFreezeIceSuite = true;
				scrubInnerStreaks = true;
				clearGlassOpacity = 0.28f;
				iceOpacity = 0.65f;
				dynamicFrostEdges = true;
				colorTheme = ColorTheme.NORDIC_FROST;
				neonBlueprintMode = false;
				prismaticEdgeShimmer = false;
			}
			case PRISMATIC_CHAOS -> {
				removeGlassBorders = true;
				removeStainedGlassBorders = true;
				removeIceBorders = true;
				scrubInnerStreaks = true;
				clearGlassOpacity = 0.22f;
				stainedGlassOpacity = 0.60f;
				prismaticEdgeShimmer = true;
				colorTheme = ColorTheme.PRISM_SHIFT;
				neonBlueprintMode = false;
				dynamicFrostEdges = false;
			}
		}
		save();
	}

	public int textureFingerprint() {
		int h = 17;
		h = 31 * h + (removeGlassBorders ? 1 : 0);
		h = 31 * h + (removeStainedGlassBorders ? 1 : 0);
		h = 31 * h + (removeTintedGlassBorders ? 1 : 0);
		h = 31 * h + (removeIceBorders ? 1 : 0);
		h = 31 * h + (removeGlassPaneBorders ? 1 : 0);
		h = 31 * h + borderThickness;
		h = 31 * h + Float.floatToIntBits(borderFadeStrength);
		h = 31 * h + (scrubInnerStreaks ? 1 : 0);
		h = 31 * h + Float.floatToIntBits(clearGlassOpacity);
		h = 31 * h + Float.floatToIntBits(stainedGlassOpacity);
		h = 31 * h + Float.floatToIntBits(tintedGlassOpacity);
		h = 31 * h + Float.floatToIntBits(iceOpacity);
		h = 31 * h + (deepFreezeIceSuite ? 1 : 0);
		h = 31 * h + (microCornerGlint ? 1 : 0);
		h = 31 * h + Float.floatToIntBits(cornerGlintAlpha);
		h = 31 * h + colorTheme.ordinal();
		h = 31 * h + (prismaticEdgeShimmer ? 1 : 0);
		h = 31 * h + (dynamicFrostEdges ? 1 : 0);
		h = 31 * h + (tintedLightLockOverlay ? 1 : 0);
		h = 31 * h + (enhanceMiningCracks ? 1 : 0);
		h = 31 * h + (neonBlueprintMode ? 1 : 0);
		h = 31 * h + blueprintColor;
		return h;
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			save();
			return;
		}
		try {
			String raw = Files.readString(CONFIG_PATH);
			GlassConfig loaded = GSON.fromJson(raw, GlassConfig.class);
			if (loaded != null) {
				if (loaded.colorTheme == null) loaded.colorTheme = ColorTheme.NONE;
				if (loaded.silkTouchGuard == null) loaded.silkTouchGuard = SilkTouchGuard.WARN;
				if (loaded.activePreset == null) loaded.activePreset = Preset.VANILLA_CLEAN;
				instance = loaded;
			}
		} catch (Exception e) {
			BetterClearGlass.LOG.warn("Failed to read betterclearglass.json, falling back to defaults", e);
			instance = new GlassConfig();
		}
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(instance));
		} catch (IOException e) {
			BetterClearGlass.LOG.error("Failed to save betterclearglass.json", e);
		}
	}
}
