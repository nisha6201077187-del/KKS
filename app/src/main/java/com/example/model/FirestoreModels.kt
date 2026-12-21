package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class HornType(val label: String, val subtitle: String) {
    AIR_HORN("Highway Air Horn", "Double-tone express blast"),
    MUSICAL_FOLK("Musical Folk Horn", "Melodic Desi tune"),
    PRESSURE_BASS("Pressure Bass Horn", "Deep heavy truck roar"),
    TRAIN_CHIME("Royal Train Chime", "Three-note station chord"),
    BULB_CLASSIC("Classic Bulb Horn", "Vintage city honk");

    companion object {
        fun fromRaw(raw: String?): HornType =
            entries.firstOrNull { it.name == raw } ?: AIR_HORN
    }
}

enum class WeatherMode(val label: String) {
    AUTO("Dynamic"),
    CLEAR("Sunny"),
    RAIN("Monsoon"),
    SNOW("Snowfall"),
    FOG("Hill Fog");

    companion object {
        fun fromRaw(raw: String?): WeatherMode =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

enum class TimeMode(val label: String) {
    AUTO("Day/Night Cycle"),
    DAY("Day"),
    SUNSET("Sunset"),
    NIGHT("Night");

    companion object {
        fun fromRaw(raw: String?): TimeMode =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

enum class CameraMode(val label: String) {
    CHASE("Chase 3D"),
    COCKPIT("Cockpit")
}

enum class SteeringStyle(val label: String) {
    WHEEL("Wheel"),
    BUTTONS("Buttons")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Karan Singh",
    val driverAvatar: String = "boy",
    val coins: Long = 3000L,
    val totalKm: Long = 0L,
    val passengersServed: Long = 0L,
    val selectedVehicleId: String = "bus_surya",
    val selectedHorn: String = HornType.AIR_HORN.name,
    val lightsEnabled: List<String> = listOf("headlights", "roof_bar", "side_garland", "destination_led"),
    val decorEnabled: List<String> = listOf("marigold", "karan_livery", "brass_crest"),
    val unlockedVehicleIds: List<String> = listOf("bus_surya", "car_karan", "tractor_kisan"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConvoyRoom(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val roomCode: String = "",
    val routeCode: String = "HP",
    val weatherMode: String = WeatherMode.AUTO.name,
    val timeMode: String = TimeMode.AUTO.name,
    val status: String = "open",
    val memberUids: List<String> = emptyList(),
    val maxPlayers: Long = 6L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConvoyPosition(
    @DocumentId val id: String = "",
    val playerId: String = "",
    val displayName: String = "",
    val driverAvatar: String = "boy",
    val vehicleId: String = "bus_surya",
    val routeCode: String = "HP",
    val distanceMeters: Double = 0.0,
    val lanePosition: Double = 0.0,
    val speedKmh: Double = 0.0,
    val honking: Boolean = false,
    val lightsOn: Boolean = true,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)
