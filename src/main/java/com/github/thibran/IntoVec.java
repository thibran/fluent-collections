package com.github.thibran;

import org.jspecify.annotations.NonNull;

/**
 * Implement this interface to allow your type to be passed to {@link Vec#of(IntoVec)}
 * and similar APIs. Enables conversion to a {@link Vec}.
 *
 * @param <T> the element type
 */
public interface IntoVec<T> {

    /**
     * Returns a Vec (this or a conversion).
     *
     * @return a Vec containing the elements (never null)
     */
    @NonNull
    Vec<T> toVec();
}
