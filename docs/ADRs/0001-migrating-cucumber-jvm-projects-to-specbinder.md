# ADR-0001: A skill migrates Cucumber-JVM projects to SpecBinder

- **Status:** Accepted — 2026-12-16. Built, and tried on the three test projects and a Java 17 project (decision 23);
  published once SpecBinder 2026.54.0 is released (decision 27).
- **Date:** 2026-12-16
- **Area:** a new skill in this plugin, `migrate-from-cucumber`

## Context

Teams with an existing Cucumber-JVM suite in Java have to do the move to SpecBinder by hand today. SpecBinder
gives them some help: three options for Cucumber projects (`dataTableParameterType = CUCUMBER_DATA_TABLE`,
`addCucumberStepAnnotations`, `useCucumberAnnotationsForStepMatching`, the last two marked experimental), two
examples under `examples/migrating-from-cucumber/`, and a *Migrating from Cucumber* guide in the SpecBinder
documentation. Nothing does the work itself.

What SpecBinder does differently from Cucumber, and what shapes this design:

- **There is no global glue.** The generator finds step methods only on the marker class, its superclasses and
  the interfaces they implement (default methods included). A step method on an unrelated class, the way Cucumber
  spreads steps across glue classes, isn't found. Steps shared by several specs live on a shared base class or on
  interfaces.
- **There is no dependency injection.** State lives in fields of the test class, and JUnit creates a fresh
  instance for every test. Spring isn't integrated: the only Spring example starts the context by hand.
- **Hooks are JUnit's lifecycle methods.** `@BeforeEach`, `@AfterEach`, `@BeforeAll` and `@AfterAll`, anywhere in
  the class chain. There is nothing for tagged hooks or per-step hooks. A Background is a generated
  `@BeforeEach`, so a `@BeforeEach` in the concrete test class runs after it.
- **Steps are matched by method name.** Without Cucumber annotations, only double-quoted values and Scenario
  Outline placeholders become parameters. `I have 5 cukes` becomes a method `iHave5Cukes()` unless the spec says
  `I have "5" cukes`.
