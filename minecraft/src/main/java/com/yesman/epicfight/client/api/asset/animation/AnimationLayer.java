package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.animation.AnimationDriver;
import com.yesman.epicfight.api.asset.animation.Animator;
import com.yesman.epicfight.core.math.model.FiniteStateMachine;

/// Each animation layer has independent playing sequence and
/// total pose in determined by blending each layer in [Animator]
///
/// Specifically used on combining lower & upper body poses for
/// aiming, blocking shields, etc.
public final class AnimationLayer {
    private final AnimationDriver animDriver;

    public AnimationLayer(final AnimationDriver animDriver) {
        this.animDriver = animDriver;
    }

    public void tick() {
        // tick if the driver is state machine
        if (animDriver instanceof AnimationStateMachine<?> animStateMachine) {
            animStateMachine.tick();
        }
    }

    public void update(final float frameTime) {
        animDriver.update(frameTime);
    }

    /// Returns the root driver of this layer
    public AnimationDriver getRootDriver() {
        return animDriver;
    }
}
