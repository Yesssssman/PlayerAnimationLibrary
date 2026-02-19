package com.yesman.epicfight.asset.instance;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.armature.ArmatureManager;
import com.yesman.epicfight.asset.armature.HumanoidArmature;
import com.yesman.epicfight.core.EpicFight;

public final class Armatures {
    private Armatures() {}

    public static final AssetAccessor<HumanoidArmature> HUMANOID = ArmatureManager.accessor(EpicFight.MODID, "humanoid", HumanoidArmature::new);
}
