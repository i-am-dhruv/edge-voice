package com.example

import com.edgetts.TtsOptions
import com.example.ui.EdgeVoiceUiState
import com.example.ui.components.formatTimeMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeVoiceUnitTest {

    @Test
    fun formatTimeMs_formatsMinutesAndSeconds() {
        assertEquals("00:00", formatTimeMs(0L))
        assertEquals("00:09", formatTimeMs(9_400L))
        assertEquals("01:05", formatTimeMs(65_000L))
        assertEquals("00:00", formatTimeMs(-500L))
    }

    @Test
    fun uiState_wordCountAndProsodyFlags() {
        val defaultState = EdgeVoiceUiState(scriptText = "Hello Edge Voice studio")
        assertEquals(4, defaultState.wordCount)
        assertFalse(defaultState.hasModifiedProsody)

        val emptyState = defaultState.copy(scriptText = "   ")
        assertEquals(0, emptyState.wordCount)

        val modified = defaultState.copy(ratePercent = 15)
        assertTrue(modified.hasModifiedProsody)
    }

    @Test
    fun uiState_fallbackVoiceDisplayNameStripsSuffixes() {
        val state = EdgeVoiceUiState(selectedVoiceShortName = "en-US-AriaNeural")
        assertEquals("Aria", state.selectedVoiceDisplayName)
        assertEquals("en-US", state.selectedVoiceLocale)
    }

    @Test
    fun ttsOptions_formatsSignedValues() {
        val options = TtsOptions.fromSliders(
            voice = "en-US-AriaNeural",
            ratePercent = 15,
            pitchHz = -5,
            volumePercent = 0
        )
        assertEquals("+15%", options.rate)
        assertEquals("-5Hz", options.pitch)
        assertEquals("+0%", options.volume)
    }
}
