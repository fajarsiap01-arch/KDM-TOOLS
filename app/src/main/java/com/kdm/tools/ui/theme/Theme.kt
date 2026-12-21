package com.kdm.tools.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val KdmRed = Color(0xFFE53935)
val KdmRedDeep = Color(0xFFB71C1C)
val KdmRedGlow = Color(0xFFFF5252)
val KdmBlack = Color(0xFF0A0A0A)
val KdmSurface = Color(0xFF141414)
val KdmSurface2 = Color(0xFF1E1E1E)
val KdmTextMuted = Color(0xFFAAAAAA)
val KdmGreenOk = Color(0xFF00E676)
private val colors = darkColorScheme(primary=KdmRed, secondary=KdmRedGlow, background=KdmBlack, surface=KdmSurface, surfaceVariant=KdmSurface2, onSurfaceVariant=KdmTextMuted)
@Composable fun KdmTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme=colors, content=content) }
