package com.yesman.epicfight.client.api.asset.mesh;

import com.yesman.epicfight.api.asset.AssetAccessor;
import com.yesman.epicfight.api.asset.DynamicAssetManager;
import com.yesman.epicfight.client.core.asset.loader.MeshLoader;
import com.yesman.epicfight.client.core.asset.mesh.Mesh;
import com.yesman.epicfight.client.core.asset.mesh.SkeletalMesh;
import com.yesman.epicfight.client.core.asset.mesh.StaticMesh;
import com.yesman.epicfight.core.asset.animation.AnimationClip;
import com.yesman.epicfight.core.asset.armature.Armature;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public final class MeshManager extends DynamicAssetManager<Mesh<?>> {
    public static final MeshManager INSTANCE = new MeshManager();

    public static MeshManager getInstance() {
        return INSTANCE;
    }

    /// Returns a [StaticMesh] accessor by id
    ///
    /// Assets are loaded in first reference, by [AssetAccessor#get].
    public static <T extends StaticMesh> AssetAccessor<T> staticMesh(
        String namespace,
        String path,
        MeshLoader.MeshConstructor<T, Mesh.CommonMeshBuilder<?>> meshConstructor
    ) throws IllegalArgumentException {
        return new StaticMeshAccessor<>(
            Identifier.fromNamespaceAndPath(namespace, "animmodels/meshes/" + path),
            meshConstructor
        );
    }

    /// Returns a [SkeletalMesh] accessor by id
    ///
    /// Assets are loaded in first reference, by [AssetAccessor#get].
    public static <T extends SkeletalMesh> AssetAccessor<T> skeletalMesh(
        String namespace,
        String path,
        MeshLoader.MeshConstructor<T, SkeletalMesh.SkeletalMeshBuilder> meshConstructor,
        AssetAccessor<? extends Armature> armature
    ) throws IllegalArgumentException {
        return new SkeletalMeshAccessor<>(
            Identifier.fromNamespaceAndPath(namespace, "animmodels/meshes/" + path),
            meshConstructor,
            armature
        );
    }

    @Override
    public void onAssetReloaded() {
        for (Mesh<?> mesh : loadedObjectsRegistry.values()) {
            // Explicit call to release buffers
            mesh.destroy();
        }

        super.onAssetReloaded();
    }

    /// Accessor for [StaticMesh]
    private record StaticMeshAccessor<T extends StaticMesh>(
        Identifier identifier,
        MeshLoader.MeshConstructor<T, Mesh.CommonMeshBuilder<?>> meshConstructor
    ) implements AssetAccessor<T> {
        @Override @SuppressWarnings("unchecked")
        public T get() {
            return (T)INSTANCE.loadedObjectsRegistry.computeIfAbsent(identifier, id ->
                MeshLoader.getLoader(id, Minecraft.getInstance().getResourceManager())
                    .loadStaticMesh(meshConstructor)
            );
        }

        @Override
        public @NotNull String toString() {
            return identifier.toString();
        }

        @Override
        public int hashCode() {
            return identifier.hashCode();
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            } else if (obj instanceof StaticMeshAccessor(Identifier identifier1, MeshLoader.MeshConstructor<?, ?> _)) {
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

    /// Accessor for animation data stored in [AnimationClip]
    private record SkeletalMeshAccessor<T extends SkeletalMesh>(
        Identifier identifier,
        MeshLoader.MeshConstructor<T, SkeletalMesh.SkeletalMeshBuilder> meshConstructor,
        AssetAccessor<? extends Armature> armature
    ) implements AssetAccessor<T> {
        @Override @SuppressWarnings("unchecked")
        public T get() {
            return (T)INSTANCE.loadedObjectsRegistry.computeIfAbsent(
                identifier,
                id -> MeshLoader.getLoader(id, Minecraft.getInstance().getResourceManager())
                        .loadSkeletalMesh(meshConstructor, armature)
            );
        }

        @Override
        public @NotNull String toString() {
            return identifier.toString();
        }

        @Override
        public int hashCode() {
            return identifier.hashCode();
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            } else if (obj instanceof StaticMeshAccessor(Identifier identifier1, MeshLoader.MeshConstructor<?, ?> _)) {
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