package com.vidhya.seatreserve.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.vidhya.seatreserve.domain.model.PlanType
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.SeatSection
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenter
import com.vidhya.seatreserve.ui.theme.BmsCharcoal
import com.vidhya.seatreserve.ui.theme.BmsCrimson
import com.vidhya.seatreserve.ui.theme.SeatAvailableBg
import com.vidhya.seatreserve.ui.theme.SeatAvailableGreen
import com.vidhya.seatreserve.ui.theme.SeatHeldAmber
import com.vidhya.seatreserve.ui.theme.SeatHeldBg
import com.vidhya.seatreserve.ui.theme.SeatOccupiedBg
import com.vidhya.seatreserve.ui.theme.SeatOccupiedBorder
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.TextPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeatBookingScreen(
    center: StudyCenter,
    selectedSeatId: String?,
    selectedPlan: PlanType,
    hasActiveBooking: Boolean,
    onBack: () -> Unit,
    onSelectSeat: (String) -> Unit,
    onSelectPlan: (PlanType) -> Unit,
    onHoldSeat: () -> Unit,
    onBookAndPay: () -> Unit,
    modifier: Modifier = Modifier
) {
    var show3DRoom by remember { mutableStateOf(true) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    val selectedSeat = center.seats.find { it.id == selectedSeatId }
    val amountInr = center.pricing.priceFor(selectedPlan)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Dark BookMyShow Event Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BmsCharcoal)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = center.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${center.freeSeatsCount} of ${center.totalSeats} seats free • ${center.openHours}",
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp
                )
            }
            TextButton(onClick = { show3DRoom = !show3DRoom }) {
                Text(
                    text = if (show3DRoom) "Hide 3D" else "3D View",
                    color = Color(0xFFFDA4AF),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            val context = LocalContext.current
            val dialNumber = center.phone.filter { it.isDigit() || it == '+' }

            // Address & Contact Info + Quick Actions
            Text(
                text = "${center.address} • Ph: ${center.phone}",
                fontSize = 12.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (center.directionsUrl.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, center.directionsUrl.toUri())
                                runCatching { context.startActivity(intent) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Directions,
                                contentDescription = "Open Directions",
                                tint = BmsCrimson,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Directions",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                }

                if (dialNumber.length >= 7) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val intent = Intent(Intent.ACTION_DIAL, "tel:$dialNumber".toUri())
                                runCatching { context.startActivity(intent) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = "Call Centre",
                                tint = SeatAvailableGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Call Desk",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3D Interactive View
            if (show3DRoom) {
                Room3DCanvas(
                    centerName = center.name,
                    seats = center.seats,
                    selectedSeatId = selectedSeatId
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Daily / Weekly / Monthly / Yearly Plan Selector
            Text(
                text = "Select Plan Duration",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlanType.entries.forEach { plan ->
                    val isSelected = plan == selectedPlan
                    val price = center.pricing.priceFor(plan)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectPlan(plan) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) Color(0xFFFFF1F2) else Color.White,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) BmsCrimson else SeatOccupiedBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = plan.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) BmsCrimson else TextPrimary
                            )
                            Text(
                                text = "₹$price",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SeatLegendDot("Available", SeatAvailableGreen, SeatAvailableBg)
                SeatLegendDot("Held", SeatHeldAmber, SeatHeldBg)
                SeatLegendDot("Occupied", SeatOccupiedBorder, SeatOccupiedBg)
                SeatLegendDot("Selected", BmsCrimson, BmsCrimson)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BookMyShow-style Seat Map
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "FRONT DESK & ENTRANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextMuted,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    SeatSection.entries.forEach { section ->
                        val sectionSeats = center.seats.filter { it.section == section }
                        if (sectionSeats.isNotEmpty()) {
                            Text(
                                text = section.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                sectionSeats.forEach { seat ->
                                    BmsSeatChip(
                                        seat = seat,
                                        isSelected = seat.id == selectedSeatId,
                                        onClick = { onSelectSeat(seat.id) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hold Seat OR Book & Pay Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onHoldSeat,
                    enabled = selectedSeat != null && !hasActiveBooking,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Hold 15m Free",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = { showPaymentDialog = true },
                    enabled = selectedSeat != null && !hasActiveBooking,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
                ) {
                    Text(
                        text = when {
                            hasActiveBooking -> "Free Active Seat First"
                            selectedSeat != null -> "Book ${selectedSeat.numberLabel} • Pay ₹$amountInr"
                            else -> "Select a Seat"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (showPaymentDialog && selectedSeat != null) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text("BookMyShow-Style Checkout", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Centre: ${center.name}", fontWeight = FontWeight.SemiBold)
                    Text("Seat: ${selectedSeat.numberLabel} (${selectedSeat.section.label})")
                    Text("Plan: ${selectedPlan.label} (${selectedPlan.unitLabel})")
                    Text("Total Payable: ₹$amountInr", fontWeight = FontWeight.ExtraBold, color = BmsCrimson)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Payment Method: UPI Intent (GPay / PhonePe / Paytm)", fontSize = 12.sp, color = TextMuted)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPaymentDialog = false
                        onBookAndPay()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
                ) {
                    Text("Pay ₹$amountInr Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun BmsSeatChip(seat: Seat, isSelected: Boolean, onClick: () -> Unit) {
    val isAvailable = seat.status == SeatStatus.AVAILABLE
    val bg = when {
        isSelected -> BmsCrimson
        isAvailable -> SeatAvailableBg
        seat.status == SeatStatus.HELD -> SeatHeldBg
        else -> SeatOccupiedBg
    }
    val border = when {
        isSelected -> BmsCrimson
        isAvailable -> SeatAvailableGreen
        seat.status == SeatStatus.HELD -> SeatHeldAmber
        else -> SeatOccupiedBorder
    }
    val textColor = when {
        isSelected -> Color.White
        isAvailable -> SeatAvailableGreen
        seat.status == SeatStatus.HELD -> SeatHeldAmber
        else -> TextMuted
    }

    Box(
        modifier = Modifier
            .size(width = 36.dp, height = 30.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(7.dp))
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
private fun SeatLegendDot(label: String, border: Color, fill: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fill)
                .border(1.5.dp, border, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = TextMuted)
    }
}
