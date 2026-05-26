# Runbook

## Prerequisites

- Java 21+
- Gradle wrapper is included (no install needed)

Verify your Java version:
```bash
java --version
```

## Build

```bash
./gradlew build -x test
```

## Run Correctness Tests (JUnit)

These are single-threaded tests that verify basic contract compliance:

```bash
./gradlew test
```

## Run Concurrency Stress Tests (jcstress)

jcstress is an OpenJDK tool that systematically explores thread interleavings. It runs each test scenario millions of times and reports all observed outcomes.

### Quick run (recommended)

```bash
./gradlew stressTest
```

### Run a specific test

```bash
./gradlew shadowJar
java -jar build/libs/jcstress.jar -t "HoldRaceTest"
```

### Run with verbose output

```bash
./gradlew shadowJar
java -jar build/libs/jcstress.jar -v
```

### Reading the output

A passing test:
```
  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
  true, false   4,812,331   52.8%   ACCEPTABLE  User A wins the hold
  false, true   4,301,224   47.2%   ACCEPTABLE  User B wins the hold
```

A failing test:
```
  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
  true, true          3      0.0%   FORBIDDEN   BUG: Both users hold the same seat!
```

Any `FORBIDDEN` outcome — even a single observation — is a failure.

### HTML report

After a run, jcstress generates a detailed HTML report at:
```
results/index.html
```

## Stress Test Inventory

| Test | Scenario |
|------|----------|
| `HoldRaceTest` | 2 actors race to hold the same seat |
| `ThreeWayHoldRaceTest` | 3 actors race to hold the same seat |
| `ConfirmVsHoldRaceTest` | Holder confirms while another actor attempts to hold |
| `ReleaseVsHoldRaceTest` | Holder releases while another actor attempts to hold |
| `IndependentSeatsTest` | Two actors hold different seats (should never contend) |
| `DoubleConfirmRaceTest` | Holder and non-holder both attempt to confirm |
| `BookingDurabilityTest` | Once booked, state must never regress |
| `FullFlowRaceTest` | Two actors execute the full hold→confirm flow |
| `ReleaseRecycleTest` | Released seat is properly recyclable |
