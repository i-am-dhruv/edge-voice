package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edgetts.BoundaryMode
import com.edgetts.EdgeTtsException
import com.edgetts.EdgeTtsPlayer
import com.edgetts.PlaybackState
import com.edgetts.SubtitleFormat
import com.edgetts.TtsOptions
import com.edgetts.Voice
import com.example.R
import com.example.data.EdgeVoicePreferences
import com.example.data.EdgeVoiceRepository
import com.example.data.ProsodyPreset
import com.example.data.ScriptSample
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EdgeVoiceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EdgeVoiceRepository()
    private val preferences = EdgeVoicePreferences(application)
    private val player: EdgeTtsPlayer = repository.createPlayer(application)

    val playbackState: StateFlow<PlaybackState> = player.state

    private val _uiState = MutableStateFlow(EdgeVoiceUiState())
    val uiState: StateFlow<EdgeVoiceUiState> = _uiState.asStateFlow()

    val filteredVoices: StateFlow<List<Voice>> = _uiState
        .map { state ->
            val base = repository.filterVoices(
                voices = state.allVoices,
                language = state.selectedLanguageFilter,
                gender = state.selectedGenderFilter,
                query = state.voiceSearchQuery
            )
            val narrowed = if (state.showFavoritesOnly) {
                base.filter { it.shortName in state.favoriteVoices }
            } else {
                base
            }
            narrowed.sortedWith(
                compareByDescending<Voice> { it.shortName == state.selectedVoiceShortName }
                    .thenByDescending { it.shortName in state.favoriteVoices }
                    .thenBy { it.locale }
                    .thenBy { it.displayName }
            )
        }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private var speakJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = preferences.settingsFlow.first()
            _uiState.update {
                it.copy(
                    selectedVoiceShortName = saved.selectedVoiceShortName,
                    ratePercent = saved.ratePercent,
                    pitchHz = saved.pitchHz,
                    volumePercent = saved.volumePercent,
                    favoriteVoices = saved.favoriteVoices,
                    isDarkMode = saved.isDarkMode
                )
            }
        }

        viewModelScope.launch {
            player.state.collect { state ->
                val finished = state is PlaybackState.Idle ||
                    state is PlaybackState.Completed ||
                    state is PlaybackState.Error
                if (finished && _uiState.value.previewingVoiceShortName != null) {
                    _uiState.update { it.copy(previewingVoiceShortName = null) }
                }
            }
        }

        loadVoices(forceRefresh = false)
    }

    fun navigateTo(destination: EdgeVoiceDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        _uiState.update { it.copy(isDarkMode = next) }
        viewModelScope.launch { preferences.saveDarkMode(next) }
    }

    fun updateScriptText(text: String) {
        _uiState.update {
            it.copy(
                scriptText = text,
                isSyncReaderVisible = if (text.isBlank()) false else it.isSyncReaderVisible
            )
        }
    }

    fun clearScript() {
        player.stop()
        _uiState.update {
            it.copy(
                scriptText = "",
                isSyncReaderVisible = false
            )
        }
    }

    fun applySampleScript(sample: ScriptSample) {
        val voices = _uiState.value.allVoices
        val targetVoice = voices.firstOrNull {
            it.shortName.equals(sample.recommendedVoice, ignoreCase = true)
        }?.shortName ?: sample.recommendedVoice

        _uiState.update {
            it.copy(
                scriptText = sample.text,
                selectedVoiceShortName = targetVoice,
                isSyncReaderVisible = false
            )
        }
        viewModelScope.launch { preferences.saveSelectedVoice(targetVoice) }
    }

    fun setSyncReaderVisible(visible: Boolean) {
        _uiState.update { it.copy(isSyncReaderVisible = visible) }
    }

    fun toggleProsodyExpanded() {
        _uiState.update { it.copy(isProsodyExpanded = !it.isProsodyExpanded) }
    }

    fun updateRate(percent: Int) {
        _uiState.update { it.copy(ratePercent = percent.coerceIn(-50, 100)) }
        persistProsody()
    }

    fun updatePitch(hz: Int) {
        _uiState.update { it.copy(pitchHz = hz.coerceIn(-30, 30)) }
        persistProsody()
    }

    fun updateVolume(percent: Int) {
        _uiState.update { it.copy(volumePercent = percent.coerceIn(-50, 50)) }
        persistProsody()
    }

    fun applyProsodyPreset(preset: ProsodyPreset) {
        _uiState.update {
            it.copy(
                ratePercent = preset.ratePercent,
                pitchHz = preset.pitchHz,
                volumePercent = preset.volumePercent
            )
        }
        persistProsody()
    }

    fun resetProsody() {
        _uiState.update { it.copy(ratePercent = 0, pitchHz = 0, volumePercent = 0) }
        persistProsody()
    }

    private fun persistProsody() {
        val current = _uiState.value
        viewModelScope.launch {
            preferences.saveProsody(
                ratePercent = current.ratePercent,
                pitchHz = current.pitchHz,
                volumePercent = current.volumePercent
            )
        }
    }

    fun loadVoices(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(voiceCatalogState = VoiceCatalogState.Loading) }
            try {
                val voices = repository.loadVoices(forceRefresh = forceRefresh)
                _uiState.update { it.copy(voiceCatalogState = VoiceCatalogState.Success(voices)) }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(voiceCatalogState = VoiceCatalogState.Error(formatEdgeTtsError(t)))
                }
            }
        }
    }

    fun updateVoiceSearch(query: String) {
        _uiState.update { it.copy(voiceSearchQuery = query) }
    }

    fun selectLanguageFilter(languageCode: String?) {
        _uiState.update {
            it.copy(
                selectedLanguageFilter = languageCode,
                showFavoritesOnly = false
            )
        }
    }

    fun selectGenderFilter(gender: String?) {
        _uiState.update { it.copy(selectedGenderFilter = gender) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update {
            val next = !it.showFavoritesOnly
            it.copy(
                showFavoritesOnly = next,
                selectedLanguageFilter = if (next) null else it.selectedLanguageFilter
            )
        }
    }

    fun toggleFavoriteVoice(shortName: String) {
        _uiState.update { state ->
            val updated = if (shortName in state.favoriteVoices) {
                state.favoriteVoices - shortName
            } else {
                state.favoriteVoices + shortName
            }
            state.copy(favoriteVoices = updated)
        }
        viewModelScope.launch { preferences.toggleFavorite(shortName) }
    }

    fun selectVoice(voice: Voice, returnToStudio: Boolean = true) {
        if (_uiState.value.previewingVoiceShortName != null) {
            player.stop()
        }
        _uiState.update {
            it.copy(
                selectedVoiceShortName = voice.shortName,
                previewingVoiceShortName = null,
                currentDestination = if (returnToStudio) EdgeVoiceDestination.STUDIO else it.currentDestination
            )
        }
        viewModelScope.launch { preferences.saveSelectedVoice(voice.shortName) }
    }

    fun previewVoice(voice: Voice) {
        val isActivePreview = _uiState.value.previewingVoiceShortName == voice.shortName &&
            (playbackState.value is PlaybackState.Playing || playbackState.value is PlaybackState.Synthesizing)
        if (isActivePreview) {
            player.stop()
            _uiState.update {
                it.copy(previewingVoiceShortName = null, isCurrentPlaybackPreview = false)
            }
            return
        }

        speakJob?.cancel()
        _uiState.update {
            it.copy(previewingVoiceShortName = voice.shortName, isCurrentPlaybackPreview = true)
        }

        speakJob = viewModelScope.launch {
            try {
                player.speak(
                    text = repository.previewPhraseFor(voice),
                    options = TtsOptions(
                        voice = voice.shortName,
                        boundaryMode = BoundaryMode.WORD
                    ),
                    cacheFileName = "edge_voice_preview.mp3"
                )
            } catch (_: CancellationException) {
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        previewingVoiceShortName = null,
                        snackbarMessage = formatEdgeTtsError(t)
                    )
                }
            }
        }
    }

    fun speakScript() {
        val state = _uiState.value
        val text = state.scriptText.trim()
        if (text.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = getString(R.string.error_empty_script)) }
            return
        }

        speakJob?.cancel()
        _uiState.update {
            it.copy(previewingVoiceShortName = null, isCurrentPlaybackPreview = false)
        }

        val options = TtsOptions.fromSliders(
            voice = state.selectedVoiceShortName,
            ratePercent = state.ratePercent,
            pitchHz = state.pitchHz,
            volumePercent = state.volumePercent,
            boundaryMode = BoundaryMode.WORD
        )

        speakJob = viewModelScope.launch {
            try {
                val result = player.speak(
                    text = text,
                    options = options,
                    cacheFileName = "edge_voice_studio.mp3"
                )
                val audioFile = player.lastAudioFile.value
                if (audioFile != null) {
                    val latest = _uiState.value
                    _uiState.update {
                        it.copy(
                            studioSnapshot = StudioSynthesisSnapshot(
                                result = result,
                                audioFile = audioFile,
                                voiceDisplayName = latest.selectedVoiceDisplayName,
                                voiceShortName = latest.selectedVoiceShortName,
                                voiceLocale = latest.selectedVoiceLocale,
                                scriptText = text
                            ),
                            isSyncReaderVisible = result.wordTimings.isNotEmpty()
                        )
                    }
                }
            } catch (_: CancellationException) {
            } catch (t: Throwable) {
                _uiState.update { it.copy(snackbarMessage = formatEdgeTtsError(t)) }
            }
        }
    }

    fun onPrimaryTransportAction() {
        when (playbackState.value) {
            is PlaybackState.Synthesizing -> stop()
            is PlaybackState.Playing -> pause()
            is PlaybackState.Paused -> resume()
            is PlaybackState.Idle,
            is PlaybackState.Completed,
            is PlaybackState.Error -> speakScript()
        }
    }

    fun pause() = player.pause()

    fun resume() = player.resume()

    fun replay() {
        when {
            _uiState.value.isCurrentPlaybackPreview -> speakScript()
            player.lastAudioFile.value?.exists() == true -> player.replay()
            else -> speakScript()
        }
    }

    fun stop() {
        speakJob?.cancel()
        player.stop()
        _uiState.update { it.copy(previewingVoiceShortName = null) }
    }

    fun seekTo(positionMs: Long) = player.seekTo(positionMs)

    fun setSubtitleFormat(format: SubtitleFormat) {
        _uiState.update { it.copy(subtitleFormat = format) }
    }

    fun setWordsPerCue(words: Int) {
        _uiState.update { it.copy(wordsPerCue = words) }
    }

    fun getCurrentCaptionsText(): String {
        val state = _uiState.value
        val result = state.studioSnapshot?.result ?: return ""
        return when (state.subtitleFormat) {
            SubtitleFormat.SRT -> result.toSrt(wordsPerCue = state.wordsPerCue)
            SubtitleFormat.VTT -> result.toVtt(wordsPerCue = state.wordsPerCue)
        }
    }

    fun exportMp3ToUri(uri: Uri) {
        val snapshot = _uiState.value.studioSnapshot ?: return
        writeBytesToUri(
            uri = uri,
            bytes = snapshot.result.audioBytes,
            successMessageRes = R.string.export_mp3_saved,
            errorMessageRes = R.string.export_mp3_save_error
        )
    }

    fun exportCaptionsToUri(uri: Uri) {
        val captions = getCurrentCaptionsText()
        if (captions.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = getString(R.string.export_no_captions_to_save)) }
            return
        }
        writeBytesToUri(
            uri = uri,
            bytes = captions.toByteArray(Charsets.UTF_8),
            successMessageRes = R.string.export_captions_saved,
            errorMessageRes = R.string.export_captions_save_error
        )
    }

    private fun writeBytesToUri(
        uri: Uri,
        bytes: ByteArray,
        @StringRes successMessageRes: Int,
        @StringRes errorMessageRes: Int
    ) {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(bytes)
                        out.flush()
                    } != null
                }.getOrDefault(false)
            }
            _uiState.update {
                it.copy(
                    snackbarMessage = getString(if (saved) successMessageRes else errorMessageRes)
                )
            }
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun getString(@StringRes resId: Int, vararg args: Any): String =
        getApplication<Application>().getString(resId, *args)

    private fun formatEdgeTtsError(throwable: Throwable): String = when (throwable) {
        is EdgeTtsException.NetworkException -> getString(R.string.error_tts_network)
        is EdgeTtsException.AuthTokenException -> getString(R.string.error_tts_auth, throwable.httpCode)
        is EdgeTtsException.NoAudioReceivedException -> getString(R.string.error_tts_no_audio)
        is EdgeTtsException.ProtocolException -> getString(R.string.error_tts_protocol)
        else -> throwable.message?.takeIf { it.isNotBlank() } ?: getString(R.string.error_tts_generic)
    }

    override fun onCleared() {
        super.onCleared()
        speakJob?.cancel()
        player.release()
    }
}
