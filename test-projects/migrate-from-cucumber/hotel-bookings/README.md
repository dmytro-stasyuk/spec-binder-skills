# Hotel bookings: a Cucumber project run by the JUnit 4 runner

A small Gradle project whose specs run with Cucumber-JVM through the **JUnit 4 runner**
(`@RunWith(Cucumber.class)`). It is the "before" project for testing the `migrate-from-cucumber` skill: a plain
Cucumber project, with no SpecBinder in it, for the skill to migrate. Its results are known in advance (see
[Expected results](#expected-results)), so a migration can be checked by running the tests before and after it and
comparing.

The production code is a small hotel library: rooms, bookings, availability, cancellations and a price calculator
with seasonal rates and a discount for long stays.

## Running it

Needs JDK 21 (point `JAVA_HOME` at it). From this folder:

```shell
./gradlew clean test --continue
```

The build **fails**, on purpose: one scenario disagrees with the code (see [Deliberate cases](#deliberate-cases)).
The last lines read:

```
RunCucumberTest > Price a stay.The discount is given in high season too FAILED
    java.lang.AssertionError at Assert.java:89

24 tests completed, 1 failed
```

Reports:

| Report                                  | What it holds                                                    |
|-----------------------------------------|------------------------------------------------------------------|
| `build/test-results/test/TEST-*.xml`    | Gradle's JUnit XML, one file per feature and per unit test class |
| `build/reports/tests/test/index.html`   | Gradle's HTML test report                                        |
| `build/cucumber/cucumber.json`          | Cucumber's JSON report, from the runner's `json` plugin          |

Compiling the tests prints a note that `RunCucumberTest` uses a deprecated API: Cucumber 7 deprecates its JUnit 4
runner in favour of the JUnit Platform engine.

## Layout

| Path                                                     | What it is                                                                        |
|----------------------------------------------------------|-----------------------------------------------------------------------------------|
| `build.gradle.kts`                                       | Java 21 toolchain; Cucumber 7.34 (`cucumber-java`, `cucumber-picocontainer`, `cucumber-junit`) and JUnit 4.13.2; `tasks.test { useJUnit() }` (JUnit 4, no JUnit Platform) |
| `src/main/java/com/example/hotel/`                       | The hotel library                                                                 |
| `src/test/java/com/example/hotel/RunCucumberTest.java`   | The Cucumber runner: `@RunWith(Cucumber.class)`, features from `classpath:features`, glue `com.example.hotel.steps`, plugins `pretty` and `json:build/cucumber/cucumber.json`, `tags = "not @manual"` |
| `src/test/java/com/example/hotel/steps/`                 | Step classes `RoomSteps`, `BookingSteps`, `PricingSteps`; `Hooks`; `BookingContext`, the scenario state PicoContainer gives each of them |
| `src/test/java/com/example/hotel/*Test.java`             | Two plain JUnit 4 unit tests, standing for the module's other tests               |
| `src/test/resources/features/bookings/book_a_room.feature`      | Booking a room                                                             |
| `src/test/resources/features/bookings/cancel_a_booking.feature` | Cancelling a booking                                                       |
| `src/test/resources/features/pricing/price_a_stay.feature`      | Pricing a stay                                                             |

## What the specs use

| Cucumber feature                                       | Where                                                                                     |
|--------------------------------------------------------|-------------------------------------------------------------------------------------------|
| User story in the Feature description                  | All three features                                                                        |
| Free-text description below the user story             | `cancel_a_booking.feature`, `price_a_stay.feature`                                         |
| `Background:`                                          | All three features                                                                        |
| `Rule:`                                                | `book_a_room.feature` (2 Rules), `price_a_stay.feature` (2 Rules)                          |
| Scenario Outline with Examples                         | `price_a_stay.feature`: "The discount starts on a stay of 7 nights" (3 rows)               |
| Data table read through `@DataTableType`               | "the hotel has these rooms:" → `List<Room>`, converted by `RoomSteps.room(Map<String, String>)` |
| Data table read as `List<Map<String, String>>`         | "these bookings:", "these nightly rates in euros:", "these rooms are offered:"              |
| Doc string                                             | `cancel_a_booking.feature`: "the guest is sent this confirmation:"                         |
| Cucumber expression `{int}` (unquoted numbers)         | e.g. `{string} books room {int} from {string} for {int} nights`                            |
| Cucumber expression `{string}` (quoted text)           | Names, dates (`"2027-03-10"`), room types, booking references, refusal reasons             |
| A step used by two features                            | "the hotel has these rooms:" (`book_a_room` and `cancel_a_booking`)                        |
| `@Before` / `@After` hooks                             | `Hooks`: opens the hotel before each scenario; logs the bookings after a failed one        |
| PicoContainer sharing one object                       | `BookingContext`, injected into `RoomSteps`, `BookingSteps`, `PricingSteps` and `Hooks`     |
| Tag filter in the runner                               | `tags = "not @manual"` leaves out the `@manual` scenario                                   |

## Expected results

| Feature file                         | Rule                                                                   | Scenario                                                            | Examples row               | Result                  |
|--------------------------------------|------------------------------------------------------------------------|---------------------------------------------------------------------|----------------------------|-------------------------|
| `bookings/book_a_room.feature`       | A room can be booked only when it is free for every night of the stay | Book a room that is free                                            |                            | passes                  |
| `bookings/book_a_room.feature`       | A room can be booked only when it is free for every night of the stay | A room taken for one of the nights cannot be booked                 |                            | passes                  |
| `bookings/book_a_room.feature`       | A room can be booked only when it is free for every night of the stay | A stay can start on the day the previous guest leaves               |                            | passes                  |
| `bookings/book_a_room.feature`       | A room can be booked only when it is free for every night of the stay | Only the rooms free for the whole stay are offered                  |                            | passes                  |
| `bookings/book_a_room.feature`       | A room must sleep every guest of the booking                           | A room is booked for as many guests as it sleeps                    |                            | passes                  |
| `bookings/book_a_room.feature`       | A room must sleep every guest of the booking                           | A room is not booked for more guests than it sleeps                 |                            | passes                  |
| `bookings/cancel_a_booking.feature`  |                                                                        | Cancelling a week or more before check-in is free                   |                            | passes                  |
| `bookings/cancel_a_booking.feature`  |                                                                        | Cancelling less than a week before check-in costs the first night   |                            | passes                  |
| `bookings/cancel_a_booking.feature`  |                                                                        | The first night is charged at the rate of its season                |                            | passes                  |
| `bookings/cancel_a_booking.feature`  |                                                                        | A cancelled room can be booked again                                |                            | passes                  |
| `bookings/cancel_a_booking.feature`  |                                                                        | The guest is sent a confirmation of the cancellation                |                            | passes                  |
| `bookings/cancel_a_booking.feature`  |                                                                        | The front desk sees a cancellation made on the day of arrival (`@manual`) |                      | not run (filtered out)  |
| `pricing/price_a_stay.feature`       | Each night costs the rate of the season it falls in                    | A stay in low season                                                |                            | passes                  |
| `pricing/price_a_stay.feature`       | Each night costs the rate of the season it falls in                    | A stay in high season                                               |                            | passes                  |
| `pricing/price_a_stay.feature`       | Each night costs the rate of the season it falls in                    | A stay that runs into high season                                   |                            | passes                  |
| `pricing/price_a_stay.feature`       | Stays of 7 nights or more get 10% off                                  | The discount starts on a stay of 7 nights                           | Standard, 6 nights, 600    | passes                  |
| `pricing/price_a_stay.feature`       | Stays of 7 nights or more get 10% off                                  | The discount starts on a stay of 7 nights                           | Standard, 7 nights, 630    | passes                  |
| `pricing/price_a_stay.feature`       | Stays of 7 nights or more get 10% off                                  | The discount starts on a stay of 7 nights                           | Suite, 10 nights, 2250     | passes                  |
| `pricing/price_a_stay.feature`       | Stays of 7 nights or more get 10% off                                  | The discount is given in high season too                            |                            | **fails** (deliberate)  |

Unit tests, all passing:

| Test class            | Tests                                                                                                         |
|-----------------------|---------------------------------------------------------------------------------------------------------------|
| `AvailabilityTest`    | `aRoomBookedForOneOfTheNightsIsNotFree`, `aRoomIsFreeFromTheDayThePreviousGuestLeaves`, `aCancelledBookingFreesTheRoom` |
| `PriceCalculatorTest` | `eachNightIsPricedAtTheRateOfItsSeason`, `aStayOfSevenNightsGetsTenPercentOff`, `aStayOfSixNightsPaysTheFullPrice` |

Totals:

| Count                                             | Number |
|---------------------------------------------------|--------|
| Scenarios in the feature files                    | 17, the `@manual` one included; one of them is an outline with 3 Examples rows |
| Scenarios run (outline rows counted one each)     | 18     |
| Scenarios passed                                  | 17     |
| Scenarios failed                                  | 1      |
| Scenarios not run (`@manual`)                     | 1      |
| Unit tests (all pass)                             | 6      |
| Gradle: tests completed / failed                  | 24 / 1 |

## Deliberate cases

| Case                                   | Where                                                                                     | Why                                                                                                   |
|----------------------------------------|-------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|
| A failing scenario                     | `price_a_stay.feature`, "The discount is given in high season too"                         | The spec gives the 10% long-stay discount on every night; `PriceCalculator.price` gives it on low-season nights only. It fails with `expected:<1260.00> but was:<1400.00>`. |
| A manual scenario                      | `cancel_a_booking.feature`, "The front desk sees a cancellation made on the day of arrival" (`@manual`) | Left out by the runner's `tags = "not @manual"`. Its steps have no step definitions.                 |
| A step definition no feature uses      | `RoomSteps.roomIsClosedForRepairs`: `room {int} is closed for repairs from {string} for {int} nights` | Glue that a migration has to keep or drop knowingly.                                                  |
| The JUnit 4 runner without the JUnit Platform | `build.gradle.kts`: `tasks.test { useJUnit() }`; `RunCucumberTest`                   | A migration to JUnit 5 has to switch Gradle to the JUnit Platform and keep the JUnit 4 unit tests running, with the vintage engine. |

## How the results are reported

**Gradle's JUnit XML.** The JUnit 4 runner reports each feature as a test class named after the Feature's title,
and each scenario as a test named after the Scenario's title. The runner class does not appear in the XML, and
neither do Rules. Spaces in the file name are written as `#20`. From `build/test-results/test/TEST-Price#20a#20stay.xml`:

```xml
<testsuite name="Price a stay" tests="7" skipped="0" failures="1" errors="0" ...>
  <testcase name="A stay in low season" classname="Price a stay" time="0.002"/>
  <testcase name="The discount starts on a stay of 7 nights #1" classname="Price a stay" time="0.001"/>
  <testcase name="The discount starts on a stay of 7 nights #2" classname="Price a stay" time="0.001"/>
  <testcase name="The discount starts on a stay of 7 nights #3" classname="Price a stay" time="0.001"/>
  <testcase name="The discount is given in high season too" classname="Price a stay" time="0.004">
    <failure message="java.lang.AssertionError: expected:&lt;1260.00&gt; but was:&lt;1400.00&gt;" ...>
```

- Each row of a Scenario Outline's Examples is a test named after the outline, with ` #1`, ` #2`, ... added in row
  order.
- The `@manual` scenario is not in the XML at all: the tag filter drops it before JUnit sees it.
- Each feature's `<system-out>` holds the `pretty` plugin's output, with ANSI colour codes.
- On the console, Gradle names a failed scenario `RunCucumberTest > <Feature title>.<Scenario title>`.
- The unit tests are reported as usual: `classname="com.example.hotel.AvailabilityTest"`, `name` the method name.

**Cucumber's JSON** (`build/cucumber/cucumber.json`) has one entry per feature, with `uri` such as
`classpath:features/pricing/price_a_stay.feature`. Each scenario's Background steps come as an element of type
`background` just before it. Each step has `match.location` (the step method, such as
`com.example.hotel.steps.BookingSteps.booksRoom(java.lang.String,int,java.lang.String,int)`) and `match.arguments`
(each argument's `val`, quotes included for `{string}`, and its `offset` in the step text). Outline rows have the
keyword `Scenario Outline` and the line of their Examples row. The hooks appear as each scenario's `before` and
`after`, with their own `match.location`.
