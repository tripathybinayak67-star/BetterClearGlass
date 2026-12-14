package io.betterclearglass;

import io.betterclearglass.config.GlassConfig;
import io.betterclearglass.input.GlassKeybinds;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BetterClearGlass implements ClientModInitializer {
	public static final String MOD_ID = "betterclearglass";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		GlassConfig.load();
		GlassKeybinds.init();
		LOG.info("BetterClearGlass initialized (preset={})", GlassConfig.get().activePreset);
	}
}
