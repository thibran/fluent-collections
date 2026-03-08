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
import java.util.function.Function;
import java.util.stream.Stream;

import static com.github.thibran.Sugar.vec;

/**
 * Benchmarks for sequential Pipe pipelines compared to Java Streams.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class PipeBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Vec<Integer> sourceVec;
    private List<Integer> sourceList;

    private Function<Vec<Integer>, Pipe<Integer>> simplePipelineFactory;
    private Function<Vec<Integer>, Pipe<Integer>> statefulPipelineFactory;

    @Setup(Level.Trial)
    public void setup() {
        this.sourceVec = BenchmarkData.vecOfRange(size);
        this.sourceList = BenchmarkData.arrayListOfRange(size);

        // Reusable pipeline: map + filter + flatMap + take
        PipeFactory<Integer, Integer> factory = Iter.pipeFactory();
        this.simplePipelineFactory = v -> factory
                .from(v)
                .map(x -> x + 1)
                .filter(x -> (x & 1) == 0)
                .flatMap(x -> vec(x, x + 1));

        // Stateful pipeline: chunk + windowed (if meaningful with ints)
        PipeFactory<Integer, Integer> statefulFactory = Iter.pipeFactory();
        this.statefulPipelineFactory = v -> statefulFactory
                .from(v)
                .chunk(4)
                .flatMap(chunk -> vec(chunk).map(i -> i * 2))
                .windowed(3)
                .map(window -> vec(window).size());
    }

    // --- Simple pipeline: Pipe vs Stream (single use) ---

    @Benchmark
    @NonNull
    public Vec<Integer> pipe_simple_single_use() {
        Pipe<Integer> pipe = simplePipelineFactory.apply(sourceVec);
        try {
            return pipe.toVec();
        } finally {
            pipe.close();
        }
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> stream_simple_single_use() {
        return sourceList.stream()
                .map(x -> x + 1)
                .filter(x -> (x & 1) == 0)
                .flatMap(x -> Stream.of(x, x + 1))
                .toList();
    }

    // --- Simple pipeline: Pipe vs Stream (re-used definition) ---

    @Benchmark
    @NonNull
    public Vec<Integer> pipe_simple_reuse() {
        // Factory is reused; only source changes
        Pipe<Integer> pipe = simplePipelineFactory.apply(sourceVec);
        try {
            return pipe.toVec();
        } finally {
            pipe.close();
        }
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> stream_simple_reuse() {
        // Streams cannot be reused; pipeline is rebuilt each time
        return sourceList.stream()
                .map(x -> x + 1)
                .filter(x -> (x & 1) == 0)
                .flatMap(x -> Stream.of(x, x + 1))
                .toList();
    }

    // --- Stateful pipeline (chunk + windowed) vs Stream simple map ---

    @Benchmark
    @NonNull
    public Vec<Integer> pipe_stateful_chunk_windowed() {
        Pipe<Integer> pipe = statefulPipelineFactory.apply(sourceVec);
        try {
            return pipe.toVec();
        } finally {
            pipe.close();
        }
    }

    /**
     * Simple map only — not equivalent to pipe_stateful_chunk_windowed (no chunk/windowed).
     * For throughput comparison when the Stream does not implement stateful ops.
     */
    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public List<Integer> stream_simple_map_only() {
        return sourceList.stream()
                .sequential()
                .map(x -> x * 2)
                .toList();
    }
}

