# Fluent Collections

Fluent, null-safe Java collections — with controlled iteration when Streams fall short.

**Modern API:**

```java
vec(1, 2, 3, 4, 5, 6)
  .filter(n -> n % 2 == 0)
  .map(n -> n * 10)
  .reverse();

// => vec(60, 40, 20)
```

**Reusable lazy pipelines:**

```java
var data = vec("a", "b", "b", "c");

// Define once, run on many outputs
var normalize = pipe(p -> p
  .map(String::toUpperCase)
  .dedupe()); // drop only consecutive duplicates

Vec<String> asVec = normalize.apply(data).toVec();
Unique<String> asUnique = normalize.apply(data).toUnique();
Dict<Integer, String> asDict = normalize.apply(data).toDictIndexed();
```

**loop() — Java’s missing looping primitive**  
Control the iteration when Streams get awkward: lookahead, skip, early stop, and emit 0, 1 or many elements per step — still in a fluent chain.

Example: when the value is `0`, skip the next element — one pass with `loop()`, awkward with Streams (index or mutable state).

```java
vec(1, 0, 2, 3)
  .loop((ctx, x) -> {
    if (x == 0) {
      ctx.skip(1);
    } else {
      ctx.add(x);
    }
  });
// => vec(1, 3)
```

## Why?

- **Fluent & readable** — Direct chains without stream ceremony.
- **Syntactic Sugar** — `vec(1, 2, 3)`, `dict("a", 1)`, `unique(1, 2)`, `range(0, 10)`.
- **Lazy pipelines (Pipe)** — Define a pipeline once, run it on any data; fusion-optimized, no intermediate collections.
- **Stream integration** — `into()` as real `Collector`s: `Vec.into()`, `Unique.into()`, `Dict.into(...)`; plus `stream()` on Vec, Unique, Dict, Pipe.
- **Null safety** — Thoughtful API design + JSpecify; NPEs caught at compile time.
- **Zero dependencies** — Only the JDK; lightweight.
- **`loop()`** — Control abstraction (lookahead, skip, early stop, history) — when Streams don’t fit.

## Usage Examples

### 1. Setup

Import the Sugar class to get the static factory and helper methods. You then get: `vec()`, `unique()`, `dict()`, and `range()`.

```java
import static com.github.thibran.Sugar.*;
```

**When to use what:**

- **Vec** — ordered, duplicates allowed
- **Unique** — ordered, no duplicates
- **Dict** — key/value
- **Pipe** — reusable lazy pipeline (define once, run on many sources); use `pipe(p -> p.filter(...).map(...))` or `Vec#pipe`, `Iter.of(...)`
- **Stream** — parallelism or external APIs that return a Stream

### 2. Vectors (`Vec`)

Wraps `ArrayList`.

```java
var numbers = vec(1, 2, 3, 4, 5);

var result = numbers
    .filter(n -> n % 2 == 0)      // Keep evens
    .map(n -> n * 10)             // Multiply by 10
    .copy().reverse();            // Reverse order (copy first)

// result: [40, 20]
```

**Slicing, flatMap, toVec/toSet:**

```java
var range = Sugar.range(0, 10); // [0, 1, ... 9]

range.take(3);           // [0, 1, 2]
range.drop(n -> n < 5);  // [5, 6, 7, 8, 9]
range.chunk(2);          // [[0, 1], [2, 3], ...]

vec(1, 2).flatMap(x -> vec(x, x * 10));           // => vec(1, 10, 2, 20)
vec(1, 2).flatMapStream(x -> Stream.of(x, x + 1)); // => vec(1, 2, 2, 3)
```

### 3. Dictionaries (`Dict`)

Wraps `LinkedHashMap`. Key/value with insertion order; up to 10 typed pairs in the factory.

```java
// Type-safe creation (inferred as Dict<String, Integer>)
var scores = dict(
    "Alice", 10,
    "Bob", 20,
    "Charlie", 15
);

// Fluid Accessors
int alice = scores.get("Alice");
int dave  = scores.getOr("Dave", 0);

// Transformation
var passed = scores.filter((name, score) -> score >= 15);
```

### 4. Unique Sets (`Unique`)

