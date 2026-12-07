package com.example.ui

import com.edgetts.SubtitleFormat
import com.edgetts.SynthesisResult
import com.edgetts.TtsOptions
import com.edgetts.Voice
import com.example.data.EdgeVoiceRepository
import java.io.File

enum class EdgeVoiceDestination {
    STUDIO,
    VOICES,
    EXPORT
}

sealed interface VoiceCatalogState {
    data object Loading : VoiceCatalogState
    data class Success(val voices: List<Voice>) : VoiceCatalogState
    data class Error(val message: String) : VoiceCatalogState
}

data class StudioSynthesisSnapshot(
    val result: SynthesisResult,
    val audioFile: File,
    val voiceDisplayName: String,
    val voiceShortName: String,
    val voiceLocale: String,
    val scriptText: String
)

data class EdgeVoiceUiState(
    val currentDestination: EdgeVoiceDestination = EdgeVoiceDestination.STUDIO,
    val isDarkMode: Boolean = false,
    val scriptText: String = EdgeVoiceRepository.sampleScripts.first().text,
    val selectedVoiceShortName: String = TtsOptions.DEFAULT_VOICE,
    val ratePercent: Int = 0,
    val pitchHz: Int = 0,
    val volumePercent: Int = 0,
    val isSyncReaderVisible: Boolean = false,
    val isProsodyExpanded: Boolean = true,
    val voiceCatalogState: VoiceCatalogState = VoiceCatalogState.Loading,
    val voiceSearchQuery: String = "",
    val selectedLanguageFilter: String? = null,
    val selectedGenderFilter: String? = null,
    val showFavoritesOnly: Boolean = false,
    val favoriteVoices: Set<String> = emptySet(),
    val previewingVoiceShortName: String? = null,
    val isCurrentPlaybackPreview: Boolean = false,
    val studioSnapshot: StudioSynthesisSnapshot? = null,
    val subtitleFormat: SubtitleFormat = SubtitleFormat.SRT,
    val wordsPerCue: Int = 6,
    val snackbarMessage: String? = null
) {
    val allVoices: List<Voice>
        get() = (voiceCatalogState as? VoiceCatalogState.Success)?.voices.orEmpty()

    val selectedVoice: Voice?
        get() = allVoices.firstOrNull { it.shortName.equals(selectedVoiceShortName, ignoreCase = true) }

    val selectedVoiceDisplayName: String
        get() = selectedVoice?.displayName ?: selectedVoiceShortName
            .substringAfterLast('-')
            .removeSuffix("Neural")
            .removeSuffix("Multilingual")
            .ifBlank { selectedVoiceShortName }

    val selectedVoiceLocale: String
        get() = selectedVoice?.locale ?: selectedVoiceShortName.split('-').take(2).joinToString("-")

    val selectedVoiceGender: String
        get() = selectedVoice?.gender.orEmpty()

    val hasModifiedProsody: Boolean
        get() = ratePercent != 0 || pitchHz != 0 || volumePercent != 0

    val wordCount: Int
        get() = scriptText.trim().takeIf { it.isNotEmpty() }?.split(Regex("\\s+"))?.size ?: 0
}
