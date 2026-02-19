package com.yesman.epicfight.core;

import com.yesman.epicfight.api.asset.animation.AnimationInterfaceKey;
import com.yesman.epicfight.api.asset.animation.notify.EpicFightAnimationInterfaceKey;
import com.yesman.epicfight.client.api.asset.animation.FSMAnimationState;
import com.yesman.epicfight.client.api.asset.animation.impl.EpicFightAnimationState;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;
import java.util.function.Function;

/// Common functionalities shared between the platform entry points.
public final class EpicFight {
    private EpicFight() {
    }

    public static final String MODID = "epicfight";
    public static final String EPICSKINS_MODID = "epicskins";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public static void logAndStacktraceIfDevSide(BiConsumer<Logger, String> logFunction, String message, Function<String, Throwable> exceptionProvider) {
        logAndStacktraceIfDevSide(logFunction, message, exceptionProvider, message);
    }

    public static void logAndStacktraceIfDevSide(BiConsumer<Logger, String> logFunction, String message, Function<String, Throwable> exceptionProvider, String stackTraceMessage) {
        logFunction.accept(LOGGER, message);
        stacktraceIfDevSide(message, exceptionProvider, stackTraceMessage);
    }

    public static void stacktraceIfDevSide(String message, Function<String, Throwable> exceptionProvider) {
        stacktraceIfDevSide(message, exceptionProvider, message);
    }

    public static void stacktraceIfDevSide(String message, Function<String, Throwable> exceptionProvider, String stackTraceMessage) {
        //if (exceptionProvider != null && EpicFightSharedConstants.IS_DEV_ENV) {
        //    exceptionProvider.apply(stackTraceMessage).printStackTrace();
        //}
    }

    /// Creates an identifier that points to an Epic Fight resource.
    ///
    /// This was called `identifier` and not `resourceLocation` since [Mojang renamed `ResourceLocation` to `Identifier` in 1.21.11](https://neoforged.net/news/21.11release/#renaming-of-resourcelocation-to-identifier).
    public static @NotNull Identifier identifier(@NotNull final String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    /// Returns a string prefixed by "mod id + colon"
    /// ```
    /// prefixId(weapon) -> "epicfight:weapon"
    /// ```
    public static String prefixId(String s) {
        return String.format("%s:%s", MODID, s);
    }

    /// Initializes common functionalities.
    ///
    /// Provides the global [ModPlatform] instance given by the mod platform (e.g., NeoForge, Fabric)
    /// to common vanilla code for sharing.
    // public static void initialize(@NotNull final ModPlatform platform) {
    //    ModPlatformProvider.initialize(platform);
    //}

    /// Called on each mod loader's mod entry point class's constructor
    public static void onModClassConstructor() {
        /*
        LivingMotion.ENUM_MANAGER.registerEnumCls(MODID, LivingMotions.class);
        SkillCategory.ENUM_MANAGER.registerEnumCls(MODID, EpicFightSkillCategories.class);
        SkillSlot.ENUM_MANAGER.registerEnumCls(MODID, EpicFightSkillSlots.class);
        WeaponStance.ENUM_MANAGER.registerEnumCls(MODID, CapabilityItem.Styles.class);
        WeaponCategory.ENUM_MANAGER.registerEnumCls(MODID, EpicFightWeaponCategories.class);
        Faction.ENUM_MANAGER.registerEnumCls(MODID, Factions.class);
        EntityPairingPacketType.ENUM_MANAGER.registerEnumCls(MODID, EntityPairingPacketTypes.class);
         */

        AnimationInterfaceKey.ENUM_MANAGER.registerEnumCls(MODID, EpicFightAnimationInterfaceKey.class);
        FSMAnimationState.ENUM_MANAGER.registerEnumCls(MODID, EpicFightAnimationState.class);
    }

    /// Called on mod loader lifecycle hook that builds all mods
    public static void onConstructMod() {
        /*
        LivingMotion.ENUM_MANAGER.loadEnum();
        SkillCategory.ENUM_MANAGER.loadEnum();
        SkillSlot.ENUM_MANAGER.loadEnum();
        WeaponStance.ENUM_MANAGER.loadEnum();
        WeaponCategory.ENUM_MANAGER.loadEnum();
        Faction.ENUM_MANAGER.loadEnum();
        EntityPairingPacketType.ENUM_MANAGER.loadEnum();
         */
    }
}
