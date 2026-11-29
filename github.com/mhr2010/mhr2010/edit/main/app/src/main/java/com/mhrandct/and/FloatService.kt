package com.mhrandct.and

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.*
import rikka.shizuku.Shizuku
import java.io.File
import kotlin.random.Random

class FloatService : Service() {
    private var windowManager: WindowManager? = null
    private var rootContainer: FrameLayout? = null
    private val CHANNEL_ID = "float_channel_id"
    private lateinit var params: WindowManager.LayoutParams
    private var isSecure = false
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
            WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        } else {
            WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_SYSTEM_ALERT, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        }.apply { gravity = Gravity.TOP or Gravity.START; x = 100; y = 300 }
        windowManager?.addView(rootContainer, params)
        renderCollapsedView()
    }

    private fun updateSecureFlag() {
        if (isSecure) params.flags = params.flags or WindowManager.LayoutParams.FLAG_SECURE
        else params.flags = params.flags and WindowManager.LayoutParams.FLAG_SECURE.inv()
        rootContainer?.let { windowManager?.updateViewLayout(it, params) }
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
            val method = Shizuku::class.java.getDeclaredMethod("newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java)
            method.isAccessible = true 
            val process = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            process.waitFor()
            Toast.makeText(this, "✅ 注入成功！", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { 
            Toast.makeText(this, "错误: ${e.message}", Toast.LENGTH_SHORT).show() 
        }
    }

    private fun createRadioIndicator(isChecked: Boolean): FrameLayout {
        val frame = FrameLayout(this)
        val size = 50 
        frame.layoutParams = LinearLayout.LayoutParams(size, size)
        val outer = View(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setStroke(2, android.graphics.Color.parseColor("#999999")); setColor(android.graphics.Color.TRANSPARENT) }
        }
        val inner = View(this).apply {
            val innerSize = (size * 2 / 3).toInt()
            layoutParams = FrameLayout.LayoutParams(innerSize, innerSize, Gravity.CENTER)
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(android.graphics.Color.parseColor("#4CAF50")) }
            visibility = if (isChecked) View.VISIBLE else View.INVISIBLE
        }
        frame.addView(outer)
        frame.addView(inner)
        return frame
    }

    private fun renderCollapsedView() {
        rootContainer?.removeAllViews()
        params.width = -2; params.height = -2
        windowManager?.updateViewLayout(rootContainer, params)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(30, 15, 30, 15)
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#E6222222")); cornerRadius = 50f; setStroke(2, android.graphics.Color.parseColor("#2196F3")) }
        }
        layout.addView(TextView(this).apply { text = "✨ 点我展开"; setTextColor(android.graphics.Color.WHITE) })
        layout.setOnClickListener { renderExpandedView() }
        rootContainer?.addView(layout)
        bindDrag(layout)
    }

    private fun renderExpandedView() {
        rootContainer?.removeAllViews()
        params.width = 1000; params.height = 1200; windowManager?.updateViewLayout(rootContainer, params)
        
        val wrapper = FrameLayout(this).apply {
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#E6222222")); cornerRadius = 40f }
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() { override fun getOutline(v: View, o: Outline) { o.setRoundRect(0, 0, v.width, v.height, 40f) } }
        }
        wrapper.addView(SnowView(this))

        val main = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20) }
        main.addView(TextView(this).apply { 
            text = " 点我隐藏 "; setTextColor(android.graphics.Color.WHITE); setPadding(40,15,40,15)
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#33FFFFFF")); cornerRadius = 50f }
            setOnClickListener { renderCollapsedView() } 
        })
        
        val body = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val contentContainer = FrameLayout(this).apply { layoutParams = LinearLayout.LayoutParams(0, -1, 1f) }
        
        val pageHome = ScrollView(this).apply { layoutParams = FrameLayout.LayoutParams(-1, -1) }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#1AFFFFFF")); cornerRadius = 30f }; setPadding(30,30,30,30) }
        
        val imageBox = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 400).apply { bottomMargin = 30 }
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(android.graphics.Color.parseColor("#4A90E2"), android.graphics.Color.parseColor("#50E3C2"))).apply { cornerRadius = 30f }
        }
        content.addView(imageBox)
        content.addView(TextView(this).apply { text = "条条大路通罗马\n有的人出生就在罗马"; setTextColor(android.graphics.Color.YELLOW); textSize = 20f; gravity = Gravity.CENTER; setPadding(0, 20, 0, 40) })
        content.addView(Button(this).apply { text = "🚀 测试 Shizuku 注入"; setOnClickListener { injectFileWithShizuku() } })
        
        content.addView(TextView(this).apply { text = "防录屏设置"; setTextColor(android.graphics.Color.GRAY); textSize = 12f; setPadding(0, 40, 0, 20) })
        val rowSecureOn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 20 }
            setPadding(30, 20, 30, 20)
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#44FFFFFF")); cornerRadius = 20f }
            setOnClickListener { isSecure = true; updateSecureFlag(); Toast.makeText(this@FloatService, "已开启", Toast.LENGTH_SHORT).show() }
        }
        rowSecureOn.addView(TextView(this).apply { text = "防录屏 [开启]"; textSize = 14f; setTextColor(android.graphics.Color.WHITE); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        rowSecureOn.addView(createRadioIndicator(isSecure))
        content.addView(rowSecureOn)

        val rowSecureOff = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 20 }
            setPadding(30, 20, 30, 20)
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#44FFFFFF")); cornerRadius = 20f }
            setOnClickListener { isSecure = false; updateSecureFlag(); Toast.makeText(this@FloatService, "已关闭", Toast.LENGTH_SHORT).show() }
        }
        rowSecureOff.addView(TextView(this).apply { text = "防录屏 [关闭]"; textSize = 14f; setTextColor(android.graphics.Color.WHITE); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        rowSecureOff.addView(createRadioIndicator(!isSecure))
        content.addView(rowSecureOff)

        pageHome.addView(content)
        contentContainer.addView(pageHome)

        // 左侧菜单
        val leftMenuWrapper = FrameLayout(this).apply { layoutParams = LinearLayout.LayoutParams(180, LinearLayout.LayoutParams.WRAP_CONTENT).apply { rightMargin = 20 } }
        val itemHeight = 120; val itemMargin = 20; val itemStep = itemHeight + itemMargin
        val sliderIndicator = View(this).apply {
            layoutParams = FrameLayout.LayoutParams(180, itemHeight)
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#2196F3")); cornerRadius = 20f }
            translationY = (currentMenuIndex * itemStep).toFloat()
        }
        leftMenuWrapper.addView(sliderIndicator)

        val menuTextLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = FrameLayout.LayoutParams(-1, -2) }
        val menuNames = listOf("首页", "菜单3", "菜单4", "菜单5")
        val menuViews = mutableListOf<TextView>()

        menuNames.forEachIndexed { index, name ->
            val menuTv = TextView(this).apply {
                text = name; textSize = 16f; gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(180, itemHeight).apply { bottomMargin = itemMargin }
                setTextColor(if (index == currentMenuIndex) android.graphics.Color.WHITE else android.graphics.Color.GRAY)
                setOnClickListener {
                    if (currentMenuIndex == index) return@setOnClickListener
                    menuViews[currentMenuIndex].setTextColor(android.graphics.Color.GRAY)
                    setTextColor(android.graphics.Color.WHITE)
                    sliderIndicator.animate().translationY((index * itemStep).toFloat()).setDuration(250).start()
                    currentMenuIndex = index
                }
            }
            menuViews.add(menuTv)
            menuTextLayout.addView(menuTv)
        }
        leftMenuWrapper.addView(menuTextLayout)
        
        body.addView(leftMenuWrapper)
        body.addView(contentContainer)
        main.addView(body)

        // 【重点：恢复底部退出按钮】
        val bottomBtn = Button(this).apply {
            text = "退出注入"
            setTextColor(android.graphics.Color.WHITE)
            background = GradientDrawable().apply { setColor(android.graphics.Color.parseColor("#FF5252")); cornerRadius = 20f }
            layoutParams = LinearLayout.LayoutParams(-1, 120).apply { topMargin = 20 }
            setOnClickListener {
                try { rootContainer?.let { windowManager?.removeView(it) } } catch (e: Exception) {}
                stopSelf()
            }
        }
        main.addView(bottomBtn)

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
    private val paint = Paint().apply { color = android.graphics.Color.WHITE }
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
