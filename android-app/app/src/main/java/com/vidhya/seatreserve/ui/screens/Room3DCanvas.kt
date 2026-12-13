package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.ui.theme.BmsCharcoal
import com.vidhya.seatreserve.ui.theme.BmsCrimson
import com.vidhya.seatreserve.ui.theme.SeatAvailableGreen
import com.vidhya.seatreserve.ui.theme.SeatHeldAmber
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 3D perspective room renderer in pure Jetpack Compose Canvas.
 * Drag horizontally/vertically to orbit around the library hall and inspect live desks.
 */
@Composable
fun Room3DCanvas(
    centerName: String,
    seats: List<Seat>,
    modifier: Modifier = Modifier
) {
    var yaw by remember { mutableFloatStateOf(0.65f) }
    var pitch by remember { mutableFloatStateOf(0.42f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
            .background(BmsCharcoal, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    yaw += dragAmount.x * 0.008f
                    pitch = (pitch + dragAmount.y * 0.006f).coerceIn(0.18f, 1.05f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f + 24f
            val scale = size.minDimension * 0.14f

            fun project(x: Float, y: Float, z: Float): Offset {
                val cosY = cos(yaw)
                val sinY = sin(yaw)
                val cosP = cos(pitch)
                val sinP = sin(pitch)

                val rx = x * cosY - z * sinY
                val rz = x * sinY + z * cosY
                val ry = y * cosP - rz * sinP
                val depth = 10f + (y * sinP + rz * cosP)
                val perspective = 10f / depth.coerceAtLeast(2.5f)
                return Offset(cx + rx * scale * perspective, cy - ry * scale * perspective)
            }

            // Floor slab
            drawQuad(
                ::project,
                Triple(-3.2f, 0f, -2.8f),
                Triple(3.2f, 0f, -2.8f),
                Triple(3.2f, 0f, 2.8f),
                Triple(-3.2f, 0f, 2.8f),
                Color(0xFFD8C3A5)
            )

            // Back wall
            drawQuad(
                ::project,
                Triple(-3.2f, 0f, -2.8f),
                Triple(3.2f, 0f, -2.8f),
                Triple(3.2f, 2.4f, -2.8f),
                Triple(-3.2f, 2.4f, -2.8f),
                Color(0xFFEAE7DC)
            )

            // Left wall
            drawQuad(
                ::project,
                Triple(-3.2f, 0f, -2.8f),
                Triple(-3.2f, 0f, 2.8f),
                Triple(-3.2f, 2.4f, 2.8f),
                Triple(-3.2f, 2.4f, -2.8f),
                Color(0xFFDCD7C9)
            )

            // Window on back wall
            drawQuad(
                ::project,
                Triple(-1.0f, 0.9f, -2.76f),
                Triple(1.2f, 0.9f, -2.76f),
                Triple(1.2f, 1.9f, -2.76f),
                Triple(-1.0f, 1.9f, -2.76f),
                Color(0xFF8ECAE6)
            )

            // Render up to 16 study desks in a 4x4 3D grid inside the room
            val previewSeats = seats.take(16)
            previewSeats.forEachIndexed { idx, seat ->
                val row = idx / 4
                val col = idx % 4
                val dx = -2.1f + col * 1.4f
                val dz = -1.7f + row * 1.15f

                val deskColor = when (seat.status) {
                    SeatStatus.AVAILABLE -> SeatAvailableGreen
                    SeatStatus.HELD -> SeatHeldAmber
                    SeatStatus.BOOKED_PAID, SeatStatus.CHECKED_IN -> BmsCrimson
                    else -> Color(0xFF64748B)
                }

                // Desk top
                drawQuad(
                    ::project,
                    Triple(dx - 0.42f, 0.45f, dz - 0.28f),
                    Triple(dx + 0.42f, 0.45f, dz - 0.28f),
                    Triple(dx + 0.42f, 0.45f, dz + 0.28f),
                    Triple(dx - 0.42f, 0.45f, dz + 0.28f),
                    deskColor
                )
                // Desk front panel
                drawQuad(
                    ::project,
                    Triple(dx - 0.42f, 0f, dz + 0.28f),
                    Triple(dx + 0.42f, 0f, dz + 0.28f),
                    Triple(dx + 0.42f, 0.45f, dz + 0.28f),
                    Triple(dx - 0.42f, 0.45f, dz + 0.28f),
                    deskColor.copy(alpha = 0.72f)
                )
            }
        }

        // Overlay HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.55f)
            ) {
                Text(
                    text = "3D View • $centerName",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.55f)
            ) {
                Text(
                    text = "Drag to Rotate",
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawQuad(
    project: (Float, Float, Float) -> Offset,
    p1: Triple<Float, Float, Float>,
    p2: Triple<Float, Float, Float>,
    p3: Triple<Float, Float, Float>,
    p4: Triple<Float, Float, Float>,
    color: Color
) {
    val a = project(p1.first, p1.second, p1.third)
    val b = project(p2.first, p2.second, p2.third)
    val c = project(p3.first, p3.second, p3.third)
    val d = project(p4.first, p4.second, p4.third)
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        lineTo(d.x, d.y)
        close()
    }
    drawPath(path = path, color = color)
}
