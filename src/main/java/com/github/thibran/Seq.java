package com.github.thibran;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A common read-only interface for ordered sequences ({@link Vec} and
 * {@link Unique}).
 * <p>
 * Provides default implementations for searching and aggregating based on
 * {@link Iterable}.
 * </p>
 *
 * @param <T> the type of elements
 */
public interface Seq<T> extends Iterable<T> {

    // --- Checks ---

    /**
     * Returns the number of elements in this sequence.
     *
     * @return the size (number of elements)
     *
     *         <pre>{@code
    * vec(1, 2, 3).size();  // => 3
     * }</pre>
     */
    int size();

    /**
     * Returns true if this sequence has no elements.
     *
     * @return true if empty
     *
     *         <pre>{@code
    * vec().isEmpty();       // => true
     * vec(1, 2).isEmpty();  // => false
     * }</pre>
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns true if this sequence has at least one element.
     *
     * @return true if non-empty
     *
     *         <pre>{@code
    * vec(1).isNonEmpty();  // => true
     * vec().isNonEmpty();   // => false
     * }</pre>
     */
    default boolean isNonEmpty() {
        return size() > 0;
    }

    /**
     * Returns true if this sequence contains the specified element.
     * <p>
     * Note: Implementations like {@link Unique} should override this for O(1)
     * performance.
     * </p>
     *
     * @param o element whose presence is to be tested
     * @return true if this sequence contains the element
     *
     *         <pre>{@code
    * vec(1, 2, 3).contains(2);  // => true
     * vec(1, 2).contains(5);     // => false
     * }</pre>
     */
    default boolean contains(@Nullable T o) {
        for (T item : this) {
            if (Objects.equals(item, o))
                return true;
        }
        return false;
    }

    /**
     * Returns true if this sequence contains all elements of the given iterable.
     *
     * @param items the elements to check for (any Iterable; null treated as empty)
     * @return true if all elements are present (or items is null/empty)
     *
     *         <pre>{@code
    * vec(1, 2, 3).containsAll(vec(1, 3));  // => true
     * vec(1, 2).containsAll(vec(1, 3));     // => false
     * }</pre>
     */
    default boolean containsAll(@Nullable Iterable<? extends T> items) {
        if (items == null)
            return false;
        for (T item : items) {
            if (!contains(item))
                return false;
        }
        return true;
    }

    /**
     * Returns true if this sequence contains at least one element of the given
     * iterable.
     *
     * @param items the elements to check for (any Iterable; null treated as empty)
     * @return true if any element is present
     *
     *         <pre>{@code
    * vec(1, 2, 3).containsAny(vec(3, 5));  // => true
     * vec(1, 2).containsAny(vec(5, 6));     // => false
     * }</pre>
     */
    default boolean containsAny(@Nullable Iterable<? extends T> items) {
        if (items == null)
            return false;
        for (T item : items) {
            if (contains(item))
                return true;
        }
        return false;
    }

    // --- Accessors ---

    /**
     * Returns the first element of this sequence.
     *
     * @return the first element
     * @throws NoSuchElementException if the sequence is empty
     *
     *                                <pre>{@code
    * vec(10, 20, 30).first();  // => 10
     * }</pre>
     */
    @Nullable
    default T first() {
        if (isEmpty())
            throw new NoSuchElementException("Seq is empty");
        return iterator().next();
    }

    /**
     * Returns the first element as an Optional, or empty if the sequence is empty.
     *
     * @return Optional containing the first element or empty
     *
     *         <pre>{@code
    * vec(10, 20).firstMaybe();  // => Optional[10]
     * vec().firstMaybe();        // => Optional.empty
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    default Optional<T> firstMaybe() {
        if (isEmpty())
            return Optional.empty();
        return Optional.ofNullable(iterator().next());
    }

    /**
     * Returns the second element of this sequence.
     *
     * @return the second element
     * @throws NoSuchElementException if there is no second element
     *
     *                                <pre>{@code
    * vec(10, 20, 30).second();  // => 20
     * }</pre>
     */
    @Nullable
    default T second() {
        final Iterator<T> it = iterator();
        if (it.hasNext()) {
            it.next(); // skip 1
            if (it.hasNext())
                return it.next();
        }
        throw new NoSuchElementException("Seq does not have a second element");
    }

