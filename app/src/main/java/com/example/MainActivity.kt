package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.LiquidFlowBackground
import com.example.ui.components.MiniPlayer
import com.example.ui.dialogs.AddToPlaylistDialog
import com.example.ui.dialogs.CreatePlaylistDialog
import com.example.ui.dialogs.EqualizerDialog
import com.example.ui.dialogs.SleepTimerDialog
import com.example.ui.dialogs.TuneTasteDialog
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.ExtractorScreen
import com.example.ui.screens.NowPlayingSheet
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AuraTheme
import com.example.ui.theme.DarkBg
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LiquidVioletGlow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleLight
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuraTheme {
                AuraApp()
            }
        }
    }
}

@Composable
fun AuraApp(
    viewModel: MusicViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val isNowPlayingExpanded by viewModel.isNowPlayingExpanded.collectAsState()
    val currentTrack by viewModel.currentTrack.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val currentPositionMs by viewModel.currentPositionMs.collectAsState()
    val totalDurationMs by viewModel.totalDurationMs.collectAsState()
    val waveformBars by viewModel.waveformBars.collectAsState()
    val isShuffle by viewModel.isShuffle.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val isLyricsViewActive by viewModel.isLyricsViewActive.collectAsState()
    val isQueueSheetVisible by viewModel.isQueueSheetVisible.collectAsState()
    val currentQueue by viewModel.currentQueue.collectAsState()
    val currentQueueIndex by viewModel.currentQueueIndex.collectAsState()
    val downloadProgress by viewModel.downloadProgress.collectAsState()

    // Data flows
    val favoriteTracks by viewModel.favoriteTracks.collectAsState()
    val downloadedTracks by viewModel.downloadedTracks.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsState()
    val tasteProfile by viewModel.tasteProfile.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearchingOnline by viewModel.isSearchingOnline.collectAsState()
    val onlineSearchResults by viewModel.onlineSearchResults.collectAsState()
    val activeEqualizer by viewModel.activeEqualizerPreset.collectAsState()
    val sleepTimerSeconds by viewModel.sleepTimerRemainingSeconds.collectAsState()

    // Dialog flags
    val isCreatePlaylistDialogOpen by viewModel.isCreatePlaylistDialogOpen.collectAsState()
    val trackForPlaylistAdd by viewModel.trackForPlaylistAdd.collectAsState()
    val isTuneTasteDialogOpen by viewModel.isTuneTasteDialogOpen.collectAsState()
    val isEqualizerDialogOpen by viewModel.isEqualizerDialogOpen.collectAsState()
    val isSleepTimerDialogOpen by viewModel.isSleepTimerDialogOpen.collectAsState()

    val primaryGlow = currentTrack?.let { Color(it.coverGradientStart) } ?: NeonPurple
    val secondaryGlow = currentTrack?.let { Color(it.coverGradientEnd) } ?: NeonViolet

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Ambient Liquid Flow Background across the entire app
        LiquidFlowBackground(
            primaryColor = primaryGlow,
            secondaryColor = NeonPurple,
            tertiaryColor = secondaryGlow,
            intensity = 0.25f
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    // Floating Liquid Glass Mini Player
                    MiniPlayer(
                        currentTrack = currentTrack,
                        playbackState = playbackState,
                        currentPositionMs = currentPositionMs,
                        totalDurationMs = totalDurationMs,
                        onExpandClick = { viewModel.setNowPlayingExpanded(true) },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onSkipNext = { viewModel.playNext() }
                    )

                    // Translucent Liquid Glass Navigation Bar
                    NavigationBar(
                        containerColor = GlassSurface,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        GlassHighlight,
                                        NeonPurpleLight.copy(alpha = 0.35f),
                                        GlassHighlight
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .testTag("bottom_nav_bar")
                    ) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = LiquidVioletGlow,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NeonPurple.copy(alpha = 0.38f)
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.EXTRACTOR,
                            onClick = { viewModel.selectTab(MainTab.EXTRACTOR) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Stream"
                                )
                            },
                            label = { Text("Stream", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = navColors
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.PLAYLISTS,
                            onClick = { viewModel.selectTab(MainTab.PLAYLISTS) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.QueueMusic,
                                    contentDescription = "Playlists"
                                )
                            },
                            label = { Text("Playlists", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = navColors
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.DOWNLOADS,
                            onClick = { viewModel.selectTab(MainTab.DOWNLOADS) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.DownloadDone,
                                    contentDescription = "Downloads"
                                )
                            },
                            label = { Text("Downloads", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = navColors
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.SOUND_LAB,
                            onClick = { viewModel.selectTab(MainTab.SOUND_LAB) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = "Sound Lab"
                                )
                            },
                            label = { Text("Sound Lab", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = navColors
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                // Smooth fluid transition between screens
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "liquid_tab_transition"
                ) { targetTab ->
                    when (targetTab) {
                        MainTab.EXTRACTOR -> {
                            ExtractorScreen(
                                searchQuery = searchQuery,
                                isSearching = isSearchingOnline,
                                tracks = onlineSearchResults,
                                currentTrackId = currentTrack?.id,
                                isPlaying = playbackState == com.example.data.model.PlaybackState.PLAYING,
                                downloadProgress = downloadProgress,
                                onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                                onSearchTriggered = { viewModel.searchOnlineWithNewPipe(it) },
                                onTrackClick = { track, queue -> viewModel.playTrack(track, queue) },
                                onDownloadClick = {
                                    if (it.isDownloaded) viewModel.removeDownload(it) else viewModel.downloadTrack(it)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(it) }
                            )
                        }

                        MainTab.PLAYLISTS -> {
                            PlaylistsScreen(
                                playlists = playlists,
                                selectedPlaylistId = selectedPlaylistId,
                                favoriteTracks = favoriteTracks,
                                downloadedTracks = downloadedTracks,
                                currentTrackId = currentTrack?.id,
                                isPlaying = playbackState == com.example.data.model.PlaybackState.PLAYING,
                                downloadProgress = downloadProgress,
                                getPlaylistFlow = { id -> viewModel.repository.getPlaylistWithTracks(id) },
                                onOpenPlaylist = { viewModel.openPlaylist(it) },
                                onClosePlaylist = { viewModel.closePlaylist() },
                                onCreatePlaylistClick = { viewModel.openCreatePlaylistDialog() },
                                onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                onTrackClick = { track, queue -> viewModel.playTrack(track, queue) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onDownloadClick = {
                                    if (it.isDownloaded) viewModel.removeDownload(it) else viewModel.downloadTrack(it)
                                },
                                onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(it) },
                                onRemoveFromPlaylist = { playlistId, track ->
                                    viewModel.removeTrackFromPlaylist(playlistId, track)
                                },
                                onDownloadPlaylist = { viewModel.downloadPlaylist(it) }
                            )
                        }

                        MainTab.DOWNLOADS -> {
                            DownloadsScreen(
                                downloadedTracks = downloadedTracks,
                                currentTrackId = currentTrack?.id,
                                isPlaying = playbackState == com.example.data.model.PlaybackState.PLAYING,
                                onTrackClick = { track, queue -> viewModel.playTrack(track, queue) },
                                onDeleteDownload = { viewModel.removeDownload(it) },
                                onNavigateToStream = { viewModel.selectTab(MainTab.EXTRACTOR) }
                            )
                        }

                        MainTab.SOUND_LAB -> {
                            SettingsScreen(
                                tasteProfile = tasteProfile,
                                downloadedTracks = downloadedTracks,
                                activeEqualizer = activeEqualizer,
                                sleepTimerSeconds = sleepTimerSeconds,
                                onSetAudioQuality = { viewModel.setAudioQuality(it) },
                                onSetOfflineOnlyMode = { viewModel.setOfflineOnlyMode(it) },
                                onOpenEqualizer = { viewModel.openEqualizerDialog() },
                                onOpenSleepTimer = { viewModel.openSleepTimerDialog() },
                                onOpenTuneTaste = { viewModel.openTuneTasteDialog() },
                                onClearAllDownloads = { viewModel.clearAllDownloads() }
                            )
                        }
                    }
                }
            }
        }

        // Full Screen Immersive Liquid Flow Now Playing Overlay
        AnimatedVisibility(
            visible = isNowPlayingExpanded && currentTrack != null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(240)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeOut(tween(200))
        ) {
            currentTrack?.let { track ->
                NowPlayingSheet(
                    track = track,
                    playbackState = playbackState,
                    currentPositionMs = currentPositionMs,
                    totalDurationMs = totalDurationMs,
                    waveformBars = waveformBars,
                    isShuffle = isShuffle,
                    repeatMode = repeatMode,
                    playbackSpeed = playbackSpeed,
                    isLyricsViewActive = isLyricsViewActive,
                    isQueueSheetVisible = isQueueSheetVisible,
                    currentQueue = currentQueue,
                    currentQueueIndex = currentQueueIndex,
                    downloadProgress = downloadProgress[track.id],
                    onMinimize = { viewModel.setNowPlayingExpanded(false) },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onNext = { viewModel.playNext() },
                    onPrevious = { viewModel.playPrevious() },
                    onSeekTo = { viewModel.seekTo(it) },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onToggleRepeat = { viewModel.toggleRepeat() },
                    onToggleFavorite = { viewModel.toggleFavorite(track) },
                    onDownloadClick = {
                        if (track.isDownloaded) viewModel.removeDownload(track) else viewModel.downloadTrack(track)
                    },
                    onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(track) },
                    onToggleLyricsView = { viewModel.toggleLyricsView() },
                    onSetPlaybackSpeed = { viewModel.setPlaybackSpeed(it) },
                    onOpenEqualizer = { viewModel.openEqualizerDialog() },
                    onOpenSleepTimer = { viewModel.openSleepTimerDialog() },
                    onOpenQueue = { viewModel.setQueueSheetVisible(true) },
                    onCloseQueue = { viewModel.setQueueSheetVisible(false) },
                    onSelectQueueTrack = { viewModel.playTrack(it) }
                )
            }
        }

        // Dialogs
        if (isCreatePlaylistDialogOpen) {
            CreatePlaylistDialog(
                onDismiss = { viewModel.closeCreatePlaylistDialog() },
                onCreate = { name, desc, startCol, endCol, icon ->
                    viewModel.createPlaylist(name, desc, startCol, endCol, icon)
                }
            )
        }

        trackForPlaylistAdd?.let { track ->
            AddToPlaylistDialog(
                track = track,
                playlists = playlists,
                onDismiss = { viewModel.closeAddToPlaylistDialog() },
                onPlaylistSelected = { playlist ->
                    viewModel.addTrackToPlaylist(playlist.id, track)
                },
                onCreateNewPlaylistClick = {
                    viewModel.openCreatePlaylistDialog()
                }
            )
        }

        if (isTuneTasteDialogOpen) {
            TuneTasteDialog(
                initialProfile = tasteProfile,
                onDismiss = { viewModel.closeTuneTasteDialog() },
                onSaveProfile = { genres, moods, energy, valence ->
                    viewModel.updateTasteProfile(genres, moods, energy, valence)
                }
            )
        }

        if (isEqualizerDialogOpen) {
            EqualizerDialog(
                currentPreset = activeEqualizer,
                onPresetSelected = { viewModel.setEqualizerPreset(it) },
                onDismiss = { viewModel.closeEqualizerDialog() }
            )
        }

        if (isSleepTimerDialogOpen) {
            SleepTimerDialog(
                remainingSeconds = sleepTimerSeconds,
                onSetTimerMinutes = { viewModel.setSleepTimer(it) },
                onCancelTimer = { viewModel.cancelSleepTimer() },
                onDismiss = { viewModel.closeSleepTimerDialog() }
            )
        }
    }
}
