# Wiring a SpecBinder spec to Java (JUnit 5)

How a spec file becomes a runnable JUnit 5 test, and how to write the code behind it. Shared by
`automate-spec`, `separate-out-specs`, `restructure-spec-folders` and `extract-composite-step`.

When this file and the project disagree, the project wins: read the generated code and copy what it does.

## The classes, in either mode

SpecBinder generates in one of two modes, set by `@Gherkin2JUnitOptions(shouldBeAbstract = …)` on the marker or
any class above it. The option is inherited, and different markers in one project can set it differently, so
work out the mode for each spec. Without the option, the mode is abstract.

**Abstract mode** (the default):

```
<Name>Feature     you write it    a marker annotated @Gherkin2JUnit, pointing at one or more spec files
   ^
<Name>Scenarios   generated       abstract; extends the marker; one @Test per Example, one @Nested class
   ^                              per Rule, one public abstract method per distinct step
<Name>Test        you write it    extends <Name>Scenarios and implements the step methods; JUnit runs this
```

An unimplemented step is a compile error in `<Name>Test` ("is not abstract and does not override abstract
method …"). That is the point: the compiler's error list is the to-do list.

**Concrete mode** (`shouldBeAbstract = false`):

```
<Name>Feature     you write it    the marker; the step methods go here (or above it)
   ^
<Name>Test        generated       concrete; extends the marker; one @Test per Example, one @Nested class per
                                  Rule, and a stub for each step not yet implemented above it; JUnit runs this
```

Never write a `<Name>Test` in concrete mode: the generator writes a class of that name, and yours would clash
with it. What an unimplemented step does depends on `unimplementedStepBehavior`:
- `FAIL` (the default): its stub calls `Assertions.fail("Step is not yet implemented")`, so the class compiles
  and each Example using the step fails with that message.
- `ABORT`: its stub calls `Assumptions.assumeTrue(false, "Step is not yet implemented")`, so those Examples are
  reported as aborted (skipped), not failed.
- `COMPILATION_ERROR`: its stub's body is the bare text `Step is not yet implemented`, so the generated class
  doesn't compile until the step is implemented.

In both modes:
- SpecBinder is an annotation processor. It runs during `javac` (test compilation), so the generated class
  exists only after the test sources compile, and is regenerated whenever they compile. A build after a change to
  spec files alone finds nothing to compile and keeps the old one, so rebuild with `clean` then. Never edit it.
- Generated sources land in `target/generated-test-sources/test-annotations/` (Maven) or
  `build/generated/sources/annotationProcessor/java/test/` (Gradle).
- The generated class's name is the spec file's name plus a suffix: `classSuffixIfAbstract` (default
  `Scenarios`) or `classSuffixIfConcrete` (default `Test`).

## Markers and which specs they cover

- `@Gherkin2JUnit` with no value: every `.specb` and `.feature` file in the marker's own package. It does not
  look in subpackages.
- `@Gherkin2JUnit("./**/*.specb")`: a glob, resolved against the marker's package. `**` reaches subpackages,
  so one marker can cover a whole tree of specs.
- `@Gherkin2JUnit("specs/cart.feature")`: one file by path, for example under `src/test/resources`.
- The generated class is named after the spec **file** (`cart-items.specb` → `CartItemsScenarios` in abstract
  mode) and is put in the **spec file's package**, which is not necessarily the marker's. It extends the
  marker. In abstract mode, put `<Name>Test` in that same package.
- Specs usually sit next to their marker in `src/test/java`. With Maven that needs a `<testResources>` entry
  including `src/test/java` with `**/*.specb` and `**/*.feature`; if specs there are not being picked up,
  check the `pom.xml` for it.
- `@Gherkin2JUnitOptions` on a marker or any class above it configures generation and is inherited; a child
  overrides only the options it sets. Options that change the code you write: `shouldBeAbstract`,
  `dataTableParameterType`, `useStepKeywordInStepMethodName`, `alwaysUseBigDecimal`, `emptyScenarioBehavior`,
  `emptyRuleBehavior`.

## What the generated class contains

- **Ability** (= Feature): the class. Its `@DisplayName` is the title; the description goes into its Javadoc.
- **Example** (= Scenario): a `@Test` method `scenario_1`, `scenario_2`, … in file order.
- **Rule**: a non-static `@Nested` inner class `Rule_1`, `Rule_2`, …; its Examples are
  `rule_1_scenario_1`, …. Being inner classes, they call the same step methods and see the same fields as the
  outer test instance.
- **Background**: a `@BeforeEach` method calling the steps: `background()` at Ability level, `ruleBackground()`
  inside a Rule's class, taking `TestInfo` or another JUnit parameter only when one of its steps needs it (before
  SpecBinder 2026.52.0, always `TestInfo`). The Ability's runs first, then the Rule's.
