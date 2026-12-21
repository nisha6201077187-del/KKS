package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.ConvoyPosition
import com.example.model.StateRouteSpec
import com.example.model.TimeMode
import com.example.model.VehicleSpec
import com.example.model.WeatherMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class TrafficKind {
    BUS, CAR, TRACTOR, AUTO
}

enum class GearMode(val label: String) {
    DRIVE("D"),
    NEUTRAL("N"),
    REVERSE("R")
}

enum class PropKind {
    TREE, LAMP, KM_STONE, KARAN_WALL, KARAN_BOARD, BUS_STOP,
    DHABA, PETROL_PUMP, TOLL_PLAZA, PYLON, SPEED_SIGN
}

enum class TurnSignal {
    NONE, LEFT, RIGHT, HAZARD
}

data class ExhaustPuff(
    var xOffset: Float, // relative normalized offset from exhaust pipe
    var rise: Float,    // 0..1 vertical/backwards rise
    var age: Float,     // 0..1 lifetime
    var size: Float
)

data class RoadProp(
    val zMeters: Float,
    val side: Float, // -1 left, +1 right, 0 overhead
    val kind: PropKind,
    val label: String = "",
    val variant: Int = 0
)

data class TrafficVehicle(
    val id: Int,
    val kind: TrafficKind,
    var zMeters: Float,
    var laneOffset: Float, // -0.78 (left), 0.0 (mid), +0.78 (right)
    var targetLane: Float,
    var speedMps: Float,
    val baseSpeedMps: Float,
    val bodyColor: Color,
    val stripeColor: Color,
    val liveryName: String,
    var honkYieldTimer: Float = 0f
)

data class StopState(
    val index: Int,
    val name: String,
    val zMeters: Float,
    var waitingPassengers: Int,
    var completed: Boolean = false
)

data class WeatherParticle(
    var x: Float, // 0..1 normalized
    var y: Float, // 0..1 normalized
    var speed: Float,
    var size: Float,
    var drift: Float
)

data class HudSnapshot(
    val speedKmh: Int = 0,
    val rpmFraction: Float = 0.1f,
    val gear: GearMode = GearMode.DRIVE,
    val distanceMeters: Float = 0f,
    val routeLengthMeters: Float = 4000f,
    val passengersOnBoard: Int = 6,
    val passengersServed: Int = 0,
    val coinsEarned: Int = 0,
    val nextStopName: String = "",
    val nextStopDistance: Int = 0,
    val atBusStop: Boolean = false,
    val doorsOpen: Boolean = false,
    val boardingProgress: Float = 0f,
    val activeWeather: WeatherMode = WeatherMode.CLEAR,
    val dayPhase: Float = 0.28f, // 0..1 (0.15..0.55 day, 0.55..0.72 sunset, else night)
    val timeLabel: String = "Day",
    val steeringAngle: Float = 0f,
    val honking: Boolean = false,
    val bumpFlash: Float = 0f,
    val toastText: String = "",
    val routeCompleted: Boolean = false,
    val nearestPlayerAhead: String? = null,
    val turnSignal: TurnSignal = TurnSignal.NONE,
    val leftIndicatorOn: Boolean = false,
    val rightIndicatorOn: Boolean = false,
    val highBeam: Boolean = false,
    val wheelSpinPhase: Float = 0f
)

