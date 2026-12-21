package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import com.example.audio.HornAndEngineAudio
import com.example.audio.LocalMusicPlayer
import com.example.auth.signOut
import com.example.data.GameRepository
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.AppScreen
import com.example.ui.AppViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DriveScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MultiplayerScreen
import com.example.ui.screens.MusicPlayerSheet
import com.example.ui.screens.RouteSelectorScreen
import com.example.ui.theme.BharatYatraTheme
import com.example.ui.theme.HighwaySaffron
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BharatYatraTheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BharatYatraRoot()
                }
            }
        }
    }
}

@Composable
private fun BharatYatraRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            AuthenticatedApp(
                uid = uid,
                initialDisplayName = currentUser?.displayName
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    uid: String,
    initialDisplayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val audio = remember { HornAndEngineAudio() }
    val musicPlayer = remember { LocalMusicPlayer(context) }
    DisposableEffect(Unit) {
        onDispose {
            audio.release()
            musicPlayer.release()
        }
    }

    val vm: AppViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                AppViewModel(
                    repository = GameRepository(context.applicationContext),
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val screen by vm.currentScreen.collectAsState()
    val profileState by vm.profileState.collectAsState()
    val openConvoysState by vm.openConvoysState.collectAsState()
    val driveConfig by vm.driveConfig.collectAsState()
    val cameraMode by vm.cameraMode.collectAsState()
    val steeringStyle by vm.steeringStyle.collectAsState()
    val activeConvoy by vm.activeConvoy.collectAsState()
    val remotePositions by vm.remotePositions.collectAsState()
    val banner by vm.statusBanner.collectAsState()
    val musicState by musicPlayer.state.collectAsState()

    var showMusicSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(banner) {
        if (banner != null) {
            snackbarHostState.showSnackbar(banner!!)
            vm.clearBanner()
        }
    }

    val profile: UserProfile = when (val s = profileState) {
        is UiState.Success -> s.data
        is UiState.Error -> UserProfile(userId = uid)
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HighwaySaffron)
            }
            return
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(if (screen == AppScreen.DRIVE) androidx.compose.foundation.layout.PaddingValues() else innerPadding)) {
            when (screen) {
                AppScreen.HOME -> {
                    HomeScreen(
                        profile = profile,
                        selectedRouteCode = driveConfig.routeCode,
                        musicTrackTitle = musicState.currentTrack?.title,
                        onPlaySingle = {
                            vm.launchSinglePlayerDrive(
                                driveConfig.routeCode,
                                driveConfig.weatherMode,
                                driveConfig.timeMode
                            )
                        },
                        onOpenRoutes = { vm.navigate(AppScreen.ROUTES) },
                        onOpenGarage = { vm.navigate(AppScreen.GARAGE) },
                        onOpenMultiplayer = { vm.navigate(AppScreen.MULTIPLAYER) },
                        onOpenMusic = { showMusicSheet = true },
                        onSelectDriverAvatar = { vm.setDriverAvatar(it) },
                        onSignOut = {
                            vm.leaveActiveConvoySilently()
                            signOut(credentialManager, scope)
                        }
                    )
                }

                AppScreen.ROUTES -> {
                    RouteSelectorScreen(
                        initialRouteCode = driveConfig.routeCode,
                        initialWeather = driveConfig.weatherMode,
                        initialTime = driveConfig.timeMode,
                        onBack = { vm.navigate(AppScreen.HOME) },
                        onStartRoute = { code, weather, time ->
                            vm.launchSinglePlayerDrive(code, weather, time)
                        }
                    )
                }

                AppScreen.GARAGE -> {
                    GarageScreen(
                        profile = profile,
                        onBack = { vm.navigate(AppScreen.HOME) },
                        onSelectOrUnlockVehicle = { vm.selectOrUnlockVehicle(profile, it) },
                        onToggleLight = { vm.toggleLight(profile, it) },
                        onToggleDecor = { vm.toggleDecor(profile, it) },
                        onSelectHorn = { vm.selectHorn(it) },
                        onPreviewHorn = { audio.playHorn(it) },
                        onUpdateDriverName = { vm.updateDriverName(it) }
                    )
                }

                AppScreen.MULTIPLAYER -> {
                    MultiplayerScreen(
                        convoysState = openConvoysState,
                        selectedRouteCode = driveConfig.routeCode,
                        weatherMode = driveConfig.weatherMode,
                        timeMode = driveConfig.timeMode,
                        onBack = { vm.navigate(AppScreen.HOME) },
                        onCreateConvoy = { code, weather, time ->
                            vm.createAndStartConvoy(profile, code, weather, time)
                        },
                        onJoinConvoy = { room -> vm.joinAndStartConvoy(room) },
                        onJoinByCode = { rooms, code -> vm.joinByRoomCode(rooms, code) }
                    )
                }

                AppScreen.DRIVE -> {
                    DriveScreen(
                        profile = profile,
                        routeCode = driveConfig.routeCode,
                        initialWeather = driveConfig.weatherMode,
                        initialTime = driveConfig.timeMode,
                        cameraMode = cameraMode,
                        steeringStyle = steeringStyle,
                        isMultiplayer = driveConfig.isMultiplayer,
                        convoyCode = activeConvoy?.roomCode,
                        remotePositions = remotePositions,
                        audio = audio,
                        musicPlayer = musicPlayer,
                        onToggleCamera = { vm.toggleCameraMode() },
                        onToggleSteeringStyle = { vm.toggleSteeringStyle() },
                        onOpenMusicSheet = { showMusicSheet = true },
                        onSyncPosition = { dist, lane, speed, honk, lights ->
                            vm.syncMyPosition(profile, dist, lane, speed, honk, lights)
                        },
                        onFinishTrip = { coins, dist, pax ->
                            vm.saveTripRewards(profile, coins, dist, pax)
                            vm.leaveActiveConvoySilently()
                            vm.navigate(AppScreen.HOME)
                        }
                    )
                }
            }

            if (showMusicSheet) {
                MusicPlayerSheet(
                    musicPlayer = musicPlayer,
                    onDismiss = { showMusicSheet = false }
                )
            }
        }
    }
}
