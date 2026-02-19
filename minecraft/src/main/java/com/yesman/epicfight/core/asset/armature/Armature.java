package com.yesman.epicfight.core.asset.armature;

import com.yesman.epicfight.core.asset.animation.Pose;
import com.yesman.epicfight.core.math.Transform;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/// A core component for the skeletal mesh system, not only for
/// mesh deformation in client side but also for calculating bone
/// transform in a specific animation time, to apply the transform
/// to colliders.
///
/// Allowed inheriting this class for convenient access to bones.
public class Armature {
    /// Bones by [Bone#boneId]
    private final Int2ObjectMap<Bone> boneById;

    /// Bones by [Bone#boneName]
    private final Map<String, Bone> boneByName;

    /// Number of bones
    private final int boneCount;

    /// A bone located in the top of the bone hierarchy
    private final Bone rootBone;

    /// A pose with identity transform matrices, DO NOT modify the pose.
    private final Pose tPose;

    public Armature(Bone rootBone, int boneCount, Map<String, Bone> bonesByName) {
        this.boneCount = boneCount;
        this.rootBone = rootBone;
        this.boneByName = bonesByName;

        boneById = new Int2ObjectOpenHashMap<>();
        tPose = new Pose();

        this.boneByName.values().forEach(bone -> {
            boneById.put(bone.getId(), bone);
            tPose.putBoneTransform(bone.getName(), Transform.identity());
        });

        tPose.setUnmodifiable();
    }

    public boolean hasBone(String name) {
        return boneByName.containsKey(name);
    }

    public @Nullable Bone getBoneById(int id) {
        return boneById.get(id);
    }

    public @Nullable Bone getBoneByName(String name) {
        return boneByName.get(name);
    }

    /// Initializing purpose
    public @Nullable Bone getBoneByName(String name, Consumer<NoSuchElementException> exceptionHandler) {
        if (!boneByName.containsKey(name)) {
            exceptionHandler.accept(new NoSuchElementException("No bone named " + name));
            return null;
        }

        return boneByName.get(name);
    }

    public Bone getRootBone() {
        return rootBone;
    }

    public int getBoneCount() {
        return boneCount;
    }

    public Pose getTPose() {
        return tPose;
    }

    /// Apply the backward transform, by multiplying [Bone#inverseTransformToOrigin] to get a **fully** bound animation transforms.
    ///
    /// Inverse transform will be applied first for calculating bone transform to apply rotation in the origin point,
    /// the final pose is determined by hierarchical visit of child bones
    ///
    /// The armature should be the same one that is used as [Pose#getForwardBoundTransforms]'s parameter.
    ///
    /// @param forwardBoundTransforms A matrix array returned by [Pose#getForwardBoundTransforms]
    public void boundBackwardTransform(Matrix4f[] forwardBoundTransforms) {
        for (int i = 0; i < boneCount; i++) {
            Bone bone = getBoneById(i);
            if (bone == null) continue;
            forwardBoundTransforms[i].mul(bone.getInverseTransformToOrigin(), forwardBoundTransforms[i]);
        }
    }
}
