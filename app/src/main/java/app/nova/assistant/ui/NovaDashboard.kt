package app.nova.assistant.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.nova.assistant.app
import app.nova.assistant.core.K
import app.nova.assistant.service.ListenerService
import app.nova.assistant.speech.WakeWordEngine
import java.text.DateFormat
import java.util.Date

@Composable
fun HomeScreen(push: (Screen) -> Unit) {
    val ctx = LocalContext.current
    val nova = ctx.app
    var tick by remember { mutableIntStateOf(0) }
    var showAllSetup by remember { mutableStateOf(false) }
    val hostActivity = ctx.findHostActivity()
    var wakeOn by rememberPref(K.wakeEnabled)
    val phrase by rememberPref(K.wakePhrase)
    val wakeStatus by nova.wake.status.collectAsState()
    val running by ListenerService.running.collectAsState()
    val pausedUntil by ListenerService.pausedUntil.collectAsState()
    val silent by nova.wake.silentInput.collectAsState()

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        tick++
        if (result[Manifest.permission.RECORD_AUDIO] == true && wakeOn) ListenerService.start(ctx, "dashboard")
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        tick++
        if (wakeOn) ListenerService.start(ctx, "dashboard")
    }
    fun setWake(enabled: Boolean) {
        wakeOn = enabled
        if (!enabled) {
            ListenerService.stop(ctx)
            return
        }
        val needed = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }.filter { ContextCompat.checkSelfPermission(ctx, it) != PackageManager.PERMISSION_GRANTED }
        if (needed.isEmpty()) ListenerService.start(ctx, "dashboard")
        else micLauncher.launch(needed.toTypedArray())
    }

    val setupItems = remember(tick) { Setup.items(ctx) }
    val setupDone = setupItems.count { it.ok }
    val wakeLabel = when {
        !wakeOn -> "Wake word is off"
        pausedUntil > System.currentTimeMillis() -> "Listening paused"
        !running -> "Service not running"
        wakeStatus == WakeWordEngine.Status.LISTENING -> "Listening for “$phrase”"
        wakeStatus == WakeWordEngine.Status.NO_MODEL -> "Waiting for wake model"
        wakeStatus == WakeWordEngine.Status.NO_PERMISSION -> "Microphone permission needed"
        wakeStatus == WakeWordEngine.Status.ERROR -> "Microphone error"
        wakeStatus == WakeWordEngine.Status.PAUSED -> "Temporarily paused"
        else -> "Starting assistant…"
    }

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.background,
                ),
            ),
        ).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("N O V A", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                Text("Your command centre", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(DateFormat.getDateInstance(DateFormat.FULL).format(Date()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Text("N", Modifier.padding(horizontal = 15.dp, vertical = 9.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(
                        listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant),
                    ),
                ).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("NOVA CORE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                        Text("Ready when you are", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Surface(shape = CircleShape, color = if (wakeOn && running) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface) {
                        Text(if (wakeOn && running) "ACTIVE" else "STANDBY", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Spacer(Modifier.height(8.dp))
                NovaCoreVisual(Modifier.size(158.dp))
                Text(wakeLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (silent && wakeOn) {
                    Text("Android is not providing microphone audio. Check assistant and battery permissions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
                }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { nova.controller.activate("dashboard") }, modifier = Modifier.weight(1f)) {
                        Text("Speak to NOVA")
                    }
                    OutlinedButton(onClick = { nova.controller.activate("dashboard", listen = false) }, modifier = Modifier.weight(1f)) {
                        Text("Type command")
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Hands-free listening", fontWeight = FontWeight.Medium)
                        Text(if (wakeOn) "Wake phrase: $phrase" else "Enable voice activation", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = wakeOn, onCheckedChange = ::setWake)
                }
                if (pausedUntil > System.currentTimeMillis() && wakeOn) {
                    TextButton(onClick = { ListenerService.resume(ctx) }) { Text("Resume listening") }
                }
            }
        }

        Text("OVERVIEW", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardStat("SETUP", "$setupDone / ${setupItems.size}", "checks complete", Modifier.weight(1f))
            DashboardStat("VOICE", if (wakeOn && running) "ON" else "OFF", "wake listener", Modifier.weight(1f))
            DashboardStat("TOOLS", "64", "registered actions", Modifier.weight(1f))
        }

        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("System readiness", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("$setupDone of ${setupItems.size} setup checks complete", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${if (setupItems.isEmpty()) 0 else setupDone * 100 / setupItems.size}%", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                    Box(Modifier.fillMaxWidth(if (setupItems.isEmpty()) 0f else setupDone.toFloat() / setupItems.size).height(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                }
                val missing = Setup.missingRuntime(ctx)
                if (missing.isNotEmpty()) {
                    Button(onClick = { permissionLauncher.launch(missing.toTypedArray()) }, modifier = Modifier.padding(top = 10.dp)) {
                        Text("Grant missing permissions (${missing.size})")
                    }
                }
                val visibleSetup = if (showAllSetup) setupItems else setupItems.filter { !it.ok }.sortedByDescending { it.important }
                if (visibleSetup.isEmpty()) {
                    Text("Core setup checks look good", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                } else {
                    visibleSetup.forEach { item ->
                        SetupRow(item) { hostActivity?.let { item.fix(it) }; tick++ }
                    }
                }
                TextButton(onClick = { showAllSetup = !showAllSetup }) {
                    Text(if (showAllSetup) "Show only missing setup items" else "Show all setup items")
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("AI ENGINE", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            TextButton(onClick = { push(Screen.MODEL) }) { Text("Manage model  ›") }
        }
        AiModelCard { push(Screen.MODEL) }
        WakeModelCard()

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("COMMAND CENTRE", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            Text("TOOLS & SETTINGS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val destinations = Screen.entries.filter { it != Screen.HOME }
        destinations.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { destination ->
                    DashboardDestination(destination, Modifier.weight(1f)) { push(destination) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("NOVA • Personal AI assistant", Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NovaCoreVisual(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "nova-core")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2200), repeatMode = RepeatMode.Reverse),
        label = "core-pulse",
    )
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.tertiary
    Canvas(modifier) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.34f
        drawCircle(primary.copy(alpha = 0.08f), radius = radius * 1.42f * pulse, center = center)
        drawCircle(primary.copy(alpha = 0.12f), radius = radius * 1.16f, center = center, style = Stroke(width = 2.dp.toPx()))
        drawCircle(accent.copy(alpha = 0.7f), radius = radius * pulse, center = center, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.24f), primary.copy(alpha = 0.24f), androidx.compose.ui.graphics.Color.Transparent), center, radius), radius = radius * 0.78f, center = center)
        drawCircle(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f), radius = radius * 0.12f, center = center)
    }
}

@Composable
private fun DashboardStat(title: String, value: String, caption: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DashboardDestination(destination: Screen, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val symbol = when (destination) {
        Screen.WAKE -> "◉"
        Screen.SPEECH -> "≈"
        Screen.CUSTOM_WORDS -> "Aa"
        Screen.VOICE -> "♫"
        Screen.MODEL -> "✧"
        Screen.ACTIONS -> "⌘"
        Screen.HOME_ASSISTANT -> "⌂"
        Screen.TOOLS -> "⚙"
        Screen.POPUP -> "▣"
        Screen.BACKGROUND -> "◌"
        Screen.MEMORY -> "▤"
        Screen.LOGS -> "≋"
        Screen.ABOUT -> "ⓘ"
        Screen.HOME -> "N"
    }
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Text(symbol, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(destination.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(destination.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 22.sp)
        }
    }
}
