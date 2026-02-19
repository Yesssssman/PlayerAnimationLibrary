package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.asset.animation.Pose;

/// An animator that only plays [AnimationMontage]. This is useful for
/// server side entities where no need to play the life cycle animations.
public final class MontageOnlyAnimator implements Animator {
    private final AnimationMontagePlayer montagePlayer = new AnimationMontagePlayer();
    private final LivingEntityPatch<?> owner;

    public boolean isHardPaused = false;
    public boolean isSoftPaused = false;

    public MontageOnlyAnimator(LivingEntityPatch<?> owner) {
        this.owner = owner;
    }

    public AnimationMontagePlayer getMontagePlayer() {
        return montagePlayer;
    }

    @Override
    public void update(final float timeFrame) {
    }

    @Override
    public void tick() {
        montagePlayer.tick(owner);
    }

    @Override
    public void setSoftPause(final boolean paused) {
        this.isSoftPaused = paused;
    }

    @Override
    public void setHardPause(final boolean paused) {
        this.isHardPaused = paused;
    }

    @Override
    public boolean isSoftPaused() {
        return isSoftPaused;
    }

    @Override
    public boolean isHardPaused() {
        return isHardPaused;
    }

    @Override
    public Pose getPose() {
        return montagePlayer.getPose();
    }

    @Override
    public LivingEntityPatch<?> getOwner() {
        return owner;
    }
}
