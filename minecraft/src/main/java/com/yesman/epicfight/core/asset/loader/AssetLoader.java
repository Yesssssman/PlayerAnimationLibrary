package com.yesman.epicfight.core.asset.loader;

import com.yesman.epicfight.api.asset.AssetAccessor;
import net.minecraft.resources.Identifier;

/// Read asset files in the resource pool, returns asset objects
/// that are actually used in game.
///
/// Avoid manual asset loads. Use [AssetAccessor] which forward
/// declares an assets and load the asset object in the first
/// reference.
public interface AssetLoader {
    /// A resource path identifier
    Identifier resourcePath();
}
