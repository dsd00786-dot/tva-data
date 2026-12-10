package com.techvehicle.app.ui.components.knowledge

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.techvehicle.app.data.knowledge.KnowledgeSourceProvenance
import com.techvehicle.app.data.knowledge.ManufacturerBrand
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem

@Composable
fun ManufacturerBrandBadge(
    brand: ManufacturerBrand,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val primary = Color(brand.primaryColorHex)
    val secondary = Color(brand.secondaryColorHex)
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(primary.copy(alpha = 0.92f), secondary.copy(alpha = 0.96f))
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (brand.customLogoUri.isNotBlank()) {
            AsyncImage(
                model = Uri.parse(brand.customLogoUri),
                contentDescription = "${brand.name} logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = Stroke(width = w * 0.06f)

                when (brand.id) {
                    "mg_motor_india" -> {
                        val oct = Path().apply {
                            moveTo(w * 0.30f, h * 0.06f)
                            lineTo(w * 0.70f, h * 0.06f)
                            lineTo(w * 0.94f, h * 0.30f)
                            lineTo(w * 0.94f, h * 0.70f)
                            lineTo(w * 0.70f, h * 0.94f)
                            lineTo(w * 0.30f, h * 0.94f)
                            lineTo(w * 0.06f, h * 0.70f)
                            lineTo(w * 0.06f, h * 0.30f)
                            close()
                        }
                        drawPath(oct, color = Color.White.copy(alpha = 0.35f), style = stroke)
                    }
                    "jcb_india" -> {
                        val hex = Path().apply {
                            moveTo(w * 0.50f, h * 0.05f)
                            lineTo(w * 0.92f, h * 0.27f)
                            lineTo(w * 0.92f, h * 0.73f)
                            lineTo(w * 0.50f, h * 0.95f)
                            lineTo(w * 0.08f, h * 0.73f)
                            lineTo(w * 0.08f, h * 0.27f)
                            close()
                        }
                        drawPath(hex, color = Color(0xFF0F172A).copy(alpha = 0.45f), style = stroke)
                    }
                    else -> {
                        drawArc(
                            color = Color.White.copy(alpha = 0.28f),
                            startAngle = 210f,
                            sweepAngle = 260f,
                            useCenter = false,
                            style = stroke
                        )
                    }
                }
            }
            Text(
                text = brand.shortCode.take(5),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (brand.shortCode.length >= 5) 10.sp else 12.sp,
                    letterSpacing = 0.6.sp
                ),
                color = if (brand.id == "jcb_india") Color(0xFF0F172A) else Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun KnowledgeProvenanceChip(
    badgeText: String,
    isAiUnverified: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isAiUnverified) {
        Color(0xFFF59E0B).copy(alpha = 0.18f)
    } else {
        Color(0xFF10B981).copy(alpha = 0.16f)
    }
    val fgColor = if (isAiUnverified) Color(0xFFD97706) else Color(0xFF059669)
    Surface(
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isAiUnverified) Icons.Rounded.AutoAwesome else Icons.Rounded.Verified,
                contentDescription = badgeText,
                tint = fgColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = fgColor
            )
        }
    }
}

