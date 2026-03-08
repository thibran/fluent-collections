package com.github.thibran;

import org.jspecify.annotations.NonNull;

/**
 * Implement this interface to allow your type to be passed to {@link Dict#of(IntoDict)}
 * and similar APIs. Enables conversion to a {@link Dict}.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface IntoDict<K, V> {

    /**
     * Returns a Dict (this or a conversion).
     *
     * @return a Dict (never null)
     */
    @NonNull
    Dict<K, V> toDict();
}
