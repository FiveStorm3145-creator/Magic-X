package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.PlaybackState
import com.example.data.model.RepeatMode
import com.example.data.model.Track
import com.example.ui.components.LiquidFlowBackground
import com.example.ui.components.LiquidGlassBox
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.BadgeHq
import com.example.ui.theme.BadgeLossless
import com.example.ui.theme.BadgeOffline
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceLight
import com.example.ui.theme.LiquidVioletGlow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleLight
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
    track: Track,
    playbackState: PlaybackState,
    currentPositionMs: Long,
    totalDurationMs: Long,
    waveformBars: List<Float>,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    playbackSpeed: Float,
    isLyricsViewActive: Boolean,
    isQueueSheetVisible: Boolean,
    currentQueue: List<Track>,
    currentQueueIndex: Int,
    downloadProgress: Float?,
    onMinimize: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onToggleLyricsView: () -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenQueue: () -> Unit,
    onCloseQueue: () -> Unit,
    onSelectQueueTrack: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onMinimize()
    }

    val isPlaying = playbackState == PlaybackState.PLAYING

    // Subtle breathing glow intensity (NO rotation ever applied to album artwork)
    val glowTransition = rememberInfiniteTransition(label = "artwork_aura_glow")
    val glowPulse by glowTransition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.56f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = AnimRepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    // Subtle stationary scale transition when playing vs paused (strictly 0 rotation)
    val artworkScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.965f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "stationary_artwork_scale"
    )

    val playButtonScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.04f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "play_button_scale"
    )

    val trackStartColor by animateColorAsState(
        targetValue = Color(track.coverGradientStart),
        animationSpec = tween(700),
        label = "track_start_color"
    )
    val trackEndColor by animateColorAsState(
        targetValue = Color(track.coverGradientEnd),
        animationSpec = tween(700),
        label = "track_end_color"
    )

    // Interactive Seek Slider state
    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderPositionFraction by remember { mutableFloatStateOf(0f) }

    val actualProgressFraction = if (totalDurationMs > 0) {
        (currentPositionMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
    } else {
        0f
    }

    val displayProgressFraction = if (isDraggingSlider) sliderPositionFraction else actualProgressFraction

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
            .testTag("now_playing_screen")
    ) {
        // Fluid Liquid Flow animated backdrop tuned to the current track's palette
        LiquidFlowBackground(
            primaryColor = trackStartColor,
            secondaryColor = NeonPurple,
            tertiaryColor = trackEndColor,
            intensity = 0.36f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Glass Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassSurface)
                        .border(1.dp, GlassHighlight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize player",
                        tint = TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "MAGICX LIQUID STREAM",
                        color = LiquidVioletGlow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = track.album,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onOpenQueue,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassSurface)
                        .border(1.dp, GlassHighlight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.QueueMusic,
                        contentDescription = "Queue",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Elegant Audio Quality & Offline Master Indicator Pills
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = GlassSurface,
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (track.isLossless) BadgeLossless.copy(alpha = 0.55f) else NeonPurpleLight.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (track.isLossless) BadgeLossless else LiquidVioletGlow,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (track.isLossless) "HI-RES LOSSLESS 24-BIT" else track.bitrate.uppercase(),
                            color = if (track.isLossless) BadgeLossless else LiquidVioletGlow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                if (track.isDownloaded) {
                    Surface(
                        color = BadgeOffline.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BadgeOffline.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "OFFLINE MASTER",
                            color = BadgeOffline,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Center Stage: Stationary Prominent Album Artwork OR Synchronized Glass Lyrics
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (!isLyricsViewActive) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Smooth transition when changing tracks; strictly stationary orientation (NO ROTATION)
                        AnimatedContent(
                            targetState = track,
                            transitionSpec = {
                                (fadeIn(tween(420)) + scaleIn(initialScale = 0.94f, animationSpec = tween(420)))
                                    .togetherWith(fadeOut(tween(280)) + scaleOut(targetScale = 0.96f, animationSpec = tween(280)))
                                    .using(SizeTransform(clip = false))
                            },
                            label = "stationary_album_artwork_transition"
                        ) { targetTrack ->
                            val artworkShape = RoundedCornerShape(28.dp)
                            Box(
                                modifier = Modifier
                                    .size(284.dp)
                                    .scale(artworkScale)
                                    .drawBehind {
                                        // Soft ambient liquid aura behind the stationary cover
                                        val glowRadius = size.maxDimension * 0.68f
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    trackStartColor.copy(alpha = glowPulse),
                                                    NeonPurple.copy(alpha = glowPulse * 0.55f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(size.width / 2f, size.height / 2f),
                                                radius = glowRadius
                                            ),
                                            radius = glowRadius
                                        )
                                    }
                                    .shadow(
                                        elevation = 28.dp,
                                        shape = artworkShape,
                                        ambientColor = NeonPurpleLight,
                                        spotColor = trackStartColor
                                    )
                                    .clip(artworkShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(targetTrack.coverGradientStart),
                                                Color(targetTrack.coverGradientEnd)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        brush = Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.35f),
                                                NeonPurpleLight.copy(alpha = 0.45f),
                                                NeonCyan.copy(alpha = 0.25f)
                                            )
                                        ),
                                        shape = artworkShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (targetTrack.coverUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = targetTrack.coverUrl,
                                        contentDescription = targetTrack.album,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(84.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // Fluid Waveform Visualizer
                        WaveformVisualizer(
                            bars = waveformBars,
                            maxHeight = 34.dp,
                            barWidth = 3.5.dp,
                            barSpacing = 3.5.dp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    // Translucent Glass Synchronized Lyrics Card
                    LiquidGlassBox(
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 24.dp,
                        isHighlighted = true,
                        accentColor = NeonPurpleLight
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "SYNCHRONIZED LYRICS",
                                color = LiquidVioletGlow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            if (track.lyrics.isNotEmpty()) {
                                val lines = track.lyrics.lines()
                                lines.forEachIndexed { index, line ->
                                    val isHighlighted =
                                        index == (lines.size * displayProgressFraction).toInt().coerceIn(0, lines.size - 1)
                                    Text(
                                        text = line,
                                        color = if (isHighlighted) Color.White else TextSecondary.copy(alpha = 0.55f),
                                        fontSize = if (isHighlighted) 18.sp else 15.sp,
                                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 26.sp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "Instrumental Track • Immerse in the Liquid Flow",
                                    color = TextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Track Metadata & Quick Actions (Smooth AnimatedContent when song changes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = track,
                    transitionSpec = {
                        fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                    },
                    modifier = Modifier.weight(1f),
                    label = "track_title_transition"
                ) { activeTrack ->
                    Column {
                        Text(
                            text = activeTrack.title,
                            color = TextPrimary,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${activeTrack.artist} • ${activeTrack.genre}",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Translucent Glass Action Capsule (Playlist, Download, Favorite)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassSurface)
                        .border(1.dp, GlassHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onAddToPlaylistClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlaylistAdd,
                            contentDescription = "Add to playlist",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (downloadProgress != null) {
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier.size(20.dp),
                                color = NeonCyan,
                                strokeWidth = 2.dp
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (track.isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                contentDescription = if (track.isDownloaded) "Downloaded Offline" else "Download Offline",
                                tint = if (track.isDownloaded) BadgeOffline else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (track.isFavorite) "Liked" else "Like",
                            tint = if (track.isFavorite) ElectricPink else TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Smooth Interactive Seekbar with Time Badges
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = displayProgressFraction,
                    onValueChange = {
                        isDraggingSlider = true
                        sliderPositionFraction = it
                    },
                    onValueChangeFinished = {
                        isDraggingSlider = false
                        val targetMs = (sliderPositionFraction * totalDurationMs).toLong()
                        onSeekTo(targetMs)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = NeonPurpleLight,
                        inactiveTrackColor = DarkBorder.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                val currentSecs =
                    (if (isDraggingSlider) (sliderPositionFraction * totalDurationMs).toLong() else currentPositionMs) / 1000
                val totalSecs = totalDurationMs / 1000

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%d:%02d".format(currentSecs / 60, currentSecs % 60),
                        color = LiquidVioletGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "%d:%02d".format(totalSecs / 60, totalSecs % 60),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Playback Controls Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isShuffle) NeonPurple.copy(alpha = 0.25f) else Color.Transparent)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (isShuffle) NeonCyan else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(GlassSurfaceLight)
                        .border(1.dp, GlassHighlight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Glowing Liquid Gradient Play / Pause Button
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .scale(playButtonScale)
                        .shadow(
                            elevation = 20.dp,
                            shape = CircleShape,
                            ambientColor = NeonPurpleLight,
                            spotColor = NeonCyan
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    NeonPurpleLight,
                                    NeonViolet,
                                    NeonCyan
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            color = Color.White.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(GlassSurfaceLight)
                        .border(1.dp, GlassHighlight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = onToggleRepeat,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (repeatMode != RepeatMode.NONE) NeonPurple.copy(alpha = 0.25f) else Color.Transparent
                        )
                ) {
                    val icon = if (repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat
                    Icon(
                        imageVector = icon,
                        contentDescription = "Repeat",
                        tint = if (repeatMode != RepeatMode.NONE) NeonCyan else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Translucent Glass Utility Bar: Lyrics, Equalizer, Speed, Sleep Timer
            LiquidGlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                cornerRadius = 22.dp,
                containerColor = GlassSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleLyricsView) {
                        Icon(
                            imageVector = Icons.Default.Lyrics,
                            contentDescription = "Lyrics",
                            tint = if (isLyricsViewActive) NeonCyan else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(onClick = onOpenEqualizer) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Equalizer",
                            tint = LiquidVioletGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val nextSpeed = when (playbackSpeed) {
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    1.5f -> 0.8f
                                    else -> 1.0f
                                }
                                onSetPlaybackSpeed(nextSpeed)
                            },
                        color = NeonPurple.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurpleLight.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "${playbackSpeed}x",
                            color = if (playbackSpeed != 1.0f) NeonCyan else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(onClick = onOpenSleepTimer) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Sleep timer",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Modal Queue Sheet
    if (isQueueSheetVisible) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = onCloseQueue,
            sheetState = sheetState,
            containerColor = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Up Next in Queue (${currentQueue.size} tracks)",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(currentQueue, key = { index, t -> "${t.id}_$index" }) { index, qTrack ->
                        val isPlayingThis = index == currentQueueIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectQueueTrack(qTrack) },
                            color = if (isPlayingThis) DarkSurfaceElevated else Color.Transparent,
                            border = if (isPlayingThis) {
                                androidx.compose.foundation.BorderStroke(1.dp, NeonPurpleLight.copy(alpha = 0.5f))
                            } else null
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = if (isPlayingThis) NeonCyan else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qTrack.title,
                                        color = if (isPlayingThis) NeonCyan else TextPrimary,
                                        fontWeight = if (isPlayingThis) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = qTrack.artist,
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = qTrack.formattedDuration(),
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
