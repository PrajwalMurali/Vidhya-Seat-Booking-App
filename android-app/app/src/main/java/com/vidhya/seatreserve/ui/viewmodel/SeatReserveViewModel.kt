package com.vidhya.seatreserve.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vidhya.seatreserve.data.repository.InMemorySeatRepository
import com.vidhya.seatreserve.data.repository.SeatRepository
import com.vidhya.seatreserve.domain.model.Booking
import com.vidhya.seatreserve.domain.model.PlanType
import com.vidhya.seatreserve.domain.model.PricingPlan
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenter
import com.vidhya.seatreserve.domain.model.UserRole
import com.vidhya.seatreserve.domain.model.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class CenterFilter {
    ALL,
    OPEN_24H,
    TOP_RATED,
    AFFORDABLE
}

data class SavidhyaUiState(
    val userSession: UserSession? = null,
    val centers: List<StudyCenter> = emptyList(),
    val filteredCenters: List<StudyCenter> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: CenterFilter = CenterFilter.ALL,
    val selectedCenterId: String? = null,
    val selectedSeatId: String? = null,
    val selectedPlan: PlanType = PlanType.DAILY,
    val activeBooking: Booking? = null,
    val remainingHoldSeconds: Long = 0L,
    val statusMessage: String? = null
) {
    val selectedCenter: StudyCenter?
        get() = centers.find { it.id == selectedCenterId } ?: centers.firstOrNull()
}

