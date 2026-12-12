package com.vidhya.seatreserve.data.repository

import com.vidhya.seatreserve.domain.model.Booking
import com.vidhya.seatreserve.domain.model.FloorZone
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.SeatSection
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenterInfo
import com.vidhya.seatreserve.domain.model.TimeSlot
import com.vidhya.seatreserve.domain.state.SeatStateMachine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class InMemorySeatRepository : SeatRepository {
    companion object {
        const val HOLD_TTL_MILLIS = 15L * 60L * 1000L
    }

    private val bookingMutex = Mutex()

    override val centerInfo: StudyCenterInfo = StudyCenterInfo()

    private val _seats = MutableStateFlow(buildInitialSeats())
    override val seats: StateFlow<List<Seat>> = _seats.asStateFlow()

    private val _activeBooking = MutableStateFlow<Booking?>(null)
    override val activeBooking: StateFlow<Booking?> = _activeBooking.asStateFlow()

    override suspend fun reserveSeat(seatId: String, timeSlot: TimeSlot): Result<Booking> =
        bookingMutex.withLock {
            if (_activeBooking.value != null) {
                return@withLock Result.failure(IllegalStateException("You already have an active seat hold."))
            }

            val currentList = _seats.value
            val target = currentList.find { it.id == seatId }
                ?: return@withLock Result.failure(IllegalArgumentException("Seat not found."))

            if (!SeatStateMachine.canReserve(target.status)) {
                return@withLock Result.failure(IllegalStateException("Seat ${target.numberLabel} is no longer available."))
            }

            val nextStatus = SeatStateMachine.nextOnReserve(target.status)
            _seats.value = currentList.map { if (it.id == seatId) it.copy(status = nextStatus) else it }

            val now = System.currentTimeMillis()
            val booking = Booking(
                bookingId = "BK-${UUID.randomUUID().toString().take(6).uppercase()}",
                centerName = centerInfo.name,
                seatId = target.id,
                seatNumberLabel = target.numberLabel,
                floor = target.floor,
                timeSlot = timeSlot,
                status = SeatStatus.HELD,
                qrToken = "SMS-${target.id}-${now % 100000}",
                reservedAtMillis = now,
                expiresAtMillis = now + HOLD_TTL_MILLIS
            )
            _activeBooking.value = booking
            Result.success(booking)
        }

    override suspend fun checkInWithQr(qrToken: String): Result<Booking> =
        bookingMutex.withLock {
            val current = _activeBooking.value
                ?: return@withLock Result.failure(IllegalStateException("No active hold to check in."))

            if (current.qrToken != qrToken) {
                return@withLock Result.failure(IllegalArgumentException("Invalid QR token."))
            }

            val nextStatus = SeatStateMachine.nextOnCheckIn(current.status)
            _seats.value = _seats.value.map {
                if (it.id == current.seatId) it.copy(status = nextStatus) else it
            }
            val updated = current.copy(status = SeatStatus.CHECKED_IN)
            _activeBooking.value = updated
            Result.success(updated)
        }

    override suspend fun releaseActiveBooking(isAutoExpired: Boolean): Result<Unit> =
        bookingMutex.withLock {
            val current = _activeBooking.value ?: return@withLock Result.success(Unit)
            _seats.value = _seats.value.map {
                if (it.id == current.seatId && SeatStateMachine.canRelease(it.status)) {
                    it.copy(status = SeatStateMachine.nextOnRelease(it.status))
                } else {
                    it
                }
            }
            _activeBooking.value = null
            Result.success(Unit)
        }

    private fun buildInitialSeats(): List<Seat> {
        val result = mutableListOf<Seat>()
        FloorZone.entries.forEach { floor ->
            for (i in 1..16) {
                result += Seat(
                    id = "${floor.name}-A-$i",
                    numberLabel = i.toString().padStart(2, '0'),
                    floor = floor,
                    section = SeatSection.SILENT_ZONE_A,
                    status = SeatStatus.AVAILABLE
                )
            }
            for (i in 1..16) {
                result += Seat(
                    id = "${floor.name}-B-$i",
                    numberLabel = i.toString().padStart(2, '0'),
                    floor = floor,
                    section = SeatSection.SILENT_ZONE_B,
                    status = SeatStatus.AVAILABLE
                )
            }
            for (i in 1..5) {
                result += Seat(
                    id = "${floor.name}-W-$i",
                    numberLabel = i.toString().padStart(2, '0'),
                    floor = floor,
                    section = SeatSection.WINDOW_ROW,
                    status = SeatStatus.AVAILABLE
                )
            }
        }
        return result
    }
}
