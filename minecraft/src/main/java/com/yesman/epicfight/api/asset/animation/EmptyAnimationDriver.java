package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.core.asset.animation.Pose;
import org.jspecify.annotations.Nullable;

/// Stub driver for special purposes
public final class EmptyAnimationDriver implements AnimationDriver {
    @Override
    public Pose getPose() {
        return Pose.EMPTY_POSE;
    }

    @Override
    public @Nullable PlayableAnimation getLoadedAnimation() {
        return null;
    }

    @Override
    public void update(float frameTime) {
    }

    @Override
    public float getTime() {
        return 0.0F;
    }

    @Override
    public void start() {
    }

    @Override
    public void terminate() {
    }

    @Override
    public float getWeight() {
        return 0;
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
