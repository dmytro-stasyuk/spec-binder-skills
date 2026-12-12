# Build changes and the runs before and after

How the build changes, how the runs before and after are made and compared, and what happens to tag filters,
parallel settings and reports. Run the build through the project's wrapper (`./mvnw`, `./gradlew`) when it has
one; if the project's own instructions (`AGENTS.md`, `CLAUDE.md`) say how to build or run tests, follow them.

## Setting up the build

The first time a module gets a migrated spec:

- **SpecBinder's dependencies, all in `test` scope**: `dev.specbinder:annotations`,
  `dev.specbinder:annotation-processor` and `dev.specbinder:execution-reporter`, at 2026.54.0 or later: the latest
  release on Maven Central, or the project's own version if it is newer. A project already on an older SpecBinder
  is raised to it, and the report says so. Never put the processor in `provided` scope: it then
  runs on the main sources too, and fails the main compile.
  - Maven: three `<dependency>` entries with `<scope>test</scope>`.
  - Gradle: `testImplementation` for `annotations` and `execution-reporter`, `testAnnotationProcessor` for
    `annotation-processor`, and a copy of the spec files into the compiled test output before the test sources
    compile, declared as inputs of that compile: SpecBinder reads the specs from there, and Gradle doesn't copy
    them. SpecBinder's getting-started guide has the task; in short:

    ```kotlin
    val specFiles = files(
        fileTree("src/test/java") { include("**/*.feature", "**/*.specb") },
        fileTree("src/test/resources") { include("**/*.feature", "**/*.specb") }
    )
    val testClassesDir = layout.buildDirectory.dir("classes/java/test")
    val copySpecFiles by tasks.registering(Copy::class) {
        doFirst { delete(fileTree(testClassesDir) { include("**/*.feature", "**/*.specb") }) }
        from(specFiles)
        into(testClassesDir)
    }
    tasks.compileTestJava {
        dependsOn(copySpecFiles)
        classpath += files(testClassesDir)
        inputs.files(specFiles).withPropertyName("specFiles").withPathSensitivity(PathSensitivity.RELATIVE)
    }
    ```
- **JUnit 5.** SpecBinder's tests run on JUnit Jupiter. If the project has none, add `junit-jupiter` (through
  `junit-bom`, at the version the project already uses for JUnit 5, else the one the SpecBinder release is built
  against, 5.14.1 or later) and run tests on the JUnit Platform: Maven's Surefire picks it up; Gradle needs
  `useJUnitPlatform()` instead of `useJUnit()`, and `testRuntimeOnly("org.junit.platform:junit-platform-launcher")`
  through the same `junit-bom`, or it runs its own older launcher and finds no tests ("OutputDirectoryCreator not
  available"). A project that runs Cucumber with the JUnit 4 runner
  (`@RunWith(Cucumber.class)`) also needs `org.junit.vintage:junit-vintage-engine` while both run side by side, so
  the JUnit Platform still runs it and the project's other JUnit 4 tests.
- **Java 23 or later.** If the build compiles with JDK 23 or later, annotation processors found on the class path
  no longer run by default: add `-proc:full` to the test compiler's arguments (Maven: `<compilerArgs>` of the
  compiler plugin; Gradle: `options.compilerArgs` of `compileTestJava`).
- **Versions while both run.** SpecBinder brings some of Cucumber's own libraries with it: its execution reporter
  the Gherkin parser, and its processor `cucumber-java` and `cucumber-core` as well (with Maven on
  the test class path; with Gradle only on the processor path). If Maven or Gradle then resolves one of them
  to a different version than the rest of Cucumber (`mvn dependency:tree`, `gradle dependencies`), import
  `io.cucumber:cucumber-bom` at Cucumber's version so they line up. SpecBinder's execution reporter also brings
  Jackson: if the project sets a Jackson version itself (a `jackson-bom`, or a version on a Jackson dependency), check
  that the two agree, and say in the
  report if they differ.

