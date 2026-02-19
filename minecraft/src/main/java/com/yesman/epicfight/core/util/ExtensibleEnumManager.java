package com.yesman.epicfight.core.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.yesman.epicfight.core.EpicFight;
import com.yesman.epicfight.core.util.helper.ParseUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/// A manager class for [ExtensibleEnum]
///
/// Declare a static field of enum manager instance in the root enum interface and use the manager to assign global id
/// and dynamically load enums in order
public final class ExtensibleEnumManager<T extends ExtensibleEnum> {
    private final Int2ObjectMap<T> enumsByOrdinal = new Int2ObjectLinkedOpenHashMap<>();
    private final BiMap<Identifier, T> enumsByIdentifier = HashBiMap.create();

    // Concurrent map since mod constructor is called asynchronously
    private final Map<String, TreeSet<Class<? extends ExtensibleEnum>>> enumClasses = new ConcurrentHashMap<> ();
    private final String enumType;
    private final Codec<T> codec;
    private int lastOrdinal = 0;

    public ExtensibleEnumManager(String enumType) {
        this.enumType = enumType;

        codec = Identifier.CODEC.comapFlatMap(
            identifier ->
                get(identifier)
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> String.format("Unknown enum object %s in %s", enumType, identifier))),
            ExtensibleEnum::identifier
        );
    }

    /// Register an enum class
    ///
    /// All enum classes inherits <T> must be registered to avoid naming, enum id crash
    ///
    /// This must be called in a constructor of mod entrypoint class
    public void registerEnumCls(String modId, Class<? extends ExtensibleEnum> cls) {
        TreeSet<Class<? extends ExtensibleEnum>> treeset = enumClasses.computeIfAbsent(modId, key -> new TreeSet<>(Comparator.comparing((Class<? extends ExtensibleEnum> c) -> c.getSimpleName())));
        treeset.add(cls);
        EpicFight.LOGGER.debug("Registered Extensible Enum {} for {}", enumType, modId);
    }

    /// Loads all enum objects registered via [#registerEnumCls]
    ///
    /// This must be called mod loader's lifecycle hook that initializes mod. In other words, it's called after all
    /// addons' extensible enums are registered
    ///
    /// For the cases that you inherits extensible enum from outside dependency, you don't need to call this again
    public void loadEnum() {
        List<String> orderByModId = new ArrayList<>(enumClasses.keySet());
        Collections.sort(orderByModId);
        Class<?> lastClassToLoad = null;

        try {
            for (String modId : orderByModId) {
                // TODO Checks if enums classes are ordered by class names
                for (Class<? extends ExtensibleEnum> enumCalss : enumClasses.get(modId)) {
                    lastClassToLoad = enumCalss;
                    Method m = lastClassToLoad.getMethod("values");
                    m.invoke(null);

                    EpicFight.LOGGER.debug("Loaded enums in {}", lastClassToLoad.getSimpleName());
                }
            }
        } catch (ClassCastException e) {
            EpicFight.LOGGER.error("{} is not Extensible Enum!", lastClassToLoad.getCanonicalName(), e);
        } catch (NoSuchMethodException e) {
            EpicFight.LOGGER.error("{} is not an Enum class!", lastClassToLoad.getCanonicalName(), e);
        } catch (SecurityException | IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
            EpicFight.LOGGER.warn("Error while loading extensible enum {}", lastClassToLoad.getCanonicalName(), e);
        }

        EpicFight.LOGGER.debug("Enum objects {} loaded successfully: {}", enumType, enumsByIdentifier.values());
    }

    /// Returns the next enum id
    ///
    /// Assign the id on enum constructor, they must be created by [#loadEnum()] initializer
    /// to avoid inconsistent ID assignment among the terminals (local client, remote clients, and server)
    public int assign(T value) {
        int enumOrdinal = lastOrdinal;

        String enumModId = null;

        for (Map.Entry<String, TreeSet<Class<? extends ExtensibleEnum>>> entry : enumClasses.entrySet()) {
            for (Class<? extends ExtensibleEnum> cls : entry.getValue()) {
                if (value.getClass() == cls) {
                    enumModId = entry.getKey();
                }
            }
        }

        if (enumModId == null) {
            throw new IllegalArgumentException("Can't find registered owner class: " + value.getClass().getSimpleName());
        }

        Identifier enumName = Identifier.fromNamespaceAndPath(enumModId, ParseUtils.toLowerCase(((Enum<?>)value).name()));

        if (enumsByIdentifier.containsKey(enumName)) {
            throw new IllegalArgumentException("Enum identifier " + enumName + " already exists in " + enumType);
        }

        enumsByOrdinal.put(enumOrdinal, value);
        enumsByIdentifier.put(enumName, value);
        ++lastOrdinal;

        return enumOrdinal;
    }

    public T getOrThrow(int id) throws NoSuchElementException {
        if (!enumsByOrdinal.containsKey(id)) {
            throw new NoSuchElementException("Enum id " + id + " does not exist in " + enumType);
        }

        return enumsByOrdinal.get(id);
    }

    public T getOrThrow(Identifier identifier) throws NoSuchElementException {
        if (!enumsByIdentifier.containsKey(identifier)) {
            throw new NoSuchElementException("Enum identifier " + identifier + " does not exist in " + enumType);
        }

        return enumsByIdentifier.get(identifier);
    }

    public Optional<T> get(int id) {
        return Optional.ofNullable(enumsByOrdinal.get(id));
    }

    public Optional<T> get(Identifier name) {
        return Optional.ofNullable(enumsByIdentifier.get(name));
    }

    /// Returns identifier of given enum object
    ///
    /// Mutual-transformable with [#get(Identifier)] and [#getOrThrow(String)]
    public Identifier getIdentifierOfEnum(ExtensibleEnum enumObject) {
        return enumsByIdentifier.inverse().get(enumObject);
    }

    public Codec<T> getCodec() {
        return codec;
    }

    /// Returns all enum objects belongs to the manager
    public Collection<T> universalValues() {
        return enumsByOrdinal.values();
    }

    /// Returns translatable key of the enum object
    public String toTranslatable(ExtensibleEnum e) {
        return Component.translatable(String.format("extensible_enum.%s.%s.%s", e.identifier().getNamespace(), enumType, e.identifier().getPath())).getString();
    }
}