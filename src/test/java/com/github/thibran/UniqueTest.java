package com.github.thibran;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

@SuppressWarnings("null")
class UniqueTest {

    @Nested
    @DisplayName("1. Creation & Factories")
    class Creation {

        @Test
        void testOfEmpty() {
            Unique<String> u = Unique.of();
            assertThat(u).isEmpty();
            assertThat(u.size()).isZero();
            assertThat(u.isNonEmpty()).isFalse();
        }

        @Test
        void testOfVarargs() {
            Unique<String> u = Unique.of("A", "B", "A", "C");
            assertThat(u).containsExactly("A", "B", "C"); // Deduped, order preserved
            assertThat(u).hasSize(3);
            assertThat(u.isNonEmpty()).isTrue();
        }

        @Test
        void testOfNullVarargs() {
            // Unique.of((String[]) null) should return empty
            assertThat(Unique.of((String[]) null)).isEmpty();
        }

        @Test
        void testOfCollection() {
            List<String> list = List.of("X", "Y", "X");
            assertThat(Unique.of(list)).containsExactly("X", "Y");
            assertThat(Unique.of(Collections.emptyList())).isEmpty();
            assertThat(Unique.of((List<String>) null)).isEmpty();
        }

        @Test
        void testOfIterable() {
            Iterable<String> iter = () -> List.of("a", "b", "a", "c").iterator();
            assertThat(Unique.of(iter)).containsExactly("a", "b", "c");
            assertThat(Unique.of((Iterable<String>) null)).isEmpty();
        }

        @Test
        void testOfStream() {
            assertThat(Unique.of(Stream.of(1, 2, 1, 3))).containsExactly(1, 2, 3);
            assertThat(Unique.of(Stream.empty())).isEmpty();
        }

        @Test
        void testWithCapacity() {
            Unique<String> u = Unique.withCapacity(10);
            assertThat(u).isEmpty();
            u.add("A");
            assertThat(u).hasSize(1);

            assertThatThrownBy(() -> Unique.withCapacity(-1))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void testCollector() {
            Unique<String> u = Stream.of("a", "b", "a").collect(Unique.into());
            assertThat(u).containsExactly("a", "b");
        }

        @Test
        void testOfIntoUnique() {
            Unique<String> u = Unique.of("a", "b", "a");
            assertThat(Unique.of((IntoUnique<String>) u)).containsExactly("a", "b").isSameAs(u);

            Vec<String> v = Vec.of("x", "y", "x");
            assertThat(Unique.of((IntoUnique<String>) v)).containsExactly("x", "y");

            assertThat(Unique.of((IntoUnique<String>) null)).isEmpty();

            IntoUnique<Integer> custom = () -> Unique.of(10, 20);
            assertThat(Unique.of(custom)).containsExactly(10, 20);
        }

        @Test
        void testToUniqueToSeqToVec() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            assertThat(u.toUnique()).isSameAs(u);
            assertThat(u.toSeq()).isSameAs(u);
            assertThat(u.toVec()).containsExactly(1, 2, 3);
        }

        @Test
        void testCustomImplementsBothIntoVecAndIntoUnique() {
            class Both implements IntoVec<String>, IntoUnique<String> {
                @Override
                public Vec<String> toVec() {
                    return Vec.of("a", "b");
                }

                @Override
                public Unique<String> toUnique() {
                    return Unique.of("a", "b");
                }
            }
            Both both = new Both();
            assertThat(Vec.of(both)).containsExactly("a", "b");
            assertThat(Unique.of(both)).containsExactly("a", "b");
        }
    }

    @Nested
    @DisplayName("2. Primitive Array Overloads")
    class Primitives {

        @Test
        void testOfIntArray() {
            int[] nums = { 1, 2, 3, 2 };
            assertThat(Unique.of(nums)).containsExactly(1, 2, 3);
            assertThat(Unique.of((int[]) null)).isEmpty();
        }

        @Test
        void testOfDoubleArray() {
            double[] nums = { 1.1, 2.2, 1.1 };
            assertThat(Unique.of(nums)).containsExactly(1.1, 2.2);
            assertThat(Unique.of((double[]) null)).isEmpty();
        }

