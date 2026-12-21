package com.example.engine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.CameraMode
import com.example.model.GameCatalog
import com.example.model.LandmarkStyle
import com.example.model.TreeStyle
import com.example.model.WeatherMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun HighwayCanvasRenderer(
    engine: RoadSimulationEngine,
    frameTick: Long,
    cameraMode: CameraMode,
    enabledLights: Set<String>,
    enabledDecor: Set<String>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        val route = engine.route
        val isSnow = engine.activeWeather == WeatherMode.SNOW
        val isRain = engine.activeWeather == WeatherMode.RAIN
        val isFog = engine.activeWeather == WeatherMode.FOG

        val nightFactor = when {
            engine.dayPhase < 0.14f -> 1f - engine.dayPhase / 0.14f
            engine.dayPhase < 0.56f -> 0f
            engine.dayPhase < 0.72f -> (engine.dayPhase - 0.56f) / 0.16f * 0.45f
            engine.dayPhase < 0.80f -> 0.45f + (engine.dayPhase - 0.72f) / 0.08f * 0.55f
            else -> 1f
        }.coerceIn(0f, 1f)

        val sunsetFactor = when {
            engine.dayPhase in 0.50f..0.72f -> 1f - abs(engine.dayPhase - 0.61f) / 0.11f
            else -> 0f
        }.coerceIn(0f, 1f)

        val horizonY = h * (if (cameraMode == CameraMode.COCKPIT) 0.44f else 0.42f) +
            (engine.roadHillAt(engine.playerZ) * 0.9f)

        val blinkOn = ((engine.elapsedTime * 3.0f).toInt() % 2 == 0)
        val leftInd = blinkOn && (engine.turnSignal == TurnSignal.LEFT || engine.turnSignal == TurnSignal.HAZARD)
        val rightInd = blinkOn && (engine.turnSignal == TurnSignal.RIGHT || engine.turnSignal == TurnSignal.HAZARD)

        // 1. Sky gradient with richer Indian dusk/night palette
        val skyTopDay = if (isRain || isFog) Color(0xFF435768) else if (isSnow) Color(0xFF637E9A) else Color(0xFF125A94)
        val skyBotDay = if (isRain || isFog) Color(0xFF8A9DAE) else if (isSnow) Color(0xFFD2E4F2) else Color(0xFF9AD9FA)
        val skyTop = lerp(lerp(skyTopDay, Color(0xFF4A2545), sunsetFactor), Color(0xFF060A16), nightFactor)
        val skyBot = lerp(lerp(skyBotDay, Color(0xFFFF8C42), sunsetFactor), Color(0xFF14213D), nightFactor)
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBot), 0f, horizonY + 14f),
            size = Size(w, horizonY + 14f)
        )

        // 2. Soft moving clouds during day/sunset
        if (nightFactor < 0.75f) {
            val cloudAlpha = (1f - nightFactor * 0.8f) * (if (isRain || isFog) 0.42f else 0.28f)
            val cloudCol = if (isRain) Color(0xFFCBD5E1) else Color.White
            for (i in 0 until 6) {
                val cxCloud = ((i * w * 0.22f + engine.elapsedTime * (4f + i * 0.6f)) % (w + 180f)) - 90f
                val cyCloud = horizonY * (0.16f + (i % 3) * 0.14f)
                drawOval(cloudCol.copy(alpha = cloudAlpha), Offset(cxCloud, cyCloud), Size(110f + (i % 2) * 40f, 28f))
                drawOval(cloudCol.copy(alpha = cloudAlpha), Offset(cxCloud + 26f, cyCloud - 10f), Size(68f, 26f))
            }
        }

        // 3. Twinkling stars at night
        if (nightFactor > 0.35f) {
            for (i in 0 until 54) {
                val sx = ((i * 97.3f + 13f) % 100f) / 100f * w
                val sy = ((i * 53.7f + 7f) % 100f) / 100f * (horizonY * 0.72f)
                val tw = 0.50f + 0.50f * sin(engine.elapsedTime * 2.5f + i)
                drawCircle(Color.White.copy(alpha = nightFactor * tw * 0.88f), 1.6f + (i % 2), Offset(sx, sy))
            }
        }

        // 4. Sun / Moon with halo
        val orbX = w * (0.28f + (engine.dayPhase * 0.55f))
        val orbY = horizonY * (0.34f + sunsetFactor * 0.44f)
        val orbColor = when {
            nightFactor > 0.6f -> Color(0xFFF5F3E7)
            sunsetFactor > 0.2f -> Color(0xFFFFB74D)
            else -> Color(0xFFFFEE93)
        }
        drawCircle(orbColor.copy(alpha = 0.20f), 76f, Offset(orbX, orbY))
        drawCircle(orbColor.copy(alpha = 0.34f), 46f, Offset(orbX, orbY))
        drawCircle(orbColor, 26f, Offset(orbX, orbY))

        // 5. Parallax State Backdrop Hills & Iconic Indian Landmarks
        val curveShift = -engine.roadCurveAt(engine.playerZ) * 90f
        drawStateBackdrop(
            w = w,
            horizonY = horizonY,
            curveShift = curveShift,
            landmark = route.landmark,
            farColor = lerp(route.farHillColor, Color(0xFF141E2B), nightFactor * 0.75f),
            nearColor = lerp(route.hillColor, Color(0xFF0E1621), nightFactor * 0.75f),
            isSnow = isSnow || route.allowSnow,
            time = engine.elapsedTime
        )

        // 6. Pseudo-3D Road Strips
        val stripCount = 82
        val maxDist = 265f
        val playerCurve = engine.roadCurveAt(engine.playerZ)
        val xBase = w / 2f + engine.shakeOffset
        val groundBaseColor = if (isSnow) Color(0xFFD6E3EC) else route.grassLight

        fun projectX(zRel: Float, lateral: Float): Float {
            val depth = (zRel / maxDist).coerceIn(0f, 1.2f)
            val perspective = (1f - depth).pow(1.65f)
            val curveOffset = (engine.roadCurveAt(engine.playerZ + zRel) - playerCurve) * zRel * 1.45f
            val roadHalfW = w * (0.045f + 0.56f * perspective)
            return xBase + curveOffset * (1f - perspective * 0.7f) + (lateral - engine.playerLane * 0.72f) * roadHalfW
        }

        fun projectY(zRel: Float): Float {
            val depth = (zRel / maxDist).coerceIn(0f, 1.0f)
            val persp = (1f - depth).pow(1.75f)
            return horizonY + (h - horizonY) * persp
        }

        fun projectScale(zRel: Float): Float {
            val depth = (zRel / maxDist).coerceIn(0f, 1.0f)
            return ((1f - depth).pow(1.62f) * 1.25f).coerceAtLeast(0.03f)
        }

        for (i in stripCount downTo 1) {
            val z1 = (i.toFloat() / stripCount).pow(1.4f) * maxDist
            val z0 = ((i - 1).toFloat() / stripCount).pow(1.4f) * maxDist
            val yTop = projectY(z1)
            val yBot = projectY(z0)
            if (yBot <= yTop) continue

            val band = ((engine.playerZ + z0) / 11f).toInt()
            val even = (band % 2 == 0)

            val grass = lerp(
                if (isSnow) (if (even) Color(0xFFDCE8F0) else Color(0xFFC8D9E6))
                else (if (even) groundBaseColor else route.grassDark),
                Color(0xFF0A1118),
                nightFactor * 0.78f
            )
            drawRect(grass, Offset(0f, yTop), Size(w, yBot - yTop + 1.5f))

            val left0 = projectX(z0, -1f)
            val right0 = projectX(z0, 1f)
            val left1 = projectX(z1, -1f)
            val right1 = projectX(z1, 1f)

            // Rumble shoulders (Saffron / White Indian highway curb!)
            val shW0 = (right0 - left0) * 0.055f
            val shW1 = (right1 - left1) * 0.055f
            val rumbleColor = if (even) Color(0xFFFF9933) else Color(0xFFF5F3ED)
            val shLeftPath = Path().apply {
                moveTo(left1 - shW1, yTop); lineTo(left1, yTop)
                lineTo(left0, yBot); lineTo(left0 - shW0, yBot); close()
            }
            val shRightPath = Path().apply {
                moveTo(right1, yTop); lineTo(right1 + shW1, yTop)
                lineTo(right0 + shW0, yBot); lineTo(right0, yBot); close()
            }
            drawPath(shLeftPath, lerp(rumbleColor, Color(0xFF282E38), nightFactor * 0.65f))
            drawPath(shRightPath, lerp(rumbleColor, Color(0xFF282E38), nightFactor * 0.65f))

            // Asphalt road
            val roadBase = if (even) route.roadTint else route.roadTint.copy(
                red = (route.roadTint.red * 1.08f).coerceAtMost(1f),
                green = (route.roadTint.green * 1.08f).coerceAtMost(1f),
                blue = (route.roadTint.blue * 1.08f).coerceAtMost(1f)
            )
            val roadCol = lerp(
                if (isRain) lerp(roadBase, Color(0xFF1A2636), 0.42f) else roadBase,
                Color(0xFF0B1017),
                nightFactor * 0.62f
            )
            val roadPath = Path().apply {
                moveTo(left1, yTop); lineTo(right1, yTop)
                lineTo(right0, yBot); lineTo(left0, yBot); close()
            }
            drawPath(roadPath, roadCol)

            // Wet asphalt shimmering lamp reflections during rain
            if (isRain && even && i < 42) {
                val reflAlpha = (0.11f + nightFactor * 0.14f) * (1f - i / 48f)
                val rx0 = projectX(z0, -0.58f)
                val rx1 = projectX(z0, 0.58f)
                drawLine(Color(0xFFFFD54F).copy(alpha = reflAlpha), Offset(rx0, yBot), Offset(rx0, yTop), strokeWidth = 4f)
                drawLine(Color(0xFF81D4FA).copy(alpha = reflAlpha * 0.8f), Offset(rx1, yBot), Offset(rx1, yTop), strokeWidth = 3f)
            }

            // 3-lane dashed markings
            if (even) {
                for (laneSep in listOf(-0.33f, 0.33f)) {
                    val m0 = projectX(z0, laneSep)
                    val m1 = projectX(z1, laneSep)
                    val mw0 = (right0 - left0) * 0.012f
                    val mw1 = (right1 - left1) * 0.012f
                    val linePath = Path().apply {
                        moveTo(m1 - mw1, yTop); lineTo(m1 + mw1, yTop)
                        lineTo(m0 + mw0, yBot); lineTo(m0 - mw0, yBot); close()
                    }
                    drawPath(linePath, Color(0xFFF5F3ED).copy(alpha = 0.86f - nightFactor * 0.2f))
                }
            }
        }

        // 7. Headlight cones (Low Beam vs High Beam!)
        if (engine.lightsMasterOn && ("headlights" in enabledLights || "fog_lamps" in enabledLights) &&
            (nightFactor > 0.18f || isFog || isRain || engine.highBeamOn)
        ) {
            val boost = if (engine.highBeamOn) 1.55f else 1.0f
            val reach = if (engine.highBeamOn) 0.0f else 18f
            val coneAlpha = ((nightFactor * 0.30f + (if (isFog) 0.12f else 0f) + (if (engine.highBeamOn) 0.14f else 0f)) * boost).coerceAtMost(0.58f)
            val coneColor = if ("fog_lamps" in enabledLights && !engine.highBeamOn) Color(0xFFFFD54F) else Color(0xFFFFF8E1)
            val spread = if (engine.highBeamOn) 0.05f else 0.14f
            val leftBeam = Path().apply {
                moveTo(w * 0.41f, h * 0.88f)
                lineTo(w * spread, horizonY + reach)
                lineTo(w * 0.50f, horizonY + reach)
                close()
            }
            val rightBeam = Path().apply {
                moveTo(w * 0.59f, h * 0.88f)
                lineTo(w * 0.50f, horizonY + reach)
                lineTo(w * (1f - spread), horizonY + reach)
                close()
            }
            drawPath(leftBeam, coneColor.copy(alpha = coneAlpha))
            drawPath(rightBeam, coneColor.copy(alpha = coneAlpha))
        }

        // 8. Collect & depth-sort all visible props, traffic, and multiplayer convoys
        data class DrawableObj(val zRel: Float, val draw: DrawScope.() -> Unit)
        val drawList = mutableListOf<DrawableObj>()

        for (p in engine.props) {
            val dz = p.zMeters - engine.playerZ
            if (dz in 4f..maxDist) {
                val sc = projectScale(dz)
                val py = projectY(dz)
                val px = projectX(dz, p.side)
                drawList.add(DrawableObj(dz) {
                    drawRoadProp(p, px, py, sc, route.treeStyle, nightFactor, isSnow, engine.elapsedTime)
                })
            }
        }

        for (tv in engine.traffic) {
            val dz = tv.zMeters - engine.playerZ
            if (dz in 5f..maxDist) {
                val sc = projectScale(dz)
                val py = projectY(dz)
                val px = projectX(dz, tv.laneOffset)
                drawList.add(DrawableObj(dz) {
                    drawTrafficVehicle(
                        cx = px,
                        baseY = py,
                        scale = sc,
                        kind = tv.kind,
                        bodyColor = tv.bodyColor,
                        stripeColor = tv.stripeColor,
                        liveryName = tv.liveryName,
                        nightFactor = nightFactor,
                        time = engine.elapsedTime,
                        honking = tv.honkYieldTimer > 2.0f,
                        wheelSpin = engine.wheelSpinPhase
                    )
                    if (isRain && sc > 0.14f) {
                        // Wet road taillight reflection streak under vehicle
                        drawRect(
                            color = Color(0xFFFF1744).copy(alpha = 0.24f * (0.6f + nightFactor)),
                            topLeft = Offset(px - 22f * sc, py),
                            size = Size(44f * sc, 28f * sc)
                        )
                    }
                })
            }
        }

        // Multiplayer live drivers!
        for (rp in engine.remotePlayers) {
            val dz = (rp.distanceMeters - engine.playerZ).toFloat()
            if (dz in 6f..maxDist) {
                val spec = GameCatalog.vehicleById(rp.vehicleId)
                val sc = projectScale(dz)
                val py = projectY(dz)
                val px = projectX(dz, rp.lanePosition.toFloat())
                val tKind = when (spec.kind) {
                    com.example.model.VehicleKind.BUS -> TrafficKind.BUS
                    com.example.model.VehicleKind.CAR -> TrafficKind.CAR
                    com.example.model.VehicleKind.TRACTOR -> TrafficKind.TRACTOR
                }
                drawList.add(DrawableObj(dz) {
                    drawTrafficVehicle(
                        cx = px,
                        baseY = py,
                        scale = sc,
                        kind = tKind,
                        bodyColor = spec.primaryColor,
                        stripeColor = spec.accentColor,
                        liveryName = spec.sideLabel,
                        nightFactor = nightFactor,
                        time = engine.elapsedTime,
                        tagName = rp.displayName,
                        honking = rp.honking,
                        wheelSpin = engine.wheelSpinPhase
                    )
                })
            }
        }

        drawList.sortByDescending { it.zRel }
        for (item in drawList) item.draw(this)

        // 9. Rain / Snow / Fog overlays
        if (isFog) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFB8C7D4).copy(alpha = 0.28f),
                        Color(0xFFCAD6E0).copy(alpha = 0.48f),
                        Color.Transparent
                    ),
                    startY = horizonY - 40f,
                    endY = h * 0.85f
                )
            )
        }
        if (isRain) {
            for (p in engine.weatherParticles) {
                val x1 = p.x * w
                val y1 = p.y * h
                drawLine(
                    color = Color(0xFFD6EFFF).copy(alpha = 0.58f),
                    start = Offset(x1, y1),
                    end = Offset(x1 - 12f, y1 + 32f * p.size * 0.5f),
                    strokeWidth = 2f
                )
            }
        }
        if (isSnow) {
            for (p in engine.weatherParticles) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = p.size * 1.9f,
                    center = Offset(p.x * w, p.y * h)
                )
            }
        }

        // 10. Player vehicle (Chase 3D) or HD Cockpit Windshield + Live Rear-View Mirrors
        if (cameraMode == CameraMode.CHASE) {
            val scale = (w / 720f).coerceIn(0.65f, 1.35f)
            drawPlayerVehicleChase(
                cx = w / 2f + engine.shakeOffset,
                baseY = h * 0.90f,
                scale = scale,
                vehicle = engine.vehicle,
                enabledLights = enabledLights,
                enabledDecor = enabledDecor,
                lightsMasterOn = engine.lightsMasterOn,
                steering = engine.steeringInput,
                braking = engine.brakeInput > 0.1f,
                honking = engine.honkTimer > 0f,
                nightFactor = nightFactor,
                time = engine.elapsedTime,
                leftIndicatorOn = leftInd,
                rightIndicatorOn = rightInd,
                wheelSpinPhase = engine.wheelSpinPhase,
                exhaustPuffs = engine.exhaustPuffs
            )
        } else {
            val rpm = (abs(engine.speedMps * 3.6f) / engine.vehicle.topSpeedKmh.coerceAtLeast(40f)).coerceIn(0.08f, 1f)
            drawCockpitOverlay(
                w = w,
                h = h,
                vehicleName = engine.vehicle.name,
                routeTitle = engine.route.routeTitle,
                speedKmh = abs(engine.speedMps * 3.6f).toInt(),
                topSpeedKmh = engine.vehicle.topSpeedKmh,
                rpmFraction = rpm,
                gearLabel = engine.gear.label,
                enabledDecor = enabledDecor,
                wipersActive = engine.wipersActive,
                wipersPhase = engine.wipersPhase,
                isRain = isRain,
                steeringAngle = engine.steeringInput * 36f,
                leftInd = leftInd,
                rightInd = rightInd,
                highBeam = engine.highBeamOn,
                rearTraffic = engine.rearTraffic(),
                playerZ = engine.playerZ,
                time = engine.elapsedTime,
                nightFactor = nightFactor
            )
        }

        // 11. Bump flash
        if (engine.bumpFlash > 0f) {
            drawRect(Color(0xFFFF1744).copy(alpha = engine.bumpFlash * 0.25f))
        }
    }
}

