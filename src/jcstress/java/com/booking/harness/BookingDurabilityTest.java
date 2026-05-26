package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.Seat;
import com.booking.model.SeatStatus;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.I_Result;

import java.time.Duration;

/**
 * After User A holds and confirms seat-1, an arbiter verifies the final state.
 * Meanwhile User B hammers the seat with hold attempts.
 *
 * Once booked, the seat must remain BOOKED forever — no corruption.
 */
@JCStressTest
@Outcome(id = "2", expect = Expect.ACCEPTABLE, desc = "Seat is BOOKED (ordinal 2) — correct final state")
@Outcome(expect = Expect.FORBIDDEN, desc = "BUG: Seat in wrong state after successful booking")
@State
public class BookingDurabilityTest {

    private final SeatBookingSystem system;

    public BookingDurabilityTest() {
        system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));
        system.holdSeat("seat-1", "user-A");
    }

    @Actor
    public void userAConfirms() {
        system.confirmBooking("seat-1", "user-A");
    }

    @Actor
    public void userBAttemptsHold() {
        system.holdSeat("seat-1", "user-B");
    }

    @Arbiter
    public void checkFinalState(I_Result r) {
        Seat seat = system.getSeatStatus("seat-1");
        r.r1 = seat.status().ordinal(); // BOOKED = 2
    }
}
