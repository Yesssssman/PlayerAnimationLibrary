package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.animation.Pose;

/// A simple playable animation with base playing information defined in [PlayableAnimation]
///
/// Objects exists in resource pack so this doesn't support synchronization between client-server.
/// So it's suitable for animations that play info is not a matter, like lifecycle animations.
///
/// If you want to synchronize animation play information, use [AnimationMontage].
public record AnimationSequence(
    AssetAccessor<? extends AnimationClip> animClip,
    float fadeInTime,
    float fadeOutTime,
    boolean loops
) implements PlayableAnimation {
    public static final float DEFAULT_FADE_TIME = 0.25F;

    // With default fade times
    public AnimationSequence(AssetAccessor<? extends AnimationClip> animClip, boolean loops) {
        this(animClip, DEFAULT_FADE_TIME, DEFAULT_FADE_TIME, loops);
    }

    @Override
    public Pose getPose(final float time) {
        return animClip.get().getPose(time);
    }

    @Override
    public float getTotalFrameTime() {
        return animClip.get().getTotalTime();
    }
}