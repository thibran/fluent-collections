package com.github.thibran.internal;

import com.github.thibran.Seq;
import com.github.thibran.Vec;
import com.github.thibran.op.Logic;
import com.github.thibran.op.Op;
import com.github.thibran.op.TransformContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.RandomAccess;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * INTERNAL API. Do not rely on for compatibility.
 * <p>
 * Eager and lazy execution engines for fusion-based pipelines.
 * </p>
 */
public final class Engines {

    private Engines() {
    }

    public static <IN, OUT> ArrayList<OUT> runEager(List<IN> source, Op<IN, OUT> op) {
        final ArrayList<OUT> result = new ArrayList<>(source.size());
        final EagerContext<IN, OUT> ctx = new EagerContext<>(source, result);
        final Logic<IN> logic = op.mount(ctx);
        ctx.run(logic);
        if (result.size() < source.size() / 4) {
            result.trimToSize();
        }
        return result;
    }

    /**
     * Runs the pipeline in parallel by partitioning the source, running
     * {@link #runEager} on each partition via {@link ForkJoinPool#commonPool()}
     * (each partition gets its own op state via {@code op.mount(ctx)}), then
     * concatenating results in partition order.
     * <p>
     * For best performance, the source should provide O(1) random access
     * (e.g. {@link ArrayList}, {@link Vec}); otherwise
     * partition iteration may be slow. If the source does not implement
     * {@link RandomAccess}, partitions are materialized into copies so that
     * each partition has O(1) access.
     *
     * @param source the full input list (read-only during execution)
     * @param op     the fused pipeline op (stateful ops like dedupe are partition-local)
     * @return combined result list in partition order
     */
    public static <IN, OUT> List<OUT> runParallel(List<IN> source, Op<IN, OUT> op) {
        if (source.isEmpty()) {
            return new ArrayList<>();
        }
        int n = source.size();
        int processors = Math.max(1, Runtime.getRuntime().availableProcessors());
        int targetPartitions = processors * 2;
        int maxPartitions = 64;
        int partitionCount = Math.min(n, Math.min(targetPartitions, maxPartitions));
        int minChunk = Math.max(1, (n + partitionCount - 1) / partitionCount);

        List<List<IN>> partitions = new ArrayList<>(partitionCount);
        for (int i = 0; i < n; i += minChunk) {
            int to = Math.min(i + minChunk, n);
            List<IN> part = source.subList(i, to);
            if (!(source instanceof RandomAccess)) {
                part = new ArrayList<>(part);
            }
            partitions.add(part);
        }

        List<PartitionTask<IN, OUT>> tasks = new ArrayList<>(partitions.size());
        for (List<IN> part : partitions) {
            tasks.add(new PartitionTask<>(part, op));
        }

        ForkJoinPool pool = ForkJoinPool.commonPool();
        for (PartitionTask<IN, OUT> task : tasks) {
            pool.execute(task);
        }

        int totalSize = 0;
        List<ArrayList<OUT>> parts = new ArrayList<>(tasks.size());
        for (PartitionTask<IN, OUT> task : tasks) {
            ArrayList<OUT> part = task.join();
            parts.add(part);
            totalSize += part.size();
        }

        ArrayList<OUT> result = new ArrayList<>(totalSize);
        for (ArrayList<OUT> part : parts) {
            result.addAll(part);
        }
        return result;
    }

    private static final class EagerContext<IN, OUT> implements TransformContext<IN, OUT> {
        private final List<IN> source;
        private final ArrayList<OUT> result;
        private int idx = 0;
        private boolean stopped = false;
        private int moveDelta = 0;

        EagerContext(List<IN> source, ArrayList<OUT> result) {
            this.source = source;
            this.result = result;
        }

        void run(Logic<IN> logic) {
            if (source instanceof RandomAccess) {
                final int size = source.size();
                for (idx = 0; idx < size; idx++) {
                    if (stopped) {
                        break;
                    }
                    moveDelta = 0;
                    logic.accept(source.get(idx));
                    if (moveDelta != 0) {
                        idx += moveDelta;
                    }
                }
            } else {
                final Iterator<IN> it = source.iterator();
                idx = 0;
                while (it.hasNext()) {
                    if (stopped) {
                        break;
                    }
                    moveDelta = 0;
                    logic.accept(it.next());
                    idx++;
                    if (moveDelta != 0) {
                        for (int s = 0; s < moveDelta && it.hasNext(); s++) {
                            it.next();
                            idx++;
                        }
                    }
                }
            }
            if (logic.requiresCompletion()) {
                logic.complete();
            }
        }

        @Override
        @SuppressWarnings({ "null", "nullness" })
        public void add(@Nullable OUT item) {
            // The pipeline allows null elements; the backing list can store them even
            // though its type parameter is declared without an explicit @Nullable.
            result.add(item);
        }

