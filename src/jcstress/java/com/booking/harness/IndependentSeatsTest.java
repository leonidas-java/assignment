package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import java.time.Duration;

/**
 * Two users hold different seats simultaneously.
 * Both must always succeed — verifies no false contention from overly broad locking.
 */
@JCStressTest
@Outcome(id = "true, true", expect = Expect.ACCEPTABLE, desc = "Both hold their own seat — correct")
@Outcome(expect = Expect.FORBIDDEN, desc = "BUG: Independent seats should never contend")
@State
public class IndependentSeatsTest {

    private final SeatBookingSystem system = new SeatBookingSystemImpl(2, Duration.ofSeconds(30));

    @Actor
    public void userAHoldsSeat1(ZZ_Result r) {
        r.r1 = system.holdSeat("seat-1", "user-A").success();
    }

    @Actor
    public void userBHoldsSeat2(ZZ_Result r) {
        r.r2 = system.holdSeat("seat-2", "user-B").success();
    }
}
