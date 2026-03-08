package com.github.thibran;

import org.jspecify.annotations.NonNull;

/**
 * A pipe produced by parallel pipeline execution ({@link PipeFactory#fromParallel}).
 * <p>
 * Same contract as {@link Pipe}; the parallel run is triggered on first consumption
 * (e.g. {@link #iterator()}, {@link #toVec()}). Stateful ops such as {@code dedupe}
 * have partition-local semantics (each partition has its own state). Recommended ops
 * for parallel pipelines: identity, map, flatMap, flatMapStream, filter, keep, dedupe.
 * Other stateful ops (take, drop, chunk, windowed, distinct, …) are partition-local
 * and may be less useful in parallel.
 * </p>
 * <p>
 * For pure {@code map}/{@code filter}/{@code flatMap} workloads, Java
 * {@link java.util.Collection#parallelStream() parallel streams} can in many
 * cases be similarly fast or faster. {@code ParPipe} is primarily useful when
 * you want to reuse existing {@link Pipe}-style pipelines and operations in a
 * parallel setting, including partition-local stateful ops such as {@code dedupe}.
 * </p>
 *
 * @param <T> the type of elements in this pipe
 * @see PipeFactory#fromParallel
 * @see Sugar#parPipe
 * @see Vec#parPipe
 */
public interface ParPipe<T> extends Pipe<T> {

    /**
     * Returns this pipe as a {@link Pipe} for explicit downgrade (e.g. to chain
     * sequential steps like {@code take} or {@code chunk}).
     *
     * <pre>{@code
     * vec(1, 2, 3).parPipe(f -> f.map(x -> x * 2)).toPipe().take(2).toVec();
     * }</pre>
     *
     * @return this instance as {@link Pipe}
     */
    @NonNull
    Pipe<T> toPipe();
}
