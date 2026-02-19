package com.yesman.epicfight.client.api.asset.animation.impl.script;

import com.yesman.epicfight.api.asset.animation.AnimationDriver;
import com.yesman.epicfight.api.asset.animation.AnimationMontagePlayer;
import com.yesman.epicfight.api.asset.animation.AnimationPlayer;
import com.yesman.epicfight.api.entity.PlayerPatch;
import com.yesman.epicfight.asset.instance.AnimSequences;
import com.yesman.epicfight.client.api.asset.animation.*;
import com.yesman.epicfight.client.api.asset.animation.impl.EpicFightAnimationState;
import com.yesman.epicfight.core.asset.animation.Pose;

import java.util.Map;

public final class PlayerAnimatorScript implements AnimatorScript<PlayerPatch<?>> {
    @Override
    public void construct(final Map<String, AnimationLayer> animLayerMap, final BlendingAnimator animator, final PlayerPatch<?> animatorOwner) {
        // Locomotion state machine
        AnimationStateMachine<PlayerPatch<?>> baseLayerStateMachine = new AnimationStateMachine<>(
            animatorOwner,
            AnimationStateMachine.stateModelBuilder()
                // Entry point
                    .transitTo(
                        EpicFightAnimationState.ON_GROUND,
                        //(from, to) -> animatorOwner.getOriginal().onGround()
                        (from, to) -> animatorOwner.getOriginal().onGround()
                    )
                    .transitTo(
                        EpicFightAnimationState.ON_AIR,
                        (from, to) -> animatorOwner.getOriginal().getAbilities().flying
                    )
                    .transitTo(
                        EpicFightAnimationState.IN_WATER,
                        (from, to) -> animatorOwner.getOriginal().isUnderWater()
                    )
                .addState(
                    EpicFightAnimationState.ON_GROUND,
                    AnimationStateMachine.stateInstanceBuilder(
                        EpicFightAnimationState.ON_GROUND,
                        AnimationPlayer.createInstance(AnimSequences.HUMANOID_IDLE)
                    )
                )
                    .transitTo(
                        EpicFightAnimationState.ON_AIR,
                        (from, to) -> !animatorOwner.getOriginal().onGround() && animatorOwner.getOriginal().getAbilities().flying
                    )
                    .transitTo(
                        EpicFightAnimationState.IN_WATER,
                        (from, to) -> !animatorOwner.getOriginal().onGround() && animatorOwner.getOriginal().isUnderWater()
                    )
                .addState(
                    EpicFightAnimationState.ON_AIR,
                    AnimationStateMachine.stateInstanceBuilder(
                        EpicFightAnimationState.ON_AIR,
                        AnimationPlayer.createInstance(AnimSequences.HUMANOID_IDLE_AIR)
                    )
                )
                    .transitTo(
                        EpicFightAnimationState.ON_GROUND,
                        (from, to) -> !animatorOwner.getOriginal().getAbilities().flying && animatorOwner.getOriginal().onGround()
                    )
                    .transitTo(
                        EpicFightAnimationState.IN_WATER,
                        (from, to) -> !animatorOwner.getOriginal().getAbilities().flying && animatorOwner.getOriginal().isUnderWater()
                    )
                .addState(
                    EpicFightAnimationState.IN_WATER,
                    AnimationStateMachine.stateInstanceBuilder(
                        EpicFightAnimationState.IN_WATER,
                        AnimationPlayer.createInstance(AnimSequences.HUMANOID_IDLE_WATER)
                    )
                )
                    .transitTo(
                        EpicFightAnimationState.ON_GROUND,
                        (from, to) -> !animatorOwner.getOriginal().isUnderWater() && animatorOwner.getOriginal().onGround()
                    )
                    .transitTo(
                        EpicFightAnimationState.ON_AIR,
                        (from, to) -> !animatorOwner.getOriginal().isUnderWater() && animatorOwner.getOriginal().getAbilities().flying
                    )
                // Exit point (never reaches, it's a base layer)
        );

        animLayerMap.put("base", new AnimationLayer(baseLayerStateMachine));
        //animLayerMap.put("upperBody", new AnimationLayer(animatorOwner));
    }

    @Override
    public Pose getFinalPose(final Map<String, AnimationLayer> layers, AnimationMontagePlayer montagePlayer) {
        // Montage player has the highest priority, when it has the full weight
        if (montagePlayer.getWeight() >= 1.0F) {
            return montagePlayer.getPose();
        }

        AnimationDriver animDriver = layers.get("base").getRootDriver();

        return Pose.blendPoses(animDriver.getPose(), 1.0F, montagePlayer.getPose(), montagePlayer.getWeight());
    }
}
