package com.techvehicle.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Crisp custom vector renderer for all 20 ISO 2575 car dashboard warning symbols.
 * Pure Compose Canvas drawing ensures instant offline rendering at any DPI.
 */
@Composable
fun WarningLightVectorIcon(
    symbolId: String,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val stroke = Stroke(width = s * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinStroke = Stroke(width = s * 0.052f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (symbolId) {
            "oil_pressure" -> drawOilCan(s, tintColor, stroke)
            "coolant_temp" -> drawCoolantTemp(s, tintColor, stroke)
            "battery_alternator" -> drawBattery(s, tintColor, stroke, thinStroke)
            "brake_handbrake" -> drawBrakeExclamation(s, tintColor, stroke, thinStroke)
            "airbag_srs" -> drawAirbagSrs(s, tintColor, stroke)
            "power_steering" -> drawPowerSteering(s, tintColor, stroke)
            "seatbelt" -> drawSeatbelt(s, tintColor, stroke)
            "door_open" -> drawDoorOpen(s, tintColor, stroke, thinStroke)
            "check_engine_mil" -> drawCheckEngine(s, tintColor, stroke)
            "abs" -> drawAbs(s, tintColor, stroke, thinStroke)
            "tpms" -> drawTpms(s, tintColor, stroke)
            "dpf_filter" -> drawDpfFilter(s, tintColor, stroke)
            "glow_plug" -> drawGlowPlug(s, tintColor, stroke)
            "low_fuel" -> drawLowFuel(s, tintColor, stroke)
            "water_in_fuel" -> drawWaterInFuel(s, tintColor, stroke)
            "traction_esp" -> drawTractionEsp(s, tintColor, stroke, thinStroke)
            "washer_fluid" -> drawWasherFluid(s, tintColor, stroke)
            "fog_light" -> drawFogLight(s, tintColor, stroke)
            "high_beam" -> drawHighBeam(s, tintColor, stroke)
            "cruise_control" -> drawCruiseControl(s, tintColor, stroke)
            "limp_mode" -> drawLimpMode(s, tintColor, stroke, thinStroke)
            "throttle_control" -> drawThrottleControl(s, tintColor, stroke)
            "oil_level_low" -> drawOilLevelLow(s, tintColor, stroke)
            "oil_temp_high" -> drawOilTempHigh(s, tintColor, stroke, thinStroke)
            "low_coolant_level" -> drawLowCoolantLevel(s, tintColor, stroke, thinStroke)
            "brake_pad_wear" -> drawBrakePadWear(s, tintColor, stroke, thinStroke)
            "tpms_sensor_fault" -> drawTpmsSensorFault(s, tintColor, stroke, thinStroke)
            "passenger_airbag_off" -> drawPassengerAirbagOff(s, tintColor, stroke, thinStroke)
            "rear_seatbelt" -> drawRearSeatbelt(s, tintColor, stroke, thinStroke)
            "low_beam" -> drawLowBeam(s, tintColor, stroke)
            "headlight_bulb_fault" -> drawBulbFault(s, tintColor, stroke, thinStroke)
            "adaptive_headlights" -> drawAdaptiveHeadlight(s, tintColor, stroke, thinStroke)
            "rear_fog_light" -> drawRearFogLight(s, tintColor, stroke)
            "fuel_cap_loose" -> drawFuelCapLoose(s, tintColor, stroke, thinStroke)
            "high_exhaust_temp" -> drawHighExhaustTemp(s, tintColor, stroke, thinStroke)
            "adblue_level_low" -> drawAdBlueLevel(s, tintColor, stroke, thinStroke)
            "adblue_scr_fault" -> drawAdBlueScrFault(s, tintColor, stroke, thinStroke)
            "egr_valve_fault" -> drawEgrValveFault(s, tintColor, stroke, thinStroke)
            "transmission_overheat" -> drawTransmissionOverheat(s, tintColor, stroke, thinStroke)
            "gearbox_fault" -> drawGearboxFault(s, tintColor, stroke, thinStroke)
            "transmission_oil_pressure" -> drawTransmissionOilPressure(s, tintColor, stroke, thinStroke)
            "steering_lock_warning" -> drawSteeringLock(s, tintColor, stroke, thinStroke)
            "traction_control_off" -> drawTractionOff(s, tintColor, stroke, thinStroke)
            "parking_sensor_fault" -> drawParkingSensorFault(s, tintColor, stroke, thinStroke)
            "rear_cross_traffic" -> drawRearCrossTraffic(s, tintColor, stroke, thinStroke)
            "jcb_hydraulic_oil_temp" -> drawJcbHydraulicTemp(s, tintColor, stroke, thinStroke)
            "jcb_hydraulic_filter" -> drawJcbHydraulicFilter(s, tintColor, stroke, thinStroke)
            "jcb_air_filter" -> drawJcbAirFilter(s, tintColor, stroke, thinStroke)
            "jcb_4wd_engaged" -> drawJcb4wd(s, tintColor, stroke, thinStroke)
            "jcb_stabilizer_boom_lock" -> drawJcbStabilizerBoomLock(s, tintColor, stroke, thinStroke)
            else -> drawGenericTriangleWarning(s, tintColor, stroke)
        }
    }
}

private fun DrawScope.drawOilCan(s: Float, c: Color, stroke: Stroke) {
    val body = Path().apply {
        moveTo(s * 0.16f, s * 0.44f)
        lineTo(s * 0.30f, s * 0.44f)
        lineTo(s * 0.34f, s * 0.66f)
        lineTo(s * 0.68f, s * 0.66f)
        lineTo(s * 0.84f, s * 0.44f)
        lineTo(s * 0.68f, s * 0.48f)
        lineTo(s * 0.62f, s * 0.44f)
        lineTo(s * 0.34f, s * 0.44f)
    }
    drawPath(body, color = c, style = stroke)
    // Handle & cap
    drawLine(c, Offset(s * 0.40f, s * 0.34f), Offset(s * 0.56f, s * 0.34f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.48f, s * 0.34f), Offset(s * 0.48f, s * 0.44f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.14f, s * 0.44f), Offset(s * 0.14f, s * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.14f, s * 0.56f), Offset(s * 0.32f, s * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Oil drop
    val drop = Path().apply {
        moveTo(s * 0.86f, s * 0.54f)
        lineTo(s * 0.91f, s * 0.66f)
        quadraticTo(s * 0.91f, s * 0.72f, s * 0.86f, s * 0.72f)
        quadraticTo(s * 0.81f, s * 0.72f, s * 0.81f, s * 0.66f)
        close()
    }
    drawPath(drop, color = c)
}

private fun DrawScope.drawCoolantTemp(s: Float, c: Color, stroke: Stroke) {
    // Thermometer stem & bulb
    drawLine(c, Offset(s * 0.50f, s * 0.16f), Offset(s * 0.50f, s * 0.56f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.09f, center = Offset(s * 0.50f, s * 0.60f))
    // Tick marks
    for (y in listOf(0.24f, 0.34f, 0.44f)) {
        drawLine(c, Offset(s * 0.52f, s * y), Offset(s * 0.64f, s * y), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    }
    // Two coolant waves
    for (wy in listOf(0.75f, 0.86f)) {
        val wave = Path().apply {
            moveTo(s * 0.18f, s * wy)
            quadraticTo(s * 0.28f, s * (wy - 0.06f), s * 0.38f, s * wy)
            quadraticTo(s * 0.50f, s * (wy + 0.06f), s * 0.62f, s * wy)
            quadraticTo(s * 0.72f, s * (wy - 0.06f), s * 0.82f, s * wy)
        }
        drawPath(wave, color = c, style = stroke)
    }
}

private fun DrawScope.drawBattery(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.16f, s * 0.30f),
        size = Size(s * 0.68f, s * 0.48f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
        style = stroke
    )
    // Terminals
    drawLine(c, Offset(s * 0.28f, s * 0.22f), Offset(s * 0.38f, s * 0.22f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.62f, s * 0.22f), Offset(s * 0.72f, s * 0.22f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Minus left
    drawLine(c, Offset(s * 0.27f, s * 0.50f), Offset(s * 0.41f, s * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Plus right
    drawLine(c, Offset(s * 0.59f, s * 0.50f), Offset(s * 0.73f, s * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.66f, s * 0.43f), Offset(s * 0.66f, s * 0.57f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawBrakeExclamation(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawCircle(c, radius = s * 0.27f, center = Offset(s * 0.50f, s * 0.50f), style = stroke)
    // Outer brake shoe arcs
    drawArc(c, startAngle = 128f, sweepAngle = 104f, useCenter = false, topLeft = Offset(s * 0.13f, s * 0.13f), size = Size(s * 0.74f, s * 0.74f), style = thin)
    drawArc(c, startAngle = -52f, sweepAngle = 104f, useCenter = false, topLeft = Offset(s * 0.13f, s * 0.13f), size = Size(s * 0.74f, s * 0.74f), style = thin)
    // Exclamation mark
    drawLine(c, Offset(s * 0.50f, s * 0.35f), Offset(s * 0.50f, s * 0.54f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.038f, center = Offset(s * 0.50f, s * 0.64f))
}

private fun DrawScope.drawAirbagSrs(s: Float, c: Color, stroke: Stroke) {
    // Head
    drawCircle(c, radius = s * 0.075f, center = Offset(s * 0.62f, s * 0.24f), style = stroke)
    // Seated torso & legs
    val person = Path().apply {
        moveTo(s * 0.60f, s * 0.36f)
        lineTo(s * 0.66f, s * 0.64f)
        lineTo(s * 0.42f, s * 0.76f)
        lineTo(s * 0.32f, s * 0.84f)
    }
    drawPath(person, color = c, style = stroke)
    // Inflated airbag circle
    drawCircle(c, radius = s * 0.16f, center = Offset(s * 0.33f, s * 0.44f), style = stroke)
}

private fun DrawScope.drawPowerSteering(s: Float, c: Color, stroke: Stroke) {
    val wheelCenter = Offset(s * 0.42f, s * 0.50f)
    drawCircle(c, radius = s * 0.25f, center = wheelCenter, style = stroke)
    drawCircle(c, radius = s * 0.055f, center = wheelCenter)
    drawLine(c, Offset(s * 0.20f, s * 0.48f), Offset(s * 0.64f, s * 0.48f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    drawLine(c, wheelCenter, Offset(s * 0.42f, s * 0.74f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    // Exclamation right
    drawLine(c, Offset(s * 0.80f, s * 0.30f), Offset(s * 0.80f, s * 0.54f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.038f, center = Offset(s * 0.80f, s * 0.66f))
}

private fun DrawScope.drawSeatbelt(s: Float, c: Color, stroke: Stroke) {
    drawCircle(c, radius = s * 0.08f, center = Offset(s * 0.50f, s * 0.22f), style = stroke)
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.32f, s * 0.36f),
        size = Size(s * 0.36f, s * 0.46f),
        cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
        style = stroke
    )
    // Diagonal seatbelt strap
    drawLine(c, Offset(s * 0.32f, s * 0.42f), Offset(s * 0.68f, s * 0.74f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
}

private fun DrawScope.drawDoorOpen(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Car cabin outline top view
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.35f, s * 0.16f),
        size = Size(s * 0.30f, s * 0.68f),
        cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
        style = stroke
    )
    // Left open door
    drawLine(c, Offset(s * 0.35f, s * 0.38f), Offset(s * 0.16f, s * 0.52f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Right open door
    drawLine(c, Offset(s * 0.65f, s * 0.38f), Offset(s * 0.84f, s * 0.52f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawCheckEngine(s: Float, c: Color, stroke: Stroke) {
    val engine = Path().apply {
        moveTo(s * 0.24f, s * 0.36f)
        lineTo(s * 0.66f, s * 0.36f)
        lineTo(s * 0.74f, s * 0.44f)
        lineTo(s * 0.84f, s * 0.44f)
        lineTo(s * 0.84f, s * 0.68f)
        lineTo(s * 0.72f, s * 0.68f)
        lineTo(s * 0.64f, s * 0.76f)
        lineTo(s * 0.32f, s * 0.76f)
        lineTo(s * 0.24f, s * 0.66f)
        close()
    }
    drawPath(engine, color = c, style = stroke)
    // Top valve cover cap
    drawLine(c, Offset(s * 0.36f, s * 0.26f), Offset(s * 0.58f, s * 0.26f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.47f, s * 0.26f), Offset(s * 0.47f, s * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Left fan/pulley stub
    drawLine(c, Offset(s * 0.14f, s * 0.42f), Offset(s * 0.14f, s * 0.62f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.14f, s * 0.52f), Offset(s * 0.24f, s * 0.52f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawAbs(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawCircle(c, radius = s * 0.27f, center = Offset(s * 0.50f, s * 0.50f), style = stroke)
    drawArc(c, startAngle = 128f, sweepAngle = 104f, useCenter = false, topLeft = Offset(s * 0.13f, s * 0.13f), size = Size(s * 0.74f, s * 0.74f), style = thin)
    drawArc(c, startAngle = -52f, sweepAngle = 104f, useCenter = false, topLeft = Offset(s * 0.13f, s * 0.13f), size = Size(s * 0.74f, s * 0.74f), style = thin)
    // Stylized "A" + "B" + "S" lines inside
    val a = Path().apply {
        moveTo(s * 0.32f, s * 0.58f)
        lineTo(s * 0.38f, s * 0.41f)
        lineTo(s * 0.44f, s * 0.58f)
    }
    drawPath(a, color = c, style = thin)
    drawLine(c, Offset(s * 0.49f, s * 0.41f), Offset(s * 0.49f, s * 0.58f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.045f, center = Offset(s * 0.53f, s * 0.54f), style = thin)
    val sGlyph = Path().apply {
        moveTo(s * 0.68f, s * 0.42f)
        lineTo(s * 0.61f, s * 0.42f)
        lineTo(s * 0.61f, s * 0.50f)
        lineTo(s * 0.68f, s * 0.50f)
        lineTo(s * 0.68f, s * 0.58f)
        lineTo(s * 0.61f, s * 0.58f)
    }
    drawPath(sGlyph, color = c, style = thin)
}

private fun DrawScope.drawTpms(s: Float, c: Color, stroke: Stroke) {
    // Tire cross-section U-bowl with flat bottom treads
    val tire = Path().apply {
        moveTo(s * 0.30f, s * 0.24f)
        lineTo(s * 0.22f, s * 0.54f)
        quadraticTo(s * 0.22f, s * 0.74f, s * 0.36f, s * 0.76f)
        lineTo(s * 0.64f, s * 0.76f)
        quadraticTo(s * 0.78f, s * 0.74f, s * 0.78f, s * 0.54f)
        lineTo(s * 0.70f, s * 0.24f)
    }
    drawPath(tire, color = c, style = stroke)
    // Tread bumps under bottom
    for (x in listOf(0.32f, 0.44f, 0.56f, 0.68f)) {
        drawLine(c, Offset(s * x, s * 0.76f), Offset(s * x, s * 0.85f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    }
    // Exclamation inside
    drawLine(c, Offset(s * 0.50f, s * 0.32f), Offset(s * 0.50f, s * 0.52f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.038f, center = Offset(s * 0.50f, s * 0.63f))
}

private fun DrawScope.drawDpfFilter(s: Float, c: Color, stroke: Stroke) {
    // Exhaust canister
    drawLine(c, Offset(s * 0.12f, s * 0.50f), Offset(s * 0.24f, s * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.76f, s * 0.50f), Offset(s * 0.88f, s * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.24f, s * 0.32f),
        size = Size(s * 0.52f, s * 0.36f),
        cornerRadius = CornerRadius(s * 0.07f, s * 0.07f),
        style = stroke
    )
    // Soot dots grid inside DPF
    for (dx in listOf(0.38f, 0.50f, 0.62f)) {
        for (dy in listOf(0.44f, 0.56f)) {
            drawCircle(c, radius = s * 0.028f, center = Offset(s * dx, s * dy))
        }
    }
}

private fun DrawScope.drawGlowPlug(s: Float, c: Color, stroke: Stroke) {
    val coil = Path().apply {
        moveTo(s * 0.16f, s * 0.56f)
        lineTo(s * 0.28f, s * 0.56f)
        cubicTo(s * 0.38f, s * 0.24f, s * 0.52f, s * 0.24f, s * 0.44f, s * 0.58f)
        cubicTo(s * 0.40f, s * 0.72f, s * 0.62f, s * 0.72f, s * 0.56f, s * 0.56f)
        cubicTo(s * 0.52f, s * 0.24f, s * 0.68f, s * 0.24f, s * 0.72f, s * 0.56f)
        lineTo(s * 0.84f, s * 0.56f)
    }
    drawPath(coil, color = c, style = stroke)
}

private fun DrawScope.drawLowFuel(s: Float, c: Color, stroke: Stroke) {
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.26f, s * 0.22f),
        size = Size(s * 0.38f, s * 0.56f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
        style = stroke
    )
    // Display window
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.33f, s * 0.30f),
        size = Size(s * 0.24f, s * 0.16f),
        cornerRadius = CornerRadius(s * 0.02f, s * 0.02f),
        style = stroke
    )
    // Pump nozzle hose on right
    val hose = Path().apply {
        moveTo(s * 0.64f, s * 0.42f)
        lineTo(s * 0.74f, s * 0.42f)
        lineTo(s * 0.74f, s * 0.70f)
        quadraticTo(s * 0.74f, s * 0.78f, s * 0.81f, s * 0.78f)
        lineTo(s * 0.81f, s * 0.34f)
        lineTo(s * 0.73f, s * 0.24f)
    }
    drawPath(hose, color = c, style = stroke)
    // Base
    drawLine(c, Offset(s * 0.20f, s * 0.78f), Offset(s * 0.70f, s * 0.78f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawWaterInFuel(s: Float, c: Color, stroke: Stroke) {
    // Filter bowl
    drawRoundRect(
        color = c,
        topLeft = Offset(s * 0.26f, s * 0.20f),
        size = Size(s * 0.48f, s * 0.50f),
        cornerRadius = CornerRadius(s * 0.08f, s * 0.08f),
        style = stroke
    )
    // Fuel line & drain wave
    drawLine(c, Offset(s * 0.14f, s * 0.32f), Offset(s * 0.26f, s * 0.32f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.74f, s * 0.32f), Offset(s * 0.86f, s * 0.32f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Water droplet inside filter
    val drop = Path().apply {
        moveTo(s * 0.50f, s * 0.33f)
        lineTo(s * 0.59f, s * 0.50f)
        quadraticTo(s * 0.59f, s * 0.60f, s * 0.50f, s * 0.60f)
        quadraticTo(s * 0.41f, s * 0.60f, s * 0.41f, s * 0.50f)
        close()
    }
    drawPath(drop, color = c)
    // Bottom drain wave
    drawLine(c, Offset(s * 0.34f, s * 0.82f), Offset(s * 0.66f, s * 0.82f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawTractionEsp(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Car silhouette top
    val car = Path().apply {
        moveTo(s * 0.26f, s * 0.42f)
        lineTo(s * 0.35f, s * 0.24f)
        lineTo(s * 0.65f, s * 0.24f)
        lineTo(s * 0.74f, s * 0.42f)
        lineTo(s * 0.78f, s * 0.52f)
        lineTo(s * 0.22f, s * 0.52f)
        close()
    }
    drawPath(car, color = c, style = stroke)
    // Swerving tire skid tracks
    val leftSkid = Path().apply {
        moveTo(s * 0.34f, s * 0.58f)
        quadraticTo(s * 0.22f, s * 0.70f, s * 0.38f, s * 0.82f)
    }
    val rightSkid = Path().apply {
        moveTo(s * 0.66f, s * 0.58f)
        quadraticTo(s * 0.52f, s * 0.70f, s * 0.68f, s * 0.82f)
    }
    drawPath(leftSkid, color = c, style = thin)
    drawPath(rightSkid, color = c, style = thin)
}

private fun DrawScope.drawWasherFluid(s: Float, c: Color, stroke: Stroke) {
    // Windshield trapezoid
    val windshield = Path().apply {
        moveTo(s * 0.20f, s * 0.26f)
        lineTo(s * 0.80f, s * 0.26f)
        lineTo(s * 0.70f, s * 0.72f)
        lineTo(s * 0.30f, s * 0.72f)
        close()
    }
    drawPath(windshield, color = c, style = stroke)
    // Washer fountain spray
    val spray = Path().apply {
        moveTo(s * 0.50f, s * 0.76f)
        lineTo(s * 0.50f, s * 0.44f)
        quadraticTo(s * 0.42f, s * 0.36f, s * 0.34f, s * 0.42f)
        moveTo(s * 0.50f, s * 0.44f)
        quadraticTo(s * 0.58f, s * 0.36f, s * 0.66f, s * 0.42f)
    }
    drawPath(spray, color = c, style = stroke)
}

private fun DrawScope.drawFogLight(s: Float, c: Color, stroke: Stroke) {
    // Headlight D-shell pointing right
    val shell = Path().apply {
        moveTo(s * 0.54f, s * 0.28f)
        lineTo(s * 0.54f, s * 0.72f)
        quadraticTo(s * 0.84f, s * 0.72f, s * 0.84f, s * 0.50f)
        quadraticTo(s * 0.84f, s * 0.28f, s * 0.54f, s * 0.28f)
    }
    drawPath(shell, color = c, style = stroke)
    // Angled beam rays on left + fog squiggle line
    for (y in listOf(0.34f, 0.50f, 0.66f)) {
        drawLine(c, Offset(s * 0.16f, s * (y + 0.08f)), Offset(s * 0.44f, s * y), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
    val fogLine = Path().apply {
        moveTo(s * 0.30f, s * 0.26f)
        quadraticTo(s * 0.22f, s * 0.38f, s * 0.30f, s * 0.50f)
        quadraticTo(s * 0.38f, s * 0.62f, s * 0.30f, s * 0.76f)
    }
    drawPath(fogLine, color = c, style = stroke)
}

private fun DrawScope.drawHighBeam(s: Float, c: Color, stroke: Stroke) {
    val shell = Path().apply {
        moveTo(s * 0.52f, s * 0.28f)
        lineTo(s * 0.52f, s * 0.72f)
        quadraticTo(s * 0.84f, s * 0.72f, s * 0.84f, s * 0.50f)
        quadraticTo(s * 0.84f, s * 0.28f, s * 0.52f, s * 0.28f)
    }
    drawPath(shell, color = c, style = stroke)
    for (y in listOf(0.32f, 0.44f, 0.56f, 0.68f)) {
        drawLine(c, Offset(s * 0.16f, s * y), Offset(s * 0.42f, s * y), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCruiseControl(s: Float, c: Color, stroke: Stroke) {
    val center = Offset(s * 0.50f, s * 0.56f)
    drawArc(
        color = c,
        startAngle = 155f,
        sweepAngle = 230f,
        useCenter = false,
        topLeft = Offset(s * 0.18f, s * 0.24f),
        size = Size(s * 0.64f, s * 0.64f),
        style = stroke
    )
    // Speedometer needle
    drawLine(c, center, Offset(s * 0.66f, s * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.055f, center = center)
    // Cruise marker arrow top-right
    drawLine(c, Offset(s * 0.74f, s * 0.22f), Offset(s * 0.66f, s * 0.28f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawGenericTriangleWarning(s: Float, c: Color, stroke: Stroke) {
    val tri = Path().apply {
        moveTo(s * 0.50f, s * 0.18f)
        lineTo(s * 0.84f, s * 0.78f)
        lineTo(s * 0.16f, s * 0.78f)
        close()
    }
    drawPath(tri, color = c, style = stroke)
    drawLine(c, Offset(s * 0.50f, s * 0.38f), Offset(s * 0.50f, s * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.038f, center = Offset(s * 0.50f, s * 0.67f))
}

private fun DrawScope.drawGearOutline(s: Float, c: Color, stroke: Stroke, center: Offset = Offset(s * 0.50f, s * 0.50f), rOuter: Float = s * 0.31f, rInner: Float = s * 0.22f) {
    val teeth = 8
    val gear = Path()
    for (i in 0 until teeth * 2) {
        val angle1 = Math.toRadians((i * 180.0 / teeth) - 8.0)
        val angle2 = Math.toRadians((i * 180.0 / teeth) + 8.0)
        val r = if (i % 2 == 0) rOuter else rInner
        val x1 = center.x + (r * kotlin.math.cos(angle1)).toFloat()
        val y1 = center.y + (r * kotlin.math.sin(angle1)).toFloat()
        val x2 = center.x + (r * kotlin.math.cos(angle2)).toFloat()
        val y2 = center.y + (r * kotlin.math.sin(angle2)).toFloat()
        if (i == 0) gear.moveTo(x1, y1) else gear.lineTo(x1, y1)
        gear.lineTo(x2, y2)
    }
    gear.close()
    drawPath(gear, color = c, style = stroke)
}

private fun DrawScope.drawLimpMode(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Turtle / reduced power dome + downward arrow
    drawArc(c, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(s * 0.22f, s * 0.30f), size = Size(s * 0.52f, s * 0.44f), style = stroke)
    drawLine(c, Offset(s * 0.16f, s * 0.52f), Offset(s * 0.80f, s * 0.52f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Head & legs
    drawCircle(c, radius = s * 0.065f, center = Offset(s * 0.82f, s * 0.46f), style = thin)
    drawLine(c, Offset(s * 0.32f, s * 0.54f), Offset(s * 0.28f, s * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.64f, s * 0.54f), Offset(s * 0.68f, s * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Down-limit bar beneath
    drawLine(c, Offset(s * 0.24f, s * 0.78f), Offset(s * 0.76f, s * 0.78f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawThrottleControl(s: Float, c: Color, stroke: Stroke) {
    // )|( with lightning bolt
    drawArc(c, startAngle = -55f, sweepAngle = 110f, useCenter = false, topLeft = Offset(s * 0.12f, s * 0.24f), size = Size(s * 0.22f, s * 0.52f), style = stroke)
    drawArc(c, startAngle = 125f, sweepAngle = 110f, useCenter = false, topLeft = Offset(s * 0.66f, s * 0.24f), size = Size(s * 0.22f, s * 0.52f), style = stroke)
    val bolt = Path().apply {
        moveTo(s * 0.55f, s * 0.22f)
        lineTo(s * 0.40f, s * 0.50f)
        lineTo(s * 0.52f, s * 0.50f)
        lineTo(s * 0.45f, s * 0.78f)
        lineTo(s * 0.62f, s * 0.46f)
        lineTo(s * 0.50f, s * 0.46f)
        close()
    }
    drawPath(bolt, color = c)
}

private fun DrawScope.drawOilLevelLow(s: Float, c: Color, stroke: Stroke) {
    val body = Path().apply {
        moveTo(s * 0.18f, s * 0.36f)
        lineTo(s * 0.30f, s * 0.36f)
        lineTo(s * 0.34f, s * 0.54f)
        lineTo(s * 0.66f, s * 0.54f)
        lineTo(s * 0.82f, s * 0.36f)
        lineTo(s * 0.66f, s * 0.40f)
        lineTo(s * 0.60f, s * 0.36f)
        lineTo(s * 0.34f, s * 0.36f)
    }
    drawPath(body, color = c, style = stroke)
    drawLine(c, Offset(s * 0.40f, s * 0.26f), Offset(s * 0.54f, s * 0.26f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.47f, s * 0.26f), Offset(s * 0.47f, s * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Wavy low-level line beneath
    val wave = Path().apply {
        moveTo(s * 0.18f, s * 0.74f)
        quadraticTo(s * 0.34f, s * 0.67f, s * 0.50f, s * 0.74f)
        quadraticTo(s * 0.66f, s * 0.81f, s * 0.82f, s * 0.74f)
    }
    drawPath(wave, color = c, style = stroke)
}

private fun DrawScope.drawOilTempHigh(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Oil can lower left + thermometer upper right
    val can = Path().apply {
        moveTo(s * 0.14f, s * 0.54f)
        lineTo(s * 0.26f, s * 0.54f)
        lineTo(s * 0.30f, s * 0.74f)
        lineTo(s * 0.58f, s * 0.74f)
        lineTo(s * 0.70f, s * 0.54f)
        lineTo(s * 0.54f, s * 0.58f)
        lineTo(s * 0.30f, s * 0.54f)
    }
    drawPath(can, color = c, style = thin)
    // Thermometer right
    drawLine(c, Offset(s * 0.78f, s * 0.18f), Offset(s * 0.78f, s * 0.54f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.08f, center = Offset(s * 0.78f, s * 0.60f))
    drawLine(c, Offset(s * 0.80f, s * 0.26f), Offset(s * 0.88f, s * 0.26f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.80f, s * 0.38f), Offset(s * 0.88f, s * 0.38f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawLowCoolantLevel(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Expansion radiator bottle outline + low liquid wave + down arrow
    drawRoundRect(c, topLeft = Offset(s * 0.22f, s * 0.26f), size = Size(s * 0.56f, s * 0.52f), cornerRadius = CornerRadius(s * 0.08f, s * 0.08f), style = stroke)
    drawLine(c, Offset(s * 0.40f, s * 0.18f), Offset(s * 0.60f, s * 0.18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    val wave = Path().apply {
        moveTo(s * 0.28f, s * 0.62f)
        quadraticTo(s * 0.39f, s * 0.56f, s * 0.50f, s * 0.62f)
        quadraticTo(s * 0.61f, s * 0.68f, s * 0.72f, s * 0.62f)
    }
    drawPath(wave, color = c, style = thin)
    // Down arrow
    drawLine(c, Offset(s * 0.50f, s * 0.34f), Offset(s * 0.50f, s * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.43f, s * 0.44f), Offset(s * 0.50f, s * 0.51f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.57f, s * 0.44f), Offset(s * 0.50f, s * 0.51f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawBrakePadWear(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawCircle(c, radius = s * 0.23f, center = Offset(s * 0.50f, s * 0.50f), style = stroke)
    // Dashed brake pad segments around rotor
    for (angle in listOf(140f, 175f, 210f, -30f, 5f, 40f)) {
        drawArc(c, startAngle = angle, sweepAngle = 22f, useCenter = false, topLeft = Offset(s * 0.14f, s * 0.14f), size = Size(s * 0.72f, s * 0.72f), style = thin)
    }
}

private fun DrawScope.drawTpmsSensorFault(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawTpms(s, c, stroke)
    // Radio wave arc top right indicating sensor signal fault
    drawArc(c, startAngle = -75f, sweepAngle = 60f, useCenter = false, topLeft = Offset(s * 0.56f, s * 0.14f), size = Size(s * 0.30f, s * 0.30f), style = thin)
}

private fun DrawScope.drawPassengerAirbagOff(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawAirbagSrs(s, c, stroke)
    // Diagonal slash across airbag to indicate OFF
    drawLine(c, Offset(s * 0.18f, s * 0.22f), Offset(s * 0.48f, s * 0.64f), strokeWidth = thin.width * 1.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawRearSeatbelt(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Two rear seat silhouettes side-by-side
    for (cx in listOf(0.34f, 0.66f)) {
        drawCircle(c, radius = s * 0.065f, center = Offset(s * cx, s * 0.26f), style = thin)
        drawRoundRect(c, topLeft = Offset(s * (cx - 0.12f), s * 0.38f), size = Size(s * 0.24f, s * 0.36f), cornerRadius = CornerRadius(s * 0.07f, s * 0.07f), style = thin)
        drawLine(c, Offset(s * (cx - 0.10f), s * 0.42f), Offset(s * (cx + 0.10f), s * 0.68f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawLowBeam(s: Float, c: Color, stroke: Stroke) {
    val shell = Path().apply {
        moveTo(s * 0.52f, s * 0.26f)
        lineTo(s * 0.52f, s * 0.70f)
        quadraticTo(s * 0.84f, s * 0.70f, s * 0.84f, s * 0.48f)
        quadraticTo(s * 0.84f, s * 0.26f, s * 0.52f, s * 0.26f)
    }
    drawPath(shell, color = c, style = stroke)
    // Downward angled rays
    for (y in listOf(0.32f, 0.46f, 0.60f)) {
        drawLine(c, Offset(s * 0.16f, s * (y + 0.11f)), Offset(s * 0.42f, s * y), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawBulbFault(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Bulb dome + screw base + !
    drawArc(c, startAngle = 140f, sweepAngle = 260f, useCenter = false, topLeft = Offset(s * 0.30f, s * 0.22f), size = Size(s * 0.40f, s * 0.42f), style = stroke)
    drawLine(c, Offset(s * 0.40f, s * 0.64f), Offset(s * 0.60f, s * 0.64f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.42f, s * 0.75f), Offset(s * 0.58f, s * 0.75f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Rays
    drawLine(c, Offset(s * 0.50f, s * 0.10f), Offset(s * 0.50f, s * 0.17f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.20f, s * 0.30f), Offset(s * 0.26f, s * 0.34f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.80f, s * 0.30f), Offset(s * 0.74f, s * 0.34f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // ! inside bulb
    drawLine(c, Offset(s * 0.50f, s * 0.33f), Offset(s * 0.50f, s * 0.47f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.032f, center = Offset(s * 0.50f, s * 0.55f))
}

private fun DrawScope.drawAdaptiveHeadlight(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawLowBeam(s, c, stroke)
    // Curved swivel arrows underneath
    drawArc(c, startAngle = 25f, sweepAngle = 130f, useCenter = false, topLeft = Offset(s * 0.24f, s * 0.70f), size = Size(s * 0.52f, s * 0.16f), style = thin)
}

private fun DrawScope.drawRearFogLight(s: Float, c: Color, stroke: Stroke) {
    // Mirror of front fog: shell pointing left, straight rays & fog wave on right
    val shell = Path().apply {
        moveTo(s * 0.46f, s * 0.28f)
        lineTo(s * 0.46f, s * 0.72f)
        quadraticTo(s * 0.16f, s * 0.72f, s * 0.16f, s * 0.50f)
        quadraticTo(s * 0.16f, s * 0.28f, s * 0.46f, s * 0.28f)
    }
    drawPath(shell, color = c, style = stroke)
    for (y in listOf(0.34f, 0.50f, 0.66f)) {
        drawLine(c, Offset(s * 0.56f, s * y), Offset(s * 0.84f, s * y), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
    val fogLine = Path().apply {
        moveTo(s * 0.70f, s * 0.26f)
        quadraticTo(s * 0.78f, s * 0.38f, s * 0.70f, s * 0.50f)
        quadraticTo(s * 0.62f, s * 0.62f, s * 0.70f, s * 0.76f)
    }
    drawPath(fogLine, color = c, style = stroke)
}

private fun DrawScope.drawFuelCapLoose(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Car quarter outline + cap circle + twist arrow
    drawRoundRect(c, topLeft = Offset(s * 0.22f, s * 0.36f), size = Size(s * 0.52f, s * 0.40f), cornerRadius = CornerRadius(s * 0.10f, s * 0.10f), style = stroke)
    drawCircle(c, radius = s * 0.11f, center = Offset(s * 0.72f, s * 0.36f), style = stroke)
    drawArc(c, startAngle = -140f, sweepAngle = 110f, useCenter = false, topLeft = Offset(s * 0.54f, s * 0.14f), size = Size(s * 0.34f, s * 0.34f), style = thin)
}

private fun DrawScope.drawHighExhaustTemp(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Exhaust muffler box + 3 rising heat waves
    drawLine(c, Offset(s * 0.14f, s * 0.66f), Offset(s * 0.26f, s * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.74f, s * 0.66f), Offset(s * 0.86f, s * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawRoundRect(c, topLeft = Offset(s * 0.26f, s * 0.50f), size = Size(s * 0.48f, s * 0.28f), cornerRadius = CornerRadius(s * 0.07f, s * 0.07f), style = stroke)
    for (x in listOf(0.36f, 0.50f, 0.64f)) {
        val heat = Path().apply {
            moveTo(s * x, s * 0.42f)
            quadraticTo(s * (x - 0.05f), s * 0.32f, s * x, s * 0.22f)
        }
        drawPath(heat, color = c, style = thin)
    }
}

private fun DrawScope.drawAdBlueLevel(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // AdBlue droplets + wavy reservoir floor
    val pipe = Path().apply {
        moveTo(s * 0.22f, s * 0.24f)
        lineTo(s * 0.48f, s * 0.24f)
        lineTo(s * 0.58f, s * 0.38f)
    }
    drawPath(pipe, color = c, style = stroke)
    for (pt in listOf(Offset(s * 0.56f, s * 0.52f), Offset(s * 0.68f, s * 0.48f), Offset(s * 0.64f, s * 0.62f))) {
        drawCircle(c, radius = s * 0.045f, center = pt)
    }
    val wave = Path().apply {
        moveTo(s * 0.18f, s * 0.76f)
        quadraticTo(s * 0.34f, s * 0.69f, s * 0.50f, s * 0.76f)
        quadraticTo(s * 0.66f, s * 0.83f, s * 0.82f, s * 0.76f)
    }
    drawPath(wave, color = c, style = thin)
}

private fun DrawScope.drawAdBlueScrFault(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawDpfFilter(s, c, stroke)
    // Spray droplets & alert dot above canister
    drawCircle(c, radius = s * 0.042f, center = Offset(s * 0.34f, s * 0.20f))
    drawCircle(c, radius = s * 0.042f, center = Offset(s * 0.50f, s * 0.16f))
    drawCircle(c, radius = s * 0.042f, center = Offset(s * 0.66f, s * 0.20f))
    drawLine(c, Offset(s * 0.50f, s * 0.74f), Offset(s * 0.50f, s * 0.86f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawEgrValveFault(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawCheckEngine(s, c, thin)
    // Recirculation loop arrow above engine
    drawArc(c, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(s * 0.28f, s * 0.14f), size = Size(s * 0.44f, s * 0.22f), style = stroke)
}

private fun DrawScope.drawTransmissionOverheat(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawGearOutline(s, c, stroke)
    drawLine(c, Offset(s * 0.50f, s * 0.34f), Offset(s * 0.50f, s * 0.54f), strokeWidth = thin.width * 1.1f, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.06f, center = Offset(s * 0.50f, s * 0.58f))
}

private fun DrawScope.drawGearboxFault(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawGearOutline(s, c, stroke)
    drawLine(c, Offset(s * 0.50f, s * 0.36f), Offset(s * 0.50f, s * 0.52f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.036f, center = Offset(s * 0.50f, s * 0.62f))
}

private fun DrawScope.drawTransmissionOilPressure(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawGearOutline(s, c, thin, center = Offset(s * 0.46f, s * 0.44f), rOuter = s * 0.25f, rInner = s * 0.18f)
    val drop = Path().apply {
        moveTo(s * 0.78f, s * 0.52f)
        lineTo(s * 0.86f, s * 0.70f)
        quadraticTo(s * 0.86f, s * 0.80f, s * 0.78f, s * 0.80f)
        quadraticTo(s * 0.70f, s * 0.80f, s * 0.70f, s * 0.70f)
        close()
    }
    drawPath(drop, color = c)
}

private fun DrawScope.drawSteeringLock(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Steering wheel left + padlock right
    val wc = Offset(s * 0.36f, s * 0.52f)
    drawCircle(c, radius = s * 0.22f, center = wc, style = stroke)
    drawCircle(c, radius = s * 0.045f, center = wc)
    drawLine(c, Offset(s * 0.16f, s * 0.50f), Offset(s * 0.56f, s * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, wc, Offset(s * 0.36f, s * 0.73f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Padlock
    drawRoundRect(c, topLeft = Offset(s * 0.64f, s * 0.44f), size = Size(s * 0.24f, s * 0.26f), cornerRadius = CornerRadius(s * 0.04f, s * 0.04f), style = thin)
    drawArc(c, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(s * 0.69f, s * 0.28f), size = Size(s * 0.14f, s * 0.22f), style = thin)
}

private fun DrawScope.drawTractionOff(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawTractionEsp(s, c, stroke, thin)
    // Bold diagonal slash
    drawLine(c, Offset(s * 0.20f, s * 0.80f), Offset(s * 0.80f, s * 0.22f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
}

private fun DrawScope.drawParkingSensorFault(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // 'P' stem + loop + traffic cone + radar arcs
    drawLine(c, Offset(s * 0.22f, s * 0.24f), Offset(s * 0.22f, s * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawArc(c, startAngle = -90f, sweepAngle = 180f, useCenter = false, topLeft = Offset(s * 0.14f, s * 0.24f), size = Size(s * 0.28f, s * 0.26f), style = stroke)
    // Radar arcs
    drawArc(c, startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(s * 0.38f, s * 0.34f), size = Size(s * 0.22f, s * 0.34f), style = thin)
    // Traffic cone right
    val cone = Path().apply {
        moveTo(s * 0.72f, s * 0.34f)
        lineTo(s * 0.84f, s * 0.74f)
        lineTo(s * 0.60f, s * 0.74f)
        close()
    }
    drawPath(cone, color = c, style = thin)
}

private fun DrawScope.drawRearCrossTraffic(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Top-view car rear + wide side warning arcs + triangle alert
    drawRoundRect(c, topLeft = Offset(s * 0.22f, s * 0.24f), size = Size(s * 0.30f, s * 0.52f), cornerRadius = CornerRadius(s * 0.08f, s * 0.08f), style = stroke)
    drawArc(c, startAngle = -40f, sweepAngle = 90f, useCenter = false, topLeft = Offset(s * 0.44f, s * 0.38f), size = Size(s * 0.26f, s * 0.32f), style = thin)
    drawArc(c, startAngle = -45f, sweepAngle = 100f, useCenter = false, topLeft = Offset(s * 0.52f, s * 0.30f), size = Size(s * 0.36f, s * 0.46f), style = thin)
}

private fun DrawScope.drawJcbHydraulicTemp(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Thermometer + droplet inside hydraulic frame
    drawLine(c, Offset(s * 0.38f, s * 0.20f), Offset(s * 0.38f, s * 0.58f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = s * 0.09f, center = Offset(s * 0.38f, s * 0.64f))
    for (y in listOf(0.28f, 0.38f, 0.48f)) {
        drawLine(c, Offset(s * 0.40f, s * y), Offset(s * 0.50f, s * y), strokeWidth = thin.width, cap = StrokeCap.Round)
    }
    // Hydraulic droplet right
    val drop = Path().apply {
        moveTo(s * 0.72f, s * 0.30f)
        lineTo(s * 0.84f, s * 0.56f)
        quadraticTo(s * 0.84f, s * 0.70f, s * 0.72f, s * 0.70f)
        quadraticTo(s * 0.60f, s * 0.70f, s * 0.60f, s * 0.56f)
        close()
    }
    drawPath(drop, color = c, style = thin)
}

private fun DrawScope.drawJcbHydraulicFilter(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawRoundRect(c, topLeft = Offset(s * 0.26f, s * 0.22f), size = Size(s * 0.48f, s * 0.56f), cornerRadius = CornerRadius(s * 0.06f, s * 0.06f), style = stroke)
    // Pleated mesh zigzag lines inside + oil wave
    val mesh = Path().apply {
        moveTo(s * 0.34f, s * 0.36f)
        lineTo(s * 0.44f, s * 0.54f)
        lineTo(s * 0.54f, s * 0.36f)
        lineTo(s * 0.66f, s * 0.54f)
    }
    drawPath(mesh, color = c, style = thin)
    drawLine(c, Offset(s * 0.32f, s * 0.66f), Offset(s * 0.68f, s * 0.66f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawJcbAirFilter(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Intake housing box with inward fan arrows + pleated element
    drawRoundRect(c, topLeft = Offset(s * 0.28f, s * 0.24f), size = Size(s * 0.50f, s * 0.52f), cornerRadius = CornerRadius(s * 0.06f, s * 0.06f), style = stroke)
    // Inward arrow on left
    drawLine(c, Offset(s * 0.12f, s * 0.50f), Offset(s * 0.36f, s * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.28f, s * 0.42f), Offset(s * 0.38f, s * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.28f, s * 0.58f), Offset(s * 0.38f, s * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Pleats right
    for (x in listOf(0.50f, 0.60f, 0.70f)) {
        drawLine(c, Offset(s * x, s * 0.32f), Offset(s * x, s * 0.68f), strokeWidth = thin.width, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawJcb4wd(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // H-frame chassis drivetrain with 4 wheels
    drawLine(c, Offset(s * 0.50f, s * 0.28f), Offset(s * 0.50f, s * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.26f, s * 0.28f), Offset(s * 0.74f, s * 0.28f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(s * 0.26f, s * 0.72f), Offset(s * 0.74f, s * 0.72f), strokeWidth = thin.width, cap = StrokeCap.Round)
    for (wx in listOf(0.18f, 0.72f)) {
        for (wy in listOf(0.18f, 0.62f)) {
            drawRoundRect(c, topLeft = Offset(s * wx, s * wy), size = Size(s * 0.10f, s * 0.20f), cornerRadius = CornerRadius(s * 0.03f, s * 0.03f))
        }
    }
}

private fun DrawScope.drawJcbStabilizerBoomLock(s: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Excavator boom & stabilizer leg angle + padlock warning
    val boom = Path().apply {
        moveTo(s * 0.16f, s * 0.74f)
        lineTo(s * 0.42f, s * 0.28f)
        lineTo(s * 0.72f, s * 0.42f)
        lineTo(s * 0.84f, s * 0.72f)
    }
    drawPath(boom, color = c, style = stroke)
    drawLine(c, Offset(s * 0.14f, s * 0.78f), Offset(s * 0.56f, s * 0.78f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Padlock center
    drawRoundRect(c, topLeft = Offset(s * 0.40f, s * 0.52f), size = Size(s * 0.20f, s * 0.20f), cornerRadius = CornerRadius(s * 0.03f, s * 0.03f), style = thin)
    drawArc(c, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(s * 0.44f, s * 0.40f), size = Size(s * 0.12f, s * 0.18f), style = thin)
}
