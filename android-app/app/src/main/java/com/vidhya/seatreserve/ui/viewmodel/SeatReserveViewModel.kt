package com.vidhya.seatreserve.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vidhya.seatreserve.data.repository.InMemorySeatRepository
import com.vidhya.seatreserve.data.repository.SeatRepository
import com.vidhya.seatreserve.domain.model.Booking
import com.vidhya.seatreserve.domain.model.FloorZone
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenterInfo
import com.vidhya.seatreserve.domain.model.TimeSlot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SeatReserveUiState(
    val centerInfo: StudyCenterInfo = StudyCenterInfo(),
    val selectedFloor: FloorZone = FloorZone.GROUND,
    val selectedTimeSlot: TimeSlot = TimeSlot.NOW_9PM,
    val selectedSeatId: String? = null,
    val seatsOnFloor: List<Seat> = emptyList(),
    val totalSeatsCount: Int = 0,
    val freeSeatsCount: Int = 0,
    val activeBooking: Booking? = null,
    val remainingHoldSeconds: Long = 0L,
    val statusMessage: String? = null
)

class SeatReserveViewModel(
    private val repository: SeatRepository = InMemorySeatRepository()
) : ViewModel() {

    private val selectedFloor = MutableStateFlow(FloorZone.GROUND)
    private val selectedTimeSlot = MutableStateFlow(TimeSlot.NOW_9PM)
    private val selectedSeatId = MutableStateFlow<String?>(null)
    private val remainingHoldSeconds = MutableStateFlow(0L)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SeatReserveUiState> = combine(
        repository.seats,
        repository.activeBooking,
        selectedFloor,
        selectedTimeSlot,
        selectedSeatId,
        remainingHoldSeconds,
        statusMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allSeats = values[0] as List<Seat>
        val activeBooking = values[1] as Booking?
        val floor = values[2] as FloorZone
        val timeSlot = values[3] as TimeSlot
        val seatId = values[4] as String?
        val remainingSec = values[5] as Long
        val message = values[6] as String?

        SeatReserveUiState(
            centerInfo = repository.centerInfo,
            selectedFloor = floor,
            selectedTimeSlot = timeSlot,
            selectedSeatId = seatId,
            seatsOnFloor = allSeats.filter { it.floor == floor },
            totalSeatsCount = allSeats.size,
            freeSeatsCount = allSeats.count { it.status == SeatStatus.AVAILABLE },
            activeBooking = activeBooking,
            remainingHoldSeconds = remainingSec,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SeatReserveUiState()
    )

    init {
        startHoldAutoReleaseTicker()
    }

    fun selectFloor(floor: FloorZone) {
        selectedFloor.value = floor
        selectedSeatId.value = null
    }

    fun selectTimeSlot(slot: TimeSlot) {
        selectedTimeSlot.value = slot
    }

    fun selectSeat(seat: Seat) {
        if (seat.status != SeatStatus.AVAILABLE) return
        selectedSeatId.value = if (selectedSeatId.value == seat.id) null else seat.id
    }

    fun reserveSelectedSeat() {
        val seatId = selectedSeatId.value ?: return
        viewModelScope.launch {
            repository.reserveSeat(seatId, selectedTimeSlot.value)
                .onSuccess { booking ->
                    selectedSeatId.value = null
                    remainingHoldSeconds.value =
                        ((booking.expiresAtMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                    statusMessage.value =
                        "Seat ${booking.seatNumberLabel} held for 15 minutes. Scan QR on arrival."
                }
                .onFailure { err ->
                    statusMessage.value = err.message ?: "Unable to reserve seat."
                }
        }
    }

    fun simulateQrCheckIn() {
        val token = repository.activeBooking.value?.qrToken ?: return
        viewModelScope.launch {
            repository.checkInWithQr(token)
                .onSuccess {
                    remainingHoldSeconds.value = 0L
                    statusMessage.value = "QR check-in verified! Seat is now active."
                }
                .onFailure { err ->
                    statusMessage.value = err.message ?: "QR check-in failed."
                }
        }
    }

    fun releaseActiveBooking() {
        viewModelScope.launch {
            repository.releaseActiveBooking(isAutoExpired = false)
                .onSuccess {
                    remainingHoldSeconds.value = 0L
                    statusMessage.value = "Booking released. Seat is available on the map."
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
                    val leftSec = (booking.expiresAtMillis - System.currentTimeMillis()) / 1000L
                    if (leftSec <= 0L) {
                        repository.releaseActiveBooking(isAutoExpired = true)
                        remainingHoldSeconds.value = 0L
                        statusMessage.value =
                            "15-min hold expired without QR check-in. Seat auto-released."
                    } else {
                        remainingHoldSeconds.value = leftSec
                    }
                } else {
                    remainingHoldSeconds.value = 0L
                }
            }
        }
    }
}
