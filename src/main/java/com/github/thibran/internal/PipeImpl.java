package com.github.thibran.internal;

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
 * Default implementation of {@link Pipe}; drives the fused pipeline and materializes to Vec/Unique/List.
 * </p>
 */
public final class PipeImpl<IN, OUT> implements Pipe<OUT> {

    private final Iterator<IN> source;
    private final Op<IN, OUT> currentOp;
    private final Runnable closeHandler;

    public PipeImpl(Iterator<IN> source, Op<IN, OUT> op, Runnable closeHandler) {
        this.source = source;
        this.currentOp = op;
        this.closeHandler = closeHandler;
    }

    @Override
    @NonNull
    public <R> Pipe<R> transform(@NonNull Op<OUT, R> op) {
        return new PipeImpl<>(source, currentOp.fuse(op), closeHandler);
    }

    @Override
    public Iterator<OUT> iterator() {
        return Engines.runLazy(source, currentOp);
    }

    /** Initial capacity when draining lazy pipe to list; avoids early resizes (cf. ArrayList default 10). */
    private static final int DEFAULT_DRAIN_CAPACITY = 16;

    @Override
    @NonNull
    public Vec<OUT> toVec() {
        ArrayList<OUT> list = new ArrayList<>(DEFAULT_DRAIN_CAPACITY);
        Iterator<OUT> iter = iterator();
        while (iter.hasNext()) {
            list.add(iter.next());
        }
        close();
        return Vec.wrap(list);
    }

    @Override
    @NonNull
    public Unique<OUT> toUnique() {
        Unique<OUT> u = Unique.of();
        Iterator<OUT> iter = iterator();
        while (iter.hasNext()) {
            u.add(iter.next());
        }
        close();
        return u;
    }

    @Override
    @NonNull
    public List<OUT> toList() {
        ArrayList<OUT> list = new ArrayList<>(DEFAULT_DRAIN_CAPACITY);
        Iterator<OUT> iter = iterator();
        while (iter.hasNext()) {
            list.add(iter.next());
        }
        close();
        return list;
    }

    @Override
    public void close() {
        closeHandler.run();
    }
}
