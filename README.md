# Concurrent Seat Booking System

## The Problem

You're building the concurrency layer for a seat booking system. Multiple users are simultaneously trying to reserve and book seats — think concert tickets going on sale, or airline seat selection at scale.

A user's journey:
1. **Hold** a seat (temporary reservation while they complete checkout)
2. **Confirm** the booking (payment succeeds, seat is theirs)
3. Or **release** the hold (payment fails, timeout, user abandons)

Your job is to make this work correctly when hundreds of users are doing this at the same time, contending for the same seats.

## What You Need to Implement

Implement `SeatBookingSystemImpl.java`. This is the only file you need to modify.

The interface (`SeatBookingSystem.java`) and model classes define the contract. The jcstress harness in `src/jcstress/` will stress-test your implementation across millions of thread interleavings.

**Do not modify anything in `src/jcstress/` or `src/test/`.**

You are free to engineer this however you see fit — add helper classes, use any concurrency primitives from the JDK, structure your internals however makes sense to you. There is no single right answer.

## Seat Lifecycle

```
AVAILABLE  ──holdSeat()──▶  HELD  ──confirmBooking()──▶  BOOKED
    ▲                         │
    └───releaseHold()/expire──┘
```

## Invariants Your Implementation Must Uphold

- A seat can only be held by one user at a time
- A seat can only be booked by the user currently holding it
- A booked seat is final — it cannot be re-held or released
- Expired holds make the seat available again
- No operation throws an exception under concurrent access

## Project Structure

```
src/
├── main/java/com/booking/
│   ├── model/                     # Data types (do not modify)
│   ├── SeatBookingSystem.java     # Interface (do not modify)
│   └── SeatBookingSystemImpl.java # Your implementation
├── jcstress/java/com/booking/harness/
│   └── *.java                     # Concurrency stress tests (do not modify)
└── test/java/com/booking/
    └── BasicCorrectnessTest.java  # JUnit correctness tests (do not modify)
```

## How to Run

```bash
./gradlew test          # Basic correctness (JUnit)
./gradlew stressTest    # Concurrency stress tests (jcstress)
```

See [RUNBOOK.md](RUNBOOK.md) for detailed instructions and how to read jcstress output.

## What We're Looking For

- Correctness under concurrency — no forbidden outcomes in jcstress
- Thoughtful approach to the problem
- Clean, readable code

Good luck.
