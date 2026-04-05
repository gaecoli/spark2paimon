package com.spark2paimon.benchmark

import org.apache.spark.sql.SparkSession

object SparkSessionBuilder {

  /**
   * Build a SparkSession configured with Paimon catalog.
   *
   * @param warehousePath local or HDFS path for Paimon warehouse
   * @param local         if true, run in local[*] mode (for testing)
   */
  def build(warehousePath: String, local: Boolean = false): SparkSession = {
    val builder = SparkSession.builder()
      .appName("Spark2Paimon-Benchmark")
      .config("spark.sql.catalog.paimon", "org.apache.paimon.spark.SparkCatalog")
      .config("spark.sql.catalog.paimon.warehouse", warehousePath)
      .config(
        "spark.sql.extensions",
        "org.apache.paimon.spark.extensions.PaimonSparkSessionExtensions"
      )
      .config("spark.sql.adaptive.enabled", "true")
      .config("spark.serializer", "org.apache.spark.serializer.KryoSerializer")

    if (local) builder.master("local[*]")

    builder.getOrCreate()
  }
}