- **A data table needs names** (a header row, or a vertical table's first column) to map to a generated typed
  class.
- **Tags become JUnit `@Tag`.** Cucumber tag expressions become the build tool's tag filters.
- **An empty cell in a Scenario Outline's Examples becomes `null`**, where Cucumber passes an empty string.
- **The generated class takes its Java package from the spec's folder**, so a folder name that isn't a valid
  package name (`user-login`) is a problem.
- **A spec renamed from `.feature` to `.specb` drops out of Cucumber's run.** SpecBinder reads both extensions;
  the migration guide recommends the rename while both run side by side.

## Decisions

### 1. The skill migrates what it is given; a whole module or project only after the user confirms it

Given spec files or folders, the skill migrates only those: it creates their SpecBinder marker and test classes
and moves the step code they use. Given a module or the whole project, it migrates everything in one go, but only
after the user confirms that in the chat.

Why: teams can try SpecBinder on one or a few specs, check that nothing changed, and carry on at their own pace.
Teams that are sure can do it all at once.

### 2. During a partial migration, Cucumber and SpecBinder run side by side

The specs not yet migrated keep running under Cucumber in the same build. A migrated spec runs under SpecBinder
only, never under both.

### 3. A migrated project ends up with nothing of Cucumber left

No `@Given`/`@When`/`@Then` annotations, step methods named the SpecBinder way, typed data table classes instead
of `DataTable`, and in the end no `cucumber-java` dependency. The skill doesn't use SpecBinder's Cucumber
options: they would only keep Cucumber code alive.

Alternatives considered:

- **Move with as little change as possible.** Keep the step code and `cucumber-java`, and use the Cucumber
  options. Fastest and the smallest change, but it leaves the project half Cucumber, and two of those options are
  experimental.
- **Two passes.** First the move with as little change as possible, then an optional cleanup one spec at a time.
  Rejected in favour of getting each migrated spec to its final shape straight away.

### 4. Step code moves into interfaces with default methods; the old step methods shrink to wrappers until nothing uses them

Each Cucumber step definition class gets an interface of its own (`CartStepDefs` → `CartSteps`). For each step
method a migrated spec uses, its body moves into a default method of that interface, named the SpecBinder way
(`iAdd$p1ToTheCart(String item)`), with no Cucumber annotations. Interfaces can't hold fields, so the steps reach
state through accessor methods (`Cart cart()`), or one accessor returning a state object when there is a lot of
state.

- A migrated spec's marker class implements the interfaces its steps come from; its test class holds the state.
- While specs remain on Cucumber, the old step class implements the same interface. Its annotated methods become
  one-line calls to the interface methods, and it answers the accessors from what PicoContainer or Spring gives
  it.
- Once no spec still on Cucumber uses an old step method, the skill deletes it; once none of its methods is left,
  the class goes. The interfaces are what remains, which is how a SpecBinder project groups shared steps anyway
  (SpecBinder's `examples/going-further/example-3`).
- JUnit allows `@BeforeEach` and `@AfterEach` on interface default methods, so hooks can move with their steps.
- Each interface goes in the same package as the Cucumber step class it came from (`CartSteps` beside
  `CartStepDefs`), with no option to change it. The project's layout already says where its step code belongs,
  and a team that wants another layout can run `restructure-spec-folders` afterwards. Placing them next to the
  tests of the specs that use them was considered: most interfaces are shared by several specs, so there is no
  one place for them.
- One exception, added after trying the skill on `bank-transfers`: when that package is named after Cucumber (its
  last part is `cucumber`, a common layout), the interfaces go in a `steps` package beside it
  (`com.example.bank.cucumber` → `com.example.bank.steps`), so the SpecBinder code doesn't outlive Cucumber in a
  package with a misleading name. Considered: keeping them there regardless; always using a `steps` package next to
  the base class, which would discard the project's own layout even where it is fine.

Why: no code is copied, the specs still on Cucumber keep working, and each partial migration moves the project
closer to its final shape with no separate cleanup at the end. The specs still on Cucumber passing afterwards
checks the refactoring of the code they share.

Alternatives considered:

- **Leave the step code where it is.** SpecBinder test classes create the Cucumber step definition objects and
  call them. No change to the step code, but the finished project is SpecBinder wrapping Cucumber-shaped classes
  that still carry Cucumber annotations.
- **Move the step code into the SpecBinder classes.** Works only for steps no Cucumber spec uses any more; shared
  steps would have to be copied and kept in step.
- **Plain helper classes held in fields**, with each spec's test class implementing its step methods as one-line
  calls to them. Steps shared by several specs are repeated in every test class that uses them, and the finished
  project keeps the extra layer between steps and helpers.
- **One shared base class holding the state and every step method**, extended by every marker. Java allows one
  superclass, so it grows into one class holding every step, and the Cucumber step classes can't extend it while
  they are still in use.

### 5. The skill runs the specs before and after, and compares

Before changing anything, the skill runs the selected specs under Cucumber and records each scenario's result
(passed, failed or skipped). After the migration, it runs their SpecBinder tests and the specs still on Cucumber.
Every scenario must end the same way as before, and the number of scenarios must match, counting each Examples
row of a Scenario Outline. A scenario that already failed must fail the same way afterwards; the skill reports it
and doesn't try to fix it.

Why: the comparison is what lets a team trust each partial step and move on. Counting the scenarios catches a
spec that ends up run by both Cucumber and SpecBinder, or by neither.

Alternatives considered: running only afterwards and expecting everything to pass (blames the migration for
failures that were already there, and misses a scenario that silently stopped running); compiling only (proves
every step exists, not that it still does the same thing).

### 6. The setups the first version handles

| Area | Setup | First version |
|---|---|---|
| How steps are written | Java methods with `@Given`/`@When`/`@Then` (`cucumber-java`) | handled |
| | Lambdas in constructors (`cucumber-java8`) | stops and says why |
| | Kotlin step classes | stops and says why |
| How step classes share state | Nothing, or PicoContainer | handled |
| | Spring (`cucumber-spring`) | handled, if the sandbox check below passes |
| | Guice and other containers | stops and says why |
| How Cucumber is started | JUnit 5 suite (`@Suite` + `@IncludeEngines("cucumber")`) | handled |
| | JUnit 4 runner (`@RunWith(Cucumber.class)`) | handled; needs JUnit's vintage engine while both run side by side |
| | TestNG | stops and says why |
| Build | Maven and Gradle | handled |
| Java version | Below 17 | stops: SpecBinder needs Java 17 (21 until 2026.54.0, see below) |

"Stops and says why" means the skill checks this before changing anything.

**Spring is conditional.** Most real Cucumber-JVM projects are Spring Boot apps using `cucumber-spring`, but
SpecBinder has no Spring support and `@SpringBootTest` on a SpecBinder test class has not been tried. Before the
skill is written, a sandbox project checks that a Spring context starts correctly for SpecBinder tests, alone and
side by side with `cucumber-spring`. If that needs changes to SpecBinder itself, Spring moves to a later version.

**Sandbox result (2026-12-16): Spring is in the first version.** A small Spring Boot app with a
`cucumber-spring` suite, two specs of which were migrated, ran with no change to SpecBinder (SpecBinder 2026.53.0;
Spring Boot 3.5.16, 4.0.10 and 4.2.0; Cucumber 7.34.9). What it showed:

- `@SpringBootTest`, `@AutoConfigureMockMvc` and `@MockitoBean` work on the marker or a class it extends:
  `@Autowired` fields are injected, the Background runs after injection, Scenario Outlines and a single test class
  run alone work, and mocks reset between tests.
- **Spring annotations must go on the marker or a class it extends, never on the concrete test class.** A Rule's
  `@Nested` class is declared inside the generated class, so Spring looks only at the generated class and the
  classes above it. With the annotations on the concrete class, the Rule got a different Spring context from its
  outer class: an empty one, or one without the mocks.
- **A Rule fails when the spec sits outside the app's package tree.** The generated class takes its package from
  the spec's folder, so a spec in `src/test/resources/features/` gives package `features`. Spring Boot searches
  upwards from the nested class's package for the app's configuration, doesn't find it, and the Rule's scenarios
  never run. Two workarounds worked: naming the app class (`@SpringBootTest(classes = ShopApplication.class)`),
  or keeping the spec in a folder that matches a package under the app's (`src/test/resources/com/example/shop/…`).
  On Spring Boot 4.2.0 the first one stops test classes sharing a Spring context: every test class, Cucumber's
  included, started its own. See Open questions.
- **Cucumber and SpecBinder can share one Spring context** when their Spring annotations match (2 contexts in the
  whole run on Boot 3.5 and 4.0, the second one because of a `@MockitoBean`). Singleton beans keep their state from
  one test to the next, across both engines, as they do between Cucumber scenarios.
- **A `@ScenarioScope` bean** becomes a plain object in a field, or a prototype-scoped bean; both gave each test a
  fresh one. Autowiring the `@ScenarioScope` bean itself into a SpecBinder test fails (`No Scope registered for
  scope name 'cucumber-glue'`).
- **Side by side, the counts matched**: Cucumber ran 9 scenarios before; afterwards Cucumber ran 4 and SpecBinder
  the other 5, none lost or run twice. **But only after a clean build.** Without one, the old `.feature` copy stays
  in the build output (`target/test-classes`) and Cucumber keeps running it beside SpecBinder.
- **Cucumber refuses to run if a class in its glue path extends a class with step or hook annotations** ("You're
  not allowed to extend classes that define Step Definitions or hooks"), and runs 0 scenarios. The design here
  never has a SpecBinder class extend a Cucumber one, and the interfaces carry no Cucumber annotations.

Found on the way, not caused by SpecBinder's design:

- SpecBinder's README and getting-started page put `annotation-processor` in `provided` scope, which breaks the main
  compile of any project with main code ("Unable to get public no-arg constructor"). `test` scope works, as
  SpecBinder's own examples have it.
- The processor brings `cucumber-gherkin` 7.33.0, which Maven picked over the version `cucumber-core` asked for. It
  ran, but while both are on the classpath the versions can differ.
- Cucumber 7.34 needs a newer JUnit than Spring Boot 3.5 manages (`junit-jupiter.version` 5.14).

### 7. A migrated spec is renamed to `.specb` in the same folder, and stays `.specb`

Cucumber only looks for `.feature` files, so the rename takes the spec out of Cucumber's run with no
configuration change. SpecBinder reads both extensions, and the migration guide recommends the same. Once Cucumber
is gone, specs stay `.specb`: renaming them back would be a second rename in git for no gain.

Costs: git records a rename (`git log --follow` shows the history), links to the file from wikis or tickets
break, and editors without the SpecBinder plugin don't highlight `.specb` files.

Alternatives considered:

- **Move it to a folder Cucumber doesn't scan.** Keeps the name, but some runner setups scan the whole classpath,
  and the folder decides the generated class's Java package.
- **Exclude it by a tag** (`@migrated` on the spec, `not @migrated` in Cucumber's tag filter). Adds a tag that has
  to come out again, and a tag filter given elsewhere, such as on the command line, overrides it.

### 8. Migrated specs stay in their folder unless the user asks to move them next to their test classes

Cucumber projects usually keep spec files in `src/test/resources/features/…`; SpecBinder's examples keep each spec
next to its marker and test class in `src/test/java/…`. By default the skill leaves a migrated spec in its folder
(renamed to `.specb`, decision 7). When the user asks ("and move the specs next to their tests"), it moves them
there instead. Later migrations follow what earlier ones did: if the specs already migrated sit next to their
tests, the next ones go there too, without being asked again.

When specs are moved, the skill changes the build once so they reach the compiled output, where SpecBinder reads
them: a `testResources` entry in Maven, the copy task in Gradle. Moving a spec also changes the Java package of
its generated class, which comes from the spec's folder.

Why: the fewer things a migration moves, the easier the before-and-after comparison is to trust, and teams often
have tooling or habits built on the `features/` folder. Following earlier migrations keeps a partly migrated
project from having its specs in two kinds of place.

Alternatives considered: always moving them; asking at the start of every migration.

### 9. The skill quotes values and names tables without asking, and never rewords a step

Matching by method name forces some edits to the spec text. The skill makes these without asking:

- **It double-quotes values Cucumber picked out without double quotes** (`{int}`, `{word}`, a single-quoted
  `{string}`, regular expression groups, custom parameter types): `Given I have 5 cukes` → `Given I have "5"
  cukes`. Otherwise each value would get a step method of its own.
- **It names the columns of data tables that have no names**, such as a one-column list read as a `List<String>`
  or a key–value table read as a `Map`, so SpecBinder can generate a typed class for them.

It never rewords a step. One Cucumber pattern can cover several wordings, such as optional text (`item(s)`),
alternatives (`is/are`) or a regular expression's `(clicks|taps)`, but SpecBinder sees each wording as a different
step. The skill keeps the spec text and gives each wording a method of its own, all calling one helper that holds the
code (not one step method calling another: SpecBinder's execution reporter would record the nested call as an
extra step, found by trying the skill on `library-loans`):

```java
default void theCartHas$p1Item(Integer count)  { cartHas(count); }
default void theCartHas$p1Items(Integer count) { cartHas(count); }
private void cartHas(Integer count) { assertThat(cart().size()).isEqualTo(count); }
```

The report lists every spec line the skill changed, and git shows the diff. In a full migration, the confirmation
message says how many spec lines will change.

Why: quoting a value or naming a table's columns doesn't change what a spec says, and the before-and-after run
checks the behaviour didn't change either. Rewording is the spec author's decision, not the migration's:
`Then the cart has "1" items` reads worse, and changing `taps` to `clicks` in a mobile spec changes what it says.

Alternatives considered: showing every planned spec edit first and waiting for a go; merging the wordings into
one, which rewords the specs.

### 10. Hooks keep running for every scenario they ran for under Cucumber

In Cucumber, a hook without a tag runs for every scenario, whichever step class declares it. On a step interface
it would only run for the specs whose marker implements that interface, so hooks don't follow their steps
(decision 4). They go on a `ScenarioHooks` interface (not `Hooks`: Cucumber projects often have a class by that name) that every migrated marker implements; while specs remain on
Cucumber, the old hook methods shrink to one-line calls to it, as step methods do.

| Cucumber hook | In SpecBinder |
|---|---|
| `@Before` / `@After` | `@BeforeEach` / `@AfterEach` default methods on the `ScenarioHooks` interface. JUnit runs them before the generated Background, as Cucumber runs `@Before` before Background steps. |
| `@Before("@db")`, with a tag expression | The same, but the method checks the test's tags first (`TestInfo.getTags()`). |
| Several hooks with `order = …` | One method calling them in that order: JUnit doesn't promise an order across interfaces. |
| `@After` reading the `Scenario` (`isFailed()`, its name, its tags) | `TestInfo` for the name and tags; whether the test failed comes from a small JUnit extension (`AfterEachCallback`) declared on the migrated markers' base class, which then holds every `@After` hook, in Cucumber's order. It runs even when the Background failed, as Cucumber's `@After` hooks do, and treats an aborted test as not failed. (`AfterTestExecutionCallback` was the first choice; trying the skill showed it doesn't run when a Background fails.) |
| `@BeforeAll` / `@AfterAll` (once for the whole run) | A small JUnit extension that sets up once and cleans up when the run ends. JUnit's own `@BeforeAll` runs once per test class, which is once per spec. |
| `@BeforeStep` / `@AfterStep` | SpecBinder's execution reporter's per-step callbacks (`ExecutionBoundaryListener.stepStarted` / `stepFinished`, with the step's outcome). The skill switches on `enableExecutionReports` for migrated specs. The callbacks don't say which scenario a step belongs to; code that needs it tracks it from `scenarioStarted`. |
| `scenario.attach(…)` | Depends on what replaces Cucumber's reports (see Open questions). |

Why step hooks map to the reporter's callbacks: in real projects they are mostly screenshots and logging after
each step. Stopping on them would block whole projects, since a step hook applies to every scenario. Dropping
them would quietly lose what people rely on when a test fails, and the before-and-after comparison wouldn't
notice, because a screenshot doesn't change whether a test passes.

Alternatives considered for step hooks: stopping and saying why; dropping them and reporting what is lost.

### 11. Reports: the skill changes what has a replacement and flags what hasn't

| Cucumber output | After migration |
|---|---|
| JUnit XML (the `junit:` plugin, or Surefire's own) | Maven and Gradle already write it for SpecBinder tests; nothing to do. |
| `pretty` console output | Gone; the build prints test names instead. |
| `html:` and `message:` reports | No equivalent file. SpecBinder's execution reports, switched on for migrated specs (decision 10), are shown by the IntelliJ plugin. Flagged. |
| `json:` (`cucumber.json`), read by Jenkins Cucumber Reports, Cluecumber and other dashboards | No SpecBinder equivalent. Flagged. |
| Allure (`allure-cucumber7-jvm`) | Swapped for Allure's JUnit 5 adapter (`allure-junit5`), which reports SpecBinder tests without their steps. |
| `scenario.attach(…)` | The file is saved in the build folder and its path recorded on the running step with JUnit's `TestReporter.publishEntry`, so SpecBinder's report holds it for that step. |

Flagged means: every report names the tools that read that output, since they keep working only for the specs
still on Cucumber; before a full migration, the confirmation message names them, since there they stop working
altogether.

Why: a partial migration shouldn't be blocked over a dashboard. For a full migration the confirmation message is
where the team decides, so it names the tools that will break rather than mentioning reports in general.

Alternative considered: stopping before a full migration when the build or CI configuration (`Jenkinsfile`,
`.github/workflows/…`) reads `cucumber.json`, until the team has replaced that tool.

### 12. When a spec's folder gives a package that won't work, the user decides, once, before anything changes

The generated class takes its package from the spec's folder. That fails in two cases:

- **A Spring project and a spec folder outside the app's package tree** (`features/cart/` gives `features.cart`).
  The marker and test class go in that package too (decision 18), so the test class, and a Rule's nested class,
  can't find the Spring Boot app, and the spec's scenarios don't run. (First thought to affect only specs with a
  Rule, from the sandbox, where the test classes sat in the app's packages; trying the skill on `bank-transfers`
  showed it affects every such spec.)
- **A folder name that isn't a valid Java package name** (`user-login`).

The skill looks for both during the checks it makes before changing anything (decision 6), never halfway through.
It offers these choices, each with what it costs:

- *Spring:* name the app class in `@SpringBootTest(classes = …)` (on Spring Boot 4.2 and later, every
  test class then starts its own Spring context, so runs get slower); or move the spec into a folder that matches a
  package under the app's.
- *An invalid folder name:* rename the folder (which also affects the specs in it still on Cucumber); or move the
  spec to another folder.
- *Either case:* leave that spec out of this migration.

One answer covers the whole migration; in a full migration the confirmation message lists every spec affected.
Later migrations follow the earlier answer without asking again, as with moving specs (decision 8), unless the
user asks for something else.

Why: the user decides once, at the start, knowing what each choice costs, and a partly migrated project doesn't
handle the same problem two ways.

Alternative considered: a SpecBinder option that gives the generated class its marker's package, which would fix
both cases with nothing to choose. Rejected: no change to SpecBinder for this.

### 13. Shared state carries over as fields, and Spring's setup moves to one base class

| Cucumber | In SpecBinder | While specs remain on Cucumber |
|---|---|---|
| PicoContainer "world" objects passed into step class constructors | Fields, created fresh for each test (JUnit makes a new test instance per scenario): on the migrated markers' base class when hooks or the specs under more than one marker use them, or when more than one marker implements an interface declaring their accessor, else on the marker; never on one spec's test class. Objects the hooks extension starts or ends (`Startable`, `Disposable`) always go on the base class (round 3 result, below decision 23). The step interfaces' accessors (`cart()`) return them. A world object that needs others in its constructor is built in the order PicoContainer would build it. | Unchanged |
| The `@CucumberContextConfiguration` class (`@SpringBootTest`, `@AutoConfigureMockMvc`, `@MockitoBean`, …) | A new base class with the same Spring annotations, which every migrated marker extends. Never the concrete test class: a Rule's nested class would get another Spring context (sandbox result, decision 6). With identical annotations, Cucumber and SpecBinder share one context. | The Cucumber class stays; it goes with the last Cucumber spec. |
| Beans the steps use (`@Autowired` in step classes) | `@Autowired` fields on the base class; the accessors return them. | Unchanged |
| `@ScenarioScope` beans | A fresh instance per test: `new` when it has no Spring dependencies, otherwise created through Spring (`AutowireCapableBeanFactory.createBean(…)`). | They stay `@ScenarioScope` while Cucumber uses them; with the last Cucumber spec they become prototype-scoped beans. |

Why one base class: it keeps the Spring setup in one place, as the `@CucumberContextConfiguration` class did, which
is what lets every test share one context.

Alternative considered: the Spring annotations on each marker. Each marker would show its own setup, but the
annotations repeat, and a marker whose copy differs gets a Spring context of its own.

**Sandbox result for `createBean(…)` (2026-12-16, Spring Boot 3.5.16):** it works. A `@Component @ScenarioScope`
bean with a constructor-injected dependency, created with `createBean(…)` in a `@BeforeEach` on the base class,
gave every SpecBinder test its own instance, inside a Rule too, with the context's own beans injected. `createBean`
ignores the scope annotation and returns a plain object, not the scope's proxy, so it works even before Cucumber
has registered its scope. Cucumber scenarios in the same run still got their own scoped instance, whichever
engine ran first (three run orders tried). One catch: Spring doesn't track objects made by `createBean`, so their
`@PreDestroy` cleanup never runs on its own. Where the bean has cleanup, the skill calls
`destroyBean(…)` on it in an `@AfterEach`. Not tried: Spring Boot 4, tests running in parallel.

### 14. The skill changes only test code, build files and spec files; conversions stay in test code

The skill never changes production code (`src/main`). That holds for the whole skill, and is what a reviewer can
check from the diff. The one addition: CI files and scripts that set Cucumber tag filters (decision 17).

For conversions, it uses SpecBinder's own compile-time conversion where that already works without touching a
production class (a number, an existing enum whose constants match what the specs say, an existing static method
that builds the object from one value, a data table record type declared in the class chain). Everything else
goes through a `String` and the old conversion code, moved into a plain static method.

| Cucumber | In SpecBinder |
|---|---|
| `@ParameterType` (`Color color(String s)`) | The value is quoted (decision 9). An enum whose constants match: the step method takes a `Color`. Otherwise it takes a `String` and calls the old conversion code. |
| `@DataTableType` and `asList(Product.class)` | The interface declares a `ProductsParam` record with the column types the old code used; the step method takes `List<ProductsParam>` and builds `Product`s from it as the old code did. The Cucumber wrapper turns its `DataTable` into the same record list. |
| `@DocStringType` (JSON → `JsonNode`) | The method takes the `String` and calls the old parsing code. |
| An empty Scenario Outline cell (Cucumber passes `""`) | SpecBinder passes `null`; where a column has empty cells and the step used to get `""`, the step method turns `null` back into `""`. |

Alternative considered: adding static methods that build the object to value classes, production ones included,
so SpecBinder checks spec values at compile time. Rejected: the migration would change production code for the
sake of tests. A team can add them later.

### 15. When a scenario ends differently afterwards, the skill fixes what it caused, or stops and leaves it to the user

A difference in the before-and-after comparison (decision 5) means the migration broke something: a step wired
to the wrong code, a conversion that behaves differently, a hook that no longer runs. It can also mean a test
that passes or fails at random.

- The skill looks for the cause in its own changes and fixes it there, and runs the scenario again to rule out a
  test that fails at random.
- It never changes an assertion, or production code (decision 14), to make a scenario end the same way.
- If a difference remains, it stops and leaves its changes in place. The report lists each scenario that differs,
  what the skill tried, and how to undo the migration with git.

To start, the files the migration will change must have no uncommitted changes; otherwise the skill stops and
names them. Then `git diff` shows only the migration, and `git restore` undoes it cleanly.

Why: most differences will be the skill's own mistakes, which it can find and fix. Undoing everything with git is
a simple, safe fallback once the files it touches start out clean.

Alternatives considered:

- **Stopping at the first difference** without trying to fix it. Hands the skill's own mistakes back to the user.
- **Undoing the migration of the affected spec on its own**, keeping the specs that matched. Partly undoing changes
  that several specs share (the step interfaces) is where new mistakes creep in.

### 16. Build changes, and Cucumber is removed only when the user says so

| When | Change |
|---|---|
| The first migration in a module | Add `dev.specbinder:annotations`, `dev.specbinder:annotation-processor` and `dev.specbinder:execution-reporter` (for the execution reports of decisions 10 and 11), all in `test` scope (`provided` breaks projects with main code; decision 6, sandbox result). In Gradle: `testImplementation`, `testAnnotationProcessor`, and the spec files copied into the compiled test output, where SpecBinder reads them. |
| | JUnit Jupiter, if the project has none, with tests run on the JUnit Platform (Gradle: `useJUnitPlatform()` instead of `useJUnit()`); with Cucumber's JUnit 4 runner, also JUnit's vintage engine while both run side by side. |
| | SpecBinder 2026.54.0 or later (decision 27): the latest release, or the project's own version if newer; an older one already in the project is raised. |
| | On Java 23 or later, the compiler flag that lets annotation processors run (`-proc:full`). |
| | If SpecBinder's processor brings a different version of Cucumber's Gherkin parser than Cucumber uses, the versions lined up through Cucumber's BOM while both are in the build. |
| Before every after-run | A clean build (`mvn clean` / `gradle clean`), so the old `.feature` copy in the build output doesn't keep running under Cucumber (decision 6, sandbox result). The report reminds the user that their own local build needs one clean too. |
| When the last spec has left Cucumber | The skill lists what only Cucumber used and asks before removing it: the `cucumber-*` dependencies, the runner classes, the `cucumber.*` settings in `junit-platform.properties` or `cucumber.properties`, the `@CucumberContextConfiguration` class, and the JUnit vintage engine and `junit-platform-suite` if they were there only for Cucumber. It asks after the comparison has matched. If the user says no, Cucumber stays; running the skill again with nothing left to migrate offers the removal again. |

Why ask before removing Cucumber: it is the end state (decision 3), but the user's call to make when it comes,
not something the skill does unasked.

Alternative considered: removing it automatically, since the before-and-after run already shows nothing still
depends on it.

### 17. Tag filters are carried over wherever they are set, CI files and scripts included

Cucumber's own tag filter (`cucumber.filter.tags`) is read only by Cucumber. Left alone, a CI job that runs
`mvn test -Dcucumber.filter.tags=@smoke` would run every scenario of a migrated spec, not just the `@smoke` ones,
and nothing would fail to say so.

| Where the filter is set | Typical use | What the skill does |
|---|---|---|
| The runner configuration: `@CucumberOptions(tags = …)`, `@IncludeTags`, `cucumber.filter.tags` in `junit-platform.properties` | Always leaving things out (`not @wip and not @ignore`) | Adds SpecBinder's `skipGenerationForTags` to the migrated markers' base class, so no test is generated for those scenarios, as Cucumber never ran them. |
| A build file: a Maven profile or a Gradle task | Choosing a subset, such as a smoke profile | Adds the JUnit equivalent in the same place (`@smoke and not @slow` → `smoke & !slow` in Surefire's `groups` or Gradle's `includeTags`), limited to SpecBinder's tests so untagged unit tests aren't filtered out. |
| The command line: a `Jenkinsfile`, `.github/workflows/…`, scripts | Choosing a subset in CI | Edits them the same way. The skill can't run a CI pipeline, so the report lists each CI change on its own, for the team to watch on the next CI run. |

Documentation that shows the old command, such as a README, is flagged with the replacement, not edited.

Why: the skill can work out the replacement, and leaving CI to the team would leave a partly migrated project
running the wrong scenarios in CI until someone acts on the report.

Alternative considered: flagging command-line filters with the exact replacement instead of editing CI files,
since the skill can't run a CI pipeline to check its edit.

### 18. Marker and test classes follow `automate-spec`'s wiring rules

The skill points to `automate-spec`'s `references/java-wiring.md` instead of keeping a second copy of it: reuse a
marker that already covers the spec's location; otherwise follow the layout the project already has; otherwise
one marker per folder, named after it, with `@Gherkin2JUnit("./*.specb")`, and `<Name>Test extends
<Name>Scenarios` per spec, all in the spec's package. (`automate-spec`'s simple layout uses a bare
`@Gherkin2JUnit`, which would also cover the `.feature` specs still on Cucumber in the folder and generate unused
classes for them: found by trying the skill on `hotel-bookings`.) For a spec left in
`src/test/resources/features/cart/cart.specb`:

- `src/test/java/features/cart/CartFeature.java`, which extends the base class (below) and implements the step
  interfaces (decision 4);
- `src/test/java/features/cart/CartTest.java`, which holds the state only this spec uses (decision 13).

Every migrated marker in a module extends one base class, whatever the project's setup: SpecBinder's options
(`@Gherkin2JUnitOptions`) are inherited through classes, not interfaces, and the migration sets some
(`skipGenerationForTags`, and `enableExecutionReports` in SpecBinder releases after 2026.53.0, which lack it: there,
`@ExtendWith(SpecBinderReporter.class)` on the base class switches the reports on). It also carries the Spring
annotations (decision 13), the hook extensions (decision 10), the parallel setting (decision 24), the state several
specs share, and implements the `ScenarioHooks` interface.

Later migrations follow the layout the first one set.

Why: the marker, the test class and the generated class stay together, where the IntelliJ plugin and the other
skills look for them. The `features.cart` package only reflects where the spec is; a team that wants it gone can
move specs next to their tests (decision 8) or run `restructure-spec-folders` afterwards.

Alternatives considered:

- The app's own test packages (`com.acme.cart.CartFeature`), pointing at the spec by its path. Keeps Java code
  under the company's package names, but splits it from its generated class, which stays in `features.cart`, and
  every marker has to name its spec's path.
- `automate-spec`'s simple layout as it is: a marker per spec with a bare `@Gherkin2JUnit`. Tried first; it also
  generates code for the `.feature` specs still on Cucumber in the folder, which a spec nobody asked to migrate can
  break, and a later spec in the folder reuses the first spec's marker, whose name then misleads.
- A marker per spec naming its own file (`@Gherkin2JUnit("./book_a_room.specb")`): avoids both, but doubles the
  hand-written classes.
- The simple layout with SpecBinder told to read only `.specb` files (`supportedFileExtensions` on the base class):
  avoids the first problem, not the misleading names.

### 19. Step methods no spec uses are deleted with Cucumber

A partial migration moves only the steps its specs use (decision 4), so Cucumber step methods that no spec calls
stay behind. When Cucumber is removed (decision 16), they go too. The question the skill asks before removing
Cucumber lists them, with each one's class and pattern, and the report says how to get one back from git. Helper
methods that moved steps still use go with those steps into the interfaces; only what nothing uses is deleted.

Why: code no spec runs isn't tested by anything. Listing it in the question before removal gives the team a
chance to keep a step they meant to use.

Alternatives considered:

- **Moving them into the interfaces too.** A SpecBinder method's name comes from a step's text, and these have
  only a pattern, so a name would have to be made up from something like
  `^the user (clicks|taps) (?:the )?"([^"]*)"$`; nothing calls the method, so the compiler checks nothing.
- **Leaving them in place**, annotations and all, and not removing Cucumber while they exist. The project never
  finishes migrating.

### 20. Without a confirmed full migration, the skill suggests a first batch

Run on a module or project, the skill has already made its checks before asking to migrate everything (decision
1): every spec, the step classes each uses, the specs that need a choice (decision 12), and what would stop it.
If the user doesn't confirm, it suggests a few specs to start with, says why it chose each, and migrates them if
the user agrees. It picks specs that:

- share few step classes with the specs staying on Cucumber, so fewer Cucumber classes change;
- need none of decision 12's choices;
- between them cover what the project typically uses (data tables, hooks, Spring).

If the user says no to that too, it stops without changing anything. After a batch, the report suggests the order
of the batches still to come.

Why: running it on the whole project but not wanting all of it is usually asking where to start. A batch to try
straight away fits the "try a few, check, carry on" approach of decision 1.

Alternatives considered: stopping with no changes; writing a migration plan of every spec in batches, with no
changes.

### 21. The skill is called `migrate-from-cucumber`

Verb first, like the plugin's other skills. It uses the words of SpecBinder's *Migrating from Cucumber* guide and
its `examples/migrating-from-cucumber/` folder, it is what people are likely to ask for, and it says where a
project starts without implying how much moves at once, so partial and full migrations both fit.

Alternatives considered: `migrate-cucumber-specs` (undersells it: most of the work is in the step code, hooks and
build); `convert-cucumber-project` (suggests a one-time job on a whole project).

### 22. This repository's "no Cucumber references" rule gets one exception: migrating from Cucumber

`CLAUDE.md` says to keep user-facing text free of Cucumber references, so the plugin is presented as SpecBinder's.
This skill's name, description, README section and CHANGELOG entries can't follow that. The rule is narrowed to
read roughly: *"Keep user-facing text free of Cucumber references, except where the subject is migrating from
Cucumber (`migrate-from-cucumber`). The plugin is presented as SpecBinder's."*

Why: the rule is there so the plugin doesn't look like a Cucumber add-on. A skill whose job is moving people off
Cucumber doesn't give that impression, and the exception is narrow enough not to spread.

Alternatives considered: a separate plugin for this one skill (a second set of manifests, marketplace entries and
releases); dropping the rule.

### 23. The skill is tried on three purpose-built Cucumber projects kept in this repo, and on Cucumber-JVM's examples

Three Cucumber projects under `test-projects/migrate-from-cucumber/`, each in a domain other than shopping carts,
cover the setups of decision 6 and the awkward cases this record discusses:

1. **PicoContainer, Maven, JUnit 5 suite** (for example library loans): Rules; Outlines with empty cells; data
   tables with and without names; a `@DocStringType`; a `@ParameterType`; `item(s)` and `(clicks|taps)` wordings;
   tagged hooks, a step hook and `@BeforeAll`; step methods no spec uses; a `features/user-login` folder.
2. **Spring Boot with `cucumber-spring`, Maven** (for example bank transfers), grown from the sandbox:
   `@ScenarioScope` beans, `@MockitoBean`, Rules in `features/`, a tag filter in a Maven profile and in a CI
   workflow, a `cucumber.json` dashboard step, Allure.
3. **Gradle with the JUnit 4 runner and PicoContainer** (for example hotel bookings).

On each, the skill migrates one folder, then another, then the rest as a full migration, which also covers the
confirmation message, the first-batch suggestion and the question before removing Cucumber. A README says how to
run them and reset them with git, so anyone changing the skill can check it hasn't broken an earlier case.
Cucumber-JVM's own example projects add a check against code we didn't write.

Why: purpose-built projects make sure every decision here is exercised at least once, and keeping them in the
repo makes the check repeatable, as `demo/` does for `review-spec`.

Alternatives considered: the same projects kept outside this repo (the public repo stays free of Cucumber sample
code, but nobody else can re-run them); only real outside projects (closer to real use, but no one project covers
every case, and runs can't be compared).

**Round 3 result (2026-12-16, SpecBinder 2026.54.0-SNAPSHOT):** on all three projects, each of the three
migrations (a folder, a spec or another folder, then the whole project) ended with every scenario as before, and
Cucumber was then removed: 18 scenarios on `hotel-bookings`, 21 on `bank-transfers` (its smoke runs still picked 7
and 6 scenarios throughout), 38 on `library-loans`, whose hooks, parallel settings and execution reports were
checked beyond the comparison too. A one-off Java 17 project (parcel deliveries, Maven and PicoContainer, built
and migrated on a Java 17 JDK, not kept) migrated the same way, with nothing going wrong because of Java 17
(decision 28). The runs found no wrong result, only places where the skill's text was missing, unclear or wrong
(25 fixed the same day; one cosmetic point, mixed names for table row records, left as it is). The one that mattered: in a Spring project, the hooks extension must be declared
after `@SpringBootTest`, or Spring resets its `@MockitoBean` mocks before an `@After` hook checks them.

### 24. Parallel execution carries over to JUnit's own settings

Cucumber's `cucumber.execution.parallel.*` settings are read only by Cucumber; left alone, migrated specs would
run one test at a time and the suite would slow down without anyone noticing. The skill carries them over to
JUnit Jupiter's (`junit.jupiter.execution.parallel.enabled=true`, with the matching strategy and thread count),
scoped so the module's other JUnit tests keep running as they did: the default mode stays `same_thread`, and the
migrated markers (or their base class) are marked to run concurrently.

The sandbox hasn't tried parallel runs. If the after-run shows tests that pass alone but fail in parallel, such as
through shared singleton beans, decision 15 applies: the skill fixes what it caused, or stops and says so.

**Sandbox result (2026-12-16, Spring Boot 3.5.16, JUnit 5.14.2):** it works, with these settings in
`junit-platform.properties` and `@Execution(ExecutionMode.CONCURRENT)` on the migrated markers' base class:

```
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=same_thread
junit.jupiter.execution.parallel.mode.classes.default=same_thread
junit.jupiter.execution.parallel.config.strategy=fixed
junit.jupiter.execution.parallel.config.fixed.parallelism=4
```

- SpecBinder scenarios, Outline rows and whole test classes ran at the same time; a plain JUnit test class without
  `@Execution` still ran its tests one at a time; Cucumber stayed parallel; one Spring context was shared, with no
  context started twice in three runs, and per-test state stayed per test.
- **A Rule's own scenarios run one after another.** The generated `@Nested` class fixes its method order, and JUnit
  then runs that class's methods on one thread unless the class itself says `@Execution(CONCURRENT)`, which the
  base class's annotation doesn't reach. A Rule runs at the same time as other tests, only not its scenarios among
  themselves. Changing that would need a change to the code SpecBinder generates; the report mentions it.
- **Shared state fails under parallel runs either way.** Tests sharing one stateful singleton failed with
  SpecBinder in parallel, and failed the same way with only Cucumber in parallel: not caused by the migration.
- **New:** the migrated tests run at the same time as the module's plain JUnit tests, which Cucumber's never did
  (the engines run one after the other). If that brings failures the run before didn't have, and they go away with
  SpecBinder's tests running one at a time, the parallel settings are what the migration caused (decision 15): the
  skill leaves them out and flags them, with the settings the team could add once those tests are safe to run
  alongside.

Alternatives considered: leaving SpecBinder tests running one at a time and flagging the settings in the report;
stopping and saying why when a project runs Cucumber in parallel.

### 25. Tags on a single Examples table: the user decides, once, before anything changes

In Cucumber, a tag on one Examples table of a Scenario Outline applies to that table's rows only. SpecBinder
generates one test method per Outline, carrying the tags of all its Examples tables, and `skipGenerationForTags`
ignores tags on Examples tables. So a `not @wip` filter that left one table out under Cucumber leaves out nothing
under SpecBinder, and a `@smoke` filter picks every row of the Outline.

The skill looks for this during its checks before changing anything, as for decision 12, and offers:

- splitting the Outline, so each tagged Examples table gets its own copy of the Outline with the tag on it (the
  same steps; the spec gets longer);
- accepting that the tags now apply to every row of the Outline, in which case the comparison expects the
  different count and the report says so;
- leaving that spec out of this migration.

One answer covers the whole migration, and later migrations follow it.

Why: splitting changes how a spec reads, and whether that's worth it depends on what the tag is for; a `@wip`
table may be better deleted, while a `@smoke` subset is worth keeping apart.

Alternatives considered: always splitting the Outline without asking; stopping and saying why for any spec with
tags on an Examples table.

### 26. Spec file names with underscores: the user decides, once, before anything changes

Added after trying the skill on the test projects. SpecBinder names the generated class after the spec file,
turning hyphens into capitals but keeping underscores, so `price_a_stay.specb` gives `Price_a_stayScenarios` and a
test class `Price_a_stayTest`. Many Cucumber projects name feature files in snake_case.

When a spec to migrate has underscores in its file name, the skill asks during its checks before changing anything,
recommending the first answer: rename it to PascalCase in the same rename that changes its extension
(`price_a_stay.feature` → `PriceAStay.specb`), or keep the name. One answer covers the whole migration, and later
migrations follow it. Specs whose names already give clean class names raise no question.

Why: file naming is the team's convention, not the migration's to change unasked; but the file is renamed anyway
(decision 7), so it is the cheapest moment to fix the class names, and the question costs one line.

Alternatives considered: keeping the names, with the classes as they come out; always renaming to PascalCase.

### 27. SpecBinder is released first, and the skill requires that release (2026.54.0 or later)

Trying the skill showed it working around SpecBinder 2026.53.0 in five places: switching execution reports on by
hand (`enableExecutionReports` isn't released), tag-skipped scenarios showing up as aborted tests and changing the
build's totals, the report's older layout, the missing `BigDecimal` import, and the report losing Rules under
parallel runs (no workaround, by choice). All five are on SpecBinder's main branch. SpecBinder is released before
the skill is published, and the skill requires that release: a project on an older SpecBinder is raised to it.

Why: the skill's instructions get simpler with no "on 2026.53.0 do this" notes, the comparison needs no special
rule for tag-skipped scenarios, and migrating a project that runs Cucumber in parallel no longer risks a report
that shows passed scenarios as not run.

Alternative considered: publishing the skill now with the version notes, and simplifying it after a later release.

### 28. SpecBinder runs on Java 17, so the skill accepts Java 17 projects

Java 17 is the minimum of many Cucumber-JVM projects (it is Spring Boot 3's). SpecBinder required Java 21, and the
skill stopped for any project below it; raising only a project's tests to Java 21 was considered. Looking into why
SpecBinder needed 21 showed almost nothing did: no Java 21 language feature, eleven calls to `List.getFirst()`, and
the processor declaring `SourceVersion.RELEASE_21`. From 2026.54.0 SpecBinder, its tests and the code it generates
are built for Java 17 (checked by compiling every module, test and example for release 17, by SpecBinder's own
test suites, and by running examples on a Java 17 JDK), so the skill requires Java 17, like SpecBinder.

Alternative considered: keeping Java 21 and raising only a Java 17 project's tests to 21 during a migration.

## Deferred

- **`cucumber-java8`, Kotlin, Guice and TestNG projects.** Out of the first version; the skill stops and says
  why.
- **For the SpecBinder project, not this skill.** Checked against SpecBinder's main branch on 2026-12-16 (read
  only; 11 commits after the 2026.53.0 release). All still open there:
  - ~~The README (its Maven setup) and the website's getting-started page put `annotation-processor` in `provided`
    scope, which breaks the main compile of any project with main code.~~ Changed to `test` scope in both on
    2026-12-16, as SpecBinder's own examples have it (decision 6, sandbox result).
  - ~~A data table row type declared by hand with a `BigDecimal` component makes the generated class fail to compile:
    it writes `new BigDecimal(…)` without importing `java.math.BigDecimal`~~ (found on 2026.53.0 by trying the skill
    on `hotel-bookings`). Fixed on SpecBinder's main branch on 2026-12-16, for `BigInteger` too, with two new
    scenarios in its test specs; not released yet. Until a release has it, the skill works around it with a
    `String` component.
  - The annotation processor depends on `cucumber-java` in compile scope, so with Maven (the processor in `test`
    scope) every project using SpecBinder gets `cucumber-java` and `cucumber-core` on its test class path and can
    compile Cucumber code without a Cucumber dependency of its own (found by trying the skill on `bank-transfers`;
    Gradle keeps them on the processor path). Only three files need it, for the two Cucumber options, and only for
    the names of `@Given`, `@When` and `@Then`: referring to them by name would let the dependency go. The Gherkin
    parser stays: the processor reads specs with it, and it isn't Cucumber's runtime.
  - ~~The setup docs don't say that on Java 23 and later `javac` runs processors found on the class path only with
    `-proc:full`; without it SpecBinder silently generates nothing.~~ A note on it, with the Maven compiler
    setting, was added under the Maven setup of SpecBinder's README and of the website's getting-started page on
    2026-12-16. Listing the processor explicitly (`annotationProcessorPaths`) was considered and rejected:
    SpecBinder stays a plain `test`-scope dependency.
  - A Rule's scenarios can't run in parallel: the generated `@Nested` class carries `@TestMethodOrder`, and JUnit
    then runs its methods on one thread unless the class itself says `@Execution(CONCURRENT)` (decision 24, sandbox
    result). Accepted as a limitation for now (2026-12-16); the idea for later is to copy the marker hierarchy's
    `@Execution` onto each generated Rule class.
  - ~~Under parallel runs, the execution report could lose whole Rules, scenarios and Outline rows, and miscount
    its summary: the reporter added them to plain lists from several threads at once~~ (found by trying the skill
    on `library-loans`). Fixed on SpecBinder's main branch on 2026-12-16, with thread-safe lists and a test; not
    released yet. The skill doesn't work around it.
  - An empty cell of an Outline's Examples row reaches the step as `null` (JUnit's CSV format), where Cucumber
    passes `""`; the skill turns it back into `""` where the step relied on that. Kept as it is (2026-12-16). The
    execution report recorded such a cell as the text `"null"`, so the IntelliJ plugin couldn't match the row to its
    line in the spec: fixed on SpecBinder's main branch the same day, recording it as empty; not released yet.
  - A spec file's underscores stay in its class names (`price_a_stay.specb` → `Price_a_stayScenarios`), while hyphens
    and spaces mark word breaks. Kept as it is (2026-12-16): changing it would break existing projects' test classes,
    and the IntelliJ plugin repeats the rule; decision 26 offers PascalCase file names during a migration instead.
  - With Gradle, SpecBinder can't convert a value to a production enum through the enum's static factory method:
    to find the constant it runs that method while compiling, and Gradle's annotation processor path doesn't hold
    the main classes, so the generated class fails with "incompatible types" (found by trying the skill on
    `hotel-bookings`, round 3). Kept as it is (2026-12-16): a narrow case (Gradle, a value that isn't a constant's
    name, an enum with one factory method), and it fails while compiling, not silently. Calling the factory method
    in the generated test instead was built and dropped: a value the enum rejects would then only fail when the
    test runs, and Maven and Gradle would generate different code. The skill works around it: the step method
    takes a `String` and calls the factory method.
  - ~~When scenarios run in parallel, the execution report lists a spec's Rules in the order they started, not
    the spec's order~~ (found by trying the skill on `library-loans`, round 3). Fixed on SpecBinder's main branch
    on 2026-12-16 for specs, Rules and scenarios, with a new spec in the reporter's tests; not released yet. The
    rows of an Outline's Examples table still keep the order they ran in.
  - ~~An Outline column whose values reach an enum only through the enum's factory method (`monday` for a
    `DayOfWeek` with `of(String)`) compiled, but every row failed when the test ran: JUnit converts text to an enum
    only by the constant's exact name~~ (found while looking into the Gradle enum item above, 2026-12-16). Fixed on
    SpecBinder's main branch the same day: the generated test takes such a column as text and converts it with the
    factory method, which SpecBinder has run on every value while compiling; not released yet. A migration whose
    `@ParameterType` enum fills an Outline column relies on it.
  - An idea rather than a bug: Cucumber-format JSON from SpecBinder runs, so dashboards that read `cucumber.json`
    keep working after a migration (decision 11). Held off (2026-12-16): to revisit only if migrating teams ask,
    preferably as a converter from SpecBinder's reports run as a build step, not inside the reporter.

  Already on main but not released: `enableExecutionReports`; `skipGenerationForTags` generating no code instead of
  tests that abort; the execution report listing its specs under `specs`; data table rows as records. The skill
  relies on them, and on the fixes above: SpecBinder is released before the skill is published (decision 27).

## Open questions

None. Where to tell SpecBinder users that Java 23 and later need `-proc:full` was settled on 2026-12-16: both
SpecBinder's README and the website's getting-started page (see the SpecBinder list under Deferred).
