package com.yihuan.assistant

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateListOf
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.cos
import kotlin.math.sin

private val Cyan = Color(0xFF0891B2)
private val CyanBright = Color(0xFF22D3EE)

/** 默认主题色（青色），重置调色板时回到它。 */
private val DefaultThemeColor = Cyan

/** 调色板预设色：名字 to 颜色，第一个是默认青色。 */
private val ThemePresets = listOf(
    "青色" to Color(0xFF0891B2),
    "薄荷" to Color(0xFF0D9488),
    "绿色" to Color(0xFF16A34A),
    "蓝色" to Color(0xFF2563EB),
    "靛蓝" to Color(0xFF4F46E5),
    "紫色" to Color(0xFF7C3AED),
    "粉色" to Color(0xFFDB2777),
    "红色" to Color(0xFFDC2626),
    "橙色" to Color(0xFFEA580C),
    "琥珀" to Color(0xFFD97706)
)

/** 把颜色按比例混向白色（amount 0=原色，1=白）。 */
private fun Color.towardWhite(amount: Float): Color = Color(
    red + (1f - red) * amount,
    green + (1f - green) * amount,
    blue + (1f - blue) * amount
)

/** 把颜色按比例混向黑色（amount 0=原色，1=黑）。 */
private fun Color.towardBlack(amount: Float): Color = Color(
    red * (1f - amount), green * (1f - amount), blue * (1f - amount)
)

/** 调整 HSL 明度到目标区间，保证深浅模式下主色都够醒目又不刺眼。 */
private fun Color.withLightnessIn(min: Float, max: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(toArgb(), hsv)
    // HSV 的 V 近似明度：太亮压暗、太暗提亮
    hsv[2] = hsv[2].coerceIn(min, max)
    if (hsv[1] < 0.25f) hsv[1] = 0.25f
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun Color.toHex(): String =
    "#%02X%02X%02X".format(
        (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()
    )

/** 解析色号：支持 #RRGGBB / RRGGBB / #AARRGGBB，失败返回 null。 */
private fun parseHexColor(text: String): Color? {
    val hex = text.trim().removePrefix("#")
    if (!hex.matches(Regex("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}"))) return null
    val rgb = if (hex.length == 8) hex.substring(2) else hex
    return Color(0xFF000000L or rgb.toLong(16))
}

/** 由主题种子色生成整套配色，深色模式自动提亮主色。 */
private fun themeScheme(seed: Color, dark: Boolean) = if (dark) {
    val primary = seed.withLightnessIn(0.72f, 0.95f).towardWhite(0.18f)
    darkColorScheme(
        primary = primary,
        onPrimary = seed.towardBlack(0.72f),
        primaryContainer = seed.towardBlack(0.62f),
        onPrimaryContainer = seed.towardWhite(0.78f),
        secondary = primary.towardWhite(0.25f),
        secondaryContainer = seed.towardBlack(0.58f),
        onSecondaryContainer = seed.towardWhite(0.8f),
        background = seed.towardBlack(0.88f),
        surface = seed.towardBlack(0.82f),
        surfaceVariant = seed.towardBlack(0.74f),
        onSurface = seed.towardWhite(0.9f),
        onSurfaceVariant = seed.towardWhite(0.62f)
    )
} else {
    val primary = seed.withLightnessIn(0.3f, 0.62f)
    lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = seed.towardWhite(0.84f),
        onPrimaryContainer = seed.towardBlack(0.45f),
        secondary = seed.towardWhite(0.25f),
        secondaryContainer = seed.towardWhite(0.84f),
        onSecondaryContainer = seed.towardBlack(0.45f),
        background = seed.towardWhite(0.95f),
        surface = Color.White,
        surfaceVariant = seed.towardWhite(0.88f),
        onSurface = seed.towardBlack(0.78f),
        onSurfaceVariant = seed.towardBlack(0.38f)
    )
}

class MainActivity : ComponentActivity() {
    private val autoStartRequest =
        androidx.compose.runtime.mutableStateOf(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("auto_start", false)) {
            autoStartRequest.value = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (intent?.getBooleanExtra("auto_start", false) == true) {
            autoStartRequest.value = true
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        val prefs = getSharedPreferences("yihuan", MODE_PRIVATE)
        setContent {
            val dark = isSystemInDarkTheme()
            // uiMode 由 Activity 自己处理（configChanges），不重建；
            // 系统栏图标明暗随深浅色即时切换，避免浅色图标留在深色背景上
            val view = LocalView.current
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
            var monet by remember {
                mutableStateOf(prefs.getBoolean("monet", false))
            }
            var themeColor by remember {
                mutableStateOf(
                    Color(
                        prefs.getInt(
                            "theme_color", DefaultThemeColor.toArgb()
                        )
                    )
                )
            }
            val context = LocalContext.current
            val scheme = when {
                monet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                    if (dark) dynamicDarkColorScheme(context)
                    else dynamicLightColorScheme(context)
                else -> themeScheme(themeColor, dark)
            }
            MaterialTheme(colorScheme = scheme) {
                App(
                    prefs, monet, { monet = it },
                    themeColor, autoStartRequest
                ) { color ->
                    themeColor = color
                    prefs.edit().putInt("theme_color", color.toArgb())
                        .apply()
                }
            }
        }
    }
}

private data class Tab(val title: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("首页", Icons.Default.Home),
    Tab("任务", Icons.AutoMirrored.Filled.List),
    Tab("日志", Icons.AutoMirrored.Filled.Article),
    Tab("设置", Icons.Default.Settings)
)

@Composable
private fun RingLogo(sizeDp: Int, progress: Float = 1f, rotation: Float = 0f) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(Modifier.size(sizeDp.dp)) {
        val stroke = size.minDimension * 0.09f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(primary.copy(alpha = 0.30f * progress), Color.Transparent)
            ),
            radius = size.minDimension / 2
        )
        val inset = stroke
        drawArc(
            color = primary.copy(alpha = 0.25f),
            startAngle = rotation + 40f, sweepAngle = 360f, useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            style = Stroke(width = stroke * 0.35f)
        )
        drawArc(
            brush = Brush.sweepGradient(
                listOf(primary, secondary, primary.towardWhite(0.45f), primary)
            ),
            startAngle = rotation - 60f,
            sweepAngle = 300f * progress,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        val angle = Math.toRadians((rotation + 240f).toDouble())
        val r = size.minDimension / 2 - stroke / 2
        drawCircle(
            color = primary.towardWhite(0.45f),
            radius = stroke * 0.55f * progress,
            center = Offset(
                center.x + (r * cos(angle)).toFloat(),
                center.y + (r * sin(angle)).toFloat()
            )
        )
        drawCircle(color = primary, radius = stroke * 0.8f * progress)
    }
}

