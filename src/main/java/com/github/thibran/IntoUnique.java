package com.github.thibran;

import org.jspecify.annotations.NonNull;

/**
 * Implement this interface to allow your type to be passed to {@link Unique#of(IntoUnique)}
 * and similar APIs. Enables conversion to a {@link Unique}.
 *
 * @param <T> the element type
 */
public interface IntoUnique<T> {

    /**
     * Returns a Unique (this or a conversion).
     *
     * @return a Unique containing the elements (never null)
     */
    @NonNull
    Unique<T> toUnique();
}
