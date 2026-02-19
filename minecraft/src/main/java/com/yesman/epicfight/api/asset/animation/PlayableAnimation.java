package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.animation.Pose;

/// Instantiated [AnimationClip] object with play information
///
/// All inherited classes are runnable by [AnimationPlayer], specifically
/// [AnimationMontagePlayer] for [AnimationMontage] to process the complex
/// playing mechanisms
public interface PlayableAnimation {
    /// Returns a pose in a corresponding timeframe
    Pose getPose(final float time);

    /// Pose blending time when montage starts to play
    float fadeInTime();

    /// Pose blending time when montage terminates
    float fadeOutTime();

    /// Returns a max frame time of animation
    float getTotalFrameTime();

    /// Returns whether the animation should loop when it ends
    boolean loops();
}