- **Scenario Outline** with `Examples:`: one `@ParameterizedTest` with a `@CsvSource` holding the table. Each
  placeholder in a step that names a column, in double quotes (`"<qty>"`) or not (`<qty>`, even touching other
  text, as in `<qty>kg`), becomes a step argument, typed as a quoted value is, from every value of its column and
  the step's other uses. A `<word>` naming no column is plain step text.
- **Empty Example or Rule** (title only): a test that fails (`emptyScenarioBehavior` /
  `emptyRuleBehavior`: `FAIL` by default, or `ABORT`, or `COMPILATION_ERROR`), tagged `new`.
- **Tags**: `@Tag` on the class, Rule class or test method.
- **Comments** (`#` lines): ignored by the generator.

JUnit creates a fresh test instance for every Example (and every outline row), so instance fields are the
scenario's state and start clean each time. They live on `<Name>Test` in abstract mode, and on the marker (or a
class above it) in concrete mode.

## Step methods

The generated class declares each distinct step once: as `public abstract void …` in abstract mode, or as a
`public void …` stub in concrete mode. A composite step, a step followed by `*` sub-steps where composite steps
are on, gets a `protected` composite method instead, which runs its sub-steps and needs no implementation.

**Names.** Derived from the step's text:
- The keyword (`Given`, `When`, `Then`, `And`, `But`, `*`) is dropped, so the same text under different
  keywords is one method. (`useStepKeywordInStepMethodName = true` keeps it as a prefix: `givenMyCart…`.)
- Words are split on whitespace. The first word is all lower case; every later word gets a capital first
  letter and the rest of it in lower case (`the JSON report` → `theJsonReport`).
- Characters that can't be in a Java identifier are dropped. Inside a word, punctuation other than an
  apostrophe starts a new capital (`signed-in` → `SignedIn`, `user's` → `Users`).
- Each `"quoted value"`, an outline's `"<placeholder>"` included, and each outline placeholder written without
  quotes is replaced by `$p1`, `$p2`, … in place, numbered left to right: `I see the "Free shipping" banner` →
  `iSeeThe$p1Banner`, `I add <qty> items of "<product>"` → `iAdd$p1ItemsOf$p2`. SpecBinder 2026.52.0 and earlier
  number the placeholders without quotes after the quoted values: `iAdd$p2ItemsOf$p1`.

**Parameters.** One per value, in the order of their numbers, named `p1`, `p2`, … (you may rename them).
Types are inferred from the value: `true`/`false` → `Boolean`, whole numbers → `Integer` (`Long` if too large),
decimals → `Double`, a single character → `Character`, anything else → `String`. Two kinds of number keep the
text they are written with: a whole number with leading zeros, such as `"0042"`, is a `String`, and a decimal
whose digits after the point end in a zero, such as `"10.60"`, a `BigDecimal` (in SpecBinder 2026.52.0 and
earlier, the octal number 34 and the `Double` 10.6). With `alwaysUseBigDecimal = true`, every decimal is a
`BigDecimal`, `"19.99"` and `"1.5e3"` too, in steps, data tables and Examples tables alike, while whole numbers
stay `Integer` or `Long`. A step method written by hand that takes a `Double` for such a decimal still gets it. A
parameter takes the type that fits its value in every use of the step, and an outline's Examples column takes it
too: `"1"` in one use and `"1.5"` in another make it a `Double` (a `BigDecimal` with `alwaysUseBigDecimal`),
`"1.5"` and `"10.60"` a `BigDecimal`, and `"1"` and `"Dune"` a `String`.

**Doc string.** A step followed by `"""` gets one extra trailing `String docString` parameter. The text arrives
verbatim (indentation kept), with no line break added at its end (SpecBinder 2026.53.0 and earlier add one). A content type after the opening `"""` (`json`, `svg`, …)
is for the IDE only; the value is still a `String`.

