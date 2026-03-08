package com.github.thibran;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

@SuppressWarnings("null")
class DictTest {

    @Nested
    @DisplayName("1. Creation & Factories")
    class Creation {
        @Test
        void testOf() {
            assertThat(Dict.of().isEmpty()).isTrue();

            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.size()).isEqualTo(1);
            assertThat(d.get("A")).isEqualTo(1);
        }

        @Test
        void testOfKeyValue() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.size()).isEqualTo(1);
            assertThat(d.get("A")).isEqualTo(1);

            // Nulls allowed if backend supports it (LinkedHashMap does)
            Dict<String, Integer> dNull = Dict.of("B", null);
            assertThat(dNull.containsKey("B")).isTrue();
            assertThat(dNull.containsKey("B") && dNull.getMaybe("B").isEmpty()).isTrue();
        }

        @Test
        void testOfMap() {
            Map<String, Integer> javaMap = Map.of("A", 1, "B", 2);
            Dict<String, Integer> d = Dict.of(javaMap);
            assertThat(d.size()).isEqualTo(2);
            assertThat(d.get("B")).isEqualTo(2);

            assertThat(Dict.of((Map<?, ?>) null).isEmpty()).isTrue();
        }

        @Test
        void testOfIntoDict() {
            Dict<String, Integer> d = Dict.of("a", 1, "b", 2);
            Dict<String, Integer> fromInto = Dict.of((IntoDict<String, Integer>) d);
            assertThat(fromInto.get("a")).isEqualTo(1);
            assertThat(fromInto.get("b")).isEqualTo(2);
            assertThat(fromInto).isSameAs(d);
            assertThat(Dict.of((IntoDict<String, Integer>) null)).isEmpty();
        }

        @Test
        void testToDict() {
            Dict<String, Integer> d = Dict.of("x", 10);
            assertThat(d.toDict()).isSameAs(d);
        }

        @Test
        void testIndexedVarargs() {
            Dict<Integer, String> d = Dict.indexed("A", "B");
            assertThat(d.size()).isEqualTo(2);
            assertThat(d.get(0)).isEqualTo("A");
            assertThat(d.get(1)).isEqualTo("B");

            // FIX: .isEmpty() auf dem Dict-Objekt aufrufen und isTrue() prüfen
            assertThat(Dict.indexed((String[]) null).isEmpty()).isTrue();
        }

        @Test
        void testIndexedIterable() {
            Vec<String> vec = Vec.of("X", "Y");
            Dict<Integer, String> d = Dict.indexed(vec);
            assertThat(d.get(0)).isEqualTo("X");
            assertThat(d.get(1)).isEqualTo("Y");

            // FIX
            assertThat(Dict.indexed((Iterable<String>) null).isEmpty()).isTrue();
        }

        @Test
        void testIndexedPrimitives() {
            // Int
            Dict<Integer, Integer> dInt = Dict.indexed(new int[] { 10, 20 });
            assertThat(dInt.get(0)).isEqualTo(10);
            // FIX
            assertThat(Dict.indexed((int[]) null).isEmpty()).isTrue();

            // Double
            Dict<Integer, Double> dDbl = Dict.indexed(new double[] { 1.1, 2.2 });
            assertThat(dDbl.get(1)).isEqualTo(2.2);

            // Long
            Dict<Integer, Long> dLng = Dict.indexed(new long[] { 100L });
            assertThat(dLng.get(0)).isEqualTo(100L);

            // Boolean
            Dict<Integer, Boolean> dBool = Dict.indexed(new boolean[] { true, false });
            assertThat(dBool.get(1)).isFalse();

            // Byte
            Dict<Integer, Byte> dByte = Dict.indexed(new byte[] { 5, 10 });
            assertThat(dByte.get(0)).isEqualTo((byte) 5);
            assertThat(dByte.get(1)).isEqualTo((byte) 10);
            assertThat(Dict.indexed((byte[]) null)).isEmpty();

            // Short
            Dict<Integer, Short> dShort = Dict.indexed(new short[] { 100, 200 });
            assertThat(dShort.get(0)).isEqualTo((short) 100);
            assertThat(Dict.indexed((short[]) null)).isEmpty();

            // Float
            Dict<Integer, Float> dFloat = Dict.indexed(new float[] { 1.5f, 2.5f });
            assertThat(dFloat.get(0)).isEqualTo(1.5f);
            assertThat(Dict.indexed((float[]) null)).isEmpty();

            // Char
            Dict<Integer, Character> dChar = Dict.indexed(new char[] { 'x', 'y' });
            assertThat(dChar.get(0)).isEqualTo('x');
            assertThat(dChar.get(1)).isEqualTo('y');
            assertThat(Dict.indexed((char[]) null)).isEmpty();
        }

        @Test
        void testCollector() {
            Vec<String> vec = Vec.of("a", "bb");
            // Map string to its length
            Dict<String, Integer> d = vec.stream().collect(Dict.into(s -> s, String::length));

            assertThat(d.get("a")).isEqualTo(1);
            assertThat(d.get("bb")).isEqualTo(2);
        }

        @Test
        void testOfStream() {
            Dict<String, Integer> d = Dict.of(
                    Stream.of("a", "bb", "c"),
                    s -> s,
                    String::length);
            assertThat(d.size()).isEqualTo(3);
            assertThat(d.get("a")).isEqualTo(1);
            assertThat(d.get("bb")).isEqualTo(2);
            assertThat(d.get("c")).isEqualTo(1);

            assertThat(Dict.of(Stream.empty(), (String s) -> s, String::length)).isEmpty();
        }
    }

    @Nested
    @DisplayName("2. Accessors (The 'No Null' Zone)")
    class Accessors {

        @Test
        void testGetMaybe() {
            Dict<String, String> d = Dict.of("A", "Val");
            assertThat(d.getMaybe("A")).isPresent().contains("Val");
            assertThat(d.getMaybe("Missing")).isEmpty();

            d.set("NullVal", null);
            assertThat(d.getMaybe("NullVal")).isEmpty(); // Null value = empty Optional
        }

        @Test
        void testGetOr() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.getOr("A", 99)).isEqualTo(1);
            assertThat(d.getOr("Missing", 99)).isEqualTo(99);
        }

        @Test
        void testGetOrWithNullValue() {
            Dict<String, Integer> d = Dict.of("Key", null);
            // When the key is present and mapped to null, getOr must return null (key is not "absent")
            assertThat(d.getOr("Key", 99)).isNull();
        }

        @Test
        void testGetOrWithSupplier() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.getOr("Missing", () -> 5 + 5)).isEqualTo(10);
            // When the key is present and mapped to null, the supplier must NOT be called
            d.set("Null", null);
            final int[] calls = { 0 };
            Integer result = d.getOr("Null", () -> {
                calls[0]++;
                return 99;
            });
            assertThat(result).isNull();
            assertThat(calls[0]).isZero();
        }

        @Test
        void testGet() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.get("A")).isEqualTo(1);
            assertThatThrownBy(() -> d.get("Missing"))
                    .isInstanceOf(NoSuchElementException.class);
        }

        @Test
        void testGetWithMessage() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.get("A", "custom")).isEqualTo(1);
            assertThatThrownBy(() -> d.get("Missing", "Key Missing is absent"))
                    .isInstanceOf(NoSuchElementException.class)
                    .hasMessage("Key Missing is absent");
        }

        @Test
        void testGetMaybeForMissingOrNullValue() {
            Dict<String, Integer> d = Dict.of("A", 1).set("Null", null);
            assertThat(d.get("A")).isEqualTo(1);
            assertThat(d.getMaybe("Missing")).isEmpty();
            assertThat(d.getMaybe("Null")).isEmpty();
        }

        @Test
        void testFirstLastEntry() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);

            assertThat(d.firstEntry().getKey()).isEqualTo("A");
            assertThat(d.lastEntry().getKey()).isEqualTo("B");

            assertThat(d.firstEntryMaybe().map(Map.Entry::getKey)).contains("A");
            assertThat(d.lastEntryMaybe().map(Map.Entry::getKey)).contains("B");

            assertThatThrownBy(() -> Dict.of().firstEntry()).isInstanceOf(NoSuchElementException.class);
            assertThatThrownBy(() -> Dict.of().lastEntry()).isInstanceOf(NoSuchElementException.class);
            assertThat(Dict.of().lastEntryMaybe()).isEmpty();
        }

        @Test
        void testFirstLastConsistentWithSeq() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            assertThat(d.first().getKey()).isEqualTo("A");
            assertThat(d.last().getKey()).isEqualTo("B");
            assertThat(d.firstMaybe().map(Map.Entry::getKey)).contains("A");
            assertThat(d.lastMaybe().map(Map.Entry::getKey)).contains("B");
            assertThatThrownBy(() -> Dict.of().first()).isInstanceOf(NoSuchElementException.class);
            assertThatThrownBy(() -> Dict.of().last()).isInstanceOf(NoSuchElementException.class);
            assertThat(Dict.of().lastMaybe()).isEmpty();
        }

        @Test
        void testContainsKeyContainsValue() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            assertThat(d.containsKey("A")).isTrue();
            assertThat(d.containsKey("Z")).isFalse();
            assertThat(d.containsValue(1)).isTrue();
            assertThat(d.containsValue(99)).isFalse();
            assertThat(Dict.of().containsKey("x")).isFalse();
            assertThat(Dict.of().containsValue(1)).isFalse();
        }

        @Test
        void testIsEmptyIsNonEmpty() {
            assertThat(Dict.of().isEmpty()).isTrue();
            assertThat(Dict.of().isNonEmpty()).isFalse();
            assertThat(Dict.of("A", 1).isEmpty()).isFalse();
            assertThat(Dict.of("A", 1).isNonEmpty()).isTrue();
        }

        @Test
        void testSample() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            assertThat(d.sample()).isPresent(); // OptionalAssert has isEmpty/isPresent
            assertThat(Dict.of().sample()).isEmpty();
        }
    }

    @Nested
    @DisplayName("3. Mutation")
    class Mutation {

        @Test
        void testSet() {
            Dict<String, Integer> d = Dict.of("A", 1);
            d.set("B", 2); // Add
            d.set("A", 100); // Overwrite

            assertThat(d.size()).isEqualTo(2);
            assertThat(d.get("A")).isEqualTo(100);
            assertThat(d.get("B")).isEqualTo(2);
        }

        @Test
        void testSetAll() {
            Dict<String, Integer> d = Dict.of("A", 1);
            d.setAll(Map.of("B", 2));
            assertThat(d.keys().toSet()).containsExactlyInAnyOrder("A", "B");

            d.setAll((Map<String, Integer>) null); // Safe
            assertThat(d.size()).isEqualTo(2);

            // Test setAll(Dict)
            Dict<String, Integer> other = Dict.of("C", 3);
            d.setAll(other);
            assertThat(d.containsKey("C")).isTrue();
        }

        @Test
        void testRemove() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            d.remove("A");
            assertThat(d.size()).isEqualTo(1);
            assertThat(d.containsKey("A")).isFalse();
        }

        @Test
        void testRemoveIf() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            d.removeIf((k, v) -> v > 1);
            assertThat(d.size()).isEqualTo(1);
            assertThat(d.containsKey("B")).isFalse();
        }

        @Test
        void testClear() {
            Dict<String, Integer> d = Dict.of("A", 1);
            d.clear();
            // FIX: .isEmpty() on Dict object
            assertThat(d.isEmpty()).isTrue();
        }

        @Test
        void testGetOrAdd() {
            Dict<String, Integer> d = Dict.of();

            // Add missing
            int val1 = d.getOrAdd("Key", () -> 100);
            assertThat(val1).isEqualTo(100);
            assertThat(d.get("Key")).isEqualTo(100);

            // Get existing
            int val2 = d.getOrAdd("Key", () -> 200);
            assertThat(val2).isEqualTo(100); // Should not change
        }

        @Test
        void testUpdate() {
            Dict<String, Integer> d = Dict.of("A", 1);
            // Update existing
            d.update("A", (k, v) -> v + 1);
            assertThat(d.get("A")).isEqualTo(2);

            // Add new (v is null)
            d.update("B", (k, v) -> v == null ? 10 : v);
            assertThat(d.get("B")).isEqualTo(10);
        }

        @Test
        void testMerge() {
            Dict<String, Integer> d = Dict.of("A", 1);
            // Key exists: sum
            d.merge("A", 5, Integer::sum);
            assertThat(d.get("A")).isEqualTo(6);

            // Key missing: insert
            d.merge("B", 5, Integer::sum);
            assertThat(d.get("B")).isEqualTo(5);
        }

        @Test
        void testSort() {
            Dict<String, Integer> d = Dict.of("B", 2).set("A", 10).set("C", 1);

            // Sort by Key
            d.sortByKey();
            assertThat(d.keys().toList()).containsExactly("A", "B", "C");
            d.sortByKey(Comparator.reverseOrder());
            assertThat(d.keys().toList()).containsExactly("C", "B", "A");

            // Sort by Value
            d.sortByValue();
            assertThat(d.keys().toList()).containsExactly("C", "B", "A"); // 1, 2, 10
            d.sortByValue(Comparator.reverseOrder());
            assertThat(d.keys().toList()).containsExactly("A", "B", "C"); // 10, 2, 1
        }
    }

    @Nested
    @DisplayName("4. Ecosystem & Conversions")
    class Ecosystem {
        @Test
        void testKeysValuesEntries() {
            // LinkedHashMap preserves order A -> B
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);

            assertThat(d.keys()).isInstanceOf(Unique.class).containsExactly("A", "B");
            assertThat(d.values()).isInstanceOf(Vec.class).containsExactly(1, 2);
            assertThat(d.entries()).hasSize(2);
        }

        @Test
        void testConversions() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 1); // Duplicate values

            assertThat(d.toVec()).containsExactly(1, 1);
            assertThat(d.toVecKeys()).containsExactly("A", "B");

            assertThat(d.toUnique()).containsExactly(1); // Deduped
            assertThat(d.toUniqueKeys()).containsExactly("A", "B");

            assertThat(d.toList()).containsExactly(1, 1);
            assertThat(d.toListKeys()).containsExactly("A", "B");

            assertThat(d.toMap()).containsEntry("A", 1);
        }

        @Test
        void testImmutable() {
            Dict<String, Integer> d = Dict.of("A", 1);
            Map<String, Integer> map = d.immutable();
            assertThatThrownBy(() -> map.put("B", 2)).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void testCopy() {
            Dict<String, Integer> d1 = Dict.of("A", 1);
            Dict<String, Integer> d2 = d1.copy();
            assertThat(d1).isEqualTo(d2).isNotSameAs(d2);
            d2.set("B", 2);
            assertThat(d1.size()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("5. Slicing & Filtering")
    class Slicing {
        @Test
        void testPick() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2).set("C", 3);
            Dict<String, Integer> picked = d.pick("A", "C", "Missing");

            assertThat(picked.size()).isEqualTo(2);
            assertThat(picked.containsKey("A")).isTrue();
            assertThat(picked.containsKey("C")).isTrue();
            assertThat(picked.containsKey("B")).isFalse();

            // FIX
            assertThat(d.pick((String[]) null).isEmpty()).isTrue();
        }

        @Test
        void testOmit() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2).set("C", 3);
            Dict<String, Integer> remaining = d.omit("A", "Missing");

            assertThat(remaining.size()).isEqualTo(2);
            assertThat(remaining.containsKey("B")).isTrue();
            assertThat(remaining.containsKey("C")).isTrue();
            assertThat(remaining.containsKey("A")).isFalse();

            assertThat(d.omit((String[]) null)).isEqualTo(d);
        }

        @Test
        void testFilter() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2).set("C", 3);
            Dict<String, Integer> filtered = d.filter((k, v) -> v > 1);
            assertThat(filtered.size()).isEqualTo(2);
            assertThat(filtered.containsKey("B")).isTrue();
            assertThat(filtered.containsKey("C")).isTrue();
            assertThat(filtered.containsKey("A")).isFalse();
            assertThat(d.size()).isEqualTo(3); // original unchanged
        }

        @Test
        void testKeep() {
            Dict<String, Integer> d = Dict.<String, Integer>of("A", 1).set("B", null).set("C", 2);
            assertThat(d.keep().size()).isEqualTo(2);
            assertThat(d.keep().containsKey("A")).isTrue();
            assertThat(d.keep().containsKey("C")).isTrue();
            assertThat(d.keep().containsKey("B")).isFalse();

            Vec<String> mapped = d.keep((k, v) -> v != null && v > 1 ? k + v : null);
            assertThat(mapped).containsExactly("C2");
        }

        @Test
        void testParKeep() {
            Dict<String, Integer> d = Dict.<String, Integer>of("A", 1).set("B", null).set("C", 2);

            // parKeep() for non-null values
            Dict<String, Integer> expectedDict = d.keep();
            Dict<String, Integer> actualDict = d.parKeep();
            assertThat(actualDict).isEqualTo(expectedDict);

            // parKeep(mapper) vs keep(mapper)
            Vec<String> expected = d.keep((k, v) -> v != null && v > 1 ? k + v : null);
            Vec<String> actual = d.parKeep((k, v) -> v != null && v > 1 ? k + v : null);
            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testPartition() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            Dict.Partition<String, Integer> part = d.partition((k, v) -> v > 1);

            // Record methods: matched(), rejected()
            assertThat(part.matched().size()).isEqualTo(1);
            assertThat(part.matched().get("B")).isEqualTo(2);

            assertThat(part.rejected().size()).isEqualTo(1);
            assertThat(part.rejected().get("A")).isEqualTo(1);
        }

        @Test
        void testParFilter() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2).set("C", 3);
            Dict<String, Integer> expected = d.partition((k, v) -> v > 1).matched();
            Dict<String, Integer> actual = d.parFilter((k, v) -> v > 1);

            assertThat(actual).isEqualTo(expected);
        }

        @Test
        void testFind() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            assertThat(d.find((k, v) -> v > 1)).isPresent();
            assertThat(d.find((k, v) -> v > 5)).isEmpty();
        }

        @Test
        void testPredicates() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            assertThat(d.count((k, v) -> v > 0)).isEqualTo(2);
            assertThat(d.any((k, v) -> v == 2)).isTrue();
            assertThat(d.all((k, v) -> v > 0)).isTrue();
            assertThat(d.none((k, v) -> v < 0)).isTrue();
        }
    }

    @Nested
    @DisplayName("6. Transformations")
    class Transformations {
        @Test
        void testMapValues() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.mapValues((k, v) -> k + v).get("A")).isEqualTo("A1");
        }

        @Test
        void testMapKeys() {
            Dict<String, Integer> d = Dict.of("a", 1).set("b", 2);
            assertThat(d.mapKeys((k, v) -> k.toUpperCase()).get("A")).isEqualTo(1);
        }

        @Test
        void testMapToVec() {
            Dict<String, Integer> d = Dict.of("a", 1).set("b", 2);
            Vec<String> result = d.mapToVec((k, v) -> k + v);
            assertThat(result).containsExactly("a1", "b2");
        }

        @Test
        void testFlatMap() {
            Dict<String, Integer> d = Dict.of("a", 1);
            // Flatten to list of strings
            Vec<String> flat = d.flatMap((k, v) -> List.of(k, String.valueOf(v)));
            assertThat(flat).containsExactly("a", "1");
        }

        @Test
        void testFlatMapStream() {
            Dict<String, Integer> d = Dict.of("a", 1, "b", 2);
            Vec<Object> flat = d.flatMapStream((k, v) -> Stream.of(k, v));
            assertThat(flat).containsExactly("a", 1, "b", 2);
            assertThat(Dict.of("x", 1).flatMapStream((k, v) -> (Stream<String>) null)).isEmpty();
        }

        @Test
        void testFrequency() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 1).set("C", 2);
            Map<Integer, Long> freq = d.frequency();

            assertThat(freq.get(1)).isEqualTo(2L);
            assertThat(freq.get(2)).isEqualTo(1L);
        }

        @Test
        void testInvert() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.invert().get(1)).isEqualTo("A");
        }
    }

    @Nested
    @DisplayName("7. Iteration & Misc")
    class Iteration {
        @Test
        void testEach() {
            Dict<String, Integer> d = Dict.of("A", 1);
            Map<String, Integer> sink = new HashMap<>();
            d.each(sink::put);
            assertThat(sink).containsEntry("A", 1);
        }

        @Test
        void testStream() {
            Dict<String, Integer> d = Dict.of("A", 1);
            assertThat(d.stream().findFirst().get().getKey()).isEqualTo("A");
        }

        @Test
        void testIterator() {
            Dict<String, Integer> d = Dict.of("A", 1).set("B", 2);
            Map<String, Integer> sink = new HashMap<>();
            for (Map.Entry<String, Integer> e : d) {
                sink.put(e.getKey(), e.getValue());
            }
            assertThat(sink).containsEntry("A", 1).containsEntry("B", 2);
        }

        @Test
        void testEquals() {
            Dict<String, Integer> d1 = Dict.of("A", 1);
            Dict<String, Integer> d2 = Dict.of("A", 1);
            assertThat(d1).isEqualTo(d2);
            assertThat(d1).isNotEqualTo(Map.of("A", 1));
            assertThat(d1).isNotEqualTo(null);
        }

        @Test
        void testHashCode() {
            Dict<String, Integer> d1 = Dict.of("A", 1).set("B", 2);
            Dict<String, Integer> d2 = Dict.of("A", 1).set("B", 2);
            assertThat(d1.hashCode()).isEqualTo(d2.hashCode());
            assertThat(Dict.of().hashCode()).isEqualTo(Dict.of().hashCode());
        }

        @Test
        void testToString() {
            assertThat(Dict.of("A", 1).toString()).isEqualTo("{A=1}");
            assertThat(Dict.of().toString()).contains("{}");
        }
    }
}