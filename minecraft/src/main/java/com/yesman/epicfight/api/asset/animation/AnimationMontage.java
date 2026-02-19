package com.yesman.epicfight.api.asset.animation;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.animation.notify.AnimationNotify;
import com.yesman.epicfight.api.asset.animation.notify.AnimationNotifyState;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.core.asset.animation.Pose;
import com.yesman.epicfight.core.math.TimeWindow;

import java.util.*;

/// A playable animation with complex tasks and events based on the playback time.
/// Run by [AnimationMontagePlayer] to modify states of the owner.
///
/// Supports client-server synchronization based on data pack system.
///
/// If you don't need such complex animation system, use [AnimationSequence] with
/// only information that defined in [PlayableAnimation].
///
/// Inspired by Unreal Engine 5's
/// [Animation Montage](https://dev.epicgames.com/documentation/unreal-engine/animation-montage-in-unreal-engine)
/// system. So the most terminologies are from the engine.
public final class AnimationMontage implements PlayableAnimation {
    public static final Codec<AnimationMontage> CODEC = RecordCodecBuilder.create(
        instance ->
            instance.group(
                AnimationManager.CODEC.fieldOf("animation_path").forGetter(AnimationMontage::getAnimClip),
                Codec.BOOL.fieldOf("looping").forGetter(AnimationMontage::loops),
                Codec.FLOAT.fieldOf("fade_in_time").forGetter(AnimationMontage::fadeInTime),
                Codec.FLOAT.fieldOf("fade_out_time").forGetter(AnimationMontage::fadeOutTime)
            )
            .apply(instance, /*AnimationMontage::new*/ (a, b, c, d) -> new AnimationMontage(null, null, null, null, null, false, 0.0F, 0.0F)) // TODO: lazy compile fix
    );

    private final Map<Float, AnimationNotify<?>> notifies = new TreeMap<>(Float::compareTo);
    private final Map<TimeWindow, AnimationNotifyState<?>> notifyStates = new TreeMap<>(TimeWindow::compareTo);

    private final Map<String, Float> sections = new HashMap<>();
    private final Map<String, String> sectionPlayingOrder = new HashMap<>();

    /// Clip will remain as null until the montage loaded to an animation player
    private final AssetAccessor<AnimationClip> animClip;

    /// Returns whether the montage resets playback time when animation is done
    private final boolean loops;

    /// Pose blending time when montage starts to play
    private final float fadeInTime;

    /// Pose blending time when montage terminates
    private final float fadeOutTime;

    /// Converse from data-friendly structures, to ease parsing
    private AnimationMontage(
        List<Pair<Float, AnimationNotify<?>>> notifies,
        List<Pair<TimeWindow, AnimationNotifyState<?>>> notifyStates,
        List<Pair<String, Float>> sections,
        List<Pair<String, String>> sectionPlayingOrders,
        AssetAccessor<AnimationClip> animClip,
        boolean loops,
        float fadeInTime,
        float fadeOutTime
    ) {
        this.animClip = animClip;
        this.loops = loops;
        this.fadeInTime = fadeInTime;
        this.fadeOutTime = fadeOutTime;
    }

    public AssetAccessor<AnimationClip> getAnimClip() {
        return animClip;
    }

    public float fadeInTime() {
        return fadeInTime;
    }

    public float fadeOutTime() {
        return fadeOutTime;
    }

    public void tick(LivingEntityPatch<?> entityPatch, float prevElapsedTime, float currentElapsedTime) {
        for (Map.Entry<Float, AnimationNotify<?>> entry : this.notifies.entrySet()) {
            if (prevElapsedTime < entry.getKey() && entry.getKey() <= currentElapsedTime) {
                entry.getValue().tryActivate(this, entityPatch, prevElapsedTime, currentElapsedTime);
            }
        }

        for (Map.Entry<TimeWindow, AnimationNotifyState<?>> animNotifyState : this.notifyStates.entrySet()) {
            animNotifyState.getValue().tryActivate(this, entityPatch, animNotifyState.getKey(), prevElapsedTime, currentElapsedTime);
        }
    }

    @Override
    public Pose getPose(float time) {
        return animClip.get().getPose(time);
    }

    @Override
    public float getTotalFrameTime() {
        return animClip.get().getTotalTime();
    }

    @Override
    public boolean loops() {
        return loops;
    }

    public static class Builder {
        final Set<AnimationNotify<?>> notifies = new TreeSet<>(AnimationNotify::compareTo);
        final Set<AnimationNotifyState<?>> notifyStates = new TreeSet<>(AnimationNotifyState::compareTo);
        final Map<String, Float> customSections = new HashMap<>();
        final Map<String, String> sectionPlayOrder = new HashMap<>();
        AssetAccessor<AnimationClip> animClip;
        float fadeInTime;
        float fadeOutTime;

        /// Add a notify in
        public Builder addAnimationNotify(AnimationNotify<?> notify) {
            notifies.add(notify);
            return this;
        }

        public Builder addAnimationNotifyState(AnimationNotifyState<?> notifyState) {
            notifyStates.add(notifyState);
            return this;
        }

        public Builder createMontageSectionAt(String sectionName, float time) {
            customSections.put(sectionName, time);
            return this;
        }

        public Builder setSectionPlayingOrder(String from, String to) {
            sectionPlayOrder.put(from, to);
            return this;
        }

        public Builder animClip(AssetAccessor<AnimationClip> animClip) {
            this.animClip = animClip;
            return this;
        }

        public Builder fadeInTime(float fadeInTime) {
            this.fadeInTime = fadeInTime;
            return this;
        }

        public Builder fadeOutTime(float fadeOutTime) {
            this.fadeOutTime = fadeOutTime;
            return this;
        }

        public AnimationMontage create() {
            return null; // TODO return value
        }
    }
}
