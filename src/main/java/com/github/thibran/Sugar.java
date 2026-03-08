package com.github.thibran;

import java.util.Collections;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Static factory shortcuts for concise collection creation.
 * <p>
 * Intended to be statically imported to provide a syntax similar to dynamic
 * languages.
 * </p>
 * 
 * <pre>{@code
 * import static com.github.thibran.Sugar.*;
 *
 * var users = vec("Alice", "Bob");
 * var ids = unique(1, 2, 3);
 * var config = dict("host", "localhost", "port", 8080);
 * }</pre>
 */
public final class Sugar {

    private Sugar() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // --- Vec Shortcuts ---

    /**
     * Returns an empty Vec.
     *
     * <pre>{@code
     * Vec<String> v = vec();
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> vec() {
        return Vec.of();
    }

    /**
     * Returns a Vec containing the given elements.
     *
     * <pre>{@code
     * vec(1, 2, 3);
     * vec("a", "b");
     * }</pre>
     */
    @SafeVarargs
    @NonNull
    public static <T> Vec<T> vec(@Nullable final T... items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given int array.
     * 
     * <pre>{@code
     * vec(new int[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> vec(final int[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given double array.
     * 
     * <pre>{@code
     * vec(new double[] { 1.0, 2.0 });
     * }</pre>
     */
    @NonNull
    public static Vec<Double> vec(final double[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given long array.
     * 
     * <pre>{@code
     * vec(new long[] { 1L, 2L });
     * }</pre>
     */
    @NonNull
    public static Vec<Long> vec(final long[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given boolean array.
     * 
     * <pre>{@code
     * vec(new boolean[] { true, false });
     * }</pre>
     */
    @NonNull
    public static Vec<Boolean> vec(final boolean[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given byte array.
     * 
     * <pre>{@code
     * vec(new byte[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Vec<Byte> vec(final byte[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given short array.
     * 
     * <pre>{@code
     * vec(new short[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Vec<Short> vec(final short[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given float array.
     * 
     * <pre>{@code
     * vec(new float[] { 1.0f, 2.0f });
     * }</pre>
     */
    @NonNull
    public static Vec<Float> vec(final float[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given char array.
     * 
     * <pre>{@code
     * vec(new char[] { 'a', 'b' });
     * }</pre>
     */
    @NonNull
    public static Vec<Character> vec(final char[] items) {
        return Vec.of(items);
    }

    /**
     * Returns a Vec from the given IntoVec (e.g. Vec, Unique, or custom type).
     * 
     * <pre>{@code
     * vec(someVec);
     * vec(someUnique);
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> vec(@Nullable final IntoVec<? extends T> intoVec) {
        return Vec.of(intoVec);
    }

    /**
     * Creates a range of integers from start (inclusive) to end (exclusive), step
     * 1.
     *
     * @see Vec#range(int, int)
     *
     *      <pre>{@code
     * range(0, 5);   // => vec(0, 1, 2, 3, 4)
     * range(2, 6);   // => vec(2, 3, 4, 5)
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> range(final int startInclusive, final int endExclusive) {
        return Vec.range(startInclusive, endExclusive);
    }

    /**
     * Creates a stepped range of integers.
     *
     * @see Vec#range(int, int, int)
     *
     *      <pre>{@code
     * range(0, 10, 2);  // => vec(0, 2, 4, 6, 8)
     * range(5, 0, -1);  // => vec(5, 4, 3, 2, 1)
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> range(final int startInclusive, final int endExclusive, final int step) {
        return Vec.range(startInclusive, endExclusive, step);
    }

    // --- Pipe (reusable pipeline) ---

    /**
     * Defines a reusable pipeline: pass a function that maps {@link Pipe} to
     * {@link Pipe}, get back
     * a function that takes an {@link Iterable} and returns the resulting pipe.
     * Types are inferred from the lambda.
     *
     * <pre>{@code
     * var run = pipe(p -> p.filter(x -> x > 1).map(x -> x * 10));
     * run.apply(vec(1, 2, 3)).toVec(); // => vec(20, 30)
     * run.apply(vec(5, 1, 2)).toVec(); // => vec(50, 20)
     * }</pre>
     */
    @SuppressWarnings({ "unchecked", "null", "nullness" })
    @NonNull
    public static <T, R> Function<Iterable<T>, Pipe<R>> pipe(@NonNull final Function<Pipe<T>, Pipe<R>> pipeline) {
        return source -> pipeline.apply(
                source == null
                        ? (Pipe<T>) Iter.of(Collections.emptyList())
                        : Iter.of(source));
    }

    /**
     * Defines a reusable parallel pipeline: pass a function that configures a
     * {@link PipeFactory}, get back a function that takes an {@link Iterable}
     * and returns a {@link ParPipe}. Execution runs in parallel on first consumption.
     * Stateful ops (e.g. dedupe) are partition-local. Use {@link ParPipe#toPipe()}
     * to downgrade and chain sequential steps.
     *
     * <pre>{@code
     * var run = parPipe(f -> f.filter(x -> x > 1).map(x -> x * 10));
     * run.apply(vec(1, 2, 3)).toVec(); // => vec(20, 30)
     * run.apply(vec(1, 2, 3)).toPipe().take(2).toVec(); // => vec(20, 30)
     * }</pre>
     *
     * @param builder configures the pipeline on a {@link PipeFactory}
     * @return function that runs the pipeline in parallel on the given source
     */
    @NonNull
    public static <T, R> Function<Iterable<T>, ParPipe<R>> parPipe(
            @NonNull final Function<PipeFactory<T, T>, PipeFactory<T, R>> builder) {
        return source -> builder.apply(Iter.pipeFactory()).fromParallel(source);
    }

    // --- Unique Shortcuts ---

    /**
     * Returns an empty Unique.
     *
     * <pre>{@code
     * Unique<String> u = unique();
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> unique() {
        return Unique.of();
    }

    /**
     * Returns a Unique containing the given elements (duplicates removed, insertion
     * order).
     *
     * <pre>{@code
     * unique(1, 2, 2, 3); // => unique(1, 2, 3)
     * }</pre>
     */
    @SafeVarargs
    @NonNull
    public static <T> Unique<T> unique(@Nullable final T... items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given int array.
     * 
     * <pre>{@code
     * unique(new int[] { 1, 2, 1 });
     * }</pre>
     */
    @NonNull
    public static Unique<Integer> unique(final int[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given double array.
     * 
     * <pre>{@code
     * unique(new double[] { 1.0, 2.0 });
     * }</pre>
     */
    @NonNull
    public static Unique<Double> unique(final double[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given long array.
     * 
     * <pre>{@code
     * unique(new long[] { 1L, 2L });
     * }</pre>
     */
    @NonNull
    public static Unique<Long> unique(final long[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given boolean array.
     * 
     * <pre>{@code
     * unique(new boolean[] { true, false });
     * }</pre>
     */
    @NonNull
    public static Unique<Boolean> unique(final boolean[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given byte array.
     * 
     * <pre>{@code
     * unique(new byte[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Unique<Byte> unique(final byte[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given short array.
     * 
     * <pre>{@code
     * unique(new short[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Unique<Short> unique(final short[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given float array.
     * 
     * <pre>{@code
     * unique(new float[] { 1.0f, 2.0f });
     * }</pre>
     */
    @NonNull
    public static Unique<Float> unique(final float[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given char array.
     * 
     * <pre>{@code
     * unique(new char[] { 'a', 'b' });
     * }</pre>
     */
    @NonNull
    public static Unique<Character> unique(final char[] items) {
        return Unique.of(items);
    }

    /**
     * Returns a Unique from the given IntoUnique (e.g. Unique, Vec, or custom
     * type).
     * 
     * <pre>{@code
     * unique(someUnique);
     * unique(someVec);
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> unique(@Nullable final IntoUnique<? extends T> intoUnique) {
        return Unique.of(intoUnique);
    }

    // --- Dict Shortcuts (Indexed) ---

    /**
     * Builds a Dict mapping index to element (0 -> first, 1 -> second, ...).
     *
     * <pre>{@code
     * dictIndexed("a", "b", "c"); // => dict(0,"a", 1,"b", 2,"c")
     * }</pre>
     */
    @SafeVarargs
    @NonNull
    public static <V> Dict<Integer, V> dictIndexed(@Nullable final V... items) {
        return Dict.indexed(items);
    }

    /**
     * Builds a Dict from an iterable: index -> element.
     *
     * <pre>{@code
     * dictIndexed(vec("a", "b", "c"));
     * }</pre>
     */
    @NonNull
    public static <V> Dict<Integer, V> dictIndexed(@Nullable final Iterable<V> items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Integer> dictIndexed(final int[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Double> dictIndexed(final double[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Long> dictIndexed(final long[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Boolean> dictIndexed(final boolean[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Byte> dictIndexed(final byte[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Short> dictIndexed(final short[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Float> dictIndexed(final float[] items) {
        return Dict.indexed(items);
    }

    @NonNull
    public static Dict<Integer, Character> dictIndexed(final char[] items) {
        return Dict.indexed(items);
    }

    // --- Dict Shortcuts (Key-Value Pairs) ---

    /**
     * Returns an empty Dict.
     *
     * <pre>{@code
     * Dict<String, Integer> d = dict();
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> dict() {
        return Dict.of();
    }

    /**
     * Returns a Dict from the given IntoDict (e.g. Dict or custom type).
     * 
     * <pre>{@code
     * dict(someDict);
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final IntoDict<? extends K, ? extends V> intoDict) {
        return Dict.of(intoDict);
    }

    /**
     * Returns a Dict with one key-value pair.
     *
     * <pre>{@code
     * dict("host", "localhost");
     * dict("port", 8080);
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1) {
        return Dict.of(k1, v1);
    }

    /**
     * Returns a Dict with two key-value pairs. Additional overloads exist for up to
     * 10 pairs.
     *
     * <pre>{@code
     * dict("host", "localhost", "port", 8080);
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2) {
        return Dict.of(k1, v1, k2, v2);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3) {
        return Dict.of(k1, v1, k2, v2, k3, v3);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6, k7, v7);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7,
            @Nullable final K k8, @Nullable final V v8) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6, k7, v7, k8, v8);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7,
            @Nullable final K k8, @Nullable final V v8,
            @Nullable final K k9, @Nullable final V v9) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6, k7, v7, k8, v8, k9, v9);
    }

    @NonNull
    public static <K, V> Dict<K, V> dict(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7,
            @Nullable final K k8, @Nullable final V v8,
            @Nullable final K k9, @Nullable final V v9,
            @Nullable final K k10, @Nullable final V v10) {
        return Dict.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6, k7, v7, k8, v8, k9, v9, k10, v10);
    }
}