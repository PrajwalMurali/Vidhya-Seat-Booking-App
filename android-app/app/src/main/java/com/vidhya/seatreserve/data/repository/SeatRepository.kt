package com.vidhya.seatreserve.data.repository

import com.vidhya.seatreserve.domain.model.Booking
import com.vidhya.seatreserve.domain.model.PlanType
import com.vidhya.seatreserve.domain.model.PricingPlan
import com.vidhya.seatreserve.domain.model.SeatStatus
import com.vidhya.seatreserve.domain.model.StudyCenter
import kotlinx.coroutines.flow.StateFlow

interface SeatRepository {
    val centers: StateFlow<List<StudyCenter>>
    val activeBooking: StateFlow<Booking?>

    // Student actions
    suspend fun holdSeat(centerId: String, seatId: String, planType: PlanType): Result<Booking>
    suspend fun bookAndPaySeat(centerId: String, seatId: String, planType: PlanType): Result<Booking>
    suspend fun payForActiveHold(): Result<Booking>
    suspend fun checkInWithQr(qrToken: String): Result<Booking>
    suspend fun freeActiveSeat(): Result<Unit>

    // Librarian CRUD actions
    suspend fun createLibrary(
        name: String,
        address: String,
        phone: String,
        openHours: String,
        totalSeats: Int,
        pricing: PricingPlan
    ): Result<StudyCenter>

    suspend fun updateLibrary(
        centerId: String,
        name: String,
        address: String,
        phone: String,
        openHours: String,
        totalSeats: Int,
        pricing: PricingPlan
    ): Result<StudyCenter>

    suspend fun deleteLibrary(centerId: String): Result<Unit>

    suspend fun cycleSeatStatus(centerId: String, seatId: String): Result<SeatStatus>
}