        @Test
        void testOfLongArray() {
            long[] nums = { 100L, 200L, 100L };
            assertThat(Unique.of(nums)).containsExactly(100L, 200L);
            assertThat(Unique.of((long[]) null)).isEmpty();
        }

        @Test
        void testOfBooleanArray() {
            boolean[] flags = { true, false, true };
            assertThat(Unique.of(flags)).containsExactly(true, false);
            assertThat(Unique.of((boolean[]) null)).isEmpty();
        }

        @Test
        void testOfByteArray() {
            byte[] nums = { 1, 2, 3, 2 };
            assertThat(Unique.of(nums)).containsExactly((byte) 1, (byte) 2, (byte) 3);
            assertThat(Unique.of((byte[]) null)).isEmpty();
        }

        @Test
        void testOfShortArray() {
            short[] nums = { 10, 20, 10 };
            assertThat(Unique.of(nums)).containsExactly((short) 10, (short) 20);
            assertThat(Unique.of((short[]) null)).isEmpty();
        }

        @Test
        void testOfFloatArray() {
            float[] nums = { 1.1f, 2.2f, 1.1f };
            assertThat(Unique.of(nums)).containsExactly(1.1f, 2.2f);
            assertThat(Unique.of((float[]) null)).isEmpty();
        }

        @Test
        void testOfCharArray() {
            char[] chars = { 'a', 'b', 'a' };
            assertThat(Unique.of(chars)).containsExactly('a', 'b');
            assertThat(Unique.of((char[]) null)).isEmpty();
        }
    }

    @Nested
    @DisplayName("3. Mutable Operations")
    class Mutation {

        @Test
        void testAdd() {
            Unique<String> u = Unique.of("A");
            u.add("B");
            u.add("A"); // Duplicate, ignored
            assertThat(u).containsExactly("A", "B");

            u.add((String) null); // Null allowed in LinkedHashSet
            assertThat(u).containsExactly("A", "B", null);
        }

        @Test
        void testAddVarargs() {
            Unique<String> u = Unique.of("A");
            u.add("B", "A", "C");
            assertThat(u).containsExactly("A", "B", "C");

            u.add((String[]) null); // Safe
            assertThat(u).hasSize(3);
        }

        @Test
        void testAddAll() {
            Unique<String> u = Unique.of("A");
            u.addAll(List.of("B", "A", "C"));
            assertThat(u).containsExactly("A", "B", "C");

            u.addAll(null); // Safe
            assertThat(u).hasSize(3);
        }

        @Test
        void testRemove() {
            Unique<String> u = Unique.of("A", "B");
            u.remove("A");
            assertThat(u).containsExactly("B");
            u.remove("Z"); // Not found, does nothing
            assertThat(u).hasSize(1);
        }

        @Test
        void testRemoveAllCollection() {
            Unique<String> u = Unique.of("A", "B", "C");
            u.removeAll(List.of("A", "C", "Z"));
            assertThat(u).containsExactly("B");

            u.removeAll((Collection<String>) null);
            assertThat(u).hasSize(1);
        }

        @Test
        void testRemoveAllVarargs() {
            Unique<String> u = Unique.of("A", "B", "C");
            u.removeAll("A", "C");
            assertThat(u).containsExactly("B");

            u.removeAll((String[]) null);
            assertThat(u).hasSize(1);
        }

        @Test
        void testRemoveIf() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            u.removeIf(i -> i % 2 == 0);
            assertThat(u).containsExactly(1, 3);
        }

        @Test
        void testToggle() {
            Unique<String> u = Unique.of("A", "B");

            u.toggle("B"); // Present -> Remove
            assertThat(u).containsExactly("A");

            u.toggle("C"); // Absent -> Add
            assertThat(u).containsExactly("A", "C");
        }

        @Test
        void testClear() {
            Unique<Integer> u = Unique.of(1, 2);
            u.clear();
            assertThat(u).isEmpty();
        }

