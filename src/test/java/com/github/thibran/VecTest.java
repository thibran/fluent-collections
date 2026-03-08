package com.github.thibran;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

@SuppressWarnings("null")
class VecTest {

    @Nested
    @DisplayName("1. Creation & Factories")
    class Creation {

        @Test
        void testOfEmpty() {
            Vec<String> vec = Vec.of();
            assertThat(vec).isEmpty();
            assertThat(vec.size()).isZero();
            assertThat(vec.isNonEmpty()).isFalse();
        }

        @Test
        void testOfVarargs() {
            Vec<String> vec = Vec.of("A", "B", "C");
            assertThat(vec).containsExactly("A", "B", "C");
            assertThat(vec).hasSize(3);
            assertThat(vec.isNonEmpty()).isTrue();
        }

        @Test
        void testOfNullVarargs() {
            // Vec.of((String[]) null) should return empty, not crash
            assertThat(Vec.of((String[]) null)).isEmpty();
        }

        @Test
        void testOfCollection() {
            List<String> list = List.of("X", "Y");
            assertThat(Vec.of(list)).containsExactly("X", "Y");
            assertThat(Vec.of(Collections.emptyList())).isEmpty();
            assertThat(Vec.of((List<String>) null)).isEmpty();
        }

        @Test
        void testOfIterable() {
            Iterable<String> iter = () -> List.of("a", "b", "c").iterator();
            assertThat(Vec.of(iter)).containsExactly("a", "b", "c");
            assertThat(Vec.of((Iterable<String>) null)).isEmpty();
            assertThat(Vec.of(Set.of("x"))).containsExactlyInAnyOrder("x");
        }

        @Test
        void testVecImplementsRandomAccess() {
            assertThat(Vec.of(1, 2, 3)).isInstanceOf(java.util.RandomAccess.class);
        }

        @Test
        void testOfStream() {
            assertThat(Vec.of(Stream.of(1, 2, 3))).containsExactly(1, 2, 3);
            assertThat(Vec.of(Stream.empty())).isEmpty();
        }

        @Test
        void testOfIntStream() {
            assertThat(Vec.of(IntStream.range(0, 3))).containsExactly(0, 1, 2);
            assertThat(Vec.of(IntStream.range(2, 5))).containsExactly(2, 3, 4);
            assertThat(Vec.of(IntStream.empty())).isEmpty();
        }

        @Test
        void testWithCapacity() {
            Vec<String> vec = Vec.withCapacity(10);
            assertThat(vec).isEmpty();
            vec.add("A");
            assertThat(vec).hasSize(1);

            assertThatThrownBy(() -> Vec.withCapacity(-1))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void testCollector() {
            Vec<String> vec = Stream.of("a", "b").collect(Vec.into());
            assertThat(vec).containsExactly("a", "b");
        }

        @Test
        void testOfIntoVec() {
            Vec<String> v = Vec.of("a", "b", "c");
            assertThat(Vec.of((IntoVec<String>) v)).containsExactly("a", "b", "c").isSameAs(v);

            Unique<String> u = Unique.of("x", "y");
            assertThat(Vec.of((IntoVec<String>) u)).containsExactly("x", "y");

            assertThat(Vec.of((IntoVec<String>) null)).isEmpty();

            IntoVec<Integer> custom = () -> Vec.of(1, 2, 3);
            assertThat(Vec.of(custom)).containsExactly(1, 2, 3);
        }

        @Test
        void testToVecToSeqToUnique() {
            Vec<Integer> v = Vec.of(1, 2, 3);
            assertThat(v.toVec()).isSameAs(v);
            assertThat(v.toSeq()).isSameAs(v);
            assertThat(v.toUnique()).containsExactly(1, 2, 3);
        }
    }

    @Nested
    @DisplayName("2. Primitive Array Overloads")
    class Primitives {

        @Test
        void testOfIntArray() {
            int[] nums = { 1, 2, 3 };
            assertThat(Vec.of(nums)).containsExactly(1, 2, 3);
            assertThat(Vec.of((int[]) null)).isEmpty();
        }

