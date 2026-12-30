package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.ui.theme.CardElevated
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import java.util.Locale

/**
 * Google-style live voice search dialog using Android SpeechRecognizer
 * with animated pulsing audio rings, live partial transcript, Hinglish/English support,
 * and automatic fallback to RecognizerIntent.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceSearchDialog(
    onResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var partialText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Tap mic & speak dish or table…") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var rmsLevel by remember { mutableFloatStateOf(0f) }

    val hasMicPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val intentFallbackLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onResult(spoken)
            } else {
                statusText = "Didn't catch that. Try again."
            }
        }
    }

    val launchSystemIntent: () -> Unit = {
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak dish, drink, or table (e.g. 2 Butter Naan)")
            }
            intentFallbackLauncher.launch(intent)
        }.onFailure {
            errorText = "Voice service unavailable on this device."
        }
    }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    fun startListening() {
        errorText = null
        partialText = ""
        if (recognizer == null) {
            launchSystemIntent()
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("en", "IN").toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        runCatching {
            recognizer.startListening(intent)
            isListening = true
            statusText = "Listening…"
        }.onFailure {
            isListening = false
            launchSystemIntent()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission.value = granted
        if (granted) {
            startListening()
        } else {
            errorText = "Mic permission denied. Use Google Voice button or allow mic in Settings."
        }
    }

    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                statusText = "Speak now…"
            }
            override fun onBeginningOfSpeech() {
                statusText = "Listening…"
            }
            override fun onRmsChanged(rmsdB: Float) {
                rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                isListening = false
                statusText = "Processing…"
            }
            override fun onError(error: Int) {
                isListening = false
                rmsLevel = 0f
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech heard. Tap mic to retry."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Timeout. Tap mic and speak clearly."
                    SpeechRecognizer.ERROR_AUDIO -> "Audio error. Try Google Voice below."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Network needed for voice. Tap Google Voice or type code."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic permission required."
                    else -> "Try speaking again or tap Google Voice."
                }
                errorText = msg
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                rmsLevel = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull()
                if (!top.isNullOrBlank()) {
                    onResult(top)
                } else {
                    errorText = "Could not understand. Try again."
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val live = matches?.firstOrNull()
                if (!live.isNullOrBlank()) {
                    partialText = live
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        onDispose {
            runCatching {
                recognizer?.cancel()
                recognizer?.destroy()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (hasMicPermission.value) {
            startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val pulse = rememberInfiniteTransition(label = "voice_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.38f else 1.05f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "ring_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CardElevated,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KKS Voice Search",
                        style = MaterialTheme.typography.titleLarge.copy(color = ChampagneGold)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close voice search",
                            tint = MutedSlate
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(98.dp)
                            .scale(if (isListening) (ringScale + rmsLevel * 0.25f) else 1f)
                            .clip(CircleShape)
                            .background(ChampagneGold.copy(alpha = if (isListening) 0.18f else 0.08f))
                    )
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(if (isListening) ChampagneGold else GoldContainer)
                            .border(2.dp, ChampagneGold, CircleShape)
                            .clickable {
                                if (isListening) {
                                    recognizer?.stopListening()
                                } else if (hasMicPermission.value) {
                                    startListening()
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                            .testTag("voice_mic_trigger"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Speak",
                            tint = if (isListening) Color(0xFF1A140A) else ChampagneGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = if (partialText.isNotBlank()) "“$partialText”" else statusText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (partialText.isNotBlank()) IvoryText else MutedSlate,
                        fontWeight = if (partialText.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center
                )

                if (errorText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall.copy(color = DangerRed),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Try saying:",
                    style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("2 Butter Naan", "Paneer Makhani", "Kingfisher 650", "Table DJ2").forEach { sample ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldContainer,
                            modifier = Modifier.clickable { onResult(sample) }
                        ) {
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.labelSmall.copy(color = ChampagneGold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = launchSystemIntent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("google_voice_fallback")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardVoice,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Google Voice", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            if (partialText.isNotBlank()) onResult(partialText) else onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (partialText.isNotBlank()) "Use" else "Cancel",
                            color = Color(0xFF1A140A)
                        )
                    }
                }
            }
        }
    }
}
