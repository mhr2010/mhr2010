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

    private val shizukuPermissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Shizuku 授权成功！", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "拒绝授权将无法注入", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestShizuku() {
        try {
            if (Shizuku.isPreV11()) return
            if (Shizuku.pingBinder()) {
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    Shizuku.requestPermission(0)
                }
            } else {
                Toast.makeText(this, "请先启动 Shizuku App", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
            requestShizuku()
        } catch (e: Throwable) {
            Toast.makeText(this, "Shizuku 初始化失败，请确保已安装并启动 Shizuku", Toast.LENGTH_LONG).show()
        }

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color.Black, surface = Color(0xFF1E1E1E), primary = Color(0xFF00FF00))) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(40.dp))
                    Text("孟浩然注入", fontSize = 36.sp, fontWeight = FontWeight.Light, color = Color.White)
                    Spacer(modifier = Modifier.height(40.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF0F2E1A))
                    ) {
                        Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("工作中 <LKM>", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("版本: ${Build.VERSION.RELEASE}", fontSize = 14.sp, color = Color.LightGray)
                            }
                            Text("✔️", fontSize = 150.sp, modifier = Modifier.align(Alignment.BottomEnd).offset(x = 30.dp, y = 30.dp), color = Color(0xFF00FF00))
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1E1E1E)).clickable { checkPermissionAndStart() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("发现新版本: 32680, 点击启动悬浮窗!", color = Color(0xFFFF5252), fontSize = 14.sp)
                    }
                }
            }
        }
    }

    private fun checkPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                return
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
                return
            }
        }
        startFloatService()
    }

    private fun startFloatService() {
        val intent = Intent(this, FloatService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        Toast.makeText(this, "悬浮窗已启动", Toast.LENGTH_SHORT).show()
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkPermissionAndStart()
        }
    }
}
