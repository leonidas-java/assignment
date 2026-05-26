package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.BookingResult;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import java.time.Duration;

/**
 * User A holds a seat. Both User A and User B try to confirm simultaneously.
 * Only User A (the holder) can succeed. B must always fail.
 */
@JCStressTest
@Outcome(id = "true, false", expect = Expect.ACCEPTABLE, desc = "A confirms own hold, B rejected")
@Outcome(id = "false, true",  expect = Expect.FORBIDDEN, desc = "BUG: Non-holder B confirmed!")
@Outcome(id = "true, true",   expect = Expect.FORBIDDEN, desc = "BUG: Both confirmed — double book!")
@Outcome(id = "false, false", expect = Expect.FORBIDDEN, desc = "BUG: Valid holder A cannot confirm")
@State
public class DoubleConfirmRaceTest {

    private final SeatBookingSystem system;

    public DoubleConfirmRaceTest() {
        system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));
        // Pre-condition: User A holds the seat
        system.holdSeat("seat-1", "user-A");
    }

    @Actor
    public void userAConfirms(ZZ_Result r) {
        r.r1 = system.confirmBooking("seat-1", "user-A").success();
    }

    @Actor
    public void userBConfirms(ZZ_Result r) {
        r.r2 = system.confirmBooking("seat-1", "user-B").success();
    }
}
