package com.example.data

import android.content.Context
import com.edgetts.EdgeTts
import com.edgetts.EdgeTtsPlayer
import com.edgetts.Voice
import com.edgetts.VoicesManager

data class ScriptSample(
    val id: String,
    val label: String,
    val recommendedVoice: String,
    val text: String
)

data class ProsodyPreset(
    val id: String,
    val label: String,
    val ratePercent: Int,
    val pitchHz: Int,
    val volumePercent: Int
)

data class LanguageFilterOption(
    val code: String?,
    val label: String
)

class EdgeVoiceRepository(
    private val edgeTts: EdgeTts = EdgeTts.default
) {
    fun createPlayer(context: Context): EdgeTtsPlayer = edgeTts.createPlayer(context)

    suspend fun loadVoices(forceRefresh: Boolean = false): List<Voice> =
        edgeTts.listVoices(forceRefresh = forceRefresh)
            .sortedWith(compareBy<Voice> { it.locale }.thenBy { it.displayName })

    fun filterVoices(
        voices: List<Voice>,
        language: String? = null,
        gender: String? = null,
        query: String? = null
    ): List<Voice> = VoicesManager.filter(
        voices = voices,
        language = language,
        gender = gender,
        query = query
    )

    fun previewPhraseFor(voice: Voice): String = when (voice.languageCode) {
        "hi" -> "नमस्ते, मैं ${voice.displayName} हूँ। यह Edge Voice का ऑडियो प्रीव्यू है।"
        "es" -> "Hola, soy ${voice.displayName}. Esta es una muestra de voz en Edge Voice."
        "fr" -> "Bonjour, je suis ${voice.displayName}. Voici un aperçu vocal dans Edge Voice."
        "de" -> "Hallo, ich bin ${voice.displayName}. Dies ist eine Sprachvorschau in Edge Voice."
        "ja" -> "こんにちは、${voice.displayName}です。Edge Voiceの音声プレビューです。"
        "ko" -> "안녕하세요, ${voice.displayName}입니다. Edge Voice 음성 미리듣기입니다."
        "zh" -> "你好，我是${voice.displayName}，这是 Edge Voice 的语音试听。"
        "ar" -> "مرحباً، أنا ${voice.displayName}. هذه معاينة صوتية في Edge Voice."
        "pt" -> "Olá, eu sou ${voice.displayName}. Esta é uma prévia de voz no Edge Voice."
        "it" -> "Ciao, sono ${voice.displayName}. Questa è un'anteprima vocale su Edge Voice."
        else -> "Hello, I'm ${voice.displayName}. Here is a quick voice preview in Edge Voice."
    }

    companion object {
        val sampleScripts = listOf(
            ScriptSample(
                id = "intro",
                label = "Intro",
                recommendedVoice = "en-US-AriaNeural",
                text = "Type or paste any text here to play it aloud, follow along word by word, or export the audio with timed captions."
            ),
            ScriptSample(
                id = "hindi",
                label = "Hindi",
                recommendedVoice = "hi-IN-SwaraNeural",
                text = "नमस्ते! किसी भी हिंदी या अंग्रेज़ी टेक्स्ट को यहाँ लिखें, स्पीड और पिच सेट करें, और तुरंत ऑडियो सुनें या सेव करें।"
            ),
            ScriptSample(
                id = "podcast",
                label = "Podcast",
                recommendedVoice = "en-US-AndrewMultilingualNeural",
                text = "Welcome back to episode twelve. Today we are looking at how word-level timestamps make reviewing scripts and generating subtitles much faster."
            ),
            ScriptSample(
                id = "story",
                label = "Narrative",
                recommendedVoice = "en-GB-SoniaNeural",
                text = "Rain tapped steadily against the window as the last train pulled away from the platform, leaving the street quiet under the amber lamps."
            )
        )

        val prosodyPresets = listOf(
            ProsodyPreset("natural", "Natural", 0, 0, 0),
            ProsodyPreset("brisk", "Brisk +15%", 15, 0, 0),
            ProsodyPreset("calm", "Calm -12%", -12, -2, 0),
            ProsodyPreset("broadcast", "Deep -6Hz", 4, -6, 10),
            ProsodyPreset("bright", "Bright +6Hz", 8, 6, 5)
        )

        val languageFilters = listOf(
            LanguageFilterOption(null, "All"),
            LanguageFilterOption("en", "English"),
            LanguageFilterOption("hi", "Hindi"),
            LanguageFilterOption("es", "Spanish"),
            LanguageFilterOption("fr", "French"),
            LanguageFilterOption("de", "German"),
            LanguageFilterOption("ja", "Japanese"),
            LanguageFilterOption("ko", "Korean"),
            LanguageFilterOption("zh", "Chinese"),
            LanguageFilterOption("ar", "Arabic"),
            LanguageFilterOption("pt", "Portuguese"),
            LanguageFilterOption("it", "Italian")
        )
    }
}
