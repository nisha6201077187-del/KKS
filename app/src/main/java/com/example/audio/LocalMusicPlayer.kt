package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MusicTrack(
    val uriString: String,
    val title: String
)

data class MusicPlayerState(
    val tracks: List<MusicTrack> = emptyList(),
    val currentIndex: Int = -1,
    val playing: Boolean = false,
    val loopAll: Boolean = true,
    val volume: Float = 0.85f,
    val errorMessage: String? = null
) {
    val currentTrack: MusicTrack? get() = tracks.getOrNull(currentIndex)
}

/**
 * Zero-permission local music player backed by the Android Storage Access Framework
 * (ActivityResultContracts.OpenMultipleDocuments for audio files).
 * Requires zero broad storage permissions per Google Play policy.
 */
class LocalMusicPlayer(private val context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var mediaPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(MusicPlayerState(tracks = loadSavedTracks()))
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    fun addUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val existing = _state.value.tracks.toMutableList()
        var addedAny = false
        for (uri in uris) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Provider may not offer persistable permissions; still playable this session
            }
            val uriStr = uri.toString()
            if (existing.none { it.uriString == uriStr }) {
                existing.add(MusicTrack(uriStr, resolveDisplayName(uri)))
                addedAny = true
            }
        }
        if (addedAny) {
            saveTracks(existing)
            val nextIndex = if (_state.value.currentIndex < 0) 0 else _state.value.currentIndex
            _state.update {
                it.copy(tracks = existing, currentIndex = nextIndex, errorMessage = null)
            }
            if (!_state.value.playing) {
                playAt(nextIndex)
            }
        }
    }

    fun removeTrack(index: Int) {
        val current = _state.value
        if (index !in current.tracks.indices) return
        val updated = current.tracks.toMutableList().apply { removeAt(index) }
        saveTracks(updated)
        if (updated.isEmpty()) {
            stopAndRelease()
            _state.update { it.copy(tracks = emptyList(), currentIndex = -1, playing = false) }
            return
        }
        val wasCurrent = index == current.currentIndex
        val newIndex = when {
            wasCurrent -> index.coerceAtMost(updated.lastIndex)
            index < current.currentIndex -> current.currentIndex - 1
            else -> current.currentIndex
        }
        _state.update { it.copy(tracks = updated, currentIndex = newIndex) }
        if (wasCurrent && current.playing) {
            playAt(newIndex)
        }
    }

    fun playAt(index: Int) {
        val tracks = _state.value.tracks
        if (index !in tracks.indices) return
        val track = tracks[index]
        stopAndRelease()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context.applicationContext, Uri.parse(track.uriString))
                val vol = _state.value.volume
                setVolume(vol, vol)
                setOnPreparedListener { player ->
                    player.start()
                    _state.update {
                        it.copy(currentIndex = index, playing = true, errorMessage = null)
                    }
                }
                setOnCompletionListener {
                    if (_state.value.loopAll || _state.value.currentIndex < _state.value.tracks.lastIndex) {
                        nextTrack()
                    } else {
                        _state.update { it.copy(playing = false) }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(playing = false, errorMessage = "Could not play ${track.title}")
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            _state.update { it.copy(currentIndex = index, errorMessage = null) }
        } catch (_: Exception) {
            _state.update {
                it.copy(playing = false, errorMessage = "File unavailable. Please re-add from storage.")
            }
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        if (current.tracks.isEmpty()) return
        val mp = mediaPlayer
        if (mp == null) {
            playAt(if (current.currentIndex >= 0) current.currentIndex else 0)
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(playing = false) }
            } else {
                mp.start()
                _state.update { it.copy(playing = true) }
            }
        } catch (_: Exception) {
            playAt(if (current.currentIndex >= 0) current.currentIndex else 0)
        }
    }

    fun nextTrack() {
        val tracks = _state.value.tracks
        if (tracks.isEmpty()) return
        val next = (_state.value.currentIndex + 1) % tracks.size
        playAt(next)
    }

    fun prevTrack() {
        val tracks = _state.value.tracks
        if (tracks.isEmpty()) return
        val prev = if (_state.value.currentIndex <= 0) tracks.lastIndex else _state.value.currentIndex - 1
        playAt(prev)
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: Exception) {
            // Ignored
        }
        _state.update { it.copy(volume = clamped) }
    }

    fun toggleLoop() {
        _state.update { it.copy(loopAll = !it.loopAll) }
    }

    private fun resolveDisplayName(uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }?.substringBeforeLast('.')?.take(42) ?: "Local Track"
        } catch (_: Exception) {
            uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.take(42)
                ?: "Local Track"
        }
    }

    private fun loadSavedTracks(): List<MusicTrack> {
        val raw = prefs.getStringSet(KEY_TRACKS, emptySet()) ?: emptySet()
        return raw.mapNotNull { entry ->
            val sep = entry.indexOf('|')
            if (sep <= 0) null
            else MusicTrack(
                uriString = entry.substring(sep + 1),
                title = entry.substring(0, sep)
            )
        }.sortedBy { it.title }
    }

    private fun saveTracks(tracks: List<MusicTrack>) {
        val encoded = tracks.map { "${it.title.replace('|', ' ')}|${it.uriString}" }.toSet()
        prefs.edit().putStringSet(KEY_TRACKS, encoded).apply()
    }

    private fun stopAndRelease() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        stopAndRelease()
    }

    companion object {
        private const val PREFS_NAME = "bharat_yatra_music"
        private const val KEY_TRACKS = "saved_tracks"
    }
}
