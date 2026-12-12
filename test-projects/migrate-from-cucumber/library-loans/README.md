# Library loans: a Cucumber-JVM project to migrate

A small library system (a catalog, members, loans, fines and a sign-in portal) with Cucumber acceptance tests.
It is the "before" project for testing the `migrate-from-cucumber` skill: a plain Cucumber-JVM 7 project on the
JUnit Platform, not migrated yet. Its specs and glue use many of Cucumber's awkward features on
purpose, each in a place where a real project would use it, so a migration has to deal with all of them.

## Running it

Needs JDK 21. From this folder:

```sh
./mvnw clean test -Dmaven.test.failure.ignore=true
```

Without `-Dmaven.test.failure.ignore=true` the build fails, because three scenarios fail on purpose (see below).

- `RunCucumberTest` is a JUnit 5 suite that runs every feature file under `src/test/resources/features`.
- `src/test/resources/junit-platform.properties` sets the glue, the plugins, the tag filter
  (`not @ignore and not @wip`) and parallel execution (fixed, 4 threads).
- Reports land in `target/cucumber.json` and `target/cucumber.html`.
- `CatalogTest`, `FineCalculatorTest`, `FullNameTest` and `SignInServiceTest` are plain JUnit 5 unit tests of the
  production code: the module's other tests.

## Expected results

| Feature file | Scenario | Example | Result |
|---|---|---|---|
| `catalog/browsing-the-catalog.feature` | Searching by title | | passed |
| | Searching by author | | passed |
| | Browsing one shelf | | passed |
| | Only the best-rated books | | passed |
| | Search results are ranked by rating | | filtered out (`@ignore`) |
| | The availability report counts copies on the shelf and on loan | | passed |
| | Librarians download the catalog as a spreadsheet | | passed |
| `loans/borrowing-books.feature` | Borrowing the only copy of a book | | passed |
| | Borrowing one of several copies | | passed |
| | Nobody can borrow a book whose copies are all out | | passed |
| | Borrowing within the loan limit | Current membership tiers: standard, 2 | passed |
| | Borrowing within the loan limit | Current membership tiers: student, 4 | passed |
| | Borrowing within the loan limit | Current membership tiers: premium, 9 | passed |
| | Borrowing within the loan limit | Family membership, not offered yet: family, 11 | filtered out (`@wip`) |
| | A member with one book on loan borrows another | | passed |
| | A member at the loan limit is turned away | | passed |
| `loans/renewing-loans.feature` | The librarian approves a renewal | | passed |
| | The librarian rejects a renewal | | passed |
| | An overdue loan cannot be renewed | | passed |
| | A returned book cannot be renewed | | passed |
| | A loan can be renewed twice at most | | passed |
| | Renewing from the mobile app | | pending: `PendingException` (JUnit counts it as an error) |
| `fines/overdue-fines.feature` | Returning a book late | 2 days late, 0.00 | passed |
| | Returning a book late | 3 days late, 0.25 | passed |
| | Returning a book late | 10 days late, 2.00 | passed |
| | Returning a book one day late is free | | passed |
| | Returning several books late | | passed |
| | A book returned months late | | passed |
| | A student returns a book a week late | | failed: expected 0.63 but was 0.62 |
| | The head librarian waives a fine | | passed |
| | Front-desk staff cannot waive a fine | | passed |
| `members/registering-members.feature` | Registering as a student | | passed |
| | A profile without a valid email address is turned away | | passed |
| | Printing the member's name on the card | Ada King Lovelace | passed |
| | Printing the member's name on the card | Alan (no middle name) Turing | passed |
| | Printing the member's name on the card | Grace Brewster Hopper | passed |
| `user-login/signing-in.feature` | Signing in with the right PIN | | passed |
| | Signing in with a wrong PIN | | passed |
| | Three wrong PINs in a row lock the account | | passed |
| | A card reported lost cannot be used to sign in | | failed: undefined step `the member has reported the card lost` |

### Totals

| | Count |
|---|---|
| Scenarios run by Cucumber (in `target/cucumber.json`) | 38 |
| passed | 35 |
| failed: assertion | 1 |
| failed: undefined step | 1 |
| pending | 1 |
| Filtered out by the tag filter | 2 |
| Unit tests (all pass) | 20 |

Maven's console reports the same run as `RunCucumberTest`: tests run 40, failures 1, errors 2 (the undefined and
the pending scenario), skipped 2 (the filtered-out ones); and, with the unit tests, `Tests run: 60, Failures: 1,
Errors: 2, Skipped: 2`. The Surefire XML file for `RunCucumberTest` lists only 34 test cases, because it merges
outline rows of different features that share a name such as `Example #1.1`; the console count is the right one.

The three failures are deliberate:

