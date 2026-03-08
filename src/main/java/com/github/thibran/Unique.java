package com.github.thibran;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A wrapper around {@link LinkedHashSet} providing a modern, fluent API for
 * unique collections.
 * <p>
 * Use {@link Sugar#unique(Object[]) unique()} for concise
 * construction.
 * </p>
 */
public final class Unique<T> implements Seq<T>, Serializable, IntoUnique<T>, IntoSeq<T>, IntoVec<T> {

    private final LinkedHashSet<T> delegate;

    @Serial
    private static final long serialVersionUID = 1L;

    // --- Constructors ---

    private Unique(@NonNull final LinkedHashSet<T> set) {
        this.delegate = set;
    }

    /**
     * Copies the given collection into a new Unique. Null is treated as empty.
     */
    private Unique(@Nullable final Collection<? extends T> coll) {
        this.delegate = coll == null
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(coll);
    }

    /**
     * Returns an empty Unique.
     *
     * <pre>{@code
     * unique(); // or Unique.of()
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> of() {
        return new Unique<>(new LinkedHashSet<>());
    }

    /**
     * Returns a Unique containing the given elements (duplicates removed, insertion
     * order).
     *
     * <pre>{@code
     * unique(1, 2, 2, 3); // => unique(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public static <T> Unique<T> of(@Nullable final T... items) {
        final LinkedHashSet<T> set = new LinkedHashSet<>();
        if (items != null) {
            Collections.addAll(set, items);
        }
        return new Unique<>(set);
    }

    // --- Primitive Array Overloads ---

    /**
     * Returns a Unique from the given int array.
     * 
     * <pre>{@code
     * unique(new int[] { 1, 2, 1 });
     * }</pre>
     */
    @NonNull
    public static Unique<Integer> of(final int[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Integer> set = new LinkedHashSet<>();
        for (final int i : items)
            set.add(i);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given double array.
     * 
     * <pre>{@code
     * unique(new double[] { 1.0, 2.0 });
     * }</pre>
     */
    @NonNull
    public static Unique<Double> of(final double[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Double> set = new LinkedHashSet<>();
        for (final double d : items)
            set.add(d);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given long array.
     * 
     * <pre>{@code
     * unique(new long[] { 1L, 2L });
     * }</pre>
     */
    @NonNull
    public static Unique<Long> of(final long[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Long> set = new LinkedHashSet<>();
        for (final long l : items)
            set.add(l);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given boolean array.
     * 
     * <pre>{@code
     * unique(new boolean[] { true, false });
     * }</pre>
     */
    @NonNull
    public static Unique<Boolean> of(final boolean[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Boolean> set = new LinkedHashSet<>();
        for (final boolean b : items)
            set.add(b);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given byte array.
     *
     * <pre>{@code
     * unique(new byte[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Unique<Byte> of(final byte[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Byte> set = new LinkedHashSet<>();
        for (final byte b : items)
            set.add(b);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given short array.
     *
     * <pre>{@code
     * unique(new short[] { 1, 2, 3 });
     * }</pre>
     */
    @NonNull
    public static Unique<Short> of(final short[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Short> set = new LinkedHashSet<>();
        for (final short s : items)
            set.add(s);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given float array.
     *
     * <pre>{@code
     * unique(new float[] { 1.0f, 2.0f });
     * }</pre>
     */
    @NonNull
    public static Unique<Float> of(final float[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Float> set = new LinkedHashSet<>();
        for (final float f : items)
            set.add(f);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given char array.
     *
     * <pre>{@code
     * unique(new char[] { 'a', 'b', 'c' });
     * }</pre>
     */
    @NonNull
    public static Unique<Character> of(final char[] items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<Character> set = new LinkedHashSet<>();
        for (final char c : items)
            set.add(c);
        return new Unique<>(set);
    }

    // --- Standard Factories ---

    /**
     * Returns a Unique containing the elements of the collection (duplicates
     * removed).
     *
     * <pre>{@code
     * unique(List.of("a", "b", "a")); // => unique("a", "b")
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> of(@Nullable final Collection<? extends T> items) {
        return new Unique<>(items);
    }

    /**
     * Returns a Unique that uses the given set as its backing storage without copying.
     * The returned Unique and the set reference the same data; do not modify the set
     * through other references while using the Unique (or vice versa), or behaviour
     * is undefined.
     *
     * @param set the backing set (not copied)
     * @return a Unique view over the set
     */
    @NonNull
    public static <T> Unique<T> wrap(@NonNull final LinkedHashSet<T> set) {
        return new Unique<>(set);
    }

    /**
     * Returns a Unique containing the elements of the given iterable (copied,
     * duplicates removed, insertion order).
     * Null is treated as empty.
     *
     * <pre>{@code
     * Unique.of(iterable); // any Iterable, not only Collection
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> of(@Nullable final Iterable<? extends T> items) {
        if (items == null)
            return Unique.of();
        final LinkedHashSet<T> set = items instanceof Collection<?> c
                ? new LinkedHashSet<>(c.size())
                : new LinkedHashSet<>();
        for (final T item : items)
            set.add(item);
        return new Unique<>(set);
    }

    /**
     * Returns a Unique from the given IntoUnique (e.g. another Unique, Vec, or
     * custom type).
     * Null is treated as empty.
     *
     * <pre>{@code
     * Unique.of(someUnique);
     * Unique.of(someVec); // or any type implementing IntoUnique
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public static <T> Unique<T> of(@Nullable final IntoUnique<? extends T> intoUnique) {
        if (intoUnique == null)
            return Unique.of();
        return (Unique<T>) intoUnique.toUnique();
    }

    /**
     * Collects the stream into a Unique.
     *
     * <pre>{@code
     * Stream.of(1, 2, 2).collect(Unique.into());
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> of(@NonNull final Stream<? extends T> stream) {
        final Unique<T> result = Unique.of();
        for (final Iterator<? extends T> it = stream.iterator(); it.hasNext();) {
            result.add(it.next());
        }
        return result;
    }

    /**
     * Returns an empty Unique with the given initial capacity.
     *
     * <pre>{@code
     * Unique.withCapacity(100);
     * }</pre>
     */
    @NonNull
    public static <T> Unique<T> withCapacity(final int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Capacity must be non-negative: " + initialCapacity);
        }
        final int capacity = (int) (initialCapacity / 0.75f) + 1;
        return new Unique<>(new LinkedHashSet<>(capacity));
    }

    /** Capacity for a HashSet to hold elementCount elements without resize (load factor 0.75). */
    private static int hashSetCapacity(final int elementCount) {
        return elementCount <= 0 ? 16 : (int) (elementCount / 0.75f) + 1;
    }

    /**
     * Collector to build a Unique from a Stream.
     *
     * <pre>{@code
     * Stream.of(1, 2, 2).collect(Unique.into()); // => unique(1, 2)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public static <T> Collector<T, ?, Unique<T>> into() {
        return Collector.<T, LinkedHashSet<T>, Unique<T>>of(
                LinkedHashSet::new,
                LinkedHashSet::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                },
                Unique::new);
    }

    // --- Inner Classes ---

    /**
     * Result of {@link Unique#partition(Predicate)}: matched and rejected elements.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).partition(x -> x % 2 == 0).matched(); // => unique(2, 4)
     * }</pre>
     */
    public record Partition<T>(@NonNull Unique<T> matched, @NonNull Unique<T> rejected) {
    }

    // --- 1. Functional Transformations ---

    /**
     * Returns elements that match the predicate.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).filter(x -> x > 2); // => unique(3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> filter(@NonNull final Predicate<? super T> predicate) {
        final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size());
        for (final T item : delegate) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return new Unique<>(result);
    }

    /**
     * Returns elements that match the predicate, evaluated in parallel.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the predicate
     * must therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #filter(Predicate)} variant is
     * often cheaper; {@code parFilter} is intended for larger, CPU-bound
     * workloads.
     * The result preserves the encounter order of this Unique.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).parFilter(x -> x > 2); // => unique(3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> parFilter(@NonNull final Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "Predicate must not be null");
        final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size());
        delegate.parallelStream()
                .filter(predicate)
                .forEachOrdered(result::add);
        return new Unique<>(result);
    }

    /**
     * Returns a Unique with all non-null elements of this Unique.
     *
     * <pre>{@code
     * unique(1, null, 2).keep(); // => unique(1, 2)
     * }</pre>
     */
    @Override
    @NonNull
    public Vec<T> keep() {
        final Vec<T> result = Vec.of();
        for (final T item : delegate) {
            if (item != null) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Applies the mapper to each element and keeps only non-null results (deduplicated).
     *
     * <pre>{@code
     * unique("1", "x", "2").keep(s -> {
     *     try {
     *         return Integer.parseInt(s);
     *     } catch (NumberFormatException e) {
     *         return null;
     *     }
     * }); // => unique(1, 2)
     * }</pre>
     */
    @Override
    @NonNull
    public <R> Vec<R> keep(@NonNull final Function<? super T, ? extends R> mapper) {
        final Vec<R> result = Vec.of();
        for (final T item : delegate) {
            final R mapped = mapper.apply(item);
            if (mapped != null) {
                result.add(mapped);
            }
        }
        return result;
    }

    /**
     * Applies the mapper to each element in parallel and keeps only non-null
     * results.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the mapper must
     * therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #keep(Function)} variant is
     * often cheaper; {@code parKeep} is intended for larger, CPU-bound workloads.
     * The result preserves the encounter order of this Unique in the resulting
     * Vec.
     *
     * <pre>{@code
     * unique("1", "x", "2").parKeep(s -> {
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
        final java.util.List<? extends R> list = delegate.parallelStream()
                .map(mapper)
                .filter(Objects::nonNull)
                .toList();
        return Vec.of(list);
    }

    /**
     * Maps each element using the given function.
     *
     * <pre>{@code
     * unique(1, 2, 3).map(x -> x * 2); // => unique(2, 4, 6)
     * }</pre>
     */
    @NonNull
    public <R> Unique<R> map(@NonNull final Function<? super T, ? extends R> mapper) {
        final LinkedHashSet<R> result = new LinkedHashSet<>(delegate.size());
        for (final T item : delegate) {
            result.add(mapper.apply(item));
        }
        return new Unique<>(result);
    }

    /**
     * Maps each element in parallel using the given function.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the mapper must
     * therefore be thread-safe and preferably side-effect free.
     * For small collections, the sequential {@link #map(Function)} variant is
     * often cheaper; {@code parMap} is intended for larger, CPU-bound workloads.
     * The result is returned as a {@link Vec}, preserving the encounter order of
     * this Unique; mapped duplicates are allowed in the result.
     *
     * <pre>{@code
     * unique(1, 2, 3).parMap(x -> x * 2); // => vec(2, 4, 6)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> parMap(@NonNull final Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "Mapper must not be null");
        final java.util.List<? extends R> list = delegate.parallelStream()
                .map(mapper)
                .toList();
        return Vec.of(list);
    }

    /**
     * Maps each element to an iterable and flattens (duplicates removed).
     *
     * <pre>{@code
     * unique(1, 2).flatMap(x -> vec(x, x * 10)); // => unique(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    public <R> Unique<R> flatMap(@NonNull final Function<? super T, ? extends Iterable<? extends R>> mapper) {
        final Unique<R> result = Unique.withCapacity(delegate.size());
        for (final T item : delegate) {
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
     * The result is returned as a {@link Vec}, preserving the encounter order of
     * this Unique; mapped duplicates are allowed in the result.
     *
     * <pre>{@code
     * unique(1, 2).parFlatMap(x -> vec(x, x * 10)); // => vec(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> parFlatMap(@NonNull final Function<? super T, ? extends Iterable<? extends R>> mapper) {
        Objects.requireNonNull(mapper, "Mapper must not be null");
        final java.util.List<? extends R> list = delegate.parallelStream()
                .flatMap(item -> {
                    final Iterable<? extends R> mapped = mapper.apply(item);
                    if (mapped == null) {
                        return Stream.<R>empty();
                    }
                    return StreamSupport.stream(mapped.spliterator(), false);
                })
                .toList();
        return Vec.of(list);
    }

    /**
     * Maps each element to a Stream and flattens (duplicates removed).
     *
     * <pre>{@code
     * unique(1, 2).flatMapStream(x -> Stream.of(x, x * 10)); // => unique(1, 10, 2, 20)
     * }</pre>
     */
    @NonNull
    public <R> Unique<R> flatMapStream(@NonNull final Function<? super T, ? extends Stream<? extends R>> mapper) {
        final Unique<R> result = Unique.withCapacity(delegate.size());
        for (final T e : delegate) {
            final Stream<? extends R> s = mapper.apply(e);
            if (s != null) {
                for (final Iterator<? extends R> it = s.iterator(); it.hasNext(); ) {
                    result.add(it.next());
                }
            }
        }
        return result;
    }

    /**
     * Flattens one level: each element must be Iterable.
     *
     * <pre>{@code
     * unique(vec(1, 2), vec(3)).flatten(); // => unique(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public <R> Unique<R> flatten() {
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
     * Groups elements by the key returned by the classifier.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).groupBy(x -> x % 2); // => map 0->vec(2,4), 1->vec(1,3)
     * }</pre>
     */
    @NonNull
    public <K> Map<K, Vec<T>> groupBy(@NonNull final Function<? super T, ? extends K> classifier) {
        final Map<K, Vec<T>> map = new LinkedHashMap<>();
        for (final T item : delegate) {
            final K key = classifier.apply(item);
            map.computeIfAbsent(key, k -> Vec.of()).add(item);
        }
        return map;
    }

    /**
     * Splits into matched and rejected by the predicate.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).partition(x -> x % 2 == 0); // => Partition(matched, rejected)
     * }</pre>
     */
    @NonNull
    public Partition<T> partition(@NonNull final Predicate<? super T> predicate) {
        final int cap = Math.max(1, delegate.size() / 2);
        final Unique<T> matched = Unique.withCapacity(cap);
        final Unique<T> rejected = Unique.withCapacity(cap);

        for (final T item : delegate) {
            if (predicate.test(item)) {
                matched.add(item);
            } else {
                rejected.add(item);
            }
        }
        return new Partition<>(matched, rejected);
    }

    // --- 2. Set Theory ---

    /**
     * Returns the union of this Unique and the given iterable.
     *
     * <pre>{@code
     * unique(1, 2).union(vec(2, 3)); // => unique(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public Unique<T> union(@Nullable final Iterable<? extends T> other) {
        if (other == null)
            return copy();
        if (other instanceof Unique<?> u) {
            final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size() + u.backing().size());
            result.addAll(delegate);
            result.addAll((Collection<? extends T>) u.backing());
            return new Unique<>(result);
        }
        final Unique<T> result = this.copy();
        result.addAll(other);
        return result;
    }

    /**
     * Returns elements that are in both this Unique and the given iterable.
     *
     * <pre>{@code
     * unique(1, 2, 3).intersection(vec(2, 3, 4)); // => unique(2, 3)
     * }</pre>
     */
    @NonNull
    public Unique<T> intersection(@Nullable final Iterable<?> other) {
        if (other == null)
            return Unique.of();
        if (other instanceof Unique<?> u) {
            final LinkedHashSet<?> otherSet = u.backing();
            final LinkedHashSet<T> result = new LinkedHashSet<>(Math.min(delegate.size(), otherSet.size()));
            for (final T item : delegate) {
                if (otherSet.contains(item)) {
                    result.add(item);
                }
            }
            return new Unique<>(result);
        }
        final Set<Object> set;
        if (other instanceof Collection<?> c) {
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
        final LinkedHashSet<T> result = new LinkedHashSet<>(Math.min(delegate.size(), set.size()));
        for (final T item : delegate) {
            if (set.contains(item)) {
                result.add(item);
            }
        }
        return new Unique<>(result);
    }

    /**
     * Returns elements in this Unique that are not in the given iterable.
     *
     * <pre>{@code
     * unique(1, 2, 3).difference(vec(2)); // => unique(1, 3)
     * }</pre>
     */
    @NonNull
    public Unique<T> difference(@Nullable final Iterable<?> other) {
        if (other == null)
            return copy();
        if (other instanceof Unique<?> u) {
            final LinkedHashSet<?> otherSet = u.backing();
            final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size());
            for (final T item : delegate) {
                if (!otherSet.contains(item)) {
                    result.add(item);
                }
            }
            return new Unique<>(result);
        }
        final Set<Object> set;
        if (other instanceof Collection<?> c) {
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
        final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size());
        for (final T item : delegate) {
            if (!set.contains(item)) {
                result.add(item);
            }
        }
        return new Unique<>(result);
    }

    /**
     * Symmetric difference: elements in this or other but not in both.
     *
     * <pre>{@code
     * unique(1, 2, 3).differenceSymmetric(vec(2, 3, 4)); // => unique(1, 4)
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public Unique<T> differenceSymmetric(@Nullable final Iterable<? extends T> other) {
        if (other == null)
            return copy();

        if (other instanceof Unique<?> u) {
            final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size() + u.backing().size());
            result.addAll(delegate);
            result.removeAll(u.backing());
            for (final T item : (Iterable<T>) u.backing()) {
                if (!delegate.contains(item))
                    result.add(item);
            }
            return new Unique<>(result);
        }

        final Set<T> otherSet;
        if (other instanceof Collection<?> c) {
            otherSet = new HashSet<>(hashSetCapacity(c.size()));
            if (c instanceof List<?> list && list instanceof RandomAccess) {
                for (int i = 0, n = list.size(); i < n; i++)
                    otherSet.add((T) list.get(i));
            } else {
                for (final T e : (Iterable<T>) other)
                    otherSet.add(e);
            }
        } else {
            otherSet = new HashSet<>(16);
            for (final T e : other)
                otherSet.add(e);
        }
        final Unique<T> result = Unique.withCapacity(Math.max(delegate.size(), otherSet.size()));

        for (final T item : delegate) {
            if (!otherSet.contains(item))
                result.add(item);
        }

        for (final T item : otherSet) {
            if (!delegate.contains(item))
                result.add(item);
        }
        return result;
    }

    // --- 3. Slicing ---

    /**
     * Takes the first n elements (by iteration order).
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).take(2); // => unique(1, 2)
     * }</pre>
     */
    @NonNull
    public Unique<T> take(final int n) {
        if (n <= 0)
            return Unique.of();
        if (n >= delegate.size())
            return copy();

        final LinkedHashSet<T> result = new LinkedHashSet<>(n);
        int i = 0;
        for (final T item : delegate) {
            if (i++ >= n)
                break;
            result.add(item);
        }
        return new Unique<>(result);
    }

    /**
     * Takes elements while the predicate is true.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).take(x -> x < 3); // => unique(1, 2)
     * }</pre>
     */
    @NonNull
    public Unique<T> take(@NonNull final Predicate<? super T> predicate) {
        final Unique<T> result = Unique.withCapacity(delegate.size());
        for (final T item : delegate) {
            if (!predicate.test(item))
                break;
            result.add(item);
        }
        return result;
    }

    /**
     * Takes the last n elements (by iteration order).
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).takeLast(2); // => unique(3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> takeLast(final int n) {
        if (n <= 0)
            return Unique.of();
        if (n >= delegate.size())
            return copy();

        final List<T> list = new ArrayList<>(delegate);
        return Unique.of(list.subList(list.size() - n, list.size()));
    }

    /**
     * Takes the last elements that match the predicate (from the end).
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).takeLast(x -> x >= 3); // => unique(3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> takeLast(@NonNull final Predicate<? super T> predicate) {
        final ArrayList<T> list = new ArrayList<>(delegate);
        int splitIndex = list.size();

        for (int i = list.size() - 1; i >= 0 && predicate.test(list.get(i)); i--) {
            splitIndex = i;
        }
        return Unique.of(list.subList(splitIndex, list.size()));
    }

    /**
     * Drops the first n elements.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).drop(2); // => unique(3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> drop(final int n) {
        if (n <= 0)
            return copy();
        if (n >= delegate.size())
            return Unique.of();

        final LinkedHashSet<T> result = new LinkedHashSet<>(delegate.size() - n);
        int i = 0;
        for (final T item : delegate) {
            if (i++ < n)
                continue;
            result.add(item);
        }
        return new Unique<>(result);
    }

    /**
     * Drops elements while the predicate is true.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).drop(x -> x < 3); // => unique(3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> drop(@NonNull final Predicate<? super T> predicate) {
        final Unique<T> result = Unique.withCapacity(delegate.size());
        boolean dropping = true;
        for (final T item : delegate) {
            if (dropping && predicate.test(item)) {
                continue;
            }
            dropping = false;
            result.add(item);
        }
        return result;
    }

    /**
     * Drops the last n elements.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).dropLast(2); // => unique(1, 2)
     * }</pre>
     */
    @NonNull
    public Unique<T> dropLast(final int n) {
        if (n <= 0)
            return copy();
        if (n >= delegate.size())
            return Unique.of();

        final ArrayList<T> list = new ArrayList<>(delegate);
        return Unique.of(list.subList(0, list.size() - n));
    }

    /**
     * Drops the last elements that match the predicate.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).dropLast(x -> x >= 3); // => unique(1, 2)
     * }</pre>
     */
    @NonNull
    public Unique<T> dropLast(@NonNull final Predicate<? super T> predicate) {
        final ArrayList<T> list = new ArrayList<>(delegate);
        int splitIndex = list.size();

        for (int i = list.size() - 1; i >= 0 && predicate.test(list.get(i)); i--) {
            splitIndex = i;
        }
        return Unique.of(list.subList(0, splitIndex));
    }

    /**
     * Returns a new Unique containing elements from index {@code fromIndex}
     * (inclusive) to
     * {@code toIndex} (exclusive), in iteration order.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4, 5).slice(1, 4); // => unique(2, 3, 4)
     * }</pre>
     *
     * @param fromIndex start index (inclusive)
     * @param toIndex   end index (exclusive)
     * @return a new Unique with the slice; throws IndexOutOfBoundsException if
     *         indices are invalid
     */
    @NonNull
    public Unique<T> slice(final int fromIndex, final int toIndex) {
        final List<T> list = new ArrayList<>(delegate);
        return Unique.of(list.subList(fromIndex, toIndex));
    }

    // --- Advanced Transformation ---

    /**
     * Performs a stateful loop over elements, allowing full control over iteration,
     * lookahead, and output.
     * <p>
     * <b>Note:</b> The unique set is temporarily copied into a list to allow
     * efficient lookahead (peek).
     * </p>
     *
     * @param action The loop body receiving the context and the current element.
     * @param <R>    The type of the result elements.
     * @return A new Unique set containing the elements produced by the loop.
     *
     *         <pre>{@code
     * unique(1, 2, 3).loop((ctx, x) -> ctx.add(x * 2));  // => unique(2, 4, 6)
     * }</pre>
     */
    @NonNull
    public <R> Unique<R> loop(@NonNull final BiConsumer<TransformContext<T, R>, ? super T> action) {
        // We create a temporary ArrayList snapshot to allow efficient index-based
        // access (peek/skip)
        final ArrayList<T> snapshot = new ArrayList<>(this.delegate);
        final Unique<R> result = Unique.withCapacity(snapshot.size());
        final TransformEngine<T, R> engine = new TransformEngine<>(snapshot, result);
        engine.run(action);
        return result;
    }

    // --- Internal Implementation ---

    private static final class TransformEngine<IN, OUT> implements TransformContext<IN, OUT> {
        private final ArrayList<IN> source;
        private final Unique<OUT> result;

        // Loop State
        private int currentIndex = 0;
        private boolean stopSignal = false;
        private int skipCount = 0;

        TransformEngine(ArrayList<IN> source, Unique<OUT> result) {
            this.source = source;
            this.result = result;
        }

        void run(BiConsumer<TransformContext<IN, OUT>, ? super IN> action) {
            final int size = source.size();
            for (currentIndex = 0; currentIndex < size; currentIndex++) {
                if (stopSignal)
                    break;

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
            // Unique handles collections efficiently
            if (items instanceof Collection<?>) {
                Collection<? extends OUT> c = (Collection<? extends OUT>) items;
                result.addAll(c);
            } else {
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
            final int peekIdx = currentIndex + steps;
            if (peekIdx < source.size()) {
                return Optional.ofNullable(source.get(peekIdx));
            }
            return Optional.empty();
        }
    }

    // --- 4. Mutable Operations ---

    /**
     * Adds an element (in-place). No-op if already present.
     * <p>
     * Unique allows null elements; {@code item} may be null.
     * </p>
     *
     * <pre>{@code
     * unique(1, 2).add(3); // => unique(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Unique<T> add(@Nullable final T item) {
        delegate.add(item);
        return this;
    }

    /**
     * Adds multiple elements (in-place). Duplicates are ignored.
     *
     * <pre>{@code
     * unique(1).add(2, 3); // => unique(1, 2, 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public final Unique<T> add(@Nullable final T... items) {
        if (items != null) {
            Collections.addAll(delegate, items);
        }
        return this;
    }

    /**
     * Adds all elements from the iterable (in-place).
     *
     * <pre>{@code
     * unique(1, 2).addAll(vec(3, 4)); // => unique(1, 2, 3, 4)
     * }</pre>
     */
    @NonNull
    public Unique<T> addAll(@Nullable final Iterable<? extends T> items) {
        if (items != null) {
            for (final T e : items)
                delegate.add(e);
        }
        return this;
    }

    /**
     * Adds all elements from the collection (in-place). Performance overload when
     * the argument is already a Collection.
     */
    @NonNull
    public Unique<T> addAll(@Nullable final Collection<? extends T> items) {
        if (items != null) {
            delegate.addAll(items);
        }
        return this;
    }

    /**
     * Removes the element (in-place).
     *
     * <pre>{@code
     * unique(1, 2, 3).remove(2); // => unique(1, 3)
     * }</pre>
     */
    @NonNull
    public Unique<T> remove(@Nullable final T item) {
        delegate.remove(item);
        return this;
    }

    /**
     * Removes all elements that are in the given iterable (in-place).
     *
     * <pre>{@code
     * unique(1, 2, 3).removeAll(vec(2)); // => unique(1, 3)
     * }</pre>
     */
    @NonNull
    public Unique<T> removeAll(@Nullable final Iterable<? extends T> items) {
        if (items != null) {
            if (items instanceof Collection<?>) {
                // Use the Collection path directly when possible to avoid an intermediate HashSet.
                delegate.removeAll((Collection<?>) items);
            } else {
                for (final T e : items) {
                    delegate.remove(e);
                }
            }
        }
        return this;
    }

    /**
     * Removes all elements that are in the given collection (in-place). Performance
     * overload when the argument is already a Collection.
     */
    @NonNull
    public Unique<T> removeAll(@Nullable final Collection<? extends T> items) {
        if (items != null) {
            delegate.removeAll(items);
        }
        return this;
    }

    /**
     * Removes the given elements (in-place).
     *
     * <pre>{@code
     * unique(1, 2, 3).removeAll(2, 3); // => unique(1)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public final Unique<T> removeAll(@Nullable final T... items) {
        if (items != null) {
            for (final T item : items) {
                delegate.remove(item);
            }
        }
        return this;
    }

    /**
     * Removes all elements that match the predicate (in-place).
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).removeIf(x -> x % 2 == 0); // => unique(1, 3)
     * }</pre>
     */
    @NonNull
    public Unique<T> removeIf(@NonNull final Predicate<? super T> filter) {
        delegate.removeIf(filter);
        return this;
    }

    /**
     * If present, removes the element; otherwise adds it (in-place).
     *
     * <pre>{@code
     * unique(1, 2).toggle(2); // => unique(1)
     * unique(1).toggle(2); // => unique(1, 2)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Unique<T> toggle(@Nullable final T item) {
        if (!delegate.remove(item)) {
            delegate.add(item);
        }
        return this;
    }

    /**
     * Sorts this Unique in natural order (in-place; iteration order changes).
     * <p>
     * All elements must be mutually comparable according to their natural ordering;
     * otherwise a {@link ClassCastException} may be thrown at runtime (same
     * contract as {@link java.util.List#sort(java.util.Comparator)} with
     * {@code null} comparator or {@link java.util.stream.Stream#sorted()}).
     *
     * <pre>{@code
     * unique(3, 1, 2).sort(); // => unique(1, 2, 3)
     * }</pre>
     */
    @NonNull
    public Unique<T> sort() {
        final List<T> list = new ArrayList<>(delegate);
        list.sort(null);
        delegate.clear();
        delegate.addAll(list);
        return this;
    }

    /**
     * Sorts this Unique with the given comparator (in-place).
     *
     * <pre>{@code
     * unique(3, 1, 2).sort(Comparator.reverseOrder()); // => unique(3, 2, 1)
     * }</pre>
     */
    @NonNull
    public Unique<T> sort(@Nullable final Comparator<? super T> c) {
        final List<T> list = new ArrayList<>(delegate);
        list.sort(c);
        delegate.clear();
        delegate.addAll(list);
        return this;
    }

    /**
     * Reverses this Unique in-place (iteration order).
     * <p>
     * Consistent with {@link Vec#reverse()} naming.
     * </p>
     *
     * <pre>{@code
     * unique(1, 2, 3).reverse(); // => unique(3, 2, 1)
     * }</pre>
     */
    @NonNull
    public Unique<T> reverse() {
        final List<T> list = new ArrayList<>(delegate);
        Collections.reverse(list);
        delegate.clear();
        delegate.addAll(list);
        return this;
    }

    /**
     * Removes all elements (in-place).
     *
     * <pre>{@code
     * unique(1, 2, 3).clear(); // => unique()
     * }</pre>
     */
    @NonNull
    public Unique<T> clear() {
        delegate.clear();
        return this;
    }

    // --- 5. Accessors & Seq Implementation ---

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(@Nullable final T o) {
        return delegate.contains(o);
    }

    // Note: Iteration based methods (first, last, find...) are provided by Seq
    // default methods

    @Override
    public T last() {
        if (delegate.isEmpty())
            throw new NoSuchElementException("Unique is empty");
        return delegate.getLast(); // Java 21 SequencedCollection
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> lastMaybe() {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.ofNullable(delegate.getLast());
    }

    /**
     * Returns a random element, or empty if this Unique is empty.
     *
     * <pre>{@code
     * unique(1, 2, 3).sample(); // => Optional of one of 1, 2, 3
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<T> sample() {
        // O(N) unfortunately
        if (delegate.isEmpty())
            return Optional.empty();
        final int index = ThreadLocalRandom.current().nextInt(delegate.size());
        final Iterator<T> it = delegate.iterator();
        for (int i = 0; i < index; i++)
            it.next();
        return Optional.ofNullable(it.next());
    }

    /**
     * Returns a Unique of n randomly chosen elements (no duplicates, without
     * replacement).
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).sample(2); // => unique of 2 random elements
     * }</pre>
     */
    @NonNull
    public Unique<T> sample(final int n) {
        if (n < 0)
            throw new IllegalArgumentException("Count must be non-negative");
        if (delegate.isEmpty() || n == 0)
            return Unique.of();

        final List<T> list = new ArrayList<>(delegate);
        Collections.shuffle(list);
        return Unique.of(list.subList(0, Math.min(n, list.size())));
    }

    // --- 6. Set Theory Checks ---

    /**
     * Returns true if every element of this Unique is in the given iterable.
     *
     * <pre>{@code
     * unique(1, 2).isSubsetOf(vec(1, 2, 3)); // => true
     * }</pre>
     */
    public boolean isSubsetOf(@Nullable final Iterable<?> other) {
        if (other == null)
            return false;
        if (other instanceof Unique<?> u)
            return u.backing().containsAll(delegate);
        final Set<Object> set;
        if (other instanceof Collection<?> c) {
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
        return set.containsAll(delegate);
    }

    /**
     * Returns true if this Unique contains every element of the given iterable.
     *
     * <pre>{@code
     * unique(1, 2, 3).isSupersetOf(vec(1, 2)); // => true
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    public boolean isSupersetOf(@Nullable final Iterable<? extends T> other) {
        if (other == null)
            return true;
        if (other instanceof Unique<?> u)
            return delegate.containsAll(u.backing());
        if (other instanceof List<?> list && list instanceof RandomAccess) {
            for (int i = 0, n = list.size(); i < n; i++) {
                if (!delegate.contains((T) list.get(i)))
                    return false;
            }
        } else {
            for (final T e : other) {
                if (!delegate.contains(e))
                    return false;
            }
        }
        return true;
    }

    /**
     * Returns true if this Unique and the given iterable have no elements in
     * common.
     *
     * <pre>{@code
     * unique(1, 2).isDisjoint(vec(3, 4)); // => true
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    public boolean isDisjoint(@Nullable final Iterable<? extends T> other) {
        if (other == null)
            return true;
        if (other instanceof Unique<?> u) {
            final LinkedHashSet<?> otherSet = u.backing();
            final int delegateSize = delegate.size();
            final int otherSize = otherSet.size();
            if (delegateSize <= otherSize) {
                for (final T item : delegate) {
                    if (otherSet.contains(item))
                        return false;
                }
            } else {
                for (final Object e : otherSet) {
                    if (delegate.contains(e))
                        return false;
                }
            }
            return true;
        }
        if (other instanceof Collection<?> c && delegate.size() <= c.size()) {
            for (final T item : delegate) {
                if (c.contains(item))
                    return false;
            }
            return true;
        }
        if (other instanceof List<?> list && list instanceof RandomAccess) {
            final int n = list.size();
            for (int i = 0; i < n; i++) {
                if (delegate.contains((T) list.get(i)))
                    return false;
            }
        } else {
            for (final T e : other) {
                if (delegate.contains(e))
                    return false;
            }
        }
        return true;
    }

    /**
     * Counts elements by key; returns map key -> count.
     *
     * <pre>{@code
     * unique(1, 2, 3, 4).frequencyBy(x -> x % 2); // => {0=2, 1=2}
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public <K> Map<K, Long> frequencyBy(@NonNull final Function<? super T, ? extends K> classifier) {
        final Map<K, Long> counts = new LinkedHashMap<>();
        for (final T item : delegate) {
            final K key = classifier.apply(item);
            counts.merge(key, 1L, Long::sum);
        }
        return counts;
    }

    // --- 7. Interop & Utilities ---

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Iterator<T> iterator() {
        return delegate.iterator();
    }

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Stream<T> stream() {
        return delegate.stream();
    }

    @Override
    @SuppressWarnings("null")
    public void forEach(@NonNull final Consumer<? super T> action) {
        delegate.forEach(action);
    }

    @Override
    @NonNull
    public Unique<T> each(@NonNull final Consumer<? super T> action) {
        delegate.forEach(action);
        return this;
    }

    @Override
    @NonNull
    public Unique<T> each(@NonNull final ObjIntConsumer<? super T> action) {
        int i = 0;
        for (final T item : delegate) {
            action.accept(item, i++);
        }
        return this;
    }

    @Override
    @NonNull
    public Vec<T> toVec() {
        return Vec.of(delegate);
    }

    @Override
    @NonNull
    public Set<T> toSet() {
        return new LinkedHashSet<>(delegate);
    }

    @Override
    @NonNull
    public Unique<T> toUnique() {
        return this;
    }

    @Override
    @NonNull
    public Seq<T> toSeq() {
        return this;
    }

    /**
     * Returns a shallow copy of this Unique.
     *
     * <pre>{@code
     * unique(1, 2, 3).copy();
     * }</pre>
     * <p>
     * The underlying {@link LinkedHashSet} is copied. Mutating the copy does not
     * affect the original and vice versa.
     * </p>
     */
    @NonNull
    public Unique<T> copy() {
        // Use the Collection-based constructor to ensure the backing set is copied
        return new Unique<>((Collection<? extends T>) delegate);
    }

    /**
     * Package-private access to the backing set for set-operation fast paths only.
     * When the other operand is also a {@link Unique}, call this on that instance
     * to avoid building a temporary set from its iterable. Do not store or mutate
     * the returned set; use only for contains/containsAll during the operation.
     */
    LinkedHashSet<T> backing() {
        return delegate;
    }

    /**
     * Builds a Dict from this Unique using the key mapper (value = element).
     *
     * <pre>{@code
     * unique("a", "b").toDict(s -> s);
     * }</pre>
     */
    @NonNull
    public <K> Dict<K, T> toDict(@NonNull final Function<? super T, ? extends K> keyMapper) {
        return toDict(keyMapper, t -> t);
    }

    /**
     * Builds a Dict from this Unique using key and value mappers.
     *
     * <pre>{@code
     * unique(1, 2, 3).toDict(x -> "k" + x, x -> x * 10);
     * }</pre>
     */
    @NonNull
    public <K, V> Dict<K, V> toDict(@NonNull final Function<? super T, ? extends K> keyMapper,
            @NonNull final Function<? super T, ? extends V> valueMapper) {
        final Dict<K, V> dict = Dict.of();
        for (final T item : delegate) {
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

    // --- 8. Identity ---

    @Override
    public String toString() {
        return delegate.toString();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;
        if (o instanceof Unique<?> u) {
            return delegate.equals(u.delegate);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }
}