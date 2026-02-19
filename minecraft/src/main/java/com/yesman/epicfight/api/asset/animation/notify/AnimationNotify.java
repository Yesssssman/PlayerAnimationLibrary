package com.yesman.epicfight.api.asset.animation.notify;

import com.yesman.epicfight.api.asset.animation.AnimationMontage;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.api.util.side.LogicalSide;
import org.jetbrains.annotations.ApiStatus;

/// A callback instance to execute a task once on specific time stamp
///
/// Inspired by Unreal Engine 5 [Animation Notify](https://dev.epicgames.com/documentation/unreal-engine/animation-notifies-in-unreal-engine)
/// system
public abstract class AnimationNotify<T extends LivingEntityPatch<?>> implements Comparable<AnimationNotify<?>> {
    protected final LogicalSide logicalSide;

    public AnimationNotify(LogicalSide logicalSide) {
        this.logicalSide = logicalSide;
    }

    /// Tries activating notify after the logical side validation, receives current and previous elapsed times.
    /// Notify won't be triggered if `entityPatch` is not a assignable from <T>
    @ApiStatus.Internal @SuppressWarnings("unchecked")
    public final void tryActivate(AnimationMontage owner, LivingEntityPatch<?> entityPatch, float prevElapsedTime, float currentElapsedTime) {
        if (!logicalSide.isEntityOnValidSide(entityPatch.getOriginal())) {
            return;
        }

        try {
            this.onNotified((T)entityPatch, owner, prevElapsedTime, currentElapsedTime);
        } catch(ClassCastException _) {
        }
    }

    public LogicalSide logicalSide() {
        return logicalSide;
    }

    /// A task that is executed once an animation playback time reaches the timestamp
    public abstract void onNotified(T entityPatch, AnimationMontage animationMontage, float prevElapsedTime, float currentElapsedTime);
}
