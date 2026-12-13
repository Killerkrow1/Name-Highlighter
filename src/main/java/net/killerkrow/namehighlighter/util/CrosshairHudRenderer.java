package net.killerkrow.namehighlighter.util;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class CrosshairHudRenderer {
    public static void register() {
        HudRenderCallback.EVENT.register((DrawContext context, float tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            HitResult hit = client.crosshairTarget;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                EntityHitResult entityHit = (EntityHitResult) hit;
                if (entityHit.getEntity() instanceof PlayerEntity targetPlayer) {
                    String customName = ModNetworking.CLIENT_NAMES.get(targetPlayer.getUuid());
                    Text displayText = customName != null
                            ? Text.literal(customName)
                            : targetPlayer.getName();

                    TextRenderer renderer = client.textRenderer;
                    int screenWidth = client.getWindow().getScaledWidth();
                    int screenHeight = client.getWindow().getScaledHeight();

                    int textWidth = renderer.getWidth(displayText);
                    int x = (screenWidth - textWidth) / 2;
                    int y = (screenHeight / 2) + 12;

                    context.drawTextWithShadow(renderer, displayText, x, y, 0xFFFFFF);
                }
            }
        });
    }
}