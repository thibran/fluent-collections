package com.github.thibran;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.function.Function;

import static com.github.thibran.Sugar.*;
import static org.assertj.core.api.Assertions.*;

@SuppressWarnings("null")
class SugarTest {

    @Nested
    @DisplayName("1. Vec Shortcuts")
    class VecShortcuts {

        @Test
        void testVecVarargs() {
            Vec<String> v = vec("A", "B");
            assertThat(v).isInstanceOf(Vec.class).containsExactly("A", "B");

            assertThat(vec()).isEmpty();
        }

        @Test
        void testVecPrimitives() {
            assertThat(vec(new int[] { 1, 2 })).containsExactly(1, 2);
            assertThat(vec(new double[] { 1.1, 2.2 })).containsExactly(1.1, 2.2);
            assertThat(vec(new long[] { 10L, 20L })).containsExactly(10L, 20L);
            assertThat(vec(new boolean[] { true, false })).containsExactly(true, false);
        }

        @Test
        void testRange() {
            assertThat(range(0, 3)).containsExactly(0, 1, 2);
            assertThat(range(0, 4, 2)).containsExactly(0, 2);
        }

        @Test
        void testVecIntoVec() {
            assertThat(vec(Vec.of(1, 2, 3))).containsExactly(1, 2, 3);
            assertThat(vec(Unique.of("a", "b"))).containsExactly("a", "b");
            assertThat(vec((IntoVec<String>) null)).isEmpty();
        }
    }

    @Nested
    @DisplayName("2. Unique Shortcuts")
    class UniqueShortcuts {

        @Test
        void testUniqueVarargs() {
            Unique<String> u = unique("A", "B", "A");
            assertThat(u).isInstanceOf(Unique.class).containsExactly("A", "B");

            assertThat(unique()).isEmpty();
        }

        @Test
        void testUniquePrimitives() {
            assertThat(unique(new int[] { 1, 2, 1 })).containsExactly(1, 2);
            assertThat(unique(new double[] { 1.1, 1.1 })).containsExactly(1.1);
            assertThat(unique(new long[] { 10L, 20L })).containsExactly(10L, 20L);
            assertThat(unique(new boolean[] { true, true })).containsExactly(true);
        }

        @Test
        void testUniqueIntoUnique() {
            assertThat(unique(Unique.of(1, 2, 2))).containsExactly(1, 2);
            assertThat(unique(Vec.of("a", "b"))).containsExactly("a", "b");
            assertThat(unique((IntoUnique<String>) null)).isEmpty();
        }
    }

    @Nested
    @DisplayName("3. Dict Indexed Shortcuts")
    class DictIndexedShortcuts {

        @Test
        void testIndexedVarargs() {
            Dict<Integer, String> d = dictIndexed("A", "B");
            assertThat(d).isInstanceOf(Dict.class);
            assertThat(d.get(0)).isEqualTo("A");
            assertThat(d.get(1)).isEqualTo("B");
        }

        @Test
        void testIndexedIterable() {
            Dict<Integer, String> d = dictIndexed(List.of("A", "B"));
            assertThat(d).hasSize(2);
            assertThat(d.get(1)).isEqualTo("B");
        }

        @Test
        void testIndexedPrimitives() {
            // Using get() because Dict implements Iterable but not java.util.Map,
            // so AssertJ provides an IterableAssert which lacks containsEntry().
            assertThat(dictIndexed(new int[] { 10 }).get(0)).isEqualTo(10);
            assertThat(dictIndexed(new double[] { 1.5 }).get(0)).isEqualTo(1.5);
            assertThat(dictIndexed(new long[] { 100L }).get(0)).isEqualTo(100L);
            assertThat(dictIndexed(new boolean[] { true }).get(0)).isEqualTo(true);
            assertThat(dictIndexed(new byte[] { 42 }).get(0)).isEqualTo((byte) 42);
            assertThat(dictIndexed(new short[] { 100 }).get(0)).isEqualTo((short) 100);
            assertThat(dictIndexed(new float[] { 2.5f }).get(0)).isEqualTo(2.5f);
            assertThat(dictIndexed(new char[] { 'z' }).get(0)).isEqualTo('z');
        }
    }

    @Nested
    @DisplayName("4. Dict Key-Value Shortcuts")
    class DictKVShortcuts {

        @Test
        void testDictEmpty() {
            assertThat(dict()).isEmpty();
        }

        @Test
        void testDictIntoDict() {
            Dict<String, Integer> d = dict("a", 1, "b", 2);
            Dict<String, Integer> fromInto = dict(d);
            assertThat(fromInto.get("a")).isEqualTo(1);
            assertThat(fromInto.get("b")).isEqualTo(2);
            assertThat(fromInto).isSameAs(d);
            assertThat(dict((IntoDict<String, Integer>) null)).isEmpty();
        }

