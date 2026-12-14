package io.betterclearglass.mixin;

import io.betterclearglass.input.GlassKeybinds;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(Options.class)
public class OptionsMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	@Inject(method = "load", at = @At("HEAD"))
	private void betterclearglass$registerKeybinds(CallbackInfo ci) {
		KeyMapping[] custom = GlassKeybinds.all();
		if (keyMappings == null) return;
		for (KeyMapping existing : keyMappings) {
			if (existing == custom[0]) return;
		}
		int oldLen = keyMappings.length;
		KeyMapping[] expanded = Arrays.copyOf(keyMappings, oldLen + custom.length);
		System.arraycopy(custom, 0, expanded, oldLen, custom.length);
		keyMappings = expanded;
	}
}
