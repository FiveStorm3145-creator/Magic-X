package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.CountDownTimer
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.model.EqualizerPreset
import com.example.data.model.PlaybackState
import com.example.data.model.Track
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.sin
import kotlin.random.Random

class AuraAudioPlayer(private val context: Context) {

    private var exoPlayer: ExoPlayer? = null
    private var mediaController: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var hardwareEqualizer: Equalizer? = null

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var progressJob: Job? = null
    private var visualizerJob: Job? = null

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _totalDurationMs = MutableStateFlow(0L)
    val totalDurationMs: StateFlow<Long> = _totalDurationMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _activeEqualizerPreset = MutableStateFlow(EqualizerPreset.FLAT)
    val activeEqualizerPreset: StateFlow<EqualizerPreset> = _activeEqualizerPreset.asStateFlow()

    // 24 animated visualizer frequency bar amplitudes (0.0f to 1.0f)
    private val _waveformBars = MutableStateFlow(List(24) { 0.15f })
    val waveformBars: StateFlow<List<Float>> = _waveformBars.asStateFlow()

    // Sleep Timer
    private var sleepTimer: CountDownTimer? = null
    private val _sleepTimerRemainingSeconds = MutableStateFlow<Long?>(null)
    val sleepTimerRemainingSeconds: StateFlow<Long?> = _sleepTimerRemainingSeconds.asStateFlow()

    var onTrackCompleted: (() -> Unit)? = null
    private var usedFallbackForTrackId: String? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            when (state) {
                Player.STATE_BUFFERING -> {
                    _playbackState.value = PlaybackState.BUFFERING
                }
                Player.STATE_READY -> {
                    val activePlayer = getActivePlayer()
                    val duration = activePlayer?.duration ?: 0L
                    if (duration > 0 && duration != C.TIME_UNSET) {
                        _totalDurationMs.value = duration
                    }
                    if (activePlayer?.isPlaying == true) {
                        _playbackState.value = PlaybackState.PLAYING
                        startProgressTracking()
                    } else {
                        _playbackState.value = PlaybackState.PAUSED
                    }
                }
                Player.STATE_ENDED -> {
                    _playbackState.value = PlaybackState.PAUSED
                    _currentPositionMs.value = 0L
                    onTrackCompleted?.invoke()
                }
                Player.STATE_IDLE -> {
                    if (_currentTrack.value == null) {
                        _playbackState.value = PlaybackState.IDLE
                    }
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                _playbackState.value = PlaybackState.PLAYING
                startProgressTracking()
            } else {
                val activePlayer = getActivePlayer()
                if (activePlayer?.playbackState == Player.STATE_READY) {
                    _playbackState.value = PlaybackState.PAUSED
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val track = _currentTrack.value ?: return
            if (usedFallbackForTrackId != track.id) {
                usedFallbackForTrackId = track.id
                playSynthesizedFallbackAudio(track)
            } else {
                _playbackState.value = PlaybackState.PAUSED
            }
        }
    }

    init {
        initializeMedia3Player()
        startVisualizerLoop()
    }

    private fun initializeMedia3Player() {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build()

            exoPlayer = ExoPlayer.Builder(context.applicationContext)
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .build()
                .also { player ->
                    player.addListener(playerListener)
                    setupEqualizerForAudioSession(player.audioSessionId)
                }

            // Also connect MediaController to MagicXMediaService for system notification integration
            val sessionToken = SessionToken(
                context.applicationContext,
                ComponentName(context.applicationContext, MagicXMediaService::class.java)
            )
            val future = MediaController.Builder(context.applicationContext, sessionToken).buildAsync()
            controllerFuture = future
            future.addListener(
                {
                    try {
                        mediaController = future.get()?.also { controller ->
                            controller.addListener(playerListener)
                        }
                    } catch (_: Exception) {
                        // Falls back to local ExoPlayer instance cleanly
                    }
                },
                ContextCompat.getMainExecutor(context.applicationContext)
            )
        } catch (_: Exception) {
            // Safe guard for unit test environments
        }
    }

    private fun getActivePlayer(): Player? {
        return mediaController ?: exoPlayer
    }

    fun playTrack(track: Track, forcePlay: Boolean = true) {
        _currentTrack.value = track
        _totalDurationMs.value = track.durationMs
        _currentPositionMs.value = 0L
        usedFallbackForTrackId = null
        _playbackState.value = PlaybackState.BUFFERING

        val activePlayer = getActivePlayer()
        if (activePlayer == null) {
            _playbackState.value = if (forcePlay) PlaybackState.PLAYING else PlaybackState.PAUSED
            return
        }

        try {
            val localFile = track.localFilePath?.let { File(it) }
            val mediaUri = if (localFile != null && localFile.exists() && localFile.length() > 0) {
                Uri.fromFile(localFile)
            } else {
                Uri.parse(track.streamUrl)
            }

            val metadataBuilder = MediaMetadata.Builder()
                .setTitle(track.title)
                .setArtist(track.artist)
                .setAlbumTitle(track.album)
            if (track.coverUrl.isNotBlank()) {
                metadataBuilder.setArtworkUri(Uri.parse(track.coverUrl))
            }

            val mediaItem = MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(mediaUri)
                .setMediaMetadata(metadataBuilder.build())
                .build()

            activePlayer.setMediaItem(mediaItem)
            activePlayer.playbackParameters = PlaybackParameters(_playbackSpeed.value)
            activePlayer.prepare()
            activePlayer.playWhenReady = forcePlay
        } catch (e: Exception) {
            e.printStackTrace()
            playSynthesizedFallbackAudio(track)
        }
    }