private fun DrawScope.drawStateBackdrop(
    w: Float,
    horizonY: Float,
    curveShift: Float,
    landmark: LandmarkStyle,
    farColor: Color,
    nearColor: Color,
    isSnow: Boolean,
    time: Float
) {
    // Far mountain range
    val farPath = Path().apply {
        moveTo(0f, horizonY + 4f)
        val steps = 10
        for (i in 0..steps) {
            val x = w * (i.toFloat() / steps)
            val peak = when (landmark) {
                LandmarkStyle.SNOW_PEAKS -> (if (i % 2 == 0) 108f else 54f)
                LandmarkStyle.DESERT_DUNES -> (if (i % 2 == 0) 44f else 20f)
                LandmarkStyle.CITY_SKYLINE -> 38f
                else -> (if (i % 2 == 0) 74f else 38f)
            }
            lineTo(x + (curveShift * 0.18f), horizonY - peak - sin(i * 1.3f) * 18f)
        }
        lineTo(w, horizonY + 4f)
        close()
    }
    drawPath(farPath, farColor)

    // Multi-ridge Himalayan snow caps
    if (isSnow && landmark == LandmarkStyle.SNOW_PEAKS) {
        val steps = 10
        for (i in 0..steps step 2) {
            val px = w * (i.toFloat() / steps) + curveShift * 0.18f
            val py = horizonY - 108f - sin(i * 1.3f) * 18f
            val cap = Path().apply {
                moveTo(px, py)
                lineTo(px - 32f, py + 40f)
                lineTo(px + 32f, py + 40f)
                close()
            }
            drawPath(cap, Color.White.copy(alpha = 0.84f))
        }
    }

    // Iconic silhouette landmarks
    val lx = w * 0.54f + curveShift * 0.35f
    when (landmark) {
        LandmarkStyle.FORT_DOME -> {
            // Taj Mahal / Charminar / Mysore palace silhouette
            drawOval(nearColor, Offset(lx - 44f, horizonY - 82f), Size(88f, 68f))
            drawLine(nearColor, Offset(lx, horizonY - 82f), Offset(lx, horizonY - 102f), strokeWidth = 3f)
            drawRect(nearColor, Offset(lx - 78f, horizonY - 38f), Size(156f, 42f))
            drawRect(nearColor, Offset(lx - 96f, horizonY - 84f), Size(12f, 88f))
            drawRect(nearColor, Offset(lx + 84f, horizonY - 84f), Size(12f, 88f))
            drawOval(nearColor, Offset(lx - 100f, horizonY - 94f), Size(20f, 14f))
            drawOval(nearColor, Offset(lx + 80f, horizonY - 94f), Size(20f, 14f))
        }
        LandmarkStyle.CITY_SKYLINE -> {
            val heights = listOf(46f, 92f, 64f, 124f, 78f, 102f, 54f, 72f)
            heights.forEachIndexed { idx, bh ->
                val bx = lx - 160f + idx * 42f
                drawRect(nearColor, Offset(bx, horizonY - bh), Size(32f, bh + 4f))
                // Lit skyline window dots
                for (wy in 12 until bh.toInt() - 8 step 14) {
                    if ((idx + wy) % 3 == 0) {
                        drawRect(Color(0xFFFFE082).copy(alpha = 0.25f), Offset(bx + 7f, horizonY - bh + wy), Size(5f, 5f))
                        drawRect(Color(0xFFFFE082).copy(alpha = 0.25f), Offset(bx + 19f, horizonY - bh + wy), Size(5f, 5f))
                    }
                }
            }
        }
        LandmarkStyle.BRIDGE_ARCH -> {
            // Howrah cantilever truss silhouette
            val bridge = Path().apply {
                moveTo(w * 0.08f, horizonY)
                quadraticTo(lx, horizonY - 106f, w * 0.92f, horizonY)
            }
            drawPath(bridge, nearColor, style = Stroke(width = 8f))
            for (i in 1..9) {
                val tx = w * (0.08f + i * 0.084f)
                drawLine(nearColor, Offset(tx, horizonY), Offset(tx, horizonY - 64f), strokeWidth = 3f)
            }
            drawRect(nearColor, Offset(w * 0.22f, horizonY - 92f), Size(18f, 96f))
            drawRect(nearColor, Offset(w * 0.76f, horizonY - 92f), Size(18f, 96f))
        }
        LandmarkStyle.TEMPLE_TOWER -> {
            val gopuram = Path().apply {
                moveTo(lx - 38f, horizonY)
                lineTo(lx - 15f, horizonY - 100f)
                lineTo(lx + 15f, horizonY - 100f)
                lineTo(lx + 38f, horizonY)
                close()
            }
            drawPath(gopuram, nearColor)
            for (tier in 1..4) {
                val ty = horizonY - tier * 20f
                val tw = 36f - tier * 4.5f
                drawLine(Color(0xFFFFD54F).copy(alpha = 0.22f), Offset(lx - tw, ty), Offset(lx + tw, ty), strokeWidth = 2f)
            }
        }
        LandmarkStyle.PALM_COAST -> {
            // Shimmering coastal lagoon strip on horizon
            drawRect(Color(0xFF00ACC1).copy(alpha = 0.35f), Offset(0f, horizonY - 18f), Size(w, 22f))
            val shimmerX = (w * 0.3f + sin(time * 1.4f) * 40f)
            drawRect(Color.White.copy(alpha = 0.22f), Offset(shimmerX, horizonY - 12f), Size(120f, 3f))
            for (i in 0..6) {
                val x = w * (i.toFloat() / 6f) + curveShift * 0.35f
                drawCircle(nearColor, 26f, Offset(x, horizonY - 14f))
            }
        }
        else -> {
            val nearPath = Path().apply {
                moveTo(0f, horizonY + 4f)
                for (i in 0..6) {
                    val x = w * (i.toFloat() / 6f) + curveShift * 0.35f
                    val peak = if (i % 2 == 1) 56f else 24f
                    lineTo(x, horizonY - peak)
                }
                lineTo(w, horizonY + 4f)
                close()
            }
            drawPath(nearPath, nearColor)
        }
    }
}