        @Test
        void testOfDoubleArray() {
            double[] nums = { 1.1, 2.2 };
            assertThat(Vec.of(nums)).containsExactly(1.1, 2.2);
            assertThat(Vec.of((double[]) null)).isEmpty();
        }

        @Test
        void testOfLongArray() {
            long[] nums = { 100L, 200L };
            assertThat(Vec.of(nums)).containsExactly(100L, 200L);
            assertThat(Vec.of((long[]) null)).isEmpty();
        }

        @Test
        void testOfBooleanArray() {
            boolean[] flags = { true, false };
            assertThat(Vec.of(flags)).containsExactly(true, false);
            assertThat(Vec.of((boolean[]) null)).isEmpty();
        }

        @Test
        void testOfByteArray() {
            byte[] nums = { 1, 2, 3 };
            assertThat(Vec.of(nums)).containsExactly((byte) 1, (byte) 2, (byte) 3);
            assertThat(Vec.of((byte[]) null)).isEmpty();
        }

        @Test
        void testOfShortArray() {
            short[] nums = { 10, 20, 30 };
            assertThat(Vec.of(nums)).containsExactly((short) 10, (short) 20, (short) 30);
            assertThat(Vec.of((short[]) null)).isEmpty();
        }

        @Test
        void testOfFloatArray() {
            float[] nums = { 1.1f, 2.2f };
            assertThat(Vec.of(nums)).containsExactly(1.1f, 2.2f);
            assertThat(Vec.of((float[]) null)).isEmpty();
        }

        @Test
        void testOfCharArray() {
            char[] chars = { 'a', 'b', 'c' };
            assertThat(Vec.of(chars)).containsExactly('a', 'b', 'c');
            assertThat(Vec.of((char[]) null)).isEmpty();
        }
    }

    @Nested
    @DisplayName("3. Mutable Operations")
    class Mutation {

        @Test
        void testAdd() {
            Vec<String> vec = Vec.of("A");
            vec.add("B"); // Single add
            assertThat(vec).containsExactly("A", "B");

            vec.add((String) null); // Null allowed in ArrayList
            assertThat(vec).containsExactly("A", "B", null);
        }

        @Test
        void testAddVarargs() {
            Vec<String> vec = Vec.of("A");
            vec.add("B", "C");
            assertThat(vec).containsExactly("A", "B", "C");

            vec.add((String[]) null); // Should do nothing
            assertThat(vec).containsExactly("A", "B", "C");
        }

