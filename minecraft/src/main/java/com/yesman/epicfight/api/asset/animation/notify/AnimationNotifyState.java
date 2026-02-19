package com.yesman.epicfight.api.asset.animation.notify;

import com.yesman.epicfight.api.asset.animation.AnimationMontage;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.api.util.side.LogicalSide;
import com.yesman.epicfight.core.math.TimeWindow;
import org.jetbrains.annotations.ApiStatus;

/// A callback instance to execute a task continuously in a time window
///
/// Inspired by Unreal Engine 5 [Notify State](https://dev.epicgames.com/documentation/en-us/unreal-engine/animation-notifies-in-unreal-engine#notifystate)
/// (A special type of animation notify)
public abstract class AnimationNotifyState<T extends LivingEntityPatch<?>> implements Comparable<AnimationNotifyState<?>> {
    protected final LogicalSide logicalSide;

    public AnimationNotifyState(LogicalSide logicalSide) {
        this.logicalSide = logicalSide;
    }

    /// Checks elapsed times and activate notify in condition
    @ApiStatus.Internal @SuppressWarnings("unchecked")
    public final void tryActivate(AnimationMontage owner, LivingEntityPatch<?> entityPatch, TimeWindow timeWindow, float prevElapsedTime, float currentElapsedTime) {
        if (!logicalSide.isEntityOnValidSide(entityPatch.getOriginal())) {
            return;
        }

        try {
            T casted = (T)entityPatch;

            if (prevElapsedTime < timeWindow.from() && timeWindow.from() <= currentElapsedTime) {
                this.onBegin(casted, owner);
            }

            if (timeWindow.from() < currentElapsedTime && prevElapsedTime <= timeWindow.to()) {
                this.onTick(casted, owner, prevElapsedTime, currentElapsedTime);
            }

            if (prevElapsedTime < timeWindow.to() && timeWindow.to() <= currentElapsedTime) {
                this.onEnd(casted, owner);
            }
        } catch(ClassCastException _) {
        }
    }

    /// Called when notify triggered at first. Note that [#onTick] is triggered in the same tick
    public abstract void onBegin(T entityPatch, AnimationMontage owner);

    /// Called in each tick when notify is in time window
    public abstract void onTick(T entityPatch, AnimationMontage owner, float prevElapsedTime, float currentElapsedTime);

    /// Called when the playback time gets through the last time window. Note that [#onTick] is triggered in the same tick
    public abstract void onEnd(T entityPatch, AnimationMontage owner);

    public final LogicalSide logicalSide() {
        return logicalSide;
    }
}
