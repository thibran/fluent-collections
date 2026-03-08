package com.github.thibran;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Context for the {@link Vec#loop} operation, allowing advanced control over iteration and result building.
 *
 * @param <IN>  The type of elements in the source vector.
 * @param <OUT> The type of elements in the resulting vector.
 */
public interface TransformContext<IN, OUT> {

    // --- Output Operations ---

    /**
     * Adds an element to the result.
     *
     * <pre>{@code
 * vec(1, 2, 3).loop((ctx, x) -> ctx.add(x * 2));  // => vec(2, 4, 6)
     * }</pre>
     */
    void add(@Nullable OUT item);

    /**
     * Adds multiple elements to the result.
     *
     * <pre>{@code
 * vec(1, 2).loop((ctx, x) -> ctx.addAll(vec(x, x + 1)));
     * }</pre>
     */
    void addAll(@Nullable Iterable<? extends OUT> items);

    // --- State & History ---

    /**
     * Returns the current index of the iteration.
     *
     * <pre>{@code
 * vec("a", "b", "c").loop((ctx, s) -> ctx.add(ctx.index() + ": " + s));  // => vec("0: a", "1: b", "2: c")
     * }</pre>
     */
    int index();

    /**
     * Returns a read-only view of the result vector built so far.
     *
     * <pre>{@code
 * vec(1, 2, 3).loop((ctx, x) -> { ctx.add(x); return ctx.history().size(); });
     * }</pre>
     */
    @NonNull
    Seq<OUT> history();

    /**
     * Returns the last element added to the result, if any.
     * <p>Useful for lookback operations (e.g. deduplication).</p>
     *
     * <pre>{@code
 * vec(1, 1, 2, 2).loop((ctx, x) -> {
     *   if (ctx.historyLast().isEmpty() || !ctx.historyLast().get().equals(x)) ctx.add(x);
     * });  // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    Optional<OUT> historyLast();

    // --- Control Flow (Parser Style) ---

    /**
     * Stops the iteration immediately after the current step.
     *
     * <pre>{@code
 * vec(1, 2, 3, 4).loop((ctx, x) -> { ctx.add(x); if (x == 2) ctx.stop(); });  // => vec(1, 2)
     * }</pre>
     */
    void stop();

    /**
     * Skips the next {@code n} elements of the source vector.
     * <p>These elements will not be passed to the loop body.</p>
     *
     * @param count The number of elements to skip.
     *
     * <pre>{@code
 * vec(1, 2, 3, 4).loop((ctx, x) -> { ctx.add(x); ctx.skip(1); });  // skips one after each add
     * }</pre>
     */
    void skip(int count);

    /**
     * Returns an element {@code steps} ahead of the current position without moving the iterator.
     *
     * @param steps The number of steps ahead (1 is the next element).
     * @return The element, or empty if out of bounds.
     *
     * <pre>{@code
 * vec(10, 20, 30).loop((ctx, x) -> ctx.add(x + ctx.peek(1).orElse(0)));  // lookahead
     * }</pre>
     */
    @NonNull
    Optional<IN> peek(int steps);
}