@Composable
private fun SplashOverlay() {
    val scale = remember { Animatable(0.6f) }
    val alpha = remember { Animatable(0f) }
    val transition = rememberInfiniteTransition(label = "splash")
    val floatY by transition.animateFloat(
        initialValue = -6f, targetValue = 6f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = LinearEasing), RepeatMode.Reverse
        ),
        label = "float"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(700, easing = LinearEasing), RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                1f, spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        alpha.animateTo(1f, tween(600))
    }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.background
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.alpha(alpha.value)
        ) {
            Box(contentAlignment = Alignment.Center) {
                val sparkle = MaterialTheme.colorScheme.secondary
                Canvas(Modifier.size(230.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                sparkle.copy(alpha = 0.35f * twinkle),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension / 2
                    )
                    val spots = listOf(
                        Offset(size.width * 0.12f, size.height * 0.2f),
                        Offset(size.width * 0.88f, size.height * 0.3f),
                        Offset(size.width * 0.8f, size.height * 0.85f),
                        Offset(size.width * 0.18f, size.height * 0.8f)
                    )
                    spots.forEach { c ->
                        val r = 7.dp.toPx() * twinkle
                        drawLine(
                            sparkle, Offset(c.x - r, c.y),
                            Offset(c.x + r, c.y), strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            sparkle, Offset(c.x, c.y - r),
                            Offset(c.x, c.y + r), strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.splash_logo),
                    contentDescription = "异环薄荷助手",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(168.dp)
                        .scale(scale.value)
                        .offset(y = floatY.dp)
                        .clip(RoundedCornerShape(44.dp))
                        .shadow(18.dp, RoundedCornerShape(44.dp))
                )
            }
            Text(
                "异环薄荷助手", fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "日常交给薄荷，海特洛留给你",
                color = MaterialTheme.colorScheme.primary, fontSize = 14.sp
            )
        }
    }
}

/**
 * 主题调色板：预设色圆点 + 色号输入 + 重置。
 * 莫奈开启时以壁纸色为准，在这里选色会自动关闭莫奈。
 */
