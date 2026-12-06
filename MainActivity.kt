package com.wavee.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Deep = Color(0xFF041B2A)
private val Deep2 = Color(0xFF082D40)
private val Aqua = Color(0xFF63E7D4)
private val Muted = Color(0xFF9BC4CD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WaveeApp() }
    }
}

@Composable
fun WaveeApp() {
    var tab by remember { mutableStateOf(0) }
    var prompt by remember { mutableStateOf("") }
    var ratio by remember { mutableStateOf("9:16") }
    var quality by remember { mutableStateOf("1080p") }
    var generating by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        background = Deep, surface = Deep2, primary = Aqua,
        onPrimary = Deep, onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF06283A), Deep, Color(0xFF020F1B)))
        )) {
            OceanParticles()
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    NavigationBar(containerColor = Color(0xEE041A29)) {
                        NavigationBarItem(
                            selected = tab == 0, onClick = { tab = 0 },
                            icon = { Icon(Icons.Rounded.Waves, null) },
                            label = { Text("Create") }
                        )
                        NavigationBarItem(
                            selected = tab == 1, onClick = { tab = 1 },
                            icon = { Icon(Icons.Rounded.VideoLibrary, null) },
                            label = { Text("My videos") }
                        )
                        NavigationBarItem(
                            selected = tab == 2, onClick = { tab = 2 },
                            icon = { Icon(Icons.Rounded.PersonOutline, null) },
                            label = { Text("Profile") }
                        )
                    }
                }
            ) { padding ->
                when (tab) {
                    0 -> CreateScreen(
                        modifier = Modifier.padding(padding),
                        prompt = prompt, onPrompt = { prompt = it },
                        ratio = ratio, onRatio = { ratio = it },
                        quality = quality, onQuality = { quality = it },
                        generating = generating, status = status,
                        onGenerate = {
                            if (prompt.isBlank()) {
                                status = "Сначала опиши своё видео"
                            } else {
                                generating = true
                                status = "Подключение к AI-серверу…"
                                scope.launch {
                                    delay(1400)
                                    generating = false
                                    status = "Нужен адрес Wavee AI backend для запуска генерации."
                                }
                            }
                        }
                    )
                    1 -> LibraryScreen(Modifier.padding(padding))
                    else -> ProfileScreen(Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
fun CreateScreen(
    modifier: Modifier, prompt: String, onPrompt: (String) -> Unit,
    ratio: String, onRatio: (String) -> Unit,
    quality: String, onQuality: (String) -> Unit,
    generating: Boolean, status: String, onGenerate: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WaveeMark(48)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("wavee", fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                    Text("AI VIDEO STUDIO", color = Aqua, fontSize = 9.sp, letterSpacing = 2.5.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = Color(0x4439C9B8), shape = CircleShape) {
                    Text("BETA", Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = Aqua, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Dive into creation.", fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Text("Преврати идею в движение.", color = Muted, fontSize = 14.sp)
            }
        }
        item { OceanHero() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("YOUR IDEA", "Опиши видео")
                OutlinedTextField(
                    value = prompt, onValueChange = onPrompt,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 132.dp),
                    placeholder = { Text("Например: затерянный подводный город, мягкий свет медуз, кинематографичная камера…", color = Muted) },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Aqua, unfocusedBorderColor = Color(0xFF245064),
                        focusedContainerColor = Color(0xAA09283A),
                        unfocusedContainerColor = Color(0xAA09283A),
                        cursorColor = Aqua
                    )
                )
                Text("Подробное описание помогает получить лучший результат",
                    color = Muted, fontSize = 11.sp)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("FORMAT", "Формат видео")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("9:16", "16:9", "1:1").forEach {
                        ChoiceChip(it, ratio == it) { onRatio(it) }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("QUALITY", "Качество")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("720p", "1080p", "4K").forEach {
                        ChoiceChip(it, quality == it) { onQuality(it) }
                    }
                }
            }
        }
        item {
            Button(
                onClick = onGenerate, enabled = !generating,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = Deep)
            ) {
                if (generating) CircularProgressIndicator(
                    Modifier.size(20.dp), color = Deep, strokeWidth = 2.dp
                ) else Icon(Icons.Rounded.AutoAwesome, null)
                Spacer(Modifier.width(10.dp))
                Text(if (generating) "Подготавливаем…" else "Generate video",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(5.dp))
                if (!generating) Icon(Icons.Rounded.ArrowForward, null)
            }
            if (status.isNotBlank()) {
                Text(status, color = Aqua, fontSize = 12.sp)
            }
        }
        item {
            Text("Wavee AI • Create beyond the surface", color = Color(0xFF668C99),
                fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun OceanHero() {
    val infinite = rememberInfiniteTransition(label = "ocean")
    val drift by infinite.animateFloat(
        -10f, 10f, infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )
    Box(
        Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF12617A), Color(0xFF092B49), Color(0xFF071B36))))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color(0x335EEBDD), radius = 95f, center = Offset(size.width * .78f, size.height * .25f))
            drawCircle(Color(0x2263E7D4), radius = 65f, center = Offset(size.width * .78f, size.height * .25f))
            for (i in 0..17) {
                val x = (i * 73f + drift * (if (i % 2 == 0) 1 else -1)).mod(size.width)
                val y = (i * 37f).mod(size.height)
                drawCircle(Color(0x668BEFE6), radius = (i % 4 + 2).toFloat(), center = Offset(x, y))
            }
            val path = Path().apply {
                moveTo(0f, size.height * .78f)
                cubicTo(size.width * .25f, size.height * .55f, size.width * .5f, size.height * 1.08f, size.width, size.height * .68f)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(path, Brush.verticalGradient(listOf(Color(0x5534B7B4), Color(0xAA061D35))))
        }
        Column(Modifier.align(Alignment.CenterStart).padding(20.dp)) {
            Text("BEYOND THE SURFACE", color = Aqua, fontSize = 9.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text("Imagine deeper.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("Your next video starts here", color = Color(0xFFB4D5DC), fontSize = 11.sp)
        }
    }
}

