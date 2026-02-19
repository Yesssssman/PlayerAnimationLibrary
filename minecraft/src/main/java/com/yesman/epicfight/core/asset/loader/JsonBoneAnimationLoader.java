package com.yesman.epicfight.core.asset.loader;

import com.google.gson.*;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.animation.Keyframe;
import com.yesman.epicfight.core.asset.animation.KeyframeSheet;
import com.yesman.epicfight.core.asset.armature.Armature;
import com.yesman.epicfight.core.asset.armature.Bone;
import com.yesman.epicfight.core.math.Transform;
import com.yesman.epicfight.core.util.helper.ParseUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.jspecify.annotations.Nullable;
import oshi.util.ParseUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/// Load meshes from json assets. Instances are dedicated for a resource specified in constructor.
///
/// @Deprecated Use [BinaryBoneAnimationLoader] with binary assets to accelerate asset loading process
@Deprecated
public final class JsonBoneAnimationLoader implements BoneAnimationLoader {
    private static final String ROOT_BONE = "root";

    private final Identifier resourcePath;
    private final JsonObject jsonObject;

    public JsonBoneAnimationLoader(Identifier resourcePath, Resource resource)
        throws ResourceLoadingFailureException
    {
        this.resourcePath = resourcePath;
        JsonReader jsonReader = null;

        try {
            InputStream inputStream = resource.open();
            InputStreamReader inpuTstreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            jsonReader = new JsonReader(inpuTstreamReader);
            jsonObject = GsonHelper.convertToJsonObject(Streams.parse(jsonReader), "root_object");
        } catch (IOException e) {
            throw new ResourceLoadingFailureException(this.resourcePath, e);
        }
    }

    @Override
    public Identifier resourcePath() {
        return resourcePath;
    }

    @Override
    public <T extends Armature> T loadArmature(BoneAnimationLoader.ArmatureConstructor<T> armatureConstructor)
        throws ResourceLoadingFailureException
    {
        try {
            JsonObject armatureObj = GsonHelper.getAsJsonObject(jsonObject, "armature");
            TransformFormat transformFormat = getAsTransformFormatOrDefault(jsonObject, "armature_format");
            JsonObject hierarchyObj = GsonHelper.convertToJsonObject(GsonHelper.getAsJsonArray(armatureObj, "hierarchy").get(0), "root_armature");
            JsonArray nameAsVertexGroups = GsonHelper.getAsJsonArray(armatureObj, "joints");
            Map<String, Integer> boneNamesToIds = new HashMap<>();
            int id = 0;

            for (int i = 0; i < nameAsVertexGroups.size(); i++) {
                String name = GsonHelper.convertToString(nameAsVertexGroups.get(i), "joints");

                //if (name.equals(ROOT_BONE)) {
                //    continue;
                //}

                boneNamesToIds.put(name, id);
                id++;
            }

            Map<String, Bone> bones = new HashMap<>();
            Bone bone = readBone(hierarchyObj, boneNamesToIds, bones, transformFormat, true);
            bone.initOriginTransform(new Matrix4f());

            return armatureConstructor.construct(bone, bones.size(), bones);
        } catch (JsonSyntaxException e) {
            throw new ResourceLoadingFailureException(resourcePath, e);
        }
    }

