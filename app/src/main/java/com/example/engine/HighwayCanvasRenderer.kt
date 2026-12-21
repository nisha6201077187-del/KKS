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
        // Touch frameTick so Compose redraws smoothly each frame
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

        // 1. Sky gradient
        val skyTopDay = if (isRain || isFog) Color(0xFF4F6272) else if (isSnow) Color(0xFF6B86A0) else Color(0xFF1D6FA5)
        val skyBotDay = if (isRain || isFog) Color(0xFF8C9EAE) else if (isSnow) Color(0xFFCDE0F0) else Color(0xFF8AD4F5)
        val skyTop = lerp(lerp(skyTopDay, Color(0xFF4A2545), sunsetFactor), Color(0xFF070C18), nightFactor)
        val skyBot = lerp(lerp(skyBotDay, Color(0xFFFF8C42), sunsetFactor), Color(0xFF14213D), nightFactor)
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBot), 0f, horizonY + 12f),
            size = Size(w, horizonY + 12f)
        )

        // 2. Stars at night
        if (nightFactor > 0.35f) {
            for (i in 0 until 42) {
                val sx = ((i * 97.3f + 13f) % 100f) / 100f * w
                val sy = ((i * 53.7f + 7f) % 100f) / 100f * (horizonY * 0.72f)
                val tw = 0.55f + 0.45f * sin(engine.elapsedTime * 2.5f + i)
                drawCircle(Color.White.copy(alpha = nightFactor * tw * 0.85f), 1.8f + (i % 2), Offset(sx, sy))
            }
        }

        // 3. Sun / Moon
        val orbX = w * (0.28f + (engine.dayPhase * 0.55f))
        val orbY = horizonY * (0.34f + sunsetFactor * 0.44f)
        val orbColor = when {
            nightFactor > 0.6f -> Color(0xFFF5F3E7)
            sunsetFactor > 0.2f -> Color(0xFFFFB74D)
            else -> Color(0xFFFFEE93)
        }
        drawCircle(orbColor.copy(alpha = 0.24f), 64f, Offset(orbX, orbY))
        drawCircle(orbColor, 28f, Offset(orbX, orbY))

        // 4. Parallax State Backdrop Hills & Landmarks
        val curveShift = -engine.roadCurveAt(engine.playerZ) * 90f
        drawStateBackdrop(
            w = w,
            horizonY = horizonY,
            curveShift = curveShift,
            landmark = route.landmark,
            farColor = lerp(route.farHillColor, Color(0xFF141E2B), nightFactor * 0.75f),
            nearColor = lerp(route.hillColor, Color(0xFF0E1621), nightFactor * 0.75f),
            isSnow = isSnow || route.allowSnow
        )

        // 5. Pseudo-3D Road Strips
        val stripCount = 78
        val maxDist = 260f
        val playerCurve = engine.roadCurveAt(engine.playerZ)
        var xBase = w / 2f + engine.shakeOffset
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
                if (isRain) lerp(roadBase, Color(0xFF1F2B38), 0.35f) else roadBase,
                Color(0xFF0D1219),
                nightFactor * 0.6f
            )
            val roadPath = Path().apply {
                moveTo(left1, yTop); lineTo(right1, yTop)
                lineTo(right0, yBot); lineTo(left0, yBot); close()
            }
            drawPath(roadPath, roadCol)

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
                    drawPath(linePath, Color(0xFFF5F3ED).copy(alpha = 0.85f - nightFactor * 0.2f))
                }
            }
        }

        // 6. Headlight light cones across asphalt at night/fog/rain
        if (engine.lightsMasterOn && ("headlights" in enabledLights || "fog_lamps" in enabledLights) &&
            (nightFactor > 0.2f || isFog || isRain)
        ) {
            val coneAlpha = (nightFactor * 0.34f + (if (isFog) 0.14f else 0f)).coerceAtMost(0.45f)
            val coneColor = if ("fog_lamps" in enabledLights) Color(0xFFFFD54F) else Color(0xFFFFF5CC)
            val leftBeam = Path().apply {
                moveTo(w * 0.42f, h * 0.88f)
                lineTo(w * 0.12f, horizonY + 18f)
                lineTo(w * 0.50f, horizonY + 18f)
                close()
            }
            val rightBeam = Path().apply {
                moveTo(w * 0.58f, h * 0.88f)
                lineTo(w * 0.50f, horizonY + 18f)
                lineTo(w * 0.88f, horizonY + 18f)
                close()
            }
            drawPath(leftBeam, coneColor.copy(alpha = coneAlpha))
            drawPath(rightBeam, coneColor.copy(alpha = coneAlpha))
        }

        // 7. Collect & depth-sort all visible props, traffic, and multiplayer convoys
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
                        honking = tv.honkYieldTimer > 2.0f
                    )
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
                        honking = rp.honking
                    )
                })
            }
        }

        drawList.sortByDescending { it.zRel }
        for (item in drawList) item.draw(this)

        // 8. Rain / Snow / Fog overlays
        if (isFog) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFB8C7D4).copy(alpha = 0.25f),
                        Color(0xFFCAD6E0).copy(alpha = 0.45f),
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
                    color = Color(0xFFD6EFFF).copy(alpha = 0.55f),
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

        // 9. Player vehicle (Chase 3D) or Cockpit Windshield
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
                time = engine.elapsedTime
            )
        } else {
            drawCockpitOverlay(
                w = w,
                h = h,
                vehicleName = engine.vehicle.name,
                routeTitle = engine.route.routeTitle,
                enabledDecor = enabledDecor,
                wipersActive = engine.wipersActive,
                wipersPhase = engine.wipersPhase,
                steeringAngle = engine.steeringInput * 36f
            )
        }

        // 10. Bump flash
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
    isSnow: Boolean
) {
    // Far range
    val farPath = Path().apply {
        moveTo(0f, horizonY + 4f)
        val steps = 8
        for (i in 0..steps) {
            val x = w * (i.toFloat() / steps)
            val peak = when (landmark) {
                LandmarkStyle.SNOW_PEAKS -> (if (i % 2 == 0) 95f else 48f)
                LandmarkStyle.DESERT_DUNES -> (if (i % 2 == 0) 42f else 22f)
                LandmarkStyle.CITY_SKYLINE -> 34f
                else -> (if (i % 2 == 0) 68f else 36f)
            }
            lineTo(x + (curveShift * 0.18f), horizonY - peak - sin(i * 1.3f) * 18f)
        }
        lineTo(w, horizonY + 4f)
        close()
    }
    drawPath(farPath, farColor)

    // Snow caps
    if (isSnow && landmark == LandmarkStyle.SNOW_PEAKS) {
        val steps = 8
        for (i in 0..steps step 2) {
            val px = w * (i.toFloat() / steps) + curveShift * 0.18f
            val py = horizonY - 95f - sin(i * 1.3f) * 18f
            val cap = Path().apply {
                moveTo(px, py)
                lineTo(px - 28f, py + 34f)
                lineTo(px + 28f, py + 34f)
                close()
            }
            drawPath(cap, Color.White.copy(alpha = 0.78f))
        }
    }

    // Iconic silhouette landmarks
    val lx = w * 0.54f + curveShift * 0.35f
    when (landmark) {
        LandmarkStyle.FORT_DOME -> {
            drawOval(nearColor, Offset(lx - 44f, horizonY - 76f), Size(88f, 64f))
            drawRect(nearColor, Offset(lx - 72f, horizonY - 36f), Size(144f, 40f))
            drawRect(nearColor, Offset(lx - 86f, horizonY - 72f), Size(12f, 76f))
            drawRect(nearColor, Offset(lx + 74f, horizonY - 72f), Size(12f, 76f))
        }
        LandmarkStyle.CITY_SKYLINE -> {
            val heights = listOf(46f, 88f, 64f, 112f, 74f, 96f, 52f)
            heights.forEachIndexed { idx, bh ->
                drawRect(nearColor, Offset(lx - 140f + idx * 42f, horizonY - bh), Size(32f, bh + 4f))
            }
        }
        LandmarkStyle.BRIDGE_ARCH -> {
            val bridge = Path().apply {
                moveTo(w * 0.12f, horizonY)
                quadraticTo(lx, horizonY - 95f, w * 0.88f, horizonY)
            }
            drawPath(bridge, nearColor, style = Stroke(width = 8f))
            for (i in 1..7) {
                val tx = w * (0.12f + i * 0.095f)
                drawLine(nearColor, Offset(tx, horizonY), Offset(tx, horizonY - 58f), strokeWidth = 3f)
            }
        }
        LandmarkStyle.TEMPLE_TOWER -> {
            val gopuram = Path().apply {
                moveTo(lx - 34f, horizonY)
                lineTo(lx - 14f, horizonY - 92f)
                lineTo(lx + 14f, horizonY - 92f)
                lineTo(lx + 34f, horizonY)
                close()
            }
            drawPath(gopuram, nearColor)
        }
        else -> {
            val nearPath = Path().apply {
                moveTo(0f, horizonY + 4f)
                for (i in 0..6) {
                    val x = w * (i.toFloat() / 6f) + curveShift * 0.35f
                    val peak = if (i % 2 == 1) 52f else 24f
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
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.38f * nightFactor), 26f * sc, Offset(px + arm, py - h + 6f * sc))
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
            val bw = 112f * sc
            val bh = 78f * sc
            drawRect(Color(0xFF37474F), Offset(px - bw / 2f, py - bh), Size(bw, bh))
            drawRect(Color(0xFFFF9933), Offset(px - bw / 2f - 6f * sc, py - bh - 12f * sc), Size(bw + 12f * sc, 16f * sc))
            // Glowing bus stop badge
            drawRoundRect(Color(0xFF10B981), Offset(px - 22f * sc, py - bh - 28f * sc), Size(44f * sc, 16f * sc), CornerRadius(4f * sc, 4f * sc))
            // Waiting passenger silhouettes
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
    enabledDecor: Set<String>,
    wipersActive: Boolean,
    wipersPhase: Float,
    steeringAngle: Float
) {
    // Windshield top visor frame + glowing destination tint
    drawRect(Color(0xFF0E131B), Offset(0f, 0f), Size(w, h * 0.10f))
    if ("marigold" in enabledDecor) {
        val count = 14
        for (i in 0 until count) {
            val t = i.toFloat() / (count - 1)
            val gx = w * 0.08f + t * w * 0.84f
            val gy = h * 0.10f + sin(t * PI.toFloat()) * 24f
            drawCircle(if (i % 2 == 0) Color(0xFFFF9933) else Color(0xFFF2B705), 10f, Offset(gx, gy))
        }
    }
    // Side pillars
    drawRect(Color(0xFF10161F), Offset(0f, 0f), Size(w * 0.04f, h))
    drawRect(Color(0xFF10161F), Offset(w * 0.96f, 0f), Size(w * 0.04f, h))

    // Animated windshield wipers
    if (wipersActive) {
        val sweep = sin(wipersPhase) * 0.95f
        for (pivotX in listOf(w * 0.30f, w * 0.72f)) {
            val tipX = pivotX + sin(sweep) * w * 0.22f
            val tipY = h * 0.70f - cos(sweep) * h * 0.28f
            drawLine(Color(0xFF15191F), Offset(pivotX, h * 0.73f), Offset(tipX, tipY), strokeWidth = 8f)
        }
    }

    // Dashboard hood
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF1C2430), Color(0xFF0C1016)), h * 0.72f, h),
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f)
    )
    drawRect(Color(0xFFFF9933), Offset(0f, h * 0.72f), Size(w, 4f))

    sharedTextPaint.color = android.graphics.Color.rgb(242, 183, 5)
    sharedTextPaint.textSize = 16f
    drawContext.canvas.nativeCanvas.drawText(
        "$vehicleName  •  $routeTitle",
        w / 2f,
        h * 0.76f,
        sharedTextPaint
    )

    // Animated steering wheel on right (Indian RHD!)
    val wheelX = w * 0.50f
    val wheelY = h * 0.92f
    val wheelR = (w * 0.14f).coerceIn(60f, 115f)
    drawCircle(Color(0xFF202833), wheelR, Offset(wheelX, wheelY), style = Stroke(width = 18f))
    val rad = steeringAngle * (PI.toFloat() / 180f)
    drawLine(Color(0xFF2E3A4A), Offset(wheelX, wheelY), Offset(wheelX + cos(rad) * wheelR, wheelY + sin(rad) * wheelR), strokeWidth = 10f)
    drawLine(Color(0xFF2E3A4A), Offset(wheelX, wheelY), Offset(wheelX - cos(rad) * wheelR, wheelY - sin(rad) * wheelR), strokeWidth = 10f)
    drawCircle(Color(0xFFFF9933), 18f, Offset(wheelX, wheelY))
}
