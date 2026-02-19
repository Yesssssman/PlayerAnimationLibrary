package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.animation.PlayableAnimation;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.animation.Pose;

import java.util.*;

/// A mixture of multiple animation nodes placed in 1D array shape
public final class BlendSpace2D<T extends Number> implements PlayableAnimation {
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

    private record Node<T1, T2>(T1 x, T2 y, AssetAccessor<AnimationClip> animation) {
    }

    public static <T1 extends Number, T2 extends Number> BlendSpace2DBuilder<T1, T2> builder(Comparator<T1> comparator1, Comparator<T2> comparator2) {
        return new BlendSpace2DBuilder<> (comparator1, comparator2);
    }

    public static class BlendSpace2DBuilder<T1 extends Number, T2 extends Number> {
        boolean loops = false;
        float fadeInTime = 0.25F;
        float fadeOutTime = 0.25F;
        final Set<T1> horizontalAxes;
        final Set<T2> verticalAxes;
        final List<Node<T1, T2>> nodes = new ArrayList<>();

        public BlendSpace2DBuilder(Comparator<T1> comparator1, Comparator<T2> comparator2) {
            horizontalAxes = new TreeSet<>(comparator1);
            verticalAxes = new TreeSet<>(comparator2);
        }

        public BlendSpace2DBuilder<T1, T2> loops(boolean loops) {
            this.loops = loops;
            return this;
        }

        public BlendSpace2DBuilder<T1, T2> fadeInTime(float fadeInTime) {
            this.fadeInTime = fadeInTime;
            return this;
        }

        public BlendSpace2DBuilder<T1, T2> fadeOutTime(float fadeOutTime) {
            this.fadeOutTime = fadeOutTime;
            return this;
        }

        public BlendSpace2DBuilder<T1, T2> putNode(T1 x, T2 y, AssetAccessor<? extends AnimationClip> animation) {
            nodes.add(new Node(x, y, animation));
            return this;
        }
    }
}
