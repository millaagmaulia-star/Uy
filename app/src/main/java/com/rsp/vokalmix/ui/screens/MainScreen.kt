package com.rsp.vokalmix.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.rsp.vokalmix.data.VocalSettings

val VOCAL_FX_LIST = listOf(
    "PITCH", "HARMONY", "DOUBLE",
    "HARDTUNE", "REVERB", "ECHO",
    "BASS", "TREBLE", "DELAY"
)

val PRESETS = listOf("Default Studio", "Pop Master", "Deep Bass", "Live Stage")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    settings: VocalSettings,
    onUpdateSettings: (VocalSettings) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var youtubeUrl by remember { mutableStateOf("https://www.youtube.com/embed/jfKfPfyJRdk?autoplay=1") }
    var inputUrl by remember { mutableStateOf("https://www.youtube.com/watch?v=jfKfPfyJRdk") }
    var activeFxSet = remember(settings.fxState) {
        mutableStateOf(settings.fxState.split(",").map { it.trim() }.toSet())
    }

    val screenScrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Text("rspVOKALmix STUDIO", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings, modifier = Modifier.testTag("settings_button")) {
                        Icon(Icons.Default.Settings, contentDescription = "Advanced Settings", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        // Split layout that is fully slideable/scrollable between video and effect pads
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
                .verticalScroll(screenScrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. YouTube WebView Player (Enlarged to 280.dp for half-screen split)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        YouTubeWebView(url = youtubeUrl)
                    }
                    // URL Input bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputUrl,
                            onValueChange = { inputUrl = it },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("youtube_url_input"),
                            placeholder = { Text("Paste YouTube URL...", fontSize = 12.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        Button(
                            onClick = {
                                val videoId = extractYouTubeId(inputUrl)
                                if (videoId.isNotEmpty()) {
                                    youtubeUrl = "https://www.youtube.com/embed/$videoId?autoplay=1"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("load_youtube_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Load")
                        }
                    }
                }
            }

            // 2. Preset PAD
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("PRESET PADS", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESETS.forEach { preset ->
                        val isSelected = settings.activePreset == preset
                        Button(
                            onClick = {
                                val newSettings = settings.copy(
                                    activePreset = preset,
                                    fxState = when (preset) {
                                        "Pop Master" -> "PITCH,HARDTUNE,REVERB,BASS,TREBLE"
                                        "Deep Bass" -> "BASS,DOUBLE,REVERB"
                                        "Live Stage" -> "REVERB,ECHO,DELAY,HARMONY"
                                        else -> "REVERB,BASS"
                                    }
                                )
                                onUpdateSettings(newSettings)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("preset_btn_$preset")
                        ) {
                            Text(preset, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // 3. Vocal FX Persegi 3x3
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("VOCAL FX MATRIX (3x3)", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Active: ${activeFxSet.value.size}/9", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))

                // 3x3 Grid cards in scrollable view
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rows = VOCAL_FX_LIST.chunked(3)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { fxName ->
                                val isActive = activeFxSet.value.contains(fxName)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isActive) {
                                                Brush.verticalGradient(
                                                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                                )
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface)
                                                )
                                            }
                                        )
                                        .border(
                                            width = if (isActive) 2.dp else 1.dp,
                                            color = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            val currentSet = activeFxSet.value.toMutableSet()
                                            if (isActive) currentSet.remove(fxName) else currentSet.add(fxName)
                                            activeFxSet.value = currentSet
                                            onUpdateSettings(settings.copy(fxState = currentSet.joinToString(",")))
                                        }
                                        .testTag("fx_pad_$fxName"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(4.dp)
                                    ) {
                                        Text(
                                            text = fxName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isActive) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isActive) "ACTIVE" else "BYPASS",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.sp,
                                            color = if (isActive) MaterialTheme.colorScheme.background.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeWebView(url: String) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                loadUrl(url)
            }
        },
        update = { webView ->
            webView.loadUrl(url)
        },
        modifier = Modifier
            .fillMaxSize()
            .testTag("youtube_webview")
    )
}

fun extractYouTubeId(url: String): String {
    val pattern = "(?<=watch\\?v=|/videos/|embed/|youtu.be/|/v/|/e/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%‌​2F|youtu.be%2F)[^#&?\\n]*".toRegex()
    val match = pattern.find(url)
    return match?.value ?: if (url.length == 11) url else "jfKfPfyJRdk"
}
