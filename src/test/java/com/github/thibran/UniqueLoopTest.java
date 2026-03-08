package com.github.thibran;

import org.junit.jupiter.api.Test;
import static com.github.thibran.Sugar.*;
import static org.assertj.core.api.Assertions.*;

class UniqueLoopTest {

    @Test
    void testBasicFilterMap() {
        var ids = unique(1, 2, 3, 4);
        // Keep evens, convert to String
        // Hier geben wir <String> explizit an, das ist guter Stil bei loop
        var res = ids.<String>loop((ctx, n) -> {
            if (n % 2 == 0)
                ctx.add("ID-" + n);
        });

        assertThat(res).isInstanceOf(Unique.class);
        assertThat(res).containsExactly("ID-2", "ID-4");
    }

    @Test
    void testStop() {
        var words = unique("A", "B", "STOP", "C");
        // Hier kann der Compiler R=String inferieren, weil 'w' String ist und wir 'w'
        // adden
        var res = words.loop((ctx, w) -> {
            if ("STOP".equals(w))
                ctx.stop();
            else
                ctx.add(w);
        });

        assertThat(res).containsExactly("A", "B");
    }

    @Test
    void testHistoryLast() {
        // Goal: Ensure strictly increasing sequence
        // Input: 1, 3, 2, 5, 4
        // Output: 1, 3, 5

        var nums = unique(1, 3, 2, 5, 4);

        // FIX: <Integer> explizit angeben, damit ctx.historyLast() Optional<Integer>
        // liefert
        var res = nums.<Integer>loop((ctx, n) -> {
            int last = ctx.historyLast().orElse(Integer.MIN_VALUE);
            if (n > last) {
                ctx.add(n);
            }
        });

        assertThat(res).containsExactly(1, 3, 5);
    }

    @Test
    void testPeekAndSkip() {
        // Scenario: A "SKIP" token causes the *next* element to be ignored
        var tokens = unique("A", "SKIP", "B", "C");

        // Auch hier hilft <String> der Lesbarkeit und Sicherheit
        var res = tokens.<String>loop((ctx, token) -> {
            if ("SKIP".equals(token)) {
                // Verify we can see 'B'
                assertThat(ctx.peek(1)).contains("B");
                ctx.skip(1); // Skip 'B'
            } else {
                ctx.add(token);
            }
        });

        assertThat(res).containsExactly("A", "C");
    }

    @Test
    void testUniquenessPreserved() {
        // If the loop emits duplicates, Unique should absorb them
        var nums = unique(1, 2, 3);
        var res = nums.<String>loop((ctx, n) -> {
            ctx.add("X"); // Emit same value for everyone
        });

        assertThat(res).hasSize(1).containsExactly("X");
    }
}
