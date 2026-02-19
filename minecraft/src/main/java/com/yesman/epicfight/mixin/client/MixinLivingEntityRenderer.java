package com.yesman.epicfight.mixin.client;

import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.asset.animation.Pose;
import com.yesman.epicfight.mixinaccessor.client.LivingEntityRenderStateAccessor;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState> {
    @Inject(
        at = @At(
            value = "HEAD"
        ),
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"
    )
    private void extractRenderState(final T entity, final S state, final float partialTick, CallbackInfo callbackInfo) {
        if (entity instanceof Player) {
            ((LivingEntityRenderStateAccessor)state).epicfight$setPose(((LivingEntityPatch<?>)entity).getAnimator().getPose());
        } else {
            ((LivingEntityRenderStateAccessor)state).epicfight$setPose(Pose.EMPTY_POSE);
        }
    }
}
