package com.github.thibran.bench;

import com.github.thibran.Dict;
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

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmarks for core Dict operations compared to standard maps.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 1, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class DictBenchmarks {

    @Param({"1000", "100000"})
    public int size;

    private Dict<Integer, Integer> dict;
    private Map<Integer, Integer> hashMap;
    private Map<Integer, Integer> linkedHashMap;
    private Dict<Integer, Integer> dictWithNulls;
    private Map<Integer, Integer> linkedHashMapWithNulls;

    @Setup(Level.Trial)
    public void setup() {
        dict = BenchmarkData.dictOfRange(size);
        hashMap = BenchmarkData.hashMapOfRange(size);
        linkedHashMap = BenchmarkData.linkedHashMapOfRange(size);
        // For keep() benchmarks: every second value is null
        linkedHashMapWithNulls = new LinkedHashMap<>(size);
        for (int i = 0; i < size; i++) {
            linkedHashMapWithNulls.put(i, (i % 2 == 0) ? i : null);
        }
        dictWithNulls = Dict.of(linkedHashMapWithNulls);
    }

    // --- construction ---

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> dict_construction_from_hashmap() {
        return Dict.of(hashMap);
    }

    @Benchmark
    @NonNull
    public Map<Integer, Integer> hashmap_construction() {
        return new HashMap<>(hashMap);
    }

    // --- get / getOr ---

    @Benchmark
    public int dict_get_existing() {
        int sum = 0;
        for (int i = 0; i < size; i++) {
            Integer value = dict.get(i);
            if (value != null) {
                sum += value;
            }
        }
        return sum;
    }

    @Benchmark
    public int hashmap_get_existing() {
        int sum = 0;
        for (int i = 0; i < size; i++) {
            Integer value = hashMap.get(i);
            if (value != null) {
                sum += value;
            }
        }
        return sum;
    }

    @Benchmark
    public int dict_getOr_default() {
        int sum = 0;
        for (int i = 0; i < size; i++) {
            Integer value = dict.getOr(-1, i + size);
            if (value != null) {
                sum += value;
            }
        }
        return sum;
    }

    @Benchmark
    public int hashmap_getOr_default() {
        int sum = 0;
        for (int i = 0; i < size; i++) {
            sum += hashMap.getOrDefault(i + size, -1);
        }
        return sum;
    }

    // --- put / remove ---

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> dict_put_remove() {
        Dict<Integer, Integer> copy = dict.copy();
        for (int i = 0; i < size; i++) {
            copy.set(i + size, i);
        }
        for (int i = 0; i < size; i++) {
            copy.remove(i);
        }
        return copy;
    }

    @Benchmark
    @NonNull
    public Map<Integer, Integer> hashmap_put_remove() {
        Map<Integer, Integer> copy = new HashMap<>(hashMap);
        for (int i = 0; i < size; i++) {
            copy.put(i + size, i);
        }
        for (int i = 0; i < size; i++) {
            copy.remove(i);
        }
        return copy;
    }

    // --- frequency / sortByKey / sortByValue ---

    @Benchmark
    @NonNull
    public Map<Integer, Long> dict_frequency() {
        return dict.frequency();
    }

    @Benchmark
    @NonNull
    @SuppressWarnings("null")
    public Map<Integer, Long> hashmap_frequency() {
        Map<Integer, Long> frequencies = new LinkedHashMap<>();
        for (Integer value : hashMap.values()) {
            frequencies.merge(value, 1L, Long::sum);
        }
        return frequencies;
    }

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> dict_sortByKey() {
        return dict.sortByKey();
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public Map<Integer, Integer> linkedhashmap_sortByKey() {
        return linkedHashMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(LinkedHashMap::new,
                        (m, e) -> m.put(e.getKey(), e.getValue()),
                        Map::putAll);
    }

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> dict_sortByValue() {
        return dict.sortByValue();
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public Map<Integer, Integer> linkedhashmap_sortByValue() {
        return linkedHashMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .collect(LinkedHashMap::new,
                        (m, e) -> m.put(e.getKey(), e.getValue()),
                        Map::putAll);
    }

    // --- filter / keep / partition (pre-sizing micro-optimizations) ---

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> dict_filter() {
        return dict.filter((k, v) -> (v != null && v % 2 == 0));
    }

    @Benchmark
    @NonNull
    public Map<Integer, Integer> linkedhashmap_filter() {
        Map<Integer, Integer> result = new LinkedHashMap<>(linkedHashMap.size());
        for (Map.Entry<Integer, Integer> e : linkedHashMap.entrySet()) {
            if (e.getValue() != null && e.getValue() % 2 == 0) {
                result.put(e.getKey(), e.getValue());
            }
        }
        return result;
    }

    @Benchmark
    @NonNull
    public Dict<Integer, Integer> dict_keep() {
        return dictWithNulls.keep();
    }

    @Benchmark
    @NonNull
    public Map<Integer, Integer> linkedhashmap_keep() {
        Map<Integer, Integer> result = new LinkedHashMap<>(linkedHashMapWithNulls.size());
        for (Map.Entry<Integer, Integer> e : linkedHashMapWithNulls.entrySet()) {
            if (e.getValue() != null) {
                result.put(e.getKey(), e.getValue());
            }
        }
        return result;
    }

    @Benchmark
    public Dict.Partition<Integer, Integer> dict_partition() {
        return dict.partition((k, v) -> v != null && v % 2 == 0);
    }

    @Benchmark
    @NonNull
    @SuppressWarnings({ "null", "unchecked" })
    public Map<Integer, Integer>[] linkedhashmap_partition() {
        Map<Integer, Integer> matched = new LinkedHashMap<>(linkedHashMap.size() / 2 + 1);
        Map<Integer, Integer> rejected = new LinkedHashMap<>(linkedHashMap.size() / 2 + 1);
        for (Map.Entry<Integer, Integer> e : linkedHashMap.entrySet()) {
            if (e.getValue() != null && e.getValue() % 2 == 0) {
                matched.put(e.getKey(), e.getValue());
            } else {
                rejected.put(e.getKey(), e.getValue());
            }
        }
        return new Map[] { matched, rejected };
    }
}

