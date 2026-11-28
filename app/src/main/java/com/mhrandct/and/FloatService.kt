package com.mhrandct.and

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.*
import android.view.ViewOutlineProvider
import android.widget.*
import rikka.shizuku.Shizuku
import java.io.File
import kotlin.random.Random

class FloatService : Service() {
    private var windowManager: WindowManager? = null
    private var rootContainer: FrameLayout? = null
    private val CHANNEL_ID = "float_channel_id"
    private lateinit var params: WindowManager.LayoutParams
    private var isExpanded = false
    private var currentMenuIndex = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "悬浮窗服务", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
            val notification = Notification.Builder(this, CHANNEL_ID).setContentTitle("服务运行中").setSmallIcon(android.R.drawable.ic_menu_info_details).build()
            startForeground(1, notification)
        }
        if (rootContainer == null || !rootContainer!!.isAttachedToWindow) showFloatWindow()
        return START_NOT_STICKY
    }

    private fun showFloatWindow() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        rootContainer = FrameLayout(this)
        params = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        } else {
            WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_SYSTEM_ALERT, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        }.apply { gravity = Gravity.TOP or Gravity.START; x = 100; y = 300 }
        windowManager?.addView(rootContainer, params)
        renderCollapsedView()
    }

    private fun injectFileWithShizuku() {
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Shizuku 未授权", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val source = File(filesDir, "inject_test.txt")
            if (!source.exists()) source.writeText("测试数据")
            val target = "/storage/emulated/0/Android/data/com.tencent.tmgp.pubgmhd/files/inject_test.txt"
            val cmd = "cp -f \"${source.absolutePath}\" \"$target\" && chmod 777 \"$target\""
            val process = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
            process.waitFor()
            Toast.makeText(this, "✅ 注入成功！", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { Toast.makeText(this, "错误: ${e.message}", Toast.LENGTH_SHORT).show() }
    }

    private fun renderCollapsedView() {
        rootContainer?.removeAllViews()
        params.width = WindowManager.LayoutParams.WRAP_CONTENT; params.height = WindowManager.LayoutParams.WRAP_CONTENT
        windowManager?.updateViewLayout(rootContainer, params)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(30, 15, 30, 15)
            background = GradientDrawable().apply { setColor(Color.parseColor("#E6222222")); cornerRadius = 50f; setStroke(2, Color.parseColor("#2196F3")) }
        }
        layout.addView(TextView(this).apply { text = "✨ 点我展开"; setTextColor(Color.WHITE) })
        layout.setOnClickListener { renderExpandedView() }
        rootContainer?.addView(layout)
        bindDrag(layout)
    }

    private fun renderExpandedView() {
        rootContainer?.removeAllViews()
        params.width = 1000; params.height = 1200; windowManager?.updateViewLayout(rootContainer, params)
        val wrapper = FrameLayout(this).apply {
            background = GradientDrawable().apply { setColor(Color.parseColor("#E6222222")); cornerRadius = 40f }
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() { override fun getOutline(v: View, o: Outline) { o.setRoundRect(0, 0, v.width, v.height, 40f) } }
        }
        wrapper.addView(SnowView(this))

        val main = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20) }
        main.addView(TextView(this).apply { text = " 点我隐藏 "; setTextColor(Color.WHITE); setPadding(40,15,40,15); background = GradientDrawable().apply { setColor(Color.parseColor("#33FFFFFF")); cornerRadius = 50f }; setOnClickListener { renderCollapsedView() } })
        
        val body = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val content = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(0, -1, 1f) }
        
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = GradientDrawable().apply { setColor(Color.parseColor("#1AFFFFFF")); cornerRadius = 30f }; setPadding(30,30,30,30) }
        
        val imageBox = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 400).apply { bottomMargin = 30 }
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.parseColor("#4A90E2"), Color.parseColor("#50E3C2"))).apply { cornerRadius = 30f }
        }
        page.addView(imageBox)
        
        page.addView(TextView(this).apply { text = "条条大路通罗马\n有的人出生就在罗马"; setTextColor(Color.YELLOW); textSize = 20f; gravity = Gravity.CENTER; setPadding(0, 20, 0, 40) })
        page.addView(Button(this).apply { text = "🚀 测试 Shizuku 注入"; setOnClickListener { injectFileWithShizuku() } })
        
        content.addView(page)
        body.addView(TextView(this).apply { text = "首页\n菜单"; setTextColor(Color.WHITE); setPadding(20,20,20,20) })
        body.addView(content)
        main.addView(body)
        wrapper.addView(main)
        rootContainer?.addView(wrapper)
        bindDrag(main.getChildAt(0))
    }

    private fun bindDrag(view: View) {
        var ix = 0; var iy = 0; var itx = 0f; var ity = 0f; var drag = false
        view.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { ix = params.x; iy = params.y; itx = e.rawX; ity = e.rawY; drag = false; true }
                MotionEvent.ACTION_MOVE -> { if (Math.abs(e.rawX - itx) > 10) { drag = true; params.x = ix + (e.rawX - itx).toInt(); params.y = iy + (e.rawY - ity).toInt(); windowManager?.updateViewLayout(rootContainer, params) }; true }
                MotionEvent.ACTION_UP -> { if (!drag) v.performClick(); true }
                else -> false
            }
        }
    }
}

class SnowView(context: Context) : View(context) {
    private val flakes = mutableListOf<Triple<Float, Float, Float>>()
    private val paint = Paint().apply { color = Color.WHITE }
    init { for (i in 0..50) flakes.add(Triple(Random.nextFloat()*1000, Random.nextFloat()*1200, Random.nextFloat()*4+2)) }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (i in flakes.indices) {
            val f = flakes[i]; f.let { flakes[i] = Triple(it.first, it.second + 5f, it.third) }
            if (flakes[i].second > height) flakes[i] = Triple(Random.nextFloat()*width, -10f, flakes[i].third)
            canvas.drawCircle(flakes[i].first, flakes[i].second, flakes[i].third, paint)
        }
        postInvalidateDelayed(30)
    }
}
