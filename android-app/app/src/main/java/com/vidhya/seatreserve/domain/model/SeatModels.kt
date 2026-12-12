package com.vidhya.seatreserve.domain.model

enum class SeatStatus {
    AVAILABLE,
    HELD,
    CHECKED_IN,
    OCCUPIED
}

enum class FloorZone(val title: String, val subtitle: String) {
    GROUND("Ground", "Silent zone"),
    FLOOR_1("Floor 1", "Group study"),
    FLOOR_2("Floor 2", "Reading hall")
}

enum class SeatSection(val label: String) {
    SILENT_ZONE_A("SILENT ZONE A"),
    SILENT_ZONE_B("SILENT ZONE B"),
    WINDOW_ROW("WINDOW ROW")
}

enum class TimeSlot(val label: String) {
    NOW_9PM("Now – 9 PM"),
    SLOT_9_11PM("9 – 11 PM"),
    TOMORROW_AM("Tomorrow\nAM"),
    TOMORROW_PM("Tomorrow\nPM")
}

enum class PlanType(val label: String) {
    HOURLY("Hourly"),
    DAILY("Daily Pass"),
    WEEKLY("Weekly Plan"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

data class PricingPlan(
    val hourlyRateInr: Int = 0,
    val dailyRateInr: Int = 0,
    val weeklyRateInr: Int = 0,
    val monthlyRateInr: Int = 0,
    val yearlyRateInr: Int = 0,
    val minDailyHours: Int = 2
)

data class StudyCenterInfo(
    val id: String = "sms-1",
    val name: String = "SMS Study Centre",
    val address: String = "2nd Block, 1st Phase, Chandra Layout, 39/1, 3rd Main, Basaveshawara HBCS Layout 2nd Stage, Chandra Layout, Vijayanagar, Bengaluru, Karnataka 560040"
)

data class Seat(
    val id: String,
    val numberLabel: String,
    val floor: FloorZone,
    val section: SeatSection,
    val status: SeatStatus
)

data class Booking(
    val bookingId: String,
    val centerName: String,
    val seatId: String,
    val seatNumberLabel: String,
    val floor: FloorZone,
    val timeSlot: TimeSlot,
    val status: SeatStatus,
    val qrToken: String,
    val reservedAtMillis: Long,
    val expiresAtMillis: Long
)
