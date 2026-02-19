package com.yesman.epicfight.api.asset;

import net.minecraft.resources.Identifier;

import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/// A referencer of assets distinguished by [Identifier]. But the loading time is
/// when the first referencing is occurred.
///
/// Typically, the cached assets should be reset when resource reloading (F3+T)
/// is triggered. The newly created assets are returned by [#get]
///
/// Useful for heavy binary assets like meshes, armatures, and animations
public interface AssetAccessor<T> extends Supplier<T> {
    T get();

    Identifier identifier();

    /// Checks the referencing asset exists
    ///
    /// Null when some exceptions occurred while reading asset file.
    ///
    /// It also tries referencing the asset, so you can't use this method
    /// just for "checking" if the asset is loaded or not.
    default boolean isPresent() {
        return this.get() != null;
    }

    /// Checks if the referencing asset doesn't exist
    ///
    /// Has same effect as [#isPresent]
    default boolean isEmpty() {
        return !this.isPresent();
    }

    /// Checks the type compatibility with referencing asset
    default boolean checkType(Class<?> cls) {
        return cls.isAssignableFrom(this.get().getClass());
    }

    /// Returns the asset of @param whenNull if it's empty
    default T orElse(T whenNull) {
        return this.isPresent() ? this.get() : whenNull;
    }

    /// Do action if the asset exists
    default void ifPresent(Consumer<T> action) {
        if (this.isPresent()) {
            action.accept(this.get());
        }
    }

    /// Do action if the asset exists, or execute @param whenNull if it's null
    default void ifPresentOrElse(Consumer<T> action, Runnable whenNull) {
        if (this.isPresent()) {
            action.accept(this.get());
        } else {
            whenNull.run();
        }
    }

    /// Try accessing the asset and throw exception if it's null. If not, execute the given task
    default void doOrThrow(Consumer<T> action) throws NoSuchElementException {
        checkNotNull();
        action.accept(this.get());
    }

    /// Try accessing the asset and throw exception if it's null
    default void checkNotNull() throws NoSuchElementException {
        if (!this.isPresent()) {
            throw new NoSuchElementException("[AssetAccessor] The referencing asset " + this.identifier() + " is null.");
        }
    }
}