**Data table.** Depends on `dataTableParameterType`:
- `LIST_OF_OBJECT_PARAMS` (default): a `List<XParam>`, where `X` is the step's last word capitalised
  (`my cart contains the following products:` → `List<ProductsParam> products`). `XParam` is a record
  nested in the generated class, with one typed component per column, read as `name()`, `quantity()`. To
  tighten types (say, an enum column), move the step method and the `XParam` record into the marker and edit
  them; the generator then uses yours.
- `LIST_OF_MAPS`: `List<Map<String, String>>`, header cells as keys.
- `CUCUMBER_DATA_TABLE`: a `DataTable`; needs a `getTableConverter()` in the hierarchy.

A table whose first row opens with `!` in place of the first `|` is written vertically: the names run down its
first column and each further column is one record. It reaches the step as the table written normally would: by
default, one `XParam` per value column, its names matched to the fields of your own `XParam` as a header row's are;
with `LIST_OF_MAPS`, one map per value column, keyed by the names; with `CUCUMBER_DATA_TABLE`, a `DataTable` already
turned to the normal layout, so `asMaps()` needs no `transpose()`. A vertical and a normal table on steps ending with
the same word share one `XParam` type.

**JUnit-resolved parameters.** A step can also receive `TestInfo`, `TestReporter`, `@TempDir Path`, or a value
from a custom `ParameterResolver` (marked `@JUnitResolved`). The generator only sees the marker's hierarchy, so
declare such a step there with its full signature: as an abstract method in abstract mode, implemented by
`<Name>Test`; implemented directly on the marker in concrete mode.

**Never hand-guess a signature.** Build, open the generated class, and copy each step method's exact signature:
in abstract mode into `<Name>Test`, with `@Override`; in concrete mode onto the marker, without `@Override`,
since nothing above it declares the step. On the next build, the generator finds the marker's method and drops
the stub.

## Where step implementations live

In concrete mode every step goes on the marker, or on a base class or interface above it, so all the specs under
one marker share one implementation per step text. Name the marker's fields after what they hold, since they
serve every spec under it. The rest of this section is about abstract mode.

A step method placed on the marker, a base class it extends, or an interface it implements (as a `default`
method) is detected by the generator, which then leaves that step out of the generated class. Every `*Test`
under that marker inherits the one implementation. So:

- A step that only this spec uses goes on `<Name>Test`.
- A step several specs share, worded identically, goes once in the shared place the project already uses: the
  marker, a base step class, or a step interface (interfaces hold no state, so they declare an accessor such as
  `Cart cart()` that the test implements). Never implement the same step twice.
- Share `Given` and `When` steps. Keep `Then` steps on the concrete test unless they are truly generic:
  shared assertions couple unrelated specs and hide what each one checks.
- When you find two `*Test` classes with the same step and the same body, hoist it: move the method (and any
  private helper it uses) to the shared place, delete every copy, rebuild, and re-run each affected test.
  A copy you missed shows up as "method does not override or implement a method from a supertype".

## Finding step methods nothing calls

Only generated classes call step methods: each scenario method of a `*Scenarios` class (abstract mode) or a
generated `*Test` (concrete mode) calls the method of each step it has, as a composite step's method does for its
sub-steps. A step method nothing calls is left behind when a spec rewords or drops a step, when a step moves to a
shared place, or when a class keeps an override of a step its specs no longer have. In abstract mode the compiler
flags an `@Override` whose step no generated class declares any more (see "Reading compile errors"); the methods it
doesn't flag are the ones to look for: steps on markers, base classes and step interfaces, and overrides of a step
that a class above still declares.

1. Rebuild first, so every generated class is regenerated from the spec files as they are now: a stale one still
   calls the step its spec dropped.
2. Take as candidates the step methods, named from a step's text as "Names" says, on the classes this run touched
   and on the markers, base classes and step interfaces they inherit steps from. Hooks (`@BeforeEach`,
   `@AfterEach`), accessors and helpers are not step methods.
3. For each candidate, find the generated classes that inherit it: those of every marker that is, extends or
   implements the class it is on. For a shared base class or step interface that means the generated classes of
   every marker in the project that uses it, not only this spec's. Search them for a call to it (`methodName(`);
   an IDE's find-usages answers this at once, when one is connected.
