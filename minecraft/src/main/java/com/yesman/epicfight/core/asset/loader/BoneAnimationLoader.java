package com.yesman.epicfight.core.asset.loader;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.armature.Armature;
import com.yesman.epicfight.core.asset.armature.Bone;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.Optional;

/// Loads common side assets, [Armature], [AnimationClip], and [Bone]
public interface BoneAnimationLoader extends AssetLoader {
    /// Coord system converter as Blender has Z-Up system, and Minecraft has Y-Up basis.
    Matrix4f BLENDER_TO_MINECRAFT_COORD_SYSTEM = new Matrix4f().rotate((float)Math.toRadians(-90.0F), 1.0F, 0.0F, 0.0F);

    /// Loads armature by type constructor
    <T extends Armature> T loadArmature(ArmatureConstructor<T> armatureConstructor) throws ResourceLoadingFailureException;

    /// Loads keyframes & animation transforms to [AnimationClip]. Since [AnimationClip] has some
    /// metadata declared in codebase, this method is not implemented as directly returning it.
    AnimationClip loadAnimationClip(AssetAccessor<? extends Armature> armature) throws ResourceLoadingFailureException;

    /// Returns a matching asset loader depending on the file extension (`.efasset` or `.json`)
    ///
    /// If both binary and json files exist, binary file has higher priority to load (beware no fallback load for .json)
    static BoneAnimationLoader getLoader(Identifier resourcePath, ResourceManager resourceManager)
        throws ResourceLoadingFailureException
    {
        Identifier asBinary = Identifier.fromNamespaceAndPath(resourcePath.getNamespace(), resourcePath.getPath() + ".efasset");
        Optional<Resource> binaryResource = resourceManager.getResource(asBinary);

        if (binaryResource.isPresent()) {
            return new BinaryBoneAnimationLoader(asBinary, binaryResource.get());
        }

        Identifier asJson = Identifier.fromNamespaceAndPath(resourcePath.getNamespace(), resourcePath.getPath() + ".json");
        Optional<Resource> jsonResource = resourceManager.getResource(asJson);

        if (jsonResource.isPresent()) {
            return new JsonBoneAnimationLoader(asJson, jsonResource.get());
        }

        throw new ResourceLoadingFailureException(resourcePath, "Found neither binary(.efasset) nor json(.json) asset file");
    }

    /// Typed armature constructors to return typed objects
    @FunctionalInterface
    interface ArmatureConstructor<T extends Armature> {
        T construct(Bone rootBone, int boneCount, Map<String, Bone> bonesByName);
    }
}
