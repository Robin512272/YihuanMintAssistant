package com.yihuan.assistant

import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

/** Thin wrapper around the Shizuku API: status, permission, UserService exec. */
object ShizukuShell {

    enum class Status { NOT_RUNNING, NEED_PERMISSION, READY }

    private var service: IShellService? = null
    private var binding = false

    fun status(): Status {
        return try {
            if (!Shizuku.pingBinder()) Status.NOT_RUNNING
            else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) Status.READY
            else Status.NEED_PERMISSION
        } catch (_: Exception) {
            Status.NOT_RUNNING
        }
    }

    /** UID Shizuku runs as: 2000 = shell (ADB), 0 = root. -1 when unknown. */
    fun uid(): Int = try {
        if (Shizuku.pingBinder()) Shizuku.getUid() else -1
    } catch (_: Exception) {
        -1
    }

    fun requestPermission(requestCode: Int) {
        try {
            Shizuku.requestPermission(requestCode)
        } catch (_: Exception) {
        }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = if (binder != null && binder.pingBinder()) {
                IShellService.Stub.asInterface(binder)
            } else null
            binding = false
            pendingResume?.invoke(service)
            pendingResume = null
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            binding = false
            pendingResume?.invoke(null)
            pendingResume = null
        }
    }

    private var pendingResume: ((IShellService?) -> Unit)? = null

    private suspend fun ensureService(): IShellService? {
        service?.let { cached ->
            // Shizuku may have restarted since we bound; a dead binder
            // would fail the first delete with a misleading error.
            val alive = try {
                cached.asBinder().pingBinder()
            } catch (_: Exception) {
                false
            }
            if (alive) return cached
            service = null
        }
        if (status() != Status.READY) return null
        // Time out instead of hanging forever if the bind callback never
        // arrives (Shizuku died, service process killed, grant revoked).
        return withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine { cont ->
            pendingResume = { svc -> if (cont.isActive) cont.resume(svc) }
            if (!binding) {
                binding = true
                try {
                    val args = Shizuku.UserServiceArgs(
                        ComponentName("com.yihuan.assistant", ShellService::class.java.name)
                    )
                        .daemon(false)
                        .processNameSuffix("shellservice")
                        .debuggable(true)
                        .version(2)
                    Shizuku.bindUserService(args, connection)
                } catch (_: Exception) {
                    binding = false
                    pendingResume = null
                    if (cont.isActive) cont.resume(null)
                }
            }
            }
        } ?: run {
            // Timed out: reset so the next attempt can bind again.
            binding = false
            pendingResume = null
            null
        }
    }

    /** Create shell-owned virtual display; returns displayId or -1. */
    suspend fun createVirtualDisplay(
        name: String, width: Int, height: Int, dpi: Int,
        surface: android.view.Surface
    ): Pair<Int, String> {
        val svc = ensureService() ?: return -1 to "Shizuku 未连接"
        return try {
            val id = svc.createVirtualDisplay(name, width, height, dpi, surface)
            id to if (id < 0) svc.virtualDisplayError() else ""
        } catch (e: Throwable) {
            service = null
            -1 to "${e.javaClass.simpleName}: ${e.message}"
        }
    }

    /** Run a shell command with Shizuku identity. Returns (exitCode, output). */
    suspend fun exec(command: String): Pair<Int, String>? {
        val svc = ensureService() ?: return null
        return try {
            val raw = svc.exec(command)
            val code = raw.substringBefore('\n').toIntOrNull() ?: -1
            code to raw.substringAfter('\n', "")
        } catch (_: Exception) {
            service = null
            null
        }
    }

}
