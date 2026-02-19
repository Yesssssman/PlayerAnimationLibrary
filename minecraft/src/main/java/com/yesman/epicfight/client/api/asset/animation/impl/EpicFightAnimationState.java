package com.yesman.epicfight.client.api.asset.animation.impl;

import com.yesman.epicfight.client.api.asset.animation.FSMAnimationState;

public enum EpicFightAnimationState implements FSMAnimationState {
    // A common state sign to represent a machine is ready to tart. Don't implement custom entry enum.
    ENTRY,
    // A common state sign to represent a machine is terminated. Don't implement custom entry enum.
    EXIT,

    SWIM,
    IN_WATER,
    ON_GROUND,
    ON_AIR
    ;

    final int id;

    EpicFightAnimationState() {
        this.id = FSMAnimationState.ENUM_MANAGER.assign(this);
    }

    public int universalOrdinal() {
        return this.id;
    }
}
