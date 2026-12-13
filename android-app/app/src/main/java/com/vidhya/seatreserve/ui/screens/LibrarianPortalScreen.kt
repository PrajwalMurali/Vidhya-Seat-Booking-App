package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidhya.seatreserve.R
import com.vidhya.seatreserve.domain.model.PricingPlan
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
import com.vidhya.seatreserve.ui.viewmodel.SavidhyaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibrarianPortalScreen(
    uiState: SavidhyaUiState,
    onCreateLibrary: (String, String, String, String, Int, PricingPlan) -> Unit,
    onUpdateLibrary: (String, String, String, String, String, Int, PricingPlan) -> Unit,
    onDeleteLibrary: (String) -> Unit,
    onToggleSeatStatus: (String, String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingCenter by remember { mutableStateOf<StudyCenter?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var active3DCenter by remember { mutableStateOf<StudyCenter?>(null) }
    var seatManagerCenterId by remember { mutableStateOf<String?>(null) }
    var deleteConfirmCenter by remember { mutableStateOf<StudyCenter?>(null) }

    val seatManagerCenter = uiState.centers.find { it.id == seatManagerCenterId }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = BmsCrimson,
                contentColor = Color.White
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add New Study Centre")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 84.dp)
        ) {
            // Librarian Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BmsCharcoal)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.savidhya_logo),
                                contentDescription = "SAVIDHYA Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Librarian Studio • SAVIDHYA",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "ID: ${uiState.userSession?.registrationCode ?: "SVD-CL-1001"} • Full CRUD",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(onClick = onLogout) {
                            Icon(Icons.Outlined.Logout, contentDescription = "Logout", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val totalSeats = uiState.centers.sumOf { it.totalSeats }
                    val freeSeats = uiState.centers.sumOf { it.freeSeatsCount }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiChip("Libraries", "${uiState.centers.size}", Modifier.weight(1f))
                        KpiChip("Total Seats", "$totalSeats", Modifier.weight(1f))
                        KpiChip("Vacant Now", "$freeSeats", Modifier.weight(1f))
                    }
                }
            }

            // Inline Seat Matrix Manager if a center is expanded
            if (seatManagerCenter != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, BmsCrimson)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Seat Matrix: ${seatManagerCenter.name}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                TextButton(onClick = { seatManagerCenterId = null }) {
                                    Text("Close")
                                }
                            }
                            Text(
                                text = "Tap any seat to toggle Vacant / Walk-in Occupied / Maintenance",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                seatManagerCenter.seats.forEach { seat ->
                                    val bg = when (seat.status) {
                                        SeatStatus.AVAILABLE -> SeatAvailableBg
                                        SeatStatus.HELD -> SeatHeldBg
                                        SeatStatus.OCCUPIED_WALKIN -> Color(0xFFE2E8F0)
                                        SeatStatus.MAINTENANCE -> Color(0xFFFEE2E2)
                                        else -> Color(0xFFFFE4E6)
                                    }
                                    val border = when (seat.status) {
                                        SeatStatus.AVAILABLE -> SeatAvailableGreen
                                        SeatStatus.HELD -> SeatHeldAmber
                                        else -> SeatOccupiedBorder
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(width = 36.dp, height = 28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bg)
                                            .border(1.dp, border, RoundedCornerShape(6.dp))
                                            .clickable { onToggleSeatStatus(seatManagerCenter.id, seat.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = seat.numberLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Library CRUD List
            items(uiState.centers, key = { "lib-${it.id}" }) { center ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(center.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                                Text(
                                    "${center.freeSeatsCount}/${center.totalSeats} seats free • ${center.openHours}",
                                    fontSize = 12.sp,
                                    color = SeatAvailableGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Day ₹${center.pricing.dailyRateInr} | Wk ₹${center.pricing.weeklyRateInr} | Mo ₹${center.pricing.monthlyRateInr} | Yr ₹${center.pricing.yearlyRateInr}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }

                            Row {
                                IconButton(onClick = { active3DCenter = center }) {
                                    Icon(Icons.Outlined.ViewInAr, contentDescription = "3D View", tint = BmsCharcoal)
                                }
                                IconButton(onClick = { editingCenter = center }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit Library", tint = BmsCharcoal)
                                }
                                IconButton(onClick = { deleteConfirmCenter = center }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete Library", tint = BmsCrimson)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                seatManagerCenterId = if (seatManagerCenterId == center.id) null else center.id
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (seatManagerCenterId == center.id) "Hide Seat Matrix" else "Manage Seats (${center.totalSeats})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    // Create or Edit Library Dialog
    if (showCreateDialog || editingCenter != null) {
        LibraryFormDialog(
            initial = editingCenter,
            onDismiss = {
                showCreateDialog = false
                editingCenter = null
            },
            onSave = { name, address, phone, hours, seats, pricing ->
                val target = editingCenter
                if (target == null) {
                    onCreateLibrary(name, address, phone, hours, seats, pricing)
                } else {
                    onUpdateLibrary(target.id, name, address, phone, hours, seats, pricing)
                }
                showCreateDialog = false
                editingCenter = null
            }
        )
    }

    // 3D Room View Dialog for Librarian
    active3DCenter?.let { center ->
        AlertDialog(
            onDismissRequest = { active3DCenter = null },
            title = { Text("3D Library View", fontWeight = FontWeight.Bold) },
            text = { Room3DCanvas(centerName = center.name, seats = center.seats) },
            confirmButton = {
                TextButton(onClick = { active3DCenter = null }) { Text("Close") }
            }
        )
    }

    // Delete Confirmation Dialog
    deleteConfirmCenter?.let { center ->
        AlertDialog(
            onDismissRequest = { deleteConfirmCenter = null },
            title = { Text("Delete Study Centre?") },
            text = { Text("Remove ${center.name} from Chandra Layout listings?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLibrary(center.id)
                        deleteConfirmCenter = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmCenter = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun KpiChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, color = Color(0xFFCBD5E1), fontSize = 11.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun LibraryFormDialog(
    initial: StudyCenter?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, PricingPlan) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "Chandra Layout, Bengaluru 560040") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var hours by remember { mutableStateOf(initial?.openHours ?: "Open 24 hours") }
    var seats by remember { mutableStateOf((initial?.totalSeats ?: 40).toString()) }
    var daily by remember { mutableStateOf((initial?.pricing?.dailyRateInr ?: 90).toString()) }
    var weekly by remember { mutableStateOf((initial?.pricing?.weeklyRateInr ?: 500).toString()) }
    var monthly by remember { mutableStateOf((initial?.pricing?.monthlyRateInr ?: 1700).toString()) }
    var yearly by remember { mutableStateOf((initial?.pricing?.yearlyRateInr ?: 17000).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Study Centre" else "Edit Study Centre", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Library Name") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Open Hours") }, singleLine = true)
                OutlinedTextField(value = seats, onValueChange = { seats = it }, label = { Text("Total Seats (12-80)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = daily, onValueChange = { daily = it }, label = { Text("Daily ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = weekly, onValueChange = { weekly = it }, label = { Text("Weekly ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = monthly, onValueChange = { monthly = it }, label = { Text("Monthly ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = yearly, onValueChange = { yearly = it }, label = { Text("Yearly ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name,
                            address,
                            phone,
                            hours,
                            seats.toIntOrNull() ?: 40,
                            PricingPlan(
                                dailyRateInr = daily.toIntOrNull() ?: 90,
                                weeklyRateInr = weekly.toIntOrNull() ?: 500,
                                monthlyRateInr = monthly.toIntOrNull() ?: 1700,
                                yearlyRateInr = yearly.toIntOrNull() ?: 17000
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
