package com.yihuan.assistant

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar

/** 账号档案：名称 + 服务器。任务勾选、兑换码、日志按档案隔离。 */
data class Profile(val id: String, val name: String, val server: String)

object Profiles {
    private const val KEY_LIST = "profiles"
    private const val KEY_CURRENT = "current_profile"
    const val DEFAULT_ID = "default"

    fun load(prefs: SharedPreferences): List<Profile> {
        val raw = prefs.getString(KEY_LIST, "") ?: ""
        val list = raw.lines().mapNotNull { line ->
            val p = line.split("\t")
            if (p.size == 3 && p[0].isNotBlank()) {
                Profile(p[0], p[1], p[2])
            } else null
        }
        if (list.isNotEmpty()) return list
        val server = prefs.getString("server", "官服") ?: "官服"
        return listOf(Profile(DEFAULT_ID, "默认档案", server))
    }

    fun save(prefs: SharedPreferences, list: List<Profile>) {
        prefs.edit().putString(
            KEY_LIST,
            list.joinToString("\n") {
                "${it.id}\t${it.name.replace("\t", " ")}\t${it.server}"
            }
        ).apply()
    }

    fun currentId(prefs: SharedPreferences): String =
        prefs.getString(KEY_CURRENT, DEFAULT_ID) ?: DEFAULT_ID

    fun setCurrent(prefs: SharedPreferences, id: String) {
        prefs.edit().putString(KEY_CURRENT, id).apply()
    }

    fun newId(): String = "p" + System.currentTimeMillis().toString(36)

    /** 档案隔离的 prefs 键。默认档案沿用旧键，老用户配置不丢。 */
    fun key(profileId: String, base: String): String =
        if (profileId == DEFAULT_ID) base else "prof_${profileId}_$base"
}

/** 本地通知：任务完成/失败摘要、定时提醒。 */
object Notify {
    private const val CHANNEL = "yihuan_tasks"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL, "任务通知",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply { description = "日常完成、失败与定时提醒" }
                )
            }
        }
    }

    fun post(context: Context, id: Int, title: String, text: String,
             autoStart: Boolean = false) {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (autoStart) putExtra("auto_start", true)
        }
        val pi = PendingIntent.getActivity(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(id, n)
        }
    }
}

/**
 * 定时自动启动：AlarmManager 非精确闹钟（setWindow，10 分钟窗口），
 * 不需要精确闹钟权限；到点发通知，点通知打开应用、同意免责声明后自动开始。
 * 系统省电策略可能推迟，应用被强行停止后闹钟失效（安卓限制）。
 */
object Schedule {
    private const val REQ = 7101

    fun nextTrigger(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun arm(context: Context) {
        val prefs = context.getSharedPreferences("yihuan", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("schedule_enabled", false)) return
        val hour = prefs.getInt("schedule_hour", 8)
        val minute = prefs.getInt("schedule_minute", 0)
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = pending(context)
        runCatching {
            am.setWindow(
                AlarmManager.RTC_WAKEUP, nextTrigger(hour, minute),
                10 * 60 * 1000L, pi
            )
        }
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java)
        runCatching { am.cancel(pending(context)) }
    }

    private fun pending(context: Context): PendingIntent {
        val intent = Intent(context, ScheduleReceiver::class.java)
        return PendingIntent.getBroadcast(
            context, REQ, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class ScheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("yihuan", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("schedule_enabled", false)) return
        Notify.post(
            context, 7102, "定时日常时间到",
            "点开异环薄荷助手，同意免责声明后自动开始做日常。",
            autoStart = true
        )
        // 尝试直接拉起（后台启动可能被系统拦截，拦截时靠通知）
        runCatching {
            context.startActivity(
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("auto_start", true)
                }
            )
        }
        Schedule.arm(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Schedule.arm(context)
        }
    }
}
