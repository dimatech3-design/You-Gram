package com.example.ui.viewmodel

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.MUSIC_CATALOG
import com.example.data.model.MusicTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicPlayerState(
    val currentTrack: MusicTrack? = MUSIC_CATALOG.firstOrNull(),
    val isPlaying: Boolean = false,
    val positionSec: Int = 0,
    val durationSec: Int = MUSIC_CATALOG.firstOrNull()?.durationSec ?: 180,
    val isShuffle: Boolean = false,
    val isRepeatOne: Boolean = false,
    val localTracks: List<MusicTrack> = emptyList(),
)

class MusicPlayerController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onTrackStarted: (String) -> Unit,
    private val onNotify: (String) -> Unit,
) {
    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    fun allTracks(): List<MusicTrack> = _state.value.localTracks + MUSIC_CATALOG

    fun playTrack(track: MusicTrack) {
        stopMediaPlayer()
        tickerJob?.cancel()

        if (track.localUri != null) {
            runCatching {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(context, Uri.parse(track.localUri))
                    prepare()
                    setOnCompletionListener {
                        if (_state.value.isRepeatOne) {
                            seekTo(0)
                            start()
                            _state.update { it.copy(positionSec = 0, isPlaying = true) }
                        } else {
                            nextTrack()
                        }
                    }
                    start()
                }
                mediaPlayer = mp
                val dur = (mp.duration / 1000).coerceAtLeast(1)
                _state.update {
                    it.copy(
                        currentTrack = track.copy(durationSec = dur),
                        isPlaying = true,
                        positionSec = 0,
                        durationSec = dur,
                    )
                }
                onTrackStarted(track.id)
                startTicker(isRealAudio = true)
            }.onFailure {
                onNotify("Не удалось открыть аудиофайл")
                _state.update { it.copy(isPlaying = false) }
            }
        } else {
            _state.update {
                it.copy(
                    currentTrack = track,
                    isPlaying = true,
                    positionSec = 0,
                    durationSec = track.durationSec,
                )
            }
            onTrackStarted(track.id)
            startTicker(isRealAudio = false)
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val track = current.currentTrack ?: MUSIC_CATALOG.firstOrNull() ?: return
        if (current.isPlaying) {
            mediaPlayer?.pause()
            tickerJob?.cancel()
            _state.update { it.copy(isPlaying = false) }
        } else {
            if (track.localUri != null) {
                val mp = mediaPlayer
                if (mp != null) {
                    runCatching { mp.start() }
                    _state.update { it.copy(isPlaying = true) }
                    startTicker(isRealAudio = true)
                } else {
                    playTrack(track)
                }
            } else {
                _state.update { it.copy(isPlaying = true) }
                onTrackStarted(track.id)
                startTicker(isRealAudio = false)
            }
        }
    }

    fun seekTo(second: Int) {
        val clamped = second.coerceIn(0, _state.value.durationSec.coerceAtLeast(1))
        mediaPlayer?.let { mp ->
            runCatching { mp.seekTo(clamped * 1000) }
        }
        _state.update { it.copy(positionSec = clamped) }
    }

    fun nextTrack() {
        val list = allTracks()
        if (list.isEmpty()) return
        val current = _state.value.currentTrack
        val next = if (_state.value.isShuffle && list.size > 1) {
            list.filter { it.id != current?.id }.random()
        } else {
            val idx = list.indexOfFirst { it.id == current?.id }
            list[(idx + 1).mod(list.size)]
        }
        playTrack(next)
    }

    fun prevTrack() {
        if (_state.value.positionSec > 4) {
            seekTo(0)
            return
        }
        val list = allTracks()
        if (list.isEmpty()) return
        val current = _state.value.currentTrack
        val idx = list.indexOfFirst { it.id == current?.id }
        val prev = if (idx <= 0) list.last() else list[idx - 1]
        playTrack(prev)
    }

    fun toggleShuffle() {
        _state.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun toggleRepeatOne() {
        _state.update { it.copy(isRepeatOne = !it.isRepeatOne) }
    }

    fun closeMiniPlayer() {
        stopMediaPlayer()
        tickerJob?.cancel()
        _state.update { it.copy(isPlaying = false, positionSec = 0) }
    }

    fun addLocalAudio(uri: Uri) {
        runCatching {
            val displayName = resolveDisplayName(uri) ?: "Мой трек"
            val cleanTitle = displayName.substringBeforeLast(".").ifBlank { "Мой трек" }
            val track = MusicTrack(
                id = "local_${System.currentTimeMillis()}",
                title = cleanTitle,
                artist = "С устройства",
                category = "Мои",
                durationSec = 180,
                coverHueIndex = (cleanTitle.hashCode() and 0x7fffffff) % 6,
                localUri = uri.toString(),
            )
            _state.update { it.copy(localTracks = listOf(track) + it.localTracks) }
            playTrack(track)
            onNotify("Добавлен трек: $cleanTitle")
        }.onFailure {
            onNotify("Не удалось добавить трек")
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }

    private fun startTicker(isRealAudio: Boolean) {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (true) {
                delay(1000L)
                val st = _state.value
                if (!st.isPlaying) break
                if (isRealAudio) {
                    val mp = mediaPlayer ?: break
                    val pos = runCatching { mp.currentPosition / 1000 }.getOrDefault(st.positionSec)
                    _state.update { it.copy(positionSec = pos.coerceAtMost(it.durationSec)) }
                } else {
                    val nextPos = st.positionSec + 1
                    if (nextPos >= st.durationSec) {
                        if (st.isRepeatOne) {
                            _state.update { it.copy(positionSec = 0) }
                        } else {
                            nextTrack()
                            break
                        }
                    } else {
                        _state.update { it.copy(positionSec = nextPos) }
                    }
                }
            }
        }
    }

    private fun stopMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        tickerJob?.cancel()
        stopMediaPlayer()
    }
}
