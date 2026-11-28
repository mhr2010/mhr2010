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
        
        // 【重点】使用反射强行调用被私有的 newProcess 方法！
        val method = Shizuku::class.java.getDeclaredMethod("newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java)
        method.isAccessible = true // 强行打开私有权限
        val process = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
        process.waitFor()
        
        Toast.makeText(this, "✅ 注入成功！", Toast.LENGTH_LONG).show()
    } catch (e: Exception) { 
        Toast.makeText(this, "错误: ${e.message}", Toast.LENGTH_SHORT).show() 
    }
}
