package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.BookingResult;
import com.booking.model.HoldResult;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import java.time.Duration;

/**
 * User A holds a seat. Then User A's confirm races with User B's hold attempt.
 *
 * Since A already holds the seat, A's confirm should always succeed.
 * B's hold must always fail (seat transitions from HELD → BOOKED).
 */
@JCStressTest
@Outcome(id = "true, false", expect = Expect.ACCEPTABLE, desc = "A confirms, B cannot hold (seat booked)")
@Outcome(id = "false, true",  expect = Expect.FORBIDDEN, desc = "BUG: Non-holder B got hold while A was confirming")
@Outcome(id = "true, true",   expect = Expect.FORBIDDEN, desc = "BUG: Both succeed — seat is booked AND held")
@Outcome(id = "false, false", expect = Expect.FORBIDDEN, desc = "BUG: Holder A cannot confirm own seat")
@State
public class ConfirmVsHoldRaceTest {

    private final SeatBookingSystem system;

    public ConfirmVsHoldRaceTest() {
        system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));
        // Pre-condition: User A already holds the seat
        system.holdSeat("seat-1", "user-A");
    }

    @Actor
    public void userAConfirms(ZZ_Result r) {
        r.r1 = system.confirmBooking("seat-1", "user-A").success();
    }

    @Actor
    public void userBTriesToHold(ZZ_Result r) {
        r.r2 = system.holdSeat("seat-1", "user-B").success();
    }
}
