package net.killerkrow.namehighlighter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.killerkrow.namehighlighter.util.SyncCrosshairNamesPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NameHighlighterClient implements ClientModInitializer {
    public static final Map<UUID, String> CLIENT_NAMES = new HashMap<>();

    @Override
    public void onInitializeClient() {
        //receive names from serber
        ClientPlayNetworking.registerGlobalReceiver(SyncCrosshairNamesPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                CLIENT_NAMES.clear();
                CLIENT_NAMES.putAll(payload.names());
            });
        });

        // Renders under the crosshair
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            HitResult hit = client.crosshairTarget;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                EntityHitResult entityHit = (EntityHitResult) hit;
                if (entityHit.getEntity() instanceof PlayerEntity targetPlayer) {
                    if (targetPlayer.isInvisibleTo(client.player)) return;

                    String customRaw = CLIENT_NAMES.get(targetPlayer.getUuid());
                    Text displayText = (customRaw != null)
                            ? Text.literal(customRaw.replace('&', '§'))
                            : targetPlayer.getName();

                    int screenWidth = drawContext.getScaledWindowWidth();
                    int screenHeight = drawContext.getScaledWindowHeight();

                    int x = screenWidth / 2;
                    int y = (screenHeight / 2) + 12;

                    drawContext.drawCenteredTextWithShadow(client.textRenderer, displayText, x, y, 0xFFFFFF);
                }
            }
        });
    }
}