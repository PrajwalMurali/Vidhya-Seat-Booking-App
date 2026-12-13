package com.vidhya.seatreserve.domain.model

enum class UserRole {
    STUDENT,
    LIBRARIAN
}

data class UserSession(
    val id: String,
    val name: String,
    val phoneOrEmail: String,
    val role: UserRole,
    val registrationCode: String? = null // e.g., SVD-CL-1042 for Librarians
)

enum class SeatStatus {
    AVAILABLE,
    HELD,
    BOOKED_PAID,
    CHECKED_IN,
    OCCUPIED_WALKIN,
    MAINTENANCE
}

enum class SeatSection(val label: String) {
    SILENT_ZONE_A("SILENT ZONE A"),
    SILENT_ZONE_B("SILENT ZONE B"),
    WINDOW_ROW("WINDOW ROW")
}

enum class PlanType(val label: String, val unitLabel: String) {
    DAILY("Daily", "/day"),
    WEEKLY("Weekly", "/week"),
    MONTHLY("Monthly", "/month"),
    YEARLY("Yearly", "/year")
}

data class PricingPlan(
    val dailyRateInr: Int,
    val weeklyRateInr: Int,
    val monthlyRateInr: Int,
    val yearlyRateInr: Int
) {
    fun priceFor(plan: PlanType): Int = when (plan) {
        PlanType.DAILY -> dailyRateInr
        PlanType.WEEKLY -> weeklyRateInr
        PlanType.MONTHLY -> monthlyRateInr
        PlanType.YEARLY -> yearlyRateInr
    }
}

data class Seat(
    val id: String,
    val numberLabel: String,
    val section: SeatSection,
    val status: SeatStatus
)

data class StudyCenter(
    val id: String,
    val name: String,
    val category: String,
    val rating: Double,
    val reviewCount: Int,
    val address: String,
    val phone: String,
    val openHours: String,
    val highlightQuote: String,
    val directionsUrl: String,
    val totalSeats: Int,
    val pricing: PricingPlan,
    val seats: List<Seat>
) {
    val freeSeatsCount: Int
        get() = seats.count { it.status == SeatStatus.AVAILABLE }

    val is24Hours: Boolean
        get() = openHours.contains("24", ignoreCase = true)
}

data class Booking(
    val bookingId: String,
    val centerId: String,
    val centerName: String,
    val seatId: String,
    val seatNumberLabel: String,
    val planType: PlanType,
    val amountInr: Int,
    val isPaid: Boolean,
    val status: SeatStatus,
    val qrToken: String,
    val createdAtMillis: Long,
    val expiresAtMillis: Long
)
