package com.yihuan.assistant

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.view.Display
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.random.Random

/** One daily routine: a sequence of "find this text and tap it" steps. */
data class GameTask(
    val id: String,
    val name: String,
    val desc: String,
    val steps: List<Step>
)

sealed interface Step {
    /** OCR the screen, tap the first text containing [keyword]. */
    data class TapText(val keyword: String, val timeoutMs: Long = 8_000) : Step
    /** Tap a relative position (0..1 of screen size). */
    data class TapAt(val x: Float, val y: Float) : Step
    data class Swipe(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : Step
    data class Wait(val ms: Long) : Step
    data class Back(val times: Int = 1) : Step
    /** Type text (redeem code) via shell input / clipboard paste. */
    data class InputText(val text: String) : Step
}

val DAILY_TASKS = listOf(
    GameTask(
        "login_reward", "领取登录奖励", "点掉登录弹窗，领取每日登录奖励",
        listOf(
            Step.TapText("领取"), Step.Wait(800),
            Step.TapText("确定"), Step.TapText("关闭"), Step.Back()
        )
    ),
    GameTask(
        "daily_quest", "每日委托与日活", "打开任务面板，领取每日委托和活跃奖励",
        listOf(
            Step.TapText("任务"), Step.Wait(1200),
            Step.TapText("一键领取"), Step.TapText("领取"),
            Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "stamina", "都市活力", "查看并领取都市活力相关奖励",
        listOf(
            Step.TapText("都市活力"), Step.Wait(1200),
            Step.TapText("领取"), Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "shop", "古董店经营", "伊波恩古董店收取收益",
        listOf(
            Step.TapText("古董店"), Step.Wait(1500),
            Step.TapText("收取"), Step.TapText("领取"),
            Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "bond", "羁遇互动", "和角色互动、领取羁遇奖励",
        listOf(
            Step.TapText("羁遇"), Step.Wait(1200),
            Step.TapText("领取"), Step.TapText("对话"),
            Step.Wait(1000), Step.Back()
        )
    ),
    GameTask(
        "rewards", "领取游戏内奖励", "签到、活动、福利中心奖励一并领取",
        listOf(
            Step.TapText("签到"), Step.Wait(1000),
            Step.TapText("领取"), Step.TapText("确定"), Step.Back(),
            Step.TapText("活动"), Step.Wait(1200),
            Step.TapText("一键领取"), Step.TapText("领取"),
            Step.Wait(800), Step.Back(),
            Step.TapText("福利"), Step.Wait(1200),
            Step.TapText("一键领取"), Step.TapText("领取"),
            Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "mail", "领取邮件", "打开邮箱一键领取",
        listOf(
            Step.TapText("邮件"), Step.Wait(1200),
            Step.TapText("一键领取"), Step.TapText("全部领取"),
            Step.Wait(800), Step.Back()
        )
    )
)

/** 周常任务组（识别词未用真实画面校准，找不到会跳过并记日志）。 */
val WEEKLY_TASKS = listOf(
    GameTask(
        "weekly_reward", "周常奖励领取", "领取本周周常/活跃度周奖励（识别词未校准）",
        listOf(
            Step.TapText("周常"), Step.Wait(1200),
            Step.TapText("一键领取"), Step.TapText("领取"),
            Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "weekly_active", "活跃度周奖励", "任务面板领取周活跃奖励（识别词未校准）",
        listOf(
            Step.TapText("任务"), Step.Wait(1200),
            Step.TapText("周活跃"), Step.TapText("活跃度"),
            Step.TapText("一键领取"), Step.TapText("领取"),
            Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "weekly_shop", "周常商店兑换", "周常商店/兑换页领取或兑换（识别词未校准）",
        listOf(
            Step.TapText("商店"), Step.Wait(1200),
            Step.TapText("周常"), Step.TapText("兑换"),
            Step.Wait(800), Step.Back()
        )
    ),
    GameTask(
        "weekly_event", "周常活动奖励", "活动页领取本周活动奖励（识别词未校准）",
        listOf(
            Step.TapText("活动"), Step.Wait(1200),
            Step.TapText("周常"), Step.TapText("一键领取"),
            Step.TapText("领取"), Step.Wait(800), Step.Back()
        )
    )
)

val ALL_TASKS = DAILY_TASKS + WEEKLY_TASKS

object EngineState {
    val serviceReady = MutableStateFlow(false)
    val running = MutableStateFlow(false)
    val currentTask = MutableStateFlow<String?>(null)
    val log = MutableStateFlow<List<String>>(emptyList())

    /** 日志按账号档案隔离，切换档案显示各自日志。 */
    @Volatile var profileId: String = Profiles.DEFAULT_ID
    private val logsByProfile = mutableMapOf<String, List<String>>()

    fun switchProfile(id: String) {
        synchronized(logsByProfile) {
            logsByProfile[profileId] = log.value
            profileId = id
            log.value = logsByProfile[id] ?: emptyList()
        }
    }

    fun clearLog() {
        synchronized(logsByProfile) {
            log.value = emptyList()
            logsByProfile[profileId] = emptyList()
        }
    }

    // 本次运行统计，供完成通知摘要
    @Volatile var statTasksDone = 0
    @Volatile var statTaps = 0
    @Volatile var statMisses = 0

    fun addLog(line: String) {
        val time = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.CHINA)
            .format(java.util.Date())
        synchronized(logsByProfile) {
            log.value = (log.value + "[$time] $line").takeLast(300)
            logsByProfile[profileId] = log.value
        }
    }
}

class AutoService : AccessibilityService() {
    override fun onServiceConnected() {
        instance = this
        EngineState.serviceReady.value = true
        EngineState.addLog("自动化服务已连接")
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        if (instance == this) instance = null
        EngineState.serviceReady.value = false
        super.onDestroy()
    }

    suspend fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        dispatch(GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 60))
            .build())
    }

    suspend fun swipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        dispatch(GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 350))
            .build())
    }

