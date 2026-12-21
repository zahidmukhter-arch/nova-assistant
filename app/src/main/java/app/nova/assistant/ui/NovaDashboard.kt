package app.nova.assistant.ui

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.platform.LocalContext
import app.nova.assistant.app
import app.nova.assistant.core.Phase
import app.nova.assistant.core.Who

private val IceBlue = Color(0xFF4E9FD0)
private val IceCyan = Color(0xFF76D5E8)
private val Ink = Color(0xFF263642)
private val PaleBlue = Color(0xFFE1F1F8)

@Composable
fun HomeScreen(push: (Screen) -> Unit) {
    val nova = LocalContext.current.app
    val state by nova.controller.state.collectAsState()
    var draft by remember { mutableStateOf("") }
    var showAttachmentOptions by remember { mutableStateOf(false) }
    var attachmentLabel by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) attachmentLabel = "Photo selected"
    }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) attachmentLabel = "File selected"
    }
    val cameraPicker = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) attachmentLabel = "Camera photo ready"
    }
    val sendDraft: () -> Unit = {
        val message = draft.trim()
        if (message.isNotEmpty()) {
            nova.controller.submitText(message)
            draft = ""
        }
    }

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFFF7FAFC), Color(0xFFEAF1F5), Color(0xFFF8FAFC))),
        ).navigationBarsPadding().imePadding().padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp,
                modifier = Modifier.size(42.dp).clickable { push(Screen.MENU) }) {
                Box(contentAlignment = Alignment.Center) { Text("☰", color = Ink, fontSize = 22.sp) }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("N O V A", color = Ink, fontWeight = FontWeight.Bold, letterSpacing = 3.sp, fontSize = 17.sp)
                Text("Your intelligent assistant", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, shadowElevation = 1.dp,
                modifier = Modifier.clickable { push(Screen.HANDS_FREE) }) {
                Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("◉", color = IceBlue, fontSize = 17.sp)
                    Spacer(Modifier.width(6.dp))
                    Text("Voice", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        if (state.turns.isEmpty() && state.streaming.isBlank()) {
            Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                MiniCore(Modifier.size(112.dp))
                Spacer(Modifier.height(20.dp))
                Text("Hello, I'm NOVA", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(7.dp))
                Text("What can I help you with today?", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                Spacer(Modifier.height(22.dp))
                Surface(color = Color.White.copy(alpha = 0.8f), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCE7ED))) {
                    Text("Ask a question, start a task, or explore an idea.", Modifier.padding(horizontal = 18.dp, vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.turns, key = { it.id }) { turn ->
                    val mine = turn.who == Who.USER
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Surface(
                            color = if (mine) PaleBlue else Color.White,
                            shape = RoundedCornerShape(20.dp),
                            shadowElevation = 1.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (mine) Color(0xFFC8E2EF) else Color(0xFFE4EBEF)),
                            modifier = Modifier.fillMaxWidth(0.88f),
                        ) {
                            Text(turn.text, Modifier.padding(horizontal = 15.dp, vertical = 12.dp), color = Ink, fontSize = 15.sp, lineHeight = 21.sp)
                        }
                    }
                }
                if (state.partial.isNotBlank()) item { ChatBubble(state.partial, true) }
                if (state.streaming.isNotBlank()) item { ChatBubble(state.streaming, false) }
                if (state.phase == Phase.THINKING && state.streaming.isBlank()) item { Text("NOVA is thinking…", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(10.dp)) }
            }
        }

        if (attachmentLabel != null) {
            Surface(color = PaleBlue, shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(bottom = 7.dp)) {
                Row(Modifier.padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("📎  $attachmentLabel", color = Ink, fontSize = 12.sp)
                    Text("  ×", color = Ink, fontSize = 18.sp, modifier = Modifier.clickable { attachmentLabel = null }.padding(horizontal = 5.dp))
                }
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 5.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCE6EC)),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("＋", color = IceBlue, fontSize = 25.sp, modifier = Modifier.clickable { showAttachmentOptions = true }.padding(horizontal = 5.dp))
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 12.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 16.sp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendDraft() }),
                    decorationBox = { inner ->
                        if (draft.isEmpty()) Text("Message NOVA…", color = Color(0xFF8998A2), fontSize = 15.sp)
                        inner()
                    },
                )
                Surface(shape = CircleShape, color = Color(0xFFE3F3F9), modifier = Modifier.size(40.dp).clickable { push(Screen.HANDS_FREE) }) {
                    Box(contentAlignment = Alignment.Center) { Text("🎙", fontSize = 18.sp) }
                }
                Spacer(Modifier.width(7.dp))
                Surface(shape = CircleShape, color = IceBlue, modifier = Modifier.size(40.dp).clickable { sendDraft() }) {
                    Box(contentAlignment = Alignment.Center) { Text("➤", color = Color.White, fontSize = 20.sp) }
                }
            }
        }
        Spacer(Modifier.height(7.dp))
    }

    if (showAttachmentOptions) {
        AlertDialog(
            onDismissRequest = { showAttachmentOptions = false },
            title = { Text("Add to your message") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { showAttachmentOptions = false; photoPicker.launch("image/*") }) { Text("Choose photo from gallery") }
                    TextButton(onClick = { showAttachmentOptions = false; cameraPicker.launch(null) }) { Text("Take a photo") }
                    TextButton(onClick = { showAttachmentOptions = false; documentPicker.launch(arrayOf("*/*")) }) { Text("Choose a file") }
                }
            },
            confirmButton = { TextButton(onClick = { showAttachmentOptions = false }) { Text("Close") } },
        )
    }
}

@Composable
private fun ChatBubble(text: String, user: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
        Surface(color = if (user) PaleBlue else Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Text(text, Modifier.padding(14.dp), color = Ink, fontSize = 14.sp)
        }
    }
}

