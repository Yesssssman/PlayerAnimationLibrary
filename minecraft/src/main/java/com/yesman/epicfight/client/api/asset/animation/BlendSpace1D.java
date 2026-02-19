package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.animation.PlayableAnimation;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.animation.Pose;

import java.util.Comparator;
import java.util.TreeMap;

/// A mixture of multiple animation nodes placed in 1D array shape
public final class BlendSpace1D<T extends Number> implements PlayableAnimation {
    @Override
    public Pose getPose(float time) {
        return null;
    }

    @Override
    public float fadeInTime() {
        return 0;
    }

    @Override
    public float fadeOutTime() {
        return 0;
    }

    @Override
    public float getTotalFrameTime() {
        return 0;
    }

    @Override
    public boolean loops() {
        return false;
    }

    public static <T extends Number> BlendSpace1DBuilder<T> builder(Comparator<T> comparator) {
        return new BlendSpace1DBuilder<> (comparator);
    }

    public static class BlendSpace1DBuilder<T extends Number> {
        boolean loops = false;
        final TreeMap<T, AssetAccessor<? extends AnimationClip>> nodes;

        public BlendSpace1DBuilder(Comparator<T> comparator) {
            nodes = new TreeMap<>(comparator);
        }

        public BlendSpace1DBuilder<T> putAnimationNodeAt(boolean loops) {
            this.loops = loops;
            return this;
        }

        public BlendSpace1DBuilder<T> putAnimationNodeAt(T position, AssetAccessor<? extends AnimationClip> animation) {
            nodes.put(position, animation);
            return this;
        }
    }
}
