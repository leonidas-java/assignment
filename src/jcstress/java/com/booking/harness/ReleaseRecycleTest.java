package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.Seat;
import com.booking.model.SeatStatus;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.I_Result;

import java.time.Duration;

/**
 * User A holds then releases. User B races to hold at the same time.
 * The arbiter checks final state after both actors complete.
 *
 * Valid:
 * - HELD (by B): A released first, B grabbed it
 * - AVAILABLE: B tried before A released, B failed, then A released
 *
 * Forbidden:
 * - BOOKED: nobody confirmed anything
 */
@JCStressTest
@Outcome(id = "1", expect = Expect.ACCEPTABLE, desc = "Seat HELD by B — B grabbed after A released")
@Outcome(id = "0", expect = Expect.ACCEPTABLE, desc = "Seat AVAILABLE — B raced too early, A released")
@Outcome(id = "2", expect = Expect.FORBIDDEN,  desc = "BUG: Seat is BOOKED — nobody confirmed!")
@State
public class ReleaseRecycleTest {

    private final SeatBookingSystem system;

    public ReleaseRecycleTest() {
        system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));
        system.holdSeat("seat-1", "user-A");
    }

    @Actor
    public void userAReleases() {
        system.releaseHold("seat-1", "user-A");
    }

    @Actor
    public void userBHolds() {
        system.holdSeat("seat-1", "user-B");
    }

    @Arbiter
    public void checkState(I_Result r) {
        Seat seat = system.getSeatStatus("seat-1");
        r.r1 = seat.status().ordinal();
    }
}
