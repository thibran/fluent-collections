package com.github.thibran.op;

import com.github.thibran.Seq;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Context provided to a transformation operation, allowing control over output, navigation, and state.
 * <p>
 * Used by the fusion-based pipeline engine (EagerContext / LazyIterator). In fused pipelines,
 * {@link #peek(int)} refers to position in the processed chain; in lazy mode it may be unsupported.
 * {@link #history()} and {@link #historyLast()} are context-dependent in fused pipelines; for portable
 * lookback use them only in the last stage or in non-fused contexts.
 * </p>
 *
 * @param <IN>  Type of input elements.
 * @param <OUT> Type of output elements.
 */
public interface TransformContext<IN, OUT> {

    void add(@Nullable OUT item);

    void addAll(@Nullable Iterable<? extends OUT> items);

    void stop();

    boolean isStopped();

    int index();

    int size();

    /**
     * Relative index control: advance or rewind the source position by {@code delta}.
     * Not supported in lazy pipelines.
     */
    void move(int delta);

    /**
     * Absolute index control: jump to the given source index.
     * Not supported in lazy pipelines.
     */
    void seek(int absoluteIndex);

    /**
     * Skips the next {@code count} elements of the source (same semantics as in {@link TransformContext}).
     *
     * @param count the number of elements to skip
     */
    void skip(int count);

    @NonNull
    Optional<IN> peek(int steps);

    /**
     * Returns a snapshot of all output emitted so far (defensive copy).
     * Each call is O(N) in the current output size. If called inside a loop over
     * the source, this can lead to O(N²) behaviour. When only the last emitted
     * value is needed, prefer {@link #historyLast()} (O(1)).
     *
     * @return sequence of all output elements so far (new copy each time)
     */
    @NonNull
    Seq<OUT> history();

    /**
     * Returns the last emitted output element, if any. O(1); use instead of
     * {@link #history()} when only the most recent value is needed.
     *
     * @return optional containing the last output, or empty if none yet
     */
    @NonNull
    Optional<OUT> historyLast();
}
