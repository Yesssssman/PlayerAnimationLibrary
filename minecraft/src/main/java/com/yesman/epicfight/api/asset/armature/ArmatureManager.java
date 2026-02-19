package com.yesman.epicfight.api.asset.armature;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.DynamicAssetManager;
import com.yesman.epicfight.api.asset.animation.AnimationManager;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.armature.Armature;
import com.yesman.epicfight.core.asset.loader.BoneAnimationLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public final class ArmatureManager extends DynamicAssetManager<Armature> {
    public static final ArmatureManager INSTANCE = new ArmatureManager();

    public static ArmatureManager getInstance() {
        return INSTANCE;
    }

    /// Returns an animation accessor by animation location
    public static <T extends Armature> AssetAccessor<T> accessor(String namespace, String path, BoneAnimationLoader.ArmatureConstructor<T> armatureConstructor) {
        AssetAccessor<T> accessor = new ArmatureManager.ArmatureAccessor<>(Identifier.fromNamespaceAndPath(namespace, "animmodels/armatures/" + path), armatureConstructor);
        INSTANCE.accessors.putIfAbsent(Identifier.fromNamespaceAndPath(namespace, path), accessor);

        return accessor;
    }

    /// Accessors are managed as registry to be synchronized with [AnimationManager]
    private final Map<Identifier, AssetAccessor<? extends Armature>> accessors = new HashMap<>();

    /// Returns an asset accessor by id
    ///
    /// This method is internal use only to get a bound armature to animation data instead of creating a new accessor
    /// so that the armatures with different types are created by [ArmatureAccessor#armatureConstructor]
    @ApiStatus.Internal
    public AssetAccessor<? extends Armature> getAccessorById(Identifier identifier) {
        return accessors.get(identifier);
    }

    /// Accessor for animation data stored in [AnimationClip]
    private record ArmatureAccessor<T extends Armature>(Identifier identifier, BoneAnimationLoader.ArmatureConstructor<T> armatureConstructor) implements AssetAccessor<T> {
        @Override @SuppressWarnings("unchecked")
        public T get() {
            return (T)INSTANCE.loadedObjectsRegistry.computeIfAbsent(identifier, id ->
                BoneAnimationLoader.getLoader(id, Minecraft.getInstance().getResourceManager()).loadArmature(armatureConstructor)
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
            } else if (obj instanceof ArmatureManager.ArmatureAccessor(Identifier identifier1, BoneAnimationLoader.ArmatureConstructor<?> _)) {
                return identifier.equals(identifier1);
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