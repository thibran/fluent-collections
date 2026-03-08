package com.github.thibran.op;

/**
 * Represents the instantiated runtime logic of an operation.
 *
 * @param <IN> the type of input elements consumed by this logic
 */
@FunctionalInterface
public interface Logic<IN> {

    void accept(IN input);

    /**
     * Called exactly once when the source for this logic is exhausted
     * or iteration is stopped in a normal, non-exceptional way.
     * <p>
     * Default implementation is a no-op. Stateful operations can override
     * this method to flush buffered data to the downstream context or
     * perform clean-up. It is not guaranteed to be called after a hard
     * exception during {@link #accept(Object)}.
     * </p>
     */
    default void complete() {
    }

    /**
     * Whether this logic needs {@link #complete()} to be invoked for correct semantics.
     * When false, the engine may skip the call to reduce overhead in pure map/filter pipelines.
     *
     * @return true if {@link #complete()} must be called when the source is exhausted
     */
    default boolean requiresCompletion() {
        return false;
    }
}
