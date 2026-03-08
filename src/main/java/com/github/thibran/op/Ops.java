package com.github.thibran.op;

import com.github.thibran.Vec;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Standard operators for fusion-based pipelines. Method names and overloads
 * align with {@link Vec}.
 */
public final class Ops {

    private Ops() {
    }

    @NonNull
    public static <T> Op<T, T> identity() {
        return ctx -> input -> ctx.add(input);
    }

    @NonNull
    public static <T, R> Op<T, R> map(@NonNull Function<? super T, ? extends R> mapper) {
        return ctx -> input -> ctx.add(mapper.apply(input));
    }

    @NonNull
    public static <T, R> Op<T, R> flatMap(@NonNull Function<? super T, ? extends Iterable<? extends R>> mapper) {
        return ctx -> input -> ctx.addAll(mapper.apply(input));
    }

    @NonNull
    public static <T, R> Op<T, R> flatMapStream(@NonNull Function<? super T, ? extends Stream<? extends R>> mapper) {
        return ctx -> input -> {
            final Stream<? extends R> s = mapper.apply(input);
            if (s != null) {
                for (final Iterator<? extends R> it = s.iterator(); it.hasNext();) {
                    ctx.add(it.next());
                }
            }
        };
    }

    @NonNull
    public static <T> Op<T, T> filter(@NonNull Predicate<? super T> predicate) {
        return ctx -> input -> {
            if (predicate.test(input)) {
                ctx.add(input);
            }
        };
    }

    /**
     * Maps each element and keeps only non-null results.
     * This is the transducer equivalent of a filterMap/keep operation.
     */
    @NonNull
    public static <T, R> Op<T, R> keep(@NonNull Function<? super T, ? extends R> mapper) {
        return ctx -> input -> {
            final R out = mapper.apply(input);
            if (out != null) {
                ctx.add(out);
            }
        };
    }

    /**
     * Optimized variant of {@link #keep(Function)} for the common case where the
     * mapper
     * is {@link Function#identity()}.
     */
    @NonNull
    public static <T> Op<T, T> keepIdentity() {
        return ctx -> input -> {
            if (input != null) {
                ctx.add(input);
            }
        };
    }

    @NonNull
    public static <T> Op<T, T> take(final int n) {
        return take((long) n);
    }

    @NonNull
    public static <T> Op<T, T> take(final long n) {
        return stateful(
                () -> new long[] { 0 },
                (count, ctx, input) -> {
                    if (count[0] < n) {
                        ctx.add(input);
                        count[0]++;
                    }
                    if (count[0] >= n) {
                        ctx.stop();
                    }
                });
    }

    @NonNull
    public static <T> Op<T, T> take(@NonNull Predicate<? super T> predicate) {
        return stateful(
                () -> new boolean[] { true },
                (taking, ctx, input) -> {
                    if (taking[0]) {
                        if (predicate.test(input)) {
                            ctx.add(input);
                        } else {
                            taking[0] = false;
                            ctx.stop();
                        }
                    }
                });
    }

    @NonNull
    public static <T> Op<T, T> drop(final int n) {
        return drop((long) n);
    }

    @NonNull
    public static <T> Op<T, T> drop(final long n) {
        return stateful(
                () -> new long[] { 0 },
                (count, ctx, input) -> {
                    if (count[0] < n) {
                        count[0]++;
                    } else {
                        ctx.add(input);
                    }
                });
    }

    @NonNull
    public static <T> Op<T, T> drop(@NonNull Predicate<? super T> predicate) {
        return stateful(
                () -> new boolean[] { true },
                (dropping, ctx, input) -> {
                    if (dropping[0]) {
                        if (!predicate.test(input)) {
                            dropping[0] = false;
                            ctx.add(input);
                        }
                    } else {
                        ctx.add(input);
                    }
                });
    }

    @NonNull
    public static <T> Op<T, T> distinct() {
        return stateful(
                HashSet::new,
                (set, ctx, input) -> {
                    if (set.add(input)) {
                        ctx.add(input);
                    }
                });
    }

