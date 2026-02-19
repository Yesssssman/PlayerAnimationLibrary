package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.core.math.model.FSMState;
import com.yesman.epicfight.core.util.ExtensibleEnum;
import com.yesman.epicfight.core.util.ExtensibleEnumManager;

public interface FSMAnimationState extends FSMState {
    ExtensibleEnumManager<FSMAnimationState> ENUM_MANAGER = new ExtensibleEnumManager<>("fsm_animation_state");

    @Override
    default ExtensibleEnumManager<? extends ExtensibleEnum> getEnumManager() {
        return ENUM_MANAGER;
    }
}
