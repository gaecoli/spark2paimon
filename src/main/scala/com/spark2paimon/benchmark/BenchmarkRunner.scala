package com.spark2paimon.benchmark

object BenchmarkRunner {

  val scales: Seq[(String, Long)] = Seq(
    ("100K",          100000L),
    ("1M",          1000000L),
    ("10M",        10000000L),
    ("100M",      100000000L)
  )

  def main(args: Array[String]): Unit = {
    val warehousePath = if (args.nonEmpty) args(0) else "/tmp/paimon-warehouse"

    println("=" * 60)
    println("  Spark -> Paimon Write Benchmark")
    println(s"  Warehouse : $warehousePath")
    println(s"  Scales    : ${scales.map(_._1).mkString(", ")}")
    println("=" * 60)

    val spark = SparkSessionBuilder.build(warehousePath)

    val results = scales.map { case (label, count) =>
      println(s"\n[BENCHMARK] Scale = $label  Rows = $count")
      val df        = DataGenerator.generate(spark, count)
      val tablePath = s"$warehousePath/table_$label"
      val result    = PaimonWriter.write(spark, df, tablePath, count, label)
      spark.catalog.clearCache()
      result
    }

    BenchmarkResult.printReport(results)
    spark.stop()
  }
}
