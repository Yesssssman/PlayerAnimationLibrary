package com.yesman.epicfight.core;

/// Common functionalities shared between the platform client entrypoints.
public final class EpicFightClient {
    private EpicFightClient() {
    }

    /// Called on each mod loader's mod entry point class's constructor
    public static void onModClassConstructor() {
        /*
        InputAction.ENUM_MANAGER.registerEnumCls(EpicFight.MODID, EpicFightInputAction.class);
        InputAction.ENUM_MANAGER.registerEnumCls("minecraft", MinecraftInputAction .class);
        WidgetTheme.ENUM_MANAGER.registerEnumCls(EpicFight.MODID, ColorDeterminator.Theme.class);
        WidgetTheme.ENUM_MANAGER.registerEnumCls(EpicFight.MODID, AnchoredButton.BuiltInTheme.class);
         */
    }

    /// Called on mod loader lifecycle hook that builds all mods
    public static void onConstructMod() {
        /*
        InputAction.ENUM_MANAGER.loadEnum();
        WidgetTheme.ENUM_MANAGER.loadEnum();

         */
    }
}
