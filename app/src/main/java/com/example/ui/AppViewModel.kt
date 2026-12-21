package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.model.CameraMode
import com.example.model.ConvoyPosition
import com.example.model.ConvoyRoom
import com.example.model.GameCatalog
import com.example.model.HornType
import com.example.model.SteeringStyle
import com.example.model.TimeMode
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WeatherMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME, ROUTES, GARAGE, MULTIPLAYER, DRIVE
}

data class DriveSessionConfig(
    val routeCode: String = "HP",
    val weatherMode: WeatherMode = WeatherMode.AUTO,
    val timeMode: TimeMode = TimeMode.AUTO,
    val isMultiplayer: Boolean = false
)

class AppViewModel(
    private val repository: GameRepository,
    initialDisplayName: String?
) : ViewModel() {

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _driveConfig = MutableStateFlow(DriveSessionConfig())
    val driveConfig: StateFlow<DriveSessionConfig> = _driveConfig.asStateFlow()

    private val _steeringStyle = MutableStateFlow(SteeringStyle.WHEEL)
    val steeringStyle: StateFlow<SteeringStyle> = _steeringStyle.asStateFlow()

    private val _cameraMode = MutableStateFlow(CameraMode.CHASE)
    val cameraMode: StateFlow<CameraMode> = _cameraMode.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _activeConvoy = MutableStateFlow<ConvoyRoom?>(null)
    val activeConvoy: StateFlow<ConvoyRoom?> = _activeConvoy.asStateFlow()

    private val _remotePositions = MutableStateFlow<List<ConvoyPosition>>(emptyList())
    val remotePositions: StateFlow<List<ConvoyPosition>> = _remotePositions.asStateFlow()

    private var positionsJob: Job? = null

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            UiState.Success(profile ?: UserProfile(userId = repository.currentUserIdOrNull().orEmpty()))
        }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "Could not load driver profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val openConvoysState: StateFlow<UiState<List<ConvoyRoom>>> = repository.observeOpenConvoys()
        .map<List<ConvoyRoom>, UiState<List<ConvoyRoom>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "Could not load open convoys"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(initialDisplayName)
        }
    }

    fun navigate(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun setDriveConfig(routeCode: String, weatherMode: WeatherMode, timeMode: TimeMode) {
        _driveConfig.value = _driveConfig.value.copy(
            routeCode = routeCode,
            weatherMode = weatherMode,
            timeMode = timeMode
        )
    }

    fun launchSinglePlayerDrive(routeCode: String, weatherMode: WeatherMode, timeMode: TimeMode) {
        leaveActiveConvoySilently()
        _driveConfig.value = DriveSessionConfig(routeCode, weatherMode, timeMode, isMultiplayer = false)
        _currentScreen.value = AppScreen.DRIVE
    }

    fun toggleSteeringStyle() {
        _steeringStyle.update {
            if (it == SteeringStyle.WHEEL) SteeringStyle.BUTTONS else SteeringStyle.WHEEL
        }
    }

    fun toggleCameraMode() {
        _cameraMode.update {
            if (it == CameraMode.CHASE) CameraMode.COCKPIT else CameraMode.CHASE
        }
    }

    fun setDriverAvatar(avatar: String) {
        val safe = if (avatar == "girl") "girl" else "boy"
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("driverAvatar" to safe))
                .onFailure { _statusBanner.value = "Could not save driver selection" }
        }
    }

    fun updateDriverName(name: String) {
        val cleaned = name.trim().take(50)
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("displayName" to cleaned))
                .onSuccess { _statusBanner.value = "Driver name updated to $cleaned" }
                .onFailure { _statusBanner.value = "Could not save driver name" }
        }
    }

    fun selectOrUnlockVehicle(profile: UserProfile, vehicleId: String) {
        val spec = GameCatalog.vehicleById(vehicleId)
        if (vehicleId in profile.unlockedVehicleIds) {
            viewModelScope.launch {
                repository.updateProfileFields(mapOf("selectedVehicleId" to vehicleId))
                    .onSuccess { _statusBanner.value = "${spec.name} ready to drive" }
                    .onFailure { _statusBanner.value = "Could not select vehicle" }
            }
        } else {
            if (profile.coins < spec.priceCoins) {
                _statusBanner.value = "Need ₹${spec.priceCoins} coins to unlock ${spec.name}"
                return
            }
            val updatedUnlocked = (profile.unlockedVehicleIds + vehicleId).distinct().take(12)
            viewModelScope.launch {
                repository.updateProfileFields(
                    mapOf(
                        "coins" to (profile.coins - spec.priceCoins).coerceAtLeast(0L),
                        "unlockedVehicleIds" to updatedUnlocked,
                        "selectedVehicleId" to vehicleId
                    )
                ).onSuccess {
                    _statusBanner.value = "Unlocked ${spec.name}!"
                }.onFailure {
                    _statusBanner.value = "Unlock failed. Try again."
                }
            }
        }
    }

    fun selectHorn(hornType: HornType) {
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("selectedHorn" to hornType.name))
        }
    }

    fun toggleLight(profile: UserProfile, lightId: String) {
        val current = profile.lightsEnabled.toMutableSet()
        if (!current.add(lightId)) current.remove(lightId)
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("lightsEnabled" to current.toList().take(10)))
        }
    }

    fun toggleDecor(profile: UserProfile, decorId: String) {
        val current = profile.decorEnabled.toMutableSet()
        if (!current.add(decorId)) current.remove(decorId)
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("decorEnabled" to current.toList().take(10)))
        }
    }

    fun saveTripRewards(profile: UserProfile, coinsEarned: Int, distanceMeters: Float, passengersServed: Int) {
        val km = (distanceMeters / 1000f).toLong().coerceAtLeast(0L)
        if (coinsEarned <= 0 && km <= 0L && passengersServed <= 0) return
        viewModelScope.launch {
            repository.updateProfileFields(
                mapOf(
                    "coins" to (profile.coins + coinsEarned).coerceAtMost(10_000_000L),
                    "totalKm" to (profile.totalKm + km).coerceAtMost(1_000_000L),
                    "passengersServed" to (profile.passengersServed + passengersServed).coerceAtMost(1_000_000L)
                )
            )
        }
    }

    fun createAndStartConvoy(
        profile: UserProfile,
        routeCode: String,
        weatherMode: WeatherMode,
        timeMode: TimeMode
    ) {
        viewModelScope.launch {
            repository.createConvoy(
                hostName = profile.displayName,
                routeCode = routeCode,
                weatherMode = weatherMode,
                timeMode = timeMode
            ).onSuccess { room ->
                startConvoySession(room)
                _statusBanner.value = "Convoy ${room.roomCode} created!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to create convoy"
            }
        }
    }

    fun joinAndStartConvoy(room: ConvoyRoom) {
        viewModelScope.launch {
            repository.joinConvoy(room)
                .onSuccess { joined ->
                    startConvoySession(joined)
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "Could not join convoy"
                }
        }
    }

    fun joinByRoomCode(rooms: List<ConvoyRoom>, rawCode: String) {
        val code = rawCode.trim().uppercase()
        val match = rooms.firstOrNull { it.roomCode.equals(code, ignoreCase = true) }
        if (match == null) {
            _statusBanner.value = "No open convoy found for code $code"
            return
        }
        joinAndStartConvoy(match)
    }

    private fun startConvoySession(room: ConvoyRoom) {
        _activeConvoy.value = room
        _driveConfig.value = DriveSessionConfig(
            routeCode = room.routeCode,
            weatherMode = WeatherMode.fromRaw(room.weatherMode),
            timeMode = TimeMode.fromRaw(room.timeMode),
            isMultiplayer = true
        )
        listenToPositions(room.id)
        _currentScreen.value = AppScreen.DRIVE
    }

    private fun listenToPositions(convoyId: String) {
        positionsJob?.cancel()
        val myUid = repository.currentUserIdOrNull()
        positionsJob = viewModelScope.launch {
            repository.observeConvoyPositions(convoyId)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                }
                .collect { list ->
                    _remotePositions.value = list.filter { it.playerId != myUid }
                }
        }
    }

    fun syncMyPosition(
        profile: UserProfile,
        distanceMeters: Double,
        lanePosition: Double,
        speedKmh: Double,
        honking: Boolean,
        lightsOn: Boolean
    ) {
        val room = _activeConvoy.value ?: return
        viewModelScope.launch {
            repository.publishPosition(
                convoyId = room.id,
                memberUids = room.memberUids,
                displayName = profile.displayName,
                driverAvatar = profile.driverAvatar,
                vehicleId = profile.selectedVehicleId,
                routeCode = room.routeCode,
                distanceMeters = distanceMeters,
                lanePosition = lanePosition,
                speedKmh = speedKmh,
                honking = honking,
                lightsOn = lightsOn
            )
        }
    }

    fun leaveActiveConvoySilently() {
        positionsJob?.cancel()
        positionsJob = null
        _remotePositions.value = emptyList()
        val room = _activeConvoy.value ?: return
        _activeConvoy.value = null
        viewModelScope.launch {
            repository.leaveConvoy(room)
        }
    }

    override fun onCleared() {
        positionsJob?.cancel()
        super.onCleared()
    }
}
