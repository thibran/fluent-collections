package com.github.thibran.op;

import com.github.thibran.Seq;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.RandomAccess;

/**
 * A single transformation step in a fusion-based pipeline. Operators can be
 * fused via {@link #fuse}
 * so that no intermediate iterators or collections are created between steps.
 *
 * @param <IN>  input element type
 * @param <OUT> output element type
 */
@FunctionalInterface
public interface Op<IN, OUT> {

    @NonNull
    Logic<IN> mount(@NonNull TransformContext<IN, OUT> downstream);

    @NonNull
    default <NEXT> Op<IN, NEXT> fuse(@NonNull Op<OUT, NEXT> nextOp) {
        return downstream -> {
            @SuppressWarnings("unchecked")
            TransformContext<OUT, NEXT> castDownstream = (TransformContext<OUT, NEXT>) downstream;
            Logic<OUT> nextLogic = nextOp.mount(castDownstream);

            TransformContext<IN, OUT> bridge = new TransformContext<IN, OUT>() {
                @Override
                @SuppressWarnings({ "null", "nullness" })
                public void add(@Nullable OUT item) {
                    // Pipelines allow null values; downstream logic can handle them, even
                    // though its generic parameter is not explicitly annotated as @Nullable.
                    nextLogic.accept(item);
                }

                @Override
                @SuppressWarnings({ "nullness", "unchecked" })
                public void addAll(@Nullable Iterable<? extends OUT> items) {
                    if (items != null) {
                        if (items instanceof List<?> list && list instanceof RandomAccess) {
                            for (int i = 0, n = list.size(); i < n; i++) {
                                nextLogic.accept((OUT) list.get(i));
                            }
                        } else {
                            for (OUT item : items) {
                                nextLogic.accept(item);
                            }
                        }
                    }
                }

                @Override
                public void stop() {
                    downstream.stop();
                }

                @Override
                public boolean isStopped() {
                    return downstream.isStopped();
                }

                @Override
                public int index() {
                    return downstream.index();
                }

                @Override
                public int size() {
                    return downstream.size();
                }

                @Override
                public void move(int delta) {
                    downstream.move(delta);
                }

                @Override
                public void seek(int absoluteIndex) {
                    downstream.seek(absoluteIndex);
                }

                @Override
                public void skip(int count) {
                    downstream.skip(count);
                }

                @Override
                @SuppressWarnings("unchecked")
                @NonNull
                public Optional<IN> peek(int steps) {
                    return (Optional<IN>) (Optional<?>) downstream.peek(steps);
                }

                @Override
                @SuppressWarnings("unchecked")
                @NonNull
                public Seq<OUT> history() {
                    return (Seq<OUT>) downstream.history();
                }

                @Override
                @SuppressWarnings("unchecked")
                @NonNull
                public Optional<OUT> historyLast() {
                    return (Optional<OUT>) downstream.historyLast();
                }
            };

            Logic<IN> thisLogic = Op.this.mount(bridge);

            return new Logic<IN>() {
                @Override
                public void accept(IN input) {
                    thisLogic.accept(input);
                }

                @Override
                public void complete() {
                    thisLogic.complete();
                    nextLogic.complete();
                }

                @Override
                public boolean requiresCompletion() {
                    return thisLogic.requiresCompletion() || nextLogic.requiresCompletion();
                }
            };
        };
    }
}
