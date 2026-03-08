package com.github.thibran.bench;

import com.github.thibran.Dict;
import com.github.thibran.Seq;
import com.github.thibran.Unique;
import com.github.thibran.Vec;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.IntFunction;

/**
 * Shared data generators for benchmarks.
 */
public final class BenchmarkData {

    private BenchmarkData() {
    }

    @NonNull
    public static Vec<Integer> vecOfRange(int size) {
        var list = new ArrayList<Integer>(size);
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return Vec.of(list);
    }

    @NonNull
    public static Vec<Integer> vecOfRandomInts(int size, long seed, int bound) {
        var random = new Random(seed);
        var list = new ArrayList<Integer>(size);
        for (int i = 0; i < size; i++) {
            list.add(random.nextInt(bound));
        }
        return Vec.of(list);
    }

    @NonNull
    public static <T> Vec<T> vecOfRepeated(int size, @NonNull IntFunction<T> supplier) {
        var list = new ArrayList<T>(size);
        for (int i = 0; i < size; i++) {
            list.add(supplier.apply(i));
        }
        return Vec.of(list);
    }

    @NonNull
    public static Unique<Integer> uniqueOfRange(int size) {
        return vecOfRange(size).toUnique();
    }

    @NonNull
    public static Unique<Integer> uniqueOfRandomInts(int size, long seed, int bound) {
        return vecOfRandomInts(size, seed, bound).toUnique();
    }

    @NonNull
    public static Map<Integer, Integer> hashMapOfRange(int size) {
        var map = new HashMap<Integer, Integer>(size);
        for (int i = 0; i < size; i++) {
            map.put(i, i);
        }
        return map;
    }

    @NonNull
    public static Map<Integer, Integer> linkedHashMapOfRange(int size) {
        var map = new LinkedHashMap<Integer, Integer>(size);
        for (int i = 0; i < size; i++) {
            map.put(i, i);
        }
        return map;
    }

    @NonNull
    public static Dict<Integer, Integer> dictOfRange(int size) {
        return Dict.of(hashMapOfRange(size));
    }

    @NonNull
    public static Dict<Integer, Integer> dictOfRandomInts(int size, long seed, int bound) {
        var random = new Random(seed);
        var map = new LinkedHashMap<Integer, Integer>(size);
        for (int i = 0; i < size; i++) {
            map.put(i, random.nextInt(bound));
        }
        return Dict.of(map);
    }

    @NonNull
    public static List<Integer> arrayListOfRange(int size) {
        var list = new ArrayList<Integer>(size);
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }

    @NonNull
    public static Seq<Integer> seqOfRange(int size) {
        // Vec implements Seq, so we can reuse it as a Seq view
        return Vec.of(arrayListOfRange(size));
    }
}

