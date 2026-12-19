package com.vidhya.seatreserve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vidhya.seatreserve.domain.model.UserRole
import com.vidhya.seatreserve.ui.screens.AuthScreen
import com.vidhya.seatreserve.ui.screens.BookingsAndPassScreen
import com.vidhya.seatreserve.ui.screens.LibrarianPortalScreen
import com.vidhya.seatreserve.ui.screens.SeatBookingScreen
import com.vidhya.seatreserve.ui.screens.StudentHomeScreen
import com.vidhya.seatreserve.ui.theme.BmsCrimson
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.VidhyaSeatReserveTheme
import com.vidhya.seatreserve.ui.viewmodel.SeatReserveViewModel

enum class StudentTab {
    HOME,
    MY_PASS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VidhyaSeatReserveTheme {
                SavidhyaRootApp()
            }
        }
    }
}

@Composable
fun SavidhyaRootApp(vm: SeatReserveViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var studentTab by remember { mutableStateOf(StudentTab.HOME) }
    var inCenterDetail by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    val session = uiState.userSession
    if (session == null) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
            AuthScreen(
                onSubmit = { name, contact, role, isReg ->
                    vm.loginOrRegister(name, contact, role, isReg)
                    studentTab = StudentTab.HOME
                    inCenterDetail = false
                }
            )
        }
        return
    }

    if (session.role == UserRole.LIBRARIAN) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
            LibrarianPortalScreen(
                uiState = uiState,
                onCreateLibrary = vm::createLibrary,
                onUpdateLibrary = vm::updateLibrary,
                onDeleteLibrary = vm::deleteLibrary,
                onToggleSeatStatus = vm::toggleSeatStatus,
                onLogout = vm::logout,
                modifier = Modifier.padding(padding)
            )
        }
        return
    }

    // Student Flow
    BackHandler(enabled = inCenterDetail) {
        inCenterDetail = false
    }
    BackHandler(enabled = !inCenterDetail && studentTab == StudentTab.MY_PASS) {
        studentTab = StudentTab.HOME
    }

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = BmsCrimson,
        selectedTextColor = BmsCrimson,
        indicatorColor = BmsCrimson.copy(alpha = 0.14f),
        unselectedIconColor = TextMuted,
        unselectedTextColor = TextMuted
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!inCenterDetail) {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = studentTab == StudentTab.HOME,
                        onClick = { studentTab = StudentTab.HOME },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                        label = { Text("Home") },
                        colors = navItemColors
                    )
                    NavigationBarItem(
                        selected = studentTab == StudentTab.MY_PASS,
                        onClick = { studentTab = StudentTab.MY_PASS },
                        icon = {
                            Icon(
                                Icons.Outlined.ConfirmationNumber,
                                contentDescription = null,
                                tint = if (uiState.activeBooking != null) BmsCrimson else Color.Unspecified
                            )
                        },
                        label = { Text(if (uiState.activeBooking != null) "My Seat (1)" else "My Pass") },
                        colors = navItemColors
                    )
                }
            }
        }
    ) { innerPadding ->
        if (inCenterDetail && uiState.selectedCenter != null) {
            SeatBookingScreen(
                center = uiState.selectedCenter!!,
                selectedSeatId = uiState.selectedSeatId,
                selectedPlan = uiState.selectedPlan,
                hasActiveBooking = uiState.activeBooking != null,
                onBack = { inCenterDetail = false },
                onSelectSeat = vm::selectSeat,
                onSelectPlan = vm::selectPlan,
                onHoldSeat = {
                    vm.holdSelectedSeat()
                    inCenterDetail = false
                    studentTab = StudentTab.MY_PASS
                },
                onBookAndPay = {
                    vm.bookAndPaySelectedSeat()
                    inCenterDetail = false
                    studentTab = StudentTab.MY_PASS
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (studentTab == StudentTab.HOME) {
            StudentHomeScreen(
                uiState = uiState,
                onSearchChange = vm::updateSearch,
                onFilterChange = vm::setFilter,
                onOpenCenter = { center ->
                    vm.selectCenter(center.id)
                    inCenterDetail = true
                },
                onLogout = vm::logout,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            BookingsAndPassScreen(
                uiState = uiState,
                onPayHold = vm::payForActiveHold,
                onSimulateQrCheckIn = vm::simulateQrCheckIn,
                onFreeSeat = vm::freeActiveSeat,
                onBrowseCenters = { studentTab = StudentTab.HOME },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
