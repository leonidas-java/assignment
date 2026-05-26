package com.booking.harness;

import com.booking.SeatBookingSystem;
import com.booking.SeatBookingSystemImpl;
import com.booking.model.Seat;
import com.booking.model.SeatStatus;
import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.I_Result;

import java.time.Duration;

/**
 * Two users race to hold-then-confirm the same seat (full booking flow).
 * The arbiter verifies final state: seat must be BOOKED or HELD — never AVAILABLE.
 *
 * - BOOKED: one user completed the full hold→confirm flow
 * - HELD: one user won the hold but confirm hasn't executed yet in this interleaving
 *
 * AVAILABLE is forbidden because at least one actor should win the hold.
 */
@JCStressTest
@Outcome(id = "2", expect = Expect.ACCEPTABLE, desc = "Seat is BOOKED — one user completed the flow")
@Outcome(id = "1", expect = Expect.ACCEPTABLE, desc = "Seat is HELD — winner held but interleaving ended before confirm")
@Outcome(id = "0", expect = Expect.FORBIDDEN,  desc = "BUG: Seat is AVAILABLE — hold was lost!")
@State
public class FullFlowRaceTest {

    private final SeatBookingSystem system = new SeatBookingSystemImpl(1, Duration.ofSeconds(30));

    @Actor
    public void userA() {
        if (system.holdSeat("seat-1", "user-A").success()) {
            system.confirmBooking("seat-1", "user-A");
        }
    }

    @Actor
    public void userB() {
        if (system.holdSeat("seat-1", "user-B").success()) {
            system.confirmBooking("seat-1", "user-B");
        }
    }

    @Arbiter
    public void checkState(I_Result r) {
        Seat seat = system.getSeatStatus("seat-1");
        r.r1 = seat.status().ordinal();
    }
}
