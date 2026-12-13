package net.killerkrow.namehighlighter;

import net.fabricmc.api.ClientModInitializer;
import net.killerkrow.namehighlighter.util.CrosshairHudRenderer;
import net.killerkrow.namehighlighter.util.ModNetworking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NameHighlighterClient implements ClientModInitializer {
    public static final Map<UUID, String> CLIENT_NAMES = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ModNetworking.registerClientNetworking();
        CrosshairHudRenderer.register();
    }
}