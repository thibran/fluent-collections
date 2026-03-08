package com.github.thibran.bench;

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
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Focused benchmarks for cross-cutting optimizations like removeAll fast paths and trimToSize.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class CrosscuttingOptimizationsBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Vec<Integer> vec;
    private List<Integer> listToRemove;
    private Set<Integer> setToRemove;

    @Setup(Level.Trial)
    public void setup() {
        this.vec = BenchmarkData.vecOfRange(size);
        this.listToRemove = new ArrayList<>(BenchmarkData.arrayListOfRange(size / 2));
        this.setToRemove = new HashSet<>(listToRemove);
    }

    // --- Vec.removeAll(Iterable) with List argument (fast path through internal HashSet) ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_removeAll_iterable() {
        Vec<Integer> copy = vec.copy();
        copy.removeAll(listToRemove);
        return copy;
    }

    @Benchmark
    @NonNull
    public List<Integer> list_removeAll_list() {
        List<Integer> copy = new ArrayList<>(vec.toList());
        copy.removeAll(listToRemove);
        return copy;
    }

    // --- Vec.removeAll with Set argument (best case for contains lookups) ---

    @Benchmark
    @NonNull
    public Vec<Integer> vec_removeAll_set() {
        Vec<Integer> copy = vec.copy();
        copy.removeAll(setToRemove);
        return copy;
    }

    @Benchmark
    @NonNull
    public List<Integer> list_removeAll_set() {
        List<Integer> copy = new ArrayList<>(vec.toList());
        copy.removeAll(setToRemove);
        return copy;
    }

    // --- Unique.removeAll(Iterable) to exercise HashSet fast path there as well ---

    @Benchmark
    @NonNull
    public Unique<Integer> unique_removeAll_iterable() {
        Unique<Integer> unique = vec.toUnique();
        Unique<Integer> copy = unique.copy();
        copy.removeAll(listToRemove);
        return copy;
    }
}

