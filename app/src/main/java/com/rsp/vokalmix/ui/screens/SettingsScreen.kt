package com.rsp.vokalmix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rsp.vokalmix.data.VocalSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: VocalSettings,
    onUpdateSettings: (VocalSettings) -> Unit,
    onBack: () -> Unit
) {
    var glue by remember(settings.glue) { mutableStateOf(settings.glue) }
    var ducking by remember(settings.ducking) { mutableStateOf(settings.ducking) }
    var vocalCenter by remember(settings.vocalCenter) { mutableStateOf(settings.vocalCenter) }
    var reverbLr by remember(settings.reverbLr) { mutableStateOf(settings.reverbLr) }
    var width by remember(settings.width) { mutableStateOf(settings.width) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ADVANCED VOCAL MIX", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Precision Mixing Controls", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("Fine-tune mastering parameters for professional vocal output.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)

                    Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))

                    // GLUE
                    MixingSlider(
                        title = "GLUE (Compressor Character)",
                        value = glue,
                        valueRange = 0f..1f,
                        unit = "${(glue * 100).toInt()}%",
                        onValueChange = {
                            glue = it
                            onUpdateSettings(settings.copy(glue = it))
                        },
                        testTag = "slider_glue"
                    )

                    // DUCKING
                    MixingSlider(
                        title = "DUCKING (Sidechain Beat Ducker)",
                        value = ducking,
                        valueRange = 0f..1f,
                        unit = "${(ducking * 100).toInt()}%",
                        onValueChange = {
                            ducking = it
                            onUpdateSettings(settings.copy(ducking = it))
                        },
                        testTag = "slider_ducking"
                    )

                    // Vocal Center
                    MixingSlider(
                        title = "Vocal Center (Phonic Focus)",
                        value = vocalCenter,
                        valueRange = 0f..1f,
                        unit = "${(vocalCenter * 100).toInt()}%",
                        onValueChange = {
                            vocalCenter = it
                            onUpdateSettings(settings.copy(vocalCenter = it))
                        },
                        testTag = "slider_vocal_center"
                    )

                    // Reverb Stereo L-R
                    MixingSlider(
                        title = "Reverb Stereo L-R (Spatial Spread)",
                        value = reverbLr,
                        valueRange = 0f..1f,
                        unit = "${(reverbLr * 100).toInt()}%",
                        onValueChange = {
                            reverbLr = it
                            onUpdateSettings(settings.copy(reverbLr = it))
                        },
                        testTag = "slider_reverb_lr"
                    )

                    // WIDTH
                    MixingSlider(
                        title = "WIDTH (Super-Stereo Enhancer)",
                        value = width,
                        valueRange = 0f..1f,
                        unit = "${(width * 100).toInt()}%",
                        onValueChange = {
                            width = it
                            onUpdateSettings(settings.copy(width = it))
                        },
                        testTag = "slider_width"
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun MixingSlider(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(unit, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
