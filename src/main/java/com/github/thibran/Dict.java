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

/**
 * A wrapper around {@link LinkedHashMap} providing a modern, fluent API for
 * Key-Value maps.
 * <p>
 * Use {@link Sugar#dict(Object, Object) dict(k, v)} for
 * concise construction.
 * </p>
 */
public final class Dict<K, V> implements Serializable, Iterable<Map.Entry<K, V>>, IntoDict<K, V> {

    private final LinkedHashMap<K, V> delegate;

    @Serial
    private static final long serialVersionUID = 1L;

    // --- Constructors ---

    private Dict(@NonNull final LinkedHashMap<K, V> map) {
        this.delegate = map;
    }

    /**
     * Copies the given map into a new Dict. Null is treated as empty.
     */
    private Dict(@Nullable final Map<? extends K, ? extends V> map) {
        this.delegate = map == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(map);
    }

    /**
     * Returns an empty Dict.
     *
     * <pre>{@code
     * dict(); // or Dict.of()
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> of() {
        return new Dict<>(new LinkedHashMap<>());
    }

    /**
     * Returns an empty Dict with the given initial capacity.
     *
     * <pre>{@code
     * Dict.withCapacity(100);
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> withCapacity(final int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Capacity must be non-negative: " + initialCapacity);
        }
        final int capacity = (int) (initialCapacity / 0.75f) + 1;
        return new Dict<>(new LinkedHashMap<>(capacity));
    }

    /**
     * Returns a Dict with one key-value pair.
     *
     * <pre>{@code
     * dict("host", "localhost");
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K key, @Nullable final V value) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(key, value);
        return new Dict<>(map);
    }

    /**
     * Returns a Dict from the given map.
     *
     * <pre>{@code
     * dict(Map.of("a", 1, "b", 2));
     * }</pre>
     */
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final Map<? extends K, ? extends V> map) {
        return new Dict<>(map);
    }

    /**
     * Returns a Dict that uses the given map as its backing storage without copying.
     * The returned Dict and the map reference the same data; do not modify the map
     * through other references while using the Dict (or vice versa), or behaviour
     * is undefined.
     *
     * @param map the backing map (not copied)
     * @return a Dict view over the map
     */
    @NonNull
    public static <K, V> Dict<K, V> wrap(@NonNull final LinkedHashMap<K, V> map) {
        return new Dict<>(map);
    }

    /**
     * Returns a Dict from the given IntoDict (e.g. another Dict or custom type).
     * Null is treated as empty.
     *
     * <pre>{@code
     * Dict.of(someDict); // or any type implementing IntoDict
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final IntoDict<? extends K, ? extends V> intoDict) {
        if (intoDict == null)
            return Dict.of();
        return (Dict<K, V>) intoDict.toDict();
    }

    /**
     * Builds a Dict from a stream using key and value mappers.
     *
     * <pre>{@code
     * vec(1, 2, 3).stream().collect(Dict.into(x -> "k" + x, x -> x * 10));
     * }</pre>
     */
    @NonNull
    public static <T, K, V> Dict<K, V> of(@NonNull final Stream<T> stream,
            @NonNull final Function<? super T, ? extends K> keyMapper,
            @NonNull final Function<? super T, ? extends V> valueMapper) {
        final Dict<K, V> result = Dict.of();
        for (final Iterator<T> it = stream.iterator(); it.hasNext();) {
            final T t = it.next();
            result.set(keyMapper.apply(t), valueMapper.apply(t));
        }
        return result;
    }

    // --- Overloaded Factories (Pairs) ---

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        map.put(k6, v6);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        map.put(k6, v6);
        map.put(k7, v7);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7,
            @Nullable final K k8, @Nullable final V v8) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        map.put(k6, v6);
        map.put(k7, v7);
        map.put(k8, v8);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7,
            @Nullable final K k8, @Nullable final V v8,
            @Nullable final K k9, @Nullable final V v9) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        map.put(k6, v6);
        map.put(k7, v7);
        map.put(k8, v8);
        map.put(k9, v9);
        return new Dict<>(map);
    }

    @SuppressWarnings("null")
    @NonNull
    public static <K, V> Dict<K, V> of(@Nullable final K k1, @Nullable final V v1,
            @Nullable final K k2, @Nullable final V v2,
            @Nullable final K k3, @Nullable final V v3,
            @Nullable final K k4, @Nullable final V v4,
            @Nullable final K k5, @Nullable final V v5,
            @Nullable final K k6, @Nullable final V v6,
            @Nullable final K k7, @Nullable final V v7,
            @Nullable final K k8, @Nullable final V v8,
            @Nullable final K k9, @Nullable final V v9,
            @Nullable final K k10, @Nullable final V v10) {
        final LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        map.put(k6, v6);
        map.put(k7, v7);
        map.put(k8, v8);
        map.put(k9, v9);
        map.put(k10, v10);
        return new Dict<>(map);
    }

    // --- Factories (Indexed) ---

    /**
     * Builds a Dict mapping index to element (0 -> first, 1 -> second, ...).
     *
     * <pre>{@code
     * indexed("a", "b", "c"); // => dict(0,"a", 1,"b", 2,"c")
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public static <V> Dict<Integer, V> indexed(@Nullable final V... items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, V> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    /**
     * Builds a Dict from an iterable: index -> element.
     *
     * <pre>{@code
     * Dict.indexed(vec("a", "b", "c"));
     * }</pre>
     */
    @NonNull
    public static <V> Dict<Integer, V> indexed(@Nullable final Iterable<V> items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, V> map = items instanceof Collection<?> c
                ? new LinkedHashMap<>(c.size())
                : new LinkedHashMap<>();
        int i = 0;
        for (final V item : items) {
            map.put(i++, item);
        }
        return new Dict<>(map);
    }

    // --- Primitive Indexed Overloads ---

    @NonNull
    public static Dict<Integer, Integer> indexed(final int[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Double> indexed(final double[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Double> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Long> indexed(final long[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Long> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Boolean> indexed(final boolean[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Boolean> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Byte> indexed(final byte[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Byte> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Short> indexed(final short[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Short> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Float> indexed(final float[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Float> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    @NonNull
    public static Dict<Integer, Character> indexed(final char[] items) {
        if (items == null)
            return Dict.of();
        final LinkedHashMap<Integer, Character> map = new LinkedHashMap<>(items.length);
        for (int i = 0; i < items.length; i++) {
            map.put(i, items[i]);
        }
        return new Dict<>(map);
    }

    /**
     * Collector to build a Dict from a Stream using key and value mappers.
     *
     * <pre>{@code
     * vec(1, 2).stream().collect(Dict.into(k -> "k" + k, v -> v));
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public static <T, K, V> Collector<T, ?, Dict<K, V>> into(
            @NonNull final Function<? super T, ? extends K> keyMapper,
            @NonNull final Function<? super T, ? extends V> valueMapper) {
        return Collector.<T, LinkedHashMap<K, V>, Dict<K, V>>of(
                LinkedHashMap::new,
                (map, element) -> map.put(keyMapper.apply(element), valueMapper.apply(element)),
                (left, right) -> {
                    left.putAll(right);
                    return left;
                },
                Dict::new);
    }

    // --- Inner Classes ---

    /**
     * Result of {@link Dict#partition(BiPredicate)}: matched and rejected entries.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).partition((k, v) -> v > 1).matched(); // => dict("b", 2)
     * }</pre>
     */
    public record Partition<K, V>(@NonNull Dict<K, V> matched, @NonNull Dict<K, V> rejected) {
    }

    // --- 1. Accessors (The "No Null" Zone) ---

    /**
     * Returns the value for the key as Optional, or empty if absent.
     *
     * <pre>{@code
     * dict("a", 1).getMaybe("a"); // => Optional[1]
     * dict("a", 1).getMaybe("x"); // => Optional.empty
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<V> getMaybe(@Nullable final K key) {
        return Optional.ofNullable(delegate.get(key));
    }

    /**
     * Returns the value for the key, or the default value if absent.
     *
     * <pre>{@code
     * dict("a", 1).getOr("a", -1); // => 1
     * dict("a", 1).getOr("x", -1); // => -1
     * }</pre>
     */
    @Nullable
    public V getOr(@Nullable final K key, @Nullable final V defaultValue) {
        final V value = delegate.get(key);
        if (value != null) {
            return value;
        }
        if (delegate.containsKey(key)) {
            return null;
        }
        return defaultValue;
    }

    /**
     * Returns the value for the key, or the result of the supplier if absent.
     *
     * <pre>{@code
     * dict("a", 1).getOr("x", () -> 0); // => 0 when "x" absent
     * }</pre>
     */
    @Nullable
    public V getOr(@Nullable final K key, @NonNull final Supplier<V> defaultProvider) {
        final V value = delegate.get(key);
        if (value != null) {
            return value;
        }
        if (delegate.containsKey(key)) {
            return null;
        }
        return defaultProvider.get();
    }

    /**
     * Returns the value for the given key, or throws if the key is absent.
     * <p>
     * Consistent with {@link Vec#get(int)} / {@link Vec#get(int, String)}: primary
     * access that throws when element is missing.
     * </p>
     *
     * @param key the key
     * @return the value (may be null if the map stores null for this key)
     * @throws NoSuchElementException if the key is not present
     *
     *                                <pre>{@code
    * dict("a", 1).get("a");  // => 1
     * }</pre>
     */
    @Nullable
    public V get(@Nullable final K key) {
        if (!delegate.containsKey(key)) {
            throw new NoSuchElementException("Key not found: " + key);
        }
        return delegate.get(key);
    }

    /**
     * Returns the value for the given key, or throws with the given message if the
     * key is absent.
     *
     * @param key the key
     * @param err the error message for the exception when the key is not present
     * @return the value (may be null if the map stores null for this key)
     * @throws NoSuchElementException if the key is not present (with the given
     *                                message)
     *
     *                                <pre>{@code
    * dict("a", 1).get("a", "missing");  // => 1
     * }</pre>
     */
    @Nullable
    public V get(@Nullable final K key, @NonNull final String err) {
        if (!delegate.containsKey(key)) {
            throw new NoSuchElementException(err);
        }
        return delegate.get(key);
    }

    /**
     * Returns the first entry (key-value pair) in iteration order.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).firstEntry(); // => Map.Entry("a", 1)
     * }</pre>
     */
    public Map.Entry<K, V> firstEntry() {
        if (delegate.isEmpty())
            throw new NoSuchElementException("Dict is empty");
        return delegate.entrySet().iterator().next();
    }

    /**
     * Returns the first entry as Optional, or empty if this dict is empty.
     *
     * <pre>{@code
     * dict("a", 1).firstEntryMaybe(); // => Optional[Entry("a", 1)]
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<Map.Entry<K, V>> firstEntryMaybe() {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.of(delegate.entrySet().iterator().next());
    }

    /**
     * Returns the last entry (key-value pair) in iteration order.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).lastEntry(); // => Map.Entry("b", 2)
     * }</pre>
     */
    public Map.Entry<K, V> lastEntry() {
        if (delegate.isEmpty())
            throw new NoSuchElementException("Dict is empty");
        return delegate.lastEntry(); // Java 21 SequencedMap
    }

    /**
     * Returns the last entry as Optional, or empty if this dict is empty.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).lastEntryMaybe(); // => Optional[Entry("b", 2)]
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<Map.Entry<K, V>> lastEntryMaybe() {
        if (delegate.isEmpty())
            return Optional.empty();
        return Optional.ofNullable(delegate.lastEntry()); // Java 21 SequencedMap
    }

    /**
     * Returns the first entry (key-value pair) in iteration order.
     * <p>
     * Consistent with {@link Seq#first()} naming; equivalent to
     * {@link #firstEntry()}.
     * </p>
     *
     * @return the first entry
     * @throws NoSuchElementException if this dict is empty
     *
     *                                <pre>{@code
    * dict("a", 1, "b", 2).first();  // => Map.Entry("a", 1)
     * }</pre>
     */
    public Map.Entry<K, V> first() {
        return firstEntry();
    }

    /**
     * Returns the first entry (key-value pair) in iteration order, or empty if this
     * dict is empty.
     * <p>
     * Consistent with {@link Seq#firstMaybe()} naming; equivalent to
     * {@link #firstEntryMaybe()}.
     * </p>
     *
     * <pre>{@code
     * dict("a", 1).firstMaybe(); // => Optional[Entry("a", 1)]
     * }</pre>
     */
    @NonNull
    public Optional<Map.Entry<K, V>> firstMaybe() {
        return firstEntryMaybe();
    }

    /**
     * Returns the last entry (key-value pair) in iteration order.
     * <p>
     * Consistent with {@link Seq#last()} naming; equivalent to
     * {@link #lastEntry()}.
     * </p>
     *
     * @return the last entry
     * @throws NoSuchElementException if this dict is empty
     *
     *                                <pre>{@code
    * dict("a", 1, "b", 2).last();  // => Map.Entry("b", 2)
     * }</pre>
     */
    public Map.Entry<K, V> last() {
        return lastEntry();
    }

    /**
     * Returns the last entry (key-value pair) in iteration order, or empty if this
     * dict is empty.
     * <p>
     * Consistent with {@link Seq#lastMaybe()} naming; equivalent to
     * {@link #lastEntryMaybe()}.
     * </p>
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).lastMaybe(); // => Optional[Entry("b", 2)]
     * }</pre>
     */
    @NonNull
    public Optional<Map.Entry<K, V>> lastMaybe() {
        return lastEntryMaybe();
    }

    /**
     * Returns a random value from this dict, or empty if empty.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).sample(); // => Optional of 1 or 2
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<V> sample() {
        if (delegate.isEmpty())
            return Optional.empty();
        final int index = ThreadLocalRandom.current().nextInt(delegate.size());
        final Iterator<V> it = delegate.values().iterator();
        for (int i = 0; i < index; i++)
            it.next();
        return Optional.ofNullable(it.next());
    }

    // --- 2. Checks, Search & Predicates ---

    /**
     * Returns true if this dict contains the key.
     *
     * <pre>{@code
     * dict("a", 1).containsKey("a"); // => true
     * }</pre>
     */
    public boolean containsKey(@Nullable final K key) {
        return delegate.containsKey(key);
    }

    /**
     * Returns true if this dict contains the value.
     *
     * <pre>{@code
     * dict("a", 1).containsValue(1); // => true
     * }</pre>
     */
    public boolean containsValue(@Nullable final V value) {
        return delegate.containsValue(value);
    }

    /**
     * Returns the number of key-value pairs.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).size(); // => 2
     * }</pre>
     */
    public int size() {
        return delegate.size();
    }

    /**
     * Returns true if this dict has no entries.
     *
     * <pre>{@code
     * dict().isEmpty(); // => true
     * }</pre>
     */
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    /**
     * Returns true if this dict has at least one entry.
     *
     * <pre>{@code
     * dict("a", 1).isNonEmpty(); // => true
     * }</pre>
     */
    public boolean isNonEmpty() {
        return !delegate.isEmpty();
    }

    /**
     * Returns the first entry that matches the predicate as Optional.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).find((k, v) -> v > 1); // => Optional[Entry("b", 2)]
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Optional<Map.Entry<K, V>> find(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (predicate.test(entry.getKey(), entry.getValue())) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the number of entries that match the predicate.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).count((k, v) -> v % 2 == 0); // => 1
     * }</pre>
     */
    public int count(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        int count = 0;
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (predicate.test(entry.getKey(), entry.getValue()))
                count++;
        }
        return count;
    }

    /**
     * Returns true if any entry matches the predicate.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).any((k, v) -> v > 1); // => true
     * }</pre>
     */
    public boolean any(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (predicate.test(entry.getKey(), entry.getValue()))
                return true;
        }
        return false;
    }

    /**
     * Returns true if all entries match the predicate.
     *
     * <pre>{@code
     * dict("a", 2, "b", 4).all((k, v) -> v % 2 == 0); // => true
     * }</pre>
     */
    public boolean all(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue()))
                return false;
        }
        return true;
    }

    /**
     * Returns true if no entry matches the predicate.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).none((k, v) -> v > 5); // => true
     * }</pre>
     */
    public boolean none(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        return !any(predicate);
    }

    // --- 3. Ecosystem Integration & Conversions ---
    //
    // Naming convention: keys(), values(), entries() = direct access to the
    // structure (like Map).
    // toX() methods = explicit export/conversion to another type (toList, toVec,
    // toUnique, toMap, toVecKeys, etc.).

    /**
     * Returns the keys of this dict as a Unique (structure access).
     * <p>
     * For export to other types use {@link #toVecKeys()}, {@link #toListKeys()}, or
     * {@link #toUniqueKeys()}.
     * </p>
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).keys(); // => unique("a", "b")
     * }</pre>
     */
    @NonNull
    public Unique<K> keys() {
        return Unique.of(delegate.keySet());
    }

    /**
     * Returns the values of this dict as a Vec (structure access).
     * <p>
     * For export to other types use {@link #toVec()}, {@link #toList()}, or
     * {@link #toUnique()}.
     * </p>
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).values(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    public Vec<V> values() {
        return Vec.of(delegate.values());
    }

    /**
     * Returns the entries (key-value pairs) of this dict as a Vec (structure
     * access).
     *
     * <pre>{@code
     * dict("a", 1).entries(); // => vec(Entry("a", 1))
     * }</pre>
     */
    @NonNull
    public Vec<Map.Entry<K, V>> entries() {
        return Vec.of(delegate.entrySet());
    }

    @NonNull
    public Vec<V> toVec() {
        return values();
    }

    @NonNull
    public Vec<K> toVecKeys() {
        return Vec.of(delegate.keySet());
    }

    @NonNull
    public Unique<V> toUnique() {
        return Unique.of(delegate.values());
    }

    @NonNull
    public Unique<K> toUniqueKeys() {
        return keys();
    }

    @NonNull
    public List<V> toList() {
        return new ArrayList<>(delegate.values());
    }

    @NonNull
    public List<K> toListKeys() {
        return new ArrayList<>(delegate.keySet());
    }

    @NonNull
    public Map<K, V> toMap() {
        return new LinkedHashMap<>(delegate);
    }

    // --- 4. Mutation (Fluent) ---

    /**
     * Associates the key with the value (in-place). Returns this for chaining.
     *
     * <pre>{@code
     * dict("a", 1).set("b", 2); // => dict("a", 1, "b", 2)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Dict<K, V> set(@Nullable final K key, @Nullable final V value) {
        delegate.put(key, value);
        return this;
    }

    /**
     * Puts all entries from the map into this dict (in-place).
     *
     * <pre>{@code
     * dict("a", 1).setAll(Map.of("b", 2));
     * }</pre>
     */
    @NonNull
    public Dict<K, V> setAll(@Nullable final Map<? extends K, ? extends V> map) {
        if (map != null) {
            delegate.putAll(map);
        }
        return this;
    }

    /**
     * Puts all entries from the other Dict into this dict (in-place).
     *
     * <pre>{@code
     * dict("a", 1).setAll(dict("b", 2));
     * }</pre>
     */
    @NonNull
    public Dict<K, V> setAll(@Nullable final Dict<? extends K, ? extends V> other) {
        if (other != null) {
            delegate.putAll(other.backing());
        }
        return this;
    }

    /**
     * Removes the key from this dict (in-place).
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).remove("a"); // => dict("b", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> remove(@Nullable final K key) {
        delegate.remove(key);
        return this;
    }

    /**
     * Removes all entries that match the predicate (in-place).
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).removeIf((k, v) -> v < 2); // => dict("b", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> removeIf(@NonNull final BiPredicate<? super K, ? super V> filter) {
        delegate.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
        return this;
    }

    /**
     * Removes all entries (in-place).
     *
     * <pre>{@code
     * dict("a", 1).clear(); // => dict()
     * }</pre>
     */
    @NonNull
    public Dict<K, V> clear() {
        delegate.clear();
        return this;
    }

    /**
     * Returns the value for the key, or computes and puts it via the provider if
     * absent.
     *
     * <pre>{@code
     * dict("a", 1).getOrAdd("b", () -> 2); // => 2, dict now has "b" -> 2
     * }</pre>
     */
    @SuppressWarnings("null")
    @Nullable
    public V getOrAdd(@Nullable final K key, @NonNull final Supplier<V> provider) {
        return delegate.computeIfAbsent(key, k -> provider.get());
    }

    /**
     * Updates the entry for the key using the remapping function (compute).
     *
     * <pre>{@code
     * dict("a", 1).update("a", (k, v) -> v + 1); // => dict("a", 2)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Dict<K, V> update(@Nullable final K key,
            @NonNull final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        delegate.compute(key, remappingFunction);
        return this;
    }

    /**
     * Merges the value for the key using the remapping function.
     *
     * <pre>{@code
     * dict("a", 1).merge("a", 10, (old, v) -> old + v); // => dict("a", 11)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Dict<K, V> merge(@Nullable final K key, @Nullable final V value,
            @NonNull final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        delegate.merge(key, value, remappingFunction);
        return this;
    }

    /**
     * Sorts entries by key in natural order (in-place).
     *
     * <pre>{@code
     * dict("b", 2, "a", 1).sortByKey(); // => dict("a", 1, "b", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> sortByKey() {
        return sortByKey(null);
    }

    /**
     * Sorts entries by key with the given comparator (in-place).
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).sortByKey(Comparator.reverseOrder());
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public Dict<K, V> sortByKey(@Nullable final Comparator<? super K> comparator) {
        final List<Map.Entry<K, V>> list = new ArrayList<>(delegate.entrySet());
        // noinspection ReplaceNullCheck
        if (comparator == null) {
            list.sort(Map.Entry.comparingByKey((Comparator<? super K>) Comparator.naturalOrder()));
        } else {
            list.sort(Map.Entry.comparingByKey(comparator));
        }

        delegate.clear();
        for (final Map.Entry<K, V> entry : list) {
            delegate.put(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * Sorts entries by value in natural order (in-place).
     *
     * <pre>{@code
     * dict("a", 2, "b", 1).sortByValue(); // => dict("b", 1, "a", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> sortByValue() {
        return sortByValue(null);
    }

    /**
     * Sorts entries by value with the given comparator (in-place).
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).sortByValue(Comparator.reverseOrder());
     * }</pre>
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public Dict<K, V> sortByValue(@Nullable final Comparator<? super V> comparator) {
        final List<Map.Entry<K, V>> list = new ArrayList<>(delegate.entrySet());
        // noinspection ReplaceNullCheck
        if (comparator == null) {
            list.sort(Map.Entry.comparingByValue((Comparator<? super V>) Comparator.naturalOrder()));
        } else {
            list.sort(Map.Entry.comparingByValue(comparator));
        }

        delegate.clear();
        for (final Map.Entry<K, V> entry : list) {
            delegate.put(entry.getKey(), entry.getValue());
        }
        return this;
    }

    // --- 5. Slicing & Filtering (Return NEW Dict) ---

    /**
     * Returns a new Dict containing only the given keys (if present).
     *
     * <pre>{@code
     * dict("a", 1, "b", 2, "c", 3).pick("a", "c"); // => dict("a", 1, "c", 3)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public final Dict<K, V> pick(@Nullable final K... keys) {
        if (keys == null)
            return Dict.of();

        final Dict<K, V> result = Dict.withCapacity(keys.length);

        for (final K key : keys) {
            if (delegate.containsKey(key)) {
                result.set(key, delegate.get(key));
            }
        }
        return result;
    }

    /**
     * Returns a copy of this dict without the given keys.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).omit("b"); // => dict("a", 1)
     * }</pre>
     */
    @SuppressWarnings("null")
    @SafeVarargs
    @NonNull
    public final Dict<K, V> omit(@Nullable final K... keys) {
        final Dict<K, V> result = this.copy();
        if (keys == null)
            return result;

        for (final K key : keys) {
            result.remove(key);
        }
        return result;
    }

    /**
     * Returns a new Dict with only entries that match the predicate.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).filter((k, v) -> v > 1); // => dict("b", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> filter(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        final Dict<K, V> result = Dict.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (predicate.test(entry.getKey(), entry.getValue())) {
                result.set(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    /**
     * Returns a new Dict with all entries whose value is non-null.
     *
     * <pre>{@code
     * dict("a", 1, "b", null).keep(); // => dict("a", 1)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> keep() {
        final Dict<K, V> result = Dict.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (entry.getValue() != null) {
                result.set(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    /**
     * Applies the mapper to each entry and collects non-null results into a Vec.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).keep((k, v) -> v > 1 ? k + v : null); // => vec("b2")
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> keep(@NonNull final BiFunction<? super K, ? super V, ? extends R> mapper) {
        final Vec<R> result = Vec.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            final R mapped = mapper.apply(entry.getKey(), entry.getValue());
            if (mapped != null) {
                result.add(mapped);
            }
        }
        return result;
    }

    /**
     * Returns a new Dict with all entries whose value is non-null, evaluated in
     * parallel.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; values and their
     * keys are processed in parallel, but the resulting Dict preserves the
     * encounter order of this Dict.
     *
     * <pre>{@code
     * dict("a", 1, "b", null, "c", 2).parKeep(); // => dict("a", 1, "c", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> parKeep() {
        final Dict<K, V> result = Dict.withCapacity(delegate.size());
        delegate.entrySet().parallelStream()
                .filter(e -> e.getValue() != null)
                .forEachOrdered(e -> result.set(e.getKey(), e.getValue()));
        return result;
    }

    /**
     * Applies the mapper to each entry in parallel and collects non-null results
     * into a Vec.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the mapper must
     * therefore be thread-safe and preferably side-effect free.
     * The result preserves the encounter order of this Dict.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).parKeep((k, v) -> v > 1 ? k + v : null); // => vec("b2")
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> parKeep(@NonNull final BiFunction<? super K, ? super V, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "Mapper must not be null");
        final List<? extends R> list = delegate.entrySet().parallelStream()
                .map(e -> mapper.apply(e.getKey(), e.getValue()))
                .filter(Objects::nonNull)
                .toList();
        return Vec.of(list);
    }

    /**
     * Splits into two Dicts: matched and rejected by the predicate.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).partition((k, v) -> v % 2 == 0); // => Partition(matched, rejected)
     * }</pre>
     */
    @NonNull
    public Partition<K, V> partition(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        final int cap = Math.max(1, delegate.size() / 2);
        final Dict<K, V> matched = Dict.withCapacity(cap);
        final Dict<K, V> rejected = Dict.withCapacity(cap);

        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            if (predicate.test(entry.getKey(), entry.getValue())) {
                matched.set(entry.getKey(), entry.getValue());
            } else {
                rejected.set(entry.getKey(), entry.getValue());
            }
        }
        return new Partition<>(matched, rejected);
    }

    /**
     * Returns a new Dict with entries that match the predicate, evaluated in
     * parallel.
     * <p>
     * Uses Java's parallel streams and the common ForkJoinPool; the predicate must
     * therefore be thread-safe and preferably side-effect free.
     * The result preserves the encounter order of this Dict.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).parFilter((k, v) -> v > 1); // => dict("b", 2)
     * }</pre>
     */
    @NonNull
    public Dict<K, V> parFilter(@NonNull final BiPredicate<? super K, ? super V> predicate) {
        Objects.requireNonNull(predicate, "Predicate must not be null");
        final Dict<K, V> result = Dict.withCapacity(delegate.size());
        delegate.entrySet().parallelStream()
                .filter(e -> predicate.test(e.getKey(), e.getValue()))
                .forEachOrdered(e -> result.set(e.getKey(), e.getValue()));
        return result;
    }

    // --- Advanced Transformation ---

    /**
     * Performs a stateful loop over the dictionary's entries.
     * <p>
     * Allows changing both key and value types, skipping entries, or stopping
     * early.
     * </p>
     *
     * @param action The loop body receiving the context and the current entry.
     * @param <KR>   Result Key Type
     * @param <VR>   Result Value Type
     * @return A new Dict containing the entries produced by the loop.
     *
     *         <pre>{@code
     * dict("a", 1, "b", 2).loop((ctx, e) -> ctx.add(e.getKey(), e.getValue() * 2));  // => dict("a", 2, "b", 4)
     * }</pre>
     */
    @NonNull
    public <KR, VR> Dict<KR, VR> loop(
            @NonNull final BiConsumer<DictTransformContext<K, V, KR, VR>, ? super Map.Entry<K, V>> action) {
        // Snapshot entries for efficient index access
        final ArrayList<Map.Entry<K, V>> snapshot = new ArrayList<>(this.delegate.entrySet());
        final Dict<KR, VR> result = Dict.withCapacity(snapshot.size());
        final TransformEngine<K, V, KR, VR> engine = new TransformEngine<>(snapshot, result);
        engine.run(action);
        return result;
    }

    // --- Internal Implementation ---

    private static final class TransformEngine<IN_K, IN_V, OUT_K, OUT_V>
            implements DictTransformContext<IN_K, IN_V, OUT_K, OUT_V> {
        private final ArrayList<Map.Entry<IN_K, IN_V>> source;
        private final Dict<OUT_K, OUT_V> result;

        private int currentIndex = 0;
        private boolean stopSignal = false;
        private int skipCount = 0;

        TransformEngine(ArrayList<Map.Entry<IN_K, IN_V>> source, Dict<OUT_K, OUT_V> result) {
            this.source = source;
            this.result = result;
        }

        void run(BiConsumer<DictTransformContext<IN_K, IN_V, OUT_K, OUT_V>, ? super Map.Entry<IN_K, IN_V>> action) {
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
        public void add(@Nullable OUT_K key, @Nullable OUT_V value) {
            result.set(key, value);
        }

        @Override
        public void addAll(@Nullable Map<? extends OUT_K, ? extends OUT_V> map) {
            result.setAll(map);
        }

        @Override
        public int index() {
            return currentIndex;
        }

        @Override
        @SuppressWarnings("null")
        public Dict<OUT_K, OUT_V> history() {
            return result;
        }

        @Override
        @SuppressWarnings("null")
        public Optional<Map.Entry<OUT_K, OUT_V>> historyLast() {
            return result.lastEntryMaybe();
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
        public Optional<Map.Entry<IN_K, IN_V>> peek(int steps) {
            if (steps <= 0)
                throw new IllegalArgumentException("Peek steps must be positive");
            final int peekIdx = currentIndex + steps;
            if (peekIdx < source.size()) {
                return Optional.ofNullable(source.get(peekIdx));
            }
            return Optional.empty();
        }
    }

    // --- 6. Transformations (Return NEW Dict or Vec) ---

    /**
     * Returns a new Dict with the same keys and values transformed by the mapper.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).mapValues((k, v) -> v * 10); // => dict("a", 10, "b", 20)
     * }</pre>
     */
    @NonNull
    public <R> Dict<K, R> mapValues(@NonNull final BiFunction<? super K, ? super V, ? extends R> mapper) {
        final Dict<K, R> result = Dict.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            result.set(entry.getKey(), mapper.apply(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    /**
     * Maps keys to a new type R.
     * <p>
     * <b>Warning:</b> If multiple keys map to the same R, the last entry processed
     * wins (Last Write Wins).
     * </p>
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).mapKeys((k, v) -> k + ":" + v); // => dict("a:1", 1, "b:2", 2)
     * }</pre>
     */
    @NonNull
    public <R> Dict<R, V> mapKeys(@NonNull final BiFunction<? super K, ? super V, ? extends R> mapper) {
        final Dict<R, V> result = Dict.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            result.set(mapper.apply(entry.getKey(), entry.getValue()), entry.getValue());
        }
        return result;
    }

    /**
     * Maps each entry to a value and collects results into a new Vec.
     * <p>
     * Use this when mapping a Dict to a Vec (consistent naming: {@code map} on
     * Vec/Unique means
     * same collection type; Dict maps entries to a Vec, so {@code mapToVec} makes
     * the return type explicit).
     * </p>
     *
     * @param mapper function from (key, value) to result element
     * @param <R>    the result element type
     * @return a new Vec of mapped values
     *
     *         <pre>{@code
    * dict("a", 1, "b", 2).mapToVec((k, v) -> k + "=" + v);  // => vec("a=1", "b=2")
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> mapToVec(@NonNull final BiFunction<? super K, ? super V, ? extends R> mapper) {
        final Vec<R> result = Vec.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            result.add(mapper.apply(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    /**
     * Maps each entry to an iterable and flattens into a Vec.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).flatMap((k, v) -> vec(k, v));
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> flatMap(@NonNull final BiFunction<? super K, ? super V, ? extends Iterable<? extends R>> mapper) {
        final Vec<R> result = Vec.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            final Iterable<? extends R> items = mapper.apply(entry.getKey(), entry.getValue());
            if (items != null) {
                for (final R item : items) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    /**
     * Maps each entry to a Stream and flattens into a Vec.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).flatMapStream((k, v) -> Stream.of(k, v));
     * }</pre>
     */
    @NonNull
    public <R> Vec<R> flatMapStream(
            @NonNull final BiFunction<? super K, ? super V, ? extends Stream<? extends R>> mapper) {
        final Vec<R> result = Vec.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            final Stream<? extends R> s = mapper.apply(entry.getKey(), entry.getValue());
            if (s != null) {
                for (final Iterator<? extends R> it = s.iterator(); it.hasNext();) {
                    result.add(it.next());
                }
            }
        }
        return result;
    }

    /**
     * Returns a new Dict with keys and values swapped.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).invert(); // => dict(1, "a", 2, "b")
     * }</pre>
     */
    @NonNull
    public Dict<V, K> invert() {
        final Dict<V, K> result = Dict.withCapacity(delegate.size());
        for (final Map.Entry<K, V> entry : delegate.entrySet()) {
            result.set(entry.getValue(), entry.getKey());
        }
        return result;
    }

    /**
     * Counts occurrences of each value; returns map value -> count.
     *
     * <pre>{@code
     * dict("a", 1, "b", 1, "c", 2).frequency(); // => {1=2, 2=1}
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Map<V, Long> frequency() {
        final Map<V, Long> counts = new LinkedHashMap<>(delegate.size());
        for (final V value : delegate.values()) {
            counts.merge(value, 1L, Long::sum);
        }
        return counts;
    }

    // --- 7. Iteration & Utilities ---

    @Override
    @SuppressWarnings("null")
    @NonNull
    public Iterator<Map.Entry<K, V>> iterator() {
        return delegate.entrySet().iterator();
    }

    /**
     * Applies the action to each key-value pair (in-place iteration). Returns this
     * for chaining.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).each((k, v) -> System.out.println(k + "=" + v));
     * }</pre>
     */
    @NonNull
    public Dict<K, V> each(@NonNull final BiConsumer<? super K, ? super V> action) {
        delegate.forEach(action);
        return this;
    }

    @SuppressWarnings("null")
    @NonNull
    public Stream<Map.Entry<K, V>> stream() {
        return delegate.entrySet().stream();
    }

    /**
     * Returns an unmodifiable view of this dict as a Map.
     *
     * <pre>{@code
     * dict("a", 1).immutable(); // => Collections.unmodifiableMap(...)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    public Map<K, V> immutable() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(delegate));
    }

    /**
     * Returns a shallow copy of this dict.
     *
     * <pre>{@code
     * dict("a", 1, "b", 2).copy();
     * }</pre>
     * <p>
     * The underlying {@link LinkedHashMap} is copied. Mutating the copy does not
     * affect the original and vice versa.
     * </p>
     */
    @NonNull
    public Dict<K, V> copy() {
        // Use the Map-based constructor to ensure the backing map is copied
        return new Dict<>((Map<? extends K, ? extends V>) delegate);
    }

    /**
     * Package-private access to the backing map for set-operation fast paths only.
     * When the other operand is also a {@link Dict}, use this to avoid going through
     * the Map interface. Do not store or mutate the returned map; use only for
     * putAll/get/contains during the operation.
     */
    LinkedHashMap<K, V> backing() {
        return delegate;
    }

    @Override
    @NonNull
    public Dict<K, V> toDict() {
        return this;
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;
        if (o instanceof Dict<?, ?> d) {
            return delegate.equals(d.delegate);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }
}