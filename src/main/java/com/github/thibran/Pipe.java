package com.github.thibran;

import com.github.thibran.op.Op;
import com.github.thibran.op.Ops;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A lazy, fusion-optimized data pipeline.
 * <p>
 * Definition and execution are separate: you define a pipeline (e.g.
 * {@code var doubleIt = pipe(p -> p.map(x -> x * 2));})
 * and run it on different data with
 * {@code doubleIt.apply(vec(1, 2, 3)).toVec();}. Use with {@link Iter} or
 * {@link Vec#pipe} to transform data without creating intermediate collections.
 * Method examples below use the
 * Sugar API: {@code vec(...)} and {@code pipe(p -> p....)} (static import
 * {@link Sugar}).
 * </p>
 * <p>
 * This API focuses on expressiveness and reusable pipelines (including
 * stateful operations via {@code loop(TransformContext)}). For simple,
 * single-use transformations over collections, direct use of {@link Vec},
 * {@link Unique}, {@link Dict} or Java {@link java.util.stream.Stream}
 * may be slightly faster.
 * </p>
 *
 * @param <T> the type of elements in this pipe
 */
public interface Pipe<T> extends Iterable<T>, AutoCloseable, IntoVec<T>, IntoUnique<T>, IntoSeq<T> {

    /**
     * Appends a transformation step to this pipe (fusion: no intermediate
     * iterator).
     *
     * <pre>{@code
     * var toLength = pipe(p -> p.transform(Ops.map(String::length)));
     * toLength.apply(vec("a", "bb")).toVec(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    <R> Pipe<R> transform(@NonNull Op<T, R> op);

    /**
     * Maps each element using the given function.
     *
     * <pre>{@code
     * var doubleIt = pipe(p -> p.map(x -> x * 2));
     * doubleIt.apply(vec(1, 2, 3)).toVec(); // => vec(2, 4, 6)
     * }</pre>
     */
    @NonNull
    default <R> Pipe<R> map(@NonNull Function<? super T, ? extends R> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R> op = Ops.map(mapper);
        return transform(op);
    }

    /**
     * Keeps only elements that match the predicate.
     *
     * <pre>{@code
     * var gt2 = pipe(p -> p.filter(x -> x > 2));
     * gt2.apply(vec(1, 2, 3, 4)).toVec(); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    default Pipe<T> filter(@NonNull Predicate<? super T> predicate) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.filter(predicate);
        return transform(op);
    }

    /**
     * Removes all {@code null} elements from the stream.
     *
     * <pre>{@code
     * var nonNull = pipe(p -> p.keep());
     * nonNull.apply(vec(1, null, 2)).toVec(); // => vec(1, 2)
     * }</pre>
     */
    default Pipe<T> keep() {
        return keep(x -> x);
    }

    /**
     * Maps each element and keeps only non-null results (filter+map).
     * This matches the semantics of Clojure's {@code keep} transducer.
     *
     * <pre>{@code
     * var parseInts = pipe(p -> p.keep(s -> {
     *     try {
     *         return Integer.parseInt(s);
     *     } catch (NumberFormatException e) {
     *         return null; // filtered out
     *     }
     * }));
     * parseInts.apply(vec("1", "x", "2")).toVec(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    default <R> Pipe<R> keep(@NonNull Function<? super T, ? extends R> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R> op = Ops.keep(mapper);
        return transform(op);
    }

    /**
     * Maps each element to an iterable and flattens the results.
     *
     * <pre>{@code
     * var expand = pipe(p -> p.flatMap(x -> vec(x, x * 10)));
     * expand.apply(vec(1, 2)).toVec(); // => vec(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    default <R> Pipe<R> flatMap(@NonNull Function<? super T, ? extends Iterable<? extends R>> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R> op = Ops.flatMap(mapper);
        return transform(op);
    }

    /**
     * Splits elements into fixed-size chunks, emitting a {@link Vec} for each
     * chunk.
     * The last chunk may contain fewer elements.
     *
     * <pre>{@code
     * var chunks = pipe(p -> p.chunk(2));
     * chunks.apply(vec(1, 2, 3, 4, 5)).toVec(); // => vec(vec(1, 2), vec(3, 4), vec(5))
     * }</pre>
     */
    @NonNull
    default Pipe<Vec<T>> chunk(final int size) {
        @SuppressWarnings("nullness")
        final Op<T, Vec<T>> op = Ops.chunk(size);
        return transform(op);
    }

    /**
     * Sliding window with default step 1.
     * Only full windows are emitted (no partial last window).
     *
     * <pre>{@code
     * var windows = pipe(p -> p.windowed(2));
     * windows.apply(vec(1, 2, 3, 4)).toVec(); // => vec(vec(1, 2), vec(2, 3), vec(3, 4))
     * }</pre>
     */
    @NonNull
    default Pipe<Vec<T>> windowed(final int size) {
        @SuppressWarnings("nullness")
        final Op<T, Vec<T>> op = Ops.windowed(size);
        return transform(op);
    }

    /**
     * Sliding window: returns overlapping sub-vecs of given size and step.
     * Only full windows are emitted (no partial last window).
     *
     * <pre>{@code
     * var windows = pipe(p -> p.windowed(2, 1));
     * windows.apply(vec(1, 2, 3, 4)).toVec(); // => vec(vec(1, 2), vec(2, 3), vec(3, 4))
     * }</pre>
     */
    @NonNull
    default Pipe<Vec<T>> windowed(final int size, final int step) {
        @SuppressWarnings("nullness")
        final Op<T, Vec<T>> op = Ops.windowed(size, step);
        return transform(op);
    }

    /**
     * Maps each element to a Stream and flattens the results (Stream-returning
     * mapper).
     *
     * <pre>{@code
     * var expand = pipe(p -> p.flatMapStream(x -> Stream.of(x, x * 10)));
     * expand.apply(vec(1, 2)).toVec(); // => vec(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    default <R> Pipe<R> flatMapStream(@NonNull Function<? super T, ? extends Stream<? extends R>> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R> op = Ops.flatMapStream(mapper);
        return transform(op);
    }

    /**
     * Takes at most the first {@code n} elements.
     *
     * <pre>{@code
     * var firstTwo = pipe(p -> p.take(2));
     * firstTwo.apply(vec(1, 2, 3, 4)).toVec(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    default Pipe<T> take(final int n) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.take(n);
        return transform(op);
    }

    /**
     * Takes at most the first {@code n} elements (long variant).
     *
     * <pre>{@code
     * var firstTwo = pipe(p -> p.take(2L));
     * firstTwo.apply(vec(1, 2, 3)).toVec(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    default Pipe<T> take(final long n) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.take(n);
        return transform(op);
    }

    /**
     * Takes elements while the predicate is true; stops at the first non-matching
     * element.
     *
     * <pre>{@code
     * var whileLt3 = pipe(p -> p.take(x -> x < 3));
     * whileLt3.apply(vec(1, 2, 3, 4)).toVec(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    default Pipe<T> take(@NonNull Predicate<? super T> predicate) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.take(predicate);
        return transform(op);
    }

    /**
     * Drops the first {@code n} elements.
     *
     * <pre>{@code
     * var skipTwo = pipe(p -> p.drop(2));
     * skipTwo.apply(vec(1, 2, 3, 4)).toVec(); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    default Pipe<T> drop(final int n) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.drop(n);
        return transform(op);
    }

    /**
     * Drops the first {@code n} elements (long variant).
     *
     * <pre>{@code
     * var skipTwo = pipe(p -> p.drop(2L));
     * skipTwo.apply(vec(1, 2, 3, 4)).toVec(); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    default Pipe<T> drop(final long n) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.drop(n);
        return transform(op);
    }

    /**
     * Drops elements while the predicate is true; yields the rest.
     *
     * <pre>{@code
     * var dropWhileLt3 = pipe(p -> p.drop(x -> x < 3));
     * dropWhileLt3.apply(vec(1, 2, 3, 4)).toVec(); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    default Pipe<T> drop(@NonNull Predicate<? super T> predicate) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.drop(predicate);
        return transform(op);
    }

    /**
     * Removes duplicate elements (by {@link Object#equals}).
     *
     * <pre>{@code
     * var uniq = pipe(p -> p.distinct());
     * uniq.apply(vec(1, 2, 1, 3, 2)).toVec(); // => vec(1, 2, 3)
     * }</pre>
     */
    @NonNull
    default Pipe<T> distinct() {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.distinct();
        return transform(op);
    }

    /**
     * Removes duplicates by the key produced by {@code keySelector}.
     *
     * <pre>{@code
     * var byFirstChar = pipe(p -> p.distinctBy(s -> s.charAt(0)));
     * byFirstChar.apply(vec("ab", "cd", "ab")).toVec(); // => vec("ab", "cd")
     * }</pre>
     */
    @NonNull
    default Pipe<T> distinctBy(@NonNull Function<? super T, ?> keySelector) {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.distinctBy(keySelector);
        return transform(op);
    }

    /**
     * Removes only consecutive duplicate elements (by {@link Object#equals}).
     * Non-consecutive duplicates are preserved.
     *
     * <pre>{@code
     * var deduped = pipe(p -> p.dedupe());
     * deduped.apply(vec(1, 1, 2, 2, 1)).toVec(); // => vec(1, 2, 1)
     * }</pre>
     */
    @NonNull
    default Pipe<T> dedupe() {
        @SuppressWarnings("nullness")
        final Op<T, T> op = Ops.dedupe();
        return transform(op);
    }

    /**
     * Consumes this pipe and returns a {@link Vec} of the elements.
     *
     * <pre>{@code
     * var inc = pipe(p -> p.map(x -> x + 1));
     * inc.apply(vec(1, 2, 3)).toVec(); // => vec(2, 3, 4)
     * }</pre>
     */
    @NonNull
    Vec<T> toVec();

    /**
     * Consumes this pipe and returns a {@link Unique} of the elements (no
     * duplicates, insertion order).
     *
     * <pre>{@code
     * var positive = pipe(p -> p.filter(x -> x > 0));
     * positive.apply(vec(1, 2, 2, 3)).toUnique(); // => unique(1, 2, 3)
     * }</pre>
     */
    @NonNull
    Unique<T> toUnique();

    /**
     * Consumes this pipe and returns a mutable {@link List}.
     *
     * <pre>{@code
     * var firstTwo = pipe(p -> p.take(2));
     * firstTwo.apply(vec(1, 2, 3)).toList(); // => [1, 2]
     * }</pre>
     */
    @NonNull
    List<T> toList();

    /**
     * Consumes this pipe and returns a {@link Seq} (same as {@link #toVec()}).
     *
     * <pre>{@code
     * var pass = pipe(p -> p);
     * pass.apply(vec(1, 2, 3)).toSeq(); // => vec(1, 2, 3)
     * }</pre>
     */
    @Override
    @NonNull
    default Seq<T> toSeq() {
        return toVec();
    }

    /**
     * Consumes this pipe and returns a {@link Set} of the elements (duplicates
     * removed).
     *
     * <pre>{@code
     * var pass = pipe(p -> p);
     * pass.apply(vec(1, 2, 2, 3)).toSet(); // => Set of 1, 2, 3
     * }</pre>
     */
    @NonNull
    default Set<T> toSet() {
        return toVec().toSet();
    }

    /**
     * Consumes this pipe and returns an array using the given generator.
     *
     * <pre>{@code
     * var doubleIt = pipe(p -> p.map(x -> x * 2));
     * doubleIt.apply(vec(1, 2, 3)).toArray(Integer[]::new); // => [2, 4, 6]
     * }</pre>
     */
    @NonNull
    default T[] toArray(@NonNull final IntFunction<T[]> generator) {
        return toVec().toArray(generator);
    }

    /**
     * Builds a Dict from this pipe using the key mapper (value = element).
     *
     * <pre>{@code
     * var pass = pipe(p -> p);
     * pass.apply(vec("a", "b", "c")).toDict(s -> s); // => dict("a","a", "b","b", "c","c")
     * }</pre>
     */
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    default <K> Dict<K, T> toDict(@NonNull final Function<? super T, ? extends K> keyMapper) {
        return toVec().toDict(keyMapper);
    }

    /**
     * Builds a Dict from this pipe using key and value mappers.
     *
     * <pre>{@code
     * var pass = pipe(p -> p);
     * pass.apply(vec(1, 2, 3)).toDict(x -> "k" + x, x -> x * 10); // => dict("k1",10, "k2",20, "k3",30)
     * }</pre>
     */
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    default <K, V> Dict<K, V> toDict(
            @NonNull final Function<? super T, ? extends K> keyMapper,
            @NonNull final Function<? super T, ? extends V> valueMapper) {
        return toVec().toDict(keyMapper, valueMapper);
    }

    /**
     * Builds a Dict with 0-based indices as keys.
     *
     * <pre>{@code
     * var pass = pipe(p -> p);
     * pass.apply(vec("a", "b", "c")).toDictIndexed(); // => dict(0,"a", 1,"b", 2,"c")
     * }</pre>
     */
    @NonNull
    @SuppressWarnings("nullness")
    default Dict<Integer, T> toDictIndexed() {
        return toVec().toDictIndexed();
    }

    /**
     * Returns a sequential {@link Stream} over the elements of this pipe.
     * Consumes this pipe when the stream is consumed.
     *
     * <pre>{@code
     * var gt1 = pipe(p -> p.filter(x -> x > 1));
     * gt1.apply(vec(1, 2, 3)).stream().toList(); // => [2, 3]
     * }</pre>
     */
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    default Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    /**
     * Releases any resources associated with this pipe (e.g. file handles when
     * created via {@link Iter#lines}).
     * No-op if none.
     */
    @Override
    default void close() {
    }
}
