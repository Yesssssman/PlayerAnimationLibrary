package com.yesman.epicfight.mixin.client;

import com.yesman.epicfight.core.asset.animation.Pose;
import com.yesman.epicfight.mixinaccessor.client.LivingEntityRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class MixinLivingEntityRenderState implements LivingEntityRenderStateAccessor {
    @Unique @Nullable
    private Pose epicfight$pose;

    @Unique @Override
    public void epicfight$setPose(Pose pose) {
        epicfight$pose = pose;
    }

    @Unique @Override
    public Pose epicfight$getPose() {
        return epicfight$pose;
    }
}
