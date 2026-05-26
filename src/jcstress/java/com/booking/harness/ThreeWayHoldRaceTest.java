package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.HoldResult;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.ZZZ_Result;

import java.time.Duration;

/**
 * Three users simultaneously attempt to hold the SAME seat.
 * Exactly one must succeed.
 */
@JCStressTest
@Outcome(id = "true, false, false", expect = Expect.ACCEPTABLE, desc = "User A wins")
@Outcome(id = "false, true, false", expect = Expect.ACCEPTABLE, desc = "User B wins")
@Outcome(id = "false, false, true", expect = Expect.ACCEPTABLE, desc = "User C wins")
@Outcome(expect = Expect.FORBIDDEN, desc = "BUG: Multiple winners or no winner")
@State
public class ThreeWayHoldRaceTest {

    private final SeatBookingSystem system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));

    @Actor
    public void userA(ZZZ_Result r) {
        r.r1 = system.holdSeat("seat-1", "user-A").success();
    }

    @Actor
    public void userB(ZZZ_Result r) {
        r.r2 = system.holdSeat("seat-1", "user-B").success();
    }

    @Actor
    public void userC(ZZZ_Result r) {
        r.r3 = system.holdSeat("seat-1", "user-C").success();
    }
}
