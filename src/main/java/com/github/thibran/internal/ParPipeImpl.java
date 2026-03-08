package com.github.thibran.internal;

import com.github.thibran.ParPipe;
import com.github.thibran.Pipe;
import com.github.thibran.Unique;
import com.github.thibran.Vec;
import com.github.thibran.op.Op;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * INTERNAL API. Do not rely on for compatibility.
 * <p>
 * Implements {@link ParPipe}; runs the pipeline in parallel on first consumption
 * and caches the result for subsequent iterations.
 * </p>
 */
public final class ParPipeImpl<IN, OUT> implements ParPipe<OUT> {

    private final List<IN> source;
    private final Op<IN, OUT> op;
    private final Object lock = new Object();
    private volatile List<OUT> resultCache = null;

    public ParPipeImpl(List<IN> source, Op<IN, OUT> op) {
        this.source = source;
        this.op = op;
    }

    private List<OUT> ensureComputed() {
        List<OUT> r = resultCache;
        if (r != null) {
            return r;
        }
        synchronized (lock) {
            r = resultCache;
            if (r != null) {
                return r;
            }
            r = Engines.runParallel(source, op);
            resultCache = r;
            return r;
        }
    }

    @Override
    @NonNull
    public Pipe<OUT> toPipe() {
        return this;
    }

    @Override
    @NonNull
    public <R> Pipe<R> transform(@NonNull Op<OUT, R> nextOp) {
        return new PipeImpl<>(iterator(), nextOp, () -> {});
    }

    @Override
    public Iterator<OUT> iterator() {
        return ensureComputed().iterator();
    }

    @Override
    @NonNull
    public Vec<OUT> toVec() {
        return Vec.of(ensureComputed());
    }

    @Override
    @NonNull
    public Unique<OUT> toUnique() {
        Unique<OUT> u = Unique.of();
        for (OUT item : ensureComputed()) {
            u.add(item);
        }
        return u;
    }

    @Override
    @NonNull
    public List<OUT> toList() {
        return new ArrayList<>(ensureComputed());
    }

    @Override
    public void close() {
        // No resource to release; result cache is kept for reuse
    }
}