    /**
     * Returns the second element as an Optional, or empty if there is no second
     * element.
     *
     * @return Optional containing the second element or empty
     *
     *         <pre>{@code
    * vec(10, 20).secondMaybe();  // => Optional[20]
     * vec(10).secondMaybe();      // => Optional.empty
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    default Optional<T> secondMaybe() {
        final Iterator<T> it = iterator();
        if (it.hasNext()) {
            it.next(); // skip 1
            if (it.hasNext())
                return Optional.ofNullable(it.next());
        }
        return Optional.empty();
    }

    /**
     * Returns the third element of this sequence.
     *
     * @return the third element
     * @throws NoSuchElementException if there is no third element
     *
     *                                <pre>{@code
    * vec(10, 20, 30).third();  // => 30
     * }</pre>
     */
    @Nullable
    default T third() {
        final Iterator<T> it = iterator();
        if (it.hasNext()) {
            it.next(); // skip 1
            if (it.hasNext()) {
                it.next(); // skip 2
                if (it.hasNext())
                    return it.next();
            }
        }
        throw new NoSuchElementException("Seq does not have a third element");
    }

    /**
     * Returns the third element as an Optional, or empty if there is no third
     * element.
     *
     * @return Optional containing the third element or empty
     *
     *         <pre>{@code
    * vec(10, 20, 30).thirdMaybe();  // => Optional[30]
     * vec(10, 20).thirdMaybe();      // => Optional.empty
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    default Optional<T> thirdMaybe() {
        final Iterator<T> it = iterator();
        if (it.hasNext()) {
            it.next(); // skip 1
            if (it.hasNext()) {
                it.next(); // skip 2
                if (it.hasNext())
                    return Optional.ofNullable(it.next());
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the last element of this sequence.
     *
     * @return the last element
     * @throws NoSuchElementException if the sequence is empty
     *
     *                                <pre>{@code
    * vec(10, 20, 30).last();  // => 30
     * }</pre>
     */
    @Nullable
    T last();

    /**
     * Returns the last element as an Optional, or empty if the sequence is empty.
     *
     * @return Optional containing the last element or empty
     *
     *         <pre>{@code
    * vec(10, 20).lastMaybe();  // => Optional[20]
     * vec().lastMaybe();        // => Optional.empty
     * }</pre>
     */
    @NonNull
    Optional<T> lastMaybe();

    // --- Search ---

    /**
     * Returns the index of the first occurrence of the given element, or -1 if not
     * found.
     *
     * @param o element to search for
     * @return index of first occurrence, or -1
     *
     *         <pre>{@code
    * vec("a", "b", "c").indexOf("b");  // => 1
     * vec(1, 2).indexOf(5);            // => -1
     * }</pre>
     */
    default int indexOf(@Nullable T o) {
        int index = 0;
        for (T item : this) {
            if (Objects.equals(item, o))
                return index;
            index++;
        }
        return -1;
    }

    /**
     * Returns the index of the first element that matches the predicate, or -1 if
     * none match.
     *
     * @param predicate the condition to test
     * @return index of first match, or -1
     *
     *         <pre>{@code
    * vec(1, 2, 3, 4).indexOf(x -> x > 2);  // => 2
     * }</pre>
     */
    default int indexOf(@NonNull Predicate<? super T> predicate) {
        int index = 0;
        for (T item : this) {
            if (predicate.test(item))
                return index;
            index++;
        }
        return -1;
    }

    /**
     * Returns the index of the last occurrence of the given element, or -1 if not
     * found.
     *
     * @param o element to search for
     * @return index of last occurrence, or -1
     *
     *         <pre>{@code
    * vec(1, 2, 1, 3).lastIndexOf(1);  // => 2
     * }</pre>
     */
    default int lastIndexOf(@Nullable T o) {
        int index = 0;
        int lastIndex = -1;
        for (T item : this) {
            if (Objects.equals(item, o))
                lastIndex = index;
            index++;
        }
        return lastIndex;
    }

    /**
     * Returns the first element that matches the predicate as an Optional, or empty
     * if none match.
     *
     * @param predicate the condition to test
     * @return Optional of first match or empty
     *
     *         <pre>{@code
    * vec(1, 2, 3, 4).find(x -> x > 2);  // => Optional[3]
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    default Optional<T> find(@NonNull Predicate<? super T> predicate) {
        for (T item : this) {
            if (predicate.test(item))
                return Optional.ofNullable(item);
        }
        return Optional.empty();
    }

    // --- Predicates ---

    /**
     * Returns the number of elements that match the predicate.
     *
     * @param predicate the condition to test
     * @return count of matching elements
     *
     *         <pre>{@code
    * vec(1, 2, 3, 4).count(x -> x % 2 == 0);  // => 2
     * }</pre>
     */
    default int count(@NonNull Predicate<? super T> predicate) {
        int count = 0;
        for (T item : this) {
            if (predicate.test(item))
                count++;
        }
        return count;
    }