    private suspend fun dispatch(gesture: GestureDescription) {
        suspendCancellableCoroutine { cont ->
            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(g: GestureDescription?) {
                    if (cont.isActive) cont.resume(Unit)
                }
                override fun onCancelled(g: GestureDescription?) {
                    if (cont.isActive) cont.resume(Unit)
                }
            }, null)
        }
    }

    /** Screenshot via accessibility API (Android 11+). */
    suspend fun screenshot(): Bitmap? {
        if (Build.VERSION.SDK_INT < 30) return null
        return suspendCancellableCoroutine { cont ->
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                mainExecutor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(result: ScreenshotResult) {
                        val bmp = Bitmap.wrapHardwareBuffer(
                            result.hardwareBuffer, result.colorSpace
                        )?.copy(Bitmap.Config.ARGB_8888, false)
                        result.hardwareBuffer.close()
                        if (cont.isActive) cont.resume(bmp)
                    }
                    override fun onFailure(errorCode: Int) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            )
        }
    }

    companion object {
        @Volatile var instance: AutoService? = null
    }
}

private val recognizer by lazy {
    TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
}

/** OCR the current screen; return (text, bounds) pairs. */
suspend fun ocrScreen(service: AutoService?): List<Pair<String, Rect>> {
    val bmp = (if (useVirtual) VirtualScreen.screenshot()
               else service?.screenshot()) ?: return emptyList()
    return withContext(Dispatchers.Default) {
        suspendCancellableCoroutine { cont ->
            recognizer.process(InputImage.fromBitmap(bmp, 0))
                .addOnSuccessListener { result ->
                    val out = mutableListOf<Pair<String, Rect>>()
                    for (block in result.textBlocks) {
                        for (line in block.lines) {
                            line.boundingBox?.let { out.add(line.text to it) }
                        }
                    }
                    if (cont.isActive) cont.resume(out)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(emptyList())
                }
        }
    }
}

/** Run selected tasks in order. Stops when EngineState.running flips off. */
@Volatile var useVirtual: Boolean = false

