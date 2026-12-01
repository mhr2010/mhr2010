package com.mhrandct.and

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { Shizuku.addRequestPermissionResultListener { _, _ -> } } catch (e: Throwable) {}

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color.Black, surface = Color(0xFF1E1E1E), primary = Color(0xFF00FF00))) {
                MainAppLayout()
            }
        }
    }

    @Composable
    fun MainAppLayout() {
        var selectedTab by remember { mutableIntStateOf(0) }
        Scaffold(
            containerColor = Color.Black,
            bottomBar = {
                NavigationBar(containerColor = Color.Black, tonalElevation = 0.dp, modifier = Modifier.height(80.dp)) {
                    val tabs = listOf("主页", "超级用户", "模块", "设置")
                    val icons = listOf("🏠", "👤", "🧩", "⚙️")
                    tabs.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(icons[index], fontSize = 24.sp, color = if (selectedTab == index) Color.White else Color.Gray) },
                            label = { Text(title, fontSize = 12.sp, color = if (selectedTab == index) Color.White else Color.Gray) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color.Black)) {
                when (selectedTab) {
                    0 -> HomeScreen { checkAndStart() }
                    1 -> SuperUserScreen()
                    else -> PlaceholderScreen()
                }
            }
        }
    }

    @Composable
    fun HomeScreen(onStartClick: () -> Unit) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 40.dp, bottom = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("孟浩然注入", fontSize = 36.sp, fontWeight = FontWeight.Light, color = Color.White)
                Text("⏻", fontSize = 28.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
            
            // 图 3 的三块卡片排版
            Row(modifier = Modifier.fillMaxWidth().height(170.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1.1f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(Color(0xFF0F2E1A))) {
                    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("工作中 <LKM>", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("版本: ${Build.VERSION.RELEASE}", fontSize = 14.sp, color = Color.LightGray)
                        }
                        Text("✔️", fontSize = 150.sp, modifier = Modifier.align(Alignment.BottomEnd).offset(x = 30.dp, y = 30.dp), color = Color(0xFF00FF00))
                    }
                }
                Column(modifier = Modifier.weight(0.9f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp)).background(Color(0xFF1E1E1E))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("超级用户", fontSize = 14.sp, color = Color.Gray)
                            Text("5", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp)).background(Color(0xFF1E1E1E))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("模块", fontSize = 14.sp, color = Color.Gray)
                            Text("9", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1E1E1E)).clickable { onStartClick() }, contentAlignment = Alignment.CenterStart) {
                Text("   发现新版本: 32680, 点击启动悬浮窗!", color = Color(0xFFFF5252), fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // 设备信息大卡片
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF1E1E1E)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                InfoRow("管理器版本", "v1.0.0 (CodeAssist)")
                InfoRow("内核版本", System.getProperty("os.version") ?: "Unknown")
                InfoRow("设备型号", Build.MODEL)
                InfoRow("系统指纹", Build.FINGERPRINT)
                InfoRow("SELinux 状态", "强制执行")
            }
        }
    }

    @Composable
    fun InfoRow(title: String, value: String) {
        Column {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
            Text(value, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
        }
    }

    @Composable
    fun SuperUserScreen() { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("超级用户", color = Color.White) } }
    @Composable
    fun PlaceholderScreen() { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("功能开发中...", color = Color.Gray) } }

    private fun checkAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            return
        }
        val intent = Intent(this, FloatService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        Toast.makeText(this, "悬浮窗已启动", Toast.LENGTH_SHORT).show()
    }
}
