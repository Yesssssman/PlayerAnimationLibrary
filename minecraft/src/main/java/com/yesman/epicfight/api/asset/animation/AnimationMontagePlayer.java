package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.asset.animation.Pose;
import net.minecraft.core.Holder;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/// An animation player dedicated to playing [AnimationMontage]
///
/// The player automatically be faded out when the animation elapse time
/// reaches [AnimationMontage#getTotalFrameTime] if [AnimationMontage#loops()]
/// is false. Otherwise, the montage will be the blended in final pose forever
/// so manual call of [#terminate] will be required.
///
/// The player will start increase [#elapsedTime] and fully deactivated until
/// [#fadeTime] becomes 1 or 0 in each case. This means the fade-in and fade-out
/// times are included for the animation's total time. Both are declared at
/// [AnimationMontage#fadeInTime] and [AnimationMontage#fadeOutTime].
public final class AnimationMontagePlayer implements AnimationDriver {
    /// Cached last pose before call [#playAnimation] or [#terminate]
    @NonNull
    private Pose cachedLastMontagePose = Pose.EMPTY_POSE;

    private float elapsedTime;

    /// In the montage player, the fading time is regarded as extended playtime of montage.
    private float fadeTime;

    private boolean isFinished;

    // true if fading in, false if fading out
    private boolean fadingInOrElseOut;

    /// Montage animation player is reloadable
    private Holder.@Nullable Reference<@NonNull AnimationMontage> currentPlaying;

    /// Plays an animation montage starting in a specific section
    public void playAnimation(Holder.@NonNull Reference<@NonNull AnimationMontage> animMontage, String sectionName) {
        if (currentPlaying != null) {
            // Cache the current pose of the montage played lastly
            cachedLastMontagePose = getPose();
        }

        fadingInOrElseOut = true;
        isFinished = false;
        elapsedTime = 0.0F;
        currentPlaying = animMontage;
    }

    /// For montage player, use [#playAnimation] since the animation is reloadable
    @Override @Deprecated
    public void start() {
        // Do nothing
    }

    @Override
    public void terminate() {
        terminate(null);
    }

    /// Stops playing animation montage
    ///
    /// @param animMontage give null if you want to terminate any montage
    public void terminate(Holder.@Nullable Reference<@NonNull AnimationMontage> animMontage) {
        if (currentPlaying == null || animMontage != null && !animMontage.equals(currentPlaying)) {
            // Do nothing when current playing is null or given montage is not matching
            return;
        }

        cachedLastMontagePose = getPose();
        fadingInOrElseOut = false;
        // Set isFinished = true here
        isFinished = true;
    }

    public void tick(LivingEntityPatch<?> owner) {
        float oElapsedTime = elapsedTime;
        if (currentPlaying != null) currentPlaying.value().tick(owner, oElapsedTime, elapsedTime);
    }

    /// @param frameTime always 0.05 in a server side
    @Override
    public void update(float frameTime) {
        // Reset to 0 when no there's no playing animation
        if (currentPlaying == null) {
            elapsedTime = 0.0F;
        } else {
            boolean fading;

            if (fadingInOrElseOut) {
                fading = fadeTime < currentPlaying.value().fadeInTime();
                fadeTime = Math.clamp(fadeTime + frameTime, 0.0F, currentPlaying.value().fadeInTime());
            } else {
                fading = fadeTime > 0.0F;
                fadeTime = Math.clamp(fadeTime - frameTime, 0.0F, currentPlaying.value().fadeOutTime());

                // Empty the player when the fade time ends
                if (fadeTime <= 0.0F) {
                    elapsedTime = 0.0F;
                    currentPlaying = null;
                    cachedLastMontagePose = Pose.EMPTY_POSE;
                    return;
                }
            }

            // Update elapse time if not in the fading stage
            if (!fading) elapsedTime += frameTime;

            if (elapsedTime > currentPlaying.value().getTotalFrameTime()) {
                // Clamp to the max frame time when not looping, or apply modular operation
                // to restart animation from exceeded time
                if (currentPlaying.value().loops()) {
                    elapsedTime %= currentPlaying.value().getTotalFrameTime();
                } else {
                    elapsedTime = currentPlaying.value().getTotalFrameTime();
                }
            }
        }
    }

    public Holder.@Nullable Reference<@NonNull AnimationMontage> getCurrentAnimation() {
        return currentPlaying;
    }

    @Override
    public Pose getPose() {
        if (fadingInOrElseOut) {
            // When fading mode is set to "fade-in", and the time haven't reached the total
            // fade in time, blend the cached last pose to animation pose to start
            if (fadeTime < currentPlaying.value().fadeInTime()) {
                return Pose.blendPoses(cachedLastMontagePose, 1.0F - getWeight(), getPose(), getWeight());
            }
        } else {
            // When fading mode is set to "fade-out", and the time haven't reached the total
            // fade out time, returns the raw pose so that it can be blended to locomotion players
            // by getWeight()
            return cachedLastMontagePose;
        }

        return currentPlaying == null ? cachedLastMontagePose : currentPlaying.value().getPose(elapsedTime);
    }

    @Override
    public @Nullable PlayableAnimation getLoadedAnimation() {
        return currentPlaying == null ? null : currentPlaying.value();
    }

    @Override
    public float getTime() {
        return elapsedTime;
    }

    @Override
    public float getWeight() {
        if (currentPlaying == null) {
            return 0.0F;
        }

        if (fadingInOrElseOut) {
            return fadeTime / currentPlaying.value().fadeOutTime();
        } else {
            return fadeTime / currentPlaying.value().fadeInTime();
        }
    }

    @Override
    public boolean isFinished() {
        return isFinished;
    }

    @Override
    public String toString() {
        return currentPlaying + " " + elapsedTime;
    }
}
