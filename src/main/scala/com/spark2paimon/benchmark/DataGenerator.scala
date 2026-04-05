package com.spark2paimon.benchmark

import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types._

object DataGenerator {

  def generate(spark: SparkSession, count: Long): DataFrame = {
    spark.range(count)
      .toDF("id")
      .withColumn("name",  concat(lit("name_"), col("id")))
      .withColumn("age",   (col("id") % 100).cast(IntegerType))
      .withColumn("score", (rand() * 1000).cast(DoubleType))
      .withColumn("ts",    current_timestamp())
      .withColumn("dt",    lit("2024-01-01"))
  }
}
