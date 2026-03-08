package com.github.thibran;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * A reusable pipeline definition: define transformation steps once, then feed data via {@link #from}.
 * <p>
 * Use {@link Iter#pipeFactory()} or {@link Sugar#pipe()} to start, then chain {@link #filter}, {@link #map}, etc.,
 * and call {@link #from(Iterable)} to run the pipeline on a data source.
 * </p>
 *
 * @param <T> input element type (the type of elements in the iterable you pass to {@link #from})
 * @param <R> output element type after the current chain of steps
 */
public interface PipeFactory<T, R> {

    @NonNull
    <R2> PipeFactory<T, R2> map(@NonNull Function<? super R, ? extends R2> mapper);

    @NonNull
    PipeFactory<T, R> filter(@NonNull Predicate<? super R> predicate);

    /**
     * Removes {@code null} elements from the stream after mapping.
     * See {@link Pipe#keep()} and {@link Pipe#keep(Function)} for semantics.
     */
    @NonNull
    PipeFactory<T, R> keep();

    /**
     * Maps each element and keeps only non-null results (filter+map).
     */
    @NonNull
    <R2> PipeFactory<T, R2> keep(@NonNull Function<? super R, ? extends R2> mapper);

    @NonNull
    <R2> PipeFactory<T, R2> flatMap(@NonNull Function<? super R, ? extends Iterable<? extends R2>> mapper);

    @NonNull
    <R2> PipeFactory<T, R2> flatMapStream(@NonNull Function<? super R, ? extends Stream<? extends R2>> mapper);

    @NonNull
    PipeFactory<T, Vec<R>> chunk(int size);

    @NonNull
    PipeFactory<T, Vec<R>> windowed(int size);

    @NonNull
    PipeFactory<T, Vec<R>> windowed(int size, int step);

    @NonNull
    PipeFactory<T, R> take(int n);

    @NonNull
    PipeFactory<T, R> take(long n);

    @NonNull
    PipeFactory<T, R> take(@NonNull Predicate<? super R> predicate);

    @NonNull
    PipeFactory<T, R> drop(int n);

    @NonNull
    PipeFactory<T, R> drop(long n);

    @NonNull
    PipeFactory<T, R> drop(@NonNull Predicate<? super R> predicate);

    @NonNull
    PipeFactory<T, R> distinct();

    @NonNull
    PipeFactory<T, R> distinctBy(@NonNull Function<? super R, ?> keySelector);

    @NonNull
    PipeFactory<T, R> dedupe();

    /**
     * Runs this pipeline on the given data source. Null is treated as empty.
     *
     * @param source the data to feed through the pipeline
     * @return a pipe over the transformed elements (one-shot consumption)
     */
    @NonNull
    Pipe<R> from(@Nullable Iterable<T> source);

    /**
     * Runs this pipeline in parallel (partition-based; stateful ops like dedupe are partition-local).
     * The source is materialized to a list if not already (e.g. non-List iterables are copied).
     * Recommended ops: identity, map, flatMap, flatMapStream, filter, keep, dedupe.
     * Other stateful ops (take, drop, chunk, windowed, distinct, …) have partition-local semantics.
     *
     * @param source the data to feed through the pipeline (null treated as empty)
     * @return a parallel pipe; execution runs on first consumption
     */
    @NonNull
    ParPipe<R> fromParallel(@Nullable Iterable<T> source);

    /**
     * Runs this pipeline on the given data source and materializes to a Vec. Null is treated as empty.
     */
    @NonNull
    default Vec<R> apply(@Nullable Iterable<T> source) {
        return from(source).toVec();
    }
}
