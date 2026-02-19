package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.animation.AnimationInterfaceKey;
import com.yesman.epicfight.api.asset.animation.PlayableAnimation;
import com.yesman.epicfight.core.asset.animation.Pose;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/// An "Injection Point" where you can dynamically
/// reload animation entries from [BlendingAnimator]
///
/// Practical uses would be a weapon specific animations
/// like holding greatsword, spear, which you can't replace
/// just by default locomotion.
public final class AnimationInterface implements PlayableAnimation {
    private final PlayableAnimation defaultAnimation;

    @NonNull
    private PlayableAnimation currentAnimation;

    public AnimationInterface(
        BlendingAnimator owner,
        AnimationInterfaceKey interfaceKey,
        @NotNull PlayableAnimation defaultAnimation
    ) {
        this.defaultAnimation = defaultAnimation;
        this.currentAnimation = defaultAnimation;

        // Register anim interface to replace entry at anytime
        owner.addAnimInterface(interfaceKey, this);
    }

    /// Get the current animation
    public PlayableAnimation get() {
        return currentAnimation;
    }

    /// Overwrite animation. Roll back to
    public void overwrite(PlayableAnimation playableAnimation) {
        currentAnimation = playableAnimation;
    }

    /// Roll back to default animation
    public void reset() {
        currentAnimation = defaultAnimation;
    }

    @Override
    public Pose getPose(float time) {
        return get().getPose(time);
    }

    @Override
    public float fadeInTime() {
        return get().fadeInTime();
    }

    @Override
    public float fadeOutTime() {
        return get().fadeOutTime();
    }

    @Override
    public float getTotalFrameTime() {
        return get().getTotalFrameTime();
    }

    @Override
    public boolean loops() {
        return get().loops();
    }
}