class RoadSimulationEngine(
    val route: StateRouteSpec,
    val vehicle: VehicleSpec,
    var weatherMode: WeatherMode,
    var timeMode: TimeMode
) {
    // Player state
    var playerZ: Float = 0f
    var playerLane: Float = 0f // -1.3 .. +1.3
    var speedMps: Float = 0f
    var gear: GearMode = GearMode.DRIVE
    var steeringInput: Float = 0f // -1 left .. +1 right
    var throttleInput: Float = 0f // 0..1
    var brakeInput: Float = 0f // 0..1
    var doorsOpen: Boolean = false
    var wipersActive: Boolean = weatherMode == WeatherMode.RAIN || weatherMode == WeatherMode.SNOW
    var wipersPhase: Float = 0f
    var lightsMasterOn: Boolean = true
    var highBeamOn: Boolean = false
    var turnSignal: TurnSignal = TurnSignal.NONE
    var wheelSpinPhase: Float = 0f
    var exhaustSpawnAccum: Float = 0f
    var brakeHissCooldown: Float = 0f
    var honkTimer: Float = 0f
    var bumpFlash: Float = 0f
    var shakeOffset: Float = 0f

    // Trip economy & passengers
    var passengersOnBoard: Int = (vehicle.capacity * 0.25f).toInt().coerceAtLeast(2)
    var passengersServed: Int = 0
    var coinsEarned: Int = 0
    var toastText: String = ""
    var toastTimer: Float = 0f
    var boardingTimer: Float = 0f
    var routeCompleted: Boolean = false

    // World clock & weather
    var elapsedTime: Float = 0f
    var dayPhase: Float = when (timeMode) {
        TimeMode.DAY -> 0.28f
        TimeMode.SUNSET -> 0.62f
        TimeMode.NIGHT -> 0.88f
        TimeMode.AUTO -> 0.25f
    }
    var activeWeather: WeatherMode = resolveInitialWeather()
    var weatherChangeTimer: Float = 26f

    // Road objects
    val props: MutableList<RoadProp> = mutableListOf()
    val traffic: MutableList<TrafficVehicle> = mutableListOf()
    val stops: MutableList<StopState> = mutableListOf()
    val weatherParticles: MutableList<WeatherParticle> = mutableListOf()
    val exhaustPuffs: MutableList<ExhaustPuff> = mutableListOf()

    // Remote multiplayer drivers synced from Firestore
    var remotePlayers: List<ConvoyPosition> = emptyList()

    // Callbacks for SFX
    var onBumpSound: (() -> Unit)? = null
    var onCoinSound: (() -> Unit)? = null
    var onDoorSound: (() -> Unit)? = null
    var onBrakeHiss: (() -> Unit)? = null

    init {
        buildStops()
        buildProps()
        spawnInitialTraffic()
        buildWeatherParticles()
    }

    private fun resolveInitialWeather(): WeatherMode = when (weatherMode) {
        WeatherMode.AUTO -> {
            if (route.defaultWeather == WeatherMode.AUTO) WeatherMode.CLEAR else route.defaultWeather
        }
        else -> weatherMode
    }

    private fun buildStops() {
        val count = route.stops.size.coerceAtLeast(2)
        for (i in 1 until count) {
            val fraction = i.toFloat() / (count - 1).toFloat()
            val stopZ = (route.distanceMeters * fraction).coerceAtMost(route.distanceMeters)
            stops.add(
                StopState(
                    index = i,
                    name = route.stops[i],
                    zMeters = stopZ,
                    waitingPassengers = 3 + Random.nextInt(7)
                )
            )
        }
    }

    private fun buildProps() {
        var z = 25f
        var idx = 0
        while (z < route.distanceMeters + 220f) {
            val nearStop = stops.any { abs(it.zMeters - z) < 35f }
            if (!nearStop) {
                props.add(RoadProp(z, -1.28f, PropKind.TREE, variant = idx % 3))
                props.add(RoadProp(z + 7f, 1.28f, PropKind.TREE, variant = (idx + 1) % 3))
            }
            if (idx % 3 == 0) {
                props.add(RoadProp(z, -1.06f, PropKind.LAMP))
                props.add(RoadProp(z + 18f, 1.06f, PropKind.LAMP))
            }
            if (idx % 8 == 0 && z > 60f) {
                val kmLeft = ((route.distanceMeters - z).coerceAtLeast(0f) / 1000f).toInt()
                props.add(RoadProp(z, 1.12f, PropKind.KM_STONE, label = "${route.code} ${kmLeft}km"))
            }
            // Occasional roadside concrete walls reading "Creator Karan K Singh"
            if (idx % 11 == 4 && z > 90f && !nearStop) {
                val side = if ((idx / 11) % 2 == 0) 1.34f else -1.34f
                props.add(RoadProp(z, side, PropKind.KARAN_WALL, label = "Creator Karan K Singh"))
            }
            // Occasional overhead highway board reading "Creator Karan K Singh"
            if (idx % 15 == 9 && z > 150f && !nearStop) {
                props.add(RoadProp(z, 0f, PropKind.KARAN_BOARD, label = "Creator Karan K Singh"))
            }
            // Highway Dhaba with warm chai lights
            if (idx % 17 == 6 && z > 120f && !nearStop) {
                val side = if ((idx / 17) % 2 == 0) -1.48f else 1.48f
                val dhabaName = if ((idx / 17) % 2 == 0) "SHER-E-PUNJAB DHABA" else "KARAN HIGHWAY DHABA"
                props.add(RoadProp(z, side, PropKind.DHABA, label = dhabaName, variant = idx % 3))
            }
            // Indian Petrol Pump
            if (idx % 23 == 12 && z > 200f && !nearStop) {
                val side = if ((idx / 23) % 2 == 0) 1.52f else -1.52f
                props.add(RoadProp(z, side, PropKind.PETROL_PUMP, label = "BHARAT FUEL"))
            }
            // NH Toll Plaza gantry
            if (idx % 34 == 18 && z > 320f && !nearStop) {
                props.add(RoadProp(z, 0f, PropKind.TOLL_PLAZA, label = "FASTAG TOLL"))
            }
            // High-voltage power pylons in far shoulder
            if (idx % 10 == 2 && !nearStop) {
                val side = if ((idx / 10) % 2 == 0) -1.95f else 1.95f
                props.add(RoadProp(z, side, PropKind.PYLON))
            }
            // NH speed limit sign
            if (idx % 14 == 5 && !nearStop) {
                val limit = if (route.elevationIntensity > 1.0f) "40" else "80"
                props.add(RoadProp(z, 1.14f, PropKind.SPEED_SIGN, label = limit))
            }
            z += 28f
            idx++
        }
        for (stop in stops) {
            props.add(RoadProp(stop.zMeters, 1.26f, PropKind.BUS_STOP, label = stop.name, variant = stop.index))
        }
        props.sortBy { it.zMeters }
    }

    private fun spawnInitialTraffic() {
        val busPalette = listOf(
            Color(0xFFCC2936) to Color(0xFFFFB703),
            Color(0xFF0077B6) to Color(0xFFFFFFFF),
            Color(0xFF2A9D8F) to Color(0xFFFF9933),
            Color(0xFFF4A261) to Color(0xFF264653),
            Color(0xFF6A4C93) to Color(0xFFF2B705),
            Color(0xFF3A7D44) to Color(0xFFE9C46A)
        )
        val carPalette = listOf(
            Color(0xFFF8F9FA) to Color(0xFFFF9933),
            Color(0xFF2196F3) to Color(0xFFFFFFFF),
            Color(0xFFE53935) to Color(0xFF263238),
            Color(0xFFFBC02D) to Color(0xFF1A1A1A),
            Color(0xFF455A64) to Color(0xFF42F5E0),
            Color(0xFF8E24AA) to Color(0xFFFFD54F),
            Color(0xFF43A047) to Color(0xFFF5F5F5)
        )
        val tractorPalette = listOf(
            Color(0xFF2E7D32) to Color(0xFFC62828),
            Color(0xFFD32F2F) to Color(0xFF1565C0),
            Color(0xFF1976D2) to Color(0xFFFFA000),
            Color(0xFFE65100) to Color(0xFF4E342E)
        )
        val lanes = floatArrayOf(-0.68f, 0.0f, 0.68f)
        for (i in 0 until 26) {
            val z = 65f + i * 52f + Random.nextFloat() * 18f
            val lane = lanes[i % lanes.size]
            val roll = i % 10
            val kind = when {
                roll <= 2 -> TrafficKind.BUS
                roll <= 6 -> TrafficKind.CAR
                roll <= 8 -> TrafficKind.TRACTOR
                else -> TrafficKind.AUTO
            }
            val (body, stripe) = when (kind) {
                TrafficKind.BUS -> busPalette[i % busPalette.size]
                TrafficKind.CAR -> carPalette[i % carPalette.size]
                TrafficKind.TRACTOR -> tractorPalette[i % tractorPalette.size]
                TrafficKind.AUTO -> Color(0xFFF9C80E) to Color(0xFF1E8449)
            }
            val baseSpeed = when (kind) {
                TrafficKind.BUS -> 13f + Random.nextFloat() * 8f
                TrafficKind.CAR -> 17f + Random.nextFloat() * 10f
                TrafficKind.TRACTOR -> 7.5f + Random.nextFloat() * 4f
                TrafficKind.AUTO -> 10f + Random.nextFloat() * 4.5f
            }
            val livery = when (kind) {
                TrafficKind.BUS -> "KARAN SINGH"
                TrafficKind.CAR -> "KARAN"
                TrafficKind.TRACTOR -> "KARAN"
                TrafficKind.AUTO -> "KARAN"
            }
            traffic.add(
                TrafficVehicle(
                    id = i,
                    kind = kind,
                    zMeters = z,
                    laneOffset = lane,
                    targetLane = lane,
                    speedMps = baseSpeed,
                    baseSpeedMps = baseSpeed,
                    bodyColor = body,
                    stripeColor = stripe,
                    liveryName = livery
                )
            )
        }
    }

    private fun buildWeatherParticles() {
        weatherParticles.clear()
        for (i in 0 until 95) {
            weatherParticles.add(
                WeatherParticle(
                    x = Random.nextFloat(),
                    y = Random.nextFloat(),
                    speed = 0.45f + Random.nextFloat() * 0.9f,
                    size = 1f + Random.nextFloat() * 2.8f,
                    drift = (Random.nextFloat() - 0.5f) * 0.25f
                )
            )
        }
    }

    fun roadCurveAt(z: Float): Float {
        val c = route.curveIntensity
        return (sin(z * 0.0042f) * 0.65f + sin(z * 0.0098f + 1.4f) * 0.35f) * c
    }

    fun roadHillAt(z: Float): Float {
        val h = route.elevationIntensity
        return (sin(z * 0.0055f) * 0.6f + sin(z * 0.0115f + 0.8f) * 0.4f) * h * 18f
    }

    fun triggerHorn() {
        honkTimer = 0.72f
        // Nearby traffic gently shifts away from the player's lane when honked!
        for (tv in traffic) {
            val dz = tv.zMeters - playerZ
            if (dz in 4f..65f && abs(tv.laneOffset - playerLane) < 0.45f) {
                tv.honkYieldTimer = 2.6f
                tv.targetLane = when {
                    tv.laneOffset <= 0f -> 0.68f
                    else -> -0.68f
                }
            }
        }
    }

    fun toggleDoors() {
        doorsOpen = !doorsOpen
        onDoorSound?.invoke()
    }

    fun toggleTurnSignal(signal: TurnSignal) {
        turnSignal = if (turnSignal == signal) TurnSignal.NONE else signal
    }

    fun toggleHighBeam() {
        highBeamOn = !highBeamOn
        showToast(if (highBeamOn) "High Beam ON" else "Low Beam")
    }

    fun rearTraffic(): List<TrafficVehicle> =
        traffic.filter {
            val relZ = it.zMeters - playerZ
            relZ in -95f..-4f
        }.sortedBy { abs(it.zMeters - playerZ) }

    fun cycleWeatherMode() {
        val modes = WeatherMode.entries
        weatherMode = modes[(modes.indexOf(weatherMode) + 1) % modes.size]
        if (weatherMode != WeatherMode.AUTO) {
            activeWeather = weatherMode
            if (weatherMode == WeatherMode.RAIN || weatherMode == WeatherMode.SNOW) {
                wipersActive = true
            }
        }
        showToast("Weather: ${weatherMode.label}")
    }

    fun cycleTimeMode() {
        val modes = TimeMode.entries
        timeMode = modes[(modes.indexOf(timeMode) + 1) % modes.size]
        dayPhase = when (timeMode) {
            TimeMode.DAY -> 0.28f
            TimeMode.SUNSET -> 0.62f
            TimeMode.NIGHT -> 0.88f
            TimeMode.AUTO -> dayPhase
        }
        showToast("Time: ${timeMode.label}")
    }

    fun showToast(msg: String) {
        toastText = msg
        toastTimer = 2.4f
    }

    fun update(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        elapsedTime += dt
        if (honkTimer > 0f) honkTimer = (honkTimer - dt).coerceAtLeast(0f)
        if (brakeHissCooldown > 0f) brakeHissCooldown = (brakeHissCooldown - dt).coerceAtLeast(0f)
        if (bumpFlash > 0f) bumpFlash = (bumpFlash - dt * 2.5f).coerceAtLeast(0f)
        if (toastTimer > 0f) {
            toastTimer -= dt
            if (toastTimer <= 0f) toastText = ""
        }
        shakeOffset = if (bumpFlash > 0f) sin(elapsedTime * 65f) * bumpFlash * 10f else 0f

        // Day/Night progression
        if (timeMode == TimeMode.AUTO) {
            dayPhase = (dayPhase + dt * 0.0085f) % 1f
        }

        // Dynamic Weather progression
        if (weatherMode == WeatherMode.AUTO) {
            weatherChangeTimer -= dt
            if (weatherChangeTimer <= 0f) {
                weatherChangeTimer = 22f + Random.nextFloat() * 14f
                val options = buildList {
                    add(WeatherMode.CLEAR)
                    add(WeatherMode.RAIN)
                    add(WeatherMode.FOG)
                    if (route.allowSnow || Random.nextFloat() < 0.25f) add(WeatherMode.SNOW)
                }
                activeWeather = options[Random.nextInt(options.size)]
                wipersActive = activeWeather == WeatherMode.RAIN || activeWeather == WeatherMode.SNOW
                showToast("Weather shifting: ${activeWeather.label}")
            }
        } else {
            activeWeather = weatherMode
        }

        // Wipers animation
        if (wipersActive) {
            wipersPhase = (wipersPhase + dt * (if (activeWeather == WeatherMode.RAIN) 4.2f else 2.2f)) % (2f * PI.toFloat())
        } else {
            wipersPhase = 0f
        }

        // Weather particles update
        if (activeWeather == WeatherMode.RAIN || activeWeather == WeatherMode.SNOW) {
            val isSnow = activeWeather == WeatherMode.SNOW
            for (p in weatherParticles) {
                val vy = if (isSnow) p.speed * 0.28f else p.speed * 1.65f
                val vx = if (isSnow) p.drift + sin(elapsedTime * 2f + p.y * 8f) * 0.06f else -0.22f
                p.y += vy * dt
                p.x += vx * dt
                if (p.y > 1.05f) {
                    p.y = -0.05f
                    p.x = Random.nextFloat()
                }
                if (p.x < -0.05f) p.x += 1.1f
                if (p.x > 1.05f) p.x -= 1.1f
            }
        }

        // Physics: throttle / brake / slope / weather grip
        val maxSpeedMps = vehicle.topSpeedKmh / 3.6f
        val weatherGrip = when (activeWeather) {
            WeatherMode.SNOW -> 0.72f
            WeatherMode.RAIN -> 0.84f
            WeatherMode.FOG -> 0.92f
            else -> 1.0f
        }
        val effectiveAccel = (vehicle.accelRate / 3.6f) * (if (doorsOpen) 0.15f else 1f)
        val effectiveBrake = (vehicle.brakeRate / 3.6f) * weatherGrip

        when (gear) {
            GearMode.DRIVE -> {
                if (throttleInput > 0.01f && !routeCompleted) {
                    speedMps += effectiveAccel * throttleInput * dt
                } else {
                    // Natural rolling drag
                    speedMps -= (2.8f + speedMps * 0.09f) * dt
                }
                if (brakeInput > 0.01f) {
                    speedMps -= effectiveBrake * brakeInput * dt
                }
                speedMps = speedMps.coerceIn(0f, maxSpeedMps)
            }
            GearMode.NEUTRAL -> {
                speedMps -= (2.0f + speedMps * 0.06f) * dt
                if (brakeInput > 0.01f) speedMps -= effectiveBrake * brakeInput * dt
                speedMps = speedMps.coerceIn(0f, maxSpeedMps)
            }
            GearMode.REVERSE -> {
                if (throttleInput > 0.01f && playerZ > 0f) {
                    speedMps -= (effectiveAccel * 0.55f) * throttleInput * dt
                } else {
                    speedMps += 4.5f * dt
                }
                if (brakeInput > 0.01f) speedMps += effectiveBrake * brakeInput * dt
                speedMps = speedMps.coerceIn(-9f, 0f)
            }
        }

        // Steering + gentle road curve centrifugal pull
        val speedFactor = (abs(speedMps) / 14f).coerceIn(0.25f, 1.35f)
        val steerForce = steeringInput * vehicle.handling * weatherGrip * 1.45f * speedFactor
        val curvePull = -roadCurveAt(playerZ) * (speedMps / maxSpeedMps) * 0.24f
        playerLane = (playerLane + (steerForce + curvePull) * dt).coerceIn(-1.26f, 1.26f)

        // Off-shoulder rumble slowdown
        if (abs(playerLane) > 1.02f && speedMps > 8f) {
            speedMps -= 6.5f * dt
        }

        // Trigger realistic air-brake hiss when braking hard from highway speed
        if (brakeInput > 0.55f && abs(speedMps) > 8.0f && brakeHissCooldown <= 0f) {
            brakeHissCooldown = 1.6f
            onBrakeHiss?.invoke()
        }

        playerZ = (playerZ + speedMps * dt).coerceAtLeast(0f)
        wheelSpinPhase = (wheelSpinPhase + speedMps * dt * 2.1f) % (2f * PI.toFloat())

        // Diesel exhaust puffs when accelerating or heavy load
        val puffInterval = when {
            throttleInput > 0.5f -> 0.09f
            throttleInput > 0.1f -> 0.16f
            else -> 0.34f
        }
        exhaustSpawnAccum += dt
        if (exhaustSpawnAccum >= puffInterval && exhaustPuffs.size < 18) {
            exhaustSpawnAccum = 0f
            exhaustPuffs.add(
                ExhaustPuff(
                    xOffset = (Random.nextFloat() - 0.5f) * 8f,
                    rise = 0f,
                    age = 0f,
                    size = if (throttleInput > 0.5f) 9f + Random.nextFloat() * 7f else 5f + Random.nextFloat() * 4f
                )
            )
        }
        val iter = exhaustPuffs.iterator()
        while (iter.hasNext()) {
            val puff = iter.next()
            puff.age += dt * (if (throttleInput > 0.4f) 1.35f else 1.0f)
            puff.rise += dt * (0.9f + abs(speedMps) * 0.025f)
            puff.xOffset -= steeringInput * dt * 18f
            if (puff.age >= 1f) iter.remove()
        }

        // Update AI traffic
        updateTraffic(dt)

        // Check designated bus stops
        updateStops(dt)

        // Check route completion
        if (playerZ >= route.distanceMeters && !routeCompleted) {
            routeCompleted = true
            val bonus = 250 + (passengersServed * 12)
            coinsEarned += bonus
            onCoinSound?.invoke()
            showToast("Route Complete! +₹$bonus Bonus")
        }
    }

    private fun updateTraffic(dt: Float) {
        for (tv in traffic) {
            // Recycle far-behind traffic ahead
            if (tv.zMeters < playerZ - 35f) {
                tv.zMeters = playerZ + 220f + Random.nextFloat() * 140f
                val lanes = floatArrayOf(-0.68f, 0.0f, 0.68f)
                val newLane = lanes[Random.nextInt(lanes.size)]
                tv.laneOffset = newLane
                tv.targetLane = newLane
                tv.speedMps = tv.baseSpeedMps
            } else if (tv.zMeters > playerZ + 380f) {
                tv.zMeters = playerZ + 120f + Random.nextFloat() * 90f
            }

            // AI braking behind slower vehicle in same lane
            var desiredSpeed = tv.baseSpeedMps
            for (other in traffic) {
                if (other.id == tv.id) continue
                val dz = other.zMeters - tv.zMeters
                if (dz in 4f..22f && abs(other.laneOffset - tv.laneOffset) < 0.35f) {
                    desiredSpeed = minOf(desiredSpeed, other.speedMps * 0.92f)
                }
            }
            tv.speedMps += (desiredSpeed - tv.speedMps) * (dt * 2.5f).coerceAtMost(1f)
            tv.zMeters += tv.speedMps * dt

            // Smooth lane shift when yielding for horn
            if (tv.honkYieldTimer > 0f) {
                tv.honkYieldTimer -= dt
            }
            val laneDiff = tv.targetLane - tv.laneOffset
            tv.laneOffset += laneDiff * (dt * 2.2f).coerceAtMost(1f)

            // Player collision check
            val relZ = tv.zMeters - playerZ
            val halfLen = when (tv.kind) {
                TrafficKind.BUS -> 5.8f
                TrafficKind.TRACTOR -> 5.2f
                TrafficKind.CAR -> 3.2f
                TrafficKind.AUTO -> 2.4f
            }
            if (relZ in -2.5f..halfLen && abs(tv.laneOffset - playerLane) < 0.36f && speedMps > 4f) {
                speedMps *= 0.42f
                tv.zMeters += 6f
                bumpFlash = 1f
                onBumpSound?.invoke()
                showToast("Watch the traffic! Slow down & honk")
            }
        }
    }

    private fun updateStops(dt: Float) {
        val currentStop = stops.firstOrNull { !it.completed && abs(it.zMeters - playerZ) < 26f }
        if (currentStop != null && abs(speedMps) < 3.6f) {
            if (!doorsOpen) {
                // Gently prompt player to open doors or auto-board if stopped fully
                if (abs(speedMps) < 0.6f) {
                    doorsOpen = true
                    onDoorSound?.invoke()
                }
            }
            if (doorsOpen) {
                boardingTimer += dt * 0.65f
                if (boardingTimer >= 1f) {
                    boardingTimer = 0f
                    currentStop.completed = true
                    val dropOff = (passengersOnBoard * 0.4f).toInt().coerceAtLeast(1)
                    val spaceLeft = (vehicle.capacity - (passengersOnBoard - dropOff)).coerceAtLeast(0)
                    val boarded = minOf(currentStop.waitingPassengers, spaceLeft.coerceAtLeast(2))
                    passengersOnBoard = (passengersOnBoard - dropOff + boarded).coerceAtMost(vehicle.capacity)
                    val servedNow = dropOff + boarded
                    passengersServed += servedNow
                    val fare = servedNow * route.baseFarePerPassenger
                    coinsEarned += fare
                    onCoinSound?.invoke()
                    showToast("${currentStop.name}: -$dropOff / +$boarded (+₹$fare)")
                    doorsOpen = false
                }
            }
        } else {
            boardingTimer = 0f
        }
    }

    fun snapshot(): HudSnapshot {
        val nextStop = stops.firstOrNull { !it.completed }
        val distToStop = nextStop?.let { (it.zMeters - playerZ).coerceAtLeast(0f).toInt() } ?: 0
        val atStop = nextStop != null && abs(nextStop.zMeters - playerZ) < 26f
        val timeLabel = when {
            dayPhase in 0.14f..0.56f -> "Day"
            dayPhase in 0.56f..0.72f -> "Sunset"
            else -> "Night"
        }
        val nearestAhead = remotePlayers
            .filter { it.distanceMeters > playerZ - 20f && it.distanceMeters < playerZ + 200f }
            .minByOrNull { abs(it.distanceMeters - playerZ) }
            ?.displayName

        val blinkOn = ((elapsedTime * 3.0f).toInt() % 2 == 0)
        val leftInd = blinkOn && (turnSignal == TurnSignal.LEFT || turnSignal == TurnSignal.HAZARD)
        val rightInd = blinkOn && (turnSignal == TurnSignal.RIGHT || turnSignal == TurnSignal.HAZARD)

        return HudSnapshot(
            speedKmh = abs(speedMps * 3.6f).toInt(),
            rpmFraction = (abs(speedMps * 3.6f) / vehicle.topSpeedKmh.coerceAtLeast(40f)).coerceIn(0.08f, 1f),
            gear = gear,
            distanceMeters = playerZ,
            routeLengthMeters = route.distanceMeters,
            passengersOnBoard = passengersOnBoard,
            passengersServed = passengersServed,
            coinsEarned = coinsEarned,
            nextStopName = nextStop?.name ?: route.stops.last(),
            nextStopDistance = distToStop,
            atBusStop = atStop,
            doorsOpen = doorsOpen,
            boardingProgress = boardingTimer,
            activeWeather = activeWeather,
            dayPhase = dayPhase,
            timeLabel = timeLabel,
            steeringAngle = steeringInput * 36f,
            honking = honkTimer > 0f,
            bumpFlash = bumpFlash,
            toastText = toastText,
            routeCompleted = routeCompleted,
            nearestPlayerAhead = nearestAhead,
            turnSignal = turnSignal,
            leftIndicatorOn = leftInd,
            rightIndicatorOn = rightInd,
            highBeam = highBeamOn,
            wheelSpinPhase = wheelSpinPhase
        )
    }
}
