package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidhya.seatreserve.R
import com.vidhya.seatreserve.domain.model.FloorZone
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.SeatSection
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.TimeSlot
import com.vidhya.seatreserve.ui.theme.BrandPurple
import com.vidhya.seatreserve.ui.theme.BrandPurpleAccent
import com.vidhya.seatreserve.ui.theme.SeatAvailableBg
import com.vidhya.seatreserve.ui.theme.SeatAvailableGreen
import com.vidhya.seatreserve.ui.theme.SeatOccupiedBg
import com.vidhya.seatreserve.ui.theme.SeatOccupiedBorder
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.TextPrimary
import com.vidhya.seatreserve.ui.viewmodel.SeatReserveUiState

@Composable
fun SeatMapScreen(
    uiState: SeatReserveUiState,
    onSelectFloor: (FloorZone) -> Unit,
    onSelectSeat: (Seat) -> Unit,
    onSelectTimeSlot: (TimeSlot) -> Unit,
    onReserveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedSeat = uiState.seatsOnFloor.find { it.id == uiState.selectedSeatId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        // Deep Purple Header with SAVIDHYA Logo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandPurple)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.savidhya_logo),
                contentDescription = "SAVIDHYA Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "SAVIDHYA • Study Space Network",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${uiState.centerInfo.name} • ${uiState.freeSeatsCount} of ${uiState.totalSeatsCount} seats free",
                    color = Color(0xFFDDD6FE),
                    fontSize = 12.sp
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            // Floor Selector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloorZone.entries.forEach { floor ->
                    val isSelected = floor == uiState.selectedFloor
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectFloor(floor) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) BrandPurple else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) BrandPurple else SeatOccupiedBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = floor.title,
                                color = if (isSelected) Color.White else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = floor.subtitle,
                                color = if (isSelected) Color(0xFFEDE9FE) else TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(label = "Available", borderColor = SeatAvailableGreen, fillColor = SeatAvailableBg)
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(label = "Occupied", borderColor = SeatOccupiedBorder, fillColor = SeatOccupiedBg)
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(label = "Selected", borderColor = BrandPurpleAccent, fillColor = BrandPurpleAccent)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Seat Map Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val zoneASeats = uiState.seatsOnFloor.filter { it.section == SeatSection.SILENT_ZONE_A }
                    val zoneBSeats = uiState.seatsOnFloor.filter { it.section == SeatSection.SILENT_ZONE_B }
                    val windowSeats = uiState.seatsOnFloor.filter { it.section == SeatSection.WINDOW_ROW }

                    ZoneHeader("SILENT ZONE A")
                    Spacer(modifier = Modifier.height(8.dp))
                    DualBankDeskGrid(
                        seats = zoneASeats,
                        selectedSeatId = uiState.selectedSeatId,
                        onSelectSeat = onSelectSeat
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9)
                        ) {
                            Text(
                                text = "LIFT / STAIRS",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    ZoneHeader("SILENT ZONE B")
                    Spacer(modifier = Modifier.height(8.dp))
                    DualBankDeskGrid(
                        seats = zoneBSeats,
                        selectedSeatId = uiState.selectedSeatId,
                        onSelectSeat = onSelectSeat
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    ZoneHeader("WINDOW ROW")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        windowSeats.forEach { seat ->
                            SeatChip(
                                seat = seat,
                                isSelected = seat.id == uiState.selectedSeatId,
                                onClick = { onSelectSeat(seat) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tap a green seat on the map to select it.",
                fontSize = 13.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Time-Slot Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeSlot.entries.forEach { slot ->
                    val isSelected = slot == uiState.selectedTimeSlot
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTimeSlot(slot) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) BrandPurple else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) BrandPurple else SeatOccupiedBorder
                        )
                    ) {
                        Text(
                            text = slot.label,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            color = if (isSelected) Color.White else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Reserve CTA
            Button(
                onClick = onReserveClick,
                enabled = selectedSeat != null && uiState.activeBooking == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandPurple,
                    disabledContainerColor = Color(0xFFCBD5E1)
                )
            ) {
                Text(
                    text = when {
                        uiState.activeBooking != null -> "Active Booking In Progress"
                        selectedSeat != null -> "Reserve Seat ${selectedSeat.numberLabel} (15m Hold)"
                        else -> "Select a seat first"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun ZoneHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextMuted,
        letterSpacing = 0.6.sp
    )
}

@Composable
private fun DualBankDeskGrid(
    seats: List<Seat>,
    selectedSeatId: String?,
    onSelectSeat: (Seat) -> Unit
) {
    val leftBank = seats.take(8)
    val rightBank = seats.drop(8).take(8)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SeatBank(seats = leftBank, selectedSeatId = selectedSeatId, onSelectSeat = onSelectSeat)
        SeatBank(seats = rightBank, selectedSeatId = selectedSeatId, onSelectSeat = onSelectSeat)
    }
}

@Composable
private fun SeatBank(
    seats: List<Seat>,
    selectedSeatId: String?,
    onSelectSeat: (Seat) -> Unit
) {
    val topRow = seats.take(4)
    val bottomRow = seats.drop(4).take(4)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            topRow.forEach { seat ->
                SeatChip(seat = seat, isSelected = seat.id == selectedSeatId, onClick = { onSelectSeat(seat) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            bottomRow.forEach { seat ->
                SeatChip(seat = seat, isSelected = seat.id == selectedSeatId, onClick = { onSelectSeat(seat) })
            }
        }
    }
}

@Composable
private fun SeatChip(
    seat: Seat,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isAvailable = seat.status == SeatStatus.AVAILABLE
    val bgColor = when {
        isSelected -> BrandPurpleAccent
        isAvailable -> SeatAvailableBg
        else -> SeatOccupiedBg
    }
    val borderColor = when {
        isSelected -> BrandPurpleAccent
        isAvailable -> SeatAvailableGreen
        else -> SeatOccupiedBorder
    }
    val textColor = when {
        isSelected -> Color.White
        isAvailable -> SeatAvailableGreen
        else -> TextMuted
    }

    Box(
        modifier = Modifier
            .size(width = 34.dp, height = 28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(6.dp))
            .clickable(enabled = isAvailable) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = seat.numberLabel,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LegendItem(label: String, borderColor: Color, fillColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fillColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 12.sp, color = TextMuted)
    }
}