Wraps `LinkedHashSet`. Keeps insertion order.

```java
var ids = unique(1, 2, 1, 3); // [1, 2, 3]
ids.toggle(3); // Removes 3
ids.toggle(3); // Adds 3 back at the end
```

### 5. Stream integration: `into()`

Standard Java `Collector`s — end any `Stream` with a `Vec`, `Unique`, or `Dict`; no `.toList()` and manual wrap.

```java
// Stream → Vec (order preserved, duplicates allowed)
var vec = Stream.of(1, 2, 3).map(n -> n * 10).collect(Vec.into());

// Stream → Unique (duplicates removed, insertion order)
var unique = Stream.of(1, 2, 2, 3).collect(Unique.into());

// Stream → Dict (via key and value mappers)
var dict = Stream.of("a", "bb", "ccc")
    .collect(Dict.into(s -> s, String::length));
// => dict("a", 1, "bb", 2, "ccc", 3)
```

---

## Advanced: The `loop()` Method

Think of `loop()` as a controlled iterator with write access to the output.

Usually `filter`, `map`, `sort` are enough. Streams become awkward or inefficient when you need: **lookahead parsing**, **skip/consume**, **stateful transforms** without external mutable state, **single-pass rewrite** (emit ≠ consume), or **clean early stop**. `loop()` covers these—one API on `Vec`, `Unique`, `Dict`; full cursor control, still fluent.

```java
var tokens = vec("A", "ESC", "B", "C");

// Logic: If we see "ESC", treat the *next* token as a literal and skip it.
var result = tokens.<String>loop((ctx, token) -> {
    if ("ESC".equals(token)) {
        ctx.peek(1).ifPresent(next -> {
            ctx.add("LITERAL-" + next);
            ctx.skip(1); // Consumes 'B', so it won't be processed next iteration
        });
    } else {
        ctx.add(token);
    }
});

// Result: ["A", "LITERAL-B", "C"]
```

**What you can do inside `loop()`:**

- `ctx.add(item)`: Emit 0, 1, or N items per input.
- `ctx.skip(n)`: Skip upcoming elements.
- `ctx.peek(n)`: Look ahead without moving the cursor.
- `ctx.stop()`: Break the loop immediately.
- `ctx.index()`: Get current iteration index.
- `ctx.history()`: Access elements already added to the result.

## Advanced: Pipelines with `Pipe`

`Pipe` looks like Streams at first glance, but solves a different problem: you define a **reusable**, fusion‑optimized pipeline once and run it on many sources — without extra intermediate collections and without rebuilding the chain every time.

- **Reusable**: build the pipeline once, feed in any `Iterable` later.
- **Fusion‑optimized**: operations are fused into a single pass (no nested Streams, no ad‑hoc collectors).
- **Source‑agnostic**: works with `vec(...)`, `unique(...)`, `Iter.of(...)`, custom `Iterable`s – same steps, different data.

```java
var data = vec("a", "b", "b", "c");

// Define once, choose your output later
var normalize = pipe(p -> p
  .map(String::trim)
  .filter(s -> !s.isEmpty())
  .distinctBy(String::toLowerCase)); // keep first, ignore case duplicates

Vec<String> asVec = normalize.apply(data).toVec();
Unique<String> asUnique = normalize.apply(data).toUnique();
Dict<Integer, String> asDict = normalize.apply(data).toDictIndexed();
```

```java
// Start with a base pipeline definition
Function<Iterable<Integer>, Pipe<Integer>> evens =
    pipe(p -> p.filter(n -> n % 2 == 0));

// Extend it using andThen: multiply by 10 afterwards
Function<Iterable<Integer>, Pipe<Integer>> evensTimes10 =
    evens.andThen(p -> p.map(n -> n * 10));

evens.apply(vec(1, 2, 3, 4)).toVec();        // => vec(2, 4)
evensTimes10.apply(vec(1, 2, 3, 4)).toVec(); // => vec(20, 40)
```

Compared to Streams, you don’t mix **what** happens with **where the data comes from** in a single expression: the pipeline is a value you can reuse, test, and pass around.

## Installation

(Add Maven/Gradle dependency here)

## License

MIT
