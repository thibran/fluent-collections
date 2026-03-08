package com.github.thibran;

import org.junit.jupiter.api.Test;
import java.util.Map;

import static com.github.thibran.Sugar.*;
import static org.assertj.core.api.Assertions.*;

class DictLoopTest {

    @Test
    void testBasicTransformation() {
        // Swap keys and values, filter value > 1
        var d = dict("A", 1, "B", 2);

        // Hier hilft die Zuweisung an Dict<Integer, String> dem Compiler bei der
        // Inferenz
        Dict<Integer, String> res = d.loop((ctx, e) -> {
            if (e.getValue() > 1) {
                ctx.add(e.getValue(), e.getKey());
            }
        });

        assertThat(res).hasSize(1);
        assertThat(res.get(2)).isEqualTo("B");
    }

    @Test
    void testStop() {
        // Insertion order: A, B, C, D
        var d = dict("A", 1, "B", 2, "C", 3, "D", 4);

        // Explizite Typen <String, Integer> helfen hier
        var res = d.<String, Integer>loop((ctx, e) -> {
            if (e.getKey().equals("C")) {
                ctx.stop();
            } else {
                ctx.add(e.getKey(), e.getValue());
            }
        });

        assertThat(res.keys().toList()).containsExactly("A", "B");
    }

    @Test
    void testHistoryLast() {
        // Accumulate values: Each entry's value becomes sum of self + previous output
        // value
        var d = dict("A", 10, "B", 20, "C", 30);

        // FIX: <String, Integer> explizit angeben!
        // Sonst ist historyLast() ein Optional<Entry<Object, Object>> und .getValue()
        // liefert Object.
        var res = d.<String, Integer>loop((ctx, e) -> {
            int prevSum = ctx.historyLast()
                    .map(Map.Entry::getValue)
                    .orElse(0);

            ctx.add(e.getKey(), e.getValue() + prevSum);
        });

        // A: 10 + 0 = 10
        // B: 20 + 10 = 30
        // C: 30 + 30 = 60
        assertThat(res.values().toList()).containsExactly(10, 30, 60);
    }

    @Test
    void testPeekAndSkip() {
        // Lookahead: If key is "KEY", consume next entry as value
        // Input: "KEY" -> 0, "REAL_VALUE" -> 99, "OTHER" -> 1

        var d = dict(
                "KEY", 0,
                "REAL_VALUE", 99,
                "OTHER", 1);

        // Zuweisung hilft Inferenz
        Dict<String, Integer> res = d.loop((ctx, e) -> {
            if ("KEY".equals(e.getKey())) {
                var next = ctx.peek(1);
                if (next.isPresent()) {
                    // Use the *key* of the next entry as the value for this one (just as a test
                    // logic)
                    // And the *value* of the next entry as the integer value
                    ctx.add(e.getKey(), next.get().getValue());
                    ctx.skip(1); // Skip the "REAL_VALUE" entry
                }
            } else {
                ctx.add(e.getKey(), e.getValue());
            }
        });

        // Result should be:
        // "KEY" -> 99 (stolen from next)
        // "OTHER" -> 1
        // "REAL_VALUE" -> Skipped

        assertThat(res).hasSize(2);
        assertThat(res.get("KEY")).isEqualTo(99);
        assertThat(res.get("OTHER")).isEqualTo(1);
        assertThat(res.containsKey("REAL_VALUE")).isFalse();
    }

    @Test
    void testOverwriteBehavior() {
        // Dict allows overwriting keys (Last Write Wins)
        var d = dict("A", 1, "B", 2);

        var res = d.<String, Integer>loop((ctx, e) -> {
            ctx.add("CONSTANT_KEY", e.getValue());
        });

        // A -> sets CONSTANT_KEY = 1
        // B -> sets CONSTANT_KEY = 2 (Overwrites)
        assertThat(res).hasSize(1);
        assertThat(res.get("CONSTANT_KEY")).isEqualTo(2);
    }
}
