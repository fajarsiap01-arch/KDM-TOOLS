package com.kdm.tools
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Build
import androidx.navigation.compose.*
import com.kdm.tools.ui.screen.*
import com.kdm.tools.ui.theme.*
class MainActivity:ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); setContent {
  KdmTheme { val nav=rememberNavController(); val entry by nav.currentBackStackEntryAsState()
   Scaffold(bottomBar={ NavigationBar(containerColor=KdmSurface) {
    val items=listOf(Triple("home","Home",Icons.Default.Home),Triple("profile","Profile",Icons.Default.Person),Triple("game","Game Tools",Icons.Default.Build))
    items.forEach { (route,label,icon) -> NavigationBarItem(selected=entry?.destination?.route==route,onClick={ nav.navigate(route) { popUpTo("home"); launchSingleTop=true } },icon={ Icon(icon,label) },label={ Text(label) }) }
   } }) { pad -> NavHost(nav,startDestination="home",modifier=Modifier.padding(pad)) {
    composable("home") { HomeScreen { nav.navigate(it) } }
    composable("profile") { ProfileScreen() }
    composable("game") { GameToolsScreen() }
    composable("shizuku") { ShizukuScreen() }
   } }
  }
 } }
}
