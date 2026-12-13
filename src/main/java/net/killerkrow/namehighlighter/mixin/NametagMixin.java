package net.killerkrow.namehighlighter.mixin;

import net.killerkrow.namehighlighter.config.CrosshairNameConfig;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityRenderer.class)
public abstract class NametagMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/PlayerLikeEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void hideVanillaNametag(PlayerLikeEntity entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(CrosshairNameConfig.showNametags);
    }
}