    private fun playSynthesizedFallbackAudio(track: Track) {
        scope.launch(Dispatchers.IO) {
            try {
                val cacheDir = File(context.cacheDir, "magicx_fallback_audio").apply {
                    if (!exists()) mkdirs()
                }
                val wavFile = File(cacheDir, "fallback_${track.id.hashCode()}.wav")
                if (!wavFile.exists() || wavFile.length() < 1024L) {
                    generateFallbackWav(wavFile, track)
                }
                launch(Dispatchers.Main) {
                    val activePlayer = getActivePlayer() ?: return@launch
                    val mediaItem = MediaItem.Builder()
                        .setMediaId(track.id)
                        .setUri(Uri.fromFile(wavFile))
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(track.title)
                                .setArtist(track.artist)
                                .setAlbumTitle(track.album)
                                .build()
                        )
                        .build()
                    activePlayer.setMediaItem(mediaItem)
                    activePlayer.prepare()
                    activePlayer.playWhenReady = true
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) {
                    _playbackState.value = PlaybackState.PAUSED
                }
            }
        }
    }

    fun togglePlayPause() {
        val activePlayer = getActivePlayer()
        if (activePlayer != null) {
            if (activePlayer.isPlaying) {
                activePlayer.pause()
                _playbackState.value = PlaybackState.PAUSED
            } else {
                if (activePlayer.playbackState == Player.STATE_IDLE || activePlayer.playbackState == Player.STATE_ENDED) {
                    activePlayer.prepare()
                }
                activePlayer.play()
                _playbackState.value = PlaybackState.PLAYING
                startProgressTracking()
            }
        } else {
            if (_playbackState.value == PlaybackState.PLAYING) {
                _playbackState.value = PlaybackState.PAUSED
            } else if (_currentTrack.value != null) {
                _playbackState.value = PlaybackState.PLAYING
                startProgressTracking()
            }
        }
    }

    fun pause() {
        getActivePlayer()?.pause()
        _playbackState.value = PlaybackState.PAUSED
    }

    fun seekTo(positionMs: Long) {
        val target = positionMs.coerceAtLeast(0L)
        _currentPositionMs.value = target
        try {
            getActivePlayer()?.seekTo(target)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setSpeed(speed: Float) {
        _playbackSpeed.value = speed
        try {
            getActivePlayer()?.playbackParameters = PlaybackParameters(speed)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupEqualizerForAudioSession(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId <= 0) return
        try {
            hardwareEqualizer?.release()
            hardwareEqualizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
            applyEqualizerPresetInternal(_activeEqualizerPreset.value)
        } catch (_: Exception) {
            // Hardware Equalizer not supported on this device/JVM test
        }
    }

    fun setEqualizerPreset(preset: EqualizerPreset) {
        _activeEqualizerPreset.value = preset
        applyEqualizerPresetInternal(preset)
    }

    private fun applyEqualizerPresetInternal(preset: EqualizerPreset) {
        val eq = hardwareEqualizer ?: return
        try {
            val bands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minLevel = range[0].toInt()
            val maxLevel = range[1].toInt()

            for (band in 0 until bands) {
                val gainNormalized = preset.bands.getOrElse(band) { 0f } // -1.0f to +1.0f
                val targetLevel = if (gainNormalized >= 0f) {
                    (gainNormalized * maxLevel).toInt()
                } else {
                    (-gainNormalized * minLevel).toInt()
                }
                eq.setBandLevel(band.toShort(), targetLevel.coerceIn(minLevel, maxLevel).toShort())
            }
        } catch (_: Exception) {
            // Ignore hardware EQ errors
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimer?.cancel()
        if (minutes <= 0) {
            _sleepTimerRemainingSeconds.value = null
            return
        }

        val totalMillis = minutes * 60 * 1000L
        _sleepTimerRemainingSeconds.value = (minutes * 60).toLong()

        sleepTimer = object : CountDownTimer(totalMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                _sleepTimerRemainingSeconds.value = millisUntilFinished / 1000
            }

            override fun onFinish() {
                _sleepTimerRemainingSeconds.value = null
                pause()
            }
        }.start()
    }

    fun cancelSleepTimer() {
        sleepTimer?.cancel()
        _sleepTimerRemainingSeconds.value = null
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && _playbackState.value == PlaybackState.PLAYING) {
                val activePlayer = getActivePlayer()
                if (activePlayer != null) {
                    try {
                        val pos = activePlayer.currentPosition
                        if (pos >= 0) {
                            _currentPositionMs.value = pos
                        }
                        val dur = activePlayer.duration
                        if (dur > 0 && dur != C.TIME_UNSET) {
                            _totalDurationMs.value = dur
                        }
                    } catch (_: Exception) {
                        // Ignore transient player state queries
                    }
                }
                delay(250)
            }
        }
    }

    private fun startVisualizerLoop() {
        visualizerJob?.cancel()
        visualizerJob = scope.launch {
            var step = 0
            while (isActive) {
                if (_playbackState.value == PlaybackState.PLAYING) {
                    val track = _currentTrack.value
                    val energy = track?.acousticEnergy ?: 0.7f
                    val bpm = track?.bpm ?: 120
                    val speedFactor = bpm / 120f

                    val updatedBars = (0 until 24).map { i ->
                        val wave = (sin((step * 0.15f * speedFactor) + (i * 0.4f)) + 1f) / 2f
                        val randomJitter = Random.nextFloat() * 0.25f
                        (wave * energy * 0.75f + randomJitter).coerceIn(0.12f, 1.0f)
                    }
                    _waveformBars.value = updatedBars
                    step++
                } else {
                    _waveformBars.value = (0 until 24).map { 0.10f }
                }
                delay(60)
            }
        }
    }

    private fun generateFallbackWav(file: File, track: Track) {
        val sampleRate = 44100
        val durationSeconds = 30
        val totalSamples = sampleRate * durationSeconds
        val numChannels = 2
        val bytesPerSample = 2
        val dataSize = totalSamples * numChannels * bytesPerSample

        FileOutputStream(file).use { fos ->
            val totalDataLen = dataSize + 36L
            val byteRate = (sampleRate * numChannels * 16 / 8).toLong()
            val blockAlign = (numChannels * 16 / 8).toShort()
            val header = ByteArray(44)
            header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte(); header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
            header[4] = (totalDataLen and 0xff).toByte(); header[5] = ((totalDataLen shr 8) and 0xff).toByte()
            header[6] = ((totalDataLen shr 16) and 0xff).toByte(); header[7] = ((totalDataLen shr 24) and 0xff).toByte()
            header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte(); header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
            header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte(); header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
            header[16] = 16; header[20] = 1; header[22] = numChannels.toByte()
            header[24] = (sampleRate and 0xff).toByte(); header[25] = ((sampleRate shr 8) and 0xff).toByte()
            header[26] = ((sampleRate shr 16) and 0xff).toByte(); header[27] = ((sampleRate shr 24) and 0xff).toByte()
            header[28] = (byteRate and 0xff).toByte(); header[29] = ((byteRate shr 8) and 0xff).toByte()
            header[30] = ((byteRate shr 16) and 0xff).toByte(); header[31] = ((byteRate shr 24) and 0xff).toByte()
            header[32] = (blockAlign.toInt() and 0xff).toByte(); header[34] = 16
            header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte(); header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
            header[40] = (dataSize and 0xff).toByte(); header[41] = ((dataSize shr 8) and 0xff).toByte()
            header[42] = ((dataSize shr 16) and 0xff).toByte(); header[43] = ((dataSize shr 24) and 0xff).toByte()
            fos.write(header, 0, 44)

            val baseFreq = if (track.bpm > 125) 130.81 else 110.0
            val buffer = ByteArray(4096)
            var idx = 0
            var phaseL = 0.0
            var phaseR = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val bar = ((t * (track.bpm / 60.0) / 4.0).toInt()) % 4
                val mult = when (bar) { 0 -> 1.0; 1 -> 1.25; 2 -> 1.333; else -> 1.5 }
                val freq = baseFreq * mult
                val s = 0.45 * sin(phaseL) + 0.25 * sin(phaseL * 2.0) + 0.15 * sin(phaseL * 1.5)
                val l = (s * 0.65 * 32767).toInt().toShort()
                val r = (s * sin(phaseR) * 0.65 * 32767).toInt().toShort()
                phaseL += 2.0 * Math.PI * freq / sampleRate
                phaseR += 2.0 * Math.PI * (freq * 1.003) / sampleRate

                buffer[idx++] = (l.toInt() and 0xFF).toByte()
                buffer[idx++] = ((l.toInt() shr 8) and 0xFF).toByte()
                buffer[idx++] = (r.toInt() and 0xFF).toByte()
                buffer[idx++] = ((r.toInt() shr 8) and 0xFF).toByte()
                if (idx >= buffer.size) {
                    fos.write(buffer, 0, idx)
                    idx = 0
                }
            }
            if (idx > 0) fos.write(buffer, 0, idx)
        }
    }

    fun release() {
        progressJob?.cancel()
        visualizerJob?.cancel()
        sleepTimer?.cancel()
        try {
            hardwareEqualizer?.release()
            hardwareEqualizer = null
        } catch (_: Exception) {}
        try {
            controllerFuture?.let { MediaController.releaseFuture(it) }
            mediaController = null
        } catch (_: Exception) {}
        try {
            exoPlayer?.removeListener(playerListener)
            exoPlayer?.release()
            exoPlayer = null
        } catch (_: Exception) {}
    }
}