        @Test
        void testAddAtIndex() {
            Vec<String> vec = Vec.of("A", "C");
            vec.add(1, "B");
            assertThat(vec).containsExactly("A", "B", "C");

            vec.add(0, "Start");
            assertThat(vec).containsExactly("Start", "A", "B", "C");

            assertThatThrownBy(() -> vec.add(100, "Fail"))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        void testAddAll() {
            Vec<String> vec = Vec.of("A");
            vec.addAll(List.of("B", "C"));
            assertThat(vec).containsExactly("A", "B", "C");

            vec.addAll(null); // Safe
            assertThat(vec).hasSize(3);
        }

        @Test
        void testSet() {
            Vec<String> vec = Vec.of("A", "B");
            vec.set(1, "C");
            assertThat(vec).containsExactly("A", "C");

            assertThatThrownBy(() -> vec.set(5, "Fail"))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        void testSwap() {
            Vec<String> vec = Vec.of("A", "B", "C");
            vec.swap(0, 2);
            assertThat(vec).containsExactly("C", "B", "A");

            assertThatThrownBy(() -> vec.swap(0, 5))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        void testRemoveObject() {
            Vec<String> vec = Vec.of("A", "B", "A");
            vec.remove("A"); // Removes first occurrence
            assertThat(vec).containsExactly("B", "A");

            vec.remove("Z"); // Not found, does nothing
            assertThat(vec).hasSize(2);
        }

        @Test
        void testRemoveAt() {
            Vec<String> vec = Vec.of("A", "B", "C");
            vec.removeAt(1);
            assertThat(vec).containsExactly("A", "C");

            assertThatThrownBy(() -> vec.removeAt(10))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        void testRemoveAllSingleElement() {
            Vec<String> vec = Vec.of("A", "B", "A", "C", "A");
            vec.removeAll("A");
            assertThat(vec).containsExactly("B", "C");
        }

        @Test
        void testRemoveAllCollection() {
            Vec<String> vec = Vec.of("A", "B", "C", "D");
            vec.removeAll(List.of("A", "C"));
            assertThat(vec).containsExactly("B", "D");

            vec.removeAll((Collection<String>) null); // Safe
            assertThat(vec).hasSize(2);
        }

        @Test
        void testRemoveAllVarargs() {
            Vec<String> vec = Vec.of("A", "B", "C", "D");
            vec.removeAll("A", "C");
            assertThat(vec).containsExactly("B", "D");

            vec.removeAll((String[]) null); // Safe
            assertThat(vec).hasSize(2);
        }

        @Test
        void testRemoveIf() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            vec.removeIf(i -> i % 2 == 0);
            assertThat(vec).containsExactly(1, 3);
        }

        @Test
        void testReplaceAll() {
            Vec<String> vec = Vec.of("a", "b");
            vec.replaceAll(String::toUpperCase);
            assertThat(vec).containsExactly("A", "B");
        }

        @Test
        void testClear() {
            Vec<Integer> vec = Vec.of(1, 2);
            vec.clear();
            assertThat(vec).isEmpty();
        }

        @Test
        void testSort() {
            Vec<Integer> vec = Vec.of(3, 1, 2);
            vec.sort(); // Natural
            assertThat(vec).containsExactly(1, 2, 3);

            vec.sort(Comparator.reverseOrder());
            assertThat(vec).containsExactly(3, 2, 1);

            vec.sort(null); // Should default to natural
            assertThat(vec).containsExactly(1, 2, 3);
        }

        @Test
        void testReverse() {
            Vec<Integer> vec = Vec.of(1, 2, 3);
            vec.reverse();
            assertThat(vec).containsExactly(3, 2, 1);
        }

        @Test
        void testReversedCopy() {
            Vec<Integer> vec = Vec.of(1, 2, 3);
            Vec<Integer> reversed = vec.copy().reverse();
            assertThat(reversed).containsExactly(3, 2, 1);
            assertThat(vec).containsExactly(1, 2, 3); // original unchanged
            assertThat(reversed).isNotSameAs(vec);

            assertThat(Vec.of(1).copy().reverse()).containsExactly(1);
            assertThat(Vec.<Integer>of().copy().reverse()).isEmpty();
        }

        @Test
        void testShuffle() {
            Vec<Integer> vec = Vec.range(0, 50);
            Vec<Integer> copy = vec.copy();
            vec.shuffle();

            assertThat(vec).containsExactlyInAnyOrderElementsOf(copy); // Content preserved
            assertThat(vec).isNotEqualTo(copy); // Order changed (statistically probable)
        }
    }

    @Nested
    @DisplayName("4. Functional Transformations")
    class Functional {

        @Test
        void testKeep() {
            Vec<Integer> withNulls = Vec.of(1, null, 2, null, 3);
            assertThat(withNulls.keep()).containsExactly(1, 2, 3);
            assertThat(withNulls).containsExactly(1, null, 2, null, 3); // Original unmodified

            Vec<String> strings = Vec.of("1", "x", "2");
            Vec<Integer> parsed = strings.keep(s -> {
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return null;
                }
            });
            assertThat(parsed).containsExactly(1, 2);
        }

        @Test
        void testMap() {
            Vec<String> vec = Vec.of("1", "2");
            assertThat(vec.map(Integer::parseInt)).containsExactly(1, 2);
        }

        @Test
        void testFlatMapIterable() {
            Vec<String> vec = Vec.of("Hi", "Yo");
            Vec<Character> chars = vec.flatMap(s -> {
                List<Character> l = new ArrayList<>();
                for (char c : s.toCharArray())
                    l.add(c);
                return l;
            });
            assertThat(chars).containsExactly('H', 'i', 'Y', 'o');
        }

        @Test
        void testFlatMapStream() {
            Vec<String> vec = Vec.of("A");
            assertThat(vec.flatMapStream(s -> Stream.of(s, s))).containsExactly("A", "A");
            // Test null safety
            assertThat(vec.flatMapStream(s -> null)).isEmpty();
        }

        @Test
        void testFlatten() {
            Vec<List<Integer>> nested = Vec.of(List.of(1, 2), List.of(3));
            assertThat(nested.flatten()).containsExactly(1, 2, 3);

            // Test non-iterable exception
            Vec<Integer> wrong = Vec.of(1);
            assertThatThrownBy(wrong::flatten).isInstanceOf(ClassCastException.class);
        }

        @Test
        void testDistinct() {
            Vec<Integer> vec = Vec.of(1, 2, 2, 3, 1);
            assertThat(vec.distinct()).containsExactly(1, 2, 3); // Order preserved
        }

        @Test
        void testDistinctBy() {
            Vec<String> vec = Vec.of("apple", "apricot", "banana");
            // Distinct by first char: keeps "apple" (first 'a'), drops "apricot", keeps
            // "banana"
            assertThat(vec.distinctBy(s -> s.charAt(0))).containsExactly("apple", "banana");
        }

        @Test
        void testGroupBy() {
            Vec<String> vec = Vec.of("ant", "bear", "apple");
            Map<Character, Vec<String>> groups = vec.groupBy(s -> s.charAt(0));

            assertThat(groups).hasSize(2);
            assertThat(groups.get('a')).containsExactly("ant", "apple");
            assertThat(groups.get('b')).containsExactly("bear");
        }

        @Test
        void testZip() {
            Vec<String> words = Vec.of("A", "B", "C");
            Vec<Integer> nums = Vec.of(1, 2); // shorter

            // Zip to String
            Vec<String> zipped = words.zip(nums, (w, n) -> w + n);
            assertThat(zipped).containsExactly("A1", "B2");
        }

        @Test
        void testPartition() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4, 5);
            Vec.Partition<Integer> part = vec.partition(i -> i % 2 == 0);

            assertThat(part.matched()).containsExactly(2, 4);
            assertThat(part.rejected()).containsExactly(1, 3, 5);
        }

