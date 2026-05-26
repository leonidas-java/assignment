package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import java.time.Duration;

/**
 * User A holds a seat. Then User A releases and User B tries to hold simultaneously.
 *
 * Valid outcomes:
 * - A releases first, B grabs it → (true, true)
 * - B tries while A still holds, B fails, then A releases → (true, false)
 */
@JCStressTest
@Outcome(id = "true, true",  expect = Expect.ACCEPTABLE, desc = "A releases, B grabs it")
@Outcome(id = "true, false", expect = Expect.ACCEPTABLE, desc = "B tried before A released")
@Outcome(id = "false, true", expect = Expect.FORBIDDEN,  desc = "BUG: A's release fails but B holds")
@Outcome(id = "false, false", expect = Expect.FORBIDDEN, desc = "BUG: A can't release own hold")
@State
public class ReleaseVsHoldRaceTest {

    private final SeatBookingSystem system;

    public ReleaseVsHoldRaceTest() {
        system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));
        // Pre-condition: User A holds the seat
        system.holdSeat("seat-1", "user-A");
    }

    @Actor
    public void userAReleases(ZZ_Result r) {
        r.r1 = system.releaseHold("seat-1", "user-A");
    }

    @Actor
    public void userBHolds(ZZ_Result r) {
        r.r2 = system.holdSeat("seat-1", "user-B").success();
    }
}
