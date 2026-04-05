package com.spark2paimon.benchmark

import org.apache.spark.sql.SparkSession
import org.scalatest.BeforeAndAfterAll
import org.scalatest.funsuite.AnyFunSuite

class BenchmarkSmallTest extends AnyFunSuite with BeforeAndAfterAll {

  private var spark: SparkSession = _

  override def beforeAll(): Unit = {
    spark = SparkSession.builder()
      .appName("BenchmarkSmallTest")
      .master("local[2]")
      .config("spark.sql.shuffle.partitions", "2")
      .getOrCreate()
  }

  override def afterAll(): Unit = {
    if (spark != null) spark.stop()
  }

  test("DataGenerator - generates correct row count (1000 rows)") {
    val df = DataGenerator.generate(spark, 1000L)
    assert(df.count() === 1000L)
  }

  test("DataGenerator - generates correct row count (10000 rows)") {
    val df = DataGenerator.generate(spark, 10000L)
    assert(df.count() === 10000L)
  }

  test("DataGenerator - schema has all required columns") {
    val df     = DataGenerator.generate(spark, 10L)
    val fields = df.schema.fieldNames.toSet
    assert(fields.contains("id"),    "missing column: id")
    assert(fields.contains("name"),  "missing column: name")
    assert(fields.contains("age"),   "missing column: age")
    assert(fields.contains("score"), "missing column: score")
    assert(fields.contains("ts"),    "missing column: ts")
    assert(fields.contains("dt"),    "missing column: dt")
  }

  test("DataGenerator - name column starts with 'name_'") {
    val df  = DataGenerator.generate(spark, 5L)
    val row = df.select("name").first().getString(0)
    assert(row.startsWith("name_"), s"Expected name to start with 'name_', got: $row")
  }

  test("DataGenerator - age column is in range [0, 99]") {
    import spark.implicits._
    val ages = DataGenerator.generate(spark, 200L).select("age").as[Int].collect()
    assert(ages.forall(a => a >= 0 && a < 100), "age should be in [0, 99]")
  }

  test("BenchmarkResult - rowsPerSec is calculated correctly") {
    val r = BenchmarkResult("1K", 1000L, 500L)
    assert(math.abs(r.rowsPerSec - 2000.0) < 0.001)
  }

  test("BenchmarkResult - rowsPerSec handles zero elapsed time safely") {
    val r = BenchmarkResult("1K", 1000L, 0L)
    assert(r.rowsPerSec >= 0.0)
  }

  test("BenchmarkResult - estMBps is positive") {
    val r = BenchmarkResult("1M", 1000000L, 5000L)
    assert(r.estMBps > 0.0)
  }

  test("BenchmarkResult - printReport does not throw for empty list") {
    BenchmarkResult.printReport(Seq.empty)
  }

  test("BenchmarkResult - printReport does not throw for non-empty results") {
    val results = Seq(
      BenchmarkResult("100K", 100000L,  3210L),
      BenchmarkResult("1M",   1000000L, 12450L)
    )
    BenchmarkResult.printReport(results)
  }
}
