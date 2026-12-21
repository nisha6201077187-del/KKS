package com.example.engine

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.VehicleKind
import com.example.model.VehicleSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

internal val sharedTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
}

private fun darken(color: Color, factor: Float = 0.72f): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

private fun lighten(color: Color, factor: Float = 1.24f): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

fun DrawScope.drawTrafficVehicle(
    cx: Float,
    baseY: Float,
    scale: Float,
    kind: TrafficKind,
    bodyColor: Color,
    stripeColor: Color,
    liveryName: String,
    nightFactor: Float,
    time: Float,
    tagName: String? = null,
    honking: Boolean = false,
    wheelSpin: Float = 0f
) {
    if (scale < 0.04f) return
    val vanishX = size.width / 2f
    // Side extrusion pulls inward toward the road vanishing center for genuine 3D feel
    val sideRatio = ((vanishX - cx) / (size.width * 0.5f)).coerceIn(-1f, 1f)
    val shadowW = when (kind) {
        TrafficKind.BUS -> 118f * scale
        TrafficKind.TRACTOR -> 98f * scale
        TrafficKind.CAR -> 78f * scale
        TrafficKind.AUTO -> 56f * scale
    }
    drawOval(
        color = Color.Black.copy(alpha = 0.44f),
        topLeft = Offset(cx - shadowW * 0.56f, baseY - 6f * scale),
        size = Size(shadowW * 1.12f, 15f * scale)
    )

    if (honking) {
        val pulse = (sin(time * 24f) * 0.5f + 0.5f)
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.35f * (1f - pulse)),
            radius = shadowW * (0.65f + pulse * 0.4f),
            center = Offset(cx, baseY - 40f * scale),
            style = Stroke(width = 3f * scale)
        )
    }

    val darkBody = darken(bodyColor, 0.68f)
    val topBody = lighten(bodyColor, 1.16f)

    when (kind) {
        TrafficKind.BUS -> {
            val w = 104f * scale
            val h = 114f * scale
            val left = cx - w / 2f
            val top = baseY - h
            val depthX = sideRatio * 28f * scale
            val depthY = -18f * scale

            // 3D Extruded Side Wall
            if (abs(depthX) > 2f * scale) {
                val sideEdgeX = if (depthX > 0f) left + w else left
                val sideWall = Path().apply {
                    moveTo(sideEdgeX, top + 6f * scale)
                    lineTo(sideEdgeX + depthX, top + 6f * scale + depthY)
                    lineTo(sideEdgeX + depthX, baseY - 12f * scale + depthY * 0.55f)
                    lineTo(sideEdgeX, baseY - 12f * scale)
                    close()
                }
                drawPath(sideWall, darkBody)
                // Side tinted passenger windows along depth
                val winSide = Path().apply {
                    moveTo(sideEdgeX + depthX * 0.14f, top + 16f * scale + depthY * 0.14f)
                    lineTo(sideEdgeX + depthX * 0.88f, top + 16f * scale + depthY * 0.88f)
                    lineTo(sideEdgeX + depthX * 0.88f, top + 44f * scale + depthY * 0.78f)
                    lineTo(sideEdgeX + depthX * 0.14f, top + 44f * scale + depthY * 0.14f)
                    close()
                }
                drawPath(winSide, if (nightFactor > 0.35f) Color(0xFFFFD88A).copy(alpha = 0.55f) else Color(0xFF172736))
                // Side stripe
                val stripeSide = Path().apply {
                    moveTo(sideEdgeX, top + h * 0.48f)
                    lineTo(sideEdgeX + depthX, top + h * 0.48f + depthY * 0.7f)
                    lineTo(sideEdgeX + depthX, top + h * 0.60f + depthY * 0.64f)
                    lineTo(sideEdgeX, top + h * 0.60f)
                    close()
                }
                drawPath(stripeSide, darken(stripeColor, 0.85f))
            }

            // 3D Roof crown + AC unit
            val roofPath = Path().apply {
                moveTo(left + 6f * scale, top + 4f * scale)
                lineTo(left + 6f * scale + depthX * 0.75f, top + depthY * 0.75f)
                lineTo(left + w - 6f * scale + depthX * 0.75f, top + depthY * 0.75f)
                lineTo(left + w - 6f * scale, top + 4f * scale)
                close()
            }
            drawPath(roofPath, topBody)
            drawRoundRect(
                color = Color(0xFFE6ECF2),
                topLeft = Offset(cx - 20f * scale + depthX * 0.35f, top - 11f * scale),
                size = Size(40f * scale, 10f * scale),
                cornerRadius = CornerRadius(4f * scale, 4f * scale)
            )

            // Main shaded rear body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(topBody, bodyColor, darkBody),
                    startY = top,
                    endY = baseY - 10f * scale
                ),
                topLeft = Offset(left, top),
                size = Size(w, h - 10f * scale),
                cornerRadius = CornerRadius(12f * scale, 12f * scale)
            )
            // Stripe livery band showing KARAN SINGH
            drawRect(
                color = stripeColor,
                topLeft = Offset(left + 4f * scale, top + h * 0.46f),
                size = Size(w - 8f * scale, h * 0.16f)
            )
            // Rear glass + specular sheen
            drawRoundRect(
                color = if (nightFactor > 0.4f) Color(0xFFFFE59E).copy(alpha = 0.58f) else Color(0xFF1A2B3C),
                topLeft = Offset(left + 10f * scale, top + 14f * scale),
                size = Size(w - 20f * scale, h * 0.25f),
                cornerRadius = CornerRadius(6f * scale, 6f * scale)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.18f),
                start = Offset(left + 18f * scale, top + 18f * scale),
                end = Offset(left + 42f * scale, top + 14f * scale + h * 0.22f),
                strokeWidth = 6f * scale
            )

            // Rear wheels with rotating tread ticks
            drawWheelBox(left + 7f * scale, baseY - 15f * scale, 19f * scale, 15f * scale, wheelSpin, scale)
            drawWheelBox(left + w - 26f * scale, baseY - 15f * scale, 19f * scale, 15f * scale, wheelSpin, scale)

            // License plate
            drawRoundRect(Color(0xFFFFC107), Offset(cx - 14f * scale, baseY - 25f * scale), Size(28f * scale, 8f * scale), CornerRadius(2f * scale, 2f * scale))

            // LED roof marker lights
            val ledColors = listOf(Color(0xFFFF9933), Color(0xFFFFFFFF), Color(0xFF42F5E0), Color(0xFFFFD54F), Color(0xFFFF9933))
            ledColors.forEachIndexed { idx, c ->
                val lx = left + 16f * scale + idx * ((w - 32f * scale) / 4f)
                drawCircle(c, radius = 3.2f * scale, center = Offset(lx, top + 7f * scale))
            }
            // Tail lights + night glow
            drawRoundRect(Color(0xFFFF1744), Offset(left + 8f * scale, baseY - 30f * scale), Size(18f * scale, 8f * scale), CornerRadius(3f * scale, 3f * scale))
            drawRoundRect(Color(0xFFFF1744), Offset(left + w - 26f * scale, baseY - 30f * scale), Size(18f * scale, 8f * scale), CornerRadius(3f * scale, 3f * scale))
            if (nightFactor > 0.25f) {
                drawCircle(Color(0xFFFF1744).copy(alpha = 0.45f * nightFactor), 18f * scale, Offset(left + 17f * scale, baseY - 26f * scale))
                drawCircle(Color(0xFFFF1744).copy(alpha = 0.45f * nightFactor), 18f * scale, Offset(left + w - 17f * scale, baseY - 26f * scale))
            }
            // Livery text
            if (scale > 0.24f) {
                sharedTextPaint.color = android.graphics.Color.rgb(16, 20, 26)
                sharedTextPaint.textSize = (11.5f * scale).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText(
                    liveryName,
                    cx,
                    top + h * 0.57f,
                    sharedTextPaint
                )
            }
        }
        TrafficKind.CAR -> {
            val w = 74f * scale
            val h = 50f * scale
            val left = cx - w / 2f
            val top = baseY - h
            val depthX = sideRatio * 20f * scale
            val depthY = -12f * scale

            // 3D Extruded Side Quarter Panel
            if (abs(depthX) > 2f * scale) {
                val edgeX = if (depthX > 0f) left + w else left
                val side = Path().apply {
                    moveTo(edgeX, top + h * 0.34f)
                    lineTo(edgeX + depthX, top + h * 0.34f + depthY)
                    lineTo(edgeX + depthX, baseY - 10f * scale + depthY * 0.55f)
                    lineTo(edgeX, baseY - 10f * scale)
                    close()
                }
                drawPath(side, darkBody)
                val sideGlass = Path().apply {
                    moveTo(edgeX + depthX * 0.1f, top + h * 0.08f)
                    lineTo(edgeX + depthX * 0.78f, top + h * 0.08f + depthY * 0.72f)
                    lineTo(edgeX + depthX * 0.88f, top + h * 0.35f + depthY * 0.72f)
                    lineTo(edgeX, top + h * 0.35f)
                    close()
                }
                drawPath(sideGlass, Color(0xFF1A2B3C))
            }

            // Lower shaded body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topBody, bodyColor, darkBody), top + h * 0.32f, baseY - 8f * scale),
                topLeft = Offset(left, top + h * 0.34f),
                size = Size(w, h * 0.54f),
                cornerRadius = CornerRadius(10f * scale, 10f * scale)
            )
            // Cabin
            val cabin = Path().apply {
                moveTo(left + w * 0.12f, top + h * 0.36f)
                lineTo(left + w * 0.23f, top)
                lineTo(left + w * 0.77f, top)
                lineTo(left + w * 0.88f, top + h * 0.36f)
                close()
            }
            drawPath(cabin, topBody)
            drawRoundRect(Color(0xFF1A2B3C), Offset(left + w * 0.23f, top + 5f * scale), Size(w * 0.54f, h * 0.26f), CornerRadius(4f * scale, 4f * scale))
            drawLine(Color.White.copy(alpha = 0.20f), Offset(left + w * 0.28f, top + 7f * scale), Offset(left + w * 0.42f, top + h * 0.29f), strokeWidth = 4f * scale)
            // Side stripe + KARAN decal
            drawRect(stripeColor, Offset(left + 4f * scale, top + h * 0.58f), Size(w - 8f * scale, 9f * scale))
            // Wheels with spin ticks
            drawWheelBox(left + 6f * scale, baseY - 12f * scale, 14f * scale, 12f * scale, wheelSpin, scale)
            drawWheelBox(left + w - 20f * scale, baseY - 12f * scale, 14f * scale, 12f * scale, wheelSpin, scale)
            // Tail lights + glow
            drawRect(Color(0xFFFF1744), Offset(left + 5f * scale, top + h * 0.43f), Size(12f * scale, 6f * scale))
            drawRect(Color(0xFFFF1744), Offset(left + w - 17f * scale, top + h * 0.43f), Size(12f * scale, 6f * scale))
            if (nightFactor > 0.25f) {
                drawCircle(Color(0xFFFF1744).copy(alpha = 0.38f * nightFactor), 14f * scale, Offset(left + 11f * scale, top + h * 0.46f))
                drawCircle(Color(0xFFFF1744).copy(alpha = 0.38f * nightFactor), 14f * scale, Offset(left + w - 11f * scale, top + h * 0.46f))
            }
            // License plate
            drawRoundRect(Color(0xFFF8F9FA), Offset(cx - 10f * scale, baseY - 18f * scale), Size(20f * scale, 6f * scale), CornerRadius(2f * scale, 2f * scale))

            if (scale > 0.28f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (8.8f * scale).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(
                    liveryName,
                    cx,
                    top + h * 0.72f,
                    sharedTextPaint
                )
            }
        }
        TrafficKind.TRACTOR -> {
            val w = 86f * scale
            val h = 78f * scale
            val left = cx - w / 2f
            val top = baseY - h
            val depthX = sideRatio * 24f * scale
            val depthY = -14f * scale

            // 3D Extruded Trolley Side Plank
            if (abs(depthX) > 2f * scale) {
                val edgeX = if (depthX > 0f) left + w - 4f * scale else left + 4f * scale
                val sidePlank = Path().apply {
                    moveTo(edgeX, top + h * 0.28f)
                    lineTo(edgeX + depthX, top + h * 0.28f + depthY)
                    lineTo(edgeX + depthX, top + h * 0.76f + depthY * 0.6f)
                    lineTo(edgeX, top + h * 0.76f)
                    close()
                }
                drawPath(sidePlank, darken(stripeColor, 0.72f))
            }

            // Loaded trolley trailer
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(lighten(stripeColor, 1.1f), stripeColor, darken(stripeColor, 0.72f)), top + h * 0.26f, top + h * 0.78f),
                topLeft = Offset(left + 4f * scale, top + h * 0.28f),
                size = Size(w - 8f * scale, h * 0.48f),
                cornerRadius = CornerRadius(4f * scale, 4f * scale)
            )
            // Harvest hay/grains heap on trolley
            drawOval(
                color = Color(0xFFD9A74A),
                topLeft = Offset(left + 8f * scale, top + h * 0.14f),
                size = Size(w - 16f * scale, h * 0.26f)
            )
            // Big rugged rear tractor wheels with treads
            drawWheelBox(left, baseY - 32f * scale, 19f * scale, 32f * scale, wheelSpin, scale)
            drawWheelBox(left + w - 19f * scale, baseY - 32f * scale, 19f * scale, 32f * scale, wheelSpin, scale)
            // Vertical chrome exhaust pipe + faint puff
            drawRect(Color(0xFF39424B), Offset(left + w * 0.78f, top), Size(5f * scale, 22f * scale))
            drawCircle(Color(0xFFCFD8DC).copy(alpha = 0.28f), 6f * scale, Offset(left + w * 0.80f + sin(time * 5f) * 4f * scale, top - 6f * scale))
            // Reflectors
            drawCircle(Color(0xFFFF5252), 4.5f * scale, Offset(left + 12f * scale, baseY - 22f * scale))
            drawCircle(Color(0xFFFF5252), 4.5f * scale, Offset(left + w - 12f * scale, baseY - 22f * scale))
            // Trolley rear decal
            drawRect(bodyColor, Offset(left + 12f * scale, top + h * 0.46f), Size(w - 24f * scale, 13f * scale))
            if (scale > 0.26f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (9.5f * scale).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(
                    "KARAN",
                    cx,
                    top + h * 0.59f,
                    sharedTextPaint
                )
            }
        }
        TrafficKind.AUTO -> {
            val w = 48f * scale
            val h = 52f * scale
            val left = cx - w / 2f
            val top = baseY - h
            drawRoundRect(Color(0xFF1E8449), Offset(left, top + h * 0.42f), Size(w, h * 0.44f), CornerRadius(8f * scale, 8f * scale))
            drawRoundRect(Color(0xFFF9C80E), Offset(left + 2f * scale, top), Size(w - 4f * scale, h * 0.48f), CornerRadius(14f * scale, 14f * scale))
            drawRect(Color(0xFF18222C), Offset(left + 8f * scale, top + h * 0.14f), Size(w - 16f * scale, h * 0.22f))
            drawWheelBox(left + 4f * scale, baseY - 10f * scale, 10f * scale, 10f * scale, wheelSpin, scale)
            drawWheelBox(left + w - 14f * scale, baseY - 10f * scale, 10f * scale, 10f * scale, wheelSpin, scale)
            drawCircle(Color(0xFFFF1744), 3f * scale, Offset(left + 8f * scale, baseY - 18f * scale))
            drawCircle(Color(0xFFFF1744), 3f * scale, Offset(left + w - 8f * scale, baseY - 18f * scale))
            if (scale > 0.34f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (7.2f * scale).coerceAtLeast(6.5f)
                drawContext.canvas.nativeCanvas.drawText("KARAN", cx, top + h * 0.67f, sharedTextPaint)
            }
        }
    }

    // Multiplayer driver nameplate
    if (tagName != null && scale > 0.18f) {
        val pillW = (tagName.length * 7.2f + 22f).coerceAtLeast(60f)
        val pillY = baseY - (if (kind == TrafficKind.BUS) 142f else 84f) * scale
        drawRoundRect(
            color = Color(0xCC0F1722),
            topLeft = Offset(cx - pillW / 2f, pillY - 18f),
            size = Size(pillW, 20f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        sharedTextPaint.color = android.graphics.Color.rgb(255, 196, 61)
        sharedTextPaint.textSize = 11f
        drawContext.canvas.nativeCanvas.drawText(tagName.take(14), cx, pillY - 4f, sharedTextPaint)
    }
}

private fun DrawScope.drawWheelBox(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    spin: Float,
    scale: Float
) {
    drawRoundRect(
        color = Color(0xFF101317),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    // Spinning rubber tread ribs
    val treadCount = 3
    for (i in 0 until treadCount) {
        val phase = ((spin / (2f * PI.toFloat())) + i.toFloat() / treadCount) % 1f
        val ty = y + phase * (h - 2f * scale)
        drawLine(
            color = Color(0xFF343B44),
            start = Offset(x + 2f * scale, ty),
            end = Offset(x + w - 2f * scale, ty),
            strokeWidth = (1.8f * scale).coerceAtLeast(1f)
        )
    }
}

fun DrawScope.drawPlayerVehicleChase(
    cx: Float,
    baseY: Float,
    scale: Float,
    vehicle: VehicleSpec,
    enabledLights: Set<String>,
    enabledDecor: Set<String>,
    lightsMasterOn: Boolean,
    steering: Float,
    braking: Boolean,
    honking: Boolean,
    nightFactor: Float,
    time: Float,
    leftIndicatorOn: Boolean = false,
    rightIndicatorOn: Boolean = false,
    wheelSpinPhase: Float = 0f,
    exhaustPuffs: List<ExhaustPuff> = emptyList()
) {
    val tilt = steering * 5.5f * scale
    val sideSkew = -steering * 18f * scale // Dynamic 3D perspective turn!
    val blinkOn = ((time * 3.5f).toInt() % 2 == 0)

    // Diesel exhaust smoke puffs from left-rear tailpipe
    val pipeX = cx - (if (vehicle.kind == VehicleKind.BUS) 60f else 34f) * scale + tilt
    for (puff in exhaustPuffs) {
        val alpha = ((1f - puff.age) * 0.42f).coerceIn(0f, 0.42f)
        val r = (puff.size + puff.age * 16f) * scale
        drawCircle(
            color = Color(0xFFCFD8DC).copy(alpha = alpha),
            radius = r,
            center = Offset(pipeX + puff.xOffset * scale, baseY - 12f * scale - puff.rise * 42f * scale)
        )
    }

    // Underglow neon strip
    if (lightsMasterOn && "underglow" in enabledLights) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF14F1D9).copy(alpha = 0.68f), Color.Transparent),
                center = Offset(cx + tilt * 0.4f, baseY - 2f * scale),
                radius = 104f * scale
            ),
            topLeft = Offset(cx - 108f * scale, baseY - 26f * scale),
            size = Size(216f * scale, 42f * scale)
        )
    }

    // Ground contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.50f),
        topLeft = Offset(cx - 98f * scale, baseY - 10f * scale),
        size = Size(196f * scale, 24f * scale)
    )

    when (vehicle.kind) {
        VehicleKind.BUS -> {
            val w = 172f * scale
            val h = 162f * scale
            val left = cx - w / 2f + tilt
            val top = baseY - h

            // Dynamic 3D angled side panel when steering or cornering
            if (abs(sideSkew) > 1.5f * scale) {
                val edgeX = if (sideSkew > 0f) left + w else left
                val sidePanel = Path().apply {
                    moveTo(edgeX, top + 8f * scale)
                    lineTo(edgeX + sideSkew, top - 10f * scale)
                    lineTo(edgeX + sideSkew, baseY - 24f * scale)
                    lineTo(edgeX, baseY - 14f * scale)
                    close()
                }
                drawPath(sidePanel, darken(vehicle.primaryColor, 0.72f))
                val sideWin = Path().apply {
                    moveTo(edgeX + sideSkew * 0.12f, top + 24f * scale)
                    lineTo(edgeX + sideSkew * 0.88f, top + 12f * scale)
                    lineTo(edgeX + sideSkew * 0.88f, top + 58f * scale)
                    lineTo(edgeX + sideSkew * 0.12f, top + 66f * scale)
                    close()
                }
                drawPath(sideWin, Color(0xFF172636))
            }

            // Dual Roof AC pods + roof crown bevel
            drawRoundRect(Color(0xFFCBD5E1), Offset(left + 32f * scale, top - 10f * scale), Size(44f * scale, 12f * scale), CornerRadius(5f * scale, 5f * scale))
            drawRoundRect(Color(0xFFCBD5E1), Offset(left + w - 76f * scale, top - 10f * scale), Size(44f * scale, 12f * scale), CornerRadius(5f * scale, 5f * scale))

            // Roof luggage rack
            if ("roof_rack" in enabledDecor) {
                drawRoundRect(Color(0xFF3E4A59), Offset(left + 20f * scale, top - 18f * scale), Size(w - 40f * scale, 18f * scale), CornerRadius(5f * scale, 5f * scale))
                drawRoundRect(Color(0xFFD97706), Offset(left + 28f * scale, top - 28f * scale), Size(32f * scale, 18f * scale), CornerRadius(3f * scale, 3f * scale))
                drawRoundRect(Color(0xFF0E7C7B), Offset(left + 68f * scale, top - 24f * scale), Size(44f * scale, 15f * scale), CornerRadius(3f * scale, 3f * scale))
                drawRoundRect(Color(0xFF991B1B), Offset(left + 118f * scale, top - 26f * scale), Size(22f * scale, 17f * scale), CornerRadius(3f * scale, 3f * scale))
            }

            // Shaded 3D body gradient
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(lighten(vehicle.primaryColor, 1.18f), vehicle.primaryColor, darken(vehicle.primaryColor, 0.72f)),
                    startY = top,
                    endY = baseY - 12f * scale
                ),
                topLeft = Offset(left, top),
                size = Size(w, h - 14f * scale),
                cornerRadius = CornerRadius(18f * scale, 18f * scale)
            )
            // Lower sculpted skirt
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(vehicle.secondaryColor, darken(vehicle.secondaryColor, 0.72f)),
                    top + h * 0.56f,
                    baseY - 12f * scale
                ),
                topLeft = Offset(left + 4f * scale, top + h * 0.56f),
                size = Size(w - 8f * scale, h * 0.34f),
                cornerRadius = CornerRadius(12f * scale, 12f * scale)
            )

            // Engine ventilation louvres
            for (i in 0..3) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.28f),
                    start = Offset(cx + tilt - 34f * scale, top + h * 0.79f + i * 4.5f * scale),
                    end = Offset(cx + tilt + 34f * scale, top + h * 0.79f + i * 4.5f * scale),
                    strokeWidth = 2f * scale
                )
            }

            // KARAN SINGH livery banner
            if ("karan_livery" in enabledDecor) {
                drawRoundRect(
                    color = vehicle.accentColor,
                    topLeft = Offset(left + 8f * scale, top + h * 0.45f),
                    size = Size(w - 16f * scale, 23f * scale),
                    cornerRadius = CornerRadius(5f * scale, 5f * scale)
                )
                sharedTextPaint.color = android.graphics.Color.rgb(18, 24, 34)
                sharedTextPaint.textSize = 16f * scale
                drawContext.canvas.nativeCanvas.drawText(
                    vehicle.sideLabel,
                    cx + tilt,
                    top + h * 0.555f,
                    sharedTextPaint
                )
            }

            // Rear windshield + cabin interior glow + specular highlight
            val windowColor = if (lightsMasterOn && "cabin_glow" in enabledLights) {
                Color(0xFFFFE59E).copy(alpha = 0.80f)
            } else {
                Color(0xFF172636)
            }
            drawRoundRect(
                color = windowColor,
                topLeft = Offset(left + 16f * scale, top + 24f * scale),
                size = Size(w - 32f * scale, h * 0.24f),
                cornerRadius = CornerRadius(8f * scale, 8f * scale)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.20f),
                start = Offset(left + 28f * scale, top + 28f * scale),
                end = Offset(left + 64f * scale, top + 24f * scale + h * 0.21f),
                strokeWidth = 9f * scale
            )

            // LED Destination board
            if (lightsMasterOn && "destination_led" in enabledLights) {
                drawRoundRect(
                    color = Color(0xFF0A0F14),
                    topLeft = Offset(left + 28f * scale, top + 7f * scale),
                    size = Size(w - 56f * scale, 14f * scale),
                    cornerRadius = CornerRadius(4f * scale, 4f * scale)
                )
                sharedTextPaint.color = android.graphics.Color.rgb(255, 190, 50)
                sharedTextPaint.textSize = 9.5f * scale
                drawContext.canvas.nativeCanvas.drawText(
                    "KKS • KARAN SINGH EXPRESS",
                    cx + tilt,
                    top + 17.5f * scale,
                    sharedTextPaint
                )
            }

            // Marigold garland across rear top
            if ("marigold" in enabledDecor) {
                val count = 11
                for (i in 0 until count) {
                    val t = i.toFloat() / (count - 1)
                    val gx = left + 16f * scale + t * (w - 32f * scale)
                    val gy = top + 26f * scale + sin(t * PI.toFloat()) * 14f * scale
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFF9933) else Color(0xFFF2B705),
                        radius = 6f * scale,
                        center = Offset(gx, gy)
                    )
                }
            }

            // Brass crest
            if ("brass_crest" in enabledDecor) {
                drawCircle(Color(0xFFF2B705), 9f * scale, Offset(cx + tilt, top + h * 0.70f))
                drawCircle(vehicle.primaryColor, 5f * scale, Offset(cx + tilt, top + h * 0.70f))
            }

            // License plate
            drawRoundRect(Color(0xFFFFC107), Offset(cx + tilt - 24f * scale, baseY - 30f * scale), Size(48f * scale, 12f * scale), CornerRadius(3f * scale, 3f * scale))
            sharedTextPaint.color = android.graphics.Color.BLACK
            sharedTextPaint.textSize = (8.2f * scale).coerceAtLeast(6.5f)
            drawContext.canvas.nativeCanvas.drawText("KKS 001", cx + tilt, baseY - 21f * scale, sharedTextPaint)

            // Peacock trim bumper
            if ("peacock_trim" in enabledDecor) {
                drawRoundRect(Color(0xFF14B8A6), Offset(left + 12f * scale, baseY - 20f * scale), Size(w - 24f * scale, 5f * scale), CornerRadius(3f * scale, 3f * scale))
            }

            // Fluttering festival ribbons
            if ("festival_ribbons" in enabledDecor) {
                val wave = sin(time * 9f) * 8f * scale
                drawLine(Color(0xFFE53935), Offset(left + 6f * scale, top + 10f * scale), Offset(left - 12f * scale + wave, top + 34f * scale), strokeWidth = 4f * scale)
                drawLine(Color(0xFFFFD54F), Offset(left + w - 6f * scale, top + 10f * scale), Offset(left + w + 12f * scale + wave, top + 34f * scale), strokeWidth = 4f * scale)
            }

            // Roof marker bar lights
            if (lightsMasterOn && "roof_bar" in enabledLights) {
                val colors = listOf(Color(0xFFFF5252), Color(0xFFFFD54F), Color(0xFFFFFFFF), Color(0xFF42F5E0), Color(0xFFFFD54F), Color(0xFFFF5252))
                colors.forEachIndexed { idx, col ->
                    val lx = left + 18f * scale + idx * ((w - 36f * scale) / (colors.size - 1))
                    drawCircle(col, 4.8f * scale, Offset(lx, top + 3f * scale))
                    if (nightFactor > 0.25f) {
                        drawCircle(col.copy(alpha = 0.42f * nightFactor), 14f * scale, Offset(lx, top + 3f * scale))
                    }
                }
            }

            // Side garland fairy lights
            if (lightsMasterOn && "side_garland" in enabledLights) {
                val bulbs = 9
                for (i in 0 until bulbs) {
                    val phase = ((time * 6f).toInt() + i) % 3
                    val col = when (phase) {
                        0 -> Color(0xFFFFD54F)
                        1 -> Color(0xFF42F5E0)
                        else -> Color(0xFFFF6E40)
                    }
                    val ly = top + 28f * scale + i * 11f * scale
                    drawCircle(col, 3.6f * scale, Offset(left + 3f * scale, ly))
                    drawCircle(col, 3.6f * scale, Offset(left + w - 3f * scale, ly))
                }
            }

            // Active turn indicators + legacy hazard blinkers
            val showLeftBlinker = leftIndicatorOn || (lightsMasterOn && "hazard_blinkers" in enabledLights && blinkOn)
            val showRightBlinker = rightIndicatorOn || (lightsMasterOn && "hazard_blinkers" in enabledLights && blinkOn)
            if (showLeftBlinker) {
                drawCircle(Color(0xFFFFB300), 7.5f * scale, Offset(left + 12f * scale, baseY - 46f * scale))
                drawCircle(Color(0xFFFFB300).copy(alpha = 0.45f), 20f * scale, Offset(left + 12f * scale, baseY - 46f * scale))
            }
            if (showRightBlinker) {
                drawCircle(Color(0xFFFFB300), 7.5f * scale, Offset(left + w - 12f * scale, baseY - 46f * scale))
                drawCircle(Color(0xFFFFB300).copy(alpha = 0.45f), 20f * scale, Offset(left + w - 12f * scale, baseY - 46f * scale))
            }

            // Mud flaps & Dual Exhaust pipe
            drawRect(Color(0xFF1E2228), Offset(left + 10f * scale, baseY - 4f * scale), Size(32f * scale, 6f * scale))
            drawRect(Color(0xFF1E2228), Offset(left + w - 42f * scale, baseY - 4f * scale), Size(32f * scale, 6f * scale))
            drawRect(Color(0xFF90A4AE), Offset(left + 20f * scale, baseY - 12f * scale), Size(8f * scale, 10f * scale))

            // Dual rear wheels with animated treads
            drawWheelBox(left + 10f * scale, baseY - 23f * scale, 30f * scale, 23f * scale, wheelSpinPhase, scale)
            drawWheelBox(left + w - 40f * scale, baseY - 23f * scale, 30f * scale, 23f * scale, wheelSpinPhase, scale)

            // Brake / tail lights
            val tailCol = if (braking) Color(0xFFFF1744) else Color(0xFFCC1030)
            drawRoundRect(tailCol, Offset(left + 12f * scale, baseY - 40f * scale), Size(28f * scale, 11f * scale), CornerRadius(4f * scale, 4f * scale))
            drawRoundRect(tailCol, Offset(left + w - 40f * scale, baseY - 40f * scale), Size(28f * scale, 11f * scale), CornerRadius(4f * scale, 4f * scale))
            if (braking || nightFactor > 0.25f) {
                val glowA = if (braking) 0.78f else 0.35f * nightFactor
                drawCircle(Color(0xFFFF1744).copy(alpha = glowA), 28f * scale, Offset(left + 26f * scale, baseY - 34f * scale))
                drawCircle(Color(0xFFFF1744).copy(alpha = glowA), 28f * scale, Offset(left + w - 26f * scale, baseY - 34f * scale))
            }
        }
        VehicleKind.CAR -> {
            drawTrafficVehicle(
                cx = cx + tilt,
                baseY = baseY,
                scale = scale * 1.98f,
                kind = TrafficKind.CAR,
                bodyColor = vehicle.primaryColor,
                stripeColor = vehicle.accentColor,
                liveryName = vehicle.sideLabel,
                nightFactor = nightFactor,
                time = time,
                honking = honking,
                wheelSpin = wheelSpinPhase
            )
            if (leftIndicatorOn) {
                drawCircle(Color(0xFFFFB300), 8f * scale, Offset(cx + tilt - 64f * scale, baseY - 38f * scale))
            }
            if (rightIndicatorOn) {
                drawCircle(Color(0xFFFFB300), 8f * scale, Offset(cx + tilt + 64f * scale, baseY - 38f * scale))
            }
        }
        VehicleKind.TRACTOR -> {
            drawTrafficVehicle(
                cx = cx + tilt,
                baseY = baseY,
                scale = scale * 1.78f,
                kind = TrafficKind.TRACTOR,
                bodyColor = vehicle.primaryColor,
                stripeColor = vehicle.secondaryColor,
                liveryName = vehicle.sideLabel,
                nightFactor = nightFactor,
                time = time,
                honking = honking,
                wheelSpin = wheelSpinPhase
            )
            if (leftIndicatorOn) {
                drawCircle(Color(0xFFFFB300), 8f * scale, Offset(cx + tilt - 68f * scale, baseY - 40f * scale))
            }
            if (rightIndicatorOn) {
                drawCircle(Color(0xFFFFB300), 8f * scale, Offset(cx + tilt + 68f * scale, baseY - 40f * scale))
            }
        }
    }

    if (honking) {
        val pulse = ((time * 8f) % 1f)
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.55f * (1f - pulse)),
            radius = (80f + pulse * 110f) * scale,
            center = Offset(cx + tilt, baseY - 76f * scale),
            style = Stroke(width = 4f * scale)
        )
    }
}
