package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.animation.AnimationMontagePlayer;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.asset.animation.Pose;

import java.util.Map;

/// A set of [BlendingAnimator] control logics, modularizing each
/// task when the events are triggered
public interface AnimatorScript<T extends LivingEntityPatch<?>> {
    /// Called on animator being constructed. Build animation logics for the owner's locomotion
    ///
    /// It is ideal to construct animator with infinitely looping state machine for a base layer
    /// then mix it with other layers for actions like bow aiming, blocking, etc.
    void construct(final Map<String, AnimationLayer> animLayerMap, final BlendingAnimator animator, final T animatorOwner);

    /// Called on determining the final pose of animator. Build logics for combining each layer.
    Pose getFinalPose(final Map<String, AnimationLayer> layers, AnimationMontagePlayer montagePlayer);
}
