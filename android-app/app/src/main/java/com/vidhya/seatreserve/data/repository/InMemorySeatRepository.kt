package com.vidhya.seatreserve.data.repository

import com.vidhya.seatreserve.data.seed.ChandraLayoutSeed
import com.vidhya.seatreserve.domain.model.Booking
import com.vidhya.seatreserve.domain.model.PlanType
import com.vidhya.seatreserve.domain.model.PricingPlan
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenter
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

    private val mutex = Mutex()

    private val _centers = MutableStateFlow(ChandraLayoutSeed.initialStudyCenters())
    override val centers: StateFlow<List<StudyCenter>> = _centers.asStateFlow()

    private val _activeBooking = MutableStateFlow<Booking?>(null)
    override val activeBooking: StateFlow<Booking?> = _activeBooking.asStateFlow()

    override suspend fun holdSeat(centerId: String, seatId: String, planType: PlanType): Result<Booking> =
        reserveOrBookInternal(centerId, seatId, planType, payNow = false)

    override suspend fun bookAndPaySeat(centerId: String, seatId: String, planType: PlanType): Result<Booking> =
        reserveOrBookInternal(centerId, seatId, planType, payNow = true)

    private suspend fun reserveOrBookInternal(
        centerId: String,
        seatId: String,
        planType: PlanType,
        payNow: Boolean
    ): Result<Booking> = mutex.withLock {
        if (_activeBooking.value != null) {
            return@withLock Result.failure(IllegalStateException("You already have an active seat. Free it before booking another."))
        }

        val center = _centers.value.find { it.id == centerId }
            ?: return@withLock Result.failure(IllegalArgumentException("Study center not found."))

        val seat = center.seats.find { it.id == seatId }
            ?: return@withLock Result.failure(IllegalArgumentException("Seat not found."))

        if (!SeatStateMachine.canReserveOrBook(seat.status)) {
            return@withLock Result.failure(IllegalStateException("Seat ${seat.numberLabel} is not available."))
        }

        val nextStatus = if (payNow) SeatStatus.BOOKED_PAID else SeatStatus.HELD
        updateSeatInCenter(centerId, seatId, nextStatus)

        val now = System.currentTimeMillis()
        val booking = Booking(
            bookingId = "BMS-${UUID.randomUUID().toString().take(6).uppercase()}",
            centerId = center.id,
            centerName = center.name,
            seatId = seat.id,
            seatNumberLabel = seat.numberLabel,
            planType = planType,
            amountInr = center.pricing.priceFor(planType),
            isPaid = payNow,
            status = nextStatus,
            qrToken = "SVD-${seat.id}-${now % 100000}",
            createdAtMillis = now,
            expiresAtMillis = now + HOLD_TTL_MILLIS
        )
        _activeBooking.value = booking
        Result.success(booking)
    }

    override suspend fun payForActiveHold(): Result<Booking> = mutex.withLock {
        val current = _activeBooking.value
            ?: return@withLock Result.failure(IllegalStateException("No active hold found."))
        if (!SeatStateMachine.canPayFromHold(current.status)) {
            return@withLock Result.failure(IllegalStateException("Seat is already paid or checked in."))
        }
        updateSeatInCenter(current.centerId, current.seatId, SeatStatus.BOOKED_PAID)
        val updated = current.copy(isPaid = true, status = SeatStatus.BOOKED_PAID)
        _activeBooking.value = updated
        Result.success(updated)
    }

    override suspend fun checkInWithQr(qrToken: String): Result<Booking> = mutex.withLock {
        val current = _activeBooking.value
            ?: return@withLock Result.failure(IllegalStateException("No active booking found."))
        if (current.qrToken != qrToken || !SeatStateMachine.canCheckIn(current.status)) {
            return@withLock Result.failure(IllegalStateException("Invalid QR or seat state."))
        }
        updateSeatInCenter(current.centerId, current.seatId, SeatStatus.CHECKED_IN)
        val updated = current.copy(status = SeatStatus.CHECKED_IN)
        _activeBooking.value = updated
        Result.success(updated)
    }

    override suspend fun freeActiveSeat(): Result<Unit> = mutex.withLock {
        val current = _activeBooking.value ?: return@withLock Result.success(Unit)
        updateSeatInCenter(current.centerId, current.seatId, SeatStatus.AVAILABLE)
        _activeBooking.value = null
        Result.success(Unit)
    }

    override suspend fun createLibrary(
        name: String,
        address: String,
        phone: String,
        openHours: String,
        totalSeats: Int,
        pricing: PricingPlan
    ): Result<StudyCenter> = mutex.withLock {
        val id = "cl-${UUID.randomUUID().toString().take(6)}"
        val safeSeats = totalSeats.coerceIn(12, 80)
        val newCenter = StudyCenter(
            id = id,
            name = name.trim(),
            category = "Study Center",
            rating = 5.0,
            reviewCount = 1,
            address = address.trim(),
            phone = phone.trim().ifBlank { "Not listed" },
            openHours = openHours.trim().ifBlank { "Open 24 hours" },
            highlightQuote = "Newly added Chandra Layout study center.",
            directionsUrl = "https://www.google.com/maps/search/${name.replace(" ", "+")}",
            totalSeats = safeSeats,
            pricing = pricing,
            seats = ChandraLayoutSeed.createSeatsForCenter(id, safeSeats)
        )
        _centers.value = listOf(newCenter) + _centers.value
        Result.success(newCenter)
    }

    override suspend fun updateLibrary(
        centerId: String,
        name: String,
        address: String,
        phone: String,
        openHours: String,
        totalSeats: Int,
        pricing: PricingPlan
    ): Result<StudyCenter> = mutex.withLock {
        val existing = _centers.value.find { it.id == centerId }
            ?: return@withLock Result.failure(IllegalArgumentException("Library not found."))

        val safeSeats = totalSeats.coerceIn(12, 80)
        val updatedSeats = if (safeSeats == existing.seats.size) {
            existing.seats
        } else {
            ChandraLayoutSeed.createSeatsForCenter(centerId, safeSeats)
        }

        val updated = existing.copy(
            name = name.trim(),
            address = address.trim(),
            phone = phone.trim().ifBlank { "Not listed" },
            openHours = openHours.trim().ifBlank { "Open 24 hours" },
            totalSeats = safeSeats,
            pricing = pricing,
            seats = updatedSeats
        )
        _centers.value = _centers.value.map { if (it.id == centerId) updated else it }
        Result.success(updated)
    }

    override suspend fun deleteLibrary(centerId: String): Result<Unit> = mutex.withLock {
        if (_activeBooking.value?.centerId == centerId) {
            _activeBooking.value = null
        }
        _centers.value = _centers.value.filterNot { it.id == centerId }
        Result.success(Unit)
    }

    override suspend fun cycleSeatStatus(centerId: String, seatId: String): Result<SeatStatus> = mutex.withLock {
        val center = _centers.value.find { it.id == centerId }
            ?: return@withLock Result.failure(IllegalArgumentException("Library not found."))
        val seat = center.seats.find { it.id == seatId }
            ?: return@withLock Result.failure(IllegalArgumentException("Seat not found."))

        val next = when (seat.status) {
            SeatStatus.AVAILABLE -> SeatStatus.OCCUPIED_WALKIN
            SeatStatus.OCCUPIED_WALKIN -> SeatStatus.MAINTENANCE
            SeatStatus.MAINTENANCE -> SeatStatus.AVAILABLE
            else -> seat.status // Protect active student bookings
        }
        updateSeatInCenter(centerId, seatId, next)
        Result.success(next)
    }

    private fun updateSeatInCenter(centerId: String, seatId: String, status: SeatStatus) {
        _centers.value = _centers.value.map { center ->
            if (center.id != centerId) center
            else center.copy(
                seats = center.seats.map { seat ->
                    if (seat.id == seatId) seat.copy(status = status) else seat
                }
            )
        }
    }
}
