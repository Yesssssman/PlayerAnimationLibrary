package com.yesman.epicfight.client.core.asset.loader;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.client.core.asset.mesh.Mesh;
import com.yesman.epicfight.client.core.asset.mesh.SkeletalMesh;
import com.yesman.epicfight.client.core.asset.mesh.StaticMesh;
import com.yesman.epicfight.core.asset.armature.Armature;
import com.yesman.epicfight.core.asset.loader.ResourceLoadingFailureException;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

public final class BinaryMeshLoader implements MeshLoader {
    private final Identifier resourcePath;

    public BinaryMeshLoader(Identifier resourcePath, Resource resource)
        throws ResourceLoadingFailureException
    {
        this.resourcePath = resourcePath;
    }

    @Override
    public Identifier resourcePath() {
        return resourcePath;
    }

    @Override
    public <T extends StaticMesh> T loadStaticMesh(MeshConstructor<T, Mesh.CommonMeshBuilder<?>> meshConstructor)
        throws ResourceLoadingFailureException
    {
        return null;
    }

    @Override
    public <T extends SkeletalMesh> T loadSkeletalMesh(MeshConstructor<T, SkeletalMesh.SkeletalMeshBuilder> meshConstructor, AssetAccessor<? extends Armature> armature)
        throws ResourceLoadingFailureException
    {
        return null;
    }
}
