package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.core.app.ActivityCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.DiscStyle
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.TrackTechnicalInfo
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.AudioPermissionExplanationScreen
import com.example.ui.components.DrawerAction
import com.example.ui.components.DrivingModeOverlay
import com.example.ui.components.DynamicBackground
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.EqualizerAndBoosterSheet
import com.example.ui.components.FloatingMiniPlayer
import com.example.ui.components.InfoDialog
import com.example.ui.components.JoshDrawerContent
import com.example.ui.components.JoshSplashOverlay
import com.example.ui.components.NowPlayingScreen
import com.example.ui.components.QueueBottomSheet
import com.example.ui.components.SleepTimerDialog
import com.example.ui.components.SongOptionsSheet
import com.example.ui.components.ThemeStudioSheet
import com.example.ui.components.WidgetPreviewDialog
import com.example.ui.components.formatDuration
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicLibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StreamingScreen
import com.example.ui.theme.JoshMusicTheme
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.JoshMusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object NavRoutes {
    const val HOME = "home"
    const val MUSIC = "music"
    const val STREAMING = "streaming"
    const val PROFILE = "profile"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JoshMusicRoot()
        }
    }
}

@Composable
fun JoshMusicRoot(
    viewModel: JoshMusicViewModel = viewModel(factory = JoshMusicViewModel.Factory),
) {
    val context = LocalContext.current
    val themePrefs by viewModel.themePreferences.collectAsStateWithLifecycle()
    val savedThemes by viewModel.savedThemes.collectAsStateWithLifecycle()
    val audioPrefs by viewModel.audioToolPreferences.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val libraryTracks by viewModel.libraryTracks.collectAsStateWithLifecycle()
    val allRawTracks by viewModel.allRawTracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val recentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
    val savedVideos by viewModel.savedVideos.collectAsStateWithLifecycle()
    val searchQuery by viewModel.librarySearchQuery.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    val streamQuery by viewModel.streamSearchQuery.collectAsStateWithLifecycle()
    val selectedGenre by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedSource by viewModel.selectedCatalogSource.collectAsStateWithLifecycle()
    val jamendoClientId by viewModel.jamendoClientId.collectAsStateWithLifecycle()
    val homeModulesOrder by viewModel.homeModulesOrder.collectAsStateWithLifecycle()
    val hiddenTracksCount by viewModel.hiddenTracksCount.collectAsStateWithLifecycle()
    val streamingTracks by viewModel.streamingTracks.collectAsStateWithLifecycle()
    val streamingLoading by viewModel.streamingLoading.collectAsStateWithLifecycle()
    val streamingError by viewModel.streamingError.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    DisposableEffect(themePrefs.keepScreenOn, context) {
        val activity = context as? Activity
        if (themePrefs.keepScreenOn) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var showSplash by remember { mutableStateOf(true) }
    var showPermissionExplanation by remember { mutableStateOf(false) }
    var permissionPermanentlyDenied by remember { mutableStateOf(false) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            showPermissionExplanation = false
            permissionPermanentlyDenied = false
            viewModel.refreshDeviceAudio()
        } else {
            val activity = context as? Activity
            val canShowRationale = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPermission)
            permissionPermanentlyDenied = !canShowRationale
            showPermissionExplanation = true
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    val settingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        val nowGranted = ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        hasAudioPermission = nowGranted
        if (nowGranted) {
            showPermissionExplanation = false
            permissionPermanentlyDenied = false
            viewModel.refreshDeviceAudio()
        }
    }

    LaunchedEffect(Unit) {
        delay(950L)
        showSplash = false
        if (!hasAudioPermission) {
            audioPermissionLauncher.launch(audioPermission)
        } else {
            viewModel.refreshDeviceAudio()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val importAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        viewModel.importAudioFiles(uris)
    }

    // Overlays, sheets, and dialogs state
    var showNowPlaying by remember { mutableStateOf(false) }
    var showThemeStudio by remember { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }
    var showSleepTimer by remember { mutableStateOf(false) }
    var showDrivingMode by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showWidgetPreview by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showFaqDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var playlistTargetTrack by remember { mutableStateOf<Track?>(null) }
    var detailsTargetTrack by remember { mutableStateOf<Track?>(null) }
    var songOptionsTargetTrack by remember { mutableStateOf<Track?>(null) }
    var songOptionsTechInfo by remember { mutableStateOf(TrackTechnicalInfo()) }
    var pendingDeleteTrack by remember { mutableStateOf<Track?>(null) }
    var pendingRingtoneTrack by remember { mutableStateOf<Track?>(null) }

    LaunchedEffect(songOptionsTargetTrack?.id) {
        val target = songOptionsTargetTrack
        if (target != null) {
            songOptionsTechInfo = TrackTechnicalInfo(
                durationMs = target.durationMs,
                genre = target.genre,
                locationLabel = target.folderName,
            )
            songOptionsTechInfo = viewModel.readTrackTechnicalInfo(target)
        }
    }

    val deleteRequestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val track = pendingDeleteTrack
        pendingDeleteTrack = null
        if (result.resultCode == Activity.RESULT_OK && track != null) {
            viewModel.onMediaStoreDeleteConfirmed(track)
        }
    }

    val writeSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        val track = pendingRingtoneTrack
        pendingRingtoneTrack = null
        if (track != null && Settings.System.canWrite(context)) {
            viewModel.setTrackAsRingtone(track)
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val tabs = listOf(
        BottomTab(NavRoutes.HOME, "Inicio", Icons.Rounded.Home, Icons.Outlined.Home),
        BottomTab(NavRoutes.MUSIC, "Música", Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic),
        BottomTab(NavRoutes.STREAMING, "Streaming", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
        BottomTab(NavRoutes.PROFILE, "Mío", Icons.Rounded.Person, Icons.Outlined.Person),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.MUSIC

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val shareApp: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Escuchando música sin anuncios en Reproductor de Música Josh. " +
                    "Pistas reproducidas: ${stats.totalPlays} • Minutos: ${stats.listeningMinutes}",
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir Música Josh"))
    }

    JoshMusicTheme(themePrefs = themePrefs) {
        val joshColors = LocalJoshColors.current
        Box(modifier = Modifier.fillMaxSize()) {
            DynamicBackground(
                themePrefs = themePrefs,
                currentArtworkUri = playerState.currentTrack?.artworkUri,
            )

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    JoshDrawerContent(
                        onSelectAction = { action ->
                            scope.launch { drawerState.close() }
                            when (action) {
                                DrawerAction.THEMES -> showThemeStudio = true
                                DrawerAction.WIDGET -> showWidgetPreview = true
                                DrawerAction.EQUALIZER -> showEqualizer = true
                                DrawerAction.VOLUME_BOOSTER -> showEqualizer = true
                                DrawerAction.SLEEP_TIMER -> showSleepTimer = true
                                DrawerAction.DRIVING_MODE -> showDrivingMode = true
                                DrawerAction.FAQ -> showFaqDialog = true
                                DrawerAction.FEEDBACK -> {
                                    val emailIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Comentarios - Reproductor de Música Josh")
                                    }
                                    context.startActivity(Intent.createChooser(emailIntent, "Enviar comentarios"))
                                }
                                DrawerAction.SETTINGS -> showSettingsDialog = true
                            }
                        },
                    )
                },
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AnimatedVisibility(
                                visible = playerState.currentTrack != null,
                                enter = slideInVertically(initialOffsetY = { it }),
                                exit = slideOutVertically(targetOffsetY = { it }),
                            ) {
                                playerState.currentTrack?.let { currentTrack ->
                                    FloatingMiniPlayer(
                                        track = currentTrack,
                                        isPlaying = playerState.isPlaying,
                                        positionMs = playerState.positionMs,
                                        durationMs = playerState.durationMs,
                                        onOpenNowPlaying = { showNowPlaying = true },
                                        onTogglePlayPause = { viewModel.togglePlayPause() },
                                        onOpenQueue = { showQueueSheet = true },
                                    )
                                }
                            }

                            NavigationBar(
                                containerColor = joshColors.barColor.copy(alpha = 0.96f),
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = joshColors.primaryAccent,
                                            selectedTextColor = joshColors.primaryAccent,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary,
                                            indicatorColor = joshColors.primaryAccent.copy(alpha = 0.18f),
                                        ),
                                        modifier = Modifier.testTag("bottom_tab_${tab.route}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = NavRoutes.MUSIC,
                        ) {
                            composable(NavRoutes.HOME) {
                                HomeScreen(
                                    userProfile = userProfile,
                                    libraryTracks = libraryTracks,
                                    recentTracks = recentTracks,
                                    recommendedTracks = streamingTracks,
                                    playlists = playlists,
                                    audioPrefs = audioPrefs,
                                    homeModulesOrder = homeModulesOrder,
                                    onMoveHomeModule = { idx, delta -> viewModel.moveHomeModule(idx, delta) },
                                    onToggleEq = { viewModel.setEqEnabled(it) },
                                    onSelectEqPreset = { viewModel.setEqPreset(it) },
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onOpenThemes = { showThemeStudio = true },
                                    onOpenEqualizer = { showEqualizer = true },
                                    onOpenDrivingMode = { showDrivingMode = true },
                                    onOpenWidgets = { showWidgetPreview = true },
                                    onImportFiles = { importAudioLauncher.launch(arrayOf("audio/*")) },
                                    onPlayTracks = { list, idx, shuf ->
                                        viewModel.playTracks(list, idx, shuf)
                                    },
                                    onPlayTrack = { viewModel.playTrack(it) },
                                    onDownloadTrack = { viewModel.downloadTrack(it) },
                                    onGoToStreaming = { navigateTab(NavRoutes.STREAMING) },
                                )
                            }

                            composable(NavRoutes.MUSIC) {
                                MusicLibraryScreen(
                                    tracks = libraryTracks,
                                    allRawTracks = allRawTracks,
                                    favoriteIds = favoriteIds,
                                    playlists = playlists,
                                    currentTrackId = playerState.currentTrack?.id,
                                    isPlaying = playerState.isPlaying,
                                    searchQuery = searchQuery,
                                    sortOrder = sortOrder,
                                    hasAudioPermission = hasAudioPermission,
                                    onSearchChange = { viewModel.setLibrarySearch(it) },
                                    onSortChange = { viewModel.setSortOrder(it) },
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onOpenVipThemes = { showThemeStudio = true },
                                    onRequestAudioScan = {
                                        if (hasAudioPermission) {
                                            viewModel.refreshDeviceAudio()
                                        } else {
                                            audioPermissionLauncher.launch(audioPermission)
                                        }
                                    },
                                    onImportAudioFiles = { importAudioLauncher.launch(arrayOf("audio/*")) },
                                    onPlayTracks = { list, idx, shuf ->
                                        viewModel.playTracks(list, idx, shuf)
                                    },
                                    onPlayNext = { viewModel.addNextInQueue(it) },
                                    onToggleFavorite = { id, fav -> viewModel.toggleFavorite(id, fav) },
                                    onAddToPlaylistRequest = { playlistTargetTrack = it },
                                    onCreatePlaylist = { viewModel.createPlaylist(it) },
                                    onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                    onRemoveFromPlaylist = { plId, tId -> viewModel.removeTrackFromPlaylist(plId, tId) },
                                    onDeleteSavedTrack = { viewModel.removeSavedTrack(it) },
                                    onShowTrackDetails = { songOptionsTargetTrack = it },
                                    onGoToStreaming = { navigateTab(NavRoutes.STREAMING) },
                                )
                            }

                            composable(NavRoutes.STREAMING) {
                                val downloadedIds = remember(allRawTracks) {
                                    allRawTracks.map { it.id }.toSet()
                                }
                                StreamingScreen(
                                    searchQuery = streamQuery,
                                    selectedGenre = selectedGenre,
                                    selectedSource = selectedSource,
                                    jamendoClientId = jamendoClientId,
                                    tracks = streamingTracks,
                                    savedVideos = savedVideos,
                                    downloadedIds = downloadedIds,
                                    downloadProgress = downloadProgress,
                                    isLoading = streamingLoading,
                                    errorMessage = streamingError,
                                    currentTrackId = playerState.currentTrack?.id,
                                    onQueryChange = { viewModel.setStreamQuery(it) },
                                    onSearchSubmit = { viewModel.searchStreams() },
                                    onSelectGenre = { viewModel.loadTrendingStreams(it) },
                                    onSelectSource = { viewModel.selectCatalogSource(it) },
                                    onSaveJamendoClientId = { viewModel.setJamendoClientId(it) },
                                    onPlayTracks = { list, idx ->
                                        viewModel.playTracks(list, idx, false)
                                    },
                                    onDownloadTrack = { viewModel.downloadTrack(it) },
                                    onImportLocalVideo = { uri, cb -> viewModel.importLocalVideo(uri, cb) },
                                    onSaveVideoPosition = { u, pos, dur -> viewModel.saveVideoPosition(u, pos, dur) },
                                    onDeleteLocalVideo = { viewModel.deleteLocalVideo(it) },
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                )
                            }

                            composable(NavRoutes.PROFILE) {
                                ProfileScreen(
                                    userProfile = userProfile,
                                    stats = stats,
                                    sleepTimerRemainingSec = playerState.sleepTimerRemainingSec,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onEditProfile = { showEditProfile = true },
                                    onShareApp = shareApp,
                                    onOpenThemes = { showThemeStudio = true },
                                    onOpenWidgetPreview = { showWidgetPreview = true },
                                    onOpenEqualizer = { showEqualizer = true },
                                    onOpenVolumeBooster = { showEqualizer = true },
                                    onOpenSleepTimer = { showSleepTimer = true },
                                )
                            }
                        }
                    }
                }
            }

            // Full-Screen Now Playing
            AnimatedVisibility(
                visible = showNowPlaying && playerState.currentTrack != null,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                NowPlayingScreen(
                    playerState = playerState,
                    themePrefs = themePrefs,
                    onDismiss = { showNowPlaying = false },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onNext = { viewModel.skipNext() },
                    onPrevious = { viewModel.skipPrevious() },
                    onSeek = { viewModel.seekTo(it) },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onCycleRepeat = { viewModel.cycleRepeatMode() },
                    onCycleDiscStyle = {
                        val entries = DiscStyle.entries
                        val next = entries[(entries.indexOf(themePrefs.discStyle) + 1) % entries.size]
                        viewModel.setDiscStyle(next)
                    },
                    onOpenEqualizer = { showEqualizer = true },
                    onOpenSleepTimer = { showSleepTimer = true },
                    onOpenDrivingMode = {
                        showNowPlaying = false
                        showDrivingMode = true
                    },
                    onOpenQueue = { showQueueSheet = true },
                    onOpenThemes = { showThemeStudio = true },
                    onOpenSongOptions = {
                        songOptionsTargetTrack = playerState.currentTrack
                    },
                    onDownloadTrack = {
                        playerState.currentTrack?.let { viewModel.downloadTrack(it) }
                    },
                )
            }

            // Full-Screen Driving Mode
            AnimatedVisibility(
                visible = showDrivingMode,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                DrivingModeOverlay(
                    playerState = playerState,
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onNext = { viewModel.skipNext() },
                    onPrevious = { viewModel.skipPrevious() },
                    onExit = { showDrivingMode = false },
                )
            }

            // Sheets & Dialogs
            if (showThemeStudio) {
                ThemeStudioSheet(
                    themePrefs = themePrefs,
                    savedThemes = savedThemes,
                    onSelectAccent = { viewModel.setThemeAccent(it) },
                    onApplyCustomTheme = { viewModel.applyCustomTheme(it) },
                    onSaveNamedTheme = { name, spec -> viewModel.saveNamedCustomTheme(name, spec) },
                    onDeleteSavedTheme = { viewModel.deleteSavedTheme(it) },
                    onRestoreDefault = { viewModel.restoreDefaultTheme() },
                    onSelectBackground = { viewModel.setBackgroundStyle(it) },
                    onPickCustomBackground = { viewModel.setCustomBackgroundUri(it) },
                    onChangeBackgroundBlur = { viewModel.setBackgroundBlurDp(it) },
                    onChangeBackgroundDim = { viewModel.setBackgroundDimAlpha(it) },
                    onSelectDiscStyle = { viewModel.setDiscStyle(it) },
                    onSelectLgbtFlag = { viewModel.setLgbtFlag(it) },
                    onDismiss = { showThemeStudio = false },
                )
            }

            songOptionsTargetTrack?.let { targetTrack ->
                val isFav = targetTrack.id in favoriteIds
                SongOptionsSheet(
                    track = targetTrack,
                    isFavorite = isFav,
                    keepScreenOn = themePrefs.keepScreenOn,
                    techInfo = songOptionsTechInfo,
                    onDismiss = { songOptionsTargetTrack = null },
                    onToggleFavorite = { viewModel.toggleFavorite(targetTrack.id, isFav) },
                    onChangeCoverSaved = { croppedUri ->
                        viewModel.updateTrackCover(targetTrack, croppedUri) { updated ->
                            songOptionsTargetTrack = updated
                        }
                    },
                    onRenameTrack = { newName ->
                        viewModel.renameTrack(targetTrack, newName) { updated ->
                            songOptionsTargetTrack = updated
                        }
                    },
                    onEditTags = { title, artist, album, genre ->
                        viewModel.updateTrackTags(targetTrack, title, artist, album, genre) { updated ->
                            songOptionsTargetTrack = updated
                        }
                    },
                    onPlayNext = { viewModel.addNextInQueue(targetTrack) },
                    onAddToPlaylist = {
                        songOptionsTargetTrack = null
                        playlistTargetTrack = targetTrack
                    },
                    onToggleKeepScreenOn = { viewModel.setKeepScreenOn(it) },
                    onSetAsRingtone = {
                        if (Settings.System.canWrite(context)) {
                            viewModel.setTrackAsRingtone(targetTrack)
                        } else {
                            pendingRingtoneTrack = targetTrack
                            val permIntent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            writeSettingsLauncher.launch(permIntent)
                        }
                    },
                    onShareTrack = {
                        val shareUri = viewModel.prepareShareUri(targetTrack)
                        if (shareUri != null) {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "audio/*"
                                putExtra(Intent.EXTRA_STREAM, shareUri)
                                putExtra(Intent.EXTRA_SUBJECT, "${targetTrack.title} - ${targetTrack.artist}")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Compartir canción"))
                        } else {
                            val textShare = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Escucha \"${targetTrack.title}\" de ${targetTrack.artist} (${targetTrack.sourceLabel}): ${targetTrack.uriString}",
                                )
                            }
                            context.startActivity(Intent.createChooser(textShare, "Compartir canción"))
                        }
                    },
                    onSearchOnYouTube = {
                        val q = Uri.encode("${targetTrack.title} ${targetTrack.artist}")
                        val ytIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.youtube.com/results?search_query=$q"),
                        )
                        context.startActivity(ytIntent)
                    },
                    onHideTrack = {
                        viewModel.hideTrack(targetTrack)
                        songOptionsTargetTrack = null
                    },
                    onDeleteFromDevice = {
                        if (targetTrack.source == TrackSource.ONLINE_STREAM) {
                            viewModel.removeTrackFromQueueOnly(targetTrack)
                        } else if (
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                            targetTrack.uriString.startsWith("content://media/")
                        ) {
                            pendingDeleteTrack = targetTrack
                            val pendingIntent = MediaStore.createDeleteRequest(
                                context.contentResolver,
                                listOf(Uri.parse(targetTrack.uriString)),
                            )
                            deleteRequestLauncher.launch(
                                IntentSenderRequest.Builder(pendingIntent.intentSender).build(),
                            )
                        } else {
                            viewModel.deletePhysicalTrack(targetTrack)
                        }
                        songOptionsTargetTrack = null
                    },
                )
            }

            if (showEqualizer) {
                EqualizerAndBoosterSheet(
                    prefs = audioPrefs,
                    onToggleEq = { viewModel.setEqEnabled(it) },
                    onSelectPreset = { viewModel.setEqPreset(it) },
                    onUpdateBand = { idx, lvl -> viewModel.updateEqBand(idx, lvl) },
                    onUpdateVolumeBoost = { viewModel.setVolumeBoostMb(it) },
                    onDismiss = { showEqualizer = false },
                )
            }

            if (showSleepTimer) {
                SleepTimerDialog(
                    remainingSec = playerState.sleepTimerRemainingSec,
                    stopAfterTrack = playerState.stopAfterCurrentTrack,
                    onSelectMinutes = { viewModel.setSleepTimerMinutes(it) },
                    onSelectStopAfterTrack = { viewModel.setStopAfterCurrentTrack(true) },
                    onDismiss = { showSleepTimer = false },
                )
            }

            if (showQueueSheet) {
                QueueBottomSheet(
                    queue = playerState.queue,
                    currentIndex = playerState.currentIndex,
                    onSelectIndex = { viewModel.skipToQueueIndex(it) },
                    onRemoveIndex = { viewModel.removeFromQueue(it) },
                    onDismiss = { showQueueSheet = false },
                )
            }

            if (showWidgetPreview) {
                WidgetPreviewDialog(
                    currentTrack = playerState.currentTrack,
                    isPlaying = playerState.isPlaying,
                    onTogglePlay = { viewModel.togglePlayPause() },
                    onDismiss = { showWidgetPreview = false },
                )
            }

            if (showEditProfile) {
                EditProfileDialog(
                    profile = userProfile,
                    onSave = { n, s, a -> viewModel.updateProfile(n, s, a) },
                    onDismiss = { showEditProfile = false },
                )
            }

            playlistTargetTrack?.let { target ->
                AddToPlaylistDialog(
                    track = target,
                    playlists = playlists,
                    onSelectPlaylist = { plId -> viewModel.addTrackToPlaylist(plId, target.id) },
                    onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                    onDismiss = { playlistTargetTrack = null },
                )
            }

            detailsTargetTrack?.let { t ->
                InfoDialog(
                    title = t.title,
                    body = "Artista: ${t.artist}\nÁlbum: ${t.album}\nCarpeta: ${t.folderName}\n" +
                        "Duración: ${formatDuration(t.durationMs)}\nOrigen: ${t.source.name}",
                    onDismiss = { detailsTargetTrack = null },
                )
            }

            if (showFaqDialog) {
                InfoDialog(
                    title = "Preguntas y Respuestas",
                    body = "• ¿Todas las funciones VIP son gratis?\nSí, todos los temas MLM Pride, fondos dinámicos y modos de disco están desbloqueados sin anuncios.\n\n" +
                        "• ¿Cómo escucho música sin conexión?\nEscanea los MP3 de tu teléfono, importa archivos locales o descarga pistas directamente desde la pestaña Streaming.",
                    onDismiss = { showFaqDialog = false },
                )
            }

            if (showSettingsDialog) {
                AlertDialog(
                    onDismissRequest = { showSettingsDialog = false },
                    containerColor = ObsidianSurface,
                    title = { Text("Ajustes y Personalización", color = joshColors.textColor) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Motor de Audio: Media3 ExoPlayer + MediaSessionService\n" +
                                    "Reproducción en segundo plano: Activa · Cero anuncios\n" +
                                    "Ecualizador Hardware: ${if (audioPrefs.eqEnabled) "Activo (${audioPrefs.eqPreset.label})" else "Apagado"}\n" +
                                    "Tema Activo: ${themePrefs.accent.label}\n" +
                                    "Fondo: ${themePrefs.backgroundStyle.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = joshColors.textMuted,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    showSettingsDialog = false
                                    showThemeStudio = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Personalizar Fondo y Tema", color = ObsidianBg)
                            }
                            if (hiddenTracksCount > 0) {
                                OutlinedButton(
                                    onClick = { viewModel.unhideAllTracks() },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Restaurar canciones ocultas ($hiddenTracksCount)")
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showSettingsDialog = false }) { Text("Cerrar") }
                    },
                )
            }

            if (showPermissionExplanation && !hasAudioPermission) {
                AudioPermissionExplanationScreen(
                    permanentlyDenied = permissionPermanentlyDenied,
                    onGrantPermission = { audioPermissionLauncher.launch(audioPermission) },
                    onOpenSettings = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        settingsLauncher.launch(intent)
                    },
                    onContinueWithoutPermission = { showPermissionExplanation = false },
                    onImportManual = {
                        showPermissionExplanation = false
                        importAudioLauncher.launch(arrayOf("audio/*"))
                    },
                )
            }

            JoshSplashOverlay(visible = showSplash)
        }
    }
}
