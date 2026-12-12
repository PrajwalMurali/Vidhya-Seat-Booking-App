package com.vidhya.seatreserve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vidhya.seatreserve.ui.screens.EntryPassScreen
import com.vidhya.seatreserve.ui.screens.MyBookingsScreen
import com.vidhya.seatreserve.ui.screens.SeatMapScreen
import com.vidhya.seatreserve.ui.theme.BrandPurple
import com.vidhya.seatreserve.ui.theme.VidhyaSeatReserveTheme
import com.vidhya.seatreserve.ui.viewmodel.SeatReserveViewModel

enum class BottomTab(val label: String) {
    SEAT_MAP("Seat map"),
    MY_BOOKINGS("My bookings"),
    ENTRY_PASS("Entry pass")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VidhyaSeatReserveTheme {
                VidhyaSeatReserveApp()
            }
        }
    }
}

@Composable
fun VidhyaSeatReserveApp(vm: SeatReserveViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(BottomTab.SEAT_MAP) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = activeTab == BottomTab.SEAT_MAP,
                    onClick = { activeTab = BottomTab.SEAT_MAP },
                    icon = { Icon(Icons.Outlined.EventSeat, contentDescription = null) },
                    label = { Text(BottomTab.SEAT_MAP.label) }
                )
                NavigationBarItem(
                    selected = activeTab == BottomTab.MY_BOOKINGS,
                    onClick = { activeTab = BottomTab.MY_BOOKINGS },
                    icon = { Icon(Icons.Outlined.BookmarkBorder, contentDescription = null) },
                    label = { Text(BottomTab.MY_BOOKINGS.label) }
                )
                NavigationBarItem(
                    selected = activeTab == BottomTab.ENTRY_PASS,
                    onClick = { activeTab = BottomTab.ENTRY_PASS },
                    icon = { Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = BrandPurple) },
                    label = { Text(BottomTab.ENTRY_PASS.label) }
                )
            }
        }
    ) { innerPadding ->
        when (activeTab) {
            BottomTab.SEAT_MAP -> SeatMapScreen(
                uiState = uiState,
                onSelectFloor = vm::selectFloor,
                onSelectSeat = vm::selectSeat,
                onSelectTimeSlot = vm::selectTimeSlot,
                onReserveClick = {
                    vm.reserveSelectedSeat()
                    activeTab = BottomTab.MY_BOOKINGS
                },
                modifier = Modifier.padding(innerPadding)
            )
            BottomTab.MY_BOOKINGS -> MyBookingsScreen(
                uiState = uiState,
                onOpenEntryPass = { activeTab = BottomTab.ENTRY_PASS },
                onReleaseBooking = vm::releaseActiveBooking,
                onGoToMap = { activeTab = BottomTab.SEAT_MAP },
                modifier = Modifier.padding(innerPadding)
            )
            BottomTab.ENTRY_PASS -> EntryPassScreen(
                uiState = uiState,
                onSimulateQrCheckIn = vm::simulateQrCheckIn,
                onReleaseBooking = vm::releaseActiveBooking,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