private fun DrawScope.drawRoadProp(
    prop: RoadProp,
    px: Float,
    py: Float,
    sc: Float,
    treeStyle: TreeStyle,
    nightFactor: Float,
    isSnow: Boolean,
    time: Float
) {
    if (sc < 0.05f) return
    when (prop.kind) {
        PropKind.TREE -> {
            val trunkW = 8f * sc
            val trunkH = 38f * sc
            drawRect(Color(0xFF4E342E), Offset(px - trunkW / 2f, py - trunkH), Size(trunkW, trunkH))
            when (treeStyle) {
                TreeStyle.PINE -> {
                    val foliage = if (isSnow) Color(0xFF2E5947) else Color(0xFF1F5E3B)
                    val p1 = Path().apply {
                        moveTo(px, py - 102f * sc)
                        lineTo(px - 28f * sc, py - 32f * sc)
                        lineTo(px + 28f * sc, py - 32f * sc)
                        close()
                    }
                    drawPath(p1, foliage)
                    if (isSnow) {
                        val cap = Path().apply {
                            moveTo(px, py - 102f * sc)
                            lineTo(px - 14f * sc, py - 70f * sc)
                            lineTo(px + 14f * sc, py - 70f * sc)
                            close()
                        }
                        drawPath(cap, Color.White.copy(alpha = 0.85f))
                    }
                }
                TreeStyle.PALM -> {
                    val leaf = Color(0xFF2E7D32)
                    for (a in listOf(-2.4f, -1.7f, -1.0f, -0.4f, 0.3f)) {
                        drawLine(leaf, Offset(px, py - 58f * sc), Offset(px + cos(a) * 38f * sc, py - 58f * sc + sin(a) * 24f * sc), strokeWidth = 5f * sc)
                    }
                }
                TreeStyle.CACTUS -> {
                    drawRoundRect(Color(0xFF3E7B42), Offset(px - 6f * sc, py - 56f * sc), Size(12f * sc, 56f * sc), CornerRadius(5f * sc, 5f * sc))
                }
                else -> {
                    drawCircle(Color(0xFF2D703A), 28f * sc, Offset(px, py - 54f * sc))
                    drawCircle(Color(0xFF3B8748), 20f * sc, Offset(px + 12f * sc, py - 62f * sc))
                }
            }
        }
        PropKind.LAMP -> {
            val h = 112f * sc
            val arm = if (prop.side < 0) 24f * sc else -24f * sc
            drawLine(Color(0xFF546E7A), Offset(px, py), Offset(px, py - h), strokeWidth = 4f * sc)
            drawLine(Color(0xFF546E7A), Offset(px, py - h), Offset(px + arm, py - h), strokeWidth = 3f * sc)
            drawCircle(Color(0xFFFFE082), 5f * sc, Offset(px + arm, py - h + 3f * sc))
            if (nightFactor > 0.25f) {
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.42f * nightFactor), 30f * sc, Offset(px + arm, py - h + 6f * sc))
            }
        }
        PropKind.KM_STONE -> {
            val sw = 34f * sc
            val sh = 38f * sc
            drawRoundRect(Color(0xFFF5F3ED), Offset(px - sw / 2f, py - sh), Size(sw, sh), CornerRadius(6f * sc, 6f * sc))
            drawRect(Color(0xFFFF9933), Offset(px - sw / 2f, py - sh), Size(sw, sh * 0.35f))
            if (sc > 0.28f) {
                sharedTextPaint.color = android.graphics.Color.rgb(20, 24, 30)
                sharedTextPaint.textSize = (8.5f * sc).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(prop.label, px, py - sh * 0.26f, sharedTextPaint)
            }
        }
        PropKind.SPEED_SIGN -> {
            val poleH = 74f * sc
            drawLine(Color(0xFF78909C), Offset(px, py), Offset(px, py - poleH), strokeWidth = 4f * sc)
            drawCircle(Color.White, 16f * sc, Offset(px, py - poleH))
            drawCircle(Color(0xFFD32F2F), 16f * sc, Offset(px, py - poleH), style = Stroke(width = 3.5f * sc))
            if (sc > 0.22f) {
                sharedTextPaint.color = android.graphics.Color.BLACK
                sharedTextPaint.textSize = (11f * sc).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(prop.label, px, py - poleH + 4f * sc, sharedTextPaint)
            }
        }
        PropKind.PYLON -> {
            val ph = 180f * sc
            drawLine(Color(0xFF546E7A), Offset(px - 20f * sc, py), Offset(px, py - ph), strokeWidth = 3f * sc)
            drawLine(Color(0xFF546E7A), Offset(px + 20f * sc, py), Offset(px, py - ph), strokeWidth = 3f * sc)
            drawLine(Color(0xFF546E7A), Offset(px - 36f * sc, py - ph * 0.72f), Offset(px + 36f * sc, py - ph * 0.72f), strokeWidth = 2.5f * sc)
            drawLine(Color(0xFF546E7A), Offset(px - 26f * sc, py - ph * 0.88f), Offset(px + 26f * sc, py - ph * 0.88f), strokeWidth = 2.5f * sc)
            // Faint sagged cable hint
            drawLine(Color(0xFF37474F).copy(alpha = 0.45f), Offset(px - 36f * sc, py - ph * 0.72f), Offset(px + 80f * sc, py - ph * 0.65f), strokeWidth = 1.5f)
        }
        PropKind.DHABA -> {
            // Iconic glowing Indian Highway Dhaba!
            val dw = 178f * sc
            val dh = 92f * sc
            val left = if (prop.side < 0) px - dw * 0.88f else px - dw * 0.12f
            // Building shell
            drawRoundRect(Color(0xFF5D4037), Offset(left, py - dh), Size(dw, dh), CornerRadius(6f * sc, 6f * sc))
            // Striped warm awning
            drawRect(Color(0xFFE65100), Offset(left - 8f * sc, py - dh * 0.72f), Size(dw + 16f * sc, 16f * sc))
            // Warm glowing front bay
            drawRect(Color(0xFFFFD54F).copy(alpha = 0.45f + nightFactor * 0.4f), Offset(left + 14f * sc, py - dh * 0.50f), Size(dw - 28f * sc, dh * 0.46f))
            // String fairy bulbs along roof
            for (b in 0..6) {
                val bx = left + 10f * sc + b * ((dw - 20f * sc) / 6f)
                val col = if (b % 2 == 0) Color(0xFFFFEB3B) else Color(0xFFFF5722)
                drawCircle(col, 3.8f * sc, Offset(bx, py - dh + 4f * sc))
                if (nightFactor > 0.25f) {
                    drawCircle(col.copy(alpha = 0.45f * nightFactor), 14f * sc, Offset(bx, py - dh + 4f * sc))
                }
            }
            if (sc > 0.14f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (12.5f * sc).coerceAtLeast(7.5f)
                drawContext.canvas.nativeCanvas.drawText(
                    prop.label.take(20),
                    left + dw / 2f,
                    py - dh - 6f * sc,
                    sharedTextPaint
                )
            }
        }
        PropKind.PETROL_PUMP -> {
            // Red/Blue Indian Petrol Station Canopy
            val pw = 166f * sc
            val ph = 112f * sc
            val left = if (prop.side < 0) px - pw * 0.85f else px - pw * 0.15f
            // Support pillars
            drawRect(Color(0xFFECEFF1), Offset(left + 20f * sc, py - ph), Size(10f * sc, ph))
            drawRect(Color(0xFFECEFF1), Offset(left + pw - 30f * sc, py - ph), Size(10f * sc, ph))
            // Bright canopy
            drawRoundRect(Color(0xFF0D47A1), Offset(left, py - ph - 22f * sc), Size(pw, 26f * sc), CornerRadius(5f * sc, 5f * sc))
            drawRect(Color(0xFFFF6F00), Offset(left, py - ph - 6f * sc), Size(pw, 8f * sc))
            // Fuel dispenser islands
            drawRoundRect(Color(0xFFD32F2F), Offset(left + pw * 0.30f, py - 34f * sc), Size(18f * sc, 34f * sc), CornerRadius(3f * sc, 3f * sc))
            drawRoundRect(Color(0xFFD32F2F), Offset(left + pw * 0.62f, py - 34f * sc), Size(18f * sc, 34f * sc), CornerRadius(3f * sc, 3f * sc))
            if (nightFactor > 0.2f) {
                drawRect(Color.White.copy(alpha = 0.22f * nightFactor), Offset(left + 8f * sc, py - ph), Size(pw - 16f * sc, ph))
            }
            if (sc > 0.16f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (11.5f * sc).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(prop.label, left + pw / 2f, py - ph - 9f * sc, sharedTextPaint)
            }
        }
        PropKind.TOLL_PLAZA -> {
            // Multi-lane NH FASTag Toll Plaza overhead gantry!
            val span = 390f * sc
            val topY = py - 154f * sc
            drawLine(Color(0xFF607D8B), Offset(px - span / 2f, py), Offset(px - span / 2f, topY), strokeWidth = 10f * sc)
            drawLine(Color(0xFF607D8B), Offset(px + span / 2f, py), Offset(px + span / 2f, topY), strokeWidth = 10f * sc)
            drawRect(Color(0xFF263238), Offset(px - span / 2f, topY - 34f * sc), Size(span, 34f * sc))
            drawRect(Color(0xFFFFB300), Offset(px - span / 2f, topY - 6f * sc), Size(span, 6f * sc))
            // Booth islands + red/white toll barrier arms
            for (b in listOf(-0.32f, 0.32f)) {
                val bx = px + span * b
                drawRoundRect(Color(0xFFCFD8DC), Offset(bx - 16f * sc, py - 58f * sc), Size(32f * sc, 58f * sc), CornerRadius(4f * sc, 4f * sc))
                drawLine(Color(0xFF4CAF50), Offset(bx, topY + 12f * sc), Offset(bx, topY + 24f * sc), strokeWidth = 6f * sc)
            }
            if (sc > 0.12f) {
                sharedTextPaint.color = android.graphics.Color.rgb(255, 213, 79)
                sharedTextPaint.textSize = (18f * sc).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText("FASTAG TOLL • KKS HIGHWAY", px, topY - 12f * sc, sharedTextPaint)
            }
        }
        PropKind.KARAN_WALL -> {
            // Roadside painted concrete wall reading "Creator Karan K Singh"
            val ww = 164f * sc
            val wh = 54f * sc
            val left = if (prop.side < 0) px - ww * 0.85f else px - ww * 0.15f
            drawRoundRect(Color(0xFFEDE7DC), Offset(left, py - wh), Size(ww, wh), CornerRadius(4f * sc, 4f * sc))
            drawRect(Color(0xFFFF9933), Offset(left, py - wh), Size(ww, 9f * sc))
            drawRect(Color(0xFF0E7C7B), Offset(left, py - 9f * sc), Size(ww, 9f * sc))
            if (sc > 0.16f) {
                sharedTextPaint.color = android.graphics.Color.rgb(22, 30, 42)
                sharedTextPaint.textSize = (13.5f * sc).coerceAtLeast(7.5f)
                drawContext.canvas.nativeCanvas.drawText(
                    "Creator Karan K Singh",
                    left + ww / 2f,
                    py - wh * 0.42f,
                    sharedTextPaint
                )
            }
        }
        PropKind.KARAN_BOARD -> {
            // Highway overhead green/saffron gantry board reading "Creator Karan K Singh"
            val span = 330f * sc
            val bh = 44f * sc
            val topY = py - 182f * sc
            drawLine(Color(0xFF607D8B), Offset(px - span / 2f, py), Offset(px - span / 2f, topY), strokeWidth = 8f * sc)
            drawLine(Color(0xFF607D8B), Offset(px + span / 2f, py), Offset(px + span / 2f, topY), strokeWidth = 8f * sc)
            drawRoundRect(Color(0xFF0E7C7B), Offset(px - span * 0.48f, topY - bh), Size(span * 0.96f, bh), CornerRadius(6f * sc, 6f * sc))
            drawRoundRect(Color(0xFFFF9933), Offset(px - span * 0.48f, topY - bh), Size(span * 0.96f, bh), CornerRadius(6f * sc, 6f * sc), style = Stroke(width = 3f * sc))
            if (sc > 0.12f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (19f * sc).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText(
                    "Creator Karan K Singh",
                    px,
                    topY - bh * 0.34f,
                    sharedTextPaint
                )
            }
        }
        PropKind.BUS_STOP -> {
            val bw = 116f * sc
            val bh = 80f * sc
            drawRect(Color(0xFF37474F), Offset(px - bw / 2f, py - bh), Size(bw, bh))
            drawRect(Color(0xFFFF9933), Offset(px - bw / 2f - 6f * sc, py - bh - 12f * sc), Size(bw + 12f * sc, 16f * sc))
            drawRoundRect(Color(0xFF10B981), Offset(px - 24f * sc, py - bh - 28f * sc), Size(48f * sc, 16f * sc), CornerRadius(4f * sc, 4f * sc))
            val bob = sin(time * 5f + prop.variant) * 2.5f * sc
            for (i in -1..1) {
                val ux = px + i * 22f * sc
                drawCircle(Color(0xFFFFCC80), 6f * sc, Offset(ux, py - 38f * sc + bob))
                drawRoundRect(if (i == 0) Color(0xFFE53935) else Color(0xFF14B8A6), Offset(ux - 6f * sc, py - 30f * sc + bob), Size(12f * sc, 24f * sc), CornerRadius(3f * sc, 3f * sc))
            }
            if (sc > 0.18f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (11f * sc).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText("BUS STOP", px, py - bh - 16f * sc, sharedTextPaint)
                sharedTextPaint.textSize = (10f * sc).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(prop.label.take(18), px, py - bh * 0.65f, sharedTextPaint)
            }
        }
    }
}

