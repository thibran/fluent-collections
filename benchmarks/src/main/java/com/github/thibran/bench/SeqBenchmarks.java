package com.github.thibran.bench;

import com.github.thibran.Dict;
import com.github.thibran.Unique;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Benchmarks for Seq transformations and conversions to other collections.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class SeqBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Vec<Integer> seq;
    private List<Integer> list;

    @Setup(Level.Trial)
    public void setup() {
        this.list = BenchmarkData.arrayListOfRange(size);
        this.seq = Vec.of(list);
    }

    // --- Seq transformations ---

    @Benchmark
    @NonNull
    public Vec<Integer> seq_map_filter() {
        return seq.map(i -> i + 1)
                .filter(i -> (i & 1) == 0);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> list_stream_map_filter() {
        return list.stream()
                .map(i -> i + 1)
                .filter(i -> (i & 1) == 0)
                .toList();
    }

    @Benchmark
    @NonNull
    public Vec<Integer> seq_flatMap() {
        return seq.flatMap(i -> Vec.of(i, i + 1));
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> list_stream_flatMap() {
        return list.stream()
                .flatMap(i -> List.of(i, i + 1).stream())
                .toList();
    }

    // --- Conversions to Vec / Unique / Dict ---

    @Benchmark
    @NonNull
    public Vec<Integer> seq_toVec() {
        return seq.toVec();
    }

    @Benchmark
    @NonNull
    public List<Integer> list_copy_to_arraylist() {
        return new ArrayList<>(list);
    }

    @Benchmark
    @NonNull
    public Unique<Integer> seq_toUnique() {
        return seq.toUnique();
    }

    @Benchmark
    @NonNull
    public Set<Integer> list_to_hashset() {
        return new HashSet<>(list);
    }

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> seq_toDict_indexed() {
        return Dict.indexed(seq);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public Map<Integer, Integer> list_to_linkedhashmap_indexed() {
        return list.stream()
                .collect(Collectors.toMap(
                        i -> i,
                        i -> i,
                        (a, b) -> a,
                        java.util.LinkedHashMap::new
                ));
    }
}

