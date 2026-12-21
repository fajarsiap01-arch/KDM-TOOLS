package com.kdm.tools.util
import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt
object SystemInfo {
 data class Snapshot(val ramPct:Int, val ramTotalGb:String, val storagePct:Int, val storageTotalGb:String, val cpuGhz:String, val latency:Int, val health:Int)
 suspend fun fetch(ctx:Context):Snapshot = withContext(Dispatchers.IO) {
  val am=ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
  val mi=ActivityManager.MemoryInfo(); am.getMemoryInfo(mi)
  val ram=((mi.totalMem-mi.availMem).toDouble()/mi.totalMem*100).roundToInt()
  val stat=StatFs(Environment.getDataDirectory().path)
  val storage=((stat.totalBytes-stat.availableBytes).toDouble()/stat.totalBytes*100).roundToInt()
  val cpu=try { val khz=File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq").readText().trim().toLong(); "%.2f".format(khz/1e6) } catch (_:Exception) { "N/A" }
  Snapshot(ram,"%.1f".format(mi.totalMem/1e9),storage,"%.1f".format(stat.totalBytes/1e9),cpu,ping(),(100-ram*0.4-storage*0.2).roundToInt().coerceIn(0,100))
 }
 private fun ping():Int = try {
  val p=ProcessBuilder("ping","-c","1","-W","1","8.8.8.8").redirectErrorStream(true).start()
  val out=p.inputStream.bufferedReader().use { it.readText() }
  Regex("time=([0-9.]+)").find(out)?.groupValues?.get(1)?.toDoubleOrNull()?.roundToInt() ?: 99
 } catch (_:Exception) { 99 }
}
