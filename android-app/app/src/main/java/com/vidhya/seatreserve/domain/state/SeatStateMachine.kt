package com.vidhya.seatreserve.domain.state

import com.vidhya.seatreserve.domain.model.SeatStatus

/**
 * Pure seat-state machine enforcing legal transitions:
 * AVAILABLE -> HELD -> CHECKED_IN -> AVAILABLE
 * HELD -> AVAILABLE (15-min auto-release or student cancel)
 */
object SeatStateMachine {
    fun canReserve(current: SeatStatus): Boolean = current == SeatStatus.AVAILABLE

    fun canCheckIn(current: SeatStatus): Boolean = current == SeatStatus.HELD

    fun canRelease(current: SeatStatus): Boolean =
        current == SeatStatus.HELD || current == SeatStatus.CHECKED_IN

    fun nextOnReserve(current: SeatStatus): SeatStatus {
        require(canReserve(current)) { "Seat cannot be reserved from state $current" }
        return SeatStatus.HELD
    }

    fun nextOnCheckIn(current: SeatStatus): SeatStatus {
        require(canCheckIn(current)) { "Seat cannot be checked in from state $current" }
        return SeatStatus.CHECKED_IN
    }

    fun nextOnRelease(current: SeatStatus): SeatStatus {
        require(canRelease(current)) { "Seat cannot be released from state $current" }
        return SeatStatus.AVAILABLE
    }
}
