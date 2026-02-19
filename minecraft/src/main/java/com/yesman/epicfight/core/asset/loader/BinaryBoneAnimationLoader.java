package com.yesman.epicfight.core.asset.loader;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.armature.Armature;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

public final class BinaryBoneAnimationLoader implements BoneAnimationLoader {
    private final Identifier resourcePath;

    public BinaryBoneAnimationLoader(Identifier resourcePath, Resource resource)
        throws ResourceLoadingFailureException
    {
        this.resourcePath = resourcePath;
    }

    @Override
    public Identifier resourcePath() {
        return resourcePath;
    }

    @Override
    public <T extends Armature> T loadArmature(ArmatureConstructor<T> armatureConstructor)
        throws ResourceLoadingFailureException
    {
        return null;
    }

    @Override
    public AnimationClip loadAnimationClip(AssetAccessor<? extends Armature> armature)
        throws ResourceLoadingFailureException
    {
        return null;
    }
}