    @NonNull
    public static <T> Op<T, T> distinctBy(@NonNull Function<? super T, ?> keySelector) {
        return stateful(
                () -> new HashSet<>(),
                (seen, ctx, input) -> {
                    if (seen.add(keySelector.apply(input))) {
                        ctx.add(input);
                    }
                });
    }

    /**
     * Removes only consecutive duplicate elements (by
     * {@link Objects#equals(Object, Object)}).
     * Unlike {@link #distinct()}, non-consecutive duplicates are preserved.
     */
    @NonNull
    public static <T> Op<T, T> dedupe() {
        return stateful(
                DedupeState::new,
                (state, ctx, input) -> {
                    if (!state.hasLast || !Objects.equals(state.last, input)) {
                        ctx.add(input);
                        state.last = input;
                        state.hasLast = true;
                    }
                });
    }

    /**
     * Splits the stream into consecutive fixed-size chunks.
     * The last chunk may be smaller if there are not enough elements.
     */
    @NonNull
    public static <T> Op<T, Vec<T>> chunk(final int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Chunk size must be positive");
        }
        return stateful(
                () -> new ArrayList<T>(size),
                (buffer, ctx, input) -> {
                    buffer.add(input);
                    if (buffer.size() == size) {
                        ctx.add(Vec.of(buffer));
                        buffer.clear();
                    }
                },
                (buffer, ctx) -> {
                    if (!buffer.isEmpty()) {
                        ctx.add(Vec.of(buffer));
                    }
                });
    }

    /**
     * Sliding window with default step 1.
     * See {@link #windowed(int, int)} for full semantics.
     */
    @NonNull
    public static <T> Op<T, Vec<T>> windowed(final int size) {
        return windowed(size, 1);
    }

    /**
     * Sliding window: returns overlapping sub-vecs of given size and step.
     * Matches the semantics of {@link Vec#windowed(int, int)}:
     * only full windows are emitted (no partial last window).
     */
    @NonNull
    public static <T> Op<T, Vec<T>> windowed(final int size, final int step) {
        if (size <= 0 || step <= 0) {
            throw new IllegalArgumentException("Size and step must be positive");
        }
        return stateful(
                () -> new ArrayList<T>(size),
                (buffer, ctx, input) -> {
                    buffer.add(input);
                    if (buffer.size() == size) {
                        ctx.add(Vec.of(buffer));
                        if (step >= size) {
                            buffer.clear();
                        } else {
                            // remove first 'step' elements to slide the window
                            buffer.subList(0, Math.min(step, buffer.size())).clear();
                        }
                    }
                });
    }

    @NonNull
    public static <T, R, S> Op<T, R> stateful(
            @NonNull Supplier<S> stateFactory,
            @NonNull StatefulLogic<T, R, S> logic) {
        return stateful(stateFactory, logic, (state, ctx) -> {
        });
    }

    @NonNull
    public static <T, R, S> Op<T, R> stateful(
            @NonNull Supplier<S> stateFactory,
            @NonNull StatefulLogic<T, R, S> logic,
            @NonNull StatefulCompletion<S, R> completion) {
        return ctx -> {
            S state = stateFactory.get();
            return new Logic<T>() {
                @Override
                public void accept(T input) {
                    logic.accept(state, ctx, input);
                }

                @Override
                public void complete() {
                    completion.complete(state, ctx);
                }

                @Override
                public boolean requiresCompletion() {
                    return true;
                }
            };
        };
    }

    /**
     * Stateful logic that receives the current state, context, and input element.
     */
    public interface StatefulLogic<T, R, S> {

        void accept(S state, TransformContext<T, R> ctx, T input);
    }

    /**
     * Completion callback for stateful operations, invoked once when the source
     * is exhausted or iteration is stopped in a normal, non-exceptional way.
     */
    public interface StatefulCompletion<S, R> {

        void complete(S state, TransformContext<?, R> ctx);
    }

    private static final class DedupeState<T> {
        boolean hasLast;
        @SuppressWarnings({ "null", "nullness" })
        T last;
    }
}