        @Override
        @SuppressWarnings("nullness")
        public void addAll(@Nullable Iterable<? extends OUT> items) {
            if (items != null) {
                if (items instanceof java.util.Collection<?>) {
                    result.addAll((java.util.Collection<? extends OUT>) items);
                } else {
                    for (OUT item : items) {
                        result.add(item);
                    }
                }
            }
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStopped() {
            return stopped;
        }

        @Override
        public int index() {
            return idx;
        }

        @Override
        public int size() {
            return source.size();
        }

        @Override
        public void move(int delta) {
            moveDelta += delta;
        }

        @Override
        public void seek(int absoluteIndex) {
            moveDelta = (absoluteIndex - 1) - idx;
        }

        @Override
        public void skip(int count) {
            if (count < 0) {
                throw new IllegalArgumentException("Skip count must be non-negative");
            }
            moveDelta += count;
        }

        @Override
        @NonNull
        @SuppressWarnings({ "null", "nullness" })
        public Optional<IN> peek(int steps) {
            int target = idx + steps;
            if (target >= 0 && target < source.size()) {
                return Optional.ofNullable(source.get(target));
            }
            return Optional.empty();
        }

        @Override
        @NonNull
        @SuppressWarnings({ "nullness", "null" })
        public Seq<OUT> history() {
            return Vec.wrap(result);
        }

        @Override
        @NonNull
        @SuppressWarnings({ "null", "nullness" })
        public Optional<OUT> historyLast() {
            return result.isEmpty()
                    ? Optional.empty()
                    : Optional.ofNullable(result.get(result.size() - 1));
        }
    }

    private static final class PartitionTask<IN, OUT> extends RecursiveTask<ArrayList<OUT>> {
        private final List<IN> part;
        private final Op<IN, OUT> op;

        PartitionTask(List<IN> part, Op<IN, OUT> op) {
            this.part = part;
            this.op = op;
        }

        @Override
        protected ArrayList<OUT> compute() {
            return runEager(part, op);
        }
    }

    public static <IN, OUT> Iterator<OUT> runLazy(Iterator<IN> source, Op<IN, OUT> op) {
        return new LazyIterator<>(source, op);
    }

    private static final class LazyIterator<IN, OUT> implements Iterator<OUT> {
        private final Iterator<IN> source;
        private final Logic<IN> logic;
        private final ArrayDeque<OUT> buffer = new ArrayDeque<>(8);

        private boolean stopped = false;
        private int idx = 0;
        private boolean completed = false;

        private final @NonNull TransformContext<IN, OUT> ctx = new TransformContext<IN, OUT>() {
            @Override
            @SuppressWarnings({ "null", "nullness" })
            public void add(@Nullable OUT item) {
                // Lazy pipelines also support null elements; the buffer deque can store
                // them even though its type parameter is declared without @Nullable.
                buffer.add(item);
            }

            @Override
            @SuppressWarnings("nullness")
            public void addAll(@Nullable Iterable<? extends OUT> items) {
                if (items != null) {
                    if (items instanceof java.util.Collection<?>) {
                        buffer.addAll((java.util.Collection<? extends OUT>) items);
                    } else {
                        for (OUT item : items) {
                            buffer.add(item);
                        }
                    }
                }
            }

            @Override
            public void stop() {
                stopped = true;
            }

            @Override
            public boolean isStopped() {
                return stopped;
            }

            @Override
            public int index() {
                return idx;
            }

            @Override
            public int size() {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }

            @Override
            public void move(int delta) {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }

            @Override
            public void seek(int absoluteIndex) {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }

            @Override
            public void skip(int count) {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }

            @Override
            @NonNull
            @SuppressWarnings("nullness")
            public Optional<IN> peek(int steps) {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }

            @Override
            @NonNull
            @SuppressWarnings("nullness")
            public Seq<OUT> history() {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }

            @Override
            @NonNull
            @SuppressWarnings("nullness")
            public Optional<OUT> historyLast() {
                throw new UnsupportedOperationException("Not supported in Lazy Pipe");
            }
        };

        LazyIterator(Iterator<IN> source, Op<IN, OUT> op) {
            this.source = source;
            this.logic = op.mount(ctx);
        }

        @Override
        public boolean hasNext() {
            if (!buffer.isEmpty()) {
                return true;
            }
            if (stopped && completed) {
                return false;
            }

            while (source.hasNext()) {
                if (stopped) {
                    break;
                }
                logic.accept(source.next());
                idx++;
                if (!buffer.isEmpty()) {
                    return true;
                }
            }

            if (!completed) {
                completed = true;
                if (logic.requiresCompletion()) {
                    logic.complete();
                }
                if (!buffer.isEmpty()) {
                    return true;
                }
            }

            return !buffer.isEmpty();
        }

        @Override
        public OUT next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return buffer.poll();
        }
    }
}
