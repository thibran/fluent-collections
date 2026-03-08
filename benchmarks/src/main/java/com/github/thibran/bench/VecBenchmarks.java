package com.github.thibran.bench;

import com.github.thibran.Vec;
import org.jspecify.annotations.NonNull;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Microbenchmarks for core Vec operations compared to ArrayList and Streams.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class VecBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Vec<Integer> vec;
    private List<Integer> list;
    private Vec<Integer> vecEven;
    private List<Integer> listEven;
    private Vec<Integer> vecOther;
    private List<Integer> listOther;

    @Setup(Level.Trial)
    public void setup() {
        this.vec = BenchmarkData.vecOfRange(size);
        this.list = BenchmarkData.arrayListOfRange(size);

        this.vecEven = vec.filter(i -> i % 2 == 0);
        this.listEven = list.stream()
                .filter(i -> i % 2 == 0)
                .collect(Collectors.toCollection(() -> new ArrayList<>(size / 2 + 1)));

        this.vecOther = vec.map(i -> i + 1);
        this.listOther = list.stream()
                .map(i -> i + 1)
                .collect(Collectors.toCollection(() -> new ArrayList<>(size)));
    }

    // --- map ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_map() {
        return vec.map(i -> i + 1);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> list_stream_map() {
        return list.stream()
                .map(i -> i + 1)
                .toList();
    }

    @Benchmark
    @NonNull
    public List<Integer> list_loop_map() {
        var result = new ArrayList<Integer>(size);
        for (Integer i : list) {
            result.add(i + 1);
        }
        return result;
    }

    // --- filter ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_filter() {
        return vec.filter(i -> (i & 1) == 0);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> list_stream_filter() {
        return list.stream()
                .filter(i -> (i & 1) == 0)
                .toList();
    }

    @Benchmark
    @NonNull
    public List<Integer> list_loop_filter() {
        var result = new ArrayList<Integer>(size);
        for (Integer i : list) {
            if ((i & 1) == 0) {
                result.add(i);
            }
        }
        return result;
    }

    // --- flatMap ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_flatMap() {
        return vec.flatMap(i -> Vec.of(i, i + 1));
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> list_stream_flatMap() {
        return list.stream()
                .flatMap(i -> IntStream.of(i, i + 1).boxed())
                .toList();
    }

    @Benchmark
    @NonNull
    public List<Integer> list_loop_flatMap() {
        var result = new ArrayList<Integer>(size * 2);
        for (Integer i : list) {
            result.add(i);
            result.add(i + 1);
        }
        return result;
    }

    // --- take / drop (modeled via subList for ArrayList) ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_take_half() {
        return vec.take(size / 2);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_sublist_take_half() {
        return new ArrayList<>(list.subList(0, size / 2));
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_drop_half() {
        return vec.drop(size / 2);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_sublist_drop_half() {
        return new ArrayList<>(list.subList(size / 2, size));
    }

    // --- removeAll / intersection / difference ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_removeAll() {
        return vec.copy().removeAll(vecEven);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_removeAll() {
        var result = new ArrayList<>(list);
        result.removeAll(listEven);
        return result;
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_intersection() {
        return vec.intersection(vecOther);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_intersection() {
        var set = listOther.stream().collect(Collectors.toSet());
        var result = new ArrayList<Integer>(size);
        for (Integer i : list) {
            if (set.contains(i)) {
                result.add(i);
            }
        }
        return result;
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_difference() {
        return vec.difference(vecOther);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_difference() {
        var set = listOther.stream().collect(Collectors.toSet());
        var result = new ArrayList<Integer>(size);
        for (Integer i : list) {
            if (!set.contains(i)) {
                result.add(i);
            }
        }
        return result;
    }

    // --- range / slice / compact / loop ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_range_creation() {
        return Vec.range(0, size);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_range_creation() {
        var result = new ArrayList<Integer>(size);
        for (int i = 0; i < size; i++) {
            result.add(i);
        }
        return result;
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_slice_middle() {
        int from = size / 4;
        int to = from + size / 2;
        return vec.slice(from, to);
    }

    @Benchmark
    @NonNull
    public List<Integer> list_sublist_middle() {
        int from = size / 4;
        int to = from + size / 2;
        return new ArrayList<>(list.subList(from, to));
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_compact() {
        return vec.copy().compact();
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_loop_map() {
        return vec.loop((ctx, x) -> ctx.add(x + 1));
    }

    // --- distinct / symmetric difference ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_distinct() {
        return vec.distinct();
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> list_stream_distinct() {
        return list.stream()
                .distinct()
                .toList();
    }

    @Benchmark
    @NonNull
    public Vec<Integer> vec_differenceSymmetric() {
        return vec.differenceSymmetric(vecOther);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings("nullness")
    public List<Integer> list_differenceSymmetric_emulation() {
        var setA = list.stream().collect(Collectors.toSet());
        var setB = listOther.stream().collect(Collectors.toSet());
        var result = new ArrayList<Integer>(size * 2);

        for (Integer i : list) {
            if (!setB.contains(i)) {
                result.add(i);
            }
        }
        for (Integer j : listOther) {
            if (!setA.contains(j)) {
                result.add(j);
            }
        }
        return result;
    }
}

