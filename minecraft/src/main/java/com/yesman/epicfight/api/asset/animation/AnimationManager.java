package com.yesman.epicfight.api.asset.animation;

import com.mojang.serialization.Codec;
import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.DynamicAssetManager;
import com.yesman.epicfight.api.asset.armature.ArmatureManager;
import com.yesman.epicfight.core.asset.loader.BoneAnimationLoader;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.armature.Armature;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.text.MessageFormat;

public final class AnimationManager extends DynamicAssetManager<AnimationClip> {
    public static final Codec<AssetAccessor<AnimationClip>> CODEC =
        Identifier.CODEC.xmap(AnimationManager::accessor, AssetAccessor::identifier);

    public static final AnimationManager INSTANCE = new AnimationManager();

    public static AnimationManager getInstance() {
        return INSTANCE;
    }

    /// Returns an animation accessor by animation location
    public static AssetAccessor<AnimationClip> accessor(Identifier path)
        throws IllegalArgumentException
    {
        AssetAccessor<? extends Armature> armature =
            ArmatureManager.getInstance().getAccessorById(
                Identifier.fromNamespaceAndPath(
                    path.getNamespace(),
                    path.getPath().substring(0, path.getPath().indexOf("/"))
                )
            );

        return new AnimationAccessor(
            Identifier.fromNamespaceAndPath(path.getNamespace(), "animmodels/animations/" + path.getPath()),
            armature
        );
    }

    /// Returns an animation accessor with explicit armature parameter that is used on generating the animation in Blender.
    public static AssetAccessor<AnimationClip> accessor(String animPath, AssetAccessor<? extends Armature> armature)
        throws IllegalArgumentException
    {
        if (armature.isEmpty()) {
            throw new IllegalArgumentException(
                MessageFormat.format(
                    "Can not create animation accessor for {0} because armature {1} is invalid!",
                    animPath,
                    armature.identifier()
                )
            );
        }

        return new AnimationAccessor(
            Identifier.fromNamespaceAndPath(
                armature.identifier().getNamespace(),
                armature.identifier().getPath().replaceAll("armatures/", "animations/") + "/" + animPath
            ),
            armature
        );
    }

    /// Accessor for animation data stored in [AnimationClip]
    private record AnimationAccessor(
        Identifier identifier,
        AssetAccessor<? extends Armature> armature
    ) implements AssetAccessor<AnimationClip> {
        @Override
        public AnimationClip get() {
            return INSTANCE.loadedObjectsRegistry.computeIfAbsent(identifier, id ->
                BoneAnimationLoader.getLoader(id, Minecraft.getInstance().getResourceManager())
                    .loadAnimationClip(armature)
            );
        }

        @Override
        public @NonNull String toString() {
            return identifier.toString();
        }

        @Override
        public int hashCode() {
            return identifier.hashCode();
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            } else if (obj instanceof AnimationAccessor(Identifier animPath1, AssetAccessor<? extends Armature> _)) {
                return identifier.equals(animPath1);
            } else if (obj instanceof Identifier rl) {
                return identifier.equals(rl);
            } else if (obj instanceof String name) {
                return identifier.toString().equals(name);
            } else {
                return false;
            }
        }
    }
}
