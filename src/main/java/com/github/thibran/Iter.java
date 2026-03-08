package com.github.thibran;

import com.github.thibran.internal.PipeFactoryImpl;
import com.github.thibran.internal.PipeImpl;
import com.github.thibran.op.Op;
import com.github.thibran.op.Ops;
import com.github.thibran.op.TransformContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Entry point for creating lazy, fusion-optimized pipelines.
 * <p>
 * For a reusable pipeline definition (feed data later), use {@link #pipeFactory()} or {@link Sugar#pipe()},
 * then {@link PipeFactory#from(Iterable)}. For a one-shot pipe with data, use {@link #of}.
 * </p>
 */
public final class Iter {

    private Iter() {
    }

    /**
     * Starts a pipeline factory: define steps with {@link PipeFactory#filter}, {@link PipeFactory#map}, etc.,
     * then run on data with {@link PipeFactory#from(Iterable)} or {@link PipeFactory#apply(Iterable)}.
     */
    @NonNull
    public static <T> PipeFactory<T, T> pipeFactory() {
        return new PipeFactoryImpl<>(Ops.identity());
    }

    @NonNull
    public static <T> Pipe<T> of(@NonNull Iterator<T> source) {
        return new PipeImpl<>(source, Ops.identity(), () -> {});
    }

    @NonNull
    @SuppressWarnings({ "null", "nullness" })
    public static <T> Pipe<T> of(@NonNull Iterable<T> source) {
        final Iterator<T> it = source.iterator();
        return of(it);
    }

    @SafeVarargs
    @NonNull
    public static <T> Pipe<T> of(@Nullable T... items) {
        if (items == null) {
            @SuppressWarnings({ "null", "nullness" })
            final Pipe<T> pipe = of(Collections.<T>emptyIterator());
            return pipe;
        }
        @SuppressWarnings({ "null", "nullness" })
        final Pipe<T> pipe = of(Arrays.asList(items).iterator());
        return pipe;
    }

    @NonNull
    public static <T> Pipe<T> generate(@NonNull Supplier<T> supplier) {
        return of(new Iterator<T>() {
            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public T next() {
                return supplier.get();
            }
        });
    }

    @NonNull
    public static <T> Pipe<T> iterate(@Nullable T seed, @NonNull UnaryOperator<T> f) {
        return of(new Iterator<T>() {
            @SuppressWarnings({ "null", "nullness" })
            T current = seed;

            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public T next() {
                T result = current;
                current = f.apply(current);
                return result;
            }
        });
    }

    /**
     * Creates a pipe from a generator operation. The operation receives a tick (null) for each pull and
     * can emit zero or more elements via the context.
     */
    @NonNull
    public static <T> Pipe<T> from(@NonNull Op<Void, T> generatorOp) {
        Iterator<Void> ticker = new Iterator<Void>() {
            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public Void next() {
                return null;
            }
        };
        return new PipeImpl<>(ticker, generatorOp, () -> {});
    }

    /**
     * Convenience for generator-style pipes: the consumer receives the context and can call {@code ctx.add(...)} to emit elements.
     */
    @NonNull
    public static <T> Pipe<T> produce(@NonNull Consumer<TransformContext<Void, T>> generator) {
        return from(ctx -> tick -> generator.accept(ctx));
    }

    @NonNull
    public static Pipe<String> lines(@NonNull Path path) {
        try {
            BufferedReader reader = Files.newBufferedReader(path);
            return new PipeImpl<>(reader.lines().iterator(), Ops.identity(), () -> {
                try {
                    reader.close();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