4. Keep a method that is called anywhere else in the test sources: from another step's body, a helper or a
   hand-written test. Keep, and list in the report, a method whose step is still in a spec file that has no
   generated class, such as one the generator skips: it may be wired later.
5. Delete each of the rest, with the private helpers, fields and imports only it used. Rebuild, and run the tests
   of every spec whose generated classes inherit from a class you changed. A method you shouldn't have deleted
   shows up in abstract mode as a compile error, the generated class still declaring it abstract, and in concrete
   mode as the regenerated `<Name>Test` stubbing its step again.

An override with the same body as the method above it is not unused: the generated classes call it. Removing it
is hoisting (see "Where step implementations live"), and it changes what the step works on: the method above
writes its own class's fields, not the override's, so a step of the class that reads those fields then reads
nothing. Java also prefers a superclass's method to an interface's default one, so removing an override from a
class that extends one and implements the other can run the superclass's version. After removing an override,
check which method each call now reaches.

## Finding the project's existing wiring pattern

Before creating anything, look at how the project already does it, and copy that:

1. Search the test sources for `@Gherkin2JUnit` and `@Gherkin2JUnitOptions`: which markers exist, which specs
   their value or glob covers, and which options apply.
2. Find classes that extend a `*Scenarios` class: where abstract mode's hand-written tests live and how they are
   named. In concrete mode there are none: the steps are on the markers.
3. Note what markers extend and implement: base test classes (fixtures, Spring context, browser setup) and
   step interfaces.
4. Search those for steps whose wording matches this spec's steps: they are already implemented and need no
   override.
5. Look at the nearest existing step implementations for the house style (in `*Test` classes in abstract
   mode, on markers in concrete mode): how they reach the system, the helpers and fixtures they use, and their
   assertion style.

**Prefer what is nearest.** When the project does things in more than one way, copy the pattern of the specs
closest to this one: first those in the spec's own package, then those in sibling packages (under the same
parent), then further out. Nearby specs usually exercise the same part of the system with the same fixtures,
while distant ones may follow another area's or an older convention. This applies to every choice above: the
marker, the base classes and step interfaces, where shared steps go, and the style of the step bodies.

If a marker already covers the spec's location, use it and add only `<Name>Test` in abstract mode, or only the
missing steps on the marker in concrete mode. If the project has a pattern for a new area (a marker per package
extending a common base, say), follow it. If the project has no SpecBinder
specs wired yet, use the simple layout: a marker `<Name>Feature` with a bare `@Gherkin2JUnit`, in the spec's
package, plus `<Name>Test extends <Name>Scenarios`, and tell the user that is the layout you chose.

If the build has no SpecBinder dependency at all (`dev.specbinder:annotations` and
`dev.specbinder:annotation-processor`, the latter on the test annotation-processor path), tell the user what is
missing and ask before changing build files.

## Writing step bodies

- **Exercise the code the way the project's specs and tests already do**: at the same level (a class, a
  service, an HTTP endpoint, the UI) and with the same fixtures and helpers for setting it up and reaching it.
- Keep scenario state in fields of `<Name>Test` (or behind the accessor a step interface asks for).
- Fake only what the project's tests already fake, and the same way. Don't stub the very code a step is
  meant to exercise.
- A step whose production code doesn't exist yet (no method, endpoint or UI control to call) must **fail, not
  pass**: throw
  `new UnsupportedOperationException("Not yet drivable: <what is missing, e.g. no endpoint to cancel an order>")`.
  The project still compiles, the Example fails with that message, and the missing piece goes in your report.
  Never leave a step empty or make it pass without checking anything.
- Don't change production code to make a step drivable, and don't edit the spec to fit the code. If a step's
  wording makes it impossible to automate faithfully, stop and tell the user.

### Assertions

Write `Then` steps so a failure shows the expected and actual values, and so the SpecBinder IntelliJ plugin
can offer **Accept actual** (it rewrites the expected value in the spec with the actual one):

- Use one equality assertion per step that fails with `org.opentest4j.AssertionFailedError` carrying both
  values: SpecBinder reads expected and actual from that error, whichever library threw it. Use the library the
  project's tests already use. JUnit's `assertEquals(expected, actual, message)` (expected first) and AssertJ's
  `assertThat(actual).isEqualTo(expected)` both qualify; JUnit 5 always puts opentest4j on the test classpath.
  Assertions that only report true or false, such as `assertTrue`, Hamcrest's `assertThat`, or a thrown
  exception, carry no values.
