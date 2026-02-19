package com.yesman.epicfight.asset.instance;

import com.yesman.epicfight.api.asset.animation.AnimationManager;
import com.yesman.epicfight.api.asset.animation.AnimationSequence;

public final class AnimSequences {
    private AnimSequences() {}

    public static final AnimationSequence HUMANOID_IDLE = new AnimationSequence(AnimationManager.accessor("locomotion/idle", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_IDLE_AIR = new AnimationSequence(AnimationManager.accessor("locomotion/idle_air", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_IDLE_WATER = new AnimationSequence(AnimationManager.accessor("locomotion/idle_water", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_WALK_FORWARD = new AnimationSequence(AnimationManager.accessor("locomotion/walk_forward", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_WALK_BACKWARD = new AnimationSequence(AnimationManager.accessor("locomotion/walk_backward", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_WALK_LEFT = new AnimationSequence(AnimationManager.accessor("locomotion/walk_left", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_WALK_RIGHT = new AnimationSequence(AnimationManager.accessor("locomotion/walk_right", Armatures.HUMANOID), true);
    public static final AnimationSequence HUMANOID_RUN_FORWARD = new AnimationSequence(AnimationManager.accessor("locomotion/run_forward", Armatures.HUMANOID), true);
}
