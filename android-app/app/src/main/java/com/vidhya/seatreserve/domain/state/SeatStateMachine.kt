package com.vidhya.seatreserve.domain.state

import com.vidhya.seatreserve.domain.model.SeatStatus

object SeatStateMachine {
    fun canReserveOrBook(current: SeatStatus): Boolean = current == SeatStatus.AVAILABLE

    fun canPayFromHold(current: SeatStatus): Boolean = current == SeatStatus.HELD

    fun canCheckIn(current: SeatStatus): Boolean =
        current == SeatStatus.HELD || current == SeatStatus.BOOKED_PAID

    fun canRelease(current: SeatStatus): Boolean =
        current == SeatStatus.HELD || current == SeatStatus.BOOKED_PAID || current == SeatStatus.CHECKED_IN
}
