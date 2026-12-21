package com.example.data

import android.content.Context
import com.example.model.GameCatalog
import com.example.model.HornType
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local SharedPreferences persistence used automatically when the APK is launched
 * without Firebase configuration (e.g., standalone GitHub Actions builds without
 * google-services.json), guaranteeing zero startup crashes and full offline play.
 */
class LocalGameStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _profile = MutableStateFlow(readProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private fun readProfile(): UserProfile {
        val defaultLights = setOf("headlights", "roof_bar", "side_garland", "destination_led")
        val defaultDecor = setOf("marigold", "karan_livery", "brass_crest")
        val defaultUnlocked = setOf("bus_surya", "car_karan", "tractor_kisan")

        val lights = prefs.getStringSet(KEY_LIGHTS, defaultLights)?.toList() ?: defaultLights.toList()
        val decor = prefs.getStringSet(KEY_DECOR, defaultDecor)?.toList() ?: defaultDecor.toList()
        val unlocked = prefs.getStringSet(KEY_UNLOCKED, defaultUnlocked)?.toList() ?: defaultUnlocked.toList()

        return UserProfile(
            id = "local_driver",
            userId = "local_driver",
            displayName = prefs.getString(KEY_NAME, "Karan Singh") ?: "Karan Singh",
            driverAvatar = prefs.getString(KEY_AVATAR, "boy") ?: "boy",
            coins = prefs.getLong(KEY_COINS, 5000L),
            totalKm = prefs.getLong(KEY_KM, 0L),
            passengersServed = prefs.getLong(KEY_PAX, 0L),
            selectedVehicleId = prefs.getString(KEY_VEHICLE, "bus_surya") ?: "bus_surya",
            selectedHorn = prefs.getString(KEY_HORN, HornType.AIR_HORN.name) ?: HornType.AIR_HORN.name,
            lightsEnabled = lights,
            decorEnabled = decor,
            unlockedVehicleIds = unlocked
        )
    }

    private fun commit(updated: UserProfile) {
        prefs.edit()
            .putString(KEY_NAME, updated.displayName)
            .putString(KEY_AVATAR, updated.driverAvatar)
            .putLong(KEY_COINS, updated.coins)
            .putLong(KEY_KM, updated.totalKm)
            .putLong(KEY_PAX, updated.passengersServed)
            .putString(KEY_VEHICLE, updated.selectedVehicleId)
            .putString(KEY_HORN, updated.selectedHorn)
            .putStringSet(KEY_LIGHTS, updated.lightsEnabled.toSet())
            .putStringSet(KEY_DECOR, updated.decorEnabled.toSet())
            .putStringSet(KEY_UNLOCKED, updated.unlockedVehicleIds.toSet())
            .apply()
        _profile.value = updated
    }

    fun setDriverAvatar(avatar: String) {
        val safe = if (avatar == "girl") "girl" else "boy"
        commit(_profile.value.copy(driverAvatar = safe))
    }

    fun updateDriverName(name: String) {
        val cleaned = name.trim().take(50)
        if (cleaned.isNotEmpty()) {
            commit(_profile.value.copy(displayName = cleaned))
        }
    }

    fun selectOrUnlockVehicle(vehicleId: String): String {
        val current = _profile.value
        val spec = GameCatalog.vehicleById(vehicleId)
        return if (vehicleId in current.unlockedVehicleIds) {
            commit(current.copy(selectedVehicleId = vehicleId))
            "${spec.name} ready to drive"
        } else if (current.coins >= spec.priceCoins) {
            commit(
                current.copy(
                    coins = (current.coins - spec.priceCoins).coerceAtLeast(0L),
                    unlockedVehicleIds = (current.unlockedVehicleIds + vehicleId).distinct(),
                    selectedVehicleId = vehicleId
                )
            )
            "Unlocked ${spec.name}!"
        } else {
            "Need ₹${spec.priceCoins} coins to unlock ${spec.name}"
        }
    }

    fun toggleLight(lightId: String) {
        val current = _profile.value
        val set = current.lightsEnabled.toMutableSet()
        if (!set.add(lightId)) set.remove(lightId)
        commit(current.copy(lightsEnabled = set.toList()))
    }

    fun toggleDecor(decorId: String) {
        val current = _profile.value
        val set = current.decorEnabled.toMutableSet()
        if (!set.add(decorId)) set.remove(decorId)
        commit(current.copy(decorEnabled = set.toList()))
    }

    fun selectHorn(hornType: HornType) {
        commit(_profile.value.copy(selectedHorn = hornType.name))
    }

    fun addTripRewards(coinsEarned: Int, distanceMeters: Float, passengersServed: Int) {
        val km = (distanceMeters / 1000f).toLong().coerceAtLeast(0L)
        if (coinsEarned <= 0 && km <= 0L && passengersServed <= 0) return
        val current = _profile.value
        commit(
            current.copy(
                coins = (current.coins + coinsEarned).coerceAtMost(10_000_000L),
                totalKm = (current.totalKm + km).coerceAtMost(1_000_000L),
                passengersServed = (current.passengersServed + passengersServed).coerceAtMost(1_000_000L)
            )
        )
    }

    companion object {
        private const val PREFS_NAME = "kks_offline_profile"
        private const val KEY_NAME = "display_name"
        private const val KEY_AVATAR = "driver_avatar"
        private const val KEY_COINS = "coins"
        private const val KEY_KM = "total_km"
        private const val KEY_PAX = "passengers_served"
        private const val KEY_VEHICLE = "selected_vehicle"
        private const val KEY_HORN = "selected_horn"
        private const val KEY_LIGHTS = "lights_enabled"
        private const val KEY_DECOR = "decor_enabled"
        private const val KEY_UNLOCKED = "unlocked_vehicles"
    }
}
