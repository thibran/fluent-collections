package com.github.thibran;

import org.jspecify.annotations.NonNull;

/**
 * Implement this interface to allow your type to be used where a {@link Seq} is expected
 * (e.g. method parameters). Enables conversion to a Seq without committing to {@link Vec}
 * or {@link Unique}.
 *
 * @param <T> the element type
 */
public interface IntoSeq<T> {

    /**
     * Returns a Seq (this or a conversion).
     *
     * @return a Seq (never null)
     */
    @NonNull
    Seq<T> toSeq();
}
