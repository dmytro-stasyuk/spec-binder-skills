# Moving step code

How a migrated spec's steps, its text and the conversions behind it become SpecBinder code. The SpecBinder
basics (generated classes, step method names, data table records) are in
[java-wiring.md](../../automate-spec/references/java-wiring.md).

The end state: each Cucumber step definition class has become a plain Java interface whose `default` methods hold
the step code, named the SpecBinder way and with no Cucumber annotations. Markers implement the interfaces their
specs need. While a spec still on Cucumber uses a step, its Cucumber method stays, as a one-line call to the
interface method; once none does, the method goes, and once a class has no methods left, the class goes.

## What each step uses

The Cucumber JSON report of the run before
([build-and-runs.md](build-and-runs.md#the-run-before)) has, for every step of every scenario:

- `match.location`: the Cucumber step method it ran, such as `com.acme.steps.CartStepDefs.iHaveCukes(int)`;
- `match.arguments`: each value the step's pattern picked out, as `val` and `offset` (where it starts in the step's
  text, after the keyword). For a `{string}`, `val` includes the quotes it was written with;
- for a step with no match, a `result.status` of `undefined`, or, in a dry run, `skipped` with an empty `match`.

Each scenario's `before` and `after` entries name the hooks that ran for it the same way. Read the step
definition classes those locations name; don't guess from the patterns.

Scenarios Cucumber's tag filter leaves out (`@ignore`, `@wip`) aren't in that report, but they are still in the
spec, so their steps need the same edits, ready for when the tag comes off. Get their matches from
a dry run without the tag filter: Cucumber's JSON again, with `cucumber.execution.dry-run=true` and
`cucumber.filter.tags` set to an expression that keeps every scenario, given the same way as the plugin
([build-and-runs.md](build-and-runs.md#the-run-before)). When the runner sets the tags itself (`tags` in
`@CucumberOptions`, or a `@ConfigurationParameter`), that wins: put the expression (`@manual or not @manual`) and
the dry run (`dryRun = true`) there for the run, and put them back afterwards. A dry run matches steps without
running any step code.

## Spec text

Matching by method name forces a few edits to the spec's text. Make them, and no others: never reword a step.
List every line you change in the report.

- **Quote the values a pattern picked out.** For each argument of each step, except a regular expression's capture
  that only chooses between wordings (see "Several wordings" below), if the value isn't already inside
  double quotes in the spec, put it in double quotes: `Given I have 5 cukes` → `Given I have "5" cukes`; a value in
  single quotes (`{string}` accepts both) gets double quotes instead: `When I pick 'red'` → `When I pick "red"`.
  Without the quotes, SpecBinder makes the value part of the method name, and each value gets a method of its own.
  An argument that is an outline `<placeholder>` needs nothing: SpecBinder takes placeholders as values with or
  without quotes. If a value itself contains a double quote, stop and name the step: it can't be quoted.
- **Name the columns of a data table that has none.** Look at how the Cucumber step method reads its table:
  - as rows with names from a header row (`asMaps()`, `List<Map<…>>`, `asList(Product.class)` through a
    `@DataTableType` taking a `Map`, a Java object list through the default table transformer): the table has a
    header row already;
  - as a list of single values (`List<String>`, `asList()` of a one-column table): add a header row naming what the
    values are, taken from the step's text or the method's parameter name (`| fruit |`);
  - as names and values down two columns (`Map<String, String>`, `asMap()`): make it a vertical table, by
    changing the first row's opening `|` to `!`. The names in its first column then become the record's
    components, and the step gets a list holding that one record;
  - as raw cells (`List<List<String>>`, `cells()`, `asLists()`): add a header row naming each column for what
    the code does with it, unless the code already treats the first row as a header (skips it, or reads names
    from it): then the table has one. If the code compared or printed the header row's cells, rebuild them from
    the names, so its messages stay the same.
- **Several wordings stay as they are.** One Cucumber pattern can cover several wordings: optional text
  (`item(s)`), alternatives (`is/are`), a regular expression's `(clicks|taps)`. SpecBinder sees each wording as a
  different step, with a method of its own (see "Step interfaces" below). Don't change the wording to save a
  method. A captured alternative is a wording when the method only uses it to pick what to do (`if ("clicks"
  .equals(how))`); when it uses the text as data (compares it with a result, stores it, passes it on), it is a
  value: quote it (`the result should be (yes|no)` → `the result should be "yes"`).

### Tags on one Examples table

In Cucumber, a tag on one Examples table of a Scenario Outline applies to that table's rows only. SpecBinder
generates one test method per Outline, carrying the tags of all its Examples tables, and its
`skipGenerationForTags` ignores tags on Examples tables. So a filter like `not @wip` that left one table out under
Cucumber leaves out nothing under SpecBinder, and a `@smoke` filter picks every row of the Outline.

When a spec to migrate has a tag on an Examples table that differs from its other tables' tags, the user chooses,
before anything changes ([SKILL.md](../SKILL.md), step 3):

- **Split the Outline**: each Examples table with tags of its own gets its own copy of the Outline (same title,
  steps and description), with those tags on the copy instead of on the Examples table. The spec gets longer;
  nothing else changes.
- **Let the tags apply to every row** of the Outline. The comparison then expects the different count: say in the
  report which scenarios now run, or no longer run, under which filter.
- **Leave that spec out** of this migration.

One answer covers every spec in the migration. Earlier migrations show their answer only when they split an
Outline; otherwise ask.

## Marker and test class

Follow "Finding the project's existing wiring pattern" in
[java-wiring.md](../../automate-spec/references/java-wiring.md): use a marker that already covers the spec's
folder, else the layout earlier migrations used, else this one, made for a folder where `.specb` and `.feature`
specs sit side by side:

- **One marker per folder**, named after the folder (`features/bookings/` → `BookingsFeature`), in the folder's
  package, with `@Gherkin2JUnit("./*.specb")`. A bare `@Gherkin2JUnit` would also cover the `.feature` specs still
  on Cucumber in that folder, and generate classes for them that nothing uses, which a spec not being migrated
  could break.
- **One test class per spec**, `public class <Name>Test extends <Name>Scenarios` (public: SpecBinder's execution
  reporter subclasses it at run time), in the same package, `<Name>` being the
  generated class's name without `Scenarios`. SpecBinder makes it from the file name, turning hyphens into
  capitals but keeping underscores: `overdue-fines.specb` gives `OverdueFinesScenarios`, `price_a_stay.specb` gives
  `Price_a_stayScenarios` and so `Price_a_stayTest`.

### File names that give class names with underscores

When a spec to migrate has a file name with underscores, the user chooses, before anything changes
([SKILL.md](../SKILL.md), step 3), recommending the first:

- **Rename it to PascalCase** in the same rename that changes its extension: `price_a_stay.feature` →
  `PriceAStay.specb`, giving `PriceAStayTest`. The file is being renamed anyway, so this costs nothing more in
  links or history.
- **Keep the name** and change only the extension, with classes like `Price_a_stayTest`; `restructure-spec-folders`
  can rename them later.

One answer covers every spec in the migration. Later migrations follow what earlier ones did: migrated specs whose
names differ from their `.feature` names beyond the extension, or migrated specs still in snake_case. When the
project doesn't show it, ask. Specs whose names give clean class names already raise no question.

For a spec left in `src/test/resources/features/cart/cart.specb`, that is `src/test/java/features/cart/CartFeature.java`
and `CartTest.java`, in package `features.cart`, beside the generated `CartScenarios`.

Use abstract mode, the default. The marker:
- extends the migration's base class ([hooks-and-state.md](hooks-and-state.md#the-base-class));
- implements the step interfaces whose steps its specs use.

Every test class under a marker inherits all the accessors of all the interfaces the marker implements, so the
state behind them goes on the marker (or on the base class, when specs under other markers use it too), never on
one test class. The test class holds only what its own spec alone needs: undefined steps (below), and the state of
steps implemented on it.

## Step interfaces

**One interface per Cucumber step definition class**, in the same package, unless that package is named after
Cucumber (its last part is `cucumber`): it would outlive Cucumber with a misleading name, so put the interfaces in
a `steps` package beside it instead (`com.example.bank.cucumber` → `com.example.bank.steps`). Name it after the
class with `Steps` as the ending: `CartStepDefs` and `CartStepDefinitions` → `CartSteps`. When that is the Cucumber
class's own name, or another class's, use `CartStepMethods`, and rename it to `CartSteps` once the Cucumber class
is deleted and the name is free. An earlier migration may have made it already: add to it.

**Work from the generated class.** After the spec's text is edited and its marker exists, compile the test
sources: the generated `<Name>Scenarios` declares every step method this spec needs, with its exact name and
parameter types (see "Never hand-guess a signature" in
[java-wiring.md](../../automate-spec/references/java-wiring.md)). For each one:

1. Find the Cucumber step method it matched in the run before.
2. Add a `default` method to that class's interface, with the generated name. Give each parameter the type the
   Cucumber method had where SpecBinder converts to it (numbers, `BigDecimal`, enums, a class with a static method
   that builds it from one value; see "Conversions" below), else `String`. If the generated class then fails to
   compile with "incompatible types" for an enum (with Gradle, SpecBinder can't run an enum's factory method from
   the production code to find the constant), take a `String` and call the factory method in the step method
   instead.
3. Move the Cucumber method's body into it. Where the body used a field of the Cucumber class, declare an
   accessor on the interface (`Cart cart();`) and use that. Two interfaces that need the same object declare the
   same accessor, with the same name and type, so one implementation answers both. Private helpers the body
   calls move too, as `private` interface methods, or as `static` ones when they use no state. The generated
   scenario methods declare no checked exceptions, so a step method can't either: where the old body throws one
   (`MockMvc.perform` throws `Exception`, for instance), catch it and rethrow it unchanged, so a failure still shows
   the same exception, through a small helper in the base class's package:

   ```java
   public final class Unchecked {
       @SuppressWarnings("unchecked")
       public static <T extends Throwable> RuntimeException rethrow(Throwable e) throws T { throw (T) e; }
   }
   // in the step method:  try { … } catch (Exception e) { throw Unchecked.rethrow(e); }
   ```
4. If no spec still on Cucumber uses the Cucumber method, delete it. Otherwise make the Cucumber class implement
   the interface, answering its accessors from its fields, and replace the Cucumber method's body with one call
   to the interface method, converting its arguments as "Conversions" says. Keep its annotation: Cucumber finds it
   by that alone. If it has the interface method's name and parameter types that are the same after erasure (two
   `List`s, say), it would override the default method or clash with it: rename the Cucumber method.
5. A step an earlier migration already moved is on its interface already: nothing to do but implement the
   interface on this marker.

**One Cucumber method, several wordings.** Each wording the specs use is a step method of its own. Put the code in
a helper method that isn't a step method, and make every wording's method call it. While a Cucumber method still
covers those wordings, the helper is a `default` method on the interface and the Cucumber method calls it; once none
does, make it `private`. When the pattern picked out
which wording was used, as a regular expression's `(clicks|taps)` captured as a parameter, each wording's method
passes its own text:

```java
default void theCustomerClicksTheCheckoutButton() { pressCheckout("clicks"); }
default void theCustomerTapsTheCheckoutButton()   { pressCheckout("taps"); }
private void pressCheckout(String how) { … }
```

**Never call one step method from another**, here or anywhere a Cucumber step called another one (a "signs in
three times" step calling the "signs in" step, say). SpecBinder's execution reporter records every call to a step
method as a step, so the nested call shows up in the report as an extra step, and a step hook runs for it again.
Move the shared code into a helper both call.

**Undefined and pending steps.** A step no Cucumber method matched (`undefined` in the run before) made its
scenario fail under Cucumber. Implement it on the test class with `throw new UnsupportedOperationException("Step is not
yet implemented")`, so the scenario still fails, and list it in the report. A Cucumber method that throws
`PendingException` (`pending` in the run before) also fails its scenario in Cucumber 7, on the JUnit 4 runner and
the JUnit Platform alike: in its interface method, throw `new UnsupportedOperationException("Pending: " + …)`
with the exception's message, so it still fails at that step. Only if the run before shows such a scenario as
skipped (an older Cucumber, not strict) throw `Assumptions.abort(…)` instead, so it is still skipped. List them in
the report.

Never put a Cucumber annotation on an interface or on any class a SpecBinder marker extends: Cucumber refuses to
run if a class in its glue path extends a class with step or hook annotations.

## Conversions

Cucumber turns a spec's text into Java objects in several ways. Use SpecBinder's own conversion where it already
works without changing a production class; everything else takes a `String` and calls the old conversion code,
moved onto the step interface that uses it, as a `static` method, or as a `private` method when it reads the
scenario's state (a "tomorrow" that depends on the scenario's date, say); several interfaces sharing it, or a conversion with state of its own (a configured `ObjectMapper`), move it to
a class of plain conversions beside them. Never add code to a production class for this.

| Cucumber | In SpecBinder |
|---|---|
| Built-in types (`{int}`, `{double}`, `{bigdecimal}`, `{word}`, `{string}`, …) | The Cucumber method's parameter type. SpecBinder converts the quoted value to it. |
| `@ParameterType` | If its type is an enum whose constants are spelled as the specs write the values, or a class that already has a non-private `static` method taking one value and returning the class, and that method gives what the `@ParameterType` method gave for every value the specs use (`LocalDate.parse` doesn't read "tomorrow"), that type: SpecBinder converts to it. Otherwise `String`, and the step method calls the old `@ParameterType` method's code. |
| The anonymous parameter `{}`, and `@DefaultParameterTransformer` (often Jackson), which converts it | The Cucumber method's parameter type, when SpecBinder converts to it (a number, an enum whose constants match, a class with a static method building it from one value). Otherwise `String`, and the step method calls the old transformer's code. |
| A data table read with `@DataTableType`, `asList(Product.class)`, `asMaps()` and the like | The `XParam` record the generated class declares, copied into the interface so the step can be shared. If an interface the marker already implements has a record of that name (an earlier step whose text also ends with "parcels:", say), the generator uses it and declares none: reuse it when its columns fit, else name the new one differently. Never put two records of the same name on interfaces one marker implements. Its name comes from the step's last word: when that says nothing (`the results should be:` → `BeParam`), rename it, and the step method's parameter, to say what a row is (`ResultRow`); the generator uses the type the step method takes (see "Data table" in [java-wiring.md](../../automate-spec/references/java-wiring.md)), with the column types the old code used. The step method builds what the old code built from the record's components. A column the old code parsed in its own way (a date format, trimming, a default for empty cells) stays `String`, and the old parsing is called on it. |
| A doc string, however the Cucumber method took it (a `String`, a `DocString`, or through a `@DocStringType`) | The doc string arrives as a `String`, exactly as Cucumber passed it: the step method calls the old parsing code on it. SpecBinder doesn't pass the content type (`"""json`) to the step: if the old code read it (called `getContentType()`, or chose between `@DocStringType` methods by it), stop and name the step. |
| An empty cell in a Scenario Outline's Examples table | SpecBinder passes `null` where Cucumber passed `""`. Where a column has empty cells and its step method takes a `String`, turn `null` back into `""` at the start of the method, so the code behaves as before. |

**While the Cucumber method stays, both sides call the same typed method.** When the step method converts
(a `String` it parses, an `XParam` list it turns into objects), split it: the step method only converts, then
calls a `default` method on the same interface that takes the converted values (`LocalDate`, `List<Book>`) and
holds the code. Give it a name of its own (`addRoomsToTheHotel`): its parameters can erase to the step method's
(both a `List`), so the two can't share a name. The Cucumber method, which gets those values already converted by its `@ParameterType` or
`@DataTableType`, calls that typed method directly. A Cucumber method that takes a raw `DataTable` (or
`List<Map<String, String>>`) and reads it itself builds the `XParam` records from `asMaps()`, one per row, and calls
the step method with them. Don't turn converted values back into text to fit the step
method. Leave the `@ParameterType`, `@DataTableType` and `@DocStringType` methods in place while a Cucumber method
still uses them; delete each one once none does. When the last Cucumber caller of such a typed method goes, fold
it back into its step method if nothing else calls it.
