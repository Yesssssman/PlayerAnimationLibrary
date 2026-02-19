package com.yesman.epicfight.client.api.asset.animation;

import com.yesman.epicfight.api.asset.animation.AnimationDriver;
import com.yesman.epicfight.api.asset.animation.EmptyAnimationDriver;
import com.yesman.epicfight.api.asset.animation.PlayableAnimation;
import com.yesman.epicfight.api.entity.LivingEntityPatch;
import com.yesman.epicfight.client.api.asset.animation.impl.EpicFightAnimationState;
import com.yesman.epicfight.core.asset.animation.Pose;
import com.yesman.epicfight.core.math.model.*;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/// A state machine that runs on the [#owner]'s lifecycle to play its locomotion.
public final class AnimationStateMachine<T extends LivingEntityPatch<?>>
    implements FiniteStateMachine<T, FSMAnimationState, AnimationStateMachine<?>.AnimationStateInstance>, AnimationDriver
{
    private final T owner;
    private final StateModel<FSMAnimationState, AnimationStateMachine<?>.AnimationStateInstance, AnimationStateMachine<?>> stateModel;
    private FSMAnimationState state = EpicFightAnimationState.ENTRY;

    private boolean firstCome;

    @NotNull
    private AnimationDriver lastDriver;

    public AnimationStateMachine(T owner, StateModel.StateModelBuilder<FSMAnimationState, AnimationStateMachine<?>.AnimationStateInstance, AnimationStateMachine<?>> stateModelBuilder) {
        this.owner = owner;
        stateModel = stateModelBuilder.build(this);

        // Initialize with entry driver, an empty driver
        lastDriver = stateModel.getStateInstance(state).animDriver;
    }

    private AnimationStateInstance createInstance(List<Transition<?, ?, ?>> transitions, FSMAnimationState state, AnimationDriver animDriver) {
        return new AnimationStateInstance(transitions, state, animDriver);
    }

    @Override
    public FSMAnimationState getState() {
        return state;
    }

    @Override
    public StateModel<FSMAnimationState, AnimationStateMachine<?>.AnimationStateInstance, AnimationStateMachine<?>> getStateModel() {
        return stateModel;
    }

    @Override
    public T getOwner() {
        return owner;
    }

    @Override
    public FSMAnimationState getEntryState() {
        return EpicFightAnimationState.ENTRY;
    }

    @Override
    public FSMAnimationState getExitState() {
        return EpicFightAnimationState.EXIT;
    }

    @Override
    public void setState(FSMAnimationState state) {
        this.state = state;
    }

    @Override
    public Pose getPose() {
        AnimationDriver animDriver = stateModel.getStateInstance(getState()).animDriver;

        //System.out.println("last driver " + lastDriver.getWeight());
        //System.out.println("current driver " + animDriver.getWeight());

        return Pose.blendPoses(lastDriver.getPose(), lastDriver.getWeight(), animDriver.getPose(), animDriver.getWeight());
    }

    @Override
    public @Nullable PlayableAnimation getLoadedAnimation() {
        return stateModel.getStateInstance(getState()).animDriver.getLoadedAnimation();
    }

    /// Updates animation time of each state's animation driver.
    @Override
    public void update(float frameTime) {
        // Updates the previous driver when fading is progressing
        if (0.0F < lastDriver.getWeight()) {
            lastDriver.update(frameTime);
            //System.out.println("Old driver " + lastDriver.getWeight() +" "+ lastDriver.getLoadedAnimation());
        }

        //System.out.println("Current driver " + stateModel.getStateInstance(getState()).animDriver.getWeight() +" "+ stateModel.getStateInstance(getState()).animDriver.getLoadedAnimation());
        stateModel.getStateInstance(getState()).animDriver.update(frameTime);
    }

    @Override
    public float getTime() {
        return stateModel.getStateInstance(getState()).animDriver.getTime();
    }

    /// Starts the state machine only when it's not running.
    @Override
    public void start() {
        if (getState() == EpicFightAnimationState.EXIT) {
            setState(EpicFightAnimationState.ENTRY);
        }
    }

    /// Called automatically on state being [EpicFightAnimationState#EXIT].
    @Override
    public void terminate() {
        if (getState() != EpicFightAnimationState.EXIT) {
            getStateModel().getStateInstance(getState()).animDriver.terminate();
        }
    }

    /// Weight starts fading-in and fading-out on entry and exit states and will keep
    /// 1.0 when state transition occurs.
    @Override
    public float getWeight() {
        // Judges whether it's a first played driver by a stateful variable. The entry
        // state is removed as soon as the machine starts.
        if (firstCome) {
            return stateModel.getStateInstance(getState()).animDriver.getWeight();
        }

        // Gets weight from last recorded anim driver when the state is exit
        if (getState() == EpicFightAnimationState.EXIT) {
            return lastDriver.getWeight();
        }

        return 1.0F;
    }

    @Override
    public boolean isFinished() {
        return stateModel.getStateInstance(getState()).animDriver.isFinished();
    }

    public static StateModel.StateModelBuilder<FSMAnimationState, AnimationStateMachine<?>.AnimationStateInstance, AnimationStateMachine<?>> stateModelBuilder() {
        return StateModel.builder(
            new AnimationInstanceStateBuilder(EpicFightAnimationState.ENTRY, new EmptyAnimationDriver()),
            new AnimationInstanceStateBuilder(EpicFightAnimationState.EXIT, new EmptyAnimationDriver())
        );
    }

    public static AnimationInstanceStateBuilder stateInstanceBuilder(FSMAnimationState state, AnimationDriver animDriver) {
        return new AnimationInstanceStateBuilder(state, animDriver);
    }

    public class AnimationStateInstance extends StateInstance<FSMAnimationState> {
        private final FSMAnimationState state;

        /// Null for entry, exit states
        private final AnimationDriver animDriver;

        private AnimationStateInstance(
            final List<Transition<?, ?, ?>> transitions,
            final FSMAnimationState state,
            final AnimationDriver animDriver
        ) {
            super(transitions);

            this.state = state;
            this.animDriver = animDriver;
        }

        /// State started by transition, reset the fade-in timer
        @Override
        public void onStart() {
            animDriver.start();
        }

        /// Set the last pose to fade out. If a new state is set by transition, fade time will be reset to 0 by [#onStart]
        @Override
        public void onStop() {
            // When entry state stops, i.e. when the machine starts, record "first come" true.
            firstCome = state == EpicFightAnimationState.ENTRY;
            animDriver.terminate();

            // Record the last driver
            lastDriver = animDriver;
        }

        /// Do nothing in here, poses are updated by [AnimationStateMachine#update]
        @Override
        protected boolean tick() {
            // Update the machine-in-machine
            if (animDriver instanceof AnimationStateMachine<?> stateMachine) {
                stateMachine.tick();
            }

            return true;
        }

        @Override
        public FSMAnimationState toSignature() {
            return state;
        }
    }

    public static final class AnimationInstanceStateBuilder
        extends StateModel.StateInstanceBuilder<FSMAnimationState, AnimationStateMachine<?>.AnimationStateInstance, AnimationStateMachine<?>>
    {
        private final FSMAnimationState state;
        private final AnimationDriver animDriver;

        private AnimationInstanceStateBuilder(final FSMAnimationState state, final AnimationDriver animDriver) {
            this.state = state;
            this.animDriver = animDriver;
        }

        @Override
        protected AnimationStateMachine<?>.AnimationStateInstance makeInstance(AnimationStateMachine<?> owner) {
            return owner.createInstance(transitions, state, animDriver);
        }
    }
}
