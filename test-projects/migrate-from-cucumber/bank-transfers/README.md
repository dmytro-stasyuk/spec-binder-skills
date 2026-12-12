# bank-transfers

A small Spring Boot app tested with Cucumber-JVM and `cucumber-spring`. It is the "before" project for testing the
`migrate-from-cucumber` skill: a plain Cucumber project, not migrated, for the skill to migrate. The specs read like
a bank's own, and the project deliberately uses the Spring, tag-filter and report features that a migration has to
carry over (listed under [Deliberate cases](#deliberate-cases)).

## What is in it

- **The app** (`src/main/java/com/example/bank`): accounts (`account`), transfers between them with a daily limit
  per account (`transfer`), an exchange-rate client for transfers into another currency (`fx`, an interface whose
  real implementation calls an HTTP service), a REST API (`POST /transfers`, `GET /accounts/{id}`,
  `GET /accounts/{id}/transfers`) and in-memory repositories.
- **The specs** (`src/test/resources/features`):

  | Feature file                                  | What it covers                                                               |
  |-----------------------------------------------|------------------------------------------------------------------------------|
  | `accounts/account_balances.feature`           | Deposits and reading a balance through the API. No Rules.                   |
  | `transfers/transfers_between_accounts.feature`| Transfers and the daily limit. Two Rules, one with its own Background; a Scenario Outline; `@smoke @slow`. |
  | `transfers/foreign_currency_transfers.feature`| Transfers into another currency, `@fx` on the Feature. Three Rules, one with its own Background. |
  | `transfers/transfer_api.feature`              | The REST API: `"""json` request bodies, status codes, response bodies; one `@fx` scenario. Holds the scenario that fails on purpose. |

- **The Cucumber glue** (`src/test/java/com/example/bank/cucumber`): `CucumberSpringConfiguration`,
  `TransferContext`, `AccountSteps`, `TransferSteps`, `TransferApiSteps`, `ExchangeRateSteps` and `Hooks`.
- **The runner**: `src/test/java/com/example/bank/RunCucumberTest.java`.
- **The other tests**: `BankApplicationTests` (`@SpringBootTest` with MockMvc), `AccountServiceTest` and
  `TransferServiceTest` (plain unit tests), standing for the module's tests that aren't Cucumber's.

## Running it

Java 21 is needed. Maven comes with the wrapper.

```sh
./mvnw test                                                   # every test and every scenario
./mvnw test -Psmoke                                           # only the @smoke scenarios (the JUnit tests still run)
./mvnw test -Dcucumber.filter.tags="@smoke and not @slow"     # what the CI smoke job runs
scripts/smoke.sh                                              # @smoke, as before a push
```

A full run ends in `BUILD FAILURE` because one scenario fails on purpose (see below). Add
`-Dmaven.test.failure.ignore=true` to finish the build and still get the reports:

- `target/cucumber-reports/cucumber.json` and `target/cucumber-reports/cucumber.html`
- `target/allure-results/` (Allure results; `allure serve target/allure-results` shows them, if you have the
  Allure command line)
- `target/surefire-reports/`

A tag filter doesn't remove the other scenarios from the Surefire count: the Cucumber engine reports them as
skipped. `cucumber.json` and the Allure results only hold the scenarios that ran.

## Expected results

Normal run: `./mvnw clean test`. Smoke run: `./mvnw clean test -Psmoke` (or `scripts/smoke.sh`). The last column is
the CI smoke job, `-Dcucumber.filter.tags="@smoke and not @slow"`. "Skipped" means filtered out by the tags.

| Feature file                                   | Scenario                                                              | Examples row (already sent, amount, balance) | Tags            | Normal     | Smoke   | CI smoke |
|------------------------------------------------|-----------------------------------------------------------------------|----------------------------------------------|-----------------|------------|---------|----------|
| `accounts/account_balances.feature`            | A deposit is added to the balance                                     |                                              | `@smoke`        | passed     | passed  | passed   |
| `accounts/account_balances.feature`            | A deposit must be a positive amount                                   |                                              |                 | passed     | skipped | skipped  |
| `accounts/account_balances.feature`            | The balance can be read through the API                               |                                              | `@smoke`        | passed     | passed  | passed   |
| `transfers/foreign_currency_transfers.feature` | The amount is converted into the receiver's currency                  |                                              | `@fx @smoke`    | passed     | passed  | passed   |
| `transfers/foreign_currency_transfers.feature` | The converted amount is rounded to the cent                           |                                              | `@fx`           | passed     | skipped | skipped  |
| `transfers/foreign_currency_transfers.feature` | The rate is looked up for every transfer                              |                                              | `@fx`           | passed     | skipped | skipped  |
| `transfers/foreign_currency_transfers.feature` | A transfer up to the limit is converted in full                       |                                              | `@fx`           | passed     | skipped | skipped  |
| `transfers/foreign_currency_transfers.feature` | The transfer is refused when no rate is available                     |                                              | `@fx`           | passed     | skipped | skipped  |
| `transfers/transfer_api.feature`               | A valid transfer request is carried out                               |                                              | `@smoke`        | passed     | passed  | passed   |
| `transfers/transfer_api.feature`               | A request without an amount is rejected                               |                                              |                 | passed     | skipped | skipped  |
| `transfers/transfer_api.feature`               | A transfer over the daily limit is refused                            |                                              |                 | **failed** | skipped | skipped  |
| `transfers/transfer_api.feature`               | A transfer into another currency reports the converted amount         |                                              | `@fx`           | passed     | skipped | skipped  |
| `transfers/transfer_api.feature`               | The transfers of an account can be listed                             |                                              |                 | passed     | skipped | skipped  |
| `transfers/transfers_between_accounts.feature` | The money leaves one account and reaches the other                    |                                              | `@smoke`        | passed     | passed  | passed   |
| `transfers/transfers_between_accounts.feature` | A transfer cannot be larger than the balance                          |                                              |                 | passed     | skipped | skipped  |
| `transfers/transfers_between_accounts.feature` | The whole balance can be sent                                         |                                              |                 | passed     | skipped | skipped  |
| `transfers/transfers_between_accounts.feature` | What is left of the daily limit can still be sent (Outline)           | 200.00, 800.00, 1000.00                      |                 | passed     | skipped | skipped  |
| `transfers/transfers_between_accounts.feature` | What is left of the daily limit can still be sent (Outline)           | 600.00, 400.00, 1000.00                      |                 | passed     | skipped | skipped  |
| `transfers/transfers_between_accounts.feature` | What is left of the daily limit can still be sent (Outline)           | 999.99, 0.01, 1000.00                        |                 | passed     | skipped | skipped  |
| `transfers/transfers_between_accounts.feature` | A transfer over what is left of the limit is refused                  |                                              | `@smoke`        | passed     | passed  | passed   |
| `transfers/transfers_between_accounts.feature` | Many small transfers add up to the limit                              |                                              | `@smoke @slow`  | passed     | passed  | skipped  |

Totals:

| Run       | Scenarios passed | Failed | Skipped (filtered out) | Surefire overall (21 scenarios + 10 JUnit tests) |
|-----------|------------------|--------|------------------------|--------------------------------------------------|
| Normal    | 20               | 1      | 0                      | 31 run, 1 failure, 0 skipped                     |
| Smoke     | 7                | 0      | 14                     | 31 run, 0 failures, 14 skipped                   |
| CI smoke  | 6                | 0      | 15                     | 31 run, 0 failures, 15 skipped                   |

The 10 JUnit tests (`BankApplicationTests` 2, `AccountServiceTest` 4, `TransferServiceTest` 4) pass in every run.

**The scenario that fails on purpose**, "A transfer over the daily limit is refused" in `transfer_api.feature`: the
spec expects the API's message to be `Daily transfer limit of 1000.00 EUR exceeded`, but the app answers
`Daily limit of 1000.00 EUR exceeded: 1000.00 EUR left today`, the wording `transfers_between_accounts.feature`
expects. The step `the response body matches:` fails on the `message` field; the status (422) and the error code
match. The failure's last HTTP response is attached to the report.

## Deliberate cases

- **Specs outside the app's package tree, with Rules.** The features sit in `src/test/resources/features/accounts`
  and `features/transfers`, not under `com/example/bank`. Rules are in two files:
  `transfers_between_accounts.feature` (2 Rules, the second with its own Background) and
  `foreign_currency_transfers.feature` (3 Rules, the first with its own Background).
- **A `@ScenarioScope` bean with a dependency and `@PreDestroy`.** `TransferContext` is a `@Component @ScenarioScope`
  with a constructor-injected `ObjectMapper` and a `@PreDestroy` method, `discard()`. It holds whose account is
  whose, the transfers made, the last refusal and the last HTTP response, and is used by `AccountSteps`,
  `TransferSteps`, `TransferApiSteps` and `Hooks`.
- **`@MockitoBean`.** `CucumberSpringConfiguration` is `@CucumberContextConfiguration @SpringBootTest
  @AutoConfigureMockMvc` with a `@MockitoBean ExchangeRateClient`. `ExchangeRateSteps` stubs and verifies it.
- **Both injection styles.** `@Autowired` fields in `AccountSteps` and `ExchangeRateSteps`; constructor injection in
  `TransferSteps`, `TransferApiSteps` and `Hooks`.
- **Hooks** (`Hooks`): a `@Before` that empties the in-memory repositories (singletons shared by every scenario), an
  `@After("@fx")` that checks the exchange-rate mock was used and resets it, and an `@After` that attaches the last
  HTTP response body to the report when the scenario failed (`scenario.attach`).
- **Steps shared across features**, such as `the following accounts:`, `the balance of {string} is {bigdecimal}`,
  `{string} transfers {bigdecimal} to {string}`, `the daily transfer limit of {string} is {bigdecimal}`,
  `the exchange rate from {string} to {string} is {bigdecimal}` and `the API responds with status {int}`.
- **A step no feature uses**: `the exchange rate service is down`, in `ExchangeRateSteps`.
- **Gherkin**: user stories in every Feature, Backgrounds at Feature and Rule level, a Scenario Outline, data tables
  with a header row, `"""json` doc strings, Cucumber expressions with `{int}`, `{bigdecimal}` and `{string}`
  (and an optional `transfer(s)` / `time(s)`), and tags: `@fx` on a Feature and on one Scenario, `@smoke` on 7
  scenarios, `@smoke @slow` on one.
- **Tag filters in the build and CI**:
  - `pom.xml`: profile `smoke` sets `cucumber.filter.tags=@smoke` in Surefire's `systemPropertyVariables`.
  - `.github/workflows/ci.yml`: job `smoke` runs `./mvnw -B test -Dcucumber.filter.tags="@smoke and not @slow"`.
  - `Jenkinsfile`: stage `Smoke tests` runs `./mvnw -B test -Dcucumber.filter.tags='@smoke'`.
  - `scripts/smoke.sh`: runs `./mvnw -B test -Dcucumber.filter.tags="@smoke"`.
- **Consumers of the Cucumber reports**:
  - `cucumber.json`: in `ci.yml`, the `cucumber-report-annotations-action` step and an `upload-artifact` step (job
    `test`), and an `upload-artifact` step (job `smoke`); in the `Jenkinsfile`, the
    `cucumber fileIncludePattern: '**/cucumber.json'` post step.
  - Allure: the `allure-cucumber7-jvm` dependency in `pom.xml`, its plugin in `RunCucumberTest`,
    `src/test/resources/allure.properties` (results go to `target/allure-results`) and the upload of
    `target/allure-results` in `ci.yml`.
- **The runner** selects the features with `@SelectClasspathResource("features")`, as many projects do. Cucumber
  warns during discovery that a package selector should be used instead; the warning is expected.

The CI workflow and the `Jenkinsfile` are here for the skill to find; they don't run from this folder.
