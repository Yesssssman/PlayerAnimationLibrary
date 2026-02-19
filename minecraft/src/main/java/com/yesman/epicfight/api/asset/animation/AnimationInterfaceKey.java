package com.yesman.epicfight.api.asset.animation;

import com.yesman.epicfight.client.api.asset.animation.AnimationInterface;
import com.yesman.epicfight.core.math.model.FSMState;
import com.yesman.epicfight.core.util.ExtensibleEnum;
import com.yesman.epicfight.core.util.ExtensibleEnumManager;

/// A key of [AnimationInterface]
///
/// Although the [AnimationInterface] client side only code, the keys exist in common side
/// to be included by data packs, like [ItemPatch]
public interface AnimationInterfaceKey extends FSMState {
    ExtensibleEnumManager<AnimationInterfaceKey> ENUM_MANAGER = new ExtensibleEnumManager<>("anim_interface_signature");

    @Override
    default ExtensibleEnumManager<? extends ExtensibleEnum> getEnumManager() {
        return ENUM_MANAGER;
    }
}
