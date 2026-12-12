package com.vidhya.seatreserve.data.repository

import com.vidhya.seatreserve.domain.model.Booking
import com.vidhya.seatreserve.domain.model.Seat
import com.vidhya.seatreserve.domain.model.StudyCenterInfo
import com.vidhya.seatreserve.domain.model.TimeSlot
import kotlinx.coroutines.flow.StateFlow

interface SeatRepository {
    val centerInfo: StudyCenterInfo
    val seats: StateFlow<List<Seat>>
    val activeBooking: StateFlow<Booking?>

    suspend fun reserveSeat(seatId: String, timeSlot: TimeSlot): Result<Booking>
    suspend fun checkInWithQr(qrToken: String): Result<Booking>
    suspend fun releaseActiveBooking(isAutoExpired: Boolean = false): Result<Unit>
}
