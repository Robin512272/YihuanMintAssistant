package com.yihuan.assistant

import android.app.Activity
import android.content.Context

// Pangle SDK removed in 0.5.4: it crashed the app at startup before
// any app code ran. Ads are stubbed out until a working integration
// is verified; the settings UI keeps the saved IDs.
object Ads {
    fun init(context: Context, appId: String) {
        EngineState.addLog("广告 SDK 已暂时移除（0.5.4），跳过初始化")
    }

    fun showReward(activity: Activity, codeId: String, onDone: () -> Unit) {
        onDone()
    }
}