@Composable
private fun ThemePalette(
    monet: Boolean,
    themeColor: Color,
    onPick: (Color) -> Unit
) {
    var hexInput by remember(themeColor) {
        mutableStateOf(themeColor.toHex())
    }
    var hexError by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        SettingRow(
            Icons.Default.Favorite, "主题色",
            if (monet) {
                "莫奈取色开启中，以壁纸色为准；在这里选色会自动关闭莫奈"
            } else {
                "当前 ${themeColor.toHex()} · 跟随系统深浅色，深色下自动提亮"
            }
        ) {
            Box(
                Modifier.size(30.dp).clip(CircleShape)
                    .background(themeColor)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSurfaceVariant
                            .copy(alpha = 0.35f),
                        CircleShape
                    )
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            ThemePresets.forEach { (name, color) ->
                val selected = !monet &&
                    color.toArgb() == themeColor.toArgb()
                Box(
                    Modifier.size(42.dp).clip(CircleShape)
                        .background(color)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    3.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape
                                )
                            } else Modifier
                        )
                        .clickable {
                            hexError = null
                            onPick(color)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            Icons.Default.Check, name,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
        ) {
            OutlinedTextField(
                value = hexInput,
                onValueChange = {
                    hexInput = it
                    hexError = null
                },
                label = { Text("色号") },
                placeholder = { Text("#0E7490") },
                singleLine = true,
                isError = hexError != null,
                supportingText = {
                    Text(
                        hexError ?: "填十六进制色号，如 #0E7490 或 0E7490"
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.size(10.dp))
            Button(
                onClick = {
                    val parsed = parseHexColor(hexInput)
                    if (parsed == null) {
                        hexError =
                            "色号格式不对，填 6 位十六进制，如 #0E7490"
                    } else {
                        hexError = null
                        onPick(parsed)
                    }
                },
                shape = RoundedCornerShape(999.dp)
            ) { Text("应用") }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 8.dp, top = 2.dp)
        ) {
            TextButton(onClick = {
                hexError = null
                onPick(DefaultThemeColor)
            }) { Text("重置为默认青色") }
            if (monet) {
                Text(
                    "当前显示的是壁纸色",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, color = MaterialTheme.colorScheme.primary,
        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    desc: String,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (desc.isNotEmpty()) {
                Text(
                    desc, fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing()
    }
}

@Composable
private fun GroupCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) { Column { content() } }
}

private fun taskIcon(id: String): ImageVector = when (id) {
    "login_reward" -> Icons.Default.CardGiftcard
    "daily_quest" -> Icons.Default.CheckCircle
    "stamina" -> Icons.Default.Bolt
    "shop" -> Icons.Default.Storefront
    "bond" -> Icons.Default.Favorite
    "rewards" -> Icons.Default.CleaningServices
    "mail" -> Icons.Default.Mail
    else -> Icons.Default.Description
}

@Composable
private fun FloatingNav(
    pagerState: androidx.compose.foundation.pager.PagerState,
    scope: kotlinx.coroutines.CoroutineScope,
    modifier: Modifier = Modifier
) {
    // Floating navigation bar: draggable elastic pill, spring physics
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .widthIn(max = 540.dp)
            .fillMaxWidth()
    ) {
        BoxWithConstraints(
            Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemWidth = maxWidth / TABS.size
            val density = androidx.compose.ui.platform.LocalDensity.current
            val itemWidthPx = with(density) { itemWidth.toPx() }
            // pill position read in layout phase (offset lambda below),
            // so per-frame page movement does not recompose the nav bar.
            // Elastic bounce lives only on the pill/icon, never the page:
            // page scroll above is critically damped (no overshoot).
            val pillBounce = remember { Animatable(1f) }
            val settledPage by remember {
                derivedStateOf { pagerState.settledPage }
            }
            LaunchedEffect(settledPage) {
                pillBounce.snapTo(1.18f)
                pillBounce.animateTo(
                    1f,
                    spring(
                        dampingRatio = 0.38f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            val screenWidthPx = with(density) {
                androidx.compose.ui.platform.LocalConfiguration.current
                    .screenWidthDp.dp.toPx()
            }
            // big sliding indicator pill, follows page in real time
            Box(
                Modifier
                    .offset {
                        val pos = (pagerState.currentPage +
                            pagerState.currentPageOffsetFraction)
                            .coerceIn(0f, TABS.lastIndex.toFloat())
                        androidx.compose.ui.unit.IntOffset(
                            (itemWidthPx * pos).toInt(), 0
                        )
                    }
                    .graphicsLayer {
                        scaleX = pillBounce.value
                    }
                    .size(width = itemWidth, height = 62.dp)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        MaterialTheme.colorScheme.primaryContainer
                    )
            )
            Row(
                Modifier.fillMaxWidth()
                    .pointerInput(itemWidthPx, screenWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val idx = (offset.x / itemWidthPx)
                                    .toInt()
                                    .coerceIn(0, TABS.lastIndex)
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        idx,
                                        animationSpec = spring(
                                            dampingRatio = 1f,
                                            stiffness =
                                                Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    pagerState.scroll {
                                        scrollBy(
                                            dragAmount *
                                                (screenWidthPx /
                                                    itemWidthPx)
                                        )
                                    }
                                }
                            },
                            onDragEnd = {
                                val idx = kotlin.math.round(
                                    pagerState.currentPage +
                                        pagerState
                                            .currentPageOffsetFraction
                                ).toInt()
                                    .coerceIn(0, TABS.lastIndex)
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        idx,
                                        animationSpec = spring(
                                            dampingRatio = 1f,
                                            stiffness =
                                                Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        pagerState.currentPage,
                                        animationSpec = spring(
                                            dampingRatio = 1f,
                                            stiffness =
                                                Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        )
                    }
            ) {
                TABS.forEachIndexed { index, t ->
                    val selected by remember(index) {
                        derivedStateOf {
                            pagerState.currentPage == index
                        }
                    }
                    val iconScale = animateFloatAsState(
                        if (selected) 1.1f else 1f,
                        spring(
                            dampingRatio = 0.42f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navIcon"
                    )
                    val iconY = animateFloatAsState(
                        if (selected) (-3f) else 0f,
                        spring(
                            dampingRatio = 0.45f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navIconY"
                    )
                    val tint by animateColorAsState(
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        tween(200), label = "navTint"
                    )
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f).height(62.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = remember {
                                    androidx.compose.foundation
                                        .interaction
                                        .MutableInteractionSource()
                                },
                                indication = null
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        index,
                                        animationSpec = spring(
                                            dampingRatio = 1f,
                                            stiffness =
                                                Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                    ) {
                        Icon(
                            t.icon, t.title, tint = tint,
                            modifier = Modifier.size(24.dp)
                                .graphicsLayer {
                                    scaleX = iconScale.value
                                    scaleY = iconScale.value
                                    translationY =
                                        iconY.value * density.density
                                }
                        )
                        Text(
                            t.title, fontSize = 13.sp,
                            fontWeight = if (selected) {
                                FontWeight.SemiBold
                            } else FontWeight.Normal,
                            color = tint
                        )
                    }
                }
            }
        }
    }

}

private const val PRO_URL = "https://yihuan-mint-relay.3625489414.workers.dev/pro"
private const val OFFICIAL_SITE_URL = "https://is.gd/dnCh2Y"
private const val GITHUB_URL =
    "https://github.com/Robin512272/YihuanMintAssistant"

@Composable
private fun ProPromoCard(onClose: () -> Unit, onOpen: () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0E7490), Cyan, Color(0xFF0D9488))
                )
            )
            .clickable { onOpen() }
            .padding(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.splash_logo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "异环薄荷助手 Pro", color = Color.White,
                        fontSize = 19.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "3 天免费试用", color = Color.White,
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Box(
                    Modifier.size(30.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Close, "关闭推广",
                        tint = Color.White, modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            listOf(
                "写一句提示词，AI 帮你操作游戏",
                "开箱即用，不用自己接 API",
                "多账号、定时开始、失败自动重试"
            ).forEach { line ->
                Row(
                    Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle, null,
                        tint = Color(0xFFA5F3FC),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        line, color = Color.White.copy(alpha = 0.94f),
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "5 元/月 · 20 元永久", color = Color.White,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                ) {
                    Text(
                        "了解 Pro", color = Color(0xFF0E7490),
                        fontSize = 14.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


private const val VERSION_URL =
    "https://yihuan-mint-relay.3625489414.workers.dev/v1/version"

private data class UpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val url: String,
    val notes: String
)

private suspend fun fetchStandardUpdate(): UpdateInfo? =
    withContext(Dispatchers.IO) {
        val conn = URL(VERSION_URL).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"
            if (conn.responseCode != 200) return@withContext null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val std = JSONObject(text).optJSONObject("standard")
                ?: return@withContext null
            UpdateInfo(
                versionCode = std.optLong("versionCode", 0L),
                versionName = std.optString("versionName", ""),
                url = std.optString("url", ""),
                notes = std.optString("notes", "")
            )
        } finally {
            conn.disconnect()
        }
    }

/** 应用内下载更新包到缓存目录，onProgress(已下载字节, 总字节)，总字节 -1 表示未知。 */
private suspend fun downloadUpdateApk(
    context: Context,
    url: String,
    onProgress: (Long, Long) -> Unit
): File = withContext(Dispatchers.IO) {
    val dir = File(context.cacheDir, "update").apply { mkdirs() }
    val tmp = File(dir, "update.apk.tmp")
    val dest = File(dir, "update.apk")
    tmp.delete()
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.instanceFollowRedirects = true
        if (conn.responseCode != 200) {
            throw IllegalStateException("HTTP ${conn.responseCode}")
        }
        val total = conn.contentLengthLong
        var done = 0L
        conn.inputStream.use { input ->
            FileOutputStream(tmp).use { out ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    done += n
                    onProgress(done, total)
                }
            }
        }
        if (total > 0 && done < total) throw IllegalStateException("下载不完整")
    } catch (e: CancellationException) {
        tmp.delete()
        throw e
    } catch (e: Exception) {
        tmp.delete()
        throw e
    } finally {
        conn.disconnect()
    }
    dest.delete()
    if (!tmp.renameTo(dest)) {
        tmp.copyTo(dest, overwrite = true)
        tmp.delete()
    }
    dest
}

private fun canInstallPackages(context: Context): Boolean =
    context.packageManager.canRequestPackageInstalls()

private fun openInstallPermissionSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

private fun installApk(context: Context, file: File): Boolean = runCatching {
    val uri = FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", file
    )
    context.startActivity(
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK
            )
        }
    )
    true
}.getOrDefault(false)

@Composable
private fun App(
    prefs: android.content.SharedPreferences,
    monet: Boolean,
    onMonetChange: (Boolean) -> Unit,
    themeColor: Color,
    autoStartRequest: androidx.compose.runtime.MutableState<Boolean>,
    onThemeColorChange: (Color) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val serviceReady by EngineState.serviceReady.collectAsState()
    val running by EngineState.running.collectAsState()
    val currentTask by EngineState.currentTask.collectAsState()
    val log by EngineState.log.collectAsState()
    val profiles = remember {
        mutableStateListOf<Profile>().apply { addAll(Profiles.load(prefs)) }
    }
    var currentProfileId by remember {
        mutableStateOf(
            Profiles.currentId(prefs).takeIf { id ->
                profiles.any { it.id == id }
            } ?: profiles.first().id
        )
    }
    val currentProfile: Profile =
        profiles.firstOrNull { it.id == currentProfileId }
            ?: profiles.first()
    val enabled = remember {
        mutableStateMapOf<String, Boolean>().apply {
            ALL_TASKS.forEach {
                put(
                    it.id,
                    prefs.getBoolean(
                        Profiles.key(currentProfileId, it.id),
                        !it.id.startsWith("weekly")
                    )
                )
            }
        }
    }
    var humanDelay by remember {
        mutableStateOf(prefs.getBoolean("human_delay", true))
    }
    var virtual by remember {
        mutableStateOf(prefs.getBoolean("virtual", false))
    }
    val virtualStatus by VirtualScreen.status.collectAsState()
    var shizukuStatus by remember { mutableStateOf(ShizukuShell.status()) }
    var codes by remember {
        mutableStateOf(
            prefs.getString(
                Profiles.key(currentProfileId, "redeem_codes"), ""
            ) ?: ""
        )
    }
    var showAddProfile by remember { mutableStateOf(false) }
    var showStartConfirm by remember { mutableStateOf(false) }
    var scheduleEnabled by remember {
        mutableStateOf(prefs.getBoolean("schedule_enabled", false))
    }
    var scheduleHour by remember {
        mutableStateOf(prefs.getInt("schedule_hour", 8))
    }
    var scheduleMinute by remember {
        mutableStateOf(prefs.getInt("schedule_minute", 0))
    }
    var notifyEnabled by remember {
        mutableStateOf(prefs.getBoolean("notify_enabled", true))
    }
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    fun ensureNotifPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            notifPermLauncher.launch(
                android.Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }
    var adAppId by remember {
        mutableStateOf(prefs.getString("ad_app_id", "") ?: "")
    }
    var adCodeId by remember {
        mutableStateOf(prefs.getString("ad_code_id", "") ?: "")
    }
    var adEnabled by remember {
        mutableStateOf(prefs.getBoolean("ad_enabled", true))
    }
    LaunchedEffect(adAppId) {
        if (adAppId.isNotBlank()) Ads.init(context, adAppId)
    }
    var server by remember { mutableStateOf(currentProfile.server) }
    VirtualScreen.selectedServer = server
    LaunchedEffect(Unit) {
        EngineState.switchProfile(currentProfileId)
        if (scheduleEnabled) Schedule.arm(context)
    }
    fun reloadProfileConfig(id: String) {
        ALL_TASKS.forEach {
            enabled[it.id] = prefs.getBoolean(
                Profiles.key(id, it.id), !it.id.startsWith("weekly")
            )
        }
        codes = prefs.getString(
            Profiles.key(id, "redeem_codes"), ""
        ) ?: ""
    }
    fun switchProfile(profile: Profile) {
        if (running) {
            EngineState.addLog("运行中不能切换档案，先停止")
            return
        }
        currentProfileId = profile.id
        Profiles.setCurrent(prefs, profile.id)
        server = profile.server
        VirtualScreen.selectedServer = profile.server
        reloadProfileConfig(profile.id)
        EngineState.switchProfile(profile.id)
        EngineState.addLog(
            "已切换到档案「${profile.name}」（${profile.server}）"
        )
    }
    var promoHiddenUntil by remember {
        mutableStateOf(prefs.getLong("pro_promo_hidden_until", 0L))
    }
    val localVersionCode = remember {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0).longVersionCode
        }.getOrDefault(0L)
    }
    val localVersionName = remember {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0).versionName ?: ""
        }.getOrDefault("")
    }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    // null 不弹；"update" 有更新；"latest" 已最新；"failed" 检查失败
    var updateDialog by remember { mutableStateOf<String?>(null) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var downloadDone by remember { mutableStateOf(0L) }
    var downloadTotal by remember { mutableStateOf(-1L) }
    var pendingApk by remember { mutableStateOf<File?>(null) }
    LaunchedEffect(Unit) {
        runCatching { fetchStandardUpdate() }.getOrNull()?.let { info ->
            if (info.versionCode > localVersionCode && info.url.isNotBlank()) {
                updateInfo = info
            }
        }
    }
    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure { EngineState.addLog("打不开浏览器，下载地址：$url") }
    }
    fun checkUpdateManually() {
        if (checkingUpdate) return
        checkingUpdate = true
        scope.launch {
            val info = runCatching { fetchStandardUpdate() }.getOrNull()
            checkingUpdate = false
            when {
                info == null -> updateDialog = "failed"
                info.versionCode > localVersionCode && info.url.isNotBlank() -> {
                    updateInfo = info
                    updateDialog = "update"
                }
                else -> updateDialog = "latest"
            }
        }
    }
    fun startInAppUpdate(info: UpdateInfo) {
        if (downloadJob?.isActive == true) return
        if (!canInstallPackages(context)) {
            updateDialog = "install_permission"
            return
        }
        downloadDone = 0L
        downloadTotal = -1L
        updateDialog = "downloading"
        downloadJob = scope.launch {
            try {
                val file = downloadUpdateApk(context, info.url) { done, total ->
                    val oldPct = if (downloadTotal > 0)
                        downloadDone * 100 / downloadTotal else -1L
                    val newPct = if (total > 0) done * 100 / total else -1L
                    if (newPct != oldPct || total != downloadTotal) {
                        downloadDone = done
                        downloadTotal = total
                    }
                }
                pendingApk = file
                if (!canInstallPackages(context)) {
                    updateDialog = "install_permission"
                } else if (installApk(context, file)) {
                    updateDialog = null
                } else {
                    updateDialog = "download_failed"
                }
            } catch (e: CancellationException) {
                updateDialog = null
                throw e
            } catch (e: Exception) {
                EngineState.addLog("更新下载失败：${e.message}")
                updateDialog = "download_failed"
            }
        }
    }
    fun openProPage() {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(PRO_URL))
            )
        }.onFailure { EngineState.addLog("打不开浏览器，Pro 下载页：$PRO_URL") }
    }
    fun openOfficialSite() {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(OFFICIAL_SITE_URL))
            )
        }.onFailure {
            EngineState.addLog("打不开浏览器，官网：$OFFICIAL_SITE_URL")
        }
    }
    fun openGithub() {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL))
            )
        }.onFailure {
            EngineState.addLog("打不开浏览器，GitHub：$GITHUB_URL")
        }
    }
    val pagerState = rememberPagerState(pageCount = { TABS.size })
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(1800); showSplash = false }
    var showDisclaimer by remember { mutableStateOf(true) }
    var countdown by remember { mutableStateOf(10) }
    LaunchedEffect(showDisclaimer, showSplash) {
        if (showDisclaimer && !showSplash) {
            countdown = 10
            while (countdown > 0) {
                delay(1000)
                countdown--
            }
        }
    }

    fun doStart() {
        val profile = currentProfile
        val selected = ALL_TASKS.filter {
            enabled[it.id] ?: !it.id.startsWith("weekly")
        } + listOfNotNull(
            codes.lines().map { it.trim() }
                .filter { it.isNotEmpty() }
                .takeIf { it.isNotEmpty() }
                ?.let { redeemTask(it) }
        )
        if (selected.isEmpty()) {
            EngineState.addLog("没有勾选任何任务，先去任务页勾选")
            return
        }
        useVirtual = virtual
        EngineState.addLog(
            "档案「${profile.name}」（${profile.server}）开始，" +
                "共 ${selected.size} 项任务"
        )
        fun launch() {
            scope.launch {
                val failure = runTasks(selected, humanDelay)
                if (notifyEnabled) {
                    if (failure != null) {
                        Notify.post(
                            context, 7103, "日常运行失败",
                            "档案「${profile.name}」：$failure"
                        )
                    } else {
                        Notify.post(
                            context, 7103, "日常已完成",
                            "档案「${profile.name}」完成 " +
                                "${EngineState.statTasksDone}/" +
                                "${selected.size} 项，点按 " +
                                "${EngineState.statTaps} 次，未找到 " +
                                "${EngineState.statMisses} 处" +
                                if (EngineState.statMisses > 0) {
                                    "（识别词未校准，可看日志）"
                                } else ""
                        )
                    }
                }
            }
        }
        val activity = context as? Activity
        if (adEnabled && adAppId.isNotBlank() &&
            adCodeId.isNotBlank() && activity != null
        ) {
            Ads.showReward(activity, adCodeId) { launch() }
        } else {
            launch()
        }
    }

    fun startOrStop() {
        if (running) {
            EngineState.running.value = false
            EngineState.addLog("已手动停止")
        } else {
            showStartConfirm = true
        }
    }

    // 定时通知点开后，同意免责声明即自动开始
    LaunchedEffect(autoStartRequest.value, showDisclaimer, showSplash) {
        if (autoStartRequest.value && !showDisclaimer && !showSplash &&
            !running
        ) {
            autoStartRequest.value = false
            EngineState.addLog("定时自动启动")
            doStart()
        }
    }

    @Composable
    fun ShizukuRow() {
        SettingRow(
            Icons.Default.Shield, "Shizuku",
            when (shizukuStatus) {
                ShizukuShell.Status.READY -> "已就绪"
                ShizukuShell.Status.NEED_PERMISSION -> "在运行，还没授权本应用"
                ShizukuShell.Status.NOT_RUNNING -> "没检测到，先打开 Shizuku 并启动"
            }
        ) {
            if (shizukuStatus != ShizukuShell.Status.READY) {
                TextButton(onClick = {
                    when (shizukuStatus) {
                        ShizukuShell.Status.NEED_PERMISSION ->
                            ShizukuShell.requestPermission(1)
                        else -> {
                            val launch = context.packageManager
                                .getLaunchIntentForPackage(
                                    "moe.shizuku.privileged.api"
                                )
                            if (launch != null) {
                                context.startActivity(launch)
                            } else {
                                EngineState.addLog("还没安装 Shizuku")
                            }
                        }
                    }
                    shizukuStatus = ShizukuShell.status()
                }) {
                    Text(
                        if (shizukuStatus ==
                            ShizukuShell.Status.NEED_PERMISSION
                        ) "授权" else "连接"
                    )
                }
            }
        }
    }

    @Composable
    fun VirtualRow() {
        SettingRow(
            Icons.Default.Tv, "虚拟屏后台运行",
            if (virtual) virtualStatus
            else "游戏在后台虚拟屏里跑，手机能干别的"
        ) {
            Switch(
                checked = virtual,
                onCheckedChange = {
                    virtual = it
                    useVirtual = it
                    prefs.edit().putBoolean("virtual", it).apply()
                    if (it) {
                        if (ShizukuShell.status() ==
                            ShizukuShell.Status.NEED_PERMISSION
                        ) {
                            ShizukuShell.requestPermission(1)
                        }
                        scope.launch { VirtualScreen.ensure() }
                    }
                }
            )
        }
    }

    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        val isTablet = maxWidth >= 600.dp
        Column(
            Modifier.fillMaxSize()
                .widthIn(max = if (isTablet) 900.dp else maxWidth)
                .align(Alignment.TopCenter)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                beyondViewportPageCount = 1
            ) { page ->
                val currentTab = TABS[page].title
            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp)
            ) {
                when (currentTab) {
                    "首页" -> {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(
                                        R.drawable.splash_logo
                                    ),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(56.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Spacer(Modifier.size(14.dp))
                                Column {
                                    Text(
                                        "异环薄荷助手", fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "日常交给薄荷，海特洛留给你",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                updateInfo?.let { info ->
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(0xFFE5484D))
                                            .clickable { updateDialog = "update" }
                                            .padding(
                                                horizontal = 14.dp,
                                                vertical = 8.dp
                                            )
                                    ) {
                                        Text(
                                            "有更新 v${info.versionName}",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        if (System.currentTimeMillis() >= promoHiddenUntil) {
                            item {
                                Spacer(Modifier.height(16.dp))
                                ProPromoCard(
                                    onClose = {
                                        promoHiddenUntil =
                                            System.currentTimeMillis() +
                                                7L * 24 * 3600 * 1000
                                        prefs.edit().putLong(
                                            "pro_promo_hidden_until",
                                            promoHiddenUntil
                                        ).apply()
                                    },
                                    onOpen = { openProPage() }
                                )
                            }
                        }
                        item { SectionTitle("账号档案") }
                        item {
                            GroupCard {
                                SettingRow(
                                    Icons.Default.Person,
                                    "当前档案：${currentProfile.name}",
                                    "${currentProfile.server} · " +
                                        "任务配置与日志按档案隔离"
                                ) {
                                    TextButton(
                                        onClick = { showAddProfile = true }
                                    ) {
                                        Icon(Icons.Default.Add, null)
                                        Text("添加")
                                    }
                                }
                                FlowRow(
                                    Modifier.padding(
                                        start = 16.dp, end = 16.dp,
                                        bottom = 8.dp
                                    ),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    profiles.forEach { profile ->
                                        val selected =
                                            profile.id == currentProfileId
                                        Box(
                                            Modifier
                                                .clip(
                                                    RoundedCornerShape(999.dp)
                                                )
                                                .background(
                                                    if (selected) {
                                                        MaterialTheme
                                                            .colorScheme
                                                            .primary
                                                    } else {
                                                        MaterialTheme
                                                            .colorScheme
                                                            .surfaceVariant
                                                    }
                                                )
                                                .clickable {
                                                    switchProfile(profile)
                                                }
                                                .padding(
                                                    horizontal = 16.dp,
                                                    vertical = 9.dp
                                                )
                                        ) {
                                            Text(
                                                "${profile.name} · " +
                                                    profile.server,
                                                fontSize = 14.sp,
                                                fontWeight =
                                                    FontWeight.SemiBold,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme
                                                        .onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme
                                                        .onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                                if (profiles.size > 1) {
                                    Box(
                                        Modifier.clickable {
                                            if (running) {
                                                EngineState.addLog(
                                                    "运行中不能删除档案"
                                                )
                                            } else {
                                                val removed = currentProfile
                                                profiles.remove(removed)
                                                Profiles.save(
                                                    prefs, profiles.toList()
                                                )
                                                switchProfile(
                                                    profiles.first()
                                                )
                                                EngineState.addLog(
                                                    "已删除档案「" +
                                                        "${removed.name}」"
                                                )
                                            }
                                        }
                                    ) {
                                        SettingRow(
                                            Icons.Default.Delete,
                                            "删除当前档案",
                                            "只删档案与它的任务配置，" +
                                                "不影响游戏账号"
                                        )
                                    }
                                }
                            }
                        }
                        item { SectionTitle("游戏") }
                        item {
                            GroupCard {
                                SettingRow(
                                    Icons.Default.SportsEsports,
                                    "游戏客户端", "$server · 点下方切换"
                                )
                                FlowRow(
                                    Modifier.padding(
                                        start = 16.dp, end = 16.dp, bottom = 16.dp
                                    ),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    VirtualScreen.SERVERS.forEach { (name, _) ->
                                        val selected = server == name
                                        Box(
                                            Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(
                                                    if (selected) {
                                                        MaterialTheme.colorScheme
                                                            .primary
                                                    } else {
                                                        MaterialTheme.colorScheme
                                                            .surfaceVariant
                                                    }
                                                )
                                                .clickable {
                                                    server = name
                                                    VirtualScreen
                                                        .selectedServer = name
                                                    val idx = profiles
                                                        .indexOfFirst {
                                                            it.id ==
                                                                currentProfileId
                                                        }
                                                    if (idx >= 0) {
                                                        profiles[idx] =
                                                            profiles[idx]
                                                                .copy(
                                                                    server =
                                                                        name
                                                                )
                                                        Profiles.save(
                                                            prefs,
                                                            profiles.toList()
                                                        )
                                                    }
                                                    prefs.edit()
                                                        .putString("server", name)
                                                        .apply()
                                                    EngineState.addLog(
                                                        "已切换到$name"
                                                    )
                                                }
                                                .padding(
                                                    horizontal = 18.dp,
                                                    vertical = 10.dp
                                                )
                                        ) {
                                            Text(
                                                name, fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme
                                                        .onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme
                                                        .onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item { SectionTitle("运行状态") }
                        item {
                            GroupCard {
                                VirtualRow()
                                ShizukuRow()
                                SettingRow(
                                    Icons.Default.CheckCircle, "自动化服务",
                                    if (serviceReady) "已开启"
                                    else "未开启，需要无障碍权限截图和点按"
                                ) {
                                    if (!serviceReady) {
                                        TextButton(onClick = {
                                            context.startActivity(
                                                Intent(
                                                    Settings
                                                        .ACTION_ACCESSIBILITY_SETTINGS
                                                )
                                            )
                                        }) { Text("去开启") }
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(22.dp))
                            Button(
                                onClick = { startOrStop() },
                                modifier = Modifier.fillMaxWidth().height(58.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (running) {
                                        Color(0xFFE5484D)
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            ) {
                                Icon(
                                    if (running) Icons.Default.Stop
                                    else Icons.Default.PlayArrow,
                                    null
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    if (running) {
                                        "停止（正在：${currentTask ?: "…"}）"
                                    } else {
                                        "开始做日常（${currentProfile.name}）"
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    "任务" -> {
                        item {
                            Text(
                                "任务", fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "勾选要做的日常，回首页点「开始」",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                        item {
                            SectionTitle(
                                "日常任务（档案：${currentProfile.name}）"
                            )
                        }
                        items(DAILY_TASKS) { task ->
                            GroupCard {
                                SettingRow(
                                    taskIcon(task.id), task.name, task.desc
                                ) {
                                    Switch(
                                        checked = enabled[task.id] ?: true,
                                        onCheckedChange = {
                                            enabled[task.id] = it
                                            prefs.edit().putBoolean(
                                                Profiles.key(
                                                    currentProfileId, task.id
                                                ), it
                                            ).apply()
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        item { SectionTitle("周常任务（识别词未校准）") }
                        items(WEEKLY_TASKS) { task ->
                            GroupCard {
                                SettingRow(
                                    taskIcon(task.id), task.name, task.desc
                                ) {
                                    Switch(
                                        checked = enabled[task.id] ?: false,
                                        onCheckedChange = {
                                            enabled[task.id] = it
                                            prefs.edit().putBoolean(
                                                Profiles.key(
                                                    currentProfileId, task.id
                                                ), it
                                            ).apply()
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        item { SectionTitle("兑换码") }
                        item {
                            GroupCard {
                                Column(Modifier.padding(16.dp)) {
                                    OutlinedTextField(
                                        value = codes,
                                        onValueChange = {
                                            codes = it
                                            prefs.edit().putString(
                                                Profiles.key(
                                                    currentProfileId,
                                                    "redeem_codes"
                                                ), it
                                            ).apply()
                                        },
                                        label = { Text("前瞻兑换码（一行一个）") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    Text(
                                        "填了就随日常自动兑换。",
                                        color = MaterialTheme.colorScheme
                                            .onSurfaceVariant,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    "日志" -> {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "日志", fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "档案「${currentProfile.name}」的" +
                                            "运行记录",
                                        color = MaterialTheme.colorScheme
                                            .onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                }
                                TextButton(onClick = {
                                    exportReport(
                                        context, currentProfile, log
                                    )
                                }) {
                                    Icon(Icons.Default.Share, null)
                                    Text("导出报告")
                                }
                                TextButton(onClick = {
                                    EngineState.clearLog()
                                }) { Text("清空") }
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                        if (log.isEmpty()) {
                            item {
                                GroupCard {
                                    SettingRow(
                                        Icons.AutoMirrored.Filled.Article,
                                        "还没有日志", "开始做日常后这里会有记录"
                                    )
                                }
                            }
                        }
                        items(log.reversed()) { line ->
                            Text(
                                line, fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                    else -> {
                        item {
                            Text(
                                "设置", fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        item { SectionTitle("权限与运行") }
                        item {
                            GroupCard {
                                ShizukuRow()
                                VirtualRow()
                                SettingRow(
                                    Icons.Default.Bolt, "拟人延迟",
                                    "点按间隔随机，更像真人操作"
                                ) {
                                    Switch(
                                        checked = humanDelay,
                                        onCheckedChange = {
                                            humanDelay = it
                                            prefs.edit()
                                                .putBoolean("human_delay", it)
                                                .apply()
                                        }
                                    )
                                }
                            }
                        }
                        item { SectionTitle("定时与通知") }
                        item {
                            GroupCard {
                                SettingRow(
                                    Icons.Default.Schedule, "定时自动启动",
                                    if (scheduleEnabled) {
                                        "每天 %02d:%02d 提醒并自动开始"
                                            .format(
                                                scheduleHour, scheduleMinute
                                            ) +
                                            "（非精确闹钟，可能推迟" +
                                            "几分钟；需点通知打开、" +
                                            "同意免责声明后开始）"
                                    } else {
                                        "到点发通知，打开应用后" +
                                            "自动开始日常"
                                    }
                                ) {
                                    Switch(
                                        checked = scheduleEnabled,
                                        onCheckedChange = {
                                            scheduleEnabled = it
                                            prefs.edit().putBoolean(
                                                "schedule_enabled", it
                                            ).apply()
                                            if (it) {
                                                ensureNotifPermission()
                                                Schedule.arm(context)
                                                EngineState.addLog(
                                                    "定时已开启：每天 " +
                                                        "%02d:%02d".format(
                                                            scheduleHour,
                                                            scheduleMinute
                                                        )
                                                )
                                            } else {
                                                Schedule.cancel(context)
                                            }
                                        }
                                    )
                                }
                                Box(
                                    Modifier.clickable {
                                        android.app.TimePickerDialog(
                                            context,
                                            { _, h, m ->
                                                scheduleHour = h
                                                scheduleMinute = m
                                                prefs.edit()
                                                    .putInt(
                                                        "schedule_hour", h
                                                    )
                                                    .putInt(
                                                        "schedule_minute", m
                                                    )
                                                    .apply()
                                                if (scheduleEnabled) {
                                                    Schedule.arm(context)
                                                }
                                            },
                                            scheduleHour, scheduleMinute,
                                            true
                                        ).show()
                                    }
                                ) {
                                    SettingRow(
                                        Icons.Default.Schedule,
                                        "定时时间",
                                        "%02d:%02d".format(
                                            scheduleHour, scheduleMinute
                                        )
                                    ) {
                                        Text(
                                            "修改",
                                            color = MaterialTheme
                                                .colorScheme.primary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                SettingRow(
                                    Icons.Default.Notifications,
                                    "完成/失败通知",
                                    "任务结束发本地通知，含完成摘要"
                                ) {
                                    Switch(
                                        checked = notifyEnabled,
                                        onCheckedChange = {
                                            notifyEnabled = it
                                            prefs.edit().putBoolean(
                                                "notify_enabled", it
                                            ).apply()
                                            if (it) {
                                                ensureNotifPermission()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        item { SectionTitle("外观") }
                        item {
                            GroupCard {
                                SettingRow(
                                    Icons.Default.Palette, "莫奈取色",
                                    if (Build.VERSION.SDK_INT >=
                                        Build.VERSION_CODES.S
                                    ) {
                                        "跟随壁纸颜色生成整套配色"
                                    } else {
                                        "需要安卓 12 以上"
                                    }
                                ) {
                                    Switch(
                                        checked = monet,
                                        enabled = Build.VERSION.SDK_INT >=
                                            Build.VERSION_CODES.S,
                                        onCheckedChange = {
                                            prefs.edit()
                                                .putBoolean("monet", it).apply()
                                            onMonetChange(it)
                                        }
                                    )
                                }
                                ThemePalette(
                                    monet = monet,
                                    themeColor = themeColor,
                                    onPick = { color ->
                                        // 手动选色自动关莫奈
                                        if (monet) {
                                            prefs.edit()
                                                .putBoolean("monet", false)
                                                .apply()
                                            onMonetChange(false)
                                        }
                                        onThemeColorChange(color)
                                    }
                                )
                            }
                        }
                        item { SectionTitle("关于") }
                        item {
                            GroupCard {
                                SettingRow(
                                    Icons.Default.Description, "异环薄荷助手",
                                    "日常交给薄荷，海特洛留给你"
                                )
                                SettingRow(
                                    Icons.Default.Description, "开源说明",
                                    "本软件完全开源（MIT 许可证），严禁贩卖，花钱买到即被骗"
                                )
                                Box(
                                    Modifier.clickable {
                                        checkUpdateManually()
                                    }
                                ) {
                                    SettingRow(
                                        Icons.Default.Bolt, "检查更新",
                                        "当前版本 v$localVersionName"
                                    ) {
                                        Text(
                                            if (checkingUpdate) "检查中…"
                                            else if (updateInfo != null) {
                                                "有新版 v${updateInfo!!.versionName}"
                                            } else "检查",
                                            color = if (updateInfo != null) {
                                                Color(0xFFE5484D)
                                            } else {
                                                MaterialTheme.colorScheme
                                                    .primary
                                            },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Box(Modifier.clickable { openProPage() }) {
                                    SettingRow(
                                        Icons.Default.Bolt,
                                        "异环薄荷助手 Pro",
                                        "提示词让 AI 操作游戏 · 5 元/月 · 3 天免费试用"
                                    ) {
                                        Text(
                                            "去看看",
                                            color = MaterialTheme.colorScheme
                                                .primary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Box(
                                    Modifier.clickable {
                                        openOfficialSite()
                                    }
                                ) {
                                    SettingRow(
                                        Icons.Default.Description,
                                        OFFICIAL_SITE_URL,
                                        "异环薄荷助手官网"
                                    ) {
                                        Text(
                                            "打开",
                                            color = MaterialTheme.colorScheme
                                                .primary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Box(
                                    Modifier.clickable {
                                        openGithub()
                                    }
                                ) {
                                    SettingRow(
                                        Icons.Default.Description,
                                        "GitHub 开源仓库",
                                        "源码与版本发布"
                                    ) {
                                        Text(
                                            "打开",
                                            color = MaterialTheme.colorScheme
                                                .primary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        FloatingNav(
            pagerState, scope,
            Modifier.align(Alignment.BottomCenter)
        )

        when (updateDialog) {
            "update" -> updateInfo?.let { info ->
                AlertDialog(
                    onDismissRequest = { updateDialog = null },
                    title = {
                        Text(
                            "发现新版本 v${info.versionName}",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            info.notes.ifBlank { "修复与优化" },
                            fontSize = 15.sp, lineHeight = 22.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { startInAppUpdate(info) },
                            shape = RoundedCornerShape(999.dp)
                        ) { Text("立即更新") }
                    },
                    dismissButton = {
                        TextButton(onClick = { updateDialog = null }) {
                            Text("以后再说")
                        }
                    },
                    shape = RoundedCornerShape(28.dp)
                )
            }
            "latest" -> AlertDialog(
                onDismissRequest = { updateDialog = null },
                title = { Text("检查更新", fontWeight = FontWeight.Bold) },
                text = { Text("已是最新版（v$localVersionName）。") },
                confirmButton = {
                    Button(
                        onClick = { updateDialog = null },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("好") }
                },
                shape = RoundedCornerShape(28.dp)
            )
            "failed" -> AlertDialog(
                onDismissRequest = { updateDialog = null },
                title = { Text("检查更新", fontWeight = FontWeight.Bold) },
                text = { Text("检查失败，请确认网络后重试。") },
                confirmButton = {
                    Button(
                        onClick = { updateDialog = null },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("好") }
                },
                shape = RoundedCornerShape(28.dp)
            )
        }

        when (updateDialog) {
            "downloading" -> AlertDialog(
                onDismissRequest = {},
                title = { Text("正在下载更新", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        if (downloadTotal > 0) {
                            val pct = (downloadDone * 100 / downloadTotal)
                                .toInt().coerceIn(0, 100)
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "$pct%（${downloadDone / 1048576} / " +
                                    "${downloadTotal / 1048576} MB）",
                                fontSize = 14.sp
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "已下载 ${downloadDone / 1048576} MB",
                                fontSize = 14.sp
                            )
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { downloadJob?.cancel() }) {
                        Text("取消下载")
                    }
                },
                shape = RoundedCornerShape(28.dp)
            )
            "download_failed" -> AlertDialog(
                onDismissRequest = { updateDialog = null },
                title = { Text("下载失败", fontWeight = FontWeight.Bold) },
                text = { Text("更新包下载失败，请确认网络后重试。") },
                confirmButton = {
                    Button(
                        onClick = {
                            val info = updateInfo
                            if (info != null) startInAppUpdate(info)
                            else updateDialog = null
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("重试") }
                },
                dismissButton = {
                    TextButton(onClick = { updateDialog = null }) {
                        Text("以后再说")
                    }
                },
                shape = RoundedCornerShape(28.dp)
            )
            "install_permission" -> AlertDialog(
                onDismissRequest = { updateDialog = null },
                title = { Text("需要安装权限", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "应用内更新需要允许本应用安装未知来源应用。" +
                            "点「去设置」打开开关，回来再点立即更新即可。"
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            updateDialog = null
                            val apk = pendingApk
                            if (apk != null && canInstallPackages(context)) {
                                installApk(context, apk)
                            } else {
                                openInstallPermissionSettings(context)
                            }
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("去设置") }
                },
                dismissButton = {
                    TextButton(onClick = { updateDialog = null }) {
                        Text("以后再说")
                    }
                },
                shape = RoundedCornerShape(28.dp)
            )
        }

        if (showStartConfirm) {
            val count = ALL_TASKS.count {
                enabled[it.id] ?: !it.id.startsWith("weekly")
            }
            AlertDialog(
                onDismissRequest = { showStartConfirm = false },
                title = {
                    Text("开始做日常", fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        "当前档案「${currentProfile.name}」" +
                            "（${currentProfile.server}），" +
                            "将执行 $count 项任务" +
                            if (codes.isNotBlank()) {
                                "，含兑换码兑换"
                            } else "" +
                            "。请确认游戏已登录这个账号。",
                        fontSize = 15.sp, lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showStartConfirm = false
                            ensureNotifPermission()
                            doStart()
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("开始") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showStartConfirm = false }
                    ) { Text("取消") }
                },
                shape = RoundedCornerShape(28.dp)
            )
        }
        if (showAddProfile) {
            var newName by remember { mutableStateOf("") }
            var newServer by remember { mutableStateOf("官服") }
            AlertDialog(
                onDismissRequest = { showAddProfile = false },
                title = {
                    Text("添加账号档案", fontWeight = FontWeight.Bold)
                },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("档案名称，如：小号") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            VirtualScreen.SERVERS.forEach { (name, _) ->
                                val selected = newServer == name
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            if (selected) {
                                                MaterialTheme.colorScheme
                                                    .primary
                                            } else {
                                                MaterialTheme.colorScheme
                                                    .surfaceVariant
                                            }
                                        )
                                        .clickable { newServer = name }
                                        .padding(
                                            horizontal = 16.dp,
                                            vertical = 9.dp
                                        )
                                ) {
                                    Text(
                                        name, fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme
                                                .onPrimary
                                        } else {
                                            MaterialTheme.colorScheme
                                                .onSurface
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            "档案只保存任务勾选、兑换码与日志，" +
                                "不保存游戏账号密码；切换档案后" +
                                "需自己在游戏里换号登录。",
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val name = newName.trim()
                                .ifBlank { "档案${profiles.size + 1}" }
                            val profile = Profile(
                                Profiles.newId(), name, newServer
                            )
                            profiles.add(profile)
                            Profiles.save(prefs, profiles.toList())
                            showAddProfile = false
                            switchProfile(profile)
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("添加并切换") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showAddProfile = false }
                    ) { Text("取消") }
                },
                shape = RoundedCornerShape(28.dp)
            )
        }
        if (showDisclaimer && !showSplash) {
            val statements = listOf(
                "使用本工具将默认您已细读免责声明并同意",
                "使用本工具造成任何后果，本工具一律不承担任何责任！",
                "代肝使用本工具必须经过号主允许！",
                "本工具完全开源！严禁贩卖！",
                "如果你是花钱买到的，那你就是被骗了！"
            )
            AlertDialog(
                onDismissRequest = {},
                containerColor = Color.White,
                icon = {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(64.dp)) {
                            val path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(size.width / 2, 2f)
                                lineTo(size.width - 2f, size.height - 2f)
                                lineTo(2f, size.height - 2f)
                                close()
                            }
                            drawPath(path, color = Color(0xFFE5484D))
                        }
                        Text(
                            "!", color = Color.White, fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                    }
                },
                title = {
                    Text(
                        "免责声明", fontWeight = FontWeight.Bold,
                        color = Color(0xFF102A33)
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statements.forEach { line ->
                            Box(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                                    .border(
                                        1.dp, Color(0xFFE3EEF2),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    line, fontSize = 15.sp, lineHeight = 22.sp,
                                    color = Color(0xFF102A33)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showDisclaimer = false },
                        enabled = countdown <= 0,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            if (countdown > 0) "同意（${countdown}秒）"
                            else "同意"
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { (context as? Activity)?.finish() },
                        enabled = countdown <= 0
                    ) {
                        Text(
                            if (countdown > 0) "不同意（${countdown}秒）"
                            else "不同意",
                            color = Color(0xFFE5484D)
                        )
                    }
                },
                shape = RoundedCornerShape(28.dp)
            )
        }
        if (showSplash) SplashOverlay()
    }
}

/** 把当前档案最近运行日志导出为文本文件并分享。 */
private fun exportReport(
    context: Context,
    profile: Profile,
    log: List<String>
) {
    runCatching {
        val dir = java.io.File(context.cacheDir, "reports")
            .apply { mkdirs() }
        val stamp = java.text.SimpleDateFormat(
            "yyyyMMdd-HHmmss", java.util.Locale.CHINA
        ).format(java.util.Date())
        val file = java.io.File(
            dir, "yihuan-report-${profile.name}-$stamp.txt"
        )
        val header = buildString {
            appendLine("异环薄荷助手运行报告")
            appendLine("档案：${profile.name}（${profile.server}）")
            appendLine("导出时间：$stamp")
            appendLine("识别词未经真实画面校准，日志中「没找到」为跳过项")
            appendLine("----")
        }
        file.writeText(
            header + if (log.isEmpty()) "（暂无日志）"
            else log.joinToString("\n")
        )
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                "异环薄荷助手运行报告（${profile.name}）"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "导出运行报告"))
    }.onFailure {
        EngineState.addLog("导出报告失败：${it.message}")
    }
}