private fun DrawScope.drawCockpitOverlay(
    w: Float,
    h: Float,
    vehicleName: String,
    routeTitle: String,
    speedKmh: Int,
    topSpeedKmh: Float,
    rpmFraction: Float,
    gearLabel: String,
    enabledDecor: Set<String>,
    wipersActive: Boolean,
    wipersPhase: Float,
    isRain: Boolean,
    steeringAngle: Float,
    leftInd: Boolean,
    rightInd: Boolean,
    highBeam: Boolean,
    rearTraffic: List<TrafficVehicle>,
    playerZ: Float,
    time: Float,
    nightFactor: Float
) {
    // Raindrops clinging to windshield glass
    if (isRain) {
        val dropAlpha = if (wipersActive) 0.22f else 0.45f
        for (i in 0 until 24) {
            val dx = ((i * 73.1f + 11f) % 90f + 5f) / 100f * w
            val dy = ((i * 41.9f + time * 14f) % 58f + 12f) / 100f * h
            drawCircle(Color(0xFFE0F7FA).copy(alpha = dropAlpha), 3.2f, Offset(dx, dy))
        }
    }

    // Windshield top visor frame
    drawRect(Color(0xFF0E131B), Offset(0f, 0f), Size(w, h * 0.10f))
    if ("marigold" in enabledDecor) {
        val count = 14
        for (i in 0 until count) {
            val t = i.toFloat() / (count - 1)
            val gx = w * 0.08f + t * w * 0.84f
            val gy = h * 0.10f + sin(t * PI.toFloat()) * 22f
            drawCircle(if (i % 2 == 0) Color(0xFFFF9933) else Color(0xFFF2B705), 9f, Offset(gx, gy))
        }
    }
    // Hanging swinging dashboard pendant
    val sway = sin(time * 2.6f - steeringAngle * 0.04f) * 14f
    drawLine(Color(0xFFF2B705), Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f + sway, h * 0.22f), strokeWidth = 2.5f)
    drawCircle(Color(0xFFFF9933), 9f, Offset(w * 0.50f + sway, h * 0.23f))

    // Side pillars
    drawRect(Color(0xFF10161F), Offset(0f, 0f), Size(w * 0.04f, h))
    drawRect(Color(0xFF10161F), Offset(w * 0.96f, 0f), Size(w * 0.04f, h))

    // LIVE Side Rear-View Mirrors!
    val mirrorW = (w * 0.10f).coerceIn(72f, 118f)
    val mirrorH = (h * 0.23f).coerceIn(82f, 132f)
    drawRearViewMirror(
        x = w * 0.045f,
        y = h * 0.20f,
        mw = mirrorW,
        mh = mirrorH,
        isLeft = true,
        rearTraffic = rearTraffic,
        playerZ = playerZ,
        nightFactor = nightFactor
    )
    drawRearViewMirror(
        x = w * 0.955f - mirrorW,
        y = h * 0.20f,
        mw = mirrorW,
        mh = mirrorH,
        isLeft = false,
        rearTraffic = rearTraffic,
        playerZ = playerZ,
        nightFactor = nightFactor
    )

    // Animated windshield wipers
    if (wipersActive) {
        val sweep = sin(wipersPhase) * 0.95f
        for (pivotX in listOf(w * 0.30f, w * 0.72f)) {
            val tipX = pivotX + sin(sweep) * w * 0.22f
            val tipY = h * 0.70f - cos(sweep) * h * 0.28f
            drawLine(Color(0xFF15191F), Offset(pivotX, h * 0.73f), Offset(tipX, tipY), strokeWidth = 8f)
        }
    }

    // Contoured 3D Dashboard hood
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF232C3A), Color(0xFF0A0E14)), h * 0.70f, h),
        topLeft = Offset(0f, h * 0.70f),
        size = Size(w, h * 0.30f)
    )
    drawRect(Color(0xFFFF9933), Offset(0f, h * 0.70f), Size(w, 4f))

    // Small brass dashboard idol silhouette
    val idolX = w * 0.26f
    drawRoundRect(Color(0xFF3E2723), Offset(idolX - 18f, h * 0.68f), Size(36f, 10f), CornerRadius(3f, 3f))
    drawCircle(Color(0xFFF2B705), 11f, Offset(idolX, h * 0.655f))
    drawCircle(Color(0xFFFFB300), 6f, Offset(idolX, h * 0.630f))

    // Analog Speedometer & RPM Gauges
    val gaugeR = (h * 0.095f).coerceIn(32f, 52f)
    val gaugeY = h * 0.855f
    drawAnalogGauge(
        cx = w * 0.34f,
        cy = gaugeY,
        r = gaugeR,
        fraction = (speedKmh / topSpeedKmh.coerceAtLeast(40f)).coerceIn(0f, 1f),
        valueText = "$speedKmh",
        label = "KM/H",
        accent = Color(0xFFFF9933)
    )
    drawAnalogGauge(
        cx = w * 0.66f,
        cy = gaugeY,
        r = gaugeR,
        fraction = rpmFraction.coerceIn(0f, 1f),
        valueText = gearLabel,
        label = "RPM",
        accent = Color(0xFF42F5E0)
    )

    // Blinking green dashboard indicator arrows + high beam icon
    val arrowY = h * 0.745f
    val leftArrowCol = if (leftInd) Color(0xFF00E676) else Color(0xFF1F332B)
    val rightArrowCol = if (rightInd) Color(0xFF00E676) else Color(0xFF1F332B)
    val leftArr = Path().apply {
        moveTo(w * 0.42f, arrowY)
        lineTo(w * 0.435f, arrowY - 9f)
        lineTo(w * 0.435f, arrowY + 9f)
        close()
    }
    val rightArr = Path().apply {
        moveTo(w * 0.58f, arrowY)
        lineTo(w * 0.565f, arrowY - 9f)
        lineTo(w * 0.565f, arrowY + 9f)
        close()
    }
    drawPath(leftArr, leftArrowCol)
    drawPath(rightArr, rightArrowCol)
    if (highBeam) {
        drawCircle(Color(0xFF2979FF), 7f, Offset(w * 0.50f, arrowY))
    }

    sharedTextPaint.color = android.graphics.Color.rgb(242, 183, 5)
    sharedTextPaint.textSize = 14f
    drawContext.canvas.nativeCanvas.drawText(
        "$vehicleName  •  $routeTitle",
        w / 2f,
        h * 0.795f,
        sharedTextPaint
    )

    // Animated steering wheel (Indian RHD)
    val wheelX = w * 0.50f
    val wheelY = h * 0.94f
    val wheelR = (w * 0.12f).coerceIn(54f, 102f)
    drawCircle(Color(0xFF1F2733), wheelR, Offset(wheelX, wheelY), style = Stroke(width = 16f))
    val rad = steeringAngle * (PI.toFloat() / 180f)
    drawLine(Color(0xFF2E3A4A), Offset(wheelX, wheelY), Offset(wheelX + cos(rad) * wheelR, wheelY + sin(rad) * wheelR), strokeWidth = 9f)
    drawLine(Color(0xFF2E3A4A), Offset(wheelX, wheelY), Offset(wheelX - cos(rad) * wheelR, wheelY - sin(rad) * wheelR), strokeWidth = 9f)
    drawCircle(Color(0xFFFF9933), 16f, Offset(wheelX, wheelY))
}

