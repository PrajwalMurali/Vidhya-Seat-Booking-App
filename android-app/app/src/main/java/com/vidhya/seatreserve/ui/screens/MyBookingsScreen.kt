package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.ui.theme.BrandPurple
import com.vidhya.seatreserve.ui.theme.SeatAvailableBg
import com.vidhya.seatreserve.ui.theme.SeatAvailableGreen
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.TextPrimary
import com.vidhya.seatreserve.ui.viewmodel.SeatReserveUiState

@Composable
fun MyBookingsScreen(
    uiState: SeatReserveUiState,
    onOpenEntryPass: () -> Unit,
    onReleaseBooking: () -> Unit,
    onGoToMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Text(
            text = "My Bookings",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Unchecked holds auto-release after 15 minutes to keep the seat map honest.",
            fontSize = 13.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(18.dp))

        val booking = uiState.activeBooking
        if (booking == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "No Active Seat Reservation",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select any green seat at ${uiState.centerInfo.name} to hold it for 15 minutes.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onGoToMap,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                    ) {
                        Text("Browse Seat Map")
                    }
                }
            }
        } else {
            val isCheckedIn = booking.status == SeatStatus.CHECKED_IN
            val mins = uiState.remainingHoldSeconds / 60
            val secs = uiState.remainingHoldSeconds % 60

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = booking.centerName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isCheckedIn) SeatAvailableBg else Color(0xFFFEF3C7)
                        ) {
                            Text(
                                text = if (isCheckedIn) "CHECKED IN" else "HELD",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCheckedIn) SeatAvailableGreen else Color(0xFFB45309)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Seat ${booking.seatNumberLabel} • ${booking.floor.title} (${booking.floor.subtitle})",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Slot: ${booking.timeSlot.label.replace("\n", " ")} • ID: ${booking.bookingId}",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    if (!isCheckedIn) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Auto-releases in ${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPurple
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenEntryPass,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                        ) {
                            Text("Open Entry Pass")
                        }
                        OutlinedButton(
                            onClick = onReleaseBooking,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isCheckedIn) "Check Out" else "Cancel Hold")
                        }
                    }
                }
            }
        }
    }
}
