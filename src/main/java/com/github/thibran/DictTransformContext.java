package com.github.thibran;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

/**
 * Context for the {@link Dict#loop} operation.
 * <p>Tailored for Key-Value pairs, allowing lookahead on entries and adding pairs to the result.</p>
 *
 * @param <IN_K>  Source Key Type
 * @param <IN_V>  Source Value Type
 * @param <OUT_K> Result Key Type
 * @param <OUT_V> Result Value Type
 */
public interface DictTransformContext<IN_K, IN_V, OUT_K, OUT_V> {

    // --- Output ---

    /**
     * Adds a key-value pair to the result.
     *
     * <pre>{@code
 * dict("a", 1, "b", 2).loop((ctx, e) -> ctx.add(e.getKey(), e.getValue() * 2));
     * }</pre>
     */
    void add(@Nullable OUT_K key, @Nullable OUT_V value);

    /**
     * Adds all entries from the given map to the result.
     *
     * <pre>{@code
 * dict("a", 1).loop((ctx, e) -> ctx.addAll(Map.of("x", 10, "y", 20)));
     * }</pre>
     */
    void addAll(@Nullable Map<? extends OUT_K, ? extends OUT_V> map);

    // --- State & History ---

    /**
     * Returns the current index of the iteration.
     *
     * <pre>{@code
 * dict("a", 1, "b", 2).loop((ctx, e) -> ctx.add("i" + ctx.index(), e.getValue()));
     * }</pre>
     */
    int index();

    /**
     * Returns the result built so far (read-only).
     *
     * <pre>{@code
 * dict("a", 1).loop((ctx, e) -> { ctx.add(e.getKey(), e.getValue()); return ctx.history().size(); });
     * }</pre>
     */
    @NonNull
    Dict<OUT_K, OUT_V> history();

    /**
     * Returns the last entry added to the result.
     *
     * <pre>{@code
 * dict("a", 1, "b", 2).loop((ctx, e) -> {
     *   ctx.historyLast().ifPresent(last -> ctx.add(last.getKey() + "_prev", last.getValue()));
     *   ctx.add(e.getKey(), e.getValue());
     * });
     * }</pre>
     */
    @NonNull
    Optional<Map.Entry<OUT_K, OUT_V>> historyLast();

    // --- Control Flow ---

    /**
     * Stops the iteration immediately after the current step.
     *
     * <pre>{@code
 * dict("a", 1, "b", 2, "c", 3).loop((ctx, e) -> {
     *   ctx.add(e.getKey(), e.getValue()); if ("b".equals(e.getKey())) ctx.stop();
     * });  // => dict with only "a" and "b"
     * }</pre>
     */
    void stop();

    /**
     * Skips the next {@code count} entries of the source dict.
     *
     * @param count the number of entries to skip
     *
     * <pre>{@code
 * dict("a", 1, "b", 2).loop((ctx, e) -> { ctx.add(e.getKey(), e.getValue()); ctx.skip(1); });
     * }</pre>
     */
    void skip(int count);

    /**
     * Peeks at an entry ahead in the source dictionary (iteration order).
     *
     * @param steps number of steps ahead (1 is the next entry)
     * @return the entry, or empty if out of bounds
     *
     * <pre>{@code
 * dict("a", 1, "b", 2).loop((ctx, e) -> {
     *   ctx.add(e.getKey(), ctx.peek(1).map(n -> n.getValue()).orElse(0) + e.getValue());
     * });
     * }</pre>
     */
    @NonNull
    Optional<Map.Entry<IN_K, IN_V>> peek(int steps);
}