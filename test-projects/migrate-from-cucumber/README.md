# Test projects for `migrate-from-cucumber`

Three small Cucumber-JVM projects to try the `migrate-from-cucumber` skill on. Each is a plain Cucumber project,
not migrated, whose results are known in advance: its own README lists the expected result of every scenario, so
a migration can be checked against it. Between them they cover the setups the skill handles and the awkward cases
its design discusses (`docs/ADRs/0001-migrating-cucumber-jvm-projects-to-specbinder.md`).

| Project | Build | Cucumber | What it is there for |
|---|---|---|---|
| [`library-loans`](library-loans/) | Maven | JUnit 5 suite, PicoContainer, scenarios in parallel | Most of the awkward cases: Rules; Outlines with an empty cell and with differently tagged Examples tables; custom parameter types, `@DataTableType`, `@DocStringType`; tables without column names; optional text, alternatives and a regular expression; ordered, tagged and step hooks, `@BeforeAll`/`@AfterAll`; a PicoContainer `Disposable`; unused, pending and undefined steps; a spec folder named `user-login` |
| [`bank-transfers`](bank-transfers/) | Maven | JUnit 5 suite, `cucumber-spring` (Spring Boot 3.5) | Spring: `@MockitoBean`, a `@ScenarioScope` bean with a dependency and `@PreDestroy`, Rules in specs outside the app's packages; tag filters in a Maven profile, a GitHub workflow, a `Jenkinsfile` and a script; Allure, and a CI step reading `cucumber.json` |
| [`hotel-bookings`](hotel-bookings/) | Gradle | JUnit 4 runner (`@RunWith(Cucumber.class)`), PicoContainer | The JUnit 4 runner, which the migration moves onto the JUnit Platform with the vintage engine, and Gradle |

Each project fails a scenario or two on purpose, so the skill's check that a failing scenario still fails the same
way gets exercised too.

## Trying the skill

The skill needs the files it changes to be committed in git, and these projects live inside this repository, so try
it on a copy:

```sh
cp -R library-loans /tmp/library-loans && cd /tmp/library-loans
rm -rf target build .gradle
git init -q && git add -A && git commit -qm "Before migration"
```

Then, in that folder, ask the agent for a partial migration, another, and then the rest, committing after each so
the next one starts from a clean state. For example, for `library-loans`:

1. "Migrate `src/test/resources/features/fines` to SpecBinder."
2. "Migrate `src/test/resources/features/loans` to SpecBinder."
3. "Migrate this project to SpecBinder." The skill asks you to confirm migrating everything, and asks again before
   removing Cucumber at the end.

After each step, the project's tests should end scenario by scenario as its README's Expected results say,
whether a scenario now runs under Cucumber or SpecBinder. For `bank-transfers`, also run its smoke profile and the
CI smoke command as the skill left them: they should still pick the same scenarios.

Each project needs JDK 21 and runs with its own wrapper (`./mvnw`, `./gradlew`); its README says how.

## After changing the skill

Run it again on all three, from fresh copies. To check a project itself is untouched, `git status` in this
repository should show nothing under `test-projects/`.
