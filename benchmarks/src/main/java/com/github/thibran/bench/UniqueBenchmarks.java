package com.github.thibran.bench;

import com.github.thibran.Unique;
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

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmarks for core Unique operations compared to standard sets.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class UniqueBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Unique<Integer> uniqueA;
    private Unique<Integer> uniqueB;
    private Set<Integer> setA;
    private Set<Integer> setB;

    @Setup(Level.Trial)
    public void setup() {
        uniqueA = BenchmarkData.uniqueOfRange(size);
        uniqueB = BenchmarkData.uniqueOfRandomInts(size, 42L, size * 2);

        setA = new HashSet<>(BenchmarkData.arrayListOfRange(size));
        setB = new HashSet<>(BenchmarkData.arrayListOfRange(size));
    }

    // --- add / remove / contains ---

    @Benchmark
    @NonNull
    public Unique<Integer> unique_add() {
        final Unique<Integer> copy = uniqueA.copy();
        for (int i = 0; i < size; i++) {
            copy.add(i + size);
        }
        return copy;
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_add() {
        final Set<Integer> copy = new HashSet<>(setA);
        for (int i = 0; i < size; i++) {
            copy.add(i + size);
        }
        return copy;
    }

    @Benchmark
    public boolean unique_contains() {
        boolean result = false;
        for (int i = 0; i < size; i++) {
            result ^= uniqueA.contains(i);
        }
        return result;
    }

    @Benchmark
    public boolean set_contains() {
        boolean result = false;
        for (int i = 0; i < size; i++) {
            result ^= setA.contains(i);
        }
        return result;
    }

    // --- addAll / removeAll ---

    @Benchmark
    @NonNull
    public Unique<Integer> unique_addAll() {
        final Unique<Integer> copy = uniqueA.copy();
        copy.addAll(uniqueB);
        return copy;
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_addAll() {
        final Set<Integer> copy = new HashSet<>(setA);
        copy.addAll(setB);
        return copy;
    }

    @Benchmark
    @NonNull
    public Unique<Integer> unique_removeAll() {
        final Unique<Integer> copy = uniqueA.copy();
        copy.removeAll(uniqueB);
        return copy;
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_removeAll() {
        final Set<Integer> copy = new HashSet<>(setA);
        copy.removeAll(setB);
        return copy;
    }

    // --- union / intersection / difference / symmetric difference ---

    @Benchmark
    @NonNull
    public Unique<Integer> unique_union() {
        return uniqueA.union(uniqueB);
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_union() {
        final Set<Integer> copy = new HashSet<>(setA);
        copy.addAll(setB);
        return copy;
    }

    @Benchmark
    @NonNull
    public Unique<Integer> unique_intersection() {
        return uniqueA.intersection(uniqueB);
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_intersection() {
        final Set<Integer> copy = new HashSet<>(setA);
        copy.retainAll(setB);
        return copy;
    }

    @Benchmark
    @NonNull
    public Unique<Integer> unique_difference() {
        return uniqueA.difference(uniqueB);
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_difference() {
        final Set<Integer> copy = new HashSet<>(setA);
        copy.removeAll(setB);
        return copy;
    }

    @Benchmark
    @NonNull
    public Unique<Integer> unique_symmetricDifference() {
        return uniqueA.differenceSymmetric(uniqueB);
    }

    @Benchmark
    @NonNull
    public Set<Integer> set_symmetricDifference() {
        final Set<Integer> onlyA = new HashSet<>(setA);
        onlyA.removeAll(setB);
        final Set<Integer> onlyB = new HashSet<>(setB);
        onlyB.removeAll(setA);
        onlyA.addAll(onlyB);
        return onlyA;
    }
}

