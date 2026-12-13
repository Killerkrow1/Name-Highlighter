package net.killerkrow.namehighlighter.config;

import eu.midnightdust.lib.config.MidnightConfig;

public class CrosshairNameConfig extends MidnightConfig {
    public static final String CONFIG = "config";

    @Entry(category = CONFIG, name="Nametag Visibility?") public static boolean showNametags = false;
    // Example for a boolean option
}