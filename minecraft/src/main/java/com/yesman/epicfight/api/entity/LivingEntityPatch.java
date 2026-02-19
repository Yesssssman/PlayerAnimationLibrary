package com.yesman.epicfight.api.entity;

import com.yesman.epicfight.api.asset.animation.Animator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public interface LivingEntityPatch<T extends Entity> {
    T getOriginal();

    Level getLevel();

    Animator getAnimator();

    default boolean isLogicalClient() {
        return getLevel().isClientSide();
    }
}
