package com.example.ui.dialogs

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TasteProfile
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleLight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

val availableGenres = listOf(
    "Synthwave", "Lo-Fi", "Cyberpunk", "Indie Pop",
    "Ambient", "Deep House", "Acoustic", "R&B"
)

val availableMoods = listOf(
    "Chill", "Focus", "Workout", "Late Night", "Uplifting"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TuneTasteDialog(
    initialProfile: TasteProfile,
    onDismiss: () -> Unit,
    onSaveProfile: (genres: Set<String>, moods: Set<String>, energy: Float, valence: Float) -> Unit
) {
    var selectedGenres by remember { mutableStateOf(initialProfile.favoriteGenres) }
    var selectedMoods by remember { mutableStateOf(initialProfile.preferredMoods) }
    var energy by remember { mutableFloatStateOf(initialProfile.targetEnergy) }
    var valence by remember { mutableFloatStateOf(initialProfile.targetValence) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = NeonPurpleLight,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Personalize Taste Engine",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Tune the algorithmic weighting for your Daily Mix and Discovery Radar.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                // Favorite Genres
                Column {
                    Text(
                        text = "Preferred Genres",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableGenres.forEach { genre ->
                            val isSelected = selectedGenres.contains(genre)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedGenres = if (isSelected) {
                                            selectedGenres - genre
                                        } else {
                                            selectedGenres + genre
                                        }
                                    },
                                color = if (isSelected) NeonPurple else DarkSurfaceElevated,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = genre,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Preferred Moods
                Column {
                    Text(
                        text = "Vibe & Mood Affinities",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableMoods.forEach { mood ->
                            val isSelected = selectedMoods.contains(mood)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedMoods = if (isSelected) {
                                            selectedMoods - mood
                                        } else {
                                            selectedMoods + mood
                                        }
                                    },
                                color = if (isSelected) NeonCyan else DarkSurfaceElevated,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = mood,
                                    color = if (isSelected) Color.Black else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Acoustic Energy Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Acoustic Energy",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (energy < 0.4f) "Calm & Mellow" else if (energy < 0.7f) "Balanced Flow" else "High Energy Drive",
                            color = NeonPurpleLight,
                            fontSize = 12.sp
                        )
                    }
                    Slider(
                        value = energy,
                        onValueChange = { energy = it },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonPurpleLight,
                            activeTrackColor = NeonPurple,
                            inactiveTrackColor = DarkBorder
                        )
                    )
                }

                // Acoustic Valence / Positivity Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Atmospheric Tone (Valence)",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (valence < 0.4f) "Deep / Melancholic" else if (valence < 0.7f) "Neutral Ambience" else "Uplifting & Radiant",
                            color = NeonCyan,
                            fontSize = 12.sp
                        )
                    }
                    Slider(
                        value = valence,
                        onValueChange = { valence = it },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = DarkBorder
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveProfile(selectedGenres, selectedMoods, energy, valence)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text("Save Preferences")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
