package net.killerkrow.namehighlighter;

import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.killerkrow.namehighlighter.config.CrosshairNameConfig;
import net.killerkrow.namehighlighter.util.*;
import net.minecraft.util.Identifier;

public class NameHighlighter implements ModInitializer {
	public static final String MOD_ID = "namehighlighter";

	@Override
	public void onInitialize() {
		MidnightConfig.init(MOD_ID, CrosshairNameConfig.class);
		CrosshairCommand.register();
		ModNetworking.registerServerNetworking();
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