- Pass the spec's value as `expected` unchanged. Don't parse it, re-order it, change case or collapse whitespace.
  (With SpecBinder 2026.53.0 and earlier, a doc string ends with a line break the spec doesn't show: trimming that
  one line break is the only normalisation allowed.)
- Render `actual` into exactly the format the spec uses for that value, deterministically (stable order, fixed
  formatting), so that when it is right it equals the expected text character for character.
- Compare a whole block in one call, not field by field. A value that can contain line breaks needs a doc
  string in the spec.

## Compiling and running one test class

Build and run tests with the project's build tool from the command line, even when an IDE is connected. If the
user explicitly asks you to use the IDE, use its build and run tools instead. On the command line, use the
project's wrapper (`./mvnw`, `./gradlew`) when there is one:
- Generate and compile: `mvn -q clean test-compile` or `gradle clean compileTestJava`. Without `clean`, a build
  after a change to spec files alone compiles nothing, and the old generated class stays.
- Run one class: `mvn -Dtest=CartTest test` (add `-pl <module> -am -Dsurefire.failIfNoSpecifiedTests=false`
  in a multi-module build), or `gradle test --tests 'com.acme.cart.CartTest'` (`:<module>:test` for a
  module).
- Check the run included the Examples under Rules (they run as nested classes such as `CartTest$Rule_1`). If
  they are missing, widen the filter to `CartTest*`. Maven's results are in `target/surefire-reports/`, one
  `TEST-<class>.xml` per class: the Examples under a Rule are listed there as testcases whose `classname` is the
  Rule's display name (`Rule: …`), and the class's own count, in the XML and on the summary line, can be 0 when
  the spec has a Rule, even with Examples outside it.
- Run some of its Examples: find each one's test method in the generated class by its `@DisplayName`
  (`scenario_2`, or `rule_1_scenario_2` in the nested class `Rule_1`), then filter on it:
  `mvn -Dtest='CartTest#scenario_2+scenario_3' test`, `mvn -Dtest='CartTest$Rule_1' test`, or
  `gradle test --tests 'com.acme.cart.CartTest$Rule_1.rule_1_scenario_2'`. Check the results hold those Examples
  and no others; if the filter missed one, run the whole class and read the results for those Examples only.
- Run every test of a module: `mvn test -pl <module>` or `gradle :<module>:test`, or just `mvn test` or
  `gradle test` in a single-module build.

If the project's own instructions (its agent instructions file, such as `AGENTS.md` or `CLAUDE.md`) say how to
build or run tests, follow them instead.

### Reading compile errors

| Error | Meaning |
|---|---|
| `<Name>Test is not abstract and does not override abstract method xyz(…) in <Name>Scenarios` | a step still to implement: copy its signature from the generated class |
| `method does not override or implement a method from a supertype` | the step's text changed (so its name did), or it is now implemented higher up; delete or rename the override |
| `incompatible types` at a call in the generated class | the spec's values infer a different type than your method takes, or a refined `XParam` / enum doesn't accept a value |
| `cannot find symbol: class <Name>Scenarios` | the processor didn't run for this spec: no marker covers it, the glob misses it, or the build has no annotation processor |
| `duplicate class: …<Name>Test` (concrete mode) | you wrote a `<Name>Test`, but the generator writes one: move its steps to the marker and delete it |
| errors on a `Step is not yet implemented` line in the generated class (concrete mode, `COMPILATION_ERROR`) | a step still to implement on the marker |
| `method does not override or implement a method from a supertype` on the marker (concrete mode) | remove `@Override`: a step on the marker overrides nothing |

After any change to a spec's step text, rebuild before trusting the generated class.

### Reading test results

Treat every failure as one of three things, and say which in your report:
- **A wiring bug** (wrong call, wrong setup, leaked state, a faulty assertion): fix it and run again.
- **Missing production code** (an `UnsupportedOperationException("Not yet drivable: …")`): expected; list it.
- **The system behaves differently from the spec**: the assertion's expected and actual values show how.
  Report it; don't change the spec or the production code to make it pass unless the user asks.

In concrete mode, a failure or abort saying "Step is not yet implemented" is none of these: it is a step still
to write on the marker. Write it and run again; it is never a result to report.
