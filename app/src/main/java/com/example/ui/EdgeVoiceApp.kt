package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edgetts.PlaybackState
import com.edgetts.SubtitleFormat
import com.edgetts.Voice
import com.example.R
import com.example.ui.components.StudioHeader
import com.example.ui.components.TransportDock
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.VoicesScreen
import com.example.ui.theme.EdgeVoiceThemeTokens

private data class NavItemSpec(
    val destination: EdgeVoiceDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NavItems = listOf(
    NavItemSpec(
        destination = EdgeVoiceDestination.STUDIO,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Rounded.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        testTag = "nav_studio"
    ),
    NavItemSpec(
        destination = EdgeVoiceDestination.VOICES,
        labelRes = R.string.nav_voices,
        selectedIcon = Icons.Rounded.RecordVoiceOver,
        unselectedIcon = Icons.Outlined.RecordVoiceOver,
        testTag = "nav_voices"
    ),
    NavItemSpec(
        destination = EdgeVoiceDestination.EXPORT,
        labelRes = R.string.nav_export,
        selectedIcon = Icons.Rounded.IosShare,
        unselectedIcon = Icons.Outlined.IosShare,
        testTag = "nav_export"
    )
)

@Composable
fun EdgeVoiceApp(viewModel: EdgeVoiceViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val filteredVoices by viewModel.filteredVoices.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val extended = EdgeVoiceThemeTokens.extended

    val createMp3Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { uri ->
        if (uri != null) viewModel.exportMp3ToUri(uri)
    }

    val createCaptionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) viewModel.exportCaptionsToUri(uri)
    }

    val shareChooserTitle = stringResource(R.string.export_share_chooser)
    val shareErrorMessage = stringResource(R.string.export_share_error)
    val copiedMessage = stringResource(R.string.export_copied_message)

    val onSaveMp3 = {
        val voiceSlug = uiState.studioSnapshot?.voiceDisplayName?.lowercase() ?: "edge_voice"
        createMp3Launcher.launch("edge_voice_${voiceSlug}.mp3")
    }

    val onShareMp3 = {
        val snapshot = uiState.studioSnapshot
        if (snapshot != null) {
            val file = snapshot.audioFile
            if (!file.exists()) {
                snapshot.result.writeMp3(file)
            }
            runCatching {
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "audio/mpeg"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, shareChooserTitle))
            }.onFailure {
                viewModel.showMessage(shareErrorMessage)
            }
        }
    }

    val onCopyCaptions: (String) -> Unit = { captions ->
        clipboard.setText(AnnotatedString(captions))
        viewModel.showMessage(copiedMessage)
    }

    val onSaveCaptions = {
        val ext = if (uiState.subtitleFormat == SubtitleFormat.SRT) "srt" else "vtt"
        val voiceSlug = uiState.studioSnapshot?.voiceDisplayName?.lowercase() ?: "edge_voice"
        createCaptionsLauncher.launch("edge_voice_${voiceSlug}.$ext")
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    BackHandler(enabled = uiState.currentDestination != EdgeVoiceDestination.STUDIO) {
        viewModel.navigateTo(EdgeVoiceDestination.STUDIO)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isCompact = maxWidth < 600.dp

        if (isCompact) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    StudioHeader(
                        playbackState = playbackState,
                        isDarkMode = uiState.isDarkMode,
                        onToggleTheme = viewModel::toggleDarkMode,
                        modifier = Modifier.statusBarsPadding()
                    )
                },
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        if (uiState.currentDestination != EdgeVoiceDestination.VOICES) {
                            TransportDock(
                                playbackState = playbackState,
                                hasStudioExport = uiState.studioSnapshot != null,
                                onPrimaryAction = viewModel::onPrimaryTransportAction,
                                onReplay = viewModel::replay,
                                onStop = viewModel::stop,
                                onSeekTo = viewModel::seekTo,
                                onOpenExport = { viewModel.navigateTo(EdgeVoiceDestination.EXPORT) },
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }

                        HorizontalDivider(thickness = 1.dp, color = extended.hairline)

                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavItems.forEach { item ->
                                val selected = uiState.currentDestination == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = extended.accent,
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                        indicatorColor = extended.accentContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                DestinationHost(
                    uiState = uiState,
                    playbackState = playbackState,
                    filteredVoices = filteredVoices,
                    viewModel = viewModel,
                    onSaveMp3 = onSaveMp3,
                    onShareMp3 = onShareMp3,
                    onCopyCaptions = onCopyCaptions,
                    onSaveCaptions = onSaveCaptions,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavItems.forEach { item ->
                            val selected = uiState.currentDestination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = extended.accent,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = extended.accentContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }

                    VerticalDivider(thickness = 1.dp, color = extended.hairline)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                        ) {
                            StudioHeader(
                                playbackState = playbackState,
                                isDarkMode = uiState.isDarkMode,
                                onToggleTheme = viewModel::toggleDarkMode
                            )

                            DestinationHost(
                                uiState = uiState,
                                playbackState = playbackState,
                                filteredVoices = filteredVoices,
                                viewModel = viewModel,
                                onSaveMp3 = onSaveMp3,
                                onShareMp3 = onShareMp3,
                                onCopyCaptions = onCopyCaptions,
                                onSaveCaptions = onSaveCaptions,
                                modifier = Modifier.weight(1f)
                            )

                            if (uiState.currentDestination != EdgeVoiceDestination.VOICES) {
                                TransportDock(
                                    playbackState = playbackState,
                                    hasStudioExport = uiState.studioSnapshot != null,
                                    onPrimaryAction = viewModel::onPrimaryTransportAction,
                                    onReplay = viewModel::replay,
                                    onStop = viewModel::stop,
                                    onSeekTo = viewModel::seekTo,
                                    onOpenExport = { viewModel.navigateTo(EdgeVoiceDestination.EXPORT) },
                                    modifier = Modifier
                                        .padding(horizontal = 20.dp, vertical = 12.dp)
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationHost(
    uiState: EdgeVoiceUiState,
    playbackState: PlaybackState,
    filteredVoices: List<Voice>,
    viewModel: EdgeVoiceViewModel,
    onSaveMp3: () -> Unit,
    onShareMp3: () -> Unit,
    onCopyCaptions: (String) -> Unit,
    onSaveCaptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = uiState.currentDestination,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        modifier = modifier,
        label = "destination_transition"
    ) { destination ->
        when (destination) {
            EdgeVoiceDestination.STUDIO -> {
                StudioScreen(
                    uiState = uiState,
                    playbackState = playbackState,
                    onScriptChange = viewModel::updateScriptText,
                    onClearScript = viewModel::clearScript,
                    onApplySample = viewModel::applySampleScript,
                    onSetSyncMode = viewModel::setSyncReaderVisible,
                    onSeekToWord = viewModel::seekTo,
                    onOpenVoices = { viewModel.navigateTo(EdgeVoiceDestination.VOICES) },
                    onToggleProsodyExpanded = viewModel::toggleProsodyExpanded,
                    onRateChange = viewModel::updateRate,
                    onPitchChange = viewModel::updatePitch,
                    onVolumeChange = viewModel::updateVolume,
                    onApplyPreset = viewModel::applyProsodyPreset,
                    onResetProsody = viewModel::resetProsody
                )
            }

            EdgeVoiceDestination.VOICES -> {
                VoicesScreen(
                    uiState = uiState,
                    filteredVoices = filteredVoices,
                    playbackState = playbackState,
                    onSearchChange = viewModel::updateVoiceSearch,
                    onSelectLanguage = viewModel::selectLanguageFilter,
                    onSelectGender = viewModel::selectGenderFilter,
                    onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                    onToggleFavoriteVoice = viewModel::toggleFavoriteVoice,
                    onSelectVoice = { viewModel.selectVoice(it, returnToStudio = true) },
                    onPreviewVoice = viewModel::previewVoice,
                    onRefreshVoices = { viewModel.loadVoices(forceRefresh = true) }
                )
            }

            EdgeVoiceDestination.EXPORT -> {
                ExportScreen(
                    uiState = uiState,
                    onGoToStudio = { viewModel.navigateTo(EdgeVoiceDestination.STUDIO) },
                    onSaveMp3 = onSaveMp3,
                    onShareMp3 = onShareMp3,
                    onSelectSubtitleFormat = viewModel::setSubtitleFormat,
                    onSelectWordsPerCue = viewModel::setWordsPerCue,
                    onCopyCaptions = onCopyCaptions,
                    onSaveCaptions = onSaveCaptions
                )
            }
        }
    }
}
