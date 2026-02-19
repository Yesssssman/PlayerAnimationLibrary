package com.yesman.epicfight.client.asset.mesh;

import com.yesman.epicfight.client.core.asset.mesh.SkeletalMesh;
import com.yesman.epicfight.core.EpicFight;

public class HumanoidMesh extends SkeletalMesh {
    public final SkeletalMeshPart head;
    public final SkeletalMeshPart torso;
    public final SkeletalMeshPart leftArm;
    public final SkeletalMeshPart rightArm;
    public final SkeletalMeshPart leftLeg;
    public final SkeletalMeshPart rightLeg;
    public final SkeletalMeshPart hat;
    public final SkeletalMeshPart jacket;
    public final SkeletalMeshPart leftSleeve;
    public final SkeletalMeshPart rightSleeve;
    public final SkeletalMeshPart leftPants;
    public final SkeletalMeshPart rightPants;
    
    public HumanoidMesh(SkeletalMeshBuilder meshBuilder) {
        super(meshBuilder);

        head = getPart("head", EpicFight.LOGGER::warn);
        torso = getPart("torso", EpicFight.LOGGER::warn);
        leftArm = getPart("leftArm", EpicFight.LOGGER::warn);
        rightArm = getPart("rightArm", EpicFight.LOGGER::warn);
        leftLeg = getPart("leftLeg", EpicFight.LOGGER::warn);
        rightLeg = getPart("rightLeg", EpicFight.LOGGER::warn);

        hat = getPart("hat", EpicFight.LOGGER::warn);
        jacket = getPart("jacket", EpicFight.LOGGER::warn);
        leftSleeve = getPart("leftSleeve", EpicFight.LOGGER::warn);
        rightSleeve = getPart("rightSleeve", EpicFight.LOGGER::warn);
        leftPants = getPart("leftPants", EpicFight.LOGGER::warn);
        rightPants = getPart("rightPants", EpicFight.LOGGER::warn);
    }
}
