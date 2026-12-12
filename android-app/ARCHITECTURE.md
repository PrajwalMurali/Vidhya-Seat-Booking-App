# Vidhya SeatReserve — Android App Architecture

## 1. Architectural Pattern: Clean Architecture + MVVM (Unidirectional Data Flow)
- **Domain (`domain/`)**: Pure Kotlin models (`Seat`, `Booking`, `SeatStatus`, `FloorZone`, `TimeSlot`) and `SeatStateMachine` enforcing legal seat lifecycle transitions.
- **Data (`data/`)**: `SeatRepository` interface + `InMemorySeatRepository` guarded by Kotlin `Mutex` to prevent race conditions during concurrent seat reservations.
- **Presentation (`ui/`)**: Jetpack Compose Material 3 screens (`SeatMapScreen`, `MyBookingsScreen`, `EntryPassScreen`) observing `StateFlow<SeatReserveUiState>` from `SeatReserveViewModel`.

## 2. Seat-State Machine
```
AVAILABLE  --(reserveSeat)-->  HELD (15-min TTL)
HELD       --(checkInQR)---->  CHECKED_IN
HELD       --(timeout/cancel)-> AVAILABLE
CHECKED_IN --(checkOut)----->  AVAILABLE
```

## 3. Booking Concurrency & 15-Min Auto-Release
- Every reservation acquires `bookingMutex.withLock { ... }`, verifies the seat is still `AVAILABLE` and the student has no active booking, and atomically transitions the seat to `HELD` with `expiresAt = now + 15 minutes`.
- A background coroutine ticker checks `expiresAt` every second; if the student does not scan the entrance QR within 15 minutes, the seat automatically reverts to `AVAILABLE`, keeping the live seat map honest.

## 4. Target Study Center
- **SMS Study Centre** — 2nd Block, 1st Phase, Chandra Layout, 39/1, 3rd Main, Basaveshawara HBCS Layout 2nd Stage, Chandra Layout, Vijayanagar, Bengaluru, Karnataka 560040.
