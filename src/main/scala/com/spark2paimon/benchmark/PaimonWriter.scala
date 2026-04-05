package com.spark2paimon.benchmark

import org.apache.spark.sql.{DataFrame, SparkSession}

object PaimonWriter {

  def write(
      spark: SparkSession,
      df: DataFrame,
      tablePath: String,
      rowCount: Long,
      label: String
  ): BenchmarkResult = {
    println(s"  -> Writing $rowCount rows to: $tablePath")
    val startMs = System.currentTimeMillis()

    df.write
      .format("paimon")
      .mode("overwrite")
      .option("path", tablePath)
      .save()

    val elapsedMs = System.currentTimeMillis() - startMs
    val result = BenchmarkResult(label, rowCount, elapsedMs)
    println(f"  Done in ${elapsedMs / 1000.0}%.2f s  (${result.rowsPerSec}%.0f rows/s)")
    result
  }
}
