package com.yihuan.assistant

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.PixelFormat
import android.media.ImageReader
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Virtual display backend, March7thAssistant-style: the game runs on a
 * background virtual screen (1280x720) created through Shizuku shell,
 * so the phone stays free. Screenshot/input target that display.
 */
object VirtualScreen {
    const val WIDTH = 1280
    const val HEIGHT = 720
    /** Supported builds, package names verified 2026-12-17. */
    val SERVERS = listOf(
        "官服" to listOf("com.hottagames.yh.laohu"),
        "云异环" to listOf("com.pwrd.cloud.yh.laohu"),
        "B服" to listOf("com.hottagames.yh.bilibili"),
        "国际服" to listOf("com.hottagames.nte"),
        "台服" to listOf("tw.com.iwplay.nte"),
        "完美服" to listOf("com.pwrd.yh.laohu")
    )

    @Volatile
    var selectedServer: String = "官服"

    private fun gamePackages(): List<String> =
        SERVERS.firstOrNull { it.first == selectedServer }?.second
            ?: SERVERS.flatMap { it.second }

    val displayId = MutableStateFlow<Int?>(null)
    val status = MutableStateFlow("虚拟屏未创建")
    private var reader: ImageReader? = null

    suspend fun ensure(): Boolean {
        if (displayId.value != null) return true
        if (ShizukuShell.status() != ShizukuShell.Status.READY) {
            status.value = "需要先启动 Shizuku 并授权本应用"
            EngineState.addLog(status.value)
            return false
        }
        // Shell-owned virtual display created inside the Shizuku
        // UserService (adapted from MIT Agent-VScreen); frames land in
        // our ImageReader, so screenshots need no screencap round-trip.
        val imageReader = ImageReader.newInstance(
            WIDTH, HEIGHT, PixelFormat.RGBA_8888, 3
        )
        val (id, error) = ShizukuShell.createVirtualDisplay(
            "yihuan", WIDTH, HEIGHT, 240, imageReader.surface
        )
        if (id < 0) {
            imageReader.close()
            status.value = "创建虚拟屏失败：${error.take(160)}"
            EngineState.addLog(status.value)
            return false
        }
        reader = imageReader
        displayId.value = id
        status.value = "虚拟屏已创建（ID $id，${WIDTH}x$HEIGHT）"
        EngineState.addLog(status.value)
        return true
    }

    suspend fun launchGame(): Boolean {
        if (!ensure()) return false
        val id = displayId.value ?: return false
        for (pkg in gamePackages()) {
            val check = ShizukuShell.exec("pm path $pkg")
            if (check == null || check.first != 0) continue
            val result = ShizukuShell.exec(
                "cmd activity start-activity --display $id " +
                    "-a android.intent.action.MAIN " +
                    "-c android.intent.category.LAUNCHER -p $pkg"
            )
            val out = result?.second ?: ""
            if (result != null && result.first == 0 &&
                !out.contains("Error", ignoreCase = true)
            ) {
                EngineState.addLog("游戏已启动到虚拟屏（$pkg），等它加载")
                return true
            }
            EngineState.addLog("启动 $pkg 失败：${out.trim().take(120)}")
        }
        EngineState.addLog("没找到$selectedServer 异环，确认已安装对应版本")
        return false
    }

    suspend fun screenshot(): Bitmap? {
        reader?.let { r ->
            try {
                val image = r.acquireLatestImage()
                if (image != null) {
                    val plane = image.planes[0]
                    val rowStride = plane.rowStride
                    val pixelStride = plane.pixelStride
                    val paddedWidth = rowStride / pixelStride
                    val bitmap = Bitmap.createBitmap(
                        paddedWidth, HEIGHT, Bitmap.Config.ARGB_8888
                    )
                    bitmap.copyPixelsFromBuffer(plane.buffer)
                    image.close()
                    return if (paddedWidth == WIDTH) bitmap else
                        Bitmap.createBitmap(bitmap, 0, 0, WIDTH, HEIGHT)
                }
            } catch (_: Throwable) {
            }
        }
        val id = displayId.value ?: return null
        val result = ShizukuShell.exec("screencap -d $id -p | base64 -w 0")
            ?: return null
        if (result.first != 0) return null
        return try {
            val bytes = Base64.decode(result.second.trim(), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun tap(x: Float, y: Float) {
        val id = displayId.value ?: return
        ShizukuShell.exec("input -d $id tap ${x.toInt()} ${y.toInt()}")
    }

    suspend fun swipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        val id = displayId.value ?: return
        ShizukuShell.exec(
            "input -d $id swipe ${x1.toInt()} ${y1.toInt()} " +
                "${x2.toInt()} ${y2.toInt()} 350"
        )
    }

    suspend fun back() {
        val id = displayId.value ?: return
        ShizukuShell.exec("input -d $id keyevent 4")
    }
}
