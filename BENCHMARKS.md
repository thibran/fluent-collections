### Benchmarks for `fluent-collections`

This project contains a dedicated Gradle subproject `benchmarks` with JMH-based microbenchmarks
for the core types `Vec`, `Unique`, `Dict`, `Seq`, `Pipe` and `ParPipe`.

#### Running the benchmarks

- From the project root, run all benchmarks:

  ```bash
  ./gradlew :benchmarks:jmh
  ```

- To run a single benchmark class, use the `-Djmh.includes` system property:

  ```bash
  ./gradlew :benchmarks:jmh -Djmh.includes='VecBenchmarks'
  ```

- Default JMH settings (in all benchmark classes): 1 warmup × 1 s, 2 measurement × 1 s, 1 fork.
  A full run of all benchmarks should finish in roughly 10 minutes. For stricter baselines
  you can override via `-Djmh.argLine`, e.g. `-Djmh.argLine='-wi 3 -i 5 -f 2'`.

JMH prints detailed results (throughput, score/error, percentiles) to the console.

#### What is covered

- **VecBenchmarks**: `map`, `filter`, `flatMap`, `take`, `drop`, `removeAll`, `intersection`,
  `difference`, `range`, `slice`, `compact`, and `loop`-style transformations, compared to
  `ArrayList` plus manual loops or Java Streams.
- **UniqueBenchmarks**: `add`, `remove`, `contains`, `addAll`, `removeAll`, `union`,
  `intersection`, `difference`, and `differenceSymmetric` versus `HashSet`/`LinkedHashSet`.
- **DictBenchmarks**: construction (`of`), `get`, `getOr`, `put`, `remove`, `frequency`,
  `sortByKey`, and `sortByValue` versus `HashMap`/`LinkedHashMap`.
- **SeqBenchmarks**: `map`, `filter`, `flatMap` and conversions to `Vec`, `Unique`, and `Dict`,
  compared to idiomatic Java collections and streams.
- **PipeBenchmarks**: reusable `Pipe` pipelines (including stateful ops such as `chunk` and
  `windowed`) versus equivalent sequential `Stream` pipelines for both single-use and re-use
  scenarios.
- **ParPipeBenchmarks**: pure `map`/`filter`/`flatMap` and `dedupe` pipelines using `ParPipe`
  compared to `parallelStream()`, across different input sizes.
- **CrosscuttingOptimizationsBenchmarks**: focused on `removeAll` fast paths and related
  optimizations in `Vec` and `Unique`.

#### Baselines and performance expectations

The initial benchmark results serve as a qualitative baseline:

- `Vec`/`Unique`/`Dict` should be at least competitive with, and often faster than, equivalent
  operations on `ArrayList`/`HashSet`/`HashMap` for typical workloads.
- `Pipe` pipelines are expected to be on par with or faster than equivalent `Stream` pipelines,
  especially when the same pipeline is reused across multiple sources.
- `ParPipe` should be competitive with `parallelStream()` for large inputs and CPU-bound workloads;
  for small inputs, parallel overhead can dominate for both approaches.

When changing core algorithms, run the benchmarks and compare results against previous runs to
catch regressions or unexpected shifts in performance characteristics.