@Composable
fun HandsFreeScreen(pop: () -> Unit) {
    val nova = LocalContext.current.app
    val state by nova.controller.state.collectAsState()
    DisposableEffect(nova) {
        nova.controller.activateInline("hands-free", listen = true)
        onDispose { nova.controller.deactivateInline() }
    }
    val status = when (state.phase) {
        Phase.LISTENING -> "I'm listening"
        Phase.THINKING -> "Thinking"
        Phase.SPEAKING -> "Speaking"
        else -> "Ready when you are"
    }
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE7F5FA), Color(0xFFF8FAFC), Color(0xFFDCEAF1)))).navigationBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(42.dp).clickable { pop() }) {
                Box(contentAlignment = Alignment.Center) { Text("‹", color = Ink, fontSize = 30.sp) }
            }
            Text("Hands-free NOVA", Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Spacer(Modifier.size(42.dp))
        }
        Spacer(Modifier.weight(1f))
        MiniCore(Modifier.size(260.dp))
        Spacer(Modifier.height(28.dp))
        Text(status, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Text("Talk naturally. NOVA is here to help.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        if (state.partial.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Surface(color = Color.White.copy(alpha = 0.92f), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD5E6EE))) {
                Text("Hearing: ${state.partial}", Modifier.padding(horizontal = 16.dp, vertical = 11.dp), color = Ink, fontSize = 14.sp)
            }
        }
        if (state.streaming.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(color = Color.White.copy(alpha = 0.92f), shape = RoundedCornerShape(18.dp)) {
                Text(state.streaming, Modifier.padding(14.dp), color = Ink, fontSize = 14.sp)
            }
        }
        state.turns.takeLast(3).forEach { turn ->
            Spacer(Modifier.height(7.dp))
            Text(
                (if (turn.who == Who.USER) "You: " else if (turn.who == Who.ASSISTANT) "NOVA: " else "") + turn.text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 2,
            )
        }
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(25) { i ->
                val h = listOf(8, 14, 22, 12, 28, 17, 9, 24, 14, 31, 18, 10, 25, 15, 8, 20, 29, 13, 22, 9, 17, 26, 12, 19, 8)[i]
                Box(Modifier.width(3.dp).height(h.dp).clip(CircleShape).background(IceBlue.copy(alpha = 0.75f)))
            }
        }
        Spacer(Modifier.height(30.dp))
        Surface(shape = CircleShape, color = IceBlue, shadowElevation = 8.dp, modifier = Modifier.size(78.dp).clickable { nova.controller.onMicButton() }) {
            Box(contentAlignment = Alignment.Center) { Text(if (state.phase == Phase.LISTENING) "■" else "🎙", color = Color.White, fontSize = 27.sp) }
        }
        Spacer(Modifier.height(12.dp))
        Text(if (state.phase == Phase.LISTENING) "Tap to stop listening" else "Tap to speak", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun NovaMenuScreen(pop: () -> Unit, push: (Screen) -> Unit) {
    val destinations = Screen.entries.filter { it != Screen.HOME && it != Screen.MENU && it != Screen.HANDS_FREE }
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF7FAFC), Color(0xFFEAF1F5)))).padding(20.dp),
    ) {
        Text("‹   Back to NOVA", color = IceBlue, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { pop() }.padding(vertical = 8.dp))
        Spacer(Modifier.height(8.dp))
        Text("NOVA MENU", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Your assistant, tools and preferences", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        Surface(color = Color.White.copy(alpha = 0.8f), shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCE6EC))) {
            Column(Modifier.fillMaxWidth()) {
                destinations.forEachIndexed { index, destination ->
                    Row(
                        Modifier.fillMaxWidth().clickable { push(destination) }.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE8F3F8), modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text(menuGlyph(destination), color = IceBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(destination.title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(destination.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                        }
                        Text("›", color = IceBlue, fontSize = 24.sp)
                    }
                    if (index != destinations.lastIndex) androidx.compose.material3.HorizontalDivider(color = Color(0xFFE9EEF1))
                }
            }
        }
    }
}

private fun menuGlyph(s: Screen): String = when (s) {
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
    else -> "•"
}

@Composable
private fun MiniCore(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "nova-orb")
    val spin by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "spin")
    val breathe by transition.animateFloat(0.96f, 1.04f, infiniteRepeatable(tween(1800), repeatMode = RepeatMode.Reverse), label = "breathe")
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * 0.34f * breathe
        drawCircle(Brush.radialGradient(listOf(Color(0x9976D5E8), Color(0x334E9FD0), Color.Transparent), c, r * 2.0f), r * 1.8f, c)
        drawCircle(Color.White.copy(alpha = 0.9f), r * 0.92f, c)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFB9F2FA), Color(0xFF48A9E7), Color(0xFF536CE0)), c, r), r, c)
        rotate(spin, c) {
            drawOval(Brush.linearGradient(listOf(Color(0xFFE9FFFF), Color(0xFF43BCEB), Color(0xFF5267E8))), topLeft = Offset(c.x - r * 0.92f, c.y - r * 0.25f), size = androidx.compose.ui.geometry.Size(r * 1.84f, r * 0.5f), style = Stroke(width = r * 0.13f))
            drawOval(Color.White.copy(alpha = 0.72f), topLeft = Offset(c.x - r * 0.58f, c.y - r * 0.78f), size = androidx.compose.ui.geometry.Size(r * 1.16f, r * 1.56f), style = Stroke(width = r * 0.035f))
        }
        drawCircle(Color.White.copy(alpha = 0.72f), r * 0.11f, Offset(c.x - r * 0.34f, c.y - r * 0.42f))
    }
}
