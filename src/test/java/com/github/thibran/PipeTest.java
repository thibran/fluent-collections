package com.github.thibran;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import com.github.thibran.internal.PipeImpl;
import com.github.thibran.op.Logic;
import com.github.thibran.op.Op;

import static com.github.thibran.Sugar.*;
import static org.assertj.core.api.Assertions.*;

@SuppressWarnings("null")
class PipeTest {

    @Nested
    @DisplayName("1. Iter.of and basic Pipe operations")
    class IterAndPipeOps {

        @Test
        void testIterOfVarargs() {
            Pipe<Integer> p = Iter.of(1, 2, 3);
            assertThat(p.toVec()).containsExactly(1, 2, 3);
        }

        @Test
        void testIterOfVarargsNull() {
            Pipe<String> p = Iter.of((String[]) null);
            assertThat(p.toVec()).isEmpty();
        }

        @Test
        void testIterOfIterable() {
            Pipe<Integer> p = Iter.of(List.of(10, 20, 30));
            assertThat(p.toVec()).containsExactly(10, 20, 30);
        }

        @Test
        void testMap() {
            Vec<Integer> out = Iter.of(1, 2, 3).map(x -> x * 10).toVec();
            assertThat(out).containsExactly(10, 20, 30);
        }

        @Test
        void testFilter() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4).filter(x -> x % 2 == 0).toVec();
            assertThat(out).containsExactly(2, 4);
        }

        @Test
        void testKeep() {
            Vec<Integer> outNonNull = Iter.of(1, null, 2).keep().toVec();
            assertThat(outNonNull).containsExactly(1, 2);

            Vec<Integer> outMapped = Iter.<String>of("1", "x", "2").keep(s -> {
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return null;
                }
            }).toVec();
            assertThat(outMapped).containsExactly(1, 2);
        }

        @Test
        void testFlatMap() {
            Vec<Integer> out = Iter.of(1, 2).flatMap(x -> List.of(x, x * 10)).toVec();
            assertThat(out).containsExactly(1, 10, 2, 20);
        }

        @Test
        void testFlatMapStream() {
            Vec<Integer> out = Iter.of(1, 2).flatMapStream(x -> Stream.of(x, x * 10)).toVec();
            assertThat(out).containsExactly(1, 10, 2, 20);
        }

        @Test
        void testChunk() {
            Vec<Vec<Integer>> out = Iter.of(1, 2, 3, 4, 5).chunk(2).toVec();
            assertThat(out).hasSize(3);
            assertThat(out.get(0)).containsExactly(1, 2);
            assertThat(out.get(1)).containsExactly(3, 4);
            assertThat(out.get(2)).containsExactly(5);
        }

        @Test
        void testWindowedOverlapping() {
            Vec<Vec<Integer>> out = Iter.of(1, 2, 3, 4).windowed(2, 1).toVec();
            assertThat(out).hasSize(3);
            assertThat(out.get(0)).containsExactly(1, 2);
            assertThat(out.get(1)).containsExactly(2, 3);
            assertThat(out.get(2)).containsExactly(3, 4);
        }

        @Test
        void testWindowedDefaultStep() {
            Vec<Vec<Integer>> out = Iter.of(1, 2, 3, 4).windowed(2).toVec();
            assertThat(out).hasSize(3);
            assertThat(out.get(0)).containsExactly(1, 2);
            assertThat(out.get(1)).containsExactly(2, 3);
            assertThat(out.get(2)).containsExactly(3, 4);
        }

        @Test
        void testWindowedNonOverlapping() {
            Vec<Vec<Integer>> out = Iter.of(1, 2, 3, 4, 5).windowed(2, 2).toVec();
            assertThat(out).hasSize(2);
            assertThat(out.get(0)).containsExactly(1, 2);
            assertThat(out.get(1)).containsExactly(3, 4);
        }

        @Test
        void testTake() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4).take(2).toVec();
            assertThat(out).containsExactly(1, 2);
        }

        @Test
        void testDrop() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4).drop(2).toVec();
            assertThat(out).containsExactly(3, 4);
        }

        @Test
        void testDistinct() {
            Vec<Integer> out = Iter.of(1, 2, 2, 3, 1).distinct().toVec();
            assertThat(out).containsExactly(1, 2, 3);
        }

        @Test
        void testDedupe() {
            Vec<Integer> out = Iter.of(1, 1, 2, 2, 1).dedupe().toVec();
            assertThat(out).containsExactly(1, 2, 1);
        }

        @Test
        void testTakePredicate() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4).take(x -> x < 3).toVec();
            assertThat(out).containsExactly(1, 2);
        }

        @Test
        void testDropPredicate() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4).drop(x -> x < 3).toVec();
            assertThat(out).containsExactly(3, 4);
        }

        @Test
        void testDistinctBy() {
            Vec<String> out = Iter.of("ab", "cd", "ab").distinctBy(s -> s.charAt(0)).toVec();
            assertThat(out).containsExactly("ab", "cd");
        }

        @Test
        void testTakeIntOverload() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4).take(2).toVec();
            assertThat(out).containsExactly(1, 2);
        }

        @Test
        void testToVec() {
            Vec<String> v = Iter.of("a", "b").toVec();
            assertThat(v).containsExactly("a", "b");
        }

        @Test
        void testToUnique() {
            Unique<Integer> u = Iter.of(1, 2, 2, 3).toUnique();
            assertThat(u).containsExactly(1, 2, 3);
        }

        @Test
        void testToList() {
            List<Integer> list = Iter.of(1, 2, 3).toList();
            assertThat(list).containsExactly(1, 2, 3);
        }

        @Test
        void testChainedOps() {
            Vec<Integer> out = Iter.of(1, 2, 3, 4, 5)
                    .filter(x -> x > 1)
                    .map(x -> x * 10)
                    .take(2)
                    .toVec();
            assertThat(out).containsExactly(20, 30);
        }
    }

    @Nested
    @DisplayName("2. Iter.generate and iterate")
    class GenerateAndIterate {

        @Test
        void testGenerate() {
            AtomicInteger counter = new AtomicInteger(0);
            Vec<Integer> out = Iter.generate(counter::incrementAndGet).take(3).toVec();
            assertThat(out).containsExactly(1, 2, 3);
        }

        @Test
        void testIterate() {
            Vec<Integer> out = Iter.iterate(1, x -> x * 2).take(4).toVec();
            assertThat(out).containsExactly(1, 2, 4, 8);
        }
    }

    @Nested
    @DisplayName("3. Iter.from and produce")
    class FromAndProduce {

        @Test
        void testProduce() {
            Pipe<Integer> p = Iter.produce(ctx -> {
                for (int i = 0; i < 3; i++) {
                    ctx.add(i);
                }
                ctx.stop();
            });
            Vec<Integer> out = p.take(5).toVec();
            assertThat(out).containsExactly(0, 1, 2);
        }

        @Test
        void testFrom() {
            Pipe<Integer> p = Iter.from(ctx -> tick -> {
                ctx.add(42);
                ctx.stop();
            });
            Vec<Integer> out = p.take(1).toVec();
            assertThat(out).containsExactly(42);
        }
    }

    @Nested
    @DisplayName("4. Vec.pipe")
    class VecPipe {

        @Test
        void testVecPipe() {
            Vec<Integer> out = Vec.of(1, 2, 3).pipe(p -> p.filter(x -> x > 1).map(x -> x * 10));
            assertThat(out).containsExactly(20, 30);
        }

        @Test
        void testVecPipeToUnique() {
            Vec<Integer> v = Vec.of(1, 2, 3);
            Vec<String> out = v.pipe(p -> p.map(Object::toString).distinct());
            assertThat(out).containsExactly("1", "2", "3");
        }
    }

    @Nested
    @DisplayName("5. PipeFactory (Sugar.pipe / Iter.pipeFactory)")
    class PipeFactoryTests {

        @Test
        void testPipeFactoryApply() {
            Vec<Integer> out = Iter.<Integer>pipeFactory().filter(x -> x > 1).map(x -> x * 10).apply(vec(1, 2, 3));
            assertThat(out).containsExactly(20, 30);
        }

        @Test
        void testPipeFactoryFrom() {
            Pipe<Integer> p = Iter.<Integer>pipeFactory().filter(x -> x > 1).from(vec(1, 2, 3));
            assertThat(p.toVec()).containsExactly(2, 3);
        }

        @Test
        void testPipeFactoryTake() {
            Vec<Integer> out = Iter.<Integer>pipeFactory().take(2).apply(vec(1, 2, 3, 4));
            assertThat(out).containsExactly(1, 2);
        }

        @Test
        void testPipeFactoryNullSource() {
            Vec<String> out = Iter.<String>pipeFactory().filter(s -> true).apply((Iterable<String>) null);
            assertThat(out).isEmpty();
        }

        @Test
        void testPipeFactoryReuse() {
            PipeFactory<Integer, Integer> f = Iter.<Integer>pipeFactory().filter(x -> x % 2 == 0);
            assertThat(f.apply(vec(1, 2, 3))).containsExactly(2);
            assertThat(f.apply(vec(2, 4, 6))).containsExactly(2, 4, 6);
        }

        @Test
        void testSugarPipeFactory() {
            Vec<Integer> out = Iter.<Integer>pipeFactory().filter(x -> x > 0).apply(vec(1, 2, 3));
            assertThat(out).containsExactly(1, 2, 3);
        }
    }

    @Nested
    @DisplayName("6. Sort/reverse via Vec (materialize then sort/reverse)")
    class SortReverseViaVec {

        @Test
        void testPipeToVecThenSort() {
            Vec<Integer> out = Iter.of(3, 1, 2).toVec();
            out.sort();
            assertThat(out).containsExactly(1, 2, 3);
        }

        @Test
        void testPipeToVecThenSortWithComparator() {
            Vec<Integer> out = Iter.of(1, 2, 3).toVec();
            out.sort(java.util.Comparator.reverseOrder());
            assertThat(out).containsExactly(3, 2, 1);
        }

        @Test
        void testPipeToVecThenReverse() {
            Vec<Integer> out = Iter.of(1, 2, 3).toVec();
            out.reverse();
            assertThat(out).containsExactly(3, 2, 1);
        }

        @Test
        void testPipeMapToVecThenSort() {
            Vec<Integer> out = Iter.of(3, 1, 2).map(x -> x * 10).toVec();
            out.sort();
            assertThat(out).containsExactly(10, 20, 30);
        }
    }

    @Nested
    @DisplayName("7. Iter.lines and close")
    class LinesAndClose {

        @Test
        void testLines(@TempDir Path tempDir) throws Exception {
            Path file = tempDir.resolve("lines.txt");
            Files.writeString(file, "a\nb\nc");
            Pipe<String> p = Iter.lines(file);
            Vec<String> out = p.toVec();
            assertThat(out).containsExactly("a", "b", "c");
        }

        @Test
        void testLinesEmptyFile(@TempDir Path tempDir) throws Exception {
            Path file = tempDir.resolve("empty.txt");
            Files.writeString(file, "");
            Vec<String> out = Iter.lines(file).toVec();
            assertThat(out).isEmpty();
        }
    }

    @Nested
    @DisplayName("8. Iterator consumption")
    class IteratorConsumption {

        @Test
        void testPipeAsIterable() {
            List<Integer> list = new ArrayList<>();
            for (Integer x : Iter.of(1, 2, 3).filter(i -> i > 1)) {
                list.add(x);
            }
            assertThat(list).containsExactly(2, 3);
        }

        @Test
        void testPipeIterator() {
            Iterator<Integer> it = Iter.of(1, 2, 3).map(x -> x + 1).iterator();
            assertThat(it.hasNext()).isTrue();
            assertThat(it.next()).isEqualTo(2);
            assertThat(it.next()).isEqualTo(3);
            assertThat(it.next()).isEqualTo(4);
            assertThat(it.hasNext()).isFalse();
        }

        @Test
        void testPipeStream() {
            List<Integer> out = Iter.of(1, 2, 3)
                    .filter(x -> x > 1)
                    .stream()
                    .map(x -> x * 10)
                    .toList();
            assertThat(out).containsExactly(20, 30);
        }

        @Test
        void testCompletionCalledOnceInLazyMode() {
            AtomicInteger completeCalls = new AtomicInteger(0);
            Op<Integer, Integer> op = ctx -> new Logic<>() {
                @Override
                public void accept(Integer input) {
                    ctx.add(input * 2);
                }

                @Override
                public void complete() {
                    completeCalls.incrementAndGet();
                }

                @Override
                public boolean requiresCompletion() {
                    return true;
                }
            };

            try (Pipe<Integer> p = new PipeImpl<>(Iter.of(1, 2, 3).iterator(), op, () -> {
            })) {
                Iterator<Integer> it = p.iterator();
                while (it.hasNext()) {
                    it.next();
                }
                // multiple hasNext() calls after exhaustion must not trigger additional
                // completion calls
                assertThat(it.hasNext()).isFalse();
                assertThat(it.hasNext()).isFalse();
                assertThat(completeCalls.get()).isEqualTo(1);
            }
        }

        @Test
        void testCompletionNotCalledAfterExceptionInLazyMode() {
            AtomicInteger completeCalls = new AtomicInteger(0);
            Op<Integer, Integer> op = ctx -> new Logic<>() {
                @Override
                public void accept(Integer input) {
                    if (input == 2) {
                        throw new RuntimeException("boom");
                    }
                    ctx.add(input * 2);
                }

                @Override
                public void complete() {
                    completeCalls.incrementAndGet();
                }

                @Override
                public boolean requiresCompletion() {
                    return true;
                }
            };

            try (Pipe<Integer> p = new PipeImpl<>(Iter.of(1, 2, 3).iterator(), op, () -> {
            })) {
                assertThatThrownBy(() -> {
                    for (@SuppressWarnings("unused") final int ignored : p) {
                        // iterate fully, expecting exception at input == 2
                    }
                }).isInstanceOf(RuntimeException.class).hasMessage("boom");
            }

            // After a hard exception, completion must not be called
            assertThat(completeCalls.get()).isZero();
        }
    }

    @Nested
    @DisplayName("9. Export: toSet, toArray, toDict, toDictIndexed, IntoVec, IntoUnique")
    class Export {

        @Test
        void testToSet() {
            var set = Iter.of(1, 2, 2, 3).toSet();
            assertThat(set).containsExactlyInAnyOrder(1, 2, 3);
        }

        @Test
        void testToArray() {
            Integer[] arr = Iter.of(1, 2, 3).toArray(Integer[]::new);
            assertThat(arr).containsExactly(1, 2, 3);
        }

        @Test
        void testToDict() {
            var dict = Iter.of(1, 2, 3).toDict(x -> "k" + x, x -> x * 10);
            assertThat(dict.get("k1")).isEqualTo(10);
            assertThat(dict.get("k2")).isEqualTo(20);
            assertThat(dict.get("k3")).isEqualTo(30);
        }

        @Test
        void testToDictIndexed() {
            var dict = Iter.of("a", "b", "c").toDictIndexed();
            assertThat(dict.get(0)).isEqualTo("a");
            assertThat(dict.get(1)).isEqualTo("b");
            assertThat(dict.get(2)).isEqualTo("c");
        }

        @Test
        void testVecOfPipe() {
            Pipe<Integer> p = Iter.of(1, 2, 3).filter(x -> x > 1);
            Vec<Integer> v = Vec.of((IntoVec<Integer>) p);
            assertThat(v).containsExactly(2, 3);
        }

        @Test
        void testUniqueOfPipe() {
            Pipe<Integer> p = Iter.of(1, 2, 2, 3);
            Unique<Integer> u = Unique.of((IntoUnique<Integer>) p);
            assertThat(u).containsExactly(1, 2, 3);
        }

        @Test
        void testToSeq() {
            Pipe<Integer> p = Iter.of(1, 2, 3);
            Seq<Integer> seq = p.toSeq();
            assertThat(seq).containsExactly(1, 2, 3);
        }
    }

    @Nested
    @DisplayName("ParPipe and fromParallel")
    class ParPipeTests {

        @Test
        void fromParallel_map_filter_sameResultAsSequential() {
            Vec<Integer> source = vec(1, 2, 3, 4, 5);
            PipeFactory<Integer, Integer> factory = Iter.<Integer>pipeFactory().filter(x -> x > 2).map(x -> x * 10);
            Vec<Integer> sequential = factory.from(source).toVec();
            Vec<Integer> parallel = factory.fromParallel(source).toVec();
            assertThat(parallel).containsExactlyElementsOf(sequential);
        }

        @Test
        void fromParallel_keep_flatMap_orderPreserved() {
            Vec<Integer> source = vec(1, 2, 3, 4);
            PipeFactory<Integer, Integer> factory = Iter.<Integer>pipeFactory()
                    .keep(x -> x % 2 == 0 ? x : null)
                    .flatMap(x -> vec(x, x));
            Vec<Integer> sequential = factory.from(source).toVec();
            Vec<Integer> parallel = factory.fromParallel(source).toVec();
            assertThat(parallel).containsExactlyElementsOf(sequential);
        }

        @Test
        void fromParallel_dedupe_partitionLocal() {
            Vec<Integer> source = vec(1, 1, 2, 2, 3, 3, 4, 4);
            ParPipe<Integer> par = Iter.<Integer>pipeFactory().dedupe().fromParallel(source);
            Vec<Integer> result = par.toVec();
            assertThat(result).containsOnly(1, 2, 3, 4);
            assertThat(result.size()).isBetween(4, 8);
        }

        @Test
        void fromParallel_emptySource() {
            ParPipe<Integer> par = Iter.<Integer>pipeFactory().map(x -> x * 2).fromParallel(vec());
            assertThat(par.toVec()).isEmpty();
        }

        @Test
        void fromParallel_singleElement() {
            ParPipe<Integer> par = Iter.<Integer>pipeFactory().filter(x -> x > 0).map(x -> x * 10).fromParallel(vec(5));
            assertThat(par.toVec()).containsExactly(50);
        }

        @Test
        void parPipe_toPipe_take_downgrade() {
            ParPipe<Integer> par = vec(1, 2, 3, 4, 5).parPipe(f -> f.map(x -> x * 10));
            Pipe<Integer> pipe = par.toPipe();
            Vec<Integer> taken = pipe.take(2).toVec();
            assertThat(taken).containsExactly(10, 20);
        }

        @Test
        void parPipe_sugar_apply_toVec() {
            Function<Iterable<Integer>, ParPipe<Integer>> run = parPipe(f -> f.filter(x -> x > 1).map(x -> x * 10));
            Vec<Integer> result = run.apply(vec(1, 2, 3)).toVec();
            assertThat(result).containsExactly(20, 30);
        }

        @Test
        void vec_parPipe_toVec() {
            Vec<Integer> result = vec(1, 2, 3, 4).parPipe(f -> f.filter(x -> x % 2 == 0).map(x -> x * 2)).toVec();
            assertThat(result).containsExactly(4, 8);
        }

        @Test
        void fromParallel_secondConsumption_sameResult() {
            ParPipe<Integer> par = Iter.<Integer>pipeFactory().map(x -> x + 1).fromParallel(vec(1, 2, 3));
            Vec<Integer> first = par.toVec();
            Vec<Integer> second = par.toVec();
            assertThat(first).containsExactly(2, 3, 4);
            assertThat(second).containsExactly(2, 3, 4);
        }

        @Test
        void fromParallel_nullTreatedAsEmpty() {
            ParPipe<Integer> par = Iter.<Integer>pipeFactory().map(x -> x).fromParallel(null);
            assertThat(par.toVec()).isEmpty();
        }
    }
}