        @Test
        void testParMap() {
            Vec<Integer> vec = Vec.range(0, 1_000);
            Vec<Integer> expected = vec.map(x -> x * 2);
            Vec<Integer> actual = vec.parMap(x -> x * 2);
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testParFilter() {
            Vec<Integer> vec = Vec.range(0, 1_000);
            Vec<Integer> expected = vec.filter(x -> x % 2 == 0);
            Vec<Integer> actual = vec.parFilter(x -> x % 2 == 0);
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testParFlatMap() {
            Vec<Integer> vec = Vec.of(1, 2, 3);
            Vec<Integer> expected = vec.flatMap(x -> Vec.of(x, x * 10));
            Vec<Integer> actual = vec.parFlatMap(x -> Vec.of(x, x * 10));
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testParKeepAndParFilterMap() {
            Vec<String> strings = Vec.of("1", "x", "2");
            Vec<Integer> expected = strings.keep(s -> {
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return null;
                }
            });
            Vec<Integer> parKeep = strings.parKeep(s -> {
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return null;
                }
            });

            assertThat(parKeep).isEqualTo(expected);
        }

        @Test
        void testRepeat() {
            assertThat(Vec.of("A").repeat(3)).containsExactly("A", "A", "A");
            assertThat(Vec.of("A").repeat(0)).isEmpty();

            assertThatThrownBy(() -> Vec.of("A").repeat(-1))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("5. Set Operations")
    class SetOps {

        @Test
        void testIntersection() {
            Vec<Integer> v1 = Vec.of(1, 2, 3);
            assertThat(v1.intersection(List.of(2, 3, 4))).containsExactly(2, 3);
            assertThat(v1.intersection(null)).isEmpty();
        }

        @Test
        void testDifference() {
            Vec<Integer> v1 = Vec.of(1, 2, 3);
            // In v1 but not in other
            assertThat(v1.difference(List.of(2, 3, 4))).containsExactly(1);
            assertThat(v1.difference(null)).containsExactly(1, 2, 3);
        }

        @Test
        void testDifferenceSymmetric() {
            Vec<Integer> v1 = Vec.of(1, 2, 3);
            List<Integer> v2 = List.of(2, 3, 4);
            // (1) + (4)
            assertThat(v1.differenceSymmetric(v2)).containsExactly(1, 4);
        }
    }

    @Nested
    @DisplayName("6. Slicing")
    class Slicing {

        @Test
        void testTakeN() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            assertThat(vec.take(2)).containsExactly(1, 2);
            assertThat(vec.take(0)).isEmpty();
            assertThat(vec.take(-5)).isEmpty();
            assertThat(vec.take(10)).containsExactly(1, 2, 3, 4); // Full copy
        }

        @Test
        void testTakePredicate() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            assertThat(vec.take(i -> i < 3)).containsExactly(1, 2);
            assertThat(vec.take(i -> i < 0)).isEmpty();
            assertThat(vec.take(i -> true)).containsExactly(1, 2, 3, 4);
        }

        @Test
        void testTakeLastN() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            assertThat(vec.takeLast(2)).containsExactly(3, 4);
            assertThat(vec.takeLast(0)).isEmpty();
            assertThat(vec.takeLast(10)).containsExactly(1, 2, 3, 4);
        }