        @Test
        void testDict1Pair() {
            Dict<String, Integer> d = dict("A", 1);
            assertThat(d).hasSize(1);
            assertThat(d.get("A")).isEqualTo(1);
        }

        @Test
        void testDict2Pairs() {
            Dict<String, Integer> d = dict("A", 1, "B", 2);
            assertThat(d).hasSize(2);
            assertThat(d.get("B")).isEqualTo(2);
        }

        @Test
        void testDict3Pairs() {
            Dict<String, Integer> d = dict("A", 1, "B", 2, "C", 3);
            assertThat(d).hasSize(3);
            assertThat(d.get("C")).isEqualTo(3);
        }

        @Test
        void testDict10Pairs() {
            // Test maximum overload capacity (10 pairs)
            Dict<Integer, String> d = dict(
                    1, "a", 2, "b", 3, "c", 4, "d", 5, "e",
                    6, "f", 7, "g", 8, "h", 9, "i", 10, "j");
            assertThat(d).hasSize(10);
            assertThat(d.get(10)).isEqualTo("j");
            assertThat(d.keys().toList()).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        }
    }

    @Nested
    @DisplayName("5. Pipe Factory")
    class PipeFactoryShortcuts {

        @Test
        void testPipeReturnsFactory() {
            assertThat(Iter.<Integer>pipeFactory().apply(vec(1, 2, 3))).containsExactly(1, 2, 3);
            assertThat(Iter.<String>pipeFactory().filter(s -> s.equals("a")).apply(vec("a", "b"))).containsExactly("a");
        }

        @Test
        void testPipeFactoryFrom() {
            assertThat(Iter.<Integer>pipeFactory().from(vec(1, 2, 3)).toVec()).containsExactly(1, 2, 3);
            assertThat(Iter.<String>pipeFactory().filter(s -> true).apply((Iterable<String>) null)).isEmpty();
        }

        @Test
        void testSugarPipeIsFactory() {
            assertThat(Iter.<Integer>pipeFactory().filter(x -> x > 1).apply(vec(1, 2, 3))).containsExactly(2, 3);
        }

        @Test
        void testPipeWithPipelineLambda() {
            var run = pipe((Pipe<Integer> p) -> p.filter(x -> x > 1).map(x -> x * 10));
            assertThat(run.apply(vec(1, 2, 3)).toVec()).containsExactly(20, 30);
            assertThat(run.apply(vec(5, 1, 2)).toVec()).containsExactly(50, 20);
        }

        @Test
        void testPipeWithPipelineLambdaNullSource() {
            var run = pipe((Pipe<String> p) -> p.filter(x -> true));
            assertThat(run.apply((Iterable<String>) null).toVec()).isEmpty();
        }

        @Test
        void testPipeWithComplexPipelineAndMultipleOutputs() {
            var data = vec("a", "b", "b", "c");

            var normalize = pipe((Pipe<String> p) -> p
                    .map(String::toUpperCase)
                    .dedupe());

            Vec<String> asVec = normalize.apply(data).toVec();
            Unique<String> asUnique = normalize.apply(data).toUnique();
            Dict<Integer, String> asDict = normalize.apply(data).toDictIndexed();

            assertThat(asVec).containsExactly("A", "B", "C");
            assertThat(asUnique).containsExactly("A", "B", "C");
            assertThat(asDict.toList()).containsExactly("A", "B", "C");
        }

        @Test
        void testPipeWithFunctionAndThenComposition() {
            Function<Iterable<Integer>, Pipe<Integer>> evens = pipe((Pipe<Integer> p) -> p.filter(n -> n % 2 == 0));

            Function<Iterable<Integer>, Pipe<Integer>> evensTimes10 = evens.andThen(p -> p.map(n -> n * 10));

            assertThat(evens.apply(vec(1, 2, 3, 4)).toVec()).containsExactly(2, 4);
            assertThat(evensTimes10.apply(vec(1, 2, 3, 4)).toVec()).containsExactly(20, 40);
        }

        @Test
        void testPipeNullSourceWithComplexPipeline() {
            var normalize = pipe((Pipe<String> p) -> p
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinctBy(String::toLowerCase));

            assertThat(normalize.apply((Iterable<String>) null).toVec()).isEmpty();
        }
    }

    @Nested
    @DisplayName("6. Class Structure")
    class Structure {

        @Test
        void testPrivateConstructor() throws Exception {
            // Reflective test to ensure 100% coverage and enforce non-instantiability
            Constructor<Sugar> constructor = Sugar.class.getDeclaredConstructor();
            constructor.setAccessible(true);

            assertThatThrownBy(constructor::newInstance)
                    .isInstanceOf(InvocationTargetException.class)
                    .hasCauseInstanceOf(UnsupportedOperationException.class);
        }
    }
}