package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.ui.theme.BrandPurple
import com.vidhya.seatreserve.ui.theme.SeatAvailableGreen
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.TextPrimary
import com.vidhya.seatreserve.ui.viewmodel.SeatReserveUiState

@Composable
fun EntryPassScreen(
    uiState: SeatReserveUiState,
    onSimulateQrCheckIn: () -> Unit,
    onReleaseBooking: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Digital Entry Pass",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Scan at SMS Study Centre entrance to confirm your seat.",
            fontSize = 13.sp,
            color = TextMuted,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        val booking = uiState.activeBooking
        if (booking == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No Active QR Pass",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reserve a seat on the Seat Map to generate your entry QR.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            }
        } else {
            val isCheckedIn = booking.status == SeatStatus.CHECKED_IN
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = booking.centerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = BrandPurple
                    )
                    Text(
                        text = "Seat ${booking.seatNumberLabel} • ${booking.floor.title}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )

                    DeterministicQrPreview(seed = booking.qrToken)

                    Text(
                        text = "Token: ${booking.qrToken}",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    if (!isCheckedIn) {
                        Button(
                            onClick = onSimulateQrCheckIn,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SeatAvailableGreen)
                        ) {
                            Text("Simulate QR Scan Check-In")
                        }
                    } else {
                        Text(
                            text = "Verified & Checked In",
                            color = SeatAvailableGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onReleaseBooking,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isCheckedIn) "Check Out & Free Seat" else "Cancel Hold")
                    }
                }
            }
        }
    }
}

@Composable
private fun DeterministicQrPreview(seed: String) {
    val gridSize = 11
    val hash = seed.hashCode()
    Canvas(modifier = Modifier.size(160.dp)) {
        val cell = size.width / gridSize
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val isFinder = (r < 3 && c < 3) || (r < 3 && c >= gridSize - 3) || (r >= gridSize - 3 && c < 3)
                val filled = isFinder || (((hash ushr ((r * 3 + c) % 24)) + r * c) % 2 == 0)
                if (filled) {
                    drawRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell - 1f, cell - 1f)
                    )
                }
            }
        }
    }
}
