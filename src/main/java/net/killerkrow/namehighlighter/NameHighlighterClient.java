package net.killerkrow.namehighlighter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.killerkrow.namehighlighter.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NameHighlighterClient implements ClientModInitializer {
    public static final Map<UUID, Text> CLIENT_NAMES = new HashMap<>();

    @Override
    public void onInitializeClient() {
        //receive names from serber
        ClientPlayNetworking.registerGlobalReceiver(SyncCrosshairNamesPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                CLIENT_NAMES.clear();
                payload.names().forEach((uuid, raw) ->
                        CLIENT_NAMES.put(uuid, NameHighlighter.parseFormattedText(raw))
                );
            });
        });

        //render text under crosshair
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                Identifier.of(NameHighlighter.MOD_ID, "target_player_name"),
                NameHighlighterClient::renderCrosshairName
        );
    }

    private static void renderCrosshairName(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        if (client.crosshairTarget instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof PlayerEntity targetPlayer) {
            //default name if not one set
            Text displayName = CLIENT_NAMES.getOrDefault(targetPlayer.getUuid(), targetPlayer.getName());

            int screenWidth = context.getScaledWindowWidth();
            int screenHeight = context.getScaledWindowHeight();

            int textWidth = client.textRenderer.getWidth(displayName);
            int x = (screenWidth - textWidth) / 2; //center of the screen I think
            int y = (screenHeight / 2) + 12; // pixels below crossbar

            context.drawTextWithShadow(client.textRenderer, displayName, x, y, 0xFFFFFFFF);
        }
    }
}