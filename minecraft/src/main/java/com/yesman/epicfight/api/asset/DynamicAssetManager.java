package com.yesman.epicfight.api.asset;

import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/// An asset manager for heavy-weight binary assets, like meshes, armatures, and animations.
///
/// Loading an asset is done on the first reference, not when the game starts.
///
/// Use [AssetAccessor] to get, and check usability of assets.
public abstract class DynamicAssetManager<T> {
    protected final Map<Identifier, T> loadedObjectsRegistry = new HashMap<>();

    /// All managers are instantiated by singleton pattern
    protected DynamicAssetManager() {}

    /// On resource pack reload, it doesn't reload all the assets but just
    /// clear the registry to effectively reload at the next reference.
    public void onAssetReloaded() {
        loadedObjectsRegistry.clear();
    }
}
