package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.animation.*;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.asset.animation.Pose;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus;

import java.util.HashMap;
import java.util.Map;

/// An animator consists of multiple [AnimationPlayer], allowing blending
/// each pose resulted by animation players.
///
/// Belonged to client side entities where requires complex animation logics
/// for lifecycle motions and procedural animation processing decided by the
/// owner's state or nearby terrain & entities.
public final class BlendingAnimator implements Animator {
    private final AnimationMontagePlayer montagePlayer = new AnimationMontagePlayer();
    private final LivingEntityPatch<?> owner;

    /// Defines how this animator is controlled in each event trigger
    private final AnimatorScript<?> animScript;

    /// Anim interfaces belonged to this animator. Do not manually modify the entries
    @ApiStatus.Internal
    private final Map<AnimationInterfaceKey, AnimationInterface> animInterfaces = new HashMap<>();

    /// Animation layer map. Do not manually modify the entries
    @ApiStatus.Internal
    private final Map<String, AnimationLayer> animLayers = new HashMap<> ();

    public boolean isHardPaused = false;
    public boolean isSoftPaused = false;

    /// @param owner        Owner of the animator, must match the type with animator script
    /// @param animScript   A module that consists of animator control logics
    public <T extends LivingEntityPatch<?>> BlendingAnimator(T owner, AnimatorScript<T> animScript) {
        this.animScript = animScript;
        this.owner = owner;

        animScript.construct(animLayers, this, owner);
    }

    /// Internal call only, don't call this method in addon side
    @ApiStatus.Internal
    void addAnimInterface(AnimationInterfaceKey key, AnimationInterface animInterface) {
        // In case add-ons declare the same key twice, it needs to be fixed.
        if (!animInterfaces.containsKey(key))
            throw new IllegalStateException("Animation Interface key " + key + " is already used");

        animInterfaces.put(key, animInterface);
    }

    /// Injects an animation to anim interface.
    ///
    /// Animation interfaces are defined on initialization, [AnimatorScript#construct]. Check the
    /// implementations of [AnimatorScript] to find available interface keys for the corresponding entity.
    public void injectAnimInterface(AnimationInterfaceKey key, PlayableAnimation playableAnimation) {
        if (animInterfaces.containsKey(key)) {
            animInterfaces.get(key).overwrite(playableAnimation);
        }
    }

    /// Removes injected interface animation by [#injectAnimInterface] and goes back to the default one
    /// declared in [AnimationInterface]'s constructor
    public void resetAnimInterface(AnimationInterfaceKey key) {
        if (animInterfaces.containsKey(key)) {
            animInterfaces.get(key).reset();
        }
    }

    @Override
    public AnimationMontagePlayer getMontagePlayer() {
        return montagePlayer;
    }

    @Override
    public void tick() {
        montagePlayer.tick(owner);

        for (AnimationLayer animLayer : animLayers.values()) {
            animLayer.tick();
        }
    }

    @Override
    public void update(final float frameTime) {
        //System.out.println("frame time " + frameTime);
        montagePlayer.update(frameTime);

        for (AnimationLayer animLayer : animLayers.values()) {
            animLayer.update(frameTime);
        }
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
        return animScript.getFinalPose(animLayers, montagePlayer);
    }

    @Override
    public LivingEntityPatch<?> getOwner() {
        return owner;
    }
}
