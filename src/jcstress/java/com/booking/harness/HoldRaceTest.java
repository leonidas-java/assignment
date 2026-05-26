package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.HoldResult;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import java.time.Duration;

/**
 * Two users simultaneously attempt to hold the SAME seat.
 * Exactly one must succeed — mutual exclusion is non-negotiable.
 */
@JCStressTest
@Outcome(id = "true, false", expect = Expect.ACCEPTABLE, desc = "User A wins the hold")
@Outcome(id = "false, true", expect = Expect.ACCEPTABLE, desc = "User B wins the hold")
@Outcome(id = "true, true",  expect = Expect.FORBIDDEN,  desc = "BUG: Both users hold the same seat!")
@Outcome(id = "false, false", expect = Expect.FORBIDDEN, desc = "BUG: Neither user got the hold!")
@State
public class HoldRaceTest {

    private final SeatBookingSystem system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));

    @Actor
    public void userA(ZZ_Result r) {
        r.r1 = system.holdSeat("seat-1", "user-A").success();
    }

    @Actor
    public void userB(ZZ_Result r) {
        r.r2 = system.holdSeat("seat-1", "user-B").success();
    }
}