/** 返回 null 表示正常跑完；返回字符串为失败原因。 */
suspend fun runTasks(tasks: List<GameTask>, humanDelay: Boolean): String? {
    EngineState.statTasksDone = 0
    EngineState.statTaps = 0
    EngineState.statMisses = 0
    val service = AutoService.instance
    if (useVirtual) {
        if (!VirtualScreen.launchGame()) {
            return "虚拟屏启动游戏失败，详见日志"
        }
        delay(15_000)
    } else if (service == null) {
        EngineState.addLog("自动化服务没开，先去系统设置里开启无障碍")
        return "自动化服务没开，先去系统设置里开启无障碍"
    }
    val w = if (useVirtual) VirtualScreen.WIDTH.toFloat()
            else service!!.resources.displayMetrics.widthPixels.toFloat()
    val h = if (useVirtual) VirtualScreen.HEIGHT.toFloat()
            else service!!.resources.displayMetrics.heightPixels.toFloat()
    EngineState.running.value = true
    try {
        for (task in tasks) {
            if (!EngineState.running.value) break
            EngineState.currentTask.value = task.name
            EngineState.addLog("开始：${task.name}")
            for (step in task.steps) {
                if (!EngineState.running.value) break
                executeStep(service, step, w, h)
                if (humanDelay) delay(Random.nextLong(300, 900))
            }
            EngineState.statTasksDone++
            EngineState.addLog("完成：${task.name}")
        }
        EngineState.addLog("全部任务结束")
    } finally {
        EngineState.running.value = false
        EngineState.currentTask.value = null
    }
    return null
}

private suspend fun executeStep(
    service: AutoService?, step: Step, w: Float, h: Float
) {
    when (step) {
        is Step.Wait -> delay(step.ms)
        is Step.TapAt -> if (useVirtual) VirtualScreen.tap(step.x * w, step.y * h)
            else service?.tap(step.x * w, step.y * h)
        is Step.Swipe -> if (useVirtual) VirtualScreen.swipe(
            step.x1 * w, step.y1 * h, step.x2 * w, step.y2 * h
        ) else service?.swipe(step.x1 * w, step.y1 * h, step.x2 * w, step.y2 * h)
        is Step.Back -> repeat(step.times) {
            if (useVirtual) VirtualScreen.back()
            else service?.performGlobalAction(
                AccessibilityService.GLOBAL_ACTION_BACK
            )
            delay(500)
        }
        is Step.InputText -> {
            if (useVirtual) {
                val id = VirtualScreen.displayId.value
                if (id != null) {
                    ShizukuShell.exec("input -d $id text ${step.text}")
                }
            } else {
                // Main screen: put on clipboard, long-press field, paste.
                val cm = service?.getSystemService(
                    android.content.Context.CLIPBOARD_SERVICE
                ) as? android.content.ClipboardManager
                cm?.setPrimaryClip(
                    android.content.ClipData.newPlainText("code", step.text)
                )
                delay(400)
                executeStep(service, Step.TapText("粘贴", 3_000), w, h)
            }
            delay(600)
        }
        is Step.TapText -> {
            val deadline = System.currentTimeMillis() + step.timeoutMs
            var found = false
            while (System.currentTimeMillis() < deadline &&
                EngineState.running.value
            ) {
                val texts = ocrScreen(service)
                val hit = texts.firstOrNull { it.first.contains(step.keyword) }
                if (hit != null) {
                    val r = hit.second
                    if (useVirtual) {
                        VirtualScreen.tap(
                            r.centerX().toFloat(), r.centerY().toFloat()
                        )
                    } else {
                        service?.tap(
                            r.centerX().toFloat(), r.centerY().toFloat()
                        )
                    }
                    EngineState.statTaps++
                    EngineState.addLog("点按「${hit.first}」")
                    found = true
                    break
                }
                delay(700)
            }
            if (!found) {
                EngineState.statMisses++
                EngineState.addLog("没找到「${step.keyword}」，跳过")
            }
        }
    }
}


/** Redeem-code task built from user-entered codes (one per line). */
fun redeemTask(codes: List<String>): GameTask {
    val steps = mutableListOf<Step>(
        Step.TapText("兑换码"), Step.Wait(1200)
    )
    if (steps.size == 2) {
        // fall through: also try 礼包码 entry via second tap attempt
        steps.add(Step.TapText("礼包码", 3_000))
    }
    for (code in codes) {
        steps.add(Step.TapText("输入", 3_000))
        steps.add(Step.InputText(code.trim()))
        steps.add(Step.TapText("兑换"))
        steps.add(Step.Wait(1200))
        steps.add(Step.TapText("确定", 3_000))
        steps.add(Step.TapText("领取", 3_000))
    }
    steps.add(Step.Back())
    return GameTask(
        "redeem", "兑换前瞻兑换码",
        "自动填入并兑换你填的兑换码", steps
    )
}