    /**
     * Returns true if at least one element matches the predicate.
     *
     * @param predicate the condition to test
     * @return true if any element matches
     *
     *         <pre>{@code
    * vec(1, 2, 3).any(x -> x > 2);  // => true
     * vec(1, 2).any(x -> x > 5);     // => false
     * }</pre>
     */
    default boolean any(@NonNull Predicate<? super T> predicate) {
        for (T item : this) {
            if (predicate.test(item))
                return true;
        }
        return false;
    }

    /**
     * Returns true if all elements match the predicate.
     *
     * @param predicate the condition to test
     * @return true if all elements match
     *
     *         <pre>{@code
    * vec(2, 4, 6).all(x -> x % 2 == 0);  // => true
     * vec(2, 3, 6).all(x -> x % 2 == 0);  // => false
     * }</pre>
     */
    default boolean all(@NonNull Predicate<? super T> predicate) {
        for (T item : this) {
            if (!predicate.test(item))
                return false;
        }
        return true;
    }

    /**
     * Returns true if no element matches the predicate.
     *
     * @param predicate the condition to test
     * @return true if no element matches
     *
     *         <pre>{@code
    * vec(1, 2, 3).none(x -> x > 5);  // => true
     * vec(1, 2, 6).none(x -> x > 5);  // => false
     * }</pre>
     */
    default boolean none(@NonNull Predicate<? super T> predicate) {
        return !any(predicate);
    }

    /**
     * Returns a Vec with all non-null elements of this sequence.
     *
     * <pre>{@code
     * vec(1, null, 2).toSeq().keep(); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    default Vec<T> keep() {
        Vec<T> result = Vec.of();
        for (T item : this) {
            if (item != null) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Applies the mapper to each element and collects non-null results into a Vec.
     *
     * <pre>{@code
     * vec("1", "x", "2").toSeq().keep(s -> {
     *     try {
     *         return Integer.parseInt(s);
     *     } catch (NumberFormatException e) {
     *         return null;
     *     }
     * }); // => vec(1, 2)
     * }</pre>
     */
    @NonNull
    default <R> Vec<R> keep(@NonNull Function<? super T, ? extends R> mapper) {
        Vec<R> result = Vec.of();
        for (T item : this) {
            R mapped = mapper.apply(item);
            if (mapped != null) {
                result.add(mapped);
            }
        }
        return result;
    }

    // --- Iteration ---

    /**
     * Applies the action to each element and returns this sequence (for chaining).
     *
     * @param action consumer to apply to each element
     * @return this sequence
     *
     *         <pre>{@code
    * vec(1, 2, 3).each(x -> System.out.println(x));
     * }</pre>
     */
    @NonNull
    Seq<T> each(@NonNull Consumer<? super T> action);

    /**
     * Applies the action to each element with its index and returns this sequence
     * (for chaining).
     *
     * @param action consumer (element, index) to apply
     * @return this sequence
     *
     *         <pre>{@code
    * vec("a", "b").each((s, i) -> System.out.println(i + ": " + s));
     * }</pre>
     */
    @NonNull
    Seq<T> each(@NonNull ObjIntConsumer<? super T> action);

    // --- Aggregation ---

    /**
     * Reduces the sequence to a single value using the accumulator (no identity).
     * Returns empty if the sequence is empty.
     *
     * @param accumulator combines two elements (e.g. (a, b) -> a + b)
     * @return Optional of the reduced value, or empty if empty
     *
     *         <pre>{@code
    * vec(1, 2, 3).reduce((a, b) -> a + b);  // => Optional[6]
     * vec().reduce((a, b) -> a + b);         // => Optional.empty
     * }</pre>
     */
    @NonNull
    @SuppressWarnings("null")
    default Optional<T> reduce(@NonNull BinaryOperator<T> accumulator) {
        boolean found = false;
        T result = null;
        for (T element : this) {
            if (!found) {
                found = true;
                result = element;
            } else {
                result = accumulator.apply(result, element);
            }
        }
        return found ? Optional.ofNullable(result) : Optional.empty();
    }

