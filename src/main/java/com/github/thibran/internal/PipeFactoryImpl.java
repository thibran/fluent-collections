package com.github.thibran.internal;

import com.github.thibran.ParPipe;
import com.github.thibran.Pipe;
import com.github.thibran.PipeFactory;
import com.github.thibran.Vec;
import com.github.thibran.op.Op;
import com.github.thibran.op.Ops;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * INTERNAL API. Do not rely on for compatibility.
 */
public final class PipeFactoryImpl<T, R> implements PipeFactory<T, R> {

    private final Op<T, R> op;

    public PipeFactoryImpl(Op<T, R> op) {
        this.op = op;
    }

    @Override
    @NonNull
    public <R2> PipeFactory<T, R2> map(@NonNull Function<? super R, ? extends R2> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R2> fused = op.fuse(Ops.map(mapper));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> filter(@NonNull Predicate<? super R> predicate) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.filter(predicate));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> keep() {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.keepIdentity());
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public <R2> PipeFactory<T, R2> keep(@NonNull Function<? super R, ? extends R2> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R2> fused = op.fuse(Ops.keep(mapper));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public <R2> PipeFactory<T, R2> flatMap(@NonNull Function<? super R, ? extends Iterable<? extends R2>> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R2> fused = op.fuse(Ops.flatMap(mapper));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public <R2> PipeFactory<T, R2> flatMapStream(@NonNull Function<? super R, ? extends Stream<? extends R2>> mapper) {
        @SuppressWarnings("nullness")
        final Op<T, R2> fused = op.fuse(Ops.flatMapStream(mapper));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, Vec<R>> chunk(int size) {
        @SuppressWarnings("nullness")
        final Op<T, Vec<R>> fused = op.fuse(Ops.chunk(size));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, Vec<R>> windowed(int size) {
        @SuppressWarnings("nullness")
        final Op<T, Vec<R>> fused = op.fuse(Ops.windowed(size));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, Vec<R>> windowed(int size, int step) {
        @SuppressWarnings("nullness")
        final Op<T, Vec<R>> fused = op.fuse(Ops.windowed(size, step));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> take(final int n) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.take(n));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> take(final long n) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.take(n));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> take(@NonNull Predicate<? super R> predicate) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.take(predicate));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> drop(final int n) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.drop(n));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> drop(final long n) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.drop(n));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> drop(@NonNull Predicate<? super R> predicate) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.drop(predicate));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> distinct() {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.distinct());
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> distinctBy(@NonNull Function<? super R, ?> keySelector) {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.distinctBy(keySelector));
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public PipeFactory<T, R> dedupe() {
        @SuppressWarnings("nullness")
        final Op<T, R> fused = op.fuse(Ops.dedupe());
        return new PipeFactoryImpl<>(fused);
    }

    @Override
    @NonNull
    public Pipe<R> from(@Nullable Iterable<T> source) {
        Iterator<T> it = source == null ? Collections.emptyIterator() : source.iterator();
        return new PipeImpl<>(it, op, () -> {
        });
    }

    @Override
    @NonNull
    public ParPipe<R> fromParallel(@Nullable Iterable<T> source) {
        List<T> list;
        if (source == null) {
            list = Collections.emptyList();
        } else if (source instanceof List) {
            list = (List<T>) source;
        } else {
            list = Vec.of(source).toList();
        }
        return new ParPipeImpl<>(list, op);
    }
}
