package com.yihuan.assistant

import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

/** Thin wrapper around the Shizuku API: status, permission, UserService exec. */
object ShizukuShell {

    enum class Status { NOT_RUNNING, NEED_PERMISSION, READY }

    @Volatile
    private var service: IShellService? = null

    /** Why the last bind attempt failed, for an honest log line. */
    @Volatile
    var lastBindError: String = ""
        private set

    // Serializes binds: concurrent callers used to overwrite each other's
    // pendingResume, so one of them always timed out.
    private val bindMutex = Mutex()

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

    private fun userServiceArgs() = Shizuku.UserServiceArgs(
        ComponentName("com.yihuan.assistant", ShellService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("shellservice")
        .debuggable(BuildConfig.DEBUG)
        // Bumped when ShellService changes so Shizuku does not reuse a
        // stale process from an older APK.
        .version(3)

    private suspend fun bindOnce(): IShellService? {
        // Time out instead of hanging forever if the bind callback never
        // arrives (Shizuku died, service process killed, grant revoked,
        // or the UserService class could not be instantiated).
        val bound = withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine<IShellService?> { cont ->
                val connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        val svc = if (binder != null && binder.pingBinder()) {
                            IShellService.Stub.asInterface(binder)
                        } else null
                        if (svc == null) lastBindError = "Shizuku 返回了空的服务 Binder"
                        if (cont.isActive) cont.resume(svc)
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        service = null
                        lastBindError = "Shizuku 服务进程已断开"
                        if (cont.isActive) cont.resume(null)
                    }
                }
                try {
                    Shizuku.bindUserService(userServiceArgs(), connection)
                } catch (e: Throwable) {
                    lastBindError = "绑定 Shizuku 服务失败：${e.javaClass.simpleName}: ${e.message}"
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        if (bound == null && lastBindError.isEmpty()) {
            lastBindError = "绑定 Shizuku 服务超时（15 秒无回调）"
        }
        return bound
    }

    private suspend fun ensureService(): IShellService? = bindMutex.withLock {
        service?.let { cached ->
            // Shizuku may have restarted since we bound; a dead binder
            // would fail the first call with a misleading error.
            val alive = try {
                cached.asBinder().pingBinder()
            } catch (_: Exception) {
                false
            }
            if (alive) return@withLock cached
            service = null
        }
        when (status()) {
            Status.NOT_RUNNING -> {
                lastBindError = "Shizuku 未运行（Binder 无响应），请打开 Shizuku 并启动"
                return@withLock null
            }
            Status.NEED_PERMISSION -> {
                lastBindError = "Shizuku 在运行但未授权本应用，请在设置里点授权"
                return@withLock null
            }
            Status.READY -> Unit
        }
        lastBindError = ""
        var svc = bindOnce()
        if (svc == null) {
            // One retry after asking Shizuku to drop any half-dead service
            // process left by the failed attempt.
            try {
                Shizuku.unbindUserService(userServiceArgs(), object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {}
                    override fun onServiceDisconnected(name: ComponentName?) {}
                }, true)
            } catch (_: Throwable) {
            }
            lastBindError = ""
            svc = bindOnce()
        }
        service = svc
        svc
    }

    /** Create shell-owned virtual display; returns displayId or -1. */
    suspend fun createVirtualDisplay(
        name: String, width: Int, height: Int, dpi: Int,
        surface: android.view.Surface
    ): Pair<Int, String> {
        val svc = ensureService()
            ?: return -1 to lastBindError.ifEmpty { "Shizuku 未连接" }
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
