# Hooks and state

How Cucumber's hooks and the state its step classes share carry over to SpecBinder tests.

## The base class

Every migrated marker in a module extends one base class, created by the first migration in the module and
reused by the later ones. It outlives Cucumber, so put it in a package that isn't named after Cucumber: the
package the runner and the step definition classes have in common (`com.example.bank` for
`com.example.bank.RunCucumberTest` and `com.example.bank.cucumber.*`). Name it `SpecBase` unless the project's
names suggest better. It carries what every migrated test needs:

- `@Gherkin2JUnitOptions` for the options the migration sets, such as `skipGenerationForTags` from the runner's tag
  filter ([build-and-runs.md](build-and-runs.md#tag-filters)). Options are inherited through classes, not through
  interfaces, which is why this is a class;
- SpecBinder's execution reports, switched on by `enableExecutionReports = true` in its `@Gherkin2JUnitOptions`;
- the Spring annotations, in a Spring project ("Spring" below);
- `@Execution(ExecutionMode.CONCURRENT)`, when the project runs Cucumber in parallel
  ([build-and-runs.md](build-and-runs.md#parallel-settings));
- `@ExtendWith` for the hook extensions below, declared **after** the Spring annotations in a Spring project: JUnit
  runs the extensions' `afterEach` in reverse order, so a hook declared before `@SpringBootTest` would run after
  Spring has reset the `@MockitoBean` mocks it may check;
- the state that step interfaces of more than one spec use, as fields, and the accessors the interfaces declare
  for it. JUnit makes a new test instance for every scenario, so fields inherited from the base class start fresh
  for each one, as Cucumber's per-scenario objects did.

It implements the `ScenarioHooks` interface (below). Never put any of this on a concrete test class: a Rule's `@Nested`
class is declared inside the generated class, so it sees only the generated class and the classes above it, and
with Spring it would get a different Spring context.

## Hooks

In Cucumber, a hook without a tag runs for every scenario, whichever class declares it. A hook moved onto a step
interface would run only for specs whose marker implements that interface. So hooks go on one `ScenarioHooks`
interface (Cucumber projects often have a class called `Hooks` already), in the base class's package, which the
base class implements. Hooks reach state through accessors, as step methods do. While specs remain on Cucumber,
the Cucumber hook class implements `ScenarioHooks` too, and each hook method keeps its annotation and becomes one
call to the `ScenarioHooks` method; if its name and parameters would make it override that method (the same name
and the same parameter types after erasure), rename the Cucumber method, since Cucumber goes by the annotation
alone. Renaming changes nothing else, with one catch: Cucumber runs hooks that share an `order` in an order of
its own choosing, which a rename can change. So while specs remain on Cucumber, give such hooks distinct `order`
values matching the order the run before recorded (each scenario's `before` and `after` entries in its JSON), and
check the run after's entries show the same order. The Cucumber hook class goes when Cucumber is removed.

A hook that moves into a JUnit extension (below) keeps its code on `ScenarioHooks` as a plain `default` method:
the extension calls it, and so does the Cucumber hook. That method can't take Cucumber's `Scenario`, so give it
plain values, and for `log` and `attach` a small interface of the migration's own (`ScenarioOutput`, with the
methods the hooks use, in the forms they use them: `log(String)`, `attach(byte[], String mediaType, String name)`,
`attach(String, String mediaType, String name)`): the Cucumber hook passes one that forwards each to the matching
`Scenario` method, so its own reports stay as they were, the extension one that writes as the `scenario.attach` row below says. When Cucumber is removed,
the forwarding one goes: make `ScenarioOutput` the one class that writes as the extension did, with only the
methods the hooks still use.

| Cucumber hook | In SpecBinder |
|---|---|
| `@Before` / `@After` | A `default` method on `ScenarioHooks` annotated `@BeforeEach` / `@AfterEach`. JUnit runs an interface's `@BeforeEach` before those of the classes below it, so it runs before the generated Background, as Cucumber runs `@Before` before the Background's steps. |
| `@Before("@db")`, with a tag expression | The same, with a `TestInfo` parameter, the method doing nothing unless the test's tags match: `testInfo.getTags()` holds the tags of the scenario, its Rule and its spec, without the `@`. Write the expression's `and`, `or` and `not` as Java. |
| Several hooks, with `order = …` | One method calling them in Cucumber's order: `@Before` hooks from the lowest `order` to the highest, `@After` hooks from the highest to the lowest (the default `order` is 10000). JUnit doesn't promise an order between methods of one class, so never leave them as separate methods. For hooks with the same `order`, take the order they ran in from the run before's JSON (each scenario's `before` and `after` entries), and name it in the report. |
| `@After` that reads the scenario's result (`scenario.isFailed()`, `getStatus()`) | A JUnit extension implementing `AfterEachCallback`, declared on the base class with `@ExtendWith`. Move **every** `@After` hook into it then, in Cucumber's order, so their order holds: an extension's `afterEach` runs after all `@AfterEach` methods. It runs even when a `@BeforeEach` or the Background failed, as Cucumber's `@After` hooks do (`AfterTestExecutionCallback` doesn't). The scenario failed, as Cucumber's `isFailed()` saw it, when `context.getExecutionException()` holds an exception other than `org.opentest4j.TestAbortedException` (an aborted test is skipped), and other than the migration's own `UnsupportedOperationException` for a pending step or a step not yet implemented ([step-code.md](step-code.md#step-interfaces)): Cucumber's `isFailed()` was false for those. A step hook that needs to know whether the scenario failed can't tell from `stepFinished`, whose status is `FAILED` for those steps too: record what it needs there, and decide in the extension's `afterEach`. It reaches state through `context.getRequiredTestInstances().findInstance(SpecBase.class)` (the base class's name): for a scenario under a Rule, `getRequiredTestInstance()` is the Rule's `@Nested` instance, not the one holding the state. A hook here that also has a tag expression (`@After("@fx")`) checks `context.getTags()`, which holds the scenario's, its Rule's and its spec's tags. |
| `scenario.getName()`, `getSourceTagNames()`, `getUri()`, `getLine()` | `testInfo.getDisplayName()`, which begins with the keyword (`Scenario: …`); for an Outline row it is only the row (`Example: [amount = 800.00, …]`), so take the Outline's title from the parent's display name (`context.getParent()` in an extension) and add the row. `testInfo.getTags()` (without the `@`). The spec's path and line have no equivalent: stop and name the hook. |
| `scenario.attach(data, mediaType, name)`, `scenario.log(text)` | Save an attachment as a file in the build output (`target/specbinder-attachments/…` or `build/…`). SpecBinder's execution report keeps an entry only on a step that is running: from a step method or a step hook, record the file's path or the text with JUnit's `TestReporter.publishEntry(…)` (or `SpecBinderReporter.recordPublishedEntry(…)` in a step listener). A scenario hook (`@BeforeEach`, `@AfterEach`, the extension above) runs while no step is: an entry it publishes reaches neither SpecBinder's report nor the JUnit XML. There, print the text, and the attachment's path, to standard output, which JUnit's XML keeps, each line starting with the scenario's display name: when tests run in parallel, output can land under another test's entry. With parallel tests, also write the text to a file beside the attachments. Name the hook in the report as one whose output moved. |
| A `@Before` in a step definition class that only sets up that class's own fields | No hook: the fields go where the class's state goes ("State" below), with that setup as their initializers. |
| `@BeforeAll` / `@AfterAll` (`io.cucumber.java`, once for the whole run) | A JUnit extension implementing `BeforeAllCallback`, declared on the base class, that sets up once per run through the root store: `context.getRoot().getStore(NAMESPACE).getOrComputeIfAbsent("setup", k -> { setUp(); return (AutoCloseable) () -> tearDown(); })`. JUnit closes it when the run ends (before JUnit 5.13, return an `ExtensionContext.Store.CloseableResource` instead: 5.13 and later warn about one that isn't also `AutoCloseable`). There is no test instance here, so their code stays on `ScenarioHooks` as `static` methods, which the extension and the Cucumber hooks both call. Cucumber's JSON doesn't record these hooks, so when several share an `order`, their order is unknown: pick one, and say so in the report. A hook with an empty body is dropped, and listed in the report. JUnit's own `@BeforeAll` runs once per test class, which is once per spec: don't use it for these. While specs remain on Cucumber, the setup runs once for Cucumber's part of the build and once for SpecBinder's. |
| `@BeforeStep` / `@AfterStep` | A listener on SpecBinder's execution reporter: a class implementing `ExecutionBoundaryListener` (`dev.specbinder.reporter`) whose `stepStarted` / `stepFinished` run the hook (`stepFinished` gets the step's outcome in `step.status()`). It needs the `dev.specbinder:execution-reporter` test dependency and the execution reports switched on (see "The base class"). Register it **once per run**, from a JUnit extension declared on the base class, through the root store as for `@BeforeAll` above: `SpecBinderReporter.addBoundaryListener(listener)` when the store's entry is made, `removeBoundaryListener` when it closes. Registering it in `beforeAll` would add it again for every test class and every Rule's `@Nested` class, and each step would run the hook several times. To reach the scenario's state, the same extension implements `BeforeEachCallback` and keeps the test instance that holds the state (`context.getRequiredTestInstances().findInstance(SpecBase.class)`) in a `ThreadLocal`, which the listener reads: a step runs on its test's thread. To attach a file to the step, call `SpecBinderReporter.recordPublishedEntry(Map.of(name, path), Instant.now())` in `stepStarted`: by `stepFinished` the reporter has moved on from the step, and an entry is lost; print text from `stepFinished` to standard output instead. |

In the report, name every hook whose behaviour changed in a way the comparison can't see: a screenshot's or log
file's name that now comes from the display name, an attachment now kept in SpecBinder's report instead of
Cucumber's.

## State

A Cucumber step class gets its state through its constructor (PicoContainer, Spring) or its fields (Spring). In
SpecBinder, state is fields, and the step interfaces' accessors return them. A marker's test classes all inherit
the accessors of every interface the marker implements, and `ScenarioHooks` (on the base class) may need them too,
so state goes on the base class when hooks or the specs under more than one marker use it (Spring beans always do),
or when more than one marker implements an interface that declares its accessor (a marker that implements an
interface for one shared Background step must answer all its accessors), else on the marker. Objects the hooks
extension starts or ends (PicoContainer's `Startable` and `Disposable`) always go on the base class; never on one spec's test class. Classes that only hold state go beside the step interfaces: one
that sits in a package named after Cucumber (a `@ScenarioScope` bean in `…cucumber`, say) moves there in the first
migration that uses it, and the Cucumber classes still using it import it from there.

**What ends with the scenario ends last.** Cucumber disposes of its per-scenario objects (PicoContainer's
`Disposable`, Spring's `@ScenarioScope` beans) after every `@After` hook has run, and hooks often read them (the
last HTTP response, say). So end them after the hooks: at the end of the extension's `afterEach` when `@After` hooks
moved into one, else in an `@AfterEach` on the base class.

### PicoContainer

PicoContainer makes one instance of each class a step class's constructor asks for, per scenario, and gives the
same instance to every step class that asks for that class. So:

- one field per such class, where "State" above says (the base class, or the marker), created in the field's
  initializer, with the same instances passed
  to the constructors that take them (`private final Cart cart = new Cart(); private final Checkout checkout = new
  Checkout(cart);`), in the order PicoContainer would build them;
- an accessor per field, answering the interfaces' accessors;
- a class that implements PicoContainer's `Startable` or `Disposable`: call `start()` in a `@BeforeEach`, and
  `stop()` / `dispose()` after the hooks (see "What ends with the scenario ends last"). When Cucumber is removed, PicoContainer goes too:
  remove `implements Startable` / `Disposable` from the class, and keep the methods.

State the steps change, not only read (a step class's field that one step assigns and another reads, such as
search results or the outcome of an action), goes in a small holder class of plain fields, one per group of steps
that share it, created fresh with the test like the rest, behind one accessor (`LoanState loans()`). Don't give the
interface a getter and a setter per field.

### Spring

`cucumber-spring` takes its Spring setup from the class annotated `@CucumberContextConfiguration`.

- **Copy its annotations to the base class**, all but `@CucumberContextConfiguration`: `@SpringBootTest`,
  `@AutoConfigureMockMvc`, `@ActiveProfiles`, `@Import`, `@MockitoBean` fields, and the rest, unchanged. With the
  same annotations, Cucumber's tests and SpecBinder's share one Spring context in the same build.
- **Beans a step class used** (`@Autowired` fields or constructor parameters) become `@Autowired` fields of the
  base class, one per bean. A step class injected into another step class isn't a bean any more once it is an
  interface: what the other class read from it (a current user, say) becomes state behind an accessor both
  interfaces declare, and its methods are called on the marker, which implements both interfaces. The same goes
  for a PicoContainer step class whose constructor takes another step class.
- **A `@ScenarioScope` bean** (a new one per scenario) gets a new instance per test, in a `@BeforeEach` on the base
  class: `new` when it needs no Spring beans, else
  `applicationContext.getAutowireCapableBeanFactory().createBean(ScenarioState.class)`, which injects what it needs
  and ignores the scope. Don't autowire it: outside a Cucumber scenario its scope doesn't exist, and the first call
  on it fails. Spring doesn't track an object made by `createBean`, so if its class has cleanup (`@PreDestroy`,
  `DisposableBean`), call `destroyBean(…)` on it after the hooks (see "What ends with the scenario ends last"). When Cucumber is removed, its
  `@ScenarioScope` becomes `@Scope("prototype")`.
- **A Rule in a spec outside the app's packages** can't find the Spring Boot app: see
  [build-and-runs.md](build-and-runs.md#when-the-package-wont-work).
- Singleton beans keep their state from one test to the next, across Cucumber's and SpecBinder's tests alike, as
  they did between Cucumber scenarios: the specs' Backgrounds reset what they need, as before.
