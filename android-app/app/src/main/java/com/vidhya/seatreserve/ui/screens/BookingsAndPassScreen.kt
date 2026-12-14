package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.vidhya.seatreserve.ui.theme.BmsCharcoal
import com.vidhya.seatreserve.ui.theme.BmsCrimson
import com.vidhya.seatreserve.ui.theme.SeatAvailableBg
import com.vidhya.seatreserve.ui.theme.SeatAvailableGreen
import com.vidhya.seatreserve.ui.theme.SeatHeldAmber
import com.vidhya.seatreserve.ui.theme.SeatHeldBg
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.TextPrimary
import com.vidhya.seatreserve.ui.viewmodel.SavidhyaUiState

@Composable
fun BookingsAndPassScreen(
    uiState: SavidhyaUiState,
    onPayHold: () -> Unit,
    onSimulateQrCheckIn: () -> Unit,
    onFreeSeat: () -> Unit,
    onBrowseCenters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BmsCharcoal)
                .padding(18.dp)
        ) {
            Text(
                text = "My Seat & Entry Pass",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Manage your hold, payment, QR check-in, or free your seat",
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            val booking = uiState.activeBooking
            if (booking == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Active Seat Booking",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pick any Chandra Layout study centre to hold or book a seat.",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onBrowseCenters,
                            colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
                        ) {
                            Text("Explore Study Centres")
                        }
                    }
                }
            } else {
                val isHeld = booking.status == SeatStatus.HELD
                val isCheckedIn = booking.status == SeatStatus.CHECKED_IN
                val mins = uiState.remainingHoldSeconds / 60
                val secs = uiState.remainingHoldSeconds % 60

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = booking.bookingId,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isHeld) SeatHeldBg else SeatAvailableBg
                            ) {
                                Text(
                                    text = when (booking.status) {
                                        SeatStatus.HELD -> "HELD (UNPAID)"
                                        SeatStatus.BOOKED_PAID -> "PAID • CONFIRMED"
                                        SeatStatus.CHECKED_IN -> "CHECKED IN"
                                        else -> booking.status.name
                                    },
                                    color = if (isHeld) SeatHeldAmber else SeatAvailableGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = booking.centerName,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Seat ${booking.seatNumberLabel} • ${booking.planType.label} Plan (₹${booking.amountInr})",
                            fontSize = 13.sp,
                            color = TextMuted
                        )

                        if (isHeld) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Auto-releases in ${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BmsCrimson
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(14.dp))
                        QrMatrixPreview(seed = booking.qrToken)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("QR Token: ${booking.qrToken}", fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF8FAFC)
                        ) {
                            Text(
                                text = "Show this QR pass at the library reception desk",
                                fontSize = 11.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        if (isHeld) {
                            Button(
                                onClick = onPayHold,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
                            ) {
                                Text("Pay ₹${booking.amountInr} & Confirm Seat")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (!isCheckedIn) {
                            Button(
                                onClick = onSimulateQrCheckIn,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = SeatAvailableGreen)
                            ) {
                                Text("Simulate QR Check-In at Desk")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        OutlinedButton(
                            onClick = onFreeSeat,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Free Seat / Check Out", color = BmsCrimson, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QrMatrixPreview(seed: String) {
    val gridSize = 11
    val hash = seed.hashCode()
    Canvas(modifier = Modifier.size(150.dp)) {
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
