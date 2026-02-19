package com.yesman.epicfight.compat;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.core.asset.animation.Pose;
import com.yesman.epicfight.core.asset.armature.Armature;
import com.yesman.epicfight.core.asset.armature.Bone;
import com.yesman.epicfight.core.util.helper.Matrix4fUtils;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.player.PlayerModel;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PALCompat {
    private PALCompat() {}

    public static void portAnimation(
        PlayerAnimBone head,
        PlayerAnimBone torso,
        PlayerAnimBone rightArm,
        PlayerAnimBone leftArm,
        PlayerAnimBone rightLeg,
        PlayerAnimBone leftLeg,
        PlayerModel model,
        Pose pose,
        AssetAccessor<? extends Armature> armature
    ) {
        Matrix4f[] boundTransforms = pose.getForwardBoundTransforms(armature);
        mapAnimation(armature.get().getBoneByName("body"), boundTransforms, torso, model.body);
        mapAnimation(armature.get().getBoneByName("head"), boundTransforms, head, model.head);
        mapAnimation(armature.get().getBoneByName("right_leg"), boundTransforms, rightLeg, model.rightLeg);
        mapAnimation(armature.get().getBoneByName("left_leg"), boundTransforms, leftLeg, model.leftLeg);
        mapAnimation(armature.get().getBoneByName("right_arm"), boundTransforms, rightArm, model.rightArm);
        mapAnimation(armature.get().getBoneByName("left_arm"), boundTransforms, leftArm, model.leftArm);
    }

    public static void mapAnimation(Bone bone, Matrix4f[] boundTransform, PlayerAnimBone palBone, ModelPart modelPart) {
        PartPose initPose = modelPart.getInitialPose();
        // Calculates an initial pose of a cube
        Matrix4f initPoseTransform = new Matrix4f();
        initPoseTransform.translate(initPose.x(), initPose.y(), initPose.z());
        initPoseTransform.rotate(new Quaternionf().fromAxisAngleDeg(new Vector3f(1, 0, 0), initPose.xRot()));
        initPoseTransform.rotate(new Quaternionf().fromAxisAngleDeg(new Vector3f(0, 1, 0), initPose.yRot()));
        initPoseTransform.rotate(new Quaternionf().fromAxisAngleDeg(new Vector3f(0, 0, 1), initPose.zRot()));
        initPoseTransform.scale(initPose.xScale(), initPose.yScale(), initPose.zScale());

        Matrix4f transform = new Matrix4f();
        // Revert Mesh space coord -> Minecraft model space coord
        transform.scale(-16.0F, -16.0F, 16.0F);
        transform.translate(0.0F, -1.501F, 0.0F);

        // Apply animation in mesh space
        transform.mul(boundTransform[bone.getId()]);
        transform.mul(bone.getInverseTransformToOrigin());

        // Minecraft model space coord -> Mesh space coord (where the center of each leg becomes [0, 0, 0])
        // Was specified in LivingEntityRenderer#submit (v26.1, hardcoded)
        transform.translate(0.0F, 1.501F, 0.0F);
        transform.scale(-1.0F / 16.0F, -1.0F / 16.0F, 1.0F / 16.0F);

        // Move the cube to initial pose
        transform.mul(initPoseTransform);

        Vector3f translation = Matrix4fUtils.extractTranslation(transform);
        Vector3f eulerZXY = Matrix4fUtils.extractRotator(transform).getEulerAnglesZYX(new Vector3f());
        Vector3f scale = Matrix4fUtils.extractScale(transform);

        /* mapping the animation into vanilla model part
        modelPart.x = translation.x();
        modelPart.y = translation.y();
        modelPart.z = translation.z();
        modelPart.xRot = eulerZXY.x();
        modelPart.yRot = eulerZXY.y();
        modelPart.zRot = eulerZXY.z();
        modelPart.xScale = scale.x();
        modelPart.yScale = scale.y();
        modelPart.zScale = scale.z();
        */

        palBone.positionX = translation.x() - initPose.x();
        palBone.positionY = -translation.y() + initPose.y();
        palBone.positionZ = translation.z() - initPose.z();
        palBone.rotX = eulerZXY.x();
        palBone.rotY = eulerZXY.y() - initPose.yRot();
        palBone.rotZ = eulerZXY.z();
        palBone.scaleX = scale.x();
        palBone.scaleY = scale.y();
        palBone.scaleZ = scale.z();

        RenderUtil.translatePartToBone(modelPart, palBone, modelPart.getInitialPose());
    }
}
