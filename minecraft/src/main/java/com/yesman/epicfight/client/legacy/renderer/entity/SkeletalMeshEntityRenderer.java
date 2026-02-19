package com.yesman.epicfight.client.legacy.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.client.core.asset.mesh.SkeletalMesh;
import com.yesman.epicfight.core.asset.armature.Armature;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/// A render class for the entities with [SkeletalMesh]
///
/// This renderer imitates vanilla render pipeline with custom layer renderers
/// and nametag, but not compatible with it. While some render layers that imitate
/// vanilla layers are supported as built-in, each modded layer should be implemented
/// individually.
///
/// Existing mobs are highly recommended to be rendered by vanilla render passes, as
/// some of the features won't compatible. Even tho mobs driven by Epic Fight mechanisms,
/// the vanilla pipeline is still recommended especially for mobs that have human based
/// models for the compatibility with vanilla layers (custom armors and item-in-hand
/// render layers)
public abstract class SkeletalMeshEntityRenderer<
    E extends LivingEntity,
    T extends LivingEntityPatch<E>,
    S extends EntityRenderState,
    M extends SkeletalMesh
>
{
    /// Submit the render info of the given entity. Imitates [EntityRenderer#submit]
    public void submit(
        final S state,
        final PoseStack poseStack,
        final SubmitNodeCollector submitNodeCollector,
        final CameraRenderState camera
    ) {
        if (state.nameTag != null) {
            submitNodeCollector.submitNameTag(
                poseStack, state.nameTagAttachment, 0, state.nameTag, !state.isDiscrete, state.lightCoords, state.distanceToCameraSq, camera
            );
        }
    }

    /// Build the pose stack that is applied globally to the entity model.
    ///
    /// Note that the entity *translation* is already applied to `poseStack`
    public void setupPoseStack(PoseStack poseStack, Armature armature, E entity, T entityPatch, S entityRenderState, float partialTick) {
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot(partialTick)));
    }

    /// Returns a skeletal mesh accessor by a rendering entity
    public abstract AssetAccessor<M> getMesh(T entityPatch);

    /// Returns a texture location by a rendering entity
    public abstract Identifier getTexture(T entityPatch);
}
