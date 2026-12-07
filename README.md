<p align="center">
  <img src="screenshots/icon.png" alt="Edge Voice" width="84" />
</p>

<h1 align="center">Edge Voice</h1>

<p align="center">
  An open-source Android Text-to-Speech app built with Kotlin, Jetpack Compose, and <a href="https://github.com/i-am-dhruv/edge-tts-kotlin"><code>edge-tts-kotlin</code></a>.
</p>

<p align="center">
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" /></a>
  <a href="https://developer.android.com/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" /></a>
  <a href="https://developer.android.com/about/versions/nougat"><img src="https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84?logo=android&logoColor=white" alt="Min SDK 24" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License" /></a>
</p>

Edge Voice converts text into spoken audio using Microsoft Edge's online TTS service, featuring live word highlighting, prosody controls, 300+ voices with instant preview, and MP3/subtitle export.

## Screenshots

<p align="center">
  <table>
    <tr>
      <td align="center"><b>Studio</b></td>
      <td align="center"><b>Voices</b></td>
      <td align="center"><b>Export</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/studio.png" alt="Studio screen" width="260" /></td>
      <td><img src="screenshots/voices.png" alt="Voices screen" width="260" /></td>
      <td><img src="screenshots/export.png" alt="Export screen" width="260" /></td>
    </tr>
  </table>
</p>

## Features

### Studio
- **Script Editor & Quick Samples**: Write or paste text directly from the clipboard, with live word and character counts plus multilingual sample scripts.
- **Word-by-Word Live Sync**: Switch to Sync view after synthesis to follow spoken words in real time and tap any word to jump playback to that exact timestamp.
- **Prosody Controls**: Adjust speaking rate (`-50%` to `+100%`), pitch (`-30Hz` to `+30Hz`), and volume (`-50%` to `+50%`), or pick from built-in presets (*Natural*, *Brisk*, *Calm*, *Deep*, *Bright*).
- **Playback Dock**: Interactive waveform scrubber with play, pause, resume, replay, and stop controls.

### Voices
- **Full Voice Catalog**: Browse 300+ available Edge TTS voices across dozens of locales.
- **Search & Filters**: Filter by language, gender, saved favorites, or search by voice name, locale, and style tags.
- **Instant Audition**: Preview any voice directly from the list in its native language before selecting it.

### Export
- **Audio Output**: View clip duration, file size, and synthesis latency, then save the synthesized `.mp3` via Android's Storage Access Framework or share it through the system share sheet.
- **Timed Subtitles**: Generate synchronized `.srt` or `.vtt` captions directly from word boundary timestamps, customize words per cue (`4`, `6`, `8`, or `12`), copy to clipboard, or save to disk.

### Design & Persistence
- **Light & Dark Themes**: Toggle between light and dark themes with preferences persisted locally using Jetpack DataStore.
- **Adaptive Layout**: Uses a bottom navigation bar on phones and switches to a navigation rail with constrained content width on tablets and foldables.

## Tech Stack

- **UI**: Jetpack Compose, Material 3, edge-to-edge system bars
- **Architecture**: MVVM with unidirectional `StateFlow` UI state
- **TTS Engine**: [`com.github.i-am-dhruv:edge-tts-kotlin`](https://jitpack.io/#i-am-dhruv/edge-tts-kotlin)
- **Async**: Kotlin Coroutines & Flow
- **Storage**: Jetpack DataStore Preferences (voice selection, prosody settings, favorites, theme)
- **Sharing & Files**: `FileProvider` and Storage Access Framework (`ActivityResultContracts.CreateDocument`)

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Entry point, edge-to-edge & theme host
├── data/
│   ├── EdgeVoicePreferences.kt      # DataStore persistence for user settings
│   └── EdgeVoiceRepository.kt       # Voice catalog, filtering, samples & presets
└── ui/
    ├── EdgeVoiceApp.kt              # Adaptive scaffold, navigation & export launchers
    ├── EdgeVoiceUiState.kt          # Immutable UI state & destinations
    ├── EdgeVoiceViewModel.kt        # Playback, voice catalog, prosody & export state
    ├── components/
    │   ├── StudioComponents.kt      # Cards, brand mark, header & status pill
    │   └── TransportDock.kt         # Waveform visualizer & playback controls
    ├── screens/
    │   ├── StudioScreen.kt          # Voice selector, script editor & live sync reader
    │   ├── ProsodyInspector.kt      # Collapsible rate/pitch/volume controls & presets
    │   ├── VoicesScreen.kt          # Searchable, filterable voice catalog
    │   ├── VoiceRowCard.kt          # Voice list row with bookmark & preview action
    │   └── ExportScreen.kt          # MP3 export & SRT/WebVTT caption preview/export
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Getting Started

### Prerequisites
- Android Studio (latest stable)
- JDK 11 or newer
- Android SDK 36 (Compile SDK 36, Min SDK 24)

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/i-am-dhruv/edge-voice.git
   cd edge-voice
   ```
2. Open the project in Android Studio, or build a debug APK from the command line:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

## Permissions

- `android.permission.INTERNET` — Required to fetch the Edge TTS voice list and synthesize speech.

No runtime storage permissions are needed; saving `.mp3`, `.srt`, and `.vtt` files uses Android's system document picker.

## Contributing

Contributions, bug reports, and pull requests are welcome. Please open an issue first if you plan to make a larger change, and ensure unit tests and `./gradlew :app:assembleDebug` pass before submitting a PR.

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
