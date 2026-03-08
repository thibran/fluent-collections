package com.github.thibran;

import org.junit.jupiter.api.Test;
import static com.github.thibran.Sugar.*;
import static org.assertj.core.api.Assertions.*;

class VecLoopTest {

    @Test
    void testSimpleFilterMap() {
        var nums = vec(1, 2, 3, 4);
        var res = nums.loop((ctx, n) -> {
            if (n % 2 == 0)
                ctx.add(n * 10);
        });
        assertThat(res).containsExactly(20, 40);
    }

    @Test
    void testStop() {
        var nums = vec(1, 2, 3, 4);
        var res = nums.loop((ctx, n) -> {
            if (n == 3)
                ctx.stop();
            else
                ctx.add(n);
        });
        assertThat(res).containsExactly(1, 2);
    }

    @Test
    void testHistoryLookback() {
        // Deduplicate consecutive items
        var nums = vec(1, 1, 2, 1, 3, 3);
        var res = nums.loop((ctx, n) -> {
            if (ctx.historyLast().isEmpty() || !ctx.historyLast().get().equals(n)) {
                ctx.add(n);
            }
        });
        assertThat(res).containsExactly(1, 2, 1, 3);
    }

    @Test
    void testPeekAndSkip() {
        // Parser Logic: Treat "ESC" as escape for next char
        var tokens = vec("A", "ESC", "B", "C");

        var res = tokens.<String>loop((ctx, token) -> {
            if ("ESC".equals(token)) {
                var next = ctx.peek(1);
                if (next.isPresent()) {
                    ctx.add("LITERAL-" + next.get());
                    ctx.skip(1); // Skip the 'B' because we consumed it via peek
                }
            } else {
                ctx.add(token);
            }
        });

        assertThat(res).containsExactly("A", "LITERAL-B", "C");
    }
}
