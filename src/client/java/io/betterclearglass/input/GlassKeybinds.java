package io.betterclearglass.input;

import com.mojang.blaze3d.platform.InputConstants;
import io.betterclearglass.BetterClearGlass;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class GlassKeybinds {
	public static KeyMapping.Category CATEGORY;
	public static KeyMapping OPEN_CONFIG;
	public static KeyMapping GLASS_ZOOM;
	public static KeyMapping GHOST_XRAY;
	public static KeyMapping CYCLE_PRESET;
	public static KeyMapping TOGGLE_SCANNER;

	private static boolean initialized = false;

	private GlassKeybinds() {}

	public static void init() {
		if (initialized) return;
		initialized = true;
		CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BetterClearGlass.MOD_ID, "main"));
		OPEN_CONFIG = new KeyMapping("key.betterclearglass.config", InputConstants.KEY_G, CATEGORY);
		GLASS_ZOOM = new KeyMapping("key.betterclearglass.zoom", InputConstants.KEY_V, CATEGORY);
		GHOST_XRAY = new KeyMapping("key.betterclearglass.ghost", InputConstants.KEY_X, CATEGORY);
		CYCLE_PRESET = new KeyMapping("key.betterclearglass.preset", InputConstants.KEY_B, CATEGORY);
		TOGGLE_SCANNER = new KeyMapping("key.betterclearglass.scanner", InputConstants.KEY_K, CATEGORY);
	}

	public static KeyMapping[] all() {
		init();
		return new KeyMapping[] {
			OPEN_CONFIG,
			GLASS_ZOOM,
			GHOST_XRAY,
			CYCLE_PRESET,
			TOGGLE_SCANNER
		};
	}
}