        @Test
        void testSort() {
            Unique<Integer> u = Unique.of(3, 1, 2);
            u.sort(); // Natural
            assertThat(u).containsExactly(1, 2, 3);

            u.sort(Comparator.reverseOrder());
            assertThat(u).containsExactly(3, 2, 1);

            u.sort(null); // Default natural
            assertThat(u).containsExactly(1, 2, 3);
        }

        @Test
        void testReverseInPlace() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            u.reverse();
            assertThat(u).containsExactly(3, 2, 1);
        }

        @Test
        void testReversedCopy() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            Unique<Integer> rev = u.copy().reverse();
            assertThat(rev).containsExactly(3, 2, 1);
            assertThat(u).containsExactly(1, 2, 3);
            assertThat(rev).isNotSameAs(u);

            assertThat(Unique.of(1).copy().reverse()).containsExactly(1);
            assertThat(Unique.<Integer>of().copy().reverse()).isEmpty();
        }
    }

    @Nested
    @DisplayName("4. Functional Transformations")
    class Functional {

        @Test
        void testKeep() {
            Unique<Integer> withNulls = Unique.of(1, null, 2, null, 3);
            assertThat(withNulls.keep()).containsExactly(1, 2, 3);
            // Unique removes duplicate elements (including duplicate null), original still
            // contains all distinct values
            assertThat(withNulls).hasSize(4);

            Unique<String> strings = Unique.of("1", "x", "2");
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
            // "A" and "b" both map to length 1 -> Deduplicated to just 1
            Unique<String> u = Unique.of("A", "b", "CC");
            Unique<Integer> lengths = u.map(String::length);

            assertThat(lengths).containsExactly(1, 2);
        }

        @Test
        void testFlatMap() {
            Unique<String> u = Unique.of("Hi", "Yo");
            Unique<Character> chars = u.flatMap(s -> {
                List<Character> l = new ArrayList<>();
                for (char c : s.toCharArray())
                    l.add(c);
                return l;
            });
            // 'Hi' -> H, i. 'Yo' -> Y, o. No duplicates here anyway.
            assertThat(chars).containsExactly('H', 'i', 'Y', 'o');
        }

        @Test
        void testFlatMapStream() {
            Unique<String> u = Unique.of("A");
            // Unique deduplicates: Stream.of(s, s) yields two "A"s -> one "A" in result
            assertThat(u.flatMapStream(s -> Stream.of(s, s))).containsExactly("A");
            Unique<Integer> u2 = Unique.of(1, 2);
            assertThat(u2.flatMapStream(x -> Stream.of(x, x * 10))).containsExactly(1, 10, 2, 20);
            assertThat(Unique.of(1, 2).flatMapStream(x -> null)).isEmpty();
        }

        @Test
        void testFlatten() {
            Unique<List<Integer>> nested = Unique.of(List.of(1, 2), List.of(2, 3));
            // 1, 2, 2, 3 -> Deduped to 1, 2, 3
            assertThat(nested.flatten()).containsExactly(1, 2, 3);

            Unique<Integer> wrong = Unique.of(1);
            assertThatThrownBy(wrong::flatten).isInstanceOf(ClassCastException.class);
        }

        @Test
        void testGroupBy() {
            Unique<String> u = Unique.of("ant", "bear", "apple");
            Map<Character, Vec<String>> groups = u.groupBy(s -> s.charAt(0));

            assertThat(groups.get('a')).containsExactly("ant", "apple");
            assertThat(groups.get('b')).containsExactly("bear");
        }

        @Test
        void testPartition() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4, 5);
            Unique.Partition<Integer> part = u.partition(i -> i % 2 == 0);

            assertThat(part.matched()).containsExactly(2, 4);
            assertThat(part.rejected()).containsExactly(1, 3, 5);
        }

        @Test
        void testParFilter() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4, 5);
            Unique<Integer> expected = u.filter(i -> i % 2 == 0);
            Unique<Integer> actual = u.parFilter(i -> i % 2 == 0);
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testParMap() {
            Unique<String> u = Unique.of("A", "b", "CC");
            Vec<Integer> expected = u.toVec().map(String::length);
            Vec<Integer> actual = u.parMap(String::length);
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testParFlatMap() {
            Unique<String> u = Unique.of("Hi", "Yo");
            Vec<Character> expected = u.toVec().flatMap(s -> {
                List<Character> l = new ArrayList<>();
                for (char c : s.toCharArray())
                    l.add(c);
                return l;
            });
            Vec<Character> actual = u.parFlatMap(s -> {
                List<Character> l = new ArrayList<>();
                for (char c : s.toCharArray())
                    l.add(c);
                return l;
            });
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testParKeepAndParFilterMap() {
            Unique<String> u = Unique.of("1", "x", "2");
            Vec<Integer> expected = u.keep(s -> {
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return null;
                }
            });
            Vec<Integer> parKeep = u.parKeep(s -> {
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return null;
                }
            });

            assertThat(parKeep).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("5. Set Theory (Null Safe)")
    class SetTheory {

        @Test
        void testUnion() {
            Unique<Integer> u = Unique.of(1, 2);
            assertThat(u.union(null)).containsExactly(1, 2);
            assertThat(u.union(List.of(2, 3))).containsExactly(1, 2, 3);
        }

        @Test
        void testIntersection() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            assertThat(u.intersection(null)).isEmpty();
            assertThat(u.intersection(List.of(2, 3, 4))).containsExactly(2, 3);
        }

        @Test
        void testDifference() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            // A - B
            assertThat(u.difference(null)).containsExactly(1, 2, 3);
            assertThat(u.difference(List.of(2, 3, 4))).containsExactly(1);
        }

        @Test
        void testDifferenceSymmetric() {
            Unique<Integer> u = Unique.of(1, 2);
            // (1, 2) Delta (2, 3) -> 1 (in A), 3 (in B)
            assertThat(u.differenceSymmetric(List.of(2, 3))).containsExactly(1, 3);

            assertThat(u.differenceSymmetric(null)).containsExactly(1, 2);
        }

        @Test
        void testChecks() {
            Unique<Integer> u = Unique.of(1, 2);

            assertThat(u.isSubsetOf(List.of(1, 2, 3))).isTrue();
            assertThat(u.isSubsetOf(null)).isFalse();

            assertThat(u.isSupersetOf(List.of(1))).isTrue();
            assertThat(u.isSupersetOf(null)).isTrue(); // Superset of empty is true

            assertThat(u.isDisjoint(List.of(3, 4))).isTrue();
            assertThat(u.isDisjoint(List.of(2, 3))).isFalse();
            assertThat(u.isDisjoint(List.of(1))).isFalse();
            assertThat(u.isDisjoint(null)).isTrue();
        }

        @Test
        void testFrequencyBy() {
            Unique<String> u = Unique.of("ant", "apple", "bear");
            // Set has unique items, but classifiers can group them
            Map<Character, Long> freq = u.frequencyBy(s -> s.charAt(0));

            assertThat(freq.get('a')).isEqualTo(2L);
            assertThat(freq.get('b')).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("6. Slicing (Order Based)")
    class Slicing {

        @Test
        void testTakeN() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.take(2)).containsExactly(1, 2);
            assertThat(u.take(0)).isEmpty();
            assertThat(u.take(10)).containsExactly(1, 2, 3, 4);
        }

        @Test
        void testTakePredicate() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.take(i -> i < 3)).containsExactly(1, 2);
            assertThat(u.take(i -> i < 0)).isEmpty();
        }

        @Test
        void testTakeLastN() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.takeLast(2)).containsExactly(3, 4);
            assertThat(u.takeLast(10)).containsExactly(1, 2, 3, 4);
        }

        @Test
        void testTakeLastWhile() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.takeLast(i -> i > 2)).containsExactly(3, 4);
            // Test boundary: predicate fails immediately from end
            assertThat(u.takeLast(i -> i < 3)).isEmpty();
        }

        @Test
        void testDropN() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.drop(1)).containsExactly(2, 3, 4);
            assertThat(u.drop(10)).isEmpty();
        }

        @Test
        void testDropPredicate() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.drop(i -> i < 3)).containsExactly(3, 4);
        }

        @Test
        void testDropLastN() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.dropLast(1)).containsExactly(1, 2, 3);
            assertThat(u.dropLast(10)).isEmpty();
        }

        @Test
        void testDropLastWhile() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4);
            assertThat(u.dropLast(i -> i > 2)).containsExactly(1, 2);
        }

        @Test
        void testSlice() {
            Unique<Integer> u = Unique.of(1, 2, 3, 4, 5);
            assertThat(u.slice(1, 4)).containsExactly(2, 3, 4);
            assertThat(u.slice(0, 5)).containsExactly(1, 2, 3, 4, 5);
            assertThat(u.slice(0, 0)).isEmpty();
            assertThat(u.slice(2, 3)).containsExactly(3);
            assertThatThrownBy(() -> u.slice(-1, 2)).isInstanceOf(IndexOutOfBoundsException.class);
            assertThatThrownBy(() -> u.slice(1, 10)).isInstanceOf(IndexOutOfBoundsException.class);
        }
    }

    @Nested
    @DisplayName("7. Accessors & Search")
    class Accessors {
        @Test
        void testAccessors() {
            Unique<String> u = Unique.of("A", "B");
            assertThat(u.first()).isEqualTo("A");
            assertThat(u.firstMaybe()).contains("A");

            assertThat(u.last()).isEqualTo("B");
            assertThat(u.lastMaybe()).contains("B");

            assertThatThrownBy(() -> Unique.of().first()).isInstanceOf(NoSuchElementException.class);
            assertThatThrownBy(() -> Unique.of().last()).isInstanceOf(NoSuchElementException.class);
            assertThat(Unique.of().lastMaybe()).isEmpty();
        }

        @Test
        void testIndexOf() {
            Unique<String> u = Unique.of("A", "B");
            assertThat(u.indexOf("A")).isEqualTo(0);
            assertThat(u.indexOf("B")).isEqualTo(1);
            assertThat(u.indexOf("Z")).isEqualTo(-1);
            // lastIndexOf is identical in Set
            assertThat(u.lastIndexOf("A")).isEqualTo(0);
        }

        @Test
        void testFind() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            assertThat(u.find(i -> i > 1)).contains(2);
            assertThat(u.find(i -> i > 5)).isEmpty();
        }

        @Test
        void testIndexOfPredicate() {
            Unique<String> u = Unique.of("a", "b");
            assertThat(u.indexOf(s -> s.equals("b"))).isEqualTo(1);
            assertThat(u.indexOf(s -> s.equals("z"))).isEqualTo(-1);
        }

        @Test
        void testPredicates() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            assertThat(u.any(i -> i == 2)).isTrue();
            assertThat(u.all(i -> i > 0)).isTrue();
            assertThat(u.none(i -> i < 0)).isTrue();
            assertThat(u.count(i -> i > 1)).isEqualTo(2);
        }

        @Test
        void testContains() {
            Unique<String> u = Unique.of("A", "B");
            assertThat(u.contains("A")).isTrue();
            assertThat(u.contains(null)).isFalse();

            u.add((String) null);
            assertThat(u.contains(null)).isTrue();
        }

        @Test
        void testContainsAllAny() {
            Unique<String> u = Unique.of("A", "B");
            assertThat(u.containsAll(List.of("A", "B"))).isTrue();
            assertThat(u.containsAll(List.of("A", "Z"))).isFalse();
            assertThat(u.containsAll((Iterable<String>) null)).isFalse();

            assertThat(u.containsAny(List.of("Z", "A"))).isTrue();
            assertThat(u.containsAny(List.of("X", "Y"))).isFalse();
            assertThat(u.containsAny(Collections.emptyList())).isFalse();
            assertThat(u.containsAny((Iterable<String>) null)).isFalse();
        }

        @Test
        void testUnionWithIterable() {
            Unique<Integer> u = Unique.of(1, 2);
            Iterable<Integer> iterable = () -> List.of(2, 3).iterator();
            assertThat(u.union(iterable)).containsExactlyInAnyOrder(1, 2, 3);
        }

        @Test
        void testSample() {
            Unique<Integer> u = Unique.of(1, 2, 3);
            assertThat(u.sample()).isPresent();
            assertThat(Unique.of().sample()).isEmpty();

            // Sample N
            assertThat(u.sample(2)).hasSize(2).allMatch(u::contains);
            assertThat(u.sample(0)).isEmpty();
            assertThatThrownBy(() -> u.sample(-1)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("8. Aggregation & Strings")
    class Aggregation {
        @Test
        void testReduce() {
            assertThat(Unique.of(1, 2, 3).reduce(Integer::sum)).contains(6);
        }

        @Test
        void testFold() {
            assertThat(Unique.of("a", "b").fold(0, (len, s) -> len + s.length())).isEqualTo(2);
        }

        @Test
        void testJoin() {
            assertThat(Unique.of(1, 2).join(", ")).isEqualTo("1, 2");
            assertThat(Unique.of(1, 2).join(" ", "[", "]")).isEqualTo("[1 2]");
        }
    }

    @Nested
    @DisplayName("9. Utilities & Interop")
    class Utilities {
        @Test
        void testCopy() {
            Unique<String> u1 = Unique.of("A");
            Unique<String> u2 = u1.copy();
            assertThat(u1).isEqualTo(u2).isNotSameAs(u2);

            u2.add("B");
            assertThat(u1).hasSize(1);
        }

        @Test
        void testImmutable() {
            Unique<String> u = Unique.of("A");
            List<String> imm = u.immutable();
            assertThat(imm).containsExactly("A");
            assertThatThrownBy(() -> imm.add("B")).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void testExports() {
            Unique<String> u = Unique.of("A");
            assertThat(u.toList()).isInstanceOf(ArrayList.class).containsExactly("A");
            assertThat(u.toSet()).isInstanceOf(LinkedHashSet.class).containsExactly("A");
            assertThat(u.toVec()).isInstanceOf(Vec.class).containsExactly("A");
            assertThat(u.toUnique()).isSameAs(u);

            assertThat(u.toArray(String[]::new)).containsExactly("A");
        }

        @Test
        void testIterators() {
            Unique<String> u = Unique.of("A");
            List<String> sink = new ArrayList<>();

            // Iterable.forEach
            u.forEach(sink::add);
            assertThat(sink).containsExactly("A");
            sink.clear();

            // each(Consumer) chaining
            u.each(v -> sink.add(v));
            assertThat(sink).containsExactly("A");
            sink.clear();

            // each(ObjIntConsumer)
            Map<String, Integer> map = new HashMap<>();
            u.each((item, idx) -> map.put(item, idx));
            assertThat(map).containsEntry("A", 0);
        }

        @Test
        void testToDict() {
            Unique<String> u = Unique.of("a", "b");

            // Key Mapper
            Dict<String, String> d1 = u.toDict(String::toUpperCase);
            assertThat(d1.get("A")).isEqualTo("a");

            // Key and Value
            Dict<String, Integer> d2 = u.toDict(s -> s, s -> 1);
            assertThat(d2.get("a")).isEqualTo(1);
        }

        @Test
        void testToDictIndexed() {
            Unique<String> u = Unique.of("A", "B");
            Dict<Integer, String> d = u.toDictIndexed();

            assertThat(d.size()).isEqualTo(2);
            assertThat(d.get(0)).isEqualTo("A");
            assertThat(d.get(1)).isEqualTo("B");
        }

        @Test
        void testEquals() {
            Unique<String> u1 = Unique.of("A");
            Unique<String> u2 = Unique.of("A");
            assertThat(u1).isEqualTo(u2);
            assertThat(u1).isNotEqualTo(List.of("A"));
            assertThat(u1).isNotEqualTo(null);
        }

        @Test
        void testHashCode() {
            Unique<String> u1 = Unique.of("A", "B");
            Unique<String> u2 = Unique.of("A", "B");
            assertThat(u1.hashCode()).isEqualTo(u2.hashCode());
            assertThat(Unique.of().hashCode()).isEqualTo(Unique.of().hashCode());
        }

        @Test
        void testToString() {
            assertThat(Unique.of(1, 2, 3).toString()).contains("1").contains("2").contains("3");
            assertThat(Unique.of().toString()).contains("[]");
        }
    }
}