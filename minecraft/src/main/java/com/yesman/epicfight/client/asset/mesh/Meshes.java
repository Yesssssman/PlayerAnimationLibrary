package com.yesman.epicfight.client.asset.mesh;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.asset.instance.Armatures;
import com.yesman.epicfight.client.api.asset.mesh.MeshManager;
import com.yesman.epicfight.core.EpicFight;

public final class Meshes {
    private Meshes() {}

    public static final AssetAccessor<HumanoidMesh> HUMANOID = MeshManager.skeletalMesh(EpicFight.MODID, "entity/humanoid", HumanoidMesh::new, Armatures.HUMANOID);
}
