package com.github.thibran.bench;

import com.github.thibran.Vec;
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

import java.util.concurrent.TimeUnit;

/**
 * Microbenchmarks for {@link Vec#containsAny(Iterable)} to measure the heuristic
 * that decides, ob ueber das Vec oder ueber das andere Iterable iteriert wird.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class VecContainsAnyBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Vec<Integer> vec;
    private Vec<Integer> smallSubset;
    private Vec<Integer> largeSuperset;

    @Setup(Level.Trial)
    public void setup() {
        this.vec = BenchmarkData.vecOfRange(size);
        // deutlich kleiner als vec: triggert Pfad "ueber items iterieren"
        this.smallSubset = Vec.range(0, Math.max(1, size / 10));
        // deutlich groesser als vec: triggert Pfad "ueber vec iterieren"
        this.largeSuperset = Vec.range(0, size * 2);
    }

    // Heuristik-Fall: items.size() << delegate.size()
    @Benchmark
    public boolean vec_containsAny_smallSubset() {
        return vec.containsAny(smallSubset);
    }

    // Heuristik-Fall: items.size() >> delegate.size()
    @Benchmark
    public boolean vec_containsAny_largeSuperset() {
        return vec.containsAny(largeSuperset);
    }
}