- **A student returns a book a week late**: the spec and the code disagree. The spec rounds half a 1.25 fine up
  to 0.63; `FineCalculator` rounds half to even, giving 0.62 (and `FineCalculatorTest` pins that down).
- **Renewing from the mobile app**: its step throws `io.cucumber.java.PendingException`. On the JUnit Platform,
  Cucumber 7 reports a pending scenario as an error, not as skipped.
- **A card reported lost cannot be used to sign in**: one of its steps has no step definition.

Discovery also logs a warning that the classpath resource selector `features` should be a package selector. It is
harmless, and kept because `@SelectClasspathResource("features")` is how many Cucumber projects select their
features.

## Where each Cucumber feature is used

Specs, in `src/test/resources/features/`:

- `catalog/browsing-the-catalog.feature`: a header table turned into `Book` objects by a `@DataTableType`
  (`List<Book>`, in a Background step the loans and fines features share); a
  single-quoted and a double-quoted `{string}` on the same step; `{word}` (the shelf); `{double}` (the rating);
  a one-column table without a header read as `List<String>`; a raw table read as `List<List<String>>`;
  `copy/copies`; an `@ignore` scenario; a scenario-level `@smoke` tag.
- `loans/borrowing-books.feature`: two `Rule:` blocks; `book(s)` written as "1 book" and "3 books";
  `{int} copy/copies of {string} is/are available` written both ways; the `{loanStatus}` enum parameter type;
  the `{relativeDate}` parameter type; a Scenario Outline with two Examples tables, one tagged `@smoke` and one
  `@wip`; `{word}` for member names and tiers; the shared `the loan/renewal/registration is refused because`
  step.
- `loans/renewing-loans.feature`: a feature description; the regular-expression step
  `^the librarian (approves|rejects) the renewal$`, used with both words; `{relativeDate}` as tomorrow,
  3 days ago and in 15 days; `falls/fell`; `time(s)`; `{loanStatus}` as overdue and returned; the pending step.
- `fines/overdue-fines.feature`: four `Rule:` blocks, one with its own `Background:`; `{bigdecimal}`; a header
  table read with `asMaps()`; `day(s)` written as "1 day" and "7 days"; the `@admin` scenario that needs the
  tagged hook; the scenario that fails on purpose.
- `members/registering-members.feature`: a `"""json` doc string turned into a `MemberProfile` by a
  `@DocStringType` (Jackson); a two-column table without a header read as `Map<String, String>`; a Scenario
  Outline with an empty Examples cell that reaches the step as `""` and is checked with `middle.isEmpty()`.
- `user-login/signing-in.feature`: lives in a folder whose name is not a valid Java package name; holds the
  undefined step; `{int}` PINs.

Glue, in `src/test/java/com/example/library/`:

- `support/Hooks.java`: static `@BeforeAll` and `@AfterAll`; `@Before(order = 10)` starts the library day and
  `@Before(order = 20)` opens the desk, which needs the day; `@Before("@admin")` hands the desk to an
  administrator after it opens; `@BeforeStep` and `@AfterStep`; an `@After` that reads `scenario.isFailed()`,
  calls `scenario.log(...)` and attaches a text dump of the loans with `scenario.attach(...)`; a plain `@After`.
- `steps/FineSteps.java`: a plain `@Before` inside a step definition class, which sets up the fine calculator.
- `support/LibraryWorld.java`: the scenario's state, injected by PicoContainer into the hooks, the parameter
  types and four of the five step definition classes.
- PicoContainer also builds production classes with constructor dependencies: `LoanDesk(Catalog, MemberRegistry)`
  and `SignInService(MemberRegistry)`, one of each per scenario.
- `support/ExportFolder.java`: implements PicoContainer's `org.picocontainer.Disposable`, so the scenario's
  temporary export folder is deleted when the scenario ends.
- `support/LibraryParameterTypes.java`: `@ParameterType` for `{loanStatus}` (an enum whose constants are the
  spec's words in capitals) and for `{relativeDate}` (which needs the scenario's day from `LibraryWorld`),
  the `@DataTableType` for `Book` and the `@DocStringType` for JSON.
- `steps/`: five step definition classes, named in three styles (`CatalogSteps`, `LoanStepDefinitions`,
  `MemberStepDefs`, `FineSteps`, `PortalSignInStepdefs`). Private helpers serve several steps:
  `LoanStepDefinitions.borrow`, `FineSteps.returnLate`, `CatalogSteps.exportedLines`.
- Three step definitions no spec uses: `there are no results` (`CatalogSteps`), `the member has no overdue
  loans` (`LoanStepDefinitions`) and `the member signs out` (`PortalSignInStepdefs`).

Scenarios run in parallel, so no glue keeps state in static fields: everything a scenario changes lives in objects
PicoContainer creates for that scenario.
