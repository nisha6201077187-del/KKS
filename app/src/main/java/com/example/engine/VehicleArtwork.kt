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
import kotlin.math.sin

internal val sharedTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
}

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
    honking: Boolean = false
) {
    if (scale < 0.04f) return
    val shadowW = when (kind) {
        TrafficKind.BUS -> 112f * scale
        TrafficKind.TRACTOR -> 94f * scale
        TrafficKind.CAR -> 76f * scale
        TrafficKind.AUTO -> 54f * scale
    }
    drawOval(
        color = Color.Black.copy(alpha = 0.40f),
        topLeft = Offset(cx - shadowW * 0.56f, baseY - 6f * scale),
        size = Size(shadowW * 1.12f, 14f * scale)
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

    when (kind) {
        TrafficKind.BUS -> {
            val w = 104f * scale
            val h = 112f * scale
            val left = cx - w / 2f
            val top = baseY - h
            // Body
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(left, top),
                size = Size(w, h - 10f * scale),
                cornerRadius = CornerRadius(12f * scale, 12f * scale)
            )
            // Side slant panel illusion showing KARAN SINGH branding
            drawRect(
                color = stripeColor,
                topLeft = Offset(left + 4f * scale, top + h * 0.46f),
                size = Size(w - 8f * scale, h * 0.16f)
            )
            // Rear window
            drawRoundRect(
                color = if (nightFactor > 0.4f) Color(0xFFFFE59E).copy(alpha = 0.55f) else Color(0xFF1F3242),
                topLeft = Offset(left + 10f * scale, top + 14f * scale),
                size = Size(w - 20f * scale, h * 0.25f),
                cornerRadius = CornerRadius(6f * scale, 6f * scale)
            )
            // Wheels
            drawRect(Color(0xFF14171A), Offset(left + 8f * scale, baseY - 14f * scale), Size(18f * scale, 14f * scale))
            drawRect(Color(0xFF14171A), Offset(left + w - 26f * scale, baseY - 14f * scale), Size(18f * scale, 14f * scale))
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
            if (scale > 0.26f) {
                sharedTextPaint.color = android.graphics.Color.rgb(18, 22, 28)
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
            val w = 72f * scale
            val h = 48f * scale
            val left = cx - w / 2f
            val top = baseY - h
            // Lower body
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(left, top + h * 0.34f),
                size = Size(w, h * 0.54f),
                cornerRadius = CornerRadius(10f * scale, 10f * scale)
            )
            // Cabin
            val cabin = Path().apply {
                moveTo(left + w * 0.14f, top + h * 0.36f)
                lineTo(left + w * 0.24f, top)
                lineTo(left + w * 0.76f, top)
                lineTo(left + w * 0.86f, top + h * 0.36f)
                close()
            }
            drawPath(cabin, color = bodyColor)
            drawRoundRect(Color(0xFF1F3242), Offset(left + w * 0.24f, top + 5f * scale), Size(w * 0.52f, h * 0.26f), CornerRadius(4f * scale, 4f * scale))
            // Side stripe + KARAN decal
            drawRect(stripeColor, Offset(left + 4f * scale, top + h * 0.58f), Size(w - 8f * scale, 9f * scale))
            // Wheels
            drawRect(Color(0xFF111417), Offset(left + 6f * scale, baseY - 12f * scale), Size(14f * scale, 12f * scale))
            drawRect(Color(0xFF111417), Offset(left + w - 20f * scale, baseY - 12f * scale), Size(14f * scale, 12f * scale))
            // Tail lights
            drawRect(Color(0xFFFF1744), Offset(left + 5f * scale, top + h * 0.44f), Size(11f * scale, 6f * scale))
            drawRect(Color(0xFFFF1744), Offset(left + w - 16f * scale, top + h * 0.44f), Size(11f * scale, 6f * scale))
            if (scale > 0.3f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (8.5f * scale).coerceAtLeast(7f)
                drawContext.canvas.nativeCanvas.drawText(
                    liveryName,
                    cx,
                    top + h * 0.72f,
                    sharedTextPaint
                )
            }
        }
        TrafficKind.TRACTOR -> {
            val w = 84f * scale
            val h = 76f * scale
            val left = cx - w / 2f
            val top = baseY - h
            // Loaded trolley trailer
            drawRoundRect(
                color = stripeColor,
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
            // Big rear tractor wheels
            drawRoundRect(Color(0xFF141619), Offset(left, baseY - 30f * scale), Size(18f * scale, 30f * scale), CornerRadius(5f * scale, 5f * scale))
            drawRoundRect(Color(0xFF141619), Offset(left + w - 18f * scale, baseY - 30f * scale), Size(18f * scale, 30f * scale), CornerRadius(5f * scale, 5f * scale))
            // Exhaust pipe silhouette
            drawRect(Color(0xFF2B2F35), Offset(left + w * 0.78f, top), Size(5f * scale, 22f * scale))
            // Reflectors
            drawCircle(Color(0xFFFF5252), 4f * scale, Offset(left + 12f * scale, baseY - 22f * scale))
            drawCircle(Color(0xFFFF5252), 4f * scale, Offset(left + w - 12f * scale, baseY - 22f * scale))
            // Trolley rear decal
            drawRect(bodyColor, Offset(left + 12f * scale, top + h * 0.46f), Size(w - 24f * scale, 12f * scale))
            if (scale > 0.28f) {
                sharedTextPaint.color = android.graphics.Color.WHITE
                sharedTextPaint.textSize = (9f * scale).coerceAtLeast(7f)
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
            drawRect(Color(0xFF111417), Offset(left + 4f * scale, baseY - 10f * scale), Size(10f * scale, 10f * scale))
            drawRect(Color(0xFF111417), Offset(left + w - 14f * scale, baseY - 10f * scale), Size(10f * scale, 10f * scale))
            drawCircle(Color(0xFFFF1744), 3f * scale, Offset(left + 8f * scale, baseY - 18f * scale))
            drawCircle(Color(0xFFFF1744), 3f * scale, Offset(left + w - 8f * scale, baseY - 18f * scale))
        }
    }

    // Multiplayer driver nameplate
    if (tagName != null && scale > 0.18f) {
        val pillW = (tagName.length * 7.2f + 22f).coerceAtLeast(60f)
        val pillY = baseY - (if (kind == TrafficKind.BUS) 136f else 82f) * scale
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
    time: Float
) {
    val tilt = steering * 4.5f * scale
    val blinkOn = ((time * 3.5f).toInt() % 2 == 0)

    // Underglow neon strip
    if (lightsMasterOn && "underglow" in enabledLights) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF14F1D9).copy(alpha = 0.65f), Color.Transparent),
                center = Offset(cx + tilt * 0.4f, baseY - 2f * scale),
                radius = 96f * scale
            ),
            topLeft = Offset(cx - 102f * scale, baseY - 24f * scale),
            size = Size(204f * scale, 40f * scale)
        )
    }

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.48f),
        topLeft = Offset(cx - 92f * scale, baseY - 10f * scale),
        size = Size(184f * scale, 22f * scale)
    )

    when (vehicle.kind) {
        VehicleKind.BUS -> {
            val w = 166f * scale
            val h = 158f * scale
            val left = cx - w / 2f + tilt
            val top = baseY - h

            // Roof luggage rack
            if ("roof_rack" in enabledDecor) {
                drawRoundRect(Color(0xFF3E4A59), Offset(left + 20f * scale, top - 16f * scale), Size(w - 40f * scale, 18f * scale), CornerRadius(5f * scale, 5f * scale))
                drawRoundRect(Color(0xFFD97706), Offset(left + 28f * scale, top - 24f * scale), Size(32f * scale, 16f * scale), CornerRadius(3f * scale, 3f * scale))
                drawRoundRect(Color(0xFF0E7C7B), Offset(left + 68f * scale, top - 21f * scale), Size(42f * scale, 13f * scale), CornerRadius(3f * scale, 3f * scale))
                drawRoundRect(Color(0xFF991B1B), Offset(left + 116f * scale, top - 23f * scale), Size(22f * scale, 15f * scale), CornerRadius(3f * scale, 3f * scale))
            }

            // Main bus body
            drawRoundRect(
                color = vehicle.primaryColor,
                topLeft = Offset(left, top),
                size = Size(w, h - 14f * scale),
                cornerRadius = CornerRadius(18f * scale, 18f * scale)
            )
            // Lower skirt
            drawRoundRect(
                color = vehicle.secondaryColor,
                topLeft = Offset(left + 4f * scale, top + h * 0.56f),
                size = Size(w - 8f * scale, h * 0.34f),
                cornerRadius = CornerRadius(12f * scale, 12f * scale)
            )
            // Angled side-perspective wings so KARAN SINGH livery is clearly visible!
            if ("karan_livery" in enabledDecor) {
                drawRoundRect(
                    color = vehicle.accentColor,
                    topLeft = Offset(left + 8f * scale, top + h * 0.45f),
                    size = Size(w - 16f * scale, 22f * scale),
                    cornerRadius = CornerRadius(5f * scale, 5f * scale)
                )
                sharedTextPaint.color = android.graphics.Color.rgb(18, 24, 34)
                sharedTextPaint.textSize = 15.5f * scale
                drawContext.canvas.nativeCanvas.drawText(
                    vehicle.sideLabel,
                    cx + tilt,
                    top + h * 0.55f,
                    sharedTextPaint
                )
            }

            // Rear windshield + cabin interior glow
            val windowColor = if (lightsMasterOn && "cabin_glow" in enabledLights) {
                Color(0xFFFFE59E).copy(alpha = 0.78f)
            } else {
                Color(0xFF172636)
            }
            drawRoundRect(
                color = windowColor,
                topLeft = Offset(left + 16f * scale, top + 24f * scale),
                size = Size(w - 32f * scale, h * 0.24f),
                cornerRadius = CornerRadius(8f * scale, 8f * scale)
            )

            // LED Destination board
            if (lightsMasterOn && "destination_led" in enabledLights) {
                drawRoundRect(
                    color = Color(0xFF0A0F14),
                    topLeft = Offset(left + 32f * scale, top + 7f * scale),
                    size = Size(w - 64f * scale, 14f * scale),
                    cornerRadius = CornerRadius(4f * scale, 4f * scale)
                )
                sharedTextPaint.color = android.graphics.Color.rgb(255, 190, 50)
                sharedTextPaint.textSize = 9.5f * scale
                drawContext.canvas.nativeCanvas.drawText(
                    "BHARAT YATRA EXPRESS",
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
                drawCircle(Color(0xFFF2B705), 9f * scale, Offset(cx + tilt, top + h * 0.72f))
                drawCircle(vehicle.primaryColor, 5f * scale, Offset(cx + tilt, top + h * 0.72f))
            }

            // Peacock trim bumper
            if ("peacock_trim" in enabledDecor) {
                drawRoundRect(Color(0xFF14B8A6), Offset(left + 12f * scale, baseY - 24f * scale), Size(w - 24f * scale, 6f * scale), CornerRadius(3f * scale, 3f * scale))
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

            // Hazard blinkers
            if (lightsMasterOn && "hazard_blinkers" in enabledLights && blinkOn) {
                drawCircle(Color(0xFFFFB300), 6.5f * scale, Offset(left + 12f * scale, top + h * 0.78f))
                drawCircle(Color(0xFFFFB300), 6.5f * scale, Offset(left + w - 12f * scale, top + h * 0.78f))
            }

            // Wheels
            drawRoundRect(Color(0xFF101317), Offset(left + 12f * scale, baseY - 22f * scale), Size(28f * scale, 22f * scale), CornerRadius(5f * scale, 5f * scale))
            drawRoundRect(Color(0xFF101317), Offset(left + w - 40f * scale, baseY - 22f * scale), Size(28f * scale, 22f * scale), CornerRadius(5f * scale, 5f * scale))

            // Brake / tail lights
            val tailCol = if (braking) Color(0xFFFF1744) else Color(0xFFCC1030)
            drawRoundRect(tailCol, Offset(left + 12f * scale, baseY - 40f * scale), Size(28f * scale, 11f * scale), CornerRadius(4f * scale, 4f * scale))
            drawRoundRect(tailCol, Offset(left + w - 40f * scale, baseY - 40f * scale), Size(28f * scale, 11f * scale), CornerRadius(4f * scale, 4f * scale))
            if (braking || nightFactor > 0.25f) {
                val glowA = if (braking) 0.7f else 0.35f * nightFactor
                drawCircle(Color(0xFFFF1744).copy(alpha = glowA), 26f * scale, Offset(left + 26f * scale, baseY - 34f * scale))
                drawCircle(Color(0xFFFF1744).copy(alpha = glowA), 26f * scale, Offset(left + w - 26f * scale, baseY - 34f * scale))
            }
        }
        VehicleKind.CAR -> {
            drawTrafficVehicle(
                cx = cx + tilt,
                baseY = baseY,
                scale = scale * 1.95f,
                kind = TrafficKind.CAR,
                bodyColor = vehicle.primaryColor,
                stripeColor = vehicle.accentColor,
                liveryName = vehicle.sideLabel,
                nightFactor = nightFactor,
                time = time,
                honking = honking
            )
        }
        VehicleKind.TRACTOR -> {
            drawTrafficVehicle(
                cx = cx + tilt,
                baseY = baseY,
                scale = scale * 1.75f,
                kind = TrafficKind.TRACTOR,
                bodyColor = vehicle.primaryColor,
                stripeColor = vehicle.secondaryColor,
                liveryName = vehicle.sideLabel,
                nightFactor = nightFactor,
                time = time,
                honking = honking
            )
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
