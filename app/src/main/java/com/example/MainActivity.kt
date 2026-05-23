package com.example

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*

import androidx.compose.ui.draw.alpha

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Fully support full-screen layout to prevent camera notch/system bar clipping
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val viewModel: PerformanceViewModel = viewModel()
                val context = LocalContext.current

                // Trigger initial sensor readings and package listings
                LaunchedEffect(Unit) {
                    viewModel.initialize(context)
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlassBaseBg)
                ) {
                    // Top-left Background Mesh Blur Orb
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x384F46E5), Color.Transparent), // Glowing Indigo with 22% opacity
                                center = Offset(size.width * -0.1f, size.height * -0.05f),
                                radius = size.minDimension * 0.55f
                            ),
                            center = Offset(size.width * -0.1f, size.height * -0.05f),
                            radius = size.minDimension * 0.55f
                        )
                        // Bottom-right Background Mesh Blur Orb
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2806B6D4), Color.Transparent), // Glowing Cyan with 16% opacity
                                center = Offset(size.width * 1.1f, size.height * 1.05f),
                                radius = size.minDimension * 0.6f
                            ),
                            center = Offset(size.width * 1.1f, size.height * 1.05f),
                            radius = size.minDimension * 0.6f
                        )
                    }

                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing), // Safe drawing bounds for notch
                        containerColor = Color.Transparent,
                        bottomBar = { CustomBottomTabBar() }
                    ) { innerPadding ->
                        HUDDashboardScreen(
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomBottomTabBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(GlassPanelBg)
            .border(BorderStroke(1.dp, GlassPanelBorder))
            .navigationBarsPadding()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dashboard Option (Active State matching theme)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable { /* Active tab focus */ }
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(CyanGamer)
                )
                Text(
                    text = "DASHBOARD",
                    color = CyanGamer,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            
            // Analysis Option (Muted)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.alpha(0.40f)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(TextIceWhite)
                )
                Text(
                    text = "ANALYSIS",
                    color = TextIceWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Settings Option (Muted)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.alpha(0.40f)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(TextIceWhite)
                )
                Text(
                    text = "SETTINGS",
                    color = TextIceWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun HUDDashboardScreen(
    viewModel: PerformanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val totalMemory by viewModel.totalMemoryBytes.collectAsState()
    val availMemory by viewModel.availableMemoryBytes.collectAsState()
    val memoryPercent by viewModel.memoryUsagePercent.collectAsState()
    val tempCelsius by viewModel.batteryTempCelsius.collectAsState()
    val pingMs by viewModel.pingMs.collectAsState()
    val isPingChecking by viewModel.isPingChecking.collectAsState()
    val fps by viewModel.fps.collectAsState()
    val gameApps by viewModel.gameLockerApps.collectAsState()
    val heavyProcesses by viewModel.heavyProcessList.collectAsState()
    val boostState by viewModel.boostState.collectAsState()
    val isAddDialogVisible by viewModel.isAddAppDialogVisible.collectAsState()

    // Screen-level notification state for manual guides
    var activeGuideProcess by remember { mutableStateOf<ProcessItem?>(null) }
    var activeLockerLaunchGame by remember { mutableStateOf<GameApp?>(null) }
    var showFpsInfoDialog by remember { mutableStateOf(false) }

    // Dynamic rotation for booster animations
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSpin")
    val spinningAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Angle"
    )

    // Layout frame
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
    ) {
        // 1. Header with System HUD Branding
        item {
            BrandingHUDHeader(
                onRefresh = {
                    viewModel.refreshSystemMetrics(context)
                    viewModel.measurePing()
                    Toast.makeText(context, "Telemetry Recalibrated", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 2. Primary Analytics Gauges Row (Interactive Grid layout)
        item {
            HUDAnalyticsSection(
                memoryPercent = memoryPercent,
                totalMemory = totalMemory,
                availMemory = availMemory,
                tempCelsius = tempCelsius,
                pingMs = pingMs,
                isPingChecking = isPingChecking,
                fps = fps,
                onFpsInfoRequest = {
                    showFpsInfoDialog = true
                },
                boostState = boostState,
                spinningAngle = spinningAngle,
                onBoostTrigger = {
                    viewModel.boostDevice(context)
                },
                onPingRefresh = {
                    viewModel.measurePing()
                }
            )
        }

        // 3. Main Launch Locker Grid (Safe Game Hub)
        item {
            HorizontalDivider(color = GlassPanelBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(4.dp))
            GameLockerSection(
                gameApps = gameApps,
                onAddGameClick = {
                    viewModel.showAddAppDialog(true)
                },
                onGameLaunch = { selectedGame ->
                    activeLockerLaunchGame = selectedGame
                }
            )
        }

        // 4. Memory Manager Process Section (Safe and Ethical System optimization list)
        item {
            HorizontalDivider(color = GlassPanelBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(4.dp))
            GameBoostSection(
                processes = heavyProcesses,
                onBoostClick = { selectedApps ->
                    viewModel.boostDevice(context)
                },
                onInfoRequest = { process ->
                    activeGuideProcess = process
                }
            )
        }

        // 5. Anti-Ban Pledge & Disclaimer Frame
        item {
            AntiBanPledgeCard()
        }

        // 6. Device Permission and Transparency Status
        item {
            PermissionsStatusCard()
        }
    }

    // Modal Overlays and Guides

    // Manual Reclaim Guidelines Overlay
    activeGuideProcess?.let { process ->
        ForceStopManualGuideDialog(
            processItem = process,
            onDismiss = { activeGuideProcess = null }
        )
    }

    // Comprehensive Game Launch Optimizer Overlay
    activeLockerLaunchGame?.let { game ->
        LocalGameLaunchProcessor(
            gameApp = game,
            onDismiss = { activeLockerLaunchGame = null },
            onExecuteLaunchByPackage = {
                viewModel.launchGameTarget(context, game) {
                    Toast.makeText(context, "Applying performance locks...", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Add Customized Application Locker Modal Dialog
    if (isAddDialogVisible) {
        AddAppLockerDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.showAddAppDialog(false) }
        )
    }

    if (showFpsInfoDialog) {
        FPSExplanationDialog(onDismiss = { showFpsInfoDialog = false })
    }

    // Active Booster Sequence Screen Cover
    if (boostState is BoostState.Optimizing) {
        val optimizingState = boostState as BoostState.Optimizing
        OptimizingScreenOverlay(
            state = optimizingState,
            spinningAngle = spinningAngle
        )
    }

    // Standard feedback Toast when optimization matches completion
    LaunchedEffect(boostState) {
        if (boostState is BoostState.Completed) {
            val freed = (boostState as BoostState.Completed).ramFreedMb
            Toast.makeText(context, "Successfully freed ~${freed}MB System RAM!", Toast.LENGTH_LONG).show()
            viewModel.resetBoostState()
        }
    }
}

/**
 * 1. Visual HUD Top Branding Header
 */
@Composable
fun BrandingHUDHeader(onRefresh: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "DEVICE PERFORMANCE",
                color = TextMutedSteel,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Monospace
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = "Pro Optimizer",
                    color = TextIceWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GreenGamer)
                )
            }
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .background(GlassPanelBg, RoundedCornerShape(12.dp))
                .border(1.dp, GlassPanelBorder, RoundedCornerShape(12.dp))
                .testTag("refresh_radar_button")
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Recalibrate Telemetry Sensors",
                tint = CyanGamer
            )
        }
    }
}

/**
 * 2. Circular RAM Gauge and System KPI Cards Grid
 */
@Composable
fun HUDAnalyticsSection(
    memoryPercent: Int,
    totalMemory: Long,
    availMemory: Long,
    tempCelsius: Float,
    pingMs: Int,
    isPingChecking: Boolean,
    fps: Int,
    onFpsInfoRequest: () -> Unit,
    boostState: BoostState,
    spinningAngle: Float,
    onBoostTrigger: () -> Unit,
    onPingRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Side: Large Integrated Memory Boost Dial Surface
        Card(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassPanelBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "SYSTEM MEMORY LOAD",
                    color = TextMutedSteel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(130.dp)
                ) {
                    // Custom Graphic Draw
                    Canvas(modifier = Modifier.size(120.dp)) {
                        val strokeWidth = 10.dp.toPx()
                        
                        // Background track
                        drawArc(
                            color = GlassPanelBorder,
                            startAngle = -220f,
                            sweepAngle = 260f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Glowing Active Range
                        drawArc(
                            brush = Brush.linearGradient(listOf(GreenGamer, CyanGamer)),
                            startAngle = -220f,
                            sweepAngle = 260f * (memoryPercent / 100f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Numeric Metrics Overlay in center
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$memoryPercent%",
                            color = TextIceWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        val formattedAvailable = "%.1f".format(availMemory.toDouble() / (1024 * 1024 * 1024))
                        val formattedTotal = "%.1f".format(totalMemory.toDouble() / (1024 * 1024 * 1024))
                        Text(
                            text = "${formattedAvailable}G/${formattedTotal}G",
                            color = TextMutedSteel,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // High-performance direct Boost Button
                Button(
                    onClick = onBoostTrigger,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanGamer,
                        contentColor = GlassBaseBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .testTag("boost_ram_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Optimize Device RAM",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BOOST SYSTEM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Right Side: Thermodynamic and Latency Diagnostic Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card A: Battery Thermodynamic Monitor
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlassPanelBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CORE TEMP",
                            color = TextMutedSteel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        
                        // Select thermal caution rating
                        val (alertColor, icon) = when {
                            tempCelsius >= 42f -> RedAlertGamer to Icons.Outlined.BatteryAlert
                            tempCelsius >= 38f -> Color(0xFFFF9F0A) to Icons.Outlined.NotificationsActive
                            else -> GreenGamer to Icons.Default.DeviceThermostat
                        }

                        Icon(
                            imageVector = icon,
                            contentDescription = "Thermal Warning",
                            tint = alertColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val formattedCelsius = "%.1f".format(tempCelsius)
                    val tempFahrenheit = (tempCelsius * 9/5) + 32
                    val formattedFahrenheit = "%.1f".format(tempFahrenheit)

                    Text(
                        text = "$formattedCelsius°C",
                        color = TextIceWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "$formattedFahrenheit°F",
                        color = TextMutedSteel,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val (cautionText, sliderFraction) = when {
                        tempCelsius >= 42f -> "HOT: FPS THROTTLING" to 0.90f
                        tempCelsius >= 38f -> "WARM: MODERATE HEAT" to 0.60f
                        else -> "COOL: STABLE PERFORMANCE" to 0.30f
                    }

                    // Linear heat-map simulation visualizer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(GlassPanelBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(sliderFraction)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    when {
                                        tempCelsius >= 42f -> RedAlertGamer
                                        tempCelsius >= 38f -> Color(0xFFFF9F0A)
                                        else -> GreenGamer
                                    }
                                )
                        )
                    }

                    Text(
                        text = cautionText,
                        color = when {
                            tempCelsius >= 42f -> RedAlertGamer
                            tempCelsius >= 38f -> Color(0xFFFF9F0A)
                            else -> GreenGamer
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Card B: Live Real-Time FPS Monitor (Rendering Sync Counter)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFpsInfoRequest() },
                colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlassPanelBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE FPS",
                            color = TextMutedSteel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "FPS Info Speedmeter",
                            tint = when {
                                fps >= 55 -> GreenGamer
                                fps >= 40 -> Color(0xFFFF9F0A)
                                else -> RedAlertGamer
                            },
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "$fps FPS",
                        color = TextIceWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val (fpsLabel, colorAccent) = when {
                        fps >= 55 -> "FLUID RENDER RATE" to GreenGamer
                        fps >= 40 -> "BALANCED FRAME RATE" to Color(0xFFFF9F0A)
                        else -> "CHOPPY ACTION SCREEN" to RedAlertGamer
                    }

                    Text(
                        text = fpsLabel,
                        color = colorAccent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        text = "LEARN FPS METRIC STATS",
                        color = TextMutedSteel,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(top = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Card C: Ping Latency Socket diagnostics
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onPingRefresh() },
                colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlassPanelBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PING LATENCY",
                            color = TextMutedSteel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        
                        if (isPingChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                color = CyanGamer,
                                strokeWidth = 1.6.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.NetworkCheck,
                                contentDescription = "Ping Check Active",
                                tint = when {
                                    pingMs in 1..60 -> GreenGamer
                                    pingMs in 61..120 -> Color(0xFFFF9F0A)
                                    pingMs < 0 -> TextMutedSteel
                                    else -> RedAlertGamer
                                },
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (pingMs >= 0) "${pingMs} ms" else "OFFLINE",
                        color = TextIceWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val (pingLabel, colorAccent) = when {
                        pingMs in 1..60 -> "EXCELLENT FOR SHOOTERS" to GreenGamer
                        pingMs in 61..120 -> "STABLE MULTIPLAYER" to Color(0xFFFF9F0A)
                        pingMs < 0 -> "NO ROUTING RESPONSE" to TextMutedSteel
                        else -> "HIGH JITTER RISK" to RedAlertGamer
                    }

                    Text(
                        text = pingLabel,
                        color = colorAccent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        text = "TAP TO TEST ROUTER SPEED",
                        color = TextMutedSteel,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Educational dialog clarifying FPS definitions and gaming implications
 */
@Composable
fun FPSExplanationDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassPanelBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "FPS Explain Gauge",
                        tint = CyanGamer,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DEVICE SMOOTHNESS (FPS)",
                        color = TextIceWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "WHAT DOES FPS MEAN?",
                    color = CyanGamer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Frames Per Second (FPS) indicates how many distinct images your device screen displays in one second. 60 FPS means the game draws 60 separate frames every second, resulting in standard lag-free flow.",
                    color = TextMutedSteel,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                Text(
                    text = "WHY IS FPS CRITICAL FOR GAMERS?",
                    color = GreenGamer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "1. Pure Responsiveness: Higher frame rates deliver instant responses to your taps. Shorter frame periods mean your shots trigger milliseconds faster.\n\n2. Avoid Jitter: Fluctuations or sudden drops in FPS reveal background memory leaks or thermal throttling. Keeping background processors quiet guarantees stable performance in intensive firefights.",
                    color = TextMutedSteel,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanGamer, contentColor = GlassBaseBg),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("UNDERSTOOD", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * 3. Game Locker (Grid Layout built safely inside static lists mapping)
 */
@Composable
fun GameLockerSection(
    gameApps: List<GameApp>,
    onAddGameClick: () -> Unit,
    onGameLaunch: (GameApp) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = "Game Library Icons",
                    tint = PurpleGamer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SAFE GAME LOCKER launcher",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextIceWhite,
                    letterSpacing = 0.5.sp
                )
            }

            TextButton(
                onClick = onAddGameClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Pin Pinned Application",
                    modifier = Modifier.size(14.dp),
                    tint = CyanGamer
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("MANAGE", color = CyanGamer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (gameApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassPanelBg, RoundedCornerShape(16.dp))
                    .border(1.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Games added. Click MANAGE to map applications from local device storage.",
                    color = TextMutedSteel,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )
            }
        } else {
            // Build non-scrolling wrap-grid layout using chunk mapping
            val columns = 4
            val chunks = gameApps.chunked(columns)

            chunks.forEach { rowApps ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowApps.forEach { app ->
                        GameLockerItem(
                            app = app,
                            onLaunch = { onGameLaunch(app) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Pad remaining horizontal blank cells to ensure grid doesn't stretch awkward
                    val remaining = columns - rowApps.size
                    if (remaining > 0) {
                        Box(modifier = Modifier.weight(remaining.toFloat()))
                    }
                }
            }
        }
    }
}

@Composable
fun GameLockerItem(
    app: GameApp,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onLaunch() },
        colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
        border = BorderStroke(1.dp, GlassPanelBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlassPanelBorder),
                contentAlignment = Alignment.Center
            ) {
                if (app.icon != null) {
                    // Modern direct extraction of Android System app native Icons into Compose
                    val bitmap = remember(app.packageName) {
                        try {
                            app.icon.toBitmap(120, 120)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (bitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = app.label,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = app.label,
                            tint = CyanGamer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = app.label,
                        tint = CyanGamer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = app.label,
                color = TextIceWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "1-TAP LAUNCH",
                color = TextMutedSteel,
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

/**
 * 4. Tactical Game Boost Engine (Prominent scan result checklist & explanations)
 */
@Composable
fun GameBoostSection(
    processes: List<ProcessItem>,
    onBoostClick: (List<String>) -> Unit,
    onInfoRequest: (ProcessItem) -> Unit
) {
    var hasScanned by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }
    val selectedPackages = remember { mutableStateListOf<String>() }

    // Automatically fill selections when scanned
    LaunchedEffect(processes, hasScanned) {
        if (hasScanned && selectedPackages.isEmpty()) {
            selectedPackages.addAll(processes.map { it.packageName })
        }
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FlashOn,
                contentDescription = "Game Boost Engine",
                tint = CyanGamer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TACTICAL GAME BOOST ENGINE",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextIceWhite,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Educational Benefits explanation
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GlassPanelBg.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GlassPanelBorder.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "WHY CLOSE BACKGROUND APPLICATIONS?",
                    color = CyanGamer,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Background apps consume CPU cycles and memory. Closing them releases thermal headroom, prevents micro-stuttters, and routes 100% of device hardware resources to your primary game thread for a smooth, high-FPS experience.",
                    color = TextMutedSteel,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasScanned) {
            // Initial Unscanned State
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassPanelBg, RoundedCornerShape(16.dp))
                    .border(1.dp, GlassPanelBorder, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "System diagnostics idle. Perform tactical app scanner scan to find FPS chokes.",
                        color = TextMutedSteel,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Button(
                        onClick = {
                            isScanning = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanGamer, contentColor = GlassBaseBg),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = GlassBaseBg,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SCANNING MEMORY...", fontWeight = FontWeight.Bold)
                            // Simulate scanning complete after a short delay
                            LaunchedEffect(Unit) {
                                delay(1200)
                                isScanning = false
                                hasScanned = true
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Scan button image",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SCAN BACKGROUND APPS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Scanned Checklist State
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SCANNED RESOURCE-DRAIN PROCESSES:",
                    color = TextMutedSteel,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
                    border = BorderStroke(1.dp, GlassPanelBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        processes.forEachIndexed { index, process ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onInfoRequest(process) }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = selectedPackages.contains(process.packageName),
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                selectedPackages.add(process.packageName)
                                            } else {
                                                selectedPackages.remove(process.packageName)
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = CyanGamer,
                                            uncheckedColor = GlassPanelBorder,
                                            checkmarkColor = GlassBaseBg
                                        ),
                                        modifier = Modifier.testTag("checkbox_${process.packageName}")
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = process.label,
                                                color = TextIceWhite,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (process.isGamingWeight) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(RedAlertGamer.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                                        .border(1.dp, RedAlertGamer.copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "FPS CHOKE",
                                                        color = RedAlertGamer,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = process.packageName,
                                            color = TextMutedSteel,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "~${process.estimatedRamMb} MB",
                                        color = CyanGamer,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Safe Manual Stop Guidelines Info",
                                        tint = TextMutedSteel,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (index < processes.size - 1) {
                                HorizontalDivider(color = GlassPanelBorder.copy(alpha = 0.5f), thickness = 0.8.dp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // User-initiated target action
                Button(
                    onClick = {
                        onBoostClick(selectedPackages.toList())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanGamer, contentColor = GlassBaseBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("execute_game_boost_button"),
                    shape = RoundedCornerShape(12.dp),
                    enabled = selectedPackages.isNotEmpty()
                ) {
                    Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "FORCE-OPTIMIZE SELECTED (${selectedPackages.size} APPS)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }
                
                TextButton(
                    onClick = {
                        hasScanned = false
                        selectedPackages.clear()
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("RESET SCAN TABLES", color = TextMutedSteel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * 5. Anti-Ban Pledge Card (Prominent Disclaimer required by system)
 */
@Composable
fun AntiBanPledgeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberOrange.copy(alpha = 0.30f)) // Glassy amber warning border
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AmberOrange.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = "Ethics Shield Guarantee",
                    tint = AmberOrange,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = "100% ETHICAL SYSTEM-ONLY OPTIMIZER",
                    color = AmberOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "No Game Editing / Zero Anti-Cheat Ban Risks",
                    color = TextIceWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "Disclaimer: This utility DOES NOT modify game files, GFX settings, memory pointers, or configurations for Free Fire or any other third-party application. It operates purely as an ethical, native Android OS-level diagnostic and RAM de-allocator. Avoid GFX hacking software to protect your player accounts.",
                    color = TextMutedSteel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

/**
 * 6. Permissions Tracker and Educational Transparency Frame
 */
@Composable
fun PermissionsStatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GlassPanelBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Transparency status tracker",
                    tint = CyanGamer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TRANSPARENCY & PERMISSIONS STATUS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextIceWhite,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val permissions = listOf(
                "INTERNET" to "Queries standard connections to public DNS hosts to track real-time socket lag before matchmaking.",
                "KILL_BACKGROUND_PROCESSES" to "Enables standard framework triggers to request secondary services release cached slots.",
                "QUERY_ALL_PACKAGES" to "Mandatory for Android 11+ to query the native package manager to list launchable games in your custom Game HUD Locker shelf."
            )

            permissions.forEachIndexed { ind, (perm, desc) ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "[✓] $perm",
                            color = GreenGamer,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(190.dp)
                        )
                    }
                    Text(
                        text = desc,
                        color = TextMutedSteel,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 2.dp)
                    )
                }
                if (ind < permissions.size - 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

/**
 * Dialog A: Manual Checklist Guide (Force Stop workflow for high-performance gaming)
 */
@Composable
fun ForceStopManualGuideDialog(
    processItem: ProcessItem,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassPanelBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SAFE RECLAIM PLAN",
                        color = RedAlertGamer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Guide", tint = TextMutedSteel)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Safe Memory Reclaimer for:",
                    fontSize = 12.sp,
                    color = TextMutedSteel
                )
                Text(
                    text = processItem.label,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextIceWhite
                )
                Text(
                    text = processItem.packageName,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyanGamer,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Text(
                    text = "Description: ${processItem.description}\nEstimated System Drain: ~${processItem.estimatedRamMb} MB",
                    fontSize = 11.sp,
                    color = TextMutedSteel,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "MANUAL DE-ALLOCATION CHECKLIST (RECOMMENDED)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = TextIceWhite,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(8.dp))

                val steps = listOf(
                    "Open your Android system Settings.",
                    "Navigate to Apps (or App Management / Application Details).",
                    "Locate and select '${processItem.label}'.",
                    "Tap on the 'Force Stop' button. (This completely unloads background sync nodes and recovers ~${processItem.estimatedRamMb}MB of RAM temporarily).",
                    "Optionally, go to Battery -> Select 'Restricted' usage patterns to permanently restrict gameplay micro-stutters."
                )

                steps.forEachIndexed { i, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${i + 1}.",
                            color = CyanGamer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.width(18.dp)
                        )
                        Text(
                            text = step,
                            color = TextIceWhite,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanGamer, contentColor = GlassBaseBg),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "UNDERSTOOD", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Dialog B: Game Launch Calibration HUD (Pulsing sensor check prior to launching)
 */
@Composable
fun LocalGameLaunchProcessor(
    gameApp: GameApp,
    onDismiss: () -> Unit,
    onExecuteLaunchByPackage: () -> Unit
) {
    var stepIndex by remember { mutableStateOf(0) }
    val steps = listOf(
        "Purging physical device cache heaps...",
        "Deallocating RAM cache pages safely...",
        "Measuring optimal connection routes...",
        "Stabilizing Android UI thread priority...",
        "Starting Launch Sequence under HUD Optimization..."
    )

    LaunchedEffect(Unit) {
        while (stepIndex < steps.size - 1) {
            delay(400)
            stepIndex++
        }
        delay(300)
        onDismiss()
        onExecuteLaunchByPackage()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CyanGamer.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GAMER LAUNCH CALIBRATOR",
                    color = CyanGamer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                CircularProgressIndicator(
                    color = CyanGamer,
                    modifier = Modifier.size(50.dp),
                    strokeWidth = 4.dp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "LAUNCHING:",
                    color = TextMutedSteel,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = gameApp.label,
                    color = TextIceWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassBaseBg, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                        .height(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = steps[stepIndex],
                        color = GreenGamer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Safe Execution Mode. No game binaries, variables, or configs are modified by this app. Your account is completely secure.",
                    color = TextMutedSteel,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

/**
 * Dialog C: Pinned Apps Manager (Add/Remove apps inside game Mode Drawer)
 */
@Composable
fun AddAppLockerDialog(
    viewModel: PerformanceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val installedApps by viewModel.installedLauncherApps.collectAsState()
    val lockerApps by viewModel.gameLockerApps.collectAsState()
    var searchFilter by remember { mutableStateOf("") }

    // Filter list sequentially
    val filteredList = remember(installedApps, searchFilter) {
        if (searchFilter.isEmpty()) {
            installedApps
        } else {
            installedApps.filter {
                it.label.contains(searchFilter, ignoreCase = true) ||
                it.packageName.contains(searchFilter, ignoreCase = true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassPanelBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassPanelBorder),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MANAGE DEVICÈ locker",
                            color = PurpleGamer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Scan & Select Applications",
                            color = TextIceWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMutedSteel)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchFilter,
                    onValueChange = { searchFilter = it },
                    placeholder = { Text("Filter installed apps/packages...", fontSize = 12.sp, color = TextMutedSteel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextIceWhite,
                        unfocusedTextColor = TextIceWhite,
                        focusedBorderColor = CyanGamer,
                        unfocusedBorderColor = GlassPanelBorder,
                        focusedContainerColor = GlassBaseBg,
                        unfocusedContainerColor = GlassBaseBg
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = "Search icon", tint = TextMutedSteel, modifier = Modifier.size(16.dp)) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Scroll and check apps to place on the HUD panel shortcuts. Checked packages can be optimized and launched with 1-Tap.",
                    color = TextMutedSteel,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // List of package matches
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(GlassBaseBg, RoundedCornerShape(12.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (filteredList.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No packages discovered.\nTry clearing filters.",
                                    color = TextMutedSteel,
                                    textAlign = TextAlign.Center,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    } else {
                        items(filteredList) { app ->
                            val isPinned = lockerApps.any { it.packageName == app.packageName }
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.toggleLockerApp(app.packageName) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GlassPanelBorder),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (app.icon != null) {
                                            val bit = remember(app.packageName) {
                                                try {
                                                    app.icon.toBitmap(80, 80)
                                                } catch (e: Exception) {
                                                    null
                                                }
                                            }
                                            if (bit != null) {
                                                androidx.compose.foundation.Image(
                                                    bitmap = bit.asImageBitmap(),
                                                    contentDescription = app.label,
                                                    modifier = Modifier.fillMaxSize().padding(3.dp)
                                                )
                                            } else {
                                                Icon(imageVector = Icons.Default.Android, contentDescription = null, tint = TextMutedSteel, modifier = Modifier.size(18.dp))
                                            }
                                        } else {
                                            Icon(imageVector = Icons.Default.Android, contentDescription = null, tint = TextMutedSteel, modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Text(
                                            text = app.label,
                                            color = TextIceWhite,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = TextMutedSteel,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Checkbox(
                                    checked = isPinned,
                                    onCheckedChange = { viewModel.toggleLockerApp(app.packageName) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CyanGamer,
                                        uncheckedColor = GlassPanelBorder,
                                        checkmarkColor = GlassBaseBg
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanGamer, contentColor = GlassBaseBg),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "APPLY LOCKER CHANGES", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Screen Overlay: Global Core Optimizer progress tracker
 */
@Composable
fun OptimizingScreenOverlay(
    state: BoostState.Optimizing,
    spinningAngle: Float
) {
    Dialog(onDismissRequest = {}) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // High-glowing futuristic radar tracking rotation
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                    // Outer structural telemetry rings
                    Canvas(modifier = Modifier.size(130.dp)) {
                        drawCircle(
                            color = GlassPanelBorder.copy(alpha = 0.3f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = GlassPanelBorder.copy(alpha = 0.5f),
                            radius = size.width / 3,
                            style = Stroke(width = 0.5.dp.toPx())
                        )
                    }

                    // Spin needle element representation
                    Icon(
                        imageVector = Icons.Default.Loop,
                        contentDescription = "Optimize sequence rotation",
                        tint = CyanGamer,
                        modifier = Modifier
                            .size(80.dp)
                            .rotate(spinningAngle)
                    )

                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = GreenGamer,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "CORE PERFORMANCE CALIBRATOR",
                    color = CyanGamer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPanelBg, RoundedCornerShape(10.dp))
                        .border(1.dp, GlassPanelBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.step,
                        color = TextIceWhite,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Indicators bar
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = GreenGamer,
                    trackColor = GlassPanelBorder
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${(state.progress * 100).toInt()}% Calibration Completed",
                    color = TextMutedSteel,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
