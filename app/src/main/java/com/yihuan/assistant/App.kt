package com.yihuan.assistant

import android.app.Application
import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

class App : Application() {
    // attachBaseContext runs before ContentProviders are installed,
    // so this handler also catches crashes from SDK providers
    // (e.g. Pangle) that happen before onCreate.
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val sw = StringWriter()
                error.printStackTrace(PrintWriter(sw))
                val text = sw.toString()
                base.getExternalFilesDir(null)?.let {
                    File(it, "crash.txt").writeText(text)
                }
                File(base.filesDir, "crash.txt").writeText(text)
            } catch (_: Throwable) {
            }
            previous?.uncaughtException(thread, error)
        }
        try {
            base.getExternalFilesDir(null)?.let {
                File(it, "startup.txt").writeText(
                    "attachBaseContext ok ${System.currentTimeMillis()}"
                )
            }
        } catch (_: Throwable) {
        }
    }
}
