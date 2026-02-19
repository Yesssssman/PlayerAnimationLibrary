package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.core.asset.animation.Pose;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.NonNull;

/// A single [PlayableAnimation] driver
///
/// The player won't fade out automatically when finished. Check [#isFinished] in animation
/// logics if you want to make the player start fading out. Or use [AnimationMontage] and
/// [AnimationMontagePlayer] since they automatically being faded out when playing animation
/// ends.
public final class AnimationPlayer implements AnimationDriver {
    private float elapsedTime;
    private float fadeTime;
    private boolean isFinished;

    // true if fading in, false if fading out
    private boolean fadingInOrElseOut;

    @NonNull
    private final PlayableAnimation playableAnimation;

    /// Use the static constructor [#createInstance]
    private AnimationPlayer(@NonNull PlayableAnimation playableAnimation) {
        this.playableAnimation = playableAnimation;
    }

    /// Restart the player from 0 time
    @Override
    public void start() {
        fadingInOrElseOut = true;
        isFinished = false;
        elapsedTime = 0.0F;
    }

    @Override
    public void terminate() {
        fadingInOrElseOut = false;
    }

    @Override
    public void update(float frameTime) {
        if (fadingInOrElseOut) {
            fadeTime = Math.clamp(fadeTime + frameTime, 0.0F, playableAnimation.fadeInTime());
        } else {
            fadeTime = Math.clamp(fadeTime - frameTime, 0.0F, playableAnimation.fadeOutTime());
        }

        //if (!Minecraft.getInstance().isPaused() && playableAnimation instanceof AnimationSequence animSeq) System.out.println(fadeTime +" "+ animSeq.animClip());

        elapsedTime += frameTime;

        if (elapsedTime > playableAnimation.getTotalFrameTime()) {
            // Clamp to the max frame time when not looping, or apply modular operation
            // to restart animation from exceeded time
            if (playableAnimation.loops()) {
                elapsedTime %= playableAnimation.getTotalFrameTime();
            } else {
                elapsedTime = playableAnimation.getTotalFrameTime();
                isFinished = true;
            }
        }
    }

    @Override
    public float getTime() {
        return elapsedTime;
    }

    @Override
    public float getWeight() {
        if (fadingInOrElseOut) {
            return fadeTime / playableAnimation.fadeInTime();
        } else {
            return fadeTime / playableAnimation.fadeOutTime();
        }
    }

    @Override
    public boolean isFinished() {
        return isFinished;
    }

    @Override
    public Pose getPose() {
        return playableAnimation.getPose(elapsedTime);
    }

    @Override
    public PlayableAnimation getLoadedAnimation() {
        return playableAnimation;
    }

    @Override
    public String toString() {
        return playableAnimation + " " + elapsedTime;
    }

    public static AnimationPlayer createInstance(@NonNull PlayableAnimation playableAnimation) {
        return new AnimationPlayer(playableAnimation);
    }
}