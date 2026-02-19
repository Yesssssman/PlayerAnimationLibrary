package com.yesman.epicfight.core.math.model;

import com.yesman.epicfight.core.util.ExtensibleEnum;
import com.yesman.epicfight.core.util.ExtensibleEnumManager;

/// A "State" definition used by [FiniteStateMachine],
/// working as a signature that represents "one single state".
///
/// This extensible enum class doesn't have any implementation
/// like [ExtensibleEnumManager] to avoid nesting usage of
/// different state enums among different state machines.
public interface FSMState extends ExtensibleEnum {
}