private fun DrawScope.drawAnalogGauge(
    cx: Float,
    cy: Float,
    r: Float,
    fraction: Float,
    valueText: String,
    label: String,
    accent: Color
) {
    drawCircle(Color(0xFF0A0F17), r, Offset(cx, cy))
    drawCircle(accent.copy(alpha = 0.75f), r, Offset(cx, cy), style = Stroke(width = 3f))
    val startRad = 135f * (PI.toFloat() / 180f)
    val sweepRad = 270f * (PI.toFloat() / 180f)
    val needleRad = startRad + sweepRad * fraction
    // Tick marks
    for (t in 0..8) {
        val a = startRad + sweepRad * (t / 8f)
        drawLine(
            color = if (t >= 7) Color(0xFFFF5252) else Color.White.copy(alpha = 0.65f),
            start = Offset(cx + cos(a) * (r * 0.72f), cy + sin(a) * (r * 0.72f)),
            end = Offset(cx + cos(a) * (r * 0.90f), cy + sin(a) * (r * 0.90f)),
            strokeWidth = 2f
        )
    }
    // Needle
    drawLine(
        color = Color(0xFFFF3D00),
        start = Offset(cx, cy),
        end = Offset(cx + cos(needleRad) * (r * 0.76f), cy + sin(needleRad) * (r * 0.76f)),
        strokeWidth = 3.5f
    )
    drawCircle(Color.White, 4f, Offset(cx, cy))
    sharedTextPaint.color = android.graphics.Color.WHITE
    sharedTextPaint.textSize = (r * 0.36f).coerceAtLeast(10f)
    drawContext.canvas.nativeCanvas.drawText(valueText, cx, cy + r * 0.56f, sharedTextPaint)
    sharedTextPaint.color = android.graphics.Color.LTGRAY
    sharedTextPaint.textSize = (r * 0.22f).coerceAtLeast(8f)
    drawContext.canvas.nativeCanvas.drawText(label, cx, cy - r * 0.28f, sharedTextPaint)
}

