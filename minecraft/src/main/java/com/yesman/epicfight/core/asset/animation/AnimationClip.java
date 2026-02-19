package com.yesman.epicfight.core.asset.animation;

import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;

/// An animation asset that holds
public final class AnimationClip {
    /// Bone keyframe sheet by names
    private final Map<String, KeyframeSheet> boneTransforms;

    /// Baked timestamps to ease the searching
    private final float[] timeStamps;

    /// A max frame time
    private final float totalTime;

    public AnimationClip(Builder builder) {
        TreeSet<Float> allTimeStamps = new TreeSet<> ();

        // Gather all timestamps of bone animation to bake keyframe sheets
        builder.boneAnimations.values().forEach(keyframeSheet -> {
            keyframeSheet.forEach((_, keyframe) -> {
                allTimeStamps.add(keyframe.timeStamp());
            });
        });

        ImmutableMap.Builder<@NonNull String, @NonNull KeyframeSheet> bakedJointTransforms = ImmutableMap.builder();

        builder.boneAnimations.forEach((jointName, keyframeSheet) -> {
            // Bake keyframe sheet by all timestamps
            bakedJointTransforms.put(jointName, KeyframeSheet.bakeKeyframes(keyframeSheet, allTimeStamps));
        });

        boneTransforms = bakedJointTransforms.build();
        timeStamps = new float[allTimeStamps.size()];

        int i = 0;

        for (float f : allTimeStamps) {
            timeStamps[i] = f;
            ++i;
        }

        totalTime = allTimeStamps.getLast();
    }

    /// Returns whether the clip has a bone transform
    public boolean hasBoneTransform(String boneName) {
        return boneTransforms.containsKey(boneName);
    }

    /// Returns a bone transform
    public @Nullable KeyframeSheet getBoneTransform(String boneName) {
        return boneTransforms.get(boneName);
    }

    /// Returns pose in a time
    public Pose getPose(float time) {
        Pose pose = new Pose();

        if (time < 0.0F) {
            time = totalTime + time;
        }

        // Binary search
        int begin = 0, end = timeStamps.length - 1;

        while (end - begin > 1) {
            int i = begin + (end - begin) / 2;

            if (timeStamps[i] <= time && timeStamps[i+1] > time) {
                begin = i;
                end = i+1;
                break;
            } else {
                if (timeStamps[i] > time) {
                    end = i;
                } else if (timeStamps[i+1] <= time) {
                    begin = i;
                }
            }
        }

        for (String jointName : boneTransforms.keySet()) {
            pose.putBoneTransform(jointName, boneTransforms.get(jointName).getTransformAt(begin, end, time));
        }

        return pose;
    }

    /// Returns a total frame time
    public float getTotalTime() {
        return totalTime;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Map<String, KeyframeSheet> boneAnimations = new HashMap<> ();

        public void addBoneAnimation(String boneName, KeyframeSheet keyframeSheet) {
            boneAnimations.put(boneName, keyframeSheet);
        }
    }
}