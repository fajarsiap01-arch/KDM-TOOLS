package com.kdm.tools.ui.screen

import android.os.Build
import android.provider.Settings
import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kdm.tools.ui.theme.*
import com.kdm.tools.service.ShizukuService
import com.kdm.tools.util.SystemInfo
import rikka.shizuku.Shizuku
import kotlinx.coroutines.delay

@Composable private fun Page(content: @Composable ColumnScope.() -> Unit) {
 Column(Modifier.fillMaxSize().background(KdmBlack).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp), content=content)
}
@Composable private fun Heading(s:String) {
 Text(s,color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold)
 Text("KDM TOOLS",color=KdmRed,fontSize=12.sp)
}
@Composable private fun Tile(title:String,sub:String,onClick:()->Unit) {
 Card(onClick=onClick,modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=KdmSurface2)) {
  Column(Modifier.padding(16.dp)) { Text(title,color=KdmRed,fontWeight=FontWeight.Bold); Text(sub,color=KdmTextMuted,fontSize=13.sp) }
 }
}
@Composable private fun Metric(title:String,value:String,sub:String) {
 Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=KdmSurface)) {
  Column(Modifier.padding(16.dp)) { Text(title,color=KdmTextMuted); Text(value,color=KdmRed,fontSize=24.sp,fontWeight=FontWeight.Bold); Text(sub,color=KdmTextMuted,fontSize=12.sp) }
 }
}
@Composable fun HomeScreen(onNavigate:(String)->Unit) { Page {
 Heading("KDM TOOLS")
 Box(Modifier.fillMaxWidth().height(180.dp).background(Brush.linearGradient(listOf(KdmRedDeep,KdmBlack,KdmRed)),RoundedCornerShape(20.dp)).padding(20.dp),contentAlignment=Alignment.CenterStart) {
  Column { Text("FREE FIRE",color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Bold); Text("Game dashboard",color=Color.White) }
 }
 Tile("Shizuku","Status dan izin akses") { onNavigate("shizuku") }
 Tile("Game Tools","Dashboard perangkat dan pengaturan") { onNavigate("game") }
 Tile("Profile","Informasi dan pemantauan perangkat") { onNavigate("profile") }
} }
@Composable fun ProfileScreen() {
 val ctx=LocalContext.current
 var info by remember { mutableStateOf<SystemInfo.Snapshot?>(null) }
 var error by remember { mutableStateOf("") }
 var refresh by remember { mutableStateOf(0) }
 LaunchedEffect(refresh) { try { info=SystemInfo.fetch(ctx); error="" } catch(e:Exception) { error=e.message ?: "Gagal membaca perangkat" } }
 var seconds by remember { mutableStateOf(0) }
 LaunchedEffect(Unit) { while(true) { delay(1000); seconds++ } }
 Page { Heading("Profile")
 Text("${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}",color=KdmTextMuted)
 Button(onClick={ refresh++ }) { Text("Refresh data") }
 val i=info
 if(i==null) Text(if(error.isEmpty()) "Memuat..." else error) else {
  Metric("RAM Usage","${i.ramPct}%","Total ${i.ramTotalGb} GB")
  Metric("Storage","${i.storagePct}%","Total ${i.storageTotalGb} GB")
  Metric("CPU Speed","${i.cpuGhz} GHz","CPU 0; akses bisa dibatasi Android")
  Metric("Network","${i.latency} ms","Ping 8.8.8.8; 99 berarti tidak terukur")
  Metric("Skor Lingkungan","${i.health}/100","Estimasi dari RAM dan penyimpanan, bukan skor performa")
 }
 Metric("Sesi aktif","%02d:%02d:%02d".format(seconds/3600,(seconds/60)%60,seconds%60),"Waktu halaman dibuka")
 }
}
@Composable fun GameToolsScreen() {
 val ctx=LocalContext.current
 var message by remember { mutableStateOf("") }
 Page { Heading("Game Tools")
 Text("Dashboard lokal. Pengaturan berikut membuka menu resmi Android, bukan mengubah proses game.",color=KdmTextMuted)
 Tile("Pengaturan layar","Atur tampilan dan refresh rate jika tersedia") {
  try { ctx.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) } catch(e:Exception) { message="Menu layar tidak tersedia" }
 }
 Tile("Pengaturan aplikasi","Kelola aplikasi dan cache melalui Android") {
  try { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS)) } catch(e:Exception) { message="Menu aplikasi tidak tersedia" }
 }
 Tile("Pengaturan jaringan","Buka pengaturan jaringan Android") {
  try { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) } catch(e:Exception) { message="Menu jaringan tidak tersedia" }
 }
 Metric("Shizuku",if(ShizukuService.isBinderAlive()) "Aktif" else "Tidak aktif",if(ShizukuService.hasPermission()) "Izin diberikan" else "Izin belum diberikan")
 if(message.isNotEmpty()) Text(message,color=KdmRed)
 }
}
@Composable fun ShizukuScreen() {
 var alive by remember { mutableStateOf(ShizukuService.isBinderAlive()) }
 var granted by remember { mutableStateOf(ShizukuService.hasPermission()) }
 var log by remember { mutableStateOf("Periksa status dan minta izin Shizuku.") }
 DisposableEffect(Unit) {
  val listener=Shizuku.OnRequestPermissionResultListener { code,result -> if(code==1001) { granted=result==0; log=if(granted) "Izin diberikan" else "Izin ditolak" } }
  Shizuku.addRequestPermissionResultListener(listener)
  onDispose { Shizuku.removeRequestPermissionResultListener(listener) }
 }
 LaunchedEffect(Unit) { while(true) { alive=ShizukuService.isBinderAlive(); granted=ShizukuService.hasPermission(); delay(2000) } }
 Page { Heading("Akses Shizuku")
 Metric("Status",if(alive) "Aktif" else "Tidak aktif",if(granted) "Izin diberikan" else "Izin belum diberikan")
 Button(onClick={ alive=ShizukuService.isBinderAlive(); granted=ShizukuService.hasPermission(); if(!alive) log="Jalankan Shizuku terlebih dahulu" else if(granted) log="Izin sudah diberikan" else try { ShizukuService.requestPermission(); log="Menunggu izin" } catch(e:Exception) { log="Gagal meminta izin: ${e.message}" } },modifier=Modifier.fillMaxWidth()) { Text("Aktifkan via Shizuku") }
 Text(log,color=KdmTextMuted)
 }
}