    private Bone readBone(JsonObject object, Map<String, Integer> boneNamesToIds, Map<String, Bone> boneNameToBone, TransformFormat transformFormat, boolean root)
        throws JsonSyntaxException, ResourceLoadingFailureException
    {
        String name = GsonHelper.getAsString(object, "name");

        if (!boneNamesToIds.containsKey(name)) {
            throw new ResourceLoadingFailureException(resourcePath, "Bone named " + name + " doesn't exist in armature hierarchy");
        }

        JsonElement transform = GsonHelper.getNonNull(object, "transform");

        // WORKAROUND: The case when transform format is wrongly specified!
        if (transformFormat == TransformFormat.ATTRIBUTES && transform.isJsonArray()) {
            transformFormat = TransformFormat.MATRIX;
        } else if (transformFormat == TransformFormat.MATRIX && transform.isJsonObject()) {
            transformFormat = TransformFormat.ATTRIBUTES;
        }

        Matrix4f localMatrix = null;

        switch (transformFormat) {
            case MATRIX -> {
                float[] floatArray = ParseUtils.jsonArrayToPrimitiveFloat(GsonHelper.convertToJsonArray(transform, "transform"));
                localMatrix = new Matrix4f().set(floatArray);
                localMatrix.transpose();

                if (root) {
                    BLENDER_TO_MINECRAFT_COORD_SYSTEM.mul(localMatrix, localMatrix);
                }
            }
            case ATTRIBUTES -> {
                JsonObject transformObject = transform.getAsJsonObject();
                JsonArray locArray = transformObject.get("loc").getAsJsonArray();
                JsonArray rotArray = transformObject.get("rot").getAsJsonArray();
                JsonArray scaArray = transformObject.get("sca").getAsJsonArray();
                Transform boneLocalTransform =
                    new Transform(
                        new Vec3(
                            GsonHelper.convertToFloat(locArray.get(0), "loc"),
                            GsonHelper.convertToFloat(locArray.get(1), "loc"),
                            GsonHelper.convertToFloat(locArray.get(2), "loc")
                        ),
                        new Quaterniond(
                            GsonHelper.convertToFloat(rotArray.get(1), "rot"),
                            GsonHelper.convertToFloat(rotArray.get(2), "rot"),
                            GsonHelper.convertToFloat(rotArray.get(3), "rot"),
                            GsonHelper.convertToFloat(rotArray.get(0), "rot")
                        ),
                        new Vec3(
                            GsonHelper.convertToFloat(scaArray.get(0), "sca"),
                            GsonHelper.convertToFloat(scaArray.get(1), "sca"),
                            GsonHelper.convertToFloat(scaArray.get(2), "sca")
                        )
                    );

                localMatrix = boneLocalTransform.toMatrix();

                if (root) {
                    BLENDER_TO_MINECRAFT_COORD_SYSTEM.mul(localMatrix, localMatrix);
                }
            }
        }

        Bone bone = new Bone(name, boneNamesToIds.get(name), localMatrix);
        boneNameToBone.put(name, bone);

        if (object.has("children")) {
            for (JsonElement children : GsonHelper.getAsJsonArray(object, "children")) {
                bone.addChildBones(readBone(GsonHelper.convertToJsonObject(children, "child_bone"), boneNamesToIds, boneNameToBone, transformFormat, false));
            }
        }

        return bone;
    }

    @Override
    public AnimationClip loadAnimationClip(AssetAccessor<? extends Armature> armature)
        throws ResourceLoadingFailureException
    {
        try {
            TransformFormat transformFormat = getAsTransformFormatOrDefault(jsonObject, "format");
            JsonArray array = GsonHelper.getAsJsonArray(jsonObject, "animation");
            AnimationClip.Builder clipBuilder = AnimationClip.builder();
            boolean root = true;

            for (JsonElement element : array) {
                JsonObject jointAnimation = GsonHelper.convertToJsonObject(element, "animation");
                String name = GsonHelper.getAsString(jointAnimation, "name");
                Bone bone = armature.get().getBoneByName(name);

                // Skip the bone that doesn't exist in armature
                if (bone == null) {
                    continue;
                }

                KeyframeSheet sheet = getTransformSheet(jointAnimation, bone.getLocalTransform().invert(new Matrix4f()), root, transformFormat);
                clipBuilder.addBoneAnimation(name, sheet);
                root = false;
            }

            return new AnimationClip(clipBuilder);
        } catch (JsonSyntaxException e) {
            throw new ResourceLoadingFailureException(resourcePath, e);
        }
    }

