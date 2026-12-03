
package com.myassistant.app.ui

import android.speech.tts.TextToSpeech
import java.util.Locale
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myassistant.app.AppSettings
import com.myassistant.app.ConfirmationMode
import com.myassistant.app.commands.CommandProcessor
import java.util.Locale

private val Navy = Color(0xFF07152F)
private val Blue = Color(0xFF1677FF)
private val Cyan = Color(0xFF35D7FF)

@Composable
fun AssistantScreen() {
    val context = LocalContext.current

    var ttsReady by remember { mutableStateOf(false) }

val textToSpeech = remember {
    TextToSpeech(context) { result ->
        ttsReady = result == TextToSpeech.SUCCESS
    }
}

DisposableEffect(textToSpeech) {
    onDispose {
        textToSpeech.stop()
        textToSpeech.shutdown()
    }
}

LaunchedEffect(status, ttsReady) {
    if (ttsReady) {
        textToSpeech.language = Locale("hi", "IN")
        textToSpeech.setSpeechRate(0.9f)
        textToSpeech.speak(
            status,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "assistant_status"
        )
    }
}
    var status by remember { mutableStateOf("Ready when you are") }
    var heard by remember {
        mutableStateOf("अपना आदेश बोलने के लिए माइक्रोफोन दबाएँ")
    }
    var mode by remember {
        mutableStateOf(AppSettings.getConfirmationMode(context))
    }
    var pendingConfirmation by remember { mutableStateOf(false) }
    var pendingMessage by remember { mutableStateOf("") }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var engineReady = false
        val engine = TextToSpeech(context) { result ->
            if (result == TextToSpeech.SUCCESS) {
                val language = tts?.setLanguage(Locale("hi", "IN"))
                ttsReady = language != null &&
                    language != TextToSpeech.LANG_MISSING_DATA &&
                    language != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        tts = engine

        onDispose {
            engine.stop()
            engine.shutdown()
            tts = null
            ttsReady = false
        }
    }

    LaunchedEffect(status, ttsReady) {
        if (ttsReady && status != "Ready when you are") {
            tts?.speak(
                status,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "assistant_response"
            )
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()

        if (spoken.isNullOrBlank()) {
            status = "आवाज़ समझ नहीं आई। फिर कोशिश करें।"
        } else {
            heard = spoken
            val command = CommandProcessor.process(context, spoken)
            status = command.message

            if (command.requiresConfirmation) {
                pendingMessage = command.message
                pendingAction = command.pendingAction
                pendingConfirmation = true
            } else {
                command.pendingAction?.invoke()
            }
        }
    }

    fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "My Assistant को आदेश दें")
        }

        runCatching { speechLauncher.launch(intent) }
            .onFailure {
                status = "इस डिवाइस पर Speech Recognition उपलब्ध नहीं है।"
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Navy, Color(0xFF0A2A55), Color(0xFF030B19))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "MY ASSISTANT",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Text(
                "YOUR VOICE. YOUR CONTROL.",
                color = Cyan,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(46.dp))

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0x5535D7FF),
                                Color(0x221677FF),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = { listen() },
                    modifier = Modifier.size(142.dp),
                    shape = CircleShape,
                    color = Blue,
                    shadowElevation = 18.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🎙", fontSize = 48.sp)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("TAP TO SPEAK", color = Cyan, fontSize = 12.sp)

            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xCC10294B)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("YOU SAID", color = Cyan, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(heard, color = Color.White, fontSize = 17.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("ASSISTANT STATUS", color = Cyan, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(status, color = Color(0xFFDCEBFF), fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(22.dp))
            Text("CONFIRMATION PREFERENCE", color = Cyan, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))

            ConfirmationMode.entries.forEach { option ->
                val label = when (option) {
                    ConfirmationMode.ALWAYS -> "हर कार्रवाई से पहले पूछें"
                    ConfirmationMode.SENSITIVE_ONLY -> "केवल संवेदनशील कामों पर पूछें"
                    ConfirmationMode.NEVER -> "Confirmation न पूछें"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = mode == option,
                        onClick = {
                            mode = option
                            AppSettings.setConfirmationMode(context, option)
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Cyan,
                            unselectedColor = Color.LightGray
                        )
                    )
                    Text(label, color = Color.White, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.weight(1f))
            Text(
                "Phase 1 • Voice input • Voice response",
                color = Color(0xFF91A9C8),
                fontSize = 10.sp
            )
        }
    }

    if (pendingConfirmation) {
        AlertDialog(
            onDismissRequest = { pendingConfirmation = false },
            title = { Text("आदेश की पुष्टि करें") },
            text = { Text(pendingMessage) },
            confirmButton = {
                TextButton(onClick = {
                    pendingAction?.invoke()
                    pendingConfirmation = false
                    status = "पुष्टि प्राप्त हुई।"
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingConfirmation = false
                    pendingAction = null
                    status = "कार्रवाई रद्द कर दी गई।"
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
