package com.github.thibran.bench;

import com.github.thibran.internal.Engines;
import com.github.thibran.op.Op;
import com.github.thibran.op.Ops;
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

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Focused microbenchmarks for {@link Engines#runEager(java.util.List, Op)} and
 * {@link Engines#runParallel(java.util.List, Op)} with simple map/filter pipelines.
 * <p>
 * These benchmarks are primarily intended to track the impact of internal changes
 * to partitioning, task structure, and Vec/Op hot paths over time.
 * </p>
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class EnginesRunParallelBenchmarks {

    @Param({"10000", "1000000"})
    public int size;

    private List<Integer> list;
    private Op<Integer, Integer> mapOp;
    private Op<Integer, Integer> mapFilterOp;

    @Setup(Level.Trial)
    public void setup() {
        this.list = BenchmarkData.arrayListOfRange(size);
        this.mapOp = Ops.map(x -> x + 1);
        // Simple fused map + filter pipeline to exercise state passing through fuse()
        this.mapFilterOp = mapOp.fuse(Ops.filter(x -> (x & 1) == 0));
    }

    // --- map only ---

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> engines_runEager_map() {
        return Engines.runEager(list, mapOp);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> engines_runParallel_map() {
        return Engines.runParallel(list, mapOp);
    }

    // --- map + filter fused ---

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> engines_runEager_map_filter() {
        return Engines.runEager(list, mapFilterOp);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> engines_runParallel_map_filter() {
        return Engines.runParallel(list, mapFilterOp);
    }
}

