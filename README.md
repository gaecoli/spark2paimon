# spark2paimon

Benchmark project for testing **Apache Spark 3.3.4** writing data to **Apache Paimon** at multiple scales: **100K → 1M → 10M → 100M** rows.

## Tech Stack

| Component | Version |
|---|---|
| Apache Spark | 3.3.4 |
| Apache Paimon | 0.8.2 |
| Scala | 2.12.17 |
| Java | 8 / 11 |
| Build Tool | Maven |

## Project Structure

```
spark2paimon/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/scala/com/spark2paimon/benchmark/
    │   ├── BenchmarkRunner.scala      # Main entry point
    │   ├── BenchmarkResult.scala      # Result model & ASCII report
    │   ├── DataGenerator.scala        # Synthetic data generator
    │   ├── PaimonWriter.scala         # Paimon write + timing
    │   └── SparkSessionBuilder.scala  # SparkSession + Paimon catalog
    └── test/scala/com/spark2paimon/benchmark/
        └── BenchmarkSmallTest.scala   # Local unit tests (no cluster needed)
```

## Quick Start

### 1. Build

```bash
mvn clean package -DskipTests
```

Output: `target/spark2paimon-1.0-SNAPSHOT-jar-with-dependencies.jar`

### 2. Run (local mode)

```bash
spark-submit \
  --class com.spark2paimon.benchmark.BenchmarkRunner \
  --master local[*] \
  target/spark2paimon-1.0-SNAPSHOT-jar-with-dependencies.jar \
  /tmp/paimon-warehouse
```

### 3. Run (YARN / Kubernetes cluster)

```bash
spark-submit \
  --class com.spark2paimon.benchmark.BenchmarkRunner \
  --master yarn \
  --deploy-mode cluster \
  --num-executors 4 \
  --executor-cores 4 \
  --executor-memory 8g \
  target/spark2paimon-1.0-SNAPSHOT-jar-with-dependencies.jar \
  hdfs:///user/paimon-warehouse
```

## Data Schema

Each generated row contains:

| Column | Type | Description |
|---|---|---|
| id | BIGINT | Sequential row id |
| name | STRING | "name_\<id\>" |
| age | INT | id % 100 |
| score | DOUBLE | Random 0..1000 |
| ts | TIMESTAMP | Write timestamp |
| dt | STRING | Partition date "2024-01-01" |

## Benchmark Output Example

```
============================================================
  Spark -> Paimon Write Benchmark
  Warehouse : /tmp/paimon-warehouse
  Scales    : 100K, 1M, 10M, 100M
============================================================

[BENCHMARK] Scale = 100K  Rows = 100000
  -> Writing 100000 rows to: /tmp/paimon-warehouse/table_100K
  Done in 3.21 s  (31153 rows/s)

[BENCHMARK] Scale = 1M  Rows = 1000000
  -> Writing 1000000 rows to: /tmp/paimon-warehouse/table_1M
  Done in 12.45 s  (80321 rows/s)

...

╔════════════╦══════════════╦════════════╦═══════════════╦════════════════╗
║              Spark -> Paimon Write Benchmark Report                     ║
╠════════════╦══════════════╦════════════╦═══════════════╦════════════════╣
║ Scale      ║ Rows Written ║ Time (s)   ║ Rows/sec      ║ Est. MB/s      ║
╠════════════╬══════════════╬════════════╬═══════════════╬════════════════╣
║ 100K       ║      100,000 ║       3.21 ║        31,153 ║           2.97 ║
║ 1M         ║    1,000,000 ║      12.45 ║        80,321 ║           7.66 ║
║ 10M        ║   10,000,000 ║      58.32 ║       171,456 ║          16.35 ║
║ 100M       ║  100,000,000 ║     423.10 ║       236,318 ║          22.54 ║
╚════════════╩══════════════╩════════════╩═══════════════╩════════════════╝
```

## Run Unit Tests

```bash
mvn test
```

Tests run locally with `local[2]` Spark mode — no cluster required.

## Notes

- Each scale writes to a separate Paimon table path (`table_100K`, `table_1M`, etc.).
- Write mode is `overwrite` — safe to re-run.
- `spark.catalog.clearCache()` is called between runs for independent timing.
- Estimated MB/s assumes ~100 bytes per serialized row.