    /**
     * Folds the sequence into a single value using an identity and accumulator.
     *
     * @param identity    initial value
     * @param accumulator (accumulated, element) -> new accumulated
     * @param <U>         type of result
     * @return the folded value
     *
     *         <pre>{@code
    * vec(1, 2, 3).fold(0, (acc, x) -> acc + x);  // => 6
     * }</pre>
     */
    @Nullable
    @SuppressWarnings("null")
    default <U> U fold(@Nullable U identity, @NonNull BiFunction<U, ? super T, U> accumulator) {
        U result = identity;
        for (T element : this) {
            result = accumulator.apply(result, element);
        }
        return result;
    }

    /**
     * Joins elements into a string with the given delimiter.
     *
     * @param delimiter string between elements
     * @return joined string
     *
     *         <pre>{@code
    * vec("a", "b", "c").join(", ");  // => "a, b, c"
     * }</pre>
     */
    @NonNull
    default String join(@NonNull CharSequence delimiter) {
        return join(delimiter, "", "");
    }

    /**
     * Joins elements into a string with delimiter, prefix and suffix.
     *
     * @param delimiter string between elements
     * @param prefix    prefix (e.g. "[")
     * @param suffix    suffix (e.g. "]")
     * @return joined string
     *
     *         <pre>{@code
    * vec(1, 2, 3).join(", ", "[", "]");  // => "[1, 2, 3]"
     * }</pre>
     */
    @NonNull
    @SuppressWarnings("null")
    default String join(@NonNull CharSequence delimiter, @NonNull CharSequence prefix, @NonNull CharSequence suffix) {
        StringJoiner joiner = new StringJoiner(delimiter, prefix, suffix);
        for (T item : this) {
            joiner.add(String.valueOf(item));
        }
        return joiner.toString();
    }

    // --- Exports ---

    /**
     * Returns a sequential Stream over the elements of this sequence.
     *
     * @return stream of elements
     *
     *         <pre>{@code
    * vec(1, 2, 3).stream().map(x -> x * 2).toList();
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    default Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    /**
     * Copies this sequence into a new mutable ArrayList.
     *
     * @return new list containing all elements
     *
     *         <pre>{@code
    * vec(1, 2, 3).toList();  // => mutable List
     * }</pre>
     */
    @NonNull
    default List<T> toList() {
        List<T> list = new ArrayList<>(size());
        for (T item : this)
            list.add(item);
        return list;
    }

    /**
     * Returns an unmodifiable list view of this sequence.
     *
     * @return unmodifiable list
     *
     *         <pre>{@code
    * vec(1, 2, 3).immutable();  // => Collections.unmodifiableList(...)
     * }</pre>
     */
    @SuppressWarnings("null")
    @NonNull
    default List<T> immutable() {
        return Collections.unmodifiableList(toList());
    }

    /**
     * Returns a Set of the elements (duplicates removed). Implementation-defined
     * iteration order.
     *
     * @return set of elements
     *
     *         <pre>{@code
    * vec(1, 2, 2, 3).toSet();  // => Set of 1, 2, 3
     * }</pre>
     */
    @NonNull
    Set<T> toSet();

    /**
     * Copies this sequence into a new Vec.
     *
     * @return new Vec with same elements
     *
     *         <pre>{@code
    * unique(1, 2, 3).toVec();  // => Vec with same order
     * }</pre>
     */
    @NonNull
    Vec<T> toVec();

    /**
     * Copies this sequence into a new Unique (duplicates removed, order preserved).
     *
     * @return new Unique
     *
     *         <pre>{@code
    * vec(1, 2, 2, 3).toUnique();  // => Unique(1, 2, 3)
     * }</pre>
     */
    @NonNull
    Unique<T> toUnique();

    /**
     * Returns this sequence as a Seq (for {@link IntoSeq} and APIs accepting
     * {@link IntoSeq}).
     *
     * @return this Seq (never null)
     */
    @NonNull
    default Seq<T> toSeq() {
        return this;
    }

    /**
     * Copies this sequence into a new array using the given generator.
     *
     * @param generator array factory (e.g. String[]::new)
     * @return new array
     *
     *         <pre>{@code
    * vec("a", "b").toArray(String[]::new);  // => new String[]{"a", "b"}
     * }</pre>
     */
    @NonNull
    T[] toArray(@NonNull IntFunction<T[]> generator);

    /**
     * Builds a Dict mapping index to element (0 -> first, 1 -> second, ...).
     *
     * @return Dict of index -> element
     *
     *         <pre>{@code
    * vec("a", "b", "c").toDictIndexed();  // => dict(0,"a", 1,"b", 2,"c")
     * }</pre>
     */
    @NonNull
    default Dict<Integer, T> toDictIndexed() {
        return Dict.indexed(this);
    }
}