## The run before

Before changing anything, run every test of the module once, with Cucumber's JSON report switched on, and let the
run finish even when tests fail:

- Maven: `mvn clean test -Dmaven.test.failure.ignore=true -Dcucumber.plugin=json:target/migration-before.json`
- Gradle: `gradle clean test --continue`. Gradle doesn't pass `-D` options on to the tests: add
  `cucumber.plugin=json:build/migration-before.json` to `src/test/resources/junit-platform.properties` (JUnit 5
  suite) or `cucumber.properties` (JUnit 4 runner) for the run, and take it out afterwards.

If the runner already writes a JSON report (`json:` among its plugins), use that one instead. If the file isn't
written, the runner's own configuration sets `cucumber.plugin` (a `@ConfigurationParameter` on the suite class, or
`plugin` in `@CucumberOptions`) and wins over the command line: add the JSON output to it for the run, and put it
back afterwards.

**Copy the results out of the build output before anything runs `clean`**: the JSON report and the module's JUnit
XML (`target/surefire-reports/`, `build/test-results/test/`), to a folder outside the project. Every build from now
on starts with `clean`, which deletes them.

Specs that earlier migrations moved take part too: their results come from SpecBinder's execution reports, as
"Comparing the runs" says.

From the JSON, for each scenario (an `element` of type `scenario`, one per Outline row; the steps of its Feature's
and Rule's Backgrounds are in an `element` of type `background` just before it, and count as its own):

- its spec file (`uri`, starting `classpath:` or `file:`), its title (`name`), and for an Outline row the line of
  its Examples row (`line`), whose cells give the row's values;
- its result: **failed** if a step or hook has the status `failed`, `undefined`, `ambiguous` or `pending` (Cucumber
  7 fails a scenario with an undefined or pending step); else **skipped** if one is `skipped`; else **passed**. For
  a failure, note the step that failed and its error message. Check it against the JUnit results of the same run
  (the Cucumber engine's, or the JUnit 4 runner's, test results): if they disagree, as with an older Cucumber that
  skipped pending steps, take JUnit's;
- its steps' `match.location` and `match.arguments`, and its hooks' locations, which
  [step-code.md](step-code.md#what-each-step-uses) uses.

## Comparing the runs

The run after is the same command, with Cucumber's JSON going to another file (`migration-after.json`), or, when the
runner fixes where its JSON report goes, that report copied out again, for the specs still on Cucumber, after a clean build: without `clean`, the old `.feature` copy of a renamed spec stays in the
build output and Cucumber keeps running it beside SpecBinder. SpecBinder's results come from its execution
reports, switched on through the base class ([hooks-and-state.md](hooks-and-state.md#the-base-class)): one JSON
file per test class under `target/specbinder-reports/` (Maven) or `build/specbinder-reports/` (Gradle), in folders
following the test class's package. Each has
the spec file's `sourceFilePath` and, under `specs`, one entry per spec of the file, each with its `scenarios`
and its `rules` with their `scenarios`. Each scenario has a `displayName`
(`Scenario: <title>`, or `Scenario Outline: <title>`), a `status` (`passed`, `failed`, `aborted`, `skipped`; take `aborted` as skipped), its
`steps` and `backgroundSteps`, the failed one with an `error` holding the exception's type, message and stack trace
(a scenario that fails outside any step has an `error` of its own), and, for an Outline, its
`examples`, each with its
`examplesRow` values (an empty cell recorded as empty, as the spec shows it) and `status`. Cucumber's `error_message` holds the exception's class and message followed by
its stack trace: compare the class and message.

Match each scenario of the run before with the run after by:

1. its spec file, the `.feature` path becoming the `.specb` path it was renamed or moved to;
2. its title;
3. for an Outline row, the row's values;
4. when two scenarios of a spec share all of that, their order in the spec.

Then check:

- **Every scenario of the run before is in the run after, once.** One missing means its spec is covered by no
  marker, or a tag filter or `skipGenerationForTags` leaves it out that didn't before; one that appears twice means
  Cucumber still runs a spec SpecBinder also runs (a stale `.feature` copy, or a runner that picks up `.specb`
  files). Scenarios Cucumber's tag filter left out don't appear in the run before; `skipGenerationForTags` leaves
  them out of the run after too: SpecBinder generates no test for them.
- **Each ends as it did**: passed as passed, skipped as skipped, and failed as failed at the same step with the
  same error (the same assertion's expected and actual values, or the same exception). Two exceptions change by
  design, still at the same step: Cucumber's `PendingException` and its undefined-step error become an
  `UnsupportedOperationException` saying "Pending: …" or "Step is not yet implemented"
  ([step-code.md](step-code.md#step-interfaces)).
- **The module's other tests** end as they did.
- **Differences the user chose** (tags on one Examples table applying to every row; see
  [step-code.md](step-code.md#tags-on-one-examples-table)) are expected: list them, don't fix them.

Some behaviour can't show in a result: a hook that only runs for a tag, a hook that resets a mock, an attachment
or a log line. Check each hook you moved does run where it ran before, such as with a temporary print to standard
output that you remove afterwards.

When the last spec has left Cucumber, its runner finds no tests and fails the build (`NoTestsDiscoveredException`
on the JUnit Platform): expected until Cucumber is removed. If the user keeps Cucumber, set
`@Suite(failIfNoTests = false)` on the runner (with the JUnit 4 runner, delete it: it runs nothing).

## When the package won't work

The generated class takes its Java package from the spec's folder: a spec in
`src/test/resources/features/cart/` gives package `features.cart`, and its marker and test class go there too.
That fails in two cases:

- **A Spring Boot project and a spec folder outside the app's packages.** `@SpringBootTest` without `classes`
  searches for the app's `@SpringBootConfiguration` upwards from the test class's package (and from a Rule's
  `@Nested` class's), doesn't find it, and the spec's scenarios never run. If the base class already names the
  app class (`classes = …`), there's nothing to choose.
- **A folder whose name isn't a valid Java package name**, such as `user-login` or `2024`.

The user chooses, before anything changes ([SKILL.md](../SKILL.md), step 3), each answer with what it costs:

- Spring:
  - name the app class on the base class: `@SpringBootTest(classes = ShopApplication.class)`. On Spring Boot 4.2 and
    later, test classes then no longer share one Spring context, and every test class starts its own, so runs get
    slower;
  - or move the spec into a folder that matches a package under the app's (`src/test/resources/com/acme/shop/cart/`),
    as [moving-specs.md](../../restructure-spec-folders/references/moving-specs.md) says.
- An invalid folder name: rename the folder, suggesting a name without the characters a package name can't have
  (`user-login` → `userlogin`; the specs in it still on Cucumber move with it, and still run, since Cucumber finds
  them by classpath); or move the spec to another folder.
- Either case: leave that spec out of this migration.

One answer covers every spec in the migration. Later migrations follow what earlier ones did: a base class that
names the app class, migrated specs in the app's package folders, renamed folders. When the project doesn't show
it, ask.

## Tag filters

Cucumber's tag filters are read only by Cucumber. A migrated spec's scenarios ignore them unless they are carried
over, and nothing fails to say so: a smoke job would quietly run every scenario of a migrated spec. Find every
place one is set, and carry it over there:

| Where | What to do |
|---|---|
| The runner's configuration: `@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, …)`, `@IncludeTags`/`@ExcludeTags` on the suite, `tags` in `@CucumberOptions`, `cucumber.filter.tags` in `junit-platform.properties` or `cucumber.properties` | A filter that always leaves scenarios out (`not @wip and not @ignore`): add those tags to `skipGenerationForTags` in the base class's `@Gherkin2JUnitOptions`, as regular expressions on the tag without its `@` (`{"wip", "ignore"}`), so SpecBinder generates no test for them. A filter that keeps only some: treat it like the next row. |
| A build file: a Maven profile or Surefire configuration, a Gradle task or property | Add the JUnit equivalent in the same place, for SpecBinder's tests only: write the tag expression in JUnit's syntax (`@smoke and not @slow` → `smoke & !slow`; `or` → `\|`). JUnit's filter also applies to tests without tags, so limit it to the migrated tests. In Maven, in that profile: a Surefire `<execution>` of its own, with `<includes>` naming the migrated test classes (or their packages) and `<groups>${specbinder.tags}</groups>`, a property the profile sets to the expression; and `<excludes>` for the same classes in the default execution (`default-test`), keeping Surefire's default `**/*$*` exclude, or they run there too, unfiltered. In Gradle, a `Test` task of its own filtered to them, with `includeTags`/`excludeTags` from a project property, and the default `test` task excluding them. |
| The command line, in CI files and scripts (`.github/workflows/…`, `Jenkinsfile`, `.gitlab-ci.yml`, shell scripts) | Edit them the same way: next to `-Dcucumber.filter.tags=…`, select the same SpecBinder tests through the profile or task above, giving the expression when it differs from the profile's (`-Psmoke -Dspecbinder.tags="smoke & !slow"`, or `-Pspecbinder.tags=…` in Gradle). Not a bare `-Dgroups=…`: it would filter every test of the module. The skill can't run a CI pipeline, so the report lists each CI change on its own, for the team to watch on the next CI run. |
| Documentation that shows a command (a README, a wiki page in the repository) | Don't edit it: list it in the report with the command to use instead. |

When the last spec has left Cucumber, the Cucumber parts go and the JUnit ones stay. From the first migrated spec
on, the scenarios a JUnit filter or `skipGenerationForTags` leaves out don't run at all, where Cucumber's showed as skipped, so the build's run
and skipped counts under a filter drop. Say in every report how the build's totals changed, and why.

## Parallel settings

When Cucumber runs in parallel (`cucumber.execution.parallel.enabled=true` with a strategy and parallelism, in
`junit-platform.properties` or the runner's configuration), carry it over to JUnit Jupiter, for the migrated tests
only:

```
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=same_thread
junit.jupiter.execution.parallel.mode.classes.default=same_thread
junit.jupiter.execution.parallel.config.strategy=fixed
junit.jupiter.execution.parallel.config.fixed.parallelism=4
```

with Cucumber's strategy and parallelism (and its `fixed.max-pool-size`, if set), and
`@Execution(ExecutionMode.CONCURRENT)` on the base class. The
module's other JUnit tests keep running one at a time. A Rule's own scenarios still run one after another (the
generated `@Nested` class fixes their order); say so in the report.

The migrated tests now run at the same time as the module's other JUnit tests, which Cucumber's never did. If
the run after has failures the run before didn't, and they go away with SpecBinder's tests running one at a time,
the parallel settings caused them: take them out, and flag them in the report with the settings above, for the
team to add once those tests are safe to run alongside each other.

## Reports

| Cucumber output | What to do |
|---|---|
| JUnit XML (the `junit:` plugin), Surefire's or Gradle's XML | Nothing: Maven and Gradle write JUnit XML for SpecBinder's tests too. But the names change. With Maven, a migrated scenario is reported under its test class (`CartTest`) as its test method (`scenario_1`; an Outline row as `scenario_3(Integer, String)[2]`), and a Rule's under `classname="Rule: <title>"` as `rule_1_scenario_1`, so the scenario titles that Cucumber's XML used as test names are gone. With Gradle, the file and class name are the generated class's (`CartScenarios$Rule_1` for a Rule's), and each test is named by its display name (`Scenario: <title>`, `Example: [qty = 2]`). And when the migration moves Gradle from `useJUnit()` to the JUnit Platform (Cucumber's JUnit 4 runner), Cucumber's own scenarios move from one XML file per feature to the runner class's. Flag anything that keys test history or results by those names, such as a CI test-trend chart. |
| `pretty` | Nothing: the build prints test names instead. |
| `html:`, `message:` | No equivalent file. SpecBinder's execution reports (switched on through the base class) are shown by the SpecBinder IntelliJ plugin. Flag it. |
| `json:` (`cucumber.json`), and what reads it: Jenkins' Cucumber Reports (`cucumber fileIncludePattern: …`), Cluecumber, a CI step that publishes or uploads it | No equivalent. Flag each tool that reads it, by file and line. |
| Allure's Cucumber plugin (`allure-cucumber7-jvm`) | Add Allure's JUnit 5 adapter (`io.qameta.allure:allure-jupiter`; older Allure releases call it `allure-junit5`) beside it, at the same Allure version, in test scope: it reports SpecBinder's tests, without their steps, and the module's other JUnit tests too, which Allure didn't show before. Say so in the report. The Cucumber plugin goes when Cucumber does. |

Flag means: in every report, name the tools that read that output, since they keep working only for the specs
still on Cucumber; before a full migration, name them in the confirmation message, since there they stop working
altogether. `scenario.attach(…)` and `scenario.log(…)` are in
[hooks-and-state.md](hooks-and-state.md#hooks).

## Removing Cucumber

When no `.feature` spec is left in the module and the run after has matched, ask before removing Cucumber. List
what would go:

- the `io.cucumber` dependencies, and the Cucumber BOM if no dependency the project declares needs it (the Cucumber
  libraries SpecBinder brings with it are no reason to keep it: they then take SpecBinder's own versions);
- the runner classes, and the `cucumber.*` settings, wherever they are: `junit-platform.properties`,
  `cucumber.properties`, and the build file (Surefire's `configurationParameters` or `systemPropertyVariables`,
  Gradle's `systemProperty`);
- any other way the build starts Cucumber, which would otherwise go on running nothing and stay green: the JUnit
  console launcher with `--include-engine cucumber`, `io.cucumber.core.cli.Main` run through `exec` or `antrun`,
  and the dependencies only they use;
- the `@CucumberContextConfiguration` class, and the Cucumber hook, step definition and parameter type classes
  left (by now only wrappers, conversions and the step methods no spec uses);
- each step method no spec uses, with its class and pattern, so the team can keep one they meant to use (the
  report says how to get one back from git);
- JUnit's vintage engine and `junit-platform-suite`, when they were there only for Cucumber;
- the Cucumber reporting plugins (Allure's Cucumber plugin, and the like);
- the CI steps that read Cucumber's report files (a `cucumber fileIncludePattern` step, an upload or annotation of
  `cucumber.json`), which would read files nothing writes any more: for the user to keep or drop.

When the Cucumber classes go, rename the step interfaces named `…StepMethods` to free `…Steps` names (see
[step-code.md](step-code.md#step-interfaces)).

Keep a version setting that a comment ties to Cucumber but SpecBinder needs too, such as a JUnit version override
(SpecBinder is built against JUnit 5.14.1 or later): rewrite its comment instead.

If the user agrees, remove them, make each `@ScenarioScope` bean `@Scope("prototype")`, remove PicoContainer's
`Startable` and `Disposable` from the classes that implemented them, remove the Cucumber part of
the tag filters and of the parallel settings, and update the comments and Javadoc in the test sources that describe
Cucumber or PicoContainer (a class "shared between step definitions by PicoContainer", say). Then build clean and
run again: every scenario must still end as before.

Some Cucumber libraries stay on the test class path, brought by SpecBinder's execution reporter (the Gherkin
parser) and, with Maven, its processor (`cucumber-java` and `cucumber-core`): that is expected, but
with Maven it means test code that still uses Cucumber compiles. Search the test sources for `io.cucumber` imports, and remove each one
left.

If the user says no, leave Cucumber in place, with the runner set not to fail on finding no tests (see "Comparing
the runs"): running the skill again with nothing left to migrate offers the removal again.
