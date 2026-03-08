package com.github.thibran.bench;

import com.github.thibran.Iter;
import com.github.thibran.Pipe;
import com.github.thibran.PipeFactory;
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

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static com.github.thibran.Sugar.vec;

/**
 * Benchmarks for ParPipe versus Java parallel streams.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class ParPipeBenchmarks {

    @Param({"10000", "1000000"})
    public int size;

    private Vec<Integer> sourceVec;
    private List<Integer> sourceList;

    private PipeFactory<Integer, Integer> parFactory;

    @Setup(Level.Trial)
    public void setup() {
        this.sourceVec = BenchmarkData.vecOfRange(size);
        this.sourceList = BenchmarkData.arrayListOfRange(size);
        this.parFactory = Iter.pipeFactory();
    }

    // --- Parallel pure map/filter pipeline ---

    @Benchmark
    @NonNull
    public Vec<Integer> parpipe_map_filter_flatmap() {
        // fromParallel() returns ParPipe; .map()/.filter()/.flatMap() return Pipe (sequential tail)
        Pipe<Integer> pipe = parFactory
                .fromParallel(sourceVec)
                .map(x -> x + 1)
                .filter(x -> (x & 1) == 0)
                .flatMap(x -> vec(x, x + 1));
        try {
            return pipe.toVec();
        } finally {
            pipe.close();
        }
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> parallelstream_map_filter_flatmap() {
        return sourceList.parallelStream()
                .map(x -> x + 1)
                .filter(x -> (x & 1) == 0)
                .flatMap(x -> Stream.of(x, x + 1))
                .toList();
    }

    // --- Parallel pipeline with partition-local stateful op (dedupe) ---

    @Benchmark
    @NonNull
    public Vec<Integer> parpipe_dedupe() {
        // fromParallel() returns ParPipe; .dedupe() returns Pipe (sequential tail)
        Pipe<Integer> pipe = parFactory
                .fromParallel(sourceVec)
                .dedupe();
        try {
            return pipe.toVec();
        } finally {
            pipe.close();
        }
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> parallelstream_distinct() {
        return sourceList.parallelStream()
                .distinct()
                .toList();
    }
}

