package com.github.thibran;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A wrapper around {@link ArrayList} providing a modern, fluent, hybrid
 * functional/mutable API.
 * <p>
 * Use {@link Sugar#vec(Object[]) vec()} for concise
 * construction.
 * </p>
 */
public final class Vec<T> implements Seq<T>, Serializable, RandomAccess, IntoVec<T>, IntoSeq<T>, IntoUnique<T> {

    private final ArrayList<T> delegate;

    @Serial
    private static final long serialVersionUID = 1L;

    // --- Constructors ---

    private Vec(@NonNull final ArrayList<T> list) {
        this.delegate = list;
    }

    /**
     * Copies the given collection into a new Vec. Null is treated as empty.
     */
    private Vec(@Nullable final Collection<? extends T> coll) {
        this.delegate = coll == null
                ? new ArrayList<>()
                : new ArrayList<>(coll);
    }

    /**
     * Returns an empty Vec.
     *
     * <pre>{@code
     * Vec<String> v = vec(); // or Vec.of()
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> of() {
        return new Vec<>(new ArrayList<>());
    }

    /**
     * Returns a Vec containing the given elements.
     *
     * @param items elements (may be null, then treated as empty)
     * @param <T>   element type
     *
     *              <pre>{@code
    * vec(1, 2, 3);  // preferred over Vec.of(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public static <T> Vec<T> of(@Nullable final T... items) {
        final ArrayList<T> list = new ArrayList<>(items != null ? items.length : 0);
        if (items != null) {
            Collections.addAll(list, items);
        }
        return new Vec<>(list);
    }

    // --- Primitive Array Overloads ---

    /**
     * Returns a Vec from the given int array.
     *
     * <pre>{@code
     * vec(new int[] { 1, 2, 3 }); // Vec of Integer
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> of(final int[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Integer> list = new ArrayList<>(items.length);
        for (final int i : items)
            list.add(i);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given double array.
     *
     * <pre>{@code
     * vec(new double[] { 1.0, 2.0 });
     * }</pre>
     */
    @NonNull
    public static Vec<Double> of(final double[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Double> list = new ArrayList<>(items.length);
        for (final double d : items)
            list.add(d);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given long array.
     *
     * <pre>{@code
     * vec(new long[] { 1L, 2L });
     * }</pre>
     */
    @NonNull
    public static Vec<Long> of(final long[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Long> list = new ArrayList<>(items.length);
        for (final long l : items)
            list.add(l);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given boolean array.
     *
     * <pre>{@code
     * vec(new boolean[] { true, false });
     * }</pre>
     */
    @NonNull
    public static Vec<Boolean> of(final boolean[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Boolean> list = new ArrayList<>(items.length);
        for (final boolean b : items)
            list.add(b);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given byte array.
     *
     * <pre>{@code
     * vec(new byte[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Vec<Byte> of(final byte[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Byte> list = new ArrayList<>(items.length);
        for (final byte b : items)
            list.add(b);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given short array.
     *
     * <pre>{@code
     * vec(new short[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Vec<Short> of(final short[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Short> list = new ArrayList<>(items.length);
        for (final short s : items)
            list.add(s);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given float array.
     *
     * <pre>{@code
     * vec(new float[] { 1.0f, 2.0f });
     * }</pre>
     */
    @NonNull
    public static Vec<Float> of(final float[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Float> list = new ArrayList<>(items.length);
        for (final float f : items)
            list.add(f);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given char array.
     *
     * <pre>{@code
     * vec(new char[] { 'a', 'b', 'c' });
     * }</pre>
     */
    @NonNull
    public static Vec<Character> of(final char[] items) {
        if (items == null)
            return Vec.of();
        final ArrayList<Character> list = new ArrayList<>(items.length);
        for (final char c : items)
            list.add(c);
        return new Vec<>(list);
    }

    // --- Standard Factories ---

    /**
     * Returns a Vec containing the elements of the given collection.
     *
     * <pre>{@code
     * vec(List.of("a", "b")); // or Vec.of(collection)
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> of(@Nullable final Collection<? extends T> items) {
        return new Vec<>(items);
    }

    /**
     * Returns a Vec that uses the given list as its backing storage without copying.
     * The returned Vec and the list reference the same data; do not modify the list
     * through other references while using the Vec (or vice versa), or behaviour is
     * undefined. Use when you need a Vec view over an existing ArrayList without
     * copying.
     *
     * @param list the backing list (not copied)
     * @return a Vec view over the list
     */
    @NonNull
    public static <T> Vec<T> wrap(@NonNull final ArrayList<T> list) {
        return new Vec<>(list);
    }

    /**
     * Returns a Vec containing the elements of the given iterable (copied in
     * iteration order).
     * Null is treated as empty.
     *
     * <pre>{@code
     * Vec.of(iterable); // any Iterable, not only Collection
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> of(@Nullable final Iterable<? extends T> items) {
        if (items == null)
            return Vec.of();
        final ArrayList<T> list = new ArrayList<>();
        for (final T item : items)
            list.add(item);
        return new Vec<>(list);
    }

    /**
     * Returns a Vec from the given IntoVec (e.g. another Vec, Unique, or custom
     * type).
     * Null is treated as empty.
     *
     * <pre>{@code
     * Vec.of(someVec);
     * Vec.of(someUnique); // or any type implementing IntoVec
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public static <T> Vec<T> of(@Nullable final IntoVec<? extends T> intoVec) {
        if (intoVec == null)
            return Vec.of();
        return (Vec<T>) intoVec.toVec();
    }

    /**
     * Collects the stream into a Vec.
     *
     * <pre>{@code
     * vec(1, 2, 3).stream().map(x -> x * 2).collect(Vec.into());
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> of(@NonNull final Stream<? extends T> stream) {
        final Vec<T> result = Vec.of();
        for (final Iterator<? extends T> it = stream.iterator(); it.hasNext();) {
            result.add(it.next());
        }
        return result;
    }

    /**
     * Collects the IntStream into a Vec of Integer.
     *
     * <pre>{@code
     * Vec.of(IntStream.range(0, 5));
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> of(@NonNull final IntStream stream) {
        final Vec<Integer> result = Vec.of();
        for (final PrimitiveIterator.OfInt it = stream.iterator(); it.hasNext();) {
            result.add(it.nextInt());
        }
        return result;
    }

    /**
     * Returns an empty Vec with the given initial capacity.
     *
     * @param initialCapacity initial capacity (non-negative)
     *
     *                        <pre>{@code
    * Vec<String> v = Vec.withCapacity(100);
     * }</pre>
     */
    @NonNull
    public static <T> Vec<T> withCapacity(final int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Capacity must be non-negative: " + initialCapacity);
        }
        return new Vec<>(new ArrayList<>(initialCapacity));
    }

    /** Capacity for a HashSet to hold elementCount elements without resize (load factor 0.75). */
    private static int hashSetCapacity(final int elementCount) {
        return elementCount <= 0 ? 16 : (int) (elementCount / 0.75f) + 1;
    }

    /**
     * Collector to build a Vec from a Stream.
     *
     * <pre>{@code
     * Stream.of(1, 2, 3).collect(Vec.into()); // => vec(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public static <T> Collector<T, ?, Vec<T>> into() {
        return Collector.<T, ArrayList<T>, Vec<T>>of(
                ArrayList::new,
                ArrayList::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                },
                Vec::new);
    }

    // --- Inner Classes ---

    /**
     * Result of {@link Vec#partition(Predicate)}: matched elements and rejected
     * elements.
     *
     * <pre>{@code
     * var p = vec(1, 2, 3, 4).partition(x -> x % 2 == 0);
     * p.matched(); // => vec(2, 4)
     * p.rejected(); // => vec(1, 3)
     * }</pre>
     */
    public record Partition<T>(@NonNull Vec<T> matched, @NonNull Vec<T> rejected) {
    }

    // --- 1. Functional Transformations ---

    /**
     * Returns a Vec of elements that match the predicate.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).filter(x -> x > 2); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> filter(@NonNull final Predicate<? super T> predicate) {
        final int size = delegate.size();
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Returns a Vec with all non-null elements of this Vec.
     * This is a convenience for removing {@code null} values.
     *
     * <pre>{@code
     * vec(1, null, 2).keep(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> keep() {
        final int size = delegate.size();
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (item != null) {
                result.add(item);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Applies the mapper to each element and keeps only non-null results.
     * This is a combined map + filter operation (also known as filterMap).
     *
     * <pre>{@code
     * vec("1", "x", "2").keep(s -> {
     *     try {
     *         return Integer.parseInt(s);
     *     } catch (NumberFormatException e) {
     *         return null; // filtered out
     *     }
     * }); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> keep(@NonNull final Function<? super T, ? extends R> mapper) {
        final int size = delegate.size();
        final ArrayList<R> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            final R mapped = mapper.apply(item);
            if (mapped != null) {
                result.add(mapped);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Applies the mapper to each element in parallel and keeps only non-null
     * results.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the mapper must
     * therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #keep(Function)} variant is
     * often cheaper; {@code parKeep} is intended for larger, CPU-bound workloads.
     * The result preserves the encounter order of this Vec.
     *
     * <pre>{@code
     * vec("1", "x", "2").parKeep(s -> {
     *     try {
     *         return Integer.parseInt(s);
     *     } catch (NumberFormatException e) {
     *         return null; // filtered out
     *     }
     * }); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> parKeep(@NonNull final Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "Mapper must not be null");
        final List<? extends R> list = delegate.parallelStream()
                .map(mapper)
                .filter(Objects::nonNull)
                .toList();
        return new Vec<>(new ArrayList<>(list));
    }

    /**
     * Maps each element using the given function.
     *
     * <pre>{@code
     * vec(1, 2, 3).map(x -> x * 2); // => vec(2, 4, 6)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> map(@NonNull final Function<? super T, ? extends R> mapper) {
        final int size = delegate.size();
        final ArrayList<R> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add(mapper.apply(delegate.get(i)));
        }
        return new Vec<>(result);
    }

    /**
     * Maps each element in parallel using the given function.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the mapper must
     * therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #map(Function)} variant is often
     * cheaper; {@code parMap} is intended for larger, CPU-bound workloads.
     * The result preserves the encounter order of this Vec.
     *
     * <pre>{@code
     * vec(1, 2, 3).parMap(x -> x * 2); // => vec(2, 4, 6)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> parMap(@NonNull final Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "Mapper must not be null");
        final List<? extends R> list = delegate.parallelStream()
                .map(mapper)
                .toList();
        return new Vec<>(new ArrayList<>(list));
    }

    /**
     * Maps each element to an iterable and flattens the results.
     *
     * <pre>{@code
     * vec(1, 2).flatMap(x -> vec(x, x * 10)); // => vec(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> flatMap(@NonNull final Function<? super T, ? extends Iterable<? extends R>> mapper) {
        final Vec<R> result = Vec.of();
        for (int i = 0, size = delegate.size(); i < size; i++) {
            final T item = delegate.get(i);
            final Iterable<? extends R> mapped = mapper.apply(item);
            if (mapped != null) {
                for (final R r : mapped) {
                    result.add(r);
                }
            }
        }
        return result;
    }

    /**
     * Maps each element to an iterable and flattens the results in parallel.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the mapper must
     * therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #flatMap(Function)} variant is
     * often cheaper; {@code parFlatMap} is intended for larger, CPU-bound
     * workloads.
     * The result preserves the encounter order of this Vec.
     *
     * <pre>{@code
     * vec(1, 2).parFlatMap(x -> vec(x, x * 10)); // => vec(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> parFlatMap(@NonNull final Function<? super T, ? extends Iterable<? extends R>> mapper) {
        Objects.requireNonNull(mapper, "Mapper must not be null");
        final List<? extends R> list = delegate.parallelStream()
                .flatMap(item -> {
                    final Iterable<? extends R> mapped = mapper.apply(item);
                    if (mapped == null) {
                        return Stream.<R>empty();
                    }
                    return StreamSupport.stream(mapped.spliterator(), false);
                })
                .toList();
        return new Vec<>(new ArrayList<>(list));
    }

    /**
     * Maps each element to a Stream and flattens the results.
     *
     * <pre>{@code
     * vec(1, 2).flatMapStream(x -> Stream.of(x, x + 1)); // => vec(1, 2, 2, 3)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> flatMapStream(@NonNull final Function<? super T, ? extends Stream<? extends R>> mapper) {
        final Vec<R> result = Vec.of();
        for (final T e : delegate) {
            final Stream<? extends R> s = mapper.apply(e);
            if (s != null) {
                for (final Iterator<? extends R> it = s.iterator(); it.hasNext();) {
                    result.add(it.next());
                }
            }
        }
        return result;
    }

    /**
     * Flattens one level: each element must be Iterable; their elements are
     * concatenated.
     *
     * <pre>{@code
     * vec(vec(1, 2), vec(3)).flatten(); // => vec(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public <R> Vec<R> flatten() {
        return flatMap(item -> {
            if (item instanceof Iterable<?> it) {
                return (Iterable<R>) it;
            }
            throw new ClassCastException(
                    "flatten() requires elements to be Iterable, but got: "
                            + (item == null ? "null" : item.getClass().getName()));
        });
    }

    /**
     * Returns a Vec with duplicate elements removed (order preserved via
     * LinkedHashSet).
     *
     * <pre>{@code
     * vec(1, 2, 1, 3, 2).distinct(); // => vec(1, 2, 3)
     * }</pre>
     */
    @NonNull
    public Vec<T> distinct() {
        final int size = delegate.size();
        final LinkedHashSet<T> seen = new LinkedHashSet<>(size);
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (seen.add(item)) {
                result.add(item);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return Vec.wrap(result);
    }

    /**
     * Removes duplicates by key; keeps first occurrence for each key.
     *
     * <pre>{@code
     * vec("ab", "cd", "ab").distinctBy(s -> s.charAt(0)); // => vec("ab", "cd")
     * }</pre>
     */
    @NonNull
    public Vec<T> distinctBy(@NonNull final Function<? super T, ?> keySelector) {
        final Set<Object> seen = new HashSet<>(hashSetCapacity(delegate.size()));
        final int size = delegate.size();
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (seen.add(keySelector.apply(item))) {
                result.add(item);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Groups elements by the key returned by the classifier.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).groupBy(x -> x % 2); // => map 0->vec(2,4), 1->vec(1,3)
     * }</pre>
     */
    @NonNull
    public <K> Map<K, Vec<T>> groupBy(@NonNull final Function<? super T, ? extends K> classifier) {
        final Map<K, Vec<T>> map = new LinkedHashMap<>();
        for (int i = 0, size = delegate.size(); i < size; i++) {
            final T item = delegate.get(i);
            final K key = classifier.apply(item);
            map.computeIfAbsent(key, k -> Vec.of()).add(item);
        }
        return map;
    }

    /**
     * Splits into two Vecs: matched and rejected by the predicate.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).partition(x -> x % 2 == 0); // => Partition(matched=vec(2,4), rejected=vec(1,3))
     * }</pre>
     */
    @NonNull
    public Partition<T> partition(@NonNull final Predicate<? super T> predicate) {
        final Vec<T> matched = Vec.withCapacity(delegate.size() / 2);
        final Vec<T> rejected = Vec.withCapacity(delegate.size() / 2);

        for (int i = 0, size = delegate.size(); i < size; i++) {
            final T item = delegate.get(i);
            if (predicate.test(item)) {
                matched.add(item);
            } else {
                rejected.add(item);
            }
        }
        return new Partition<>(matched, rejected);
    }

    /**
     * Zips this Vec with another iterable using the zipper function.
     *
     * <pre>{@code
     * vec(1, 2).zip(vec("a", "b"), (n, s) -> n + s); // => vec("1a", "2b")
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public <U, R> Vec<R> zip(@NonNull final Iterable<U> other,
            @NonNull final BiFunction<? super T, ? super U, ? extends R> zipper) {
        Objects.requireNonNull(zipper, "Zipper function must not be null");
        if (other instanceof Vec<?> v) {
            final ArrayList<U> otherList = ((Vec<U>) v).backing();
            final int n = Math.min(delegate.size(), otherList.size());
            final Vec<R> result = Vec.withCapacity(n);
            for (int i = 0; i < n; i++)
                result.add(zipper.apply(delegate.get(i), otherList.get(i)));
            return result;
        }
        final int cap;
        if (other instanceof Collection<?>) {
            cap = Math.min(delegate.size(), ((Collection<?>) other).size());
        } else {
            cap = delegate.size();
        }
        final Vec<R> result = Vec.withCapacity(cap);
        final Iterator<T> it1 = this.iterator();
        final Iterator<U> it2 = other.iterator();

        while (it1.hasNext() && it2.hasNext()) {
            result.add(zipper.apply(it1.next(), it2.next()));
        }
        return result;
    }

    /**
     * Returns elements that are in both this Vec and the given iterable.
     *
     * <pre>{@code
     * vec(1, 2, 3).intersection(vec(2, 3, 4)); // => vec(2, 3)
     * }</pre>
     */
    @NonNull
    public Vec<T> intersection(@Nullable final Iterable<?> other) {
        if (other == null)
            return Vec.of();
        final Set<Object> set;
        if (other instanceof Vec<?> v) {
            set = new HashSet<>(hashSetCapacity(v.backing().size()));
            final ArrayList<?> list = v.backing();
            final int n = list.size();
            for (int i = 0; i < n; i++)
                set.add(list.get(i));
        } else if (other instanceof Collection<?> c) {
            set = new HashSet<>(hashSetCapacity(c.size()));
            if (c instanceof List<?> list && list instanceof RandomAccess) {
                for (int i = 0, n = list.size(); i < n; i++)
                    set.add(list.get(i));
            } else {
                for (final Object e : c)
                    set.add(e);
            }
        } else {
            set = new HashSet<>(16);
            for (final Object e : other)
                set.add(e);
        }
        final int size = delegate.size();
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (set.contains(item)) {
                result.add(item);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Keeps only elements that match the predicate, evaluated in parallel.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the predicate
     * must therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #filter(Predicate)} variant is
     * often cheaper; {@code parFilter} is intended for larger, CPU-bound
     * workloads.
     * The result preserves the encounter order of this Vec.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).parFilter(x -> x % 2 == 0); // => vec(2, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> parFilter(@NonNull final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "Predicate must not be null");
        final List<T> list = delegate.parallelStream()
                .filter(predicate)
                .toList();
        return new Vec<>(new ArrayList<>(list));
    }

    /**
     * Returns elements in this Vec that are not in the given iterable.
     *
     * <pre>{@code
     * vec(1, 2, 3).difference(vec(2, 4)); // => vec(1, 3)
     * }</pre>
     */
    @NonNull
    public Vec<T> difference(@Nullable final Iterable<?> other) {
        if (other == null)
            return copy();
        final Set<Object> set;
        if (other instanceof Vec<?> v) {
            set = new HashSet<>(hashSetCapacity(v.backing().size()));
            final ArrayList<?> list = v.backing();
            final int n = list.size();
            for (int i = 0; i < n; i++)
                set.add(list.get(i));
        } else if (other instanceof Collection<?> c) {
            set = new HashSet<>(hashSetCapacity(c.size()));
            if (c instanceof List<?> list && list instanceof RandomAccess) {
                for (int i = 0, n = list.size(); i < n; i++)
                    set.add(list.get(i));
            } else {
                for (final Object e : c)
                    set.add(e);
            }
        } else {
            set = new HashSet<>(16);
            for (final Object e : other)
                set.add(e);
        }
        final int size = delegate.size();
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (!set.contains(item)) {
                result.add(item);
            }
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Symmetric difference: elements in this or other but not in both.
     *
     * <p>
     * Order semantics: elements that are unique to this Vec come first (in this
     * Vec's encounter order), followed by elements that are unique to {@code other}
     * (in its encounter order).
     * </p>
     *
     * <pre>{@code
     * vec(1, 2, 3).differenceSymmetric(vec(2, 3, 4)); // => vec(1, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> differenceSymmetric(@Nullable final Iterable<? extends T> other) {
        final Vec<T> aMinusB = this.difference(other);
        final Vec<? extends T> bMinusA = Vec.of(other).difference(this.delegate);
        aMinusB.addAll(bMinusA);
        return aMinusB;
    }

    /**
     * Returns a Vec that repeats this Vec's elements {@code count} times.
     *
     * <pre>{@code
     * vec(1, 2).repeat(3); // => vec(1, 2, 1, 2, 1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> repeat(final int count) {
        if (count < 0)
            throw new IllegalArgumentException("Count must be non-negative");
        if (count == 0)
            return Vec.of();

        final long newSize = (long) delegate.size() * count;
        if (newSize > Integer.MAX_VALUE - 8) {
            throw new IllegalArgumentException("Resulting Vec size would exceed array limits");
        }

        final Vec<T> result = Vec.withCapacity((int) newSize);
        for (int i = 0; i < count; i++) {
            result.addAll(delegate);
        }
        return result;
    }

    // --- 2. Slicing & Dropping ---

    /**
     * Takes the first {@code n} elements.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).take(2); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> take(final int n) {
        if (n <= 0)
            return Vec.of();
        if (n >= delegate.size())
            return copy();
        return Vec.of(delegate.subList(0, n));
    }

    /**
     * Takes elements while the predicate is true, then stops.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).take(x -> x < 3); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> take(@NonNull final Predicate<? super T> predicate) {
        final int size = delegate.size();
        final ArrayList<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final T item = delegate.get(i);
            if (!predicate.test(item))
                break;
            result.add(item);
        }
        if (result.size() < size / 4) {
            result.trimToSize();
        }
        return new Vec<>(result);
    }

    /**
     * Takes the last {@code n} elements.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).takeLast(2); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> takeLast(final int n) {
        final int size = delegate.size();
        if (n <= 0)
            return Vec.of();
        if (n >= size)
            return copy();
        return Vec.of(delegate.subList(size - n, size));
    }

    /**
     * Takes the last elements that match the predicate (from the end).
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).takeLast(x -> x >= 3); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> takeLast(@NonNull final Predicate<? super T> predicate) {
        int lastFailureIndex = -1;
        for (int i = delegate.size() - 1; i >= 0; i--) {
            if (!predicate.test(delegate.get(i))) {
                lastFailureIndex = i;
                break;
            }
        }
        return Vec.of(delegate.subList(lastFailureIndex + 1, delegate.size()));
    }

    /**
     * Drops the first {@code n} elements.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).drop(2); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> drop(final int n) {
        if (n <= 0)
            return copy();
        if (n >= delegate.size())
            return Vec.of();
        return Vec.of(delegate.subList(n, delegate.size()));
    }

    /**
     * Drops elements while the predicate is true, then keeps the rest.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).drop(x -> x < 3); // => vec(3, 4)
     * }</pre>
     */
    @NonNull
    public Vec<T> drop(@NonNull final Predicate<? super T> predicate) {
        final int size = delegate.size();
        int splitIndex = 0;
        for (int i = 0; i < size; i++) {
            if (!predicate.test(delegate.get(i))) {
                splitIndex = i;
                break;
            }
            if (i == size - 1)
                splitIndex = size;
        }
        return Vec.of(delegate.subList(splitIndex, size));
    }

    /**
     * Drops the last {@code n} elements.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).dropLast(2); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> dropLast(final int n) {
        final int size = delegate.size();
        if (n <= 0)
            return copy();
        if (n >= size)
            return Vec.of();
        return Vec.of(delegate.subList(0, size - n));
    }

    /**
     * Drops the last elements that match the predicate (from the end).
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).dropLast(x -> x >= 3); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> dropLast(@NonNull final Predicate<? super T> predicate) {
        int lastFailureIndex = -1;
        for (int i = delegate.size() - 1; i >= 0; i--) {
            if (!predicate.test(delegate.get(i))) {
                lastFailureIndex = i;
                break;
            }
        }
        return Vec.of(delegate.subList(0, lastFailureIndex + 1));
    }

    /**
     * Returns a new Vec containing elements from index {@code fromIndex}
     * (inclusive) to
     * {@code toIndex} (exclusive). Same semantics as
     * {@link List#subList(int, int)}.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4, 5).slice(1, 4); // => vec(2, 3, 4)
     * }</pre>
     *
     * @param fromIndex start index (inclusive)
     * @param toIndex   end index (exclusive)
     * @return a new Vec with the slice; throws IndexOutOfBoundsException if indices
     *         are invalid
     */
    @NonNull
    public Vec<T> slice(final int fromIndex, final int toIndex) {
        return Vec.of(delegate.subList(fromIndex, toIndex));
    }

    /**
     * Splits into chunks of the given size.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4, 5).chunk(2); // => vec(vec(1,2), vec(3,4), vec(5))
     * }</pre>
     */
    @NonNull
    public Vec<Vec<T>> chunk(final int size) {
        if (size <= 0)
            throw new IllegalArgumentException("Chunk size must be positive");
        if (delegate.isEmpty())
            return Vec.of();

        final int total = delegate.size();
        final Vec<Vec<T>> result = Vec.withCapacity((total + size - 1) / size);
        for (int i = 0; i < total; i += size) {
            final int end = Math.min(total, i + size);
            result.add(new Vec<>(delegate.subList(i, end)));
        }
        return result;
    }

    /**
     * Sliding window: returns overlapping sub-vecs of given size and step.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).windowed(2, 1); // => vec(vec(1,2), vec(2,3), vec(3,4))
     * }</pre>
     */
    @NonNull
    public Vec<Vec<T>> windowed(final int size, final int step) {
        if (size <= 0 || step <= 0)
            throw new IllegalArgumentException("Size and step must be positive");
        final int total = delegate.size();
        if (delegate.isEmpty() || size > total)
            return Vec.of();

        final Vec<Vec<T>> result = Vec.of();
        for (int i = 0; i <= total - size; i += step) {
            result.add(new Vec<>(delegate.subList(i, i + size)));
        }
        return result;
    }

    // --- Advanced Transformation ---

    /**
     * Performs a stateful loop over elements, allowing full control over iteration,
     * lookahead, and output.
     * <p>
     * This is a powerful alternative to manual loops for complex tasks like
     * parsing, state-dependent filtering,
     * or modifying the stream based on lookahead (peek/skip).
     * </p>
     *
     * @param action The loop body receiving the context and the current element.
     * @param <R>    The type of the result elements.
     * @return A new Vec containing the elements produced by the loop.
     *
     *         <pre>{@code
     * vec(1, 2, 3).loop((ctx, x) -> ctx.add(x * 2));  // => vec(2, 4, 6)
     * vec(1, 2, 3, 4).loop((ctx, x) -> { ctx.add(x); if (x == 2) ctx.stop(); });  // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> loop(@NonNull final BiConsumer<TransformContext<T, R>, ? super T> action) {
        final Vec<R> result = Vec.of();
        final TransformEngine<T, R> engine = new TransformEngine<>(this.delegate, result);
        engine.run(action);
        return result;
    }

    /**
     * Starts a lazy, fusion-optimized transformation pipeline.
     * Use for long chains to avoid intermediate collections.
     *
     * @param pipeline function that configures the pipe (e.g. filter, map) and
     *                 returns the end pipe
     * @param <R>      the result element type
     * @return materialized result of the pipeline
     *
     *         <pre>{@code
     * vec(1, 2, 3).pipe(p -> p.filter(x -> x > 1).map(x -> x * 10));  // => vec(20, 30)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> pipe(@NonNull final Function<Pipe<T>, Pipe<R>> pipeline) {
        @SuppressWarnings({ "null", "nullness" })
        final Pipe<T> start = Iter.of(this.delegate.iterator());
        final Pipe<R> end = pipeline.apply(start);
        return end.toVec();
    }

    /**
     * Runs a parallel pipeline on this Vec. The pipeline is configured via a
     * {@link PipeFactory} (filter, map, etc.); execution runs on first consumption.
     * Stateful ops (e.g. dedupe) are partition-local. Use {@link ParPipe#toPipe()}
     * to downgrade and chain sequential steps (e.g. take, chunk).
     *
     * <pre>{@code
     * vec(1, 2, 3).parPipe(f -> f.filter(x -> x > 1).map(x -> x * 10)).toVec(); // => vec(20, 30)
     * vec(1, 2, 3).parPipe(f -> f.map(x -> x * 2)).toPipe().take(2).toVec();    // => vec(2, 4)
     * }</pre>
     *
     * @param builder configures the pipeline on a {@link PipeFactory}
     * @param <R>     the result element type
     * @return a parallel pipe; call {@link ParPipe#toVec()}, {@link ParPipe#toPipe()}, etc.
     */
    @NonNull
    public <R> ParPipe<R> parPipe(@NonNull final Function<PipeFactory<T, T>, PipeFactory<T, R>> builder) {
        return builder.apply(Iter.pipeFactory()).fromParallel(this.delegate);
    }

    // --- Internal Implementation ---

    private static final class TransformEngine<IN, OUT> implements TransformContext<IN, OUT> {
        private final ArrayList<IN> source;
        private final Vec<OUT> result;

        // Loop State
        private int currentIndex = 0;
        private boolean stopSignal = false;
        private int skipCount = 0;

        TransformEngine(ArrayList<IN> source, Vec<OUT> result) {
            this.source = source;
            this.result = result;
        }

        void run(BiConsumer<TransformContext<IN, OUT>, ? super IN> action) {
            final int size = source.size();
            for (currentIndex = 0; currentIndex < size; currentIndex++) {
                if (stopSignal)
                    break;

                // Handle Skip
                if (skipCount > 0) {
                    skipCount--;
                    continue;
                }

                action.accept(this, source.get(currentIndex));
            }
        }

        @Override
        public void add(@Nullable OUT item) {
            result.add(item);
        }

        @Override
        public void addAll(@Nullable Iterable<? extends OUT> items) {
            if (items == null)
                return;

            // Fix: Check if it's a Collection to use the fast path
            if (items instanceof Collection<?>) {
                Collection<? extends OUT> c = (Collection<? extends OUT>) items;
                result.addAll(c);
            } else {
                // Fallback for generic Iterables (like Sequences/Streams)
                for (OUT item : items) {
                    result.add(item);
                }
            }
        }

        @Override
        public int index() {
            return currentIndex;
        }

        @Override
        @SuppressWarnings("null")
        public Seq<OUT> history() {
            return result;
        }

        @Override
        @SuppressWarnings("null")
        public Optional<OUT> historyLast() {
            return result.lastMaybe();
        }

        @Override
        public void stop() {
            this.stopSignal = true;
        }

        @Override
        public void skip(int count) {
            if (count < 0)
                throw new IllegalArgumentException("Skip count must be non-negative");
            this.skipCount += count;
        }

        @Override
        @SuppressWarnings("null")
        public Optional<IN> peek(int steps) {
            if (steps <= 0)
                throw new IllegalArgumentException("Peek steps must be positive");
            // Absolute index lookahead
            final int peekIdx = currentIndex + steps;

            if (peekIdx < source.size()) {
                return Optional.ofNullable(source.get(peekIdx));
            }
            return Optional.empty();
        }
    }

    // --- 3. Mutable Operations ---

    /**
     * Sets the element at the given index (in-place).
     * <p>
     * Vec allows null elements; {@code item} may be null.
     * </p>
     *
     * <pre>{@code
     * vec(1, 2, 3).set(1, 20); // => vec(1, 20, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Vec<T> set(final int index, @Nullable final T item) {
        delegate.set(index, item);
        return this;
    }

    /**
     * Appends one element (in-place).
     * <p>
     * Vec allows null elements; {@code item} may be null.
     * </p>
     *
     * <pre>{@code
     * vec(1, 2).add(3); // => vec(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Vec<T> add(@Nullable final T item) {
        delegate.add(item);
        return this;
    }

    /**
     * Inserts an element at the given index (in-place).
     * <p>
     * Vec allows null elements; {@code item} may be null.
     * </p>
     *
     * <pre>{@code
     * vec(1, 3).add(1, 2); // => vec(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Vec<T> add(final int index, @Nullable final T item) {
        delegate.add(index, item);
        return this;
    }

    /**
     * Appends multiple elements (in-place).
     *
     * <pre>{@code
     * vec(1).add(2, 3); // => vec(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public final Vec<T> add(@Nullable final T... items) {
        if (items != null) {
            Collections.addAll(delegate, items);
        }
        return this;
    }

    /**
     * Appends all elements from the iterable (in-place).
     *
     * <pre>{@code
     * vec(1, 2).addAll(vec(3, 4)); // => vec(1, 2, 3, 4)
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public Vec<T> addAll(@Nullable final Iterable<? extends T> items) {
        if (items == null)
            return this;
        if (items instanceof Vec<?> v) {
            delegate.addAll(((Vec<? extends T>) v).backing());
            return this;
        }
        if (items instanceof Collection<?>) {
            delegate.addAll((Collection<? extends T>) items);
        } else {
            for (final T e : items)
                delegate.add(e);
        }
        return this;
    }

    /**
     * Appends all elements from the collection (in-place). Performance overload
     * when the argument is already a Collection.
     */
    @NonNull
    public Vec<T> addAll(@Nullable final Collection<? extends T> items) {
        if (items != null) {
            delegate.addAll(items);
        }
        return this;
    }

    /**
     * Removes the first occurrence of the element (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 2).remove(2); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<T> remove(@Nullable final T item) {
        delegate.remove(item);
        return this;
    }

    /**
     * Removes the element at the given index (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3).removeAt(1); // => vec(1, 3)
     * }</pre>
     */
    @NonNull
    public Vec<T> removeAt(final int index) {
        delegate.remove(index);
        return this;
    }

    /**
     * Mark-and-sweep in-place: one pass over the list, keep elements not in
     * toRemove at the front, then clear the tail. O(n) with O(1) contains per
     * element instead of O(n) per removal with ArrayList.removeAll(Collection).
     */
    private void removeAllBySet(final Set<?> toRemove) {
        if (toRemove.isEmpty())
            return;
        int write = 0;
        final int size = delegate.size();
        for (int i = 0; i < size; i++) {
            final T x = delegate.get(i);
            if (!toRemove.contains(x))
                delegate.set(write++, x);
        }
        delegate.subList(write, size).clear();
    }

    /**
     * Removes all elements that are in the given iterable (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3).removeAll(vec(2)); // => vec(1, 3)
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public Vec<T> removeAll(@Nullable final Iterable<? extends T> items) {
        if (items == null)
            return this;
        if (items instanceof Vec<?> v) {
            final ArrayList<? extends T> back = ((Vec<? extends T>) v).backing();
            removeAllBySet(new HashSet<>(back));
            return this;
        }
        final Set<T> set = new HashSet<>(16);
        for (final T e : items)
            set.add(e);
        removeAllBySet(set);
        return this;
    }

    /**
     * Removes all elements that are in the given collection (in-place). Performance
     * overload when the argument is already a Collection.
     */
    @NonNull
    public Vec<T> removeAll(@Nullable final Collection<? extends T> items) {
        if (items == null || items.isEmpty())
            return this;
        final Set<?> toRemove = items instanceof Set<?> ? (Set<?>) items : new HashSet<>(items);
        removeAllBySet(toRemove);
        return this;
    }

    /**
     * Removes all occurrences of the given elements (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3, 2).removeAll(2, 3); // => vec(1)
     * }</pre>
     */
    @SafeVarargs
    @NonNull
    public final Vec<T> removeAll(@Nullable final T... items) {
        if (items != null && items.length > 0) {
            removeAllBySet(new HashSet<>(Arrays.asList(items)));
        }
        return this;
    }

    /**
     * Removes all elements that match the predicate (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).removeIf(x -> x % 2 == 0); // => vec(1, 3)
     * }</pre>
     */
    @NonNull
    public Vec<T> removeIf(@NonNull final Predicate<? super T> filter) {
        delegate.removeIf(filter);
        return this;
    }

    /**
     * Replaces each element with the result of the operator (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3).replaceAll(x -> x * 2); // => vec(2, 4, 6)
     * }</pre>
     */
    @NonNull
    public Vec<T> replaceAll(@NonNull final UnaryOperator<T> operator) {
        delegate.replaceAll(operator);
        return this;
    }

    /**
     * Swaps elements at indices i and j (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3).swap(0, 2); // => vec(3, 2, 1)
     * }</pre>
     */
    @NonNull
    public Vec<T> swap(final int i, final int j) {
        Collections.swap(delegate, i, j);
        return this;
    }

    /**
     * Sorts this Vec in natural order (in-place).
     *
     * <pre>{@code
     * vec(3, 1, 2).sort(); // => vec(1, 2, 3)
     * }</pre>
     */
    @NonNull
    public Vec<T> sort() {
        delegate.sort(null);
        return this;
    }

    /**
     * Sorts this Vec with the given comparator (in-place).
     *
     * <pre>{@code
     * vec(3, 1, 2).sort(Comparator.reverseOrder()); // => vec(3, 2, 1)
     * }</pre>
     */
    @NonNull
    public Vec<T> sort(@Nullable final Comparator<? super T> c) {
        delegate.sort(c);
        return this;
    }

    /**
     * Randomly shuffles this Vec (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3).shuffle(); // => random order
     * }</pre>
     */
    @NonNull
    public Vec<T> shuffle() {
        Collections.shuffle(delegate);
        return this;
    }

    /**
     * Reverses this Vec in-place.
     *
     * <pre>{@code
     * vec(1, 2, 3).reverse(); // => vec(3, 2, 1)
     * }</pre>
     */
    @NonNull
    public Vec<T> reverse() {
        Collections.reverse(delegate);
        return this;
    }

    /**
     * Advanced configuration hook for low-level tuning.
     * <p>
     * This method exposes selected, performance-oriented operations on the
     * underlying {@link ArrayList}.
     * Typical use cases are pre-sizing for bulk appends and explicitly
     * shrinking long-lived Vec instances.
     * </p>
     *
     * <pre>{@code
     * vec.configure(cfg -> {
     *     cfg.ensureCapacity(10_000); // prepare for bulk appends
     *     cfg.compact(); // optionally shrink after large removals
     * });
     * }</pre>
     *
     * @param configurer callback receiving a configuration view for this Vec
     * @return this Vec
     */
    @NonNull
    public Vec<T> configure(@NonNull final Consumer<? super Config<T>> configurer) {
        Objects.requireNonNull(configurer, "Configurer must not be null");
        configurer.accept(new Config<>() {
            @Override
            public void ensureCapacity(final int minCapacity) {
                delegate.ensureCapacity(minCapacity);
            }

            @Override
            public void compact() {
                delegate.trimToSize();
            }
        });
        return this;
    }

    /**
     * Configuration view for {@link Vec#configure(Consumer)}.
     * <p>
     * Only exposes low-level operations that affect memory layout but do not
     * change the logical contents of the Vec.
     * </p>
     */
    public interface Config<T> {

        /**
         * Ensures that the backing array can hold at least {@code minCapacity}
         * elements without further reallocation.
         *
         * @param minCapacity the desired minimum capacity (non-negative)
         */
        void ensureCapacity(int minCapacity);

        /**
         * Shrinks the backing array to exactly {@link Vec#size()} elements.
         * <p>
         * This may copy the underlying array; avoid calling it in tight loops.
         * </p>
         */
        void compact();
    }

    /**
     * Reduces the internal capacity of this Vec to its current size.
     * <p>
     * Useful after large removals when the Vec will live long and is not expected
     * to grow much further. This may copy elements internally; do not call it in
     * tight loops.
     * </p>
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).drop(2).compact(); // shrink backing array to size 2
     * }</pre>
     *
     * @return this Vec
     */
    @NonNull
    public Vec<T> compact() {
        delegate.trimToSize();
        return this;
    }

    /**
     * Removes all elements (in-place).
     *
     * <pre>{@code
     * vec(1, 2, 3).clear(); // => vec()
     * }</pre>
     */
    @NonNull
    public Vec<T> clear() {
        delegate.clear();
        return this;
    }

    // --- 4. Accessors, Search & Checks ---

    /**
     * Returns the element at the given index (throws if out of bounds).
     *
     * <pre>{@code
     * vec(10, 20, 30).get(1); // => 20
     * }</pre>
     */
    @Nullable
    public T get(final int index) {
        return delegate.get(index);
    }

    /**
     * Returns the element at the given index, or throws with the given message if
     * out of bounds.
     *
     * @param index the index
     * @param err   the error message for the exception when index is out of bounds
     * @return the element at the index
     * @throws NoSuchElementException if index is out of bounds (with the given
     *                                message)
     *
     *                                <pre>{@code
    * vec(10, 20).get(1, "bad index");  // => 20
     * }</pre>
     */
    @Nullable
    public T get(final int index, @NonNull final String err) {
        if (index < 0 || index >= delegate.size()) {
            throw new NoSuchElementException(err);
        }
        return delegate.get(index);
    }

    /**
     * Returns the element at the index, or the default value if out of bounds.
     *
     * <pre>{@code
     * vec(10, 20).getOr(2, -1); // => -1
     * vec(10, 20).getOr(0, -1); // => 10
     * }</pre>
     */
    @Nullable
    public T getOr(final int index, @Nullable final T defaultValue) {
        if (index >= 0 && index < delegate.size()) {
            return delegate.get(index);
        }
        return defaultValue;
    }

    /**
     * Returns the element at the index as Optional, or empty if out of bounds.
     *
     * <pre>{@code
     * vec(10, 20).getMaybe(1); // => Optional[20]
     * vec(10).getMaybe(5); // => Optional.empty
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> getMaybe(final int index) {
        if (index >= 0 && index < delegate.size()) {
            return Optional.ofNullable(delegate.get(index));
        }
        return Optional.empty();
    }

    @Override
    public T first() {
        if (delegate.isEmpty())
            throw new NoSuchElementException("Vec is empty");
        return delegate.getFirst();
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> firstMaybe() {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.ofNullable(delegate.getFirst());
    }

    @Override
    public T last() {
        if (delegate.isEmpty())
            throw new NoSuchElementException("Vec is empty");
        return delegate.getLast();
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> lastMaybe() {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.ofNullable(delegate.getLast());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(@Nullable final T o) {
        return delegate.contains(o);
    }

    @Override
    public int indexOf(@Nullable final T o) {
        return delegate.indexOf(o);
    }

    @Override
    public int indexOf(@NonNull final Predicate<? super T> predicate) {
        final int n = delegate.size();
        for (int i = 0; i < n; i++) {
            if (predicate.test(delegate.get(i)))
                return i;
        }
        return -1;
    }

    @Override
    public int lastIndexOf(@Nullable final T o) {
        return delegate.lastIndexOf(o);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean containsAll(@Nullable final Iterable<? extends T> items) {
        if (items == null)
            return false;
        if (items instanceof Vec<?> v)
            return delegate.containsAll(((Vec<? extends T>) v).backing());
        for (final T item : items) {
            if (!contains(item))
                return false;
        }
        return true;
    }

    @SafeVarargs
    public final boolean containsAll(@Nullable final T... items) {
        if (items == null)
            return false;
        return delegate.containsAll(Arrays.asList(items));
    }

    @SafeVarargs
    public final boolean containsAny(@Nullable final T... items) {
        if (items == null)
            return false;
        return !Collections.disjoint(delegate, Arrays.asList(items));
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean containsAny(@Nullable final Iterable<? extends T> items) {
        if (items == null)
            return false;
        if (items instanceof Vec<?> v) {
            final ArrayList<?> other = ((Vec<? extends T>) v).backing();
            final int otherSize = other.size();
            if (otherSize == 0)
                return false;
            if (delegate.size() <= otherSize) {
                for (int i = 0, size = delegate.size(); i < size; i++) {
                    if (other.contains(delegate.get(i)))
                        return true;
                }
            } else {
                for (int i = 0; i < otherSize; i++) {
                    if (delegate.contains(other.get(i)))
                        return true;
                }
            }
            return false;
        }
        if (items instanceof Collection<?>) {
            final Collection<?> c = (Collection<?>) items;
            if (c.isEmpty())
                return false;
            final int delegateSize = delegate.size();
            // Heuristic: iterate over the smaller side and use contains() on the larger one.
            if (c.size() <= delegateSize) {
                if (c instanceof List<?> list && list instanceof RandomAccess) {
                    for (int i = 0, n = list.size(); i < n; i++) {
                        if (delegate.contains(list.get(i)))
                            return true;
                    }
                } else {
                    for (final Object item : c) {
                        if (delegate.contains(item))
                            return true;
                    }
                }
            } else {
                for (int i = 0; i < delegateSize; i++) {
                    if (c.contains(delegate.get(i)))
                        return true;
                }
            }
            return false;
        }
        for (final T item : items) {
            if (contains(item))
                return true;
        }
        return false;
    }

    // --- Aggregation ---

    /**
     * Returns the minimum element according to the comparator, or empty if empty.
     *
     * <pre>{@code
     * vec(3, 1, 2).min(Comparator.naturalOrder()); // => Optional[1]
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> min(@NonNull final Comparator<? super T> comparator) {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.of(Collections.min(delegate, comparator));
    }

    /**
     * Returns the maximum element according to the comparator, or empty if empty.
     *
     * <pre>{@code
     * vec(3, 1, 2).max(Comparator.naturalOrder()); // => Optional[3]
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> max(@NonNull final Comparator<? super T> comparator) {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.of(Collections.max(delegate, comparator));
    }

    /**
     * Returns a random element, or empty if this Vec is empty.
     *
     * <pre>{@code
     * vec(1, 2, 3).sample(); // => Optional of one of 1, 2, 3
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> sample() {
        if (delegate.isEmpty())
            return Optional.empty();
        final int index = ThreadLocalRandom.current().nextInt(delegate.size());
        return Optional.ofNullable(delegate.get(index));
    }

    /**
     * Returns a Vec of n randomly chosen elements (with replacement).
     *
     * <pre>{@code
     * vec(1, 2, 3).sample(2); // => vec of 2 random elements
     * }</pre>
     */
    @NonNull
    public Vec<T> sample(final int n) {
        if (n < 0)
            throw new IllegalArgumentException("Count must be non-negative");
        if (delegate.isEmpty() || n == 0)
            return Vec.of();

        final Vec<T> result = Vec.withCapacity(n);
        final var random = ThreadLocalRandom.current();
        final int size = delegate.size();

        for (int i = 0; i < n; i++) {
            result.add(delegate.get(random.nextInt(size)));
        }
        return result;
    }

    /**
     * Counts occurrences of each element; returns map element -> count.
     *
     * <pre>{@code
     * vec(1, 2, 1, 2, 1).frequency(); // => {1=3, 2=2}
     * }</pre>
     */
    @NonNull
    @SuppressWarnings("null")
    public Map<T, Long> frequency() {
        final Map<T, Long> counts = new LinkedHashMap<>();
        for (int i = 0, size = delegate.size(); i < size; i++) {
            counts.merge(delegate.get(i), 1L, Long::sum);
        }
        return counts;
    }

    /**
     * Counts elements by key; returns map key -> count.
     *
     * <pre>{@code
     * vec(1, 2, 3, 4).frequencyBy(x -> x % 2); // => {0=2, 1=2}
     * }</pre>
     */
    @NonNull
    @SuppressWarnings("null")
    public <K> Map<K, Long> frequencyBy(@NonNull final Function<? super T, ? extends K> classifier) {
        final Map<K, Long> counts = new LinkedHashMap<>();
        for (int i = 0, size = delegate.size(); i < size; i++) {
            final T item = delegate.get(i);
            final K key = classifier.apply(item);
            counts.merge(key, 1L, Long::sum);
        }
        return counts;
    }

    // --- 6. Stream & Iteration ---

    @Override
    @SuppressWarnings("null")
    public void forEach(@NonNull final Consumer<? super T> action) {
        delegate.forEach(action);
    }

    @Override
    @NonNull
    public Vec<T> each(@NonNull final Consumer<? super T> action) {
        delegate.forEach(action);
        return this;
    }

    @Override
    @NonNull
    public Vec<T> each(@NonNull final ObjIntConsumer<? super T> action) {
        final int n = delegate.size();
        for (int i = 0; i < n; i++) {
            action.accept(delegate.get(i), i);
        }
        return this;
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Stream<T> stream() {
        return delegate.stream();
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Iterator<T> iterator() {
        return delegate.iterator();
    }

    // --- 7. Export & Utilities ---

    @Override
    @NonNull
    public List<T> toList() {
        return new ArrayList<>(delegate);
    }

    @Override
    @NonNull
    public Set<T> toSet() {
        return new LinkedHashSet<>(delegate);
    }

    @Override
    @NonNull
    public Unique<T> toUnique() {
        return Unique.of(delegate);
    }

    /**
     * Builds a Dict from this Vec using the key mapper (value = element).
     *
     * <pre>{@code
     * vec("a", "b", "c").toDict(s -> s); // => dict("a","a", "b","b", "c","c")
     * }</pre>
     */
    public <K> Dict<K, T> toDict(@NonNull final Function<? super T, ? extends K> keyMapper) {
        return toDict(keyMapper, t -> t);
    }

    /**
     * Builds a Dict from this Vec using key and value mappers.
     *
     * <pre>{@code
     * vec(1, 2, 3).toDict(x -> "k" + x, x -> x * 10); // => dict("k1",10, "k2",20, "k3",30)
     * }</pre>
     */
    public <K, V> Dict<K, V> toDict(@NonNull final Function<? super T, ? extends K> keyMapper,
            @NonNull final Function<? super T, ? extends V> valueMapper) {
        final Dict<K, V> dict = Dict.of();
        for (int i = 0, size = delegate.size(); i < size; i++) {
            final T item = delegate.get(i);
            dict.set(keyMapper.apply(item), valueMapper.apply(item));
        }
        return dict;
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public T[] toArray(@NonNull final IntFunction<T[]> generator) {
        return delegate.toArray(generator.apply(delegate.size()));
    }

    /**
     * Returns a shallow copy of this Vec.
     *
     * <pre>{@code
     * Vec<Integer> v = vec(1, 2, 3).copy();
     * }</pre>
     * <p>
     * The underlying {@link ArrayList} is copied. Mutating the copy does not
     * affect the original and vice versa.
     * </p>
     */
    @NonNull
    public Vec<T> copy() {
        // Use the Collection-based constructor to ensure the backing list is copied
        return new Vec<>((Collection<? extends T>) delegate);
    }

    /**
     * Package-private access to the backing list for same-type fast paths only.
     * When the other operand is also a {@link Vec}, use this to avoid iterating
     * through the Iterable API. Do not store or mutate the returned list; use only
     * for addAll/removeAll/contains/containsAll during the operation.
     */
    ArrayList<T> backing() {
        return delegate;
    }

    /**
     * Returns a Vec of integers from start (inclusive) to end (exclusive), step 1.
     *
     * <pre>{@code
     * range(0, 5); // => vec(0, 1, 2, 3, 4) (Sugar.range)
     * Vec.range(0, 5); // same
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> range(final int startInclusive, final int endExclusive) {
        return range(startInclusive, endExclusive, 1);
    }

    /**
     * Returns a Vec of integers from start to end with the given step.
     *
     * <pre>{@code
     * range(0, 10, 2); // => vec(0, 2, 4, 6, 8)
     * }</pre>
     */
    @NonNull
    public static Vec<Integer> range(final int startInclusive, final int endExclusive, final int step) {
        if (step == 0)
            throw new IllegalArgumentException("Step cannot be zero");
        if (step == Integer.MIN_VALUE)
            throw new IllegalArgumentException("Step cannot be Integer.MIN_VALUE");

        // If step direction contradicts start/end relation, the range is empty.
        if (step > 0 && startInclusive >= endExclusive)
            return Vec.of();
        if (step < 0 && startInclusive <= endExclusive)
            return Vec.of();

        final int absStep = Math.abs(step);
        final long diff = Math.abs((long) endExclusive - (long) startInclusive);

        // Check for safe calculation of count to avoid overflow
        if (diff > (long) Integer.MAX_VALUE - 8) {
            throw new IllegalArgumentException("Range size exceeds array limits");
        }

        final long countLong = (diff + absStep - 1) / absStep;
        if (countLong > Integer.MAX_VALUE - 8) {
            throw new IllegalArgumentException("Range size exceeds array limits");
        }
        final int count = (int) countLong;

        final ArrayList<Integer> list = new ArrayList<>(count);

        // Use long for calculation to prevent overflow during iteration
        long current = startInclusive;
        final long end = endExclusive;

        final long stepLong = step;
        for (int i = 0; i < count; i++) {
            if (step > 0 && current >= end)
                break;
            if (step < 0 && current <= end)
                break;
            list.add((int) current);
            current += stepLong;
        }
        return new Vec<>(list);
    }

    @Override
    @NonNull
    public Vec<T> toVec() {
        return this;
    }

    @Override
    @NonNull
    public Seq<T> toSeq() {
        return this;
    }

    // --- 8. Identity & Object Overrides ---

    @Override
    public String toString() {
        return delegate.toString();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;
        if (o instanceof Vec<?> v) {
            return delegate.equals(v.delegate);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }
}