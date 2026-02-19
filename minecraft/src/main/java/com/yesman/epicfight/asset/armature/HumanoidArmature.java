package com.yesman.epicfight.asset.armature;

import com.yesman.epicfight.core.EpicFight;
import com.yesman.epicfight.core.asset.armature.Armature;
import com.yesman.epicfight.core.asset.armature.Bone;

import java.util.Map;

public class HumanoidArmature extends Armature {
    public final Bone pelvis;
    public final Bone body;
    public final Bone chest;
    public final Bone head;
    public final Bone rightShoulder;
    public final Bone rightArm;
    public final Bone rightArmBend;
    public final Bone rightHandTool;
    public final Bone rightElbow;
    public final Bone leftShoulder;
    public final Bone leftArm;
    public final Bone leftArmBend;
    public final Bone leftHandTool;
    public final Bone leftElbow;
    public final Bone rightLeg;
    public final Bone rightLegBend;
    public final Bone rightKnee;
    public final Bone leftLeg;
    public final Bone leftLegBend;
    public final Bone leftKnee;

    public HumanoidArmature(Bone rootBone, int boneCount, Map<String, Bone> bonesByName) {
        super(rootBone, boneCount, bonesByName);

        pelvis = getBoneByName("pelvis", EpicFight.LOGGER::warn);
        body = getBoneByName("body", EpicFight.LOGGER::warn);
        chest = getBoneByName("chest", EpicFight.LOGGER::warn);
        head = getBoneByName("head", EpicFight.LOGGER::warn);
        rightShoulder = getBoneByName("right_shoulder", EpicFight.LOGGER::warn);
        rightArm = getBoneByName("right_arm", EpicFight.LOGGER::warn);
        rightArmBend = getBoneByName("right_arm_bend", EpicFight.LOGGER::warn);
        rightHandTool = getBoneByName("right_hand_tool", EpicFight.LOGGER::warn);
        rightElbow = getBoneByName("right_elbow", EpicFight.LOGGER::warn);
        leftShoulder = getBoneByName("left_shoulder", EpicFight.LOGGER::warn);
        leftArm = getBoneByName("left_arm", EpicFight.LOGGER::warn);
        leftArmBend = getBoneByName("left_arm_bend", EpicFight.LOGGER::warn);
        leftHandTool = getBoneByName("left_hand_tool", EpicFight.LOGGER::warn);
        leftElbow = getBoneByName("left_elbow", EpicFight.LOGGER::warn);
        rightLeg = getBoneByName("right_leg", EpicFight.LOGGER::warn);
        rightLegBend = getBoneByName("right_leg_bend", EpicFight.LOGGER::warn);
        rightKnee = getBoneByName("right_knee", EpicFight.LOGGER::warn);
        leftLeg = getBoneByName("right_leg", EpicFight.LOGGER::warn);
        leftLegBend = getBoneByName("left_leg_bend", EpicFight.LOGGER::warn);
        leftKnee = getBoneByName("left_knee", EpicFight.LOGGER::warn);
    }
}
