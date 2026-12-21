package com.kdm.tools.service
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
object ShizukuService {
 fun isBinderAlive() = try { Shizuku.pingBinder() } catch (_: Throwable) { false }
 fun hasPermission() = try { isBinderAlive() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Throwable) { false }
 fun requestPermission(code: Int = 1001) { if (isBinderAlive()) Shizuku.requestPermission(code) }
}
