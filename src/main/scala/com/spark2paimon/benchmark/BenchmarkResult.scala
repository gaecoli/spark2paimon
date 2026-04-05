package com.spark2paimon.benchmark

case class BenchmarkResult(
    label: String,
    rowCount: Long,
    elapsedMs: Long
) {
  def rowsPerSec: Double = rowCount.toDouble / math.max(elapsedMs, 1) * 1000.0
  def estMBps: Double = rowsPerSec * 100.0 / (1024.0 * 1024.0)
}

object BenchmarkResult {

  def printReport(results: Seq[BenchmarkResult]): Unit = {
    val top    = "╔════════════╦══════════════╦════════════╦═══════════════╦════════════════╗"
    val title  = "║              Spark -> Paimon Write Benchmark Report                     ║"
    val divTop = "╠════════════╦══════════════╦════════════╦═══════════════╦════════════════╣"
    val header = "║ Scale      ║ Rows Written ║ Time (s)   ║ Rows/sec      ║ Est. MB/s      ║"
    val divMid = "╠════════════╬══════════════╬════════════╬═══════════════╬════════════════╣"
    val bottom = "╚════════════╩══════════════╩════════════╩═══════════════╩════════════════╝"

    println()
    println(top)
    println(title)
    println(divTop)
    println(header)
    println(divMid)
    results.foreach { r =>
      val row = f"║ ${r.label}%-10s║ ${r.rowCount}%12d ║ ${r.elapsedMs / 1000.0}%10.2f ║ ${r.rowsPerSec}%13.0f ║ ${r.estMBps}%14.2f ║"
      println(row)
    }
    println(bottom)
    println()
  }
}
