package com.yihuan.assistant

import android.content.Context
import android.content.ContextWrapper
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Build
import android.os.Looper
import android.view.Surface
import kotlin.system.exitProcess

/**
 * UserService executed by Shizuku with shell (ADB) or root identity,
 * depending on how the user started Shizuku. Do not add it to the manifest;
 * Shizuku loads this class directly from the APK.
 */
class ShellService() : IShellService.Stub() {

    private var baseContext: Context? = null
    private var virtualDisplay: VirtualDisplay? = null
    @Volatile private var lastError: String = ""

    // Shizuku passes a Context to this constructor when available.
    constructor(context: Context) : this() {
        baseContext = context
    }

    /**
     * Create a shell-owned virtual display. Approach adapted from the
     * MIT-licensed Agent-VScreen (github.com/kilolonion/agent-vscreen):
     * inside the Shizuku UserService (shell uid), build a DisplayManager
     * over a context that presents as com.android.shell, then try flag
     * combinations from richest to plainest until the ROM accepts one.
     */
    override fun createVirtualDisplay(
        name: String, width: Int, height: Int, dpi: Int, surface: Surface?
    ): Int {
        return try {
            virtualDisplay?.release()
            virtualDisplay = null
            val dm = displayManager()
            val basic = PUBLIC or OWN_CONTENT_ONLY or SUPPORTS_TOUCH or
                ROTATES_WITH_CONTENT or DESTROY_CONTENT_ON_REMOVAL
            val ladder = mutableListOf<Int>()
            if (Build.VERSION.SDK_INT >= 34) {
                ladder += basic or TRUSTED or OWN_DISPLAY_GROUP or
                    ALWAYS_UNLOCKED or OWN_FOCUS or STEAL_TOP_FOCUS_DISABLED
            }
            if (Build.VERSION.SDK_INT >= 33) {
                ladder += basic or TRUSTED or OWN_DISPLAY_GROUP or ALWAYS_UNLOCKED
                ladder += basic or TRUSTED
            }
            ladder += basic
            ladder += PUBLIC or OWN_CONTENT_ONLY
            ladder += OWN_CONTENT_ONLY
            var last: Throwable? = null
            for (flags in ladder) {
                try {
                    val vd = dm.createVirtualDisplay(
                        name, width, height, dpi, surface, flags
                    ) ?: throw IllegalStateException("returned null")
                    virtualDisplay = vd
                    lastError = ""
                    return vd.display.displayId
                } catch (t: Throwable) {
                    last = t
                }
            }
            lastError = "${last?.javaClass?.simpleName}: ${last?.message}"
            -1
        } catch (t: Throwable) {
            lastError = "${t.javaClass.simpleName}: ${t.message}"
            -1
        }
    }

    override fun releaseVirtualDisplay() {
        try { virtualDisplay?.release() } catch (_: Throwable) {}
        virtualDisplay = null
    }

    override fun virtualDisplayError(): String = lastError

    private fun displayManager(): DisplayManager {
        val ctx = ShellContext(baseContext ?: systemContext())
        val ctor = DisplayManager::class.java
            .getDeclaredConstructor(Context::class.java)
        ctor.isAccessible = true
        return ctor.newInstance(ctx)
    }

    private fun systemContext(): Context {
        if (Looper.getMainLooper() == null) {
            runCatching { Looper.prepareMainLooper() }
        }
        val at = Class.forName("android.app.ActivityThread")
        val current = runCatching {
            at.getMethod("currentActivityThread").invoke(null)
        }.getOrNull() ?: at.getMethod("systemMain").invoke(null)
        return at.getMethod("getSystemContext").invoke(current) as Context
    }

    /** Presents as com.android.shell so DisplayManagerService accepts us. */
    private class ShellContext(base: Context) : ContextWrapper(base) {
        override fun getPackageName(): String = "com.android.shell"
        override fun getOpPackageName(): String = "com.android.shell"
        override fun getApplicationContext(): Context = this
    }

    private companion object {
        const val PUBLIC = 1 shl 0
        const val OWN_CONTENT_ONLY = 1 shl 3
        const val SUPPORTS_TOUCH = 1 shl 6
        const val ROTATES_WITH_CONTENT = 1 shl 7
        const val DESTROY_CONTENT_ON_REMOVAL = 1 shl 8
        const val TRUSTED = 1 shl 10
        const val OWN_DISPLAY_GROUP = 1 shl 11
        const val ALWAYS_UNLOCKED = 1 shl 12
        const val OWN_FOCUS = 1 shl 14
        const val STEAL_TOP_FOCUS_DISABLED = 1 shl 16
    }

    override fun exec(command: String): String {
        return try {
            // Merge stderr into stdout and read one stream only. Reading
            // stdout to EOF before touching stderr deadlocks when the
            // command floods stderr (rm -rf on a half-deletable tree):
            // the child blocks writing, we block reading.
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            // Cap what we keep (Binder replies die around 1MB) but keep
            // draining so the child never blocks on a full pipe.
            val kept = StringBuilder()
            process.inputStream.bufferedReader().forEachLine { line ->
                if (kept.length < 900_000) kept.append(line).append('\n')
            }
            val code = process.waitFor()
            "$code\n$kept"
        } catch (e: Exception) {
            "-1\n${e.message}"
        }
    }

    override fun destroy() {
        exitProcess(0)
    }
}
