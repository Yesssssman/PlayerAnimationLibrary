package com.yesman.epicfight.api.asset.animation.notify;

import com.yesman.epicfight.api.asset.animation.AnimationInterfaceKey;

public enum EpicFightAnimationInterfaceKey implements AnimationInterfaceKey {
    IDLE, GROUND_EIGHT_DIRECTION_MOVE, JUMP, FALL, SWIM;

    final int id;

    EpicFightAnimationInterfaceKey() {
        this.id = AnimationInterfaceKey.ENUM_MANAGER.assign(this);
    }

    public int universalOrdinal() {
        return this.id;
    }
}