class SeatReserveViewModel(
    private val repository: SeatRepository = InMemorySeatRepository()
) : ViewModel() {

    private val userSession = MutableStateFlow<UserSession?>(null)
    private val searchQuery = MutableStateFlow("")
    private val activeFilter = MutableStateFlow(CenterFilter.ALL)
    private val selectedCenterId = MutableStateFlow<String?>(null)
    private val selectedSeatId = MutableStateFlow<String?>(null)
    private val selectedPlan = MutableStateFlow(PlanType.DAILY)
    private val remainingHoldSeconds = MutableStateFlow(0L)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SavidhyaUiState> = combine(
        repository.centers,
        repository.activeBooking,
        userSession,
        searchQuery,
        activeFilter,
        selectedCenterId,
        selectedSeatId,
        selectedPlan,
        remainingHoldSeconds,
        statusMessage
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val allCenters = arr[0] as List<StudyCenter>
        val booking = arr[1] as Booking?
        val session = arr[2] as UserSession?
        val query = arr[3] as String
        val filter = arr[4] as CenterFilter
        val centerId = arr[5] as String?
        val seatId = arr[6] as String?
        val plan = arr[7] as PlanType
        val remSec = arr[8] as Long
        val msg = arr[9] as String?

        val filtered = allCenters.filter { center ->
            val matchesQuery = query.isBlank() ||
                center.name.contains(query, ignoreCase = true) ||
                center.address.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                CenterFilter.ALL -> true
                CenterFilter.OPEN_24H -> center.is24Hours
                CenterFilter.TOP_RATED -> center.rating >= 4.8
                CenterFilter.AFFORDABLE -> center.pricing.dailyRateInr <= 85
            }
            matchesQuery && matchesFilter
        }

        SavidhyaUiState(
            userSession = session,
            centers = allCenters,
            filteredCenters = filtered,
            searchQuery = query,
            activeFilter = filter,
            selectedCenterId = centerId,
            selectedSeatId = seatId,
            selectedPlan = plan,
            activeBooking = booking,
            remainingHoldSeconds = remSec,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SavidhyaUiState()
    )

    init {
        startHoldAutoReleaseTicker()
    }

    // Auth
    fun loginOrRegister(name: String, phoneOrEmail: String, role: UserRole, isRegister: Boolean) {
        val cleanName = name.trim().ifBlank { if (role == UserRole.LIBRARIAN) "Library Owner" else "Student" }
        val regCode = if (role == UserRole.LIBRARIAN) "SVD-CL-${Random.nextInt(1000, 9999)}" else null
        userSession.value = UserSession(
            id = "u-${System.currentTimeMillis()}",
            name = cleanName,
            phoneOrEmail = phoneOrEmail.trim(),
            role = role,
            registrationCode = regCode
        )
        statusMessage.value = if (isRegister && regCode != null) {
            "Registered! Your Librarian ID is $regCode"
        } else {
            "Welcome back, $cleanName"
        }
    }

    fun logout() {
        userSession.value = null
        selectedCenterId.value = null
        selectedSeatId.value = null
    }

    // Search & Selection
    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun setFilter(filter: CenterFilter) {
        activeFilter.value = filter
    }

    fun selectCenter(centerId: String) {
        selectedCenterId.value = centerId
        selectedSeatId.value = null
    }

    fun selectSeat(seatId: String) {
        selectedSeatId.value = if (selectedSeatId.value == seatId) null else seatId
    }

    fun selectPlan(plan: PlanType) {
        selectedPlan.value = plan
    }

    // Student Seat Actions
    fun holdSelectedSeat() {
        val centerId = uiState.value.selectedCenter?.id ?: return
        val seatId = selectedSeatId.value ?: return
        viewModelScope.launch {
            repository.holdSeat(centerId, seatId, selectedPlan.value)
                .onSuccess { booking ->
                    selectedSeatId.value = null
                    remainingHoldSeconds.value = 15L * 60L
                    statusMessage.value = "Seat ${booking.seatNumberLabel} held for 15 mins!"
                }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun bookAndPaySelectedSeat() {
        val centerId = uiState.value.selectedCenter?.id ?: return
        val seatId = selectedSeatId.value ?: return
        viewModelScope.launch {
            repository.bookAndPaySeat(centerId, seatId, selectedPlan.value)
                .onSuccess { booking ->
                    selectedSeatId.value = null
                    remainingHoldSeconds.value = 0L
                    statusMessage.value = "Payment ₹${booking.amountInr} successful! Seat ${booking.seatNumberLabel} booked."
                }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun payForActiveHold() {
        viewModelScope.launch {
            repository.payForActiveHold()
                .onSuccess { booking ->
                    remainingHoldSeconds.value = 0L
                    statusMessage.value = "Paid ₹${booking.amountInr}! Seat ${booking.seatNumberLabel} confirmed."
                }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun simulateQrCheckIn() {
        val token = repository.activeBooking.value?.qrToken ?: return
        viewModelScope.launch {
            repository.checkInWithQr(token)
                .onSuccess { statusMessage.value = "QR Check-In verified! Have a productive study session." }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun freeActiveSeat() {
        viewModelScope.launch {
            repository.freeActiveSeat()
                .onSuccess {
                    remainingHoldSeconds.value = 0L
                    statusMessage.value = "Seat freed and available for others."
                }
        }
    }

    // Librarian CRUD Actions
    fun createLibrary(
        name: String,
        address: String,
        phone: String,
        openHours: String,
        totalSeats: Int,
        pricing: PricingPlan
    ) {
        viewModelScope.launch {
            repository.createLibrary(name, address, phone, openHours, totalSeats, pricing)
                .onSuccess { created ->
                    selectedCenterId.value = created.id
                    statusMessage.value = "Added ${created.name} with ${created.totalSeats} seats."
                }
        }
    }

    fun updateLibrary(
        centerId: String,
        name: String,
        address: String,
        phone: String,
        openHours: String,
        totalSeats: Int,
        pricing: PricingPlan
    ) {
        viewModelScope.launch {
            repository.updateLibrary(centerId, name, address, phone, openHours, totalSeats, pricing)
                .onSuccess { updated ->
                    statusMessage.value = "Updated ${updated.name}."
                }
        }
    }

    fun deleteLibrary(centerId: String) {
        viewModelScope.launch {
            repository.deleteLibrary(centerId)
                .onSuccess {
                    if (selectedCenterId.value == centerId) selectedCenterId.value = null
                    statusMessage.value = "Study center deleted."
                }
        }
    }

    fun toggleSeatStatus(centerId: String, seatId: String) {
        viewModelScope.launch {
            repository.cycleSeatStatus(centerId, seatId)
                .onSuccess { status ->
                    statusMessage.value = "Seat updated to ${status.name.replace('_', ' ')}."
                }
        }
    }

    fun clearMessage() {
        statusMessage.value = null
    }

    private fun startHoldAutoReleaseTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val booking = repository.activeBooking.value
                if (booking != null && booking.status == SeatStatus.HELD) {
                    val left = (booking.expiresAtMillis - System.currentTimeMillis()) / 1000L
                    if (left <= 0L) {
                        repository.freeActiveSeat()
                        remainingHoldSeconds.value = 0L
                        statusMessage.value = "15-min hold expired. Seat automatically freed."
                    } else {
                        remainingHoldSeconds.value = left
                    }
                } else {
                    remainingHoldSeconds.value = 0L
                }
            }
        }
    }
}