        @Test
        void testTakeLastWhile() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            assertThat(vec.takeLast(i -> i > 2)).containsExactly(3, 4);
            // Test where predicate breaks immediately from end
            assertThat(vec.takeLast(i -> i < 3)).isEmpty(); // 4 is not < 3
        }

        @Test
        void testDropN() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            assertThat(vec.drop(1)).containsExactly(2, 3, 4);
            assertThat(vec.drop(10)).isEmpty();
            assertThat(vec.drop(0)).containsExactly(1, 2, 3, 4);
        }

        @Test
        void testDropPredicate() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            // Drop starts from head
            assertThat(vec.drop(i -> i < 3)).containsExactly(3, 4);
            assertThat(vec.drop(i -> false)).containsExactly(1, 2, 3, 4);
        }

        @Test
        void testDropLastN() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            assertThat(vec.dropLast(1)).containsExactly(1, 2, 3);
            assertThat(vec.dropLast(10)).isEmpty();
        }

        @Test
        void testDropLastWhile() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4);
            // Drop starts from tail
            assertThat(vec.dropLast(i -> i > 2)).containsExactly(1, 2);
        }

        @Test
        void testSlice() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4, 5);
            assertThat(vec.slice(1, 4)).containsExactly(2, 3, 4);
            assertThat(vec.slice(0, 5)).containsExactly(1, 2, 3, 4, 5);
            assertThat(vec.slice(0, 0)).isEmpty();
            assertThat(vec.slice(2, 3)).containsExactly(3);
            assertThatThrownBy(() -> vec.slice(-1, 2)).isInstanceOf(IndexOutOfBoundsException.class);
            assertThatThrownBy(() -> vec.slice(1, 10)).isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        void testChunk() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4, 5);
            Vec<Vec<Integer>> chunks = vec.chunk(2);

            assertThat(chunks).hasSize(3);
            assertThat(chunks.get(0)).containsExactly(1, 2);
            assertThat(chunks.get(1)).containsExactly(3, 4);
            assertThat(chunks.get(2)).containsExactly(5);

            assertThatThrownBy(() -> vec.chunk(0))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void testWindowed() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 4, 5);
            // Size 3, Step 1
            assertThat(vec.windowed(3, 1)).containsExactly(
                    Vec.of(1, 2, 3),
                    Vec.of(2, 3, 4),
                    Vec.of(3, 4, 5));
            // Too big
            assertThat(vec.windowed(10, 1)).isEmpty();

            assertThatThrownBy(() -> vec.windowed(2, 0))
                    .isInstanceOf(IllegalArgumentException.class);

            // Step > 1: sliding window with step 2
            assertThat(vec.windowed(2, 2)).containsExactly(
                    Vec.of(1, 2),
                    Vec.of(3, 4));
            assertThat(Vec.of(1, 2, 3).windowed(2, 2)).containsExactly(Vec.of(1, 2));
        }
    }

    @Nested
    @DisplayName("7. Accessors & Search")
    class Search {

        @Test
        void testAccessors() {
            Vec<String> vec = Vec.of("A", "B");
            assertThat(vec.get(0)).isEqualTo("A");
            assertThat(vec.getMaybe(0)).contains("A");
            assertThat(vec.getMaybe(99)).isEmpty();

            assertThatThrownBy(() -> vec.get(2)).isInstanceOf(IndexOutOfBoundsException.class);
            assertThatThrownBy(() -> vec.get(-1)).isInstanceOf(IndexOutOfBoundsException.class);
            assertThatThrownBy(() -> Vec.of().get(0)).isInstanceOf(IndexOutOfBoundsException.class);

            assertThat(vec.first()).isEqualTo("A");
            assertThat(vec.firstMaybe()).contains("A");

            assertThat(vec.last()).isEqualTo("B");
            assertThat(vec.lastMaybe()).contains("B");

            assertThatThrownBy(() -> Vec.of().first()).isInstanceOf(NoSuchElementException.class);
            assertThatThrownBy(() -> Vec.of().last()).isInstanceOf(NoSuchElementException.class);

            assertThat(Vec.of().firstMaybe()).isEmpty();
            assertThat(Vec.of().lastMaybe()).isEmpty();
        }

        @Test
        void testGetOr() {
            Vec<String> vec = Vec.of("A");

            // Valid index
            assertThat(vec.getOr(0, "Default")).isEqualTo("A");
            // Invalid indices
            assertThat(vec.getOr(1, "Default")).isEqualTo("Default");
            assertThat(vec.getOr(-1, "Default")).isEqualTo("Default");
        }

        @Test
        void testGetWithMessage() {
            Vec<String> vec = Vec.of("A", "B");
            assertThat(vec.get(0, "bad")).isEqualTo("A");
            assertThat(vec.get(1, "bad")).isEqualTo("B");
            assertThatThrownBy(() -> vec.get(2, "Index 2 out of bounds"))
                    .isInstanceOf(NoSuchElementException.class)
                    .hasMessage("Index 2 out of bounds");
            assertThatThrownBy(() -> vec.get(-1, "Negative index"))
                    .isInstanceOf(NoSuchElementException.class)
                    .hasMessage("Negative index");
        }

        @Test
        void testIndexOf() {
            Vec<String> vec = Vec.of("A", "B", "A");
            assertThat(vec.indexOf("A")).isEqualTo(0);
            assertThat(vec.lastIndexOf("A")).isEqualTo(2);
            assertThat(vec.indexOf("Z")).isEqualTo(-1);
        }

        @Test
        void testFind() {
            Vec<Integer> vec = Vec.of(1, 2, 3);
            assertThat(vec.find(i -> i % 2 == 0)).contains(2);
            assertThat(vec.find(i -> i > 5)).isEmpty();
        }

        @Test
        void testIndexOfPredicate() {
            Vec<String> vec = Vec.of("a", "b", "c");
            assertThat(vec.indexOf(s -> s.equals("b"))).isEqualTo(1);
            assertThat(vec.indexOf(s -> s.equals("z"))).isEqualTo(-1);
        }

        @Test
        void testPredicates() {
            Vec<Integer> vec = Vec.of(1, 2, 3);
            assertThat(vec.any(i -> i == 2)).isTrue();
            assertThat(vec.all(i -> i > 0)).isTrue();
            assertThat(vec.none(i -> i < 0)).isTrue();
        }

        @Test
        void testContains() {
            Vec<String> vec = Vec.of("A", "B");
            assertThat(vec.contains("A")).isTrue();
            assertThat(vec.contains("Z")).isFalse();
            assertThat(vec.contains(null)).isFalse(); // Assuming no nulls added

            vec.add((String) null);
            assertThat(vec.contains(null)).isTrue();
        }

        @Test
        void testContainsAllAny() {
            Vec<String> vec = Vec.of("A", "B");
            assertThat(vec.containsAll(List.of("A", "B"))).isTrue();
            assertThat(vec.containsAll("A", "Z")).isFalse();

            assertThat(vec.containsAny("Z", "A")).isTrue();
            assertThat(vec.containsAny("X", "Y")).isFalse();

            assertThat(vec.containsAny(List.of("Z", "A"))).isTrue();
            assertThat(vec.containsAny(List.of("X", "Y"))).isFalse();
            assertThat(vec.containsAny(Collections.emptyList())).isFalse();
            assertThat(vec.containsAny((Iterable<String>) null)).isFalse();

            assertThat(vec.containsAll((Iterable<String>) null)).isFalse();
        }

        @Test
        void testContainsAllAnyWithIterable() {
            Vec<String> vec = Vec.of("a", "b", "c");
            Iterable<String> iterable = () -> List.of("a", "b").iterator();
            assertThat(vec.containsAll(iterable)).isTrue();
            assertThat(vec.containsAny(iterable)).isTrue();
            Iterable<String> iterableNone = () -> List.of("x", "y").iterator();
            assertThat(vec.containsAll(iterableNone)).isFalse();
            assertThat(vec.containsAny(iterableNone)).isFalse();
        }

        @Test
        void testCountPredicate() {
            Vec<Integer> vec = Vec.of(1, 2, 3, 2);
            assertThat(vec.count(i -> i == 2)).isEqualTo(2);
            assertThat(vec.count(i -> i > 5)).isEqualTo(0);
        }

        @Test
        void testSample() {
            Vec<Integer> vec = Vec.range(0, 100);
            assertThat(vec.sample()).isPresent();
            assertThat(Vec.of().sample()).isEmpty();

            assertThat(vec.sample(5)).hasSize(5);
            assertThat(Vec.of().sample(5)).isEmpty();

            assertThatThrownBy(() -> vec.sample(-1)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("8. Aggregation & Strings")
    class Aggregation {

        @Test
        void testMinMax() {
            Vec<Integer> vec = Vec.of(3, 1, 5);
            assertThat(vec.min(Comparator.naturalOrder())).contains(1);
            assertThat(vec.max(Comparator.naturalOrder())).contains(5);

            assertThat(Vec.<Integer>of().min(Comparator.naturalOrder())).isEmpty();
        }

        @Test
        void testReduce() {
            assertThat(Vec.of(1, 2, 3).reduce(Integer::sum)).contains(6);
            assertThat(Vec.<Integer>of().reduce(Integer::sum)).isEmpty();
        }

        @Test
        void testFold() {
            // 10 + 1 + 2 + 3
            assertThat(Vec.of(1, 2, 3).fold(10, Integer::sum)).isEqualTo(16);
        }

        @Test
        void testFrequency() {
            Vec<String> vec = Vec.of("A", "B", "A", "C");
            Map<String, Long> counts = vec.frequency();

            assertThat(counts).hasSize(3);
            assertThat(counts.get("A")).isEqualTo(2L);
            assertThat(counts.get("B")).isEqualTo(1L);
        }

        @Test
        void testFrequencyBy() {
            Vec<String> vec = Vec.of("ant", "apple", "bear");
            // Count by first char
            Map<Character, Long> counts = vec.frequencyBy(s -> s.charAt(0));

            assertThat(counts.get('a')).isEqualTo(2L);
            assertThat(counts.get('b')).isEqualTo(1L);
        }

        @Test
        void testJoin() {
            Vec<Integer> vec = Vec.of(1, 2);
            assertThat(vec.join(", ")).isEqualTo("1, 2");
            assertThat(vec.join(" ", "<", ">")).isEqualTo("<1 2>");
        }
    }

    @Nested
    @DisplayName("9. Utilities & Interop")
    class Utilities {

        @Test
        void testRange() {
            assertThat(Vec.range(0, 3)).containsExactly(0, 1, 2);
            assertThat(Vec.range(3, 0)).isEmpty();
            assertThat(Vec.range(0, 4, 2)).containsExactly(0, 2);
        }

        @Test
        void testRangeEdgeCases() {
            assertThatThrownBy(() -> Vec.range(0, 10, 0))
                    .isInstanceOf(IllegalArgumentException.class);

            // The Critical Bug Fix Check
            assertThatThrownBy(() -> Vec.range(0, 10, Integer.MIN_VALUE))
                    .isInstanceOf(IllegalArgumentException.class);

            // Direction must match step sign: otherwise empty
            assertThat(Vec.range(0, 10, -1)).isEmpty();
            assertThat(Vec.range(10, 0, 1)).isEmpty();

            // Valid descending ranges with negative step
            assertThat(Vec.range(5, 0, -1)).containsExactly(5, 4, 3, 2, 1);
            assertThat(Vec.range(5, -1, -2)).containsExactly(5, 3, 1);
        }

        @Test
        void testCopy() {
            Vec<String> v1 = Vec.of("A");
            Vec<String> v2 = v1.copy();
            assertThat(v1).isNotSameAs(v2).isEqualTo(v2);
            v2.add("B");
            assertThat(v1).hasSize(1); // Independent
        }

        @Test
        void testImmutable() {
            Vec<String> vec = Vec.of("A");
            List<String> imm = vec.immutable();
            assertThat(imm).containsExactly("A");
            assertThatThrownBy(() -> imm.add("B")).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void testExports() {
            Vec<String> vec = Vec.of("A");
            assertThat(vec.toList()).isInstanceOf(ArrayList.class).containsExactly("A");
            assertThat(vec.toSet()).isInstanceOf(LinkedHashSet.class).containsExactly("A");
            assertThat(vec.toUnique()).isInstanceOf(Unique.class).containsExactly("A");
            assertThat(vec.toVec()).isSameAs(vec);

            assertThat(vec.toArray(String[]::new)).containsExactly("A");
        }

        @Test
        void testIterators() {
            Vec<String> vec = Vec.of("A");
            List<String> sink = new ArrayList<>();

            // forEach
            vec.forEach(sink::add);
            assertThat(sink).containsExactly("A");
            sink.clear();

            // Consumer overload (chaining)
            vec.each(v -> sink.add(v)).add("B");
            assertThat(sink).containsExactly("A");
            assertThat(vec).containsExactly("A", "B");

            // ObjIntConsumer overload
            AtomicInteger indexSum = new AtomicInteger(0);
            vec.each((item, idx) -> indexSum.addAndGet(idx));
            assertThat(indexSum.get()).isEqualTo(1); // 0 + 1
        }

        @Test
        void testToDict() {
            Vec<String> vec = Vec.of("a", "bb", "ccc");

            // 1. Key Mapper only
            Dict<Integer, String> d1 = vec.toDict(String::length);
            assertThat(d1.get(1)).isEqualTo("a");
            assertThat(d1.get(3)).isEqualTo("ccc");

            // 2. Key and Value Mapper
            Dict<String, Integer> d2 = vec.toDict(s -> s, String::length);
            assertThat(d2.get("bb")).isEqualTo(2);
        }

        @Test
        void testToDictCollision() {
            // Last one wins
            Vec<String> vec = Vec.of("a", "b");
            Dict<Integer, String> d = vec.toDict(String::length);

            assertThat(d.size()).isEqualTo(1);
            assertThat(d.get(1)).isEqualTo("b");
        }

        @Test
        void testToDictIndexed() {
            Vec<String> vec = Vec.of("A", "B");
            Dict<Integer, String> d = vec.toDictIndexed();

            assertThat(d.size()).isEqualTo(2);
            assertThat(d.get(0)).isEqualTo("A");
            assertThat(d.get(1)).isEqualTo("B");
        }

        @Test
        void testEquals() {
            Vec<String> v1 = Vec.of("A");
            Vec<String> v2 = Vec.of("A");
            assertThat(v1).isEqualTo(v2);
            assertThat(v1).isNotEqualTo(List.of("A"));
            assertThat(v1).isNotEqualTo(null);
        }

        @Test
        void testHashCode() {
            Vec<String> v1 = Vec.of("A", "B");
            Vec<String> v2 = Vec.of("A", "B");
            assertThat(v1.hashCode()).isEqualTo(v2.hashCode());
            assertThat(Vec.of().hashCode()).isEqualTo(Vec.of().hashCode());
        }

        @Test
        void testToString() {
            assertThat(Vec.of(1, 2, 3).toString()).contains("1").contains("2").contains("3");
            assertThat(Vec.of().toString()).contains("[]");
        }
    }
}