@Composable
fun TechnicalSchematicCanvas(
    drawing: TechnicalDrawingItem,
    height: Dp = 185.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Color(0xFF07142B))
            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.42f), shape)
    ) {
        if (drawing.customAttachmentUri.isNotBlank() &&
            !drawing.customAttachmentUri.endsWith(".pdf", ignoreCase = true)
        ) {
            AsyncImage(
                model = Uri.parse(drawing.customAttachmentUri),
                contentDescription = drawing.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(6.dp)
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val gridStep = 24.dp.toPx()
                val gridColor = Color(0xFF1E3A8A).copy(alpha = 0.38f)

                var x = gridStep
                while (x < w) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    x += gridStep
                }
                var y = gridStep
                while (y < h) {
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    y += gridStep
                }

                val cyan = Color(0xFF38BDF8)
                val amber = Color(0xFFFACC15)
                val green = Color(0xFF34D399)
                val red = Color(0xFFF87171)

                when (drawing.schematicPresetKey) {
                    "HYDRAULIC_CIRCUIT" -> {
                        // Reservoir -> Pump -> MRV Relief -> Valve Spool -> Cylinder
                        drawRoundRect(cyan, Offset(w * 0.06f, h * 0.62f), Size(w * 0.16f, h * 0.24f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                        drawCircle(amber, radius = h * 0.12f, center = Offset(w * 0.34f, h * 0.72f), style = Stroke(3f))
                        drawLine(amber, Offset(w * 0.22f, h * 0.72f), Offset(w * 0.28f, h * 0.72f), strokeWidth = 3f)
                        // Pressure main line up to valve block
                        drawLine(red, Offset(w * 0.34f, h * 0.60f), Offset(w * 0.34f, h * 0.28f), strokeWidth = 3.5f)
                        drawLine(red, Offset(w * 0.34f, h * 0.28f), Offset(w * 0.54f, h * 0.28f), strokeWidth = 3.5f)
                        // MRV Relief branch
                        drawRoundRect(amber, Offset(w * 0.42f, h * 0.44f), Size(w * 0.14f, h * 0.16f), CornerRadius(4f, 4f), style = Stroke(2.5f))
                        drawLine(cyan, Offset(w * 0.49f, h * 0.60f), Offset(w * 0.14f, h * 0.62f), strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                        // Spool Block & Boom Actuator
                        drawRoundRect(green, Offset(w * 0.54f, h * 0.18f), Size(w * 0.18f, h * 0.22f), CornerRadius(6f, 6f), style = Stroke(3f))
                        drawLine(green, Offset(w * 0.72f, h * 0.24f), Offset(w * 0.80f, h * 0.24f), strokeWidth = 3f)
                        drawRoundRect(cyan, Offset(w * 0.80f, h * 0.16f), Size(w * 0.14f, h * 0.60f), CornerRadius(8f, 8f), style = Stroke(3f))
                    }
                    "CONNECTOR_PINOUT" -> {
                        // 2-Bay ECU Connector Pin Matrix
                        drawRoundRect(cyan, Offset(w * 0.10f, h * 0.16f), Size(w * 0.80f, h * 0.68f), CornerRadius(14f, 14f), style = Stroke(3f))
                        val cols = 6
                        val rows = 3
                        val startX = w * 0.18f
                        val startY = h * 0.28f
                        val gapX = (w * 0.64f) / (cols - 1)
                        val gapY = (h * 0.44f) / (rows - 1)
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val cx = startX + c * gapX
                                val cy = startY + r * gapY
                                val pinColor = when {
                                    r == 0 && c < 2 -> red
                                    r == 1 && c in 2..3 -> amber
                                    else -> green
                                }
                                drawCircle(pinColor, radius = 6.dp.toPx(), center = Offset(cx, cy))
                                drawCircle(Color.White.copy(alpha = 0.55f), radius = 8.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.5f))
                            }
                        }
                    }
                    "EV_HV_TOPOLOGY" -> {
                        // HV Battery -> MSD -> Contactor -> Inverter -> PMSM
                        drawRoundRect(amber, Offset(w * 0.06f, h * 0.26f), Size(w * 0.22f, h * 0.48f), CornerRadius(8f, 8f), style = Stroke(3f))
                        drawRoundRect(red, Offset(w * 0.36f, h * 0.34f), Size(w * 0.14f, h * 0.32f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                        drawRoundRect(cyan, Offset(w * 0.58f, h * 0.28f), Size(w * 0.16f, h * 0.44f), CornerRadius(8f, 8f), style = Stroke(3f))
                        drawCircle(green, radius = h * 0.18f, center = Offset(w * 0.87f, h * 0.50f), style = Stroke(3.5f))
                        drawLine(amber, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.36f, h * 0.42f), strokeWidth = 3.5f)
                        drawLine(amber, Offset(w * 0.50f, h * 0.42f), Offset(w * 0.58f, h * 0.42f), strokeWidth = 3.5f)
                        drawLine(green, Offset(w * 0.74f, h * 0.38f), Offset(w * 0.80f, h * 0.38f), strokeWidth = 3f)
                        drawLine(green, Offset(w * 0.74f, h * 0.50f), Offset(w * 0.79f, h * 0.50f), strokeWidth = 3f)
                        drawLine(green, Offset(w * 0.74f, h * 0.62f), Offset(w * 0.80f, h * 0.62f), strokeWidth = 3f)
                    }
                    else -> {
                        // Central ECU / Engine controller bus connected to 4 sensor nodes
                        drawRoundRect(cyan, Offset(w * 0.36f, h * 0.28f), Size(w * 0.28f, h * 0.44f), CornerRadius(10f, 10f), style = Stroke(3f))
                        val nodes = listOf(
                            Offset(w * 0.14f, h * 0.26f) to red,
                            Offset(w * 0.14f, h * 0.74f) to amber,
                            Offset(w * 0.86f, h * 0.26f) to green,
                            Offset(w * 0.86f, h * 0.74f) to cyan
                        )
                        nodes.forEach { (pt, col) ->
                            drawCircle(col, radius = 14.dp.toPx(), center = pt, style = Stroke(2.5f))
                            drawLine(col.copy(alpha = 0.85f), pt, Offset(w * 0.50f, h * 0.50f), strokeWidth = 2.2f)
                        }
                    }
                }
            }
        }

        // Engineering Title Overlay Tag
        Surface(
            color = Color(0xFF020617).copy(alpha = 0.82f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Text(
                text = drawing.drawingType.label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = Color(0xFF38BDF8),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Surface(
            color = Color(0xFF020617).copy(alpha = 0.82f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Text(
                text = "${drawing.vehicleCategory.shortName} CAD • ${drawing.manufacturerName}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