    /// @param invLocalTransform    nullable if transformFormat == [TransformFormat#ATTRIBUTES]. When fully port matrix animation to attribute based animation, remove this parameter.
    /// @param rootCorrection       no matter what the value is if transformFormat == [TransformFormat#ATTRIBUTES]
    private KeyframeSheet getTransformSheet(JsonObject jointAnimationObject, @Nullable Matrix4f invLocalTransform, boolean rootCorrection, TransformFormat transformFormat)
        throws JsonSyntaxException
    {
        JsonArray timeArray = GsonHelper.getAsJsonArray(jointAnimationObject, "time");
        JsonArray transformArray = GsonHelper.getAsJsonArray(jointAnimationObject, "transform");

        if (timeArray.size() != transformArray.size()) {
            throw new ResourceLoadingFailureException(
                resourcePath,
                "Can't read transform sheet: the size of timestamp and transform array is different."
                    + "timestamp array size: " + timeArray.size() + ", transform array size: " + transformArray.size()
            );
        }

        int timesCount = timeArray.size();
        List<Keyframe> keyframeList = new ArrayList<>();
        float[] tempMatrixStorage = new float[16];

        for (int i = 0; i < timesCount; i++) {
            float timeStamp = timeArray.get(i).getAsFloat();

            if (timeStamp < 0.0F) {
                continue;
            }

            // WORKAROUND: The case when transform format is wrongly specified!
            if (transformFormat == TransformFormat.ATTRIBUTES && transformArray.get(i).isJsonArray()) {
                transformFormat = TransformFormat.MATRIX;
            } else if (transformFormat == TransformFormat.MATRIX && transformArray.get(i).isJsonObject()) {
                transformFormat = TransformFormat.ATTRIBUTES;
            }

            switch (transformFormat) {
                case MATRIX -> {
                    JsonArray matrixArray = GsonHelper.convertToJsonArray(transformArray.get(i), "transform");

                    for (int j = 0; j < 16; j++) {
                        tempMatrixStorage[j] = GsonHelper.convertToFloat(matrixArray.get(j), "matrix");
                    }

                    Matrix4f matrix = new Matrix4f().set(tempMatrixStorage);
                    matrix.transpose();

                    if (rootCorrection) {
                        BLENDER_TO_MINECRAFT_COORD_SYSTEM.mul(matrix, matrix);
                    }

                    assert invLocalTransform != null;
                    invLocalTransform.mul(matrix, matrix);

                    Transform transform = Transform.fromMatrix(matrix);
                    transform.rot().normalize();
                    keyframeList.add(new Keyframe(timeStamp, transform));
                }
                case ATTRIBUTES -> {
                    JsonObject transformObject = GsonHelper.convertToJsonObject(transformArray.get(i), "transform");
                    JsonArray locArray = GsonHelper.getAsJsonArray(transformObject, "loc");
                    JsonArray rotArray = GsonHelper.getAsJsonArray(transformObject, "rot");
                    JsonArray scaArray = GsonHelper.getAsJsonArray(transformObject, "sca");
                    Transform transform =
                        new Transform(
                            new Vec3(
                                GsonHelper.convertToFloat(locArray.get(0), "loc"),
                                GsonHelper.convertToFloat(locArray.get(1), "loc"),
                                GsonHelper.convertToFloat(locArray.get(2), "loc")
                            ),
                            new Quaterniond(
                                GsonHelper.convertToFloat(rotArray.get(1), "rot"),
                                GsonHelper.convertToFloat(rotArray.get(2), "rot"),
                                GsonHelper.convertToFloat(rotArray.get(3), "rot"),
                                GsonHelper.convertToFloat(rotArray.get(0), "rot")
                            ),
                            new Vec3(
                                GsonHelper.convertToFloat(scaArray.get(0), "sca"),
                                GsonHelper.convertToFloat(scaArray.get(1), "sca"),
                                GsonHelper.convertToFloat(scaArray.get(2), "sca")
                            )
                        );

                    keyframeList.add(new Keyframe(timeStamp, transform));
                }
            }
        }

        return new KeyframeSheet(keyframeList);
    }

    public static TransformFormat getAsTransformFormatOrDefault(JsonObject jsonObject, String propertyName) {
        return jsonObject.has(propertyName) ? ParseUtils.enumValueOfOrNull(TransformFormat.class, GsonHelper.getAsString(jsonObject, propertyName)) : TransformFormat.MATRIX;
    }

    /// Determines how the transform is expressed in json
    ///
    /// [TransformFormat#MATRIX] be like,
    ///
    /// (0, 1, 2, ..., 15)
    ///
    /// [TransformFormat#ATTRIBUTES] be like,
    ///
    /// {
    ///   "loc": (0, 0, 0),
    ///   "rot": (0, 0, 0, 1),
    ///   "sca": (1, 1, 1),
    /// }
    ///
    /// The attribute format is more recommended since animation transforms are always stored in [Transform] that is
    /// represented by loc, rot, scale
    public enum TransformFormat {
        MATRIX, ATTRIBUTES
    }
}