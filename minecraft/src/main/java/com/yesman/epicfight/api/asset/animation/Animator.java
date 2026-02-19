package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.EpicFight;
import com.yesman.epicfight.core.asset.animation.Pose;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/// A component that update each animation player and calculates total pose by blending
/// a pose from each animation player
public interface Animator {
    /// Plays an [AnimationMontage].
    /// Ensure synchronization if it's called in a server side
    default void playAnimMontage(@NonNull ResourceKey<@NonNull AnimationMontage> animMontageKey) {
        playAnimMontage(animMontageKey, "start");
    }

    /// Plays an [AnimationMontage] starting in a specific section
    /// Ensure synchronization if it's called in a server side
    default void playAnimMontage(@NonNull ResourceKey<@NonNull AnimationMontage> animMontageKey, String section) {
        var montageOptional = getOwner().getLevel().registryAccess().get(animMontageKey);

        montageOptional.ifPresentOrElse(animMontage -> {
            getMontagePlayer().playAnimation(animMontage, section);
        }, () -> {
            EpicFight.LOGGER.error("No anim montage found: {}", animMontageKey.identifier());
        });
    }

    /// Pause the montage being played immediately
    ///
    /// @param animMontageKey A montage resource key to stop playing. Null if you want to pause any montage
    default void stopPlayingMontage(@Nullable ResourceKey<@NonNull AnimationMontage> animMontageKey) {
        Holder.Reference<@NonNull AnimationMontage> montageHolder = null;

        if (animMontageKey != null) {
            montageHolder = getOwner().getLevel().registryAccess().get(animMontageKey).orElse(null);
            if (montageHolder == null) EpicFight.LOGGER.error("No anim montage found: {}", animMontageKey.identifier());
        }

        if (animMontageKey == null || getMontagePlayer().getCurrentAnimation() == montageHolder) {
            getMontagePlayer().terminate(montageHolder);
        }
    }

    /// Returns a player for [AnimationMontage]
    ///
    /// Montage players are both in client and server, to synchronize playing
    AnimationMontagePlayer getMontagePlayer();

    /// Sets the animator **soft paused**
    /// 
    /// Soft paused animators will resume until next animation playing request comes
    void setSoftPause(final boolean paused);

    /// Sets the animator **hard paused**
    ///
    /// Hard paused animators will resume until hard pause is unlocked by commands
    void setHardPause(final boolean paused);

    /// Returns if the animator soft paused
    boolean isSoftPaused();

    /// Returns if the animator hard paused
    boolean isHardPaused();

    /// Updates the animator in render tick, reflecting a partial tick
    void update(final float timeFrame);

    /// Updates the animator in fixed tick. (0.05)
    @ApiStatus.Internal
    void tick();

    /// Gets the final pose of the animator by partial tick
    Pose getPose();

    /// Returns the owner of this component
    LivingEntityPatch<?> getOwner();
}
