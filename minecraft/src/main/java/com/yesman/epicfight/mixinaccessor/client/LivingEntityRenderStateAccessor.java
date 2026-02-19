package com.yesman.epicfight.mixinaccessor.client;

import com.yesman.epicfight.core.asset.animation.Pose;

public interface LivingEntityRenderStateAccessor {
    void epicfight$setPose(Pose pose);

    Pose epicfight$getPose();
}