@Composable
fun OceanParticles() {
    val transition = rememberInfiniteTransition(label = "particles")
    val phase by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(Modifier.fillMaxSize()) {
        for (i in 0..24) {
            val x = ((i * 83f) % size.width)
            val y = (size.height - ((phase * size.height + i * 91f) % size.height))
            drawCircle(Color(0x2276E9E0), radius = (i % 3 + 1.5f), center = Offset(x, y))
        }
    }
}

@Composable
fun SectionTitle(eyebrow: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(eyebrow, color = Aqua, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(13.dp),
        color = if (selected) Color(0xFF164B59) else Color(0x77203D50),
        border = BorderStroke(1.dp, if (selected) Aqua else Color(0xFF285064))
    ) {
        Text(label, Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
            color = if (selected) Aqua else Muted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun WaveeMark(size: Int) {
    Canvas(Modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height
        fun wave(y: Float, amp: Float, color: Color, phase: Float) {
            val p = Path()
            for (i in 0..100) {
                val x = w * i / 100f
                val yy = y + kotlin.math.sin((i / 100f * Math.PI * 2 + phase)).toFloat() * amp
                if (i == 0) p.moveTo(x, yy) else p.lineTo(x, yy)
            }
            drawPath(p, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * .075f, cap = StrokeCap.Round))
        }
        wave(h * .40f, h * .16f, Aqua, 0f)
        wave(h * .64f, h * .16f, Color(0xFF268FB2), .8f)
    }
}

@Composable
fun LibraryScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("My videos", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Твои созданные видео появятся здесь.", color = Muted)
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.VideoLibrary, null, tint = Aqua, modifier = Modifier.size(54.dp))
                Spacer(Modifier.height(12.dp))
                Text("Пока здесь тихо", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Создай своё первое видео на вкладке Create", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Profile", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Surface(color = Color(0x77204456), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                WaveeMark(42)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Wavee creator", fontWeight = FontWeight.SemiBold)
                    Text("Free beta account", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Text("Настройки аккаунта и подписки появятся в следующих версиях.", color = Muted)
    }
}