private fun DrawScope.drawRearViewMirror(
    x: Float,
    y: Float,
    mw: Float,
    mh: Float,
    isLeft: Boolean,
    rearTraffic: List<TrafficVehicle>,
    playerZ: Float,
    nightFactor: Float
) {
    // Mirror housing + chrome trim
    drawRoundRect(Color(0xFF0A0F15), Offset(x - 4f, y - 4f), Size(mw + 8f, mh + 8f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF455A64), Offset(x - 4f, y - 4f), Size(mw + 8f, mh + 8f), CornerRadius(12f, 12f), style = Stroke(width = 2f))

    clipRect(left = x, top = y, right = x + mw, bottom = y + mh) {
        // Sky inside mirror
        drawRect(
            color = lerp(Color(0xFF5D9AC4), Color(0xFF0C1526), nightFactor * 0.85f),
            topLeft = Offset(x, y),
            size = Size(mw, mh * 0.45f)
        )
        // Road asphalt strip inside mirror
        drawRect(
            color = lerp(Color(0xFF39424B), Color(0xFF10161F), nightFactor * 0.7f),
            topLeft = Offset(x, y + mh * 0.45f),
            size = Size(mw, mh * 0.55f)
        )
        val laneFilter: (Float) -> Boolean = if (isLeft) ({ it <= 0.15f }) else ({ it >= -0.15f })
        for (tv in rearTraffic.filter { laneFilter(it.laneOffset) }.take(3)) {
            val dist = abs(playerZ - tv.zMeters).coerceIn(4f, 95f)
            val norm = 1f - (dist / 95f)
            val vy = y + mh * (0.48f + norm * 0.42f)
            val vx = x + mw * (0.5f + tv.laneOffset * 0.25f)
            val vw = (10f + norm * 24f)
            val vh = (8f + norm * 20f)
            drawRoundRect(tv.bodyColor, Offset(vx - vw / 2f, vy - vh), Size(vw, vh), CornerRadius(3f, 3f))
            // Miniature approaching headlights!
            drawCircle(Color(0xFFFFF59D), (2f + norm * 2.5f), Offset(vx - vw * 0.30f, vy - vh * 0.35f))
            drawCircle(Color(0xFFFFF59D), (2f + norm * 2.5f), Offset(vx + vw * 0.30f, vy - vh * 0.35f))
        }
    }
}
