# Composite steps

How SpecBinder's composite steps work, and how to put imperative steps under a new composite step without changing
what the test does. Shared by `extract-composite-step` and `review-spec`. Where SpecBinder versions differ, go by the
version of `dev.specbinder:annotation-processor` the project builds with.

## What a composite step is

With `@Gherkin2JUnitOptions(enableCompositeSteps = true)` on a spec's marker class, or on a class above it, a step
with any keyword but `*` that is directly followed by `*` steps is a **composite step**, and the `*` steps are its
**sub-steps**. The option is inherited and off by default; without it, `*` steps are ordinary
steps of their own. [java-wiring.md](../../automate-spec/references/java-wiring.md) says how a spec's marker class
is found and which options apply to it.

```gherkin
Given the cart holds "2" of "Notebook"
* search the catalogue for "<$p2>"
* add "<$p1>" of the first result to the cart
```

- Composite steps work in Scenarios, Scenario Outlines and Backgrounds. A sub-step can't have sub-steps of its own.
- The generated class gets a **composite method** for the parent step, which runs its sub-steps. It needs no
  implementation. A parent may state no values at all. SpecBinder names a data table's type after the last word of
  its step, and the tables of steps ending in the same word share one type holding all their columns, which does no
  harm: word the parent as it reads best.
- A use of the parent's wording without sub-steps is an ordinary step. Its step method is an overload of the
  composite method, and neither calls the other.
- Each sub-step gets the step method it would get written as a step of its own. The keyword is dropped from the
  method's name, and a reference stands where the value was, so `* search the catalogue for "<$p2>"` calls the same
  `searchTheCatalogueFor$p1` as `When search the catalogue for "Notebook"`. A value reaches the sub-step in the type
  its step method takes, typed across the step's uses in the spec file: `"2"` as an `Integer`, or as a `String`
  where another use of that step has text, such as a name. SpecBinder 2026.52.0 and earlier type it from the
  parent's own text instead, so a parent's `"3"` doesn't compile against a step method that takes a `String`. A
  number placed inside a longer text or a doc string goes in as Java prints it, so one written another way changes
  there: `1.50e3` becomes `1500.0` and `+5` becomes `5`, and in SpecBinder 2026.52.0 and earlier `10.50` becomes
  `10.5` too. `extract-composite-step` checks for both and puts such a parent back.
- A parent step takes at most five values, its data table or doc string counting as one. A reference that matches
  nothing fails the build, listing the references there are.

A sub-step refers to its parent step's values like this:

| In a sub-step | Stands for |
|---|---|
| `"<$p1>"` … `"<$p5>"` | the parent step's first to fifth value, numbered in the order its text has them: its quoted values and, in SpecBinder 2026.53.0 and later, its Examples placeholders written without quotes, such as `<qty>` |
| `"ORD-<$p1>"`, `"<$p1>/<$p2>"` | a value made of one or more of the parent's values and other text |
| `"<$name>"`, `"<$name[1]>"` | the `name` cell of the parent's data table: of its only data row, or of the data row at index 1, the second, counting from 0 below the header row. In a vertical table: the value next to `name`, in its only value column or in the value column at index 1, counting from 0 after the name column. SpecBinder 2026.52.0 and earlier count both from 1, so the second is `"<$name[2]>"` there |
| `"<$dataTable>"` at the end of the text | the parent's whole data table, taken as the sub-step's own |
| `"<$docString>"` at the end of the text | the parent's doc string, taken as the sub-step's own |

In a step's text a reference is written in double quotes. In SpecBinder 2026.53.0 and later it can stand outside them
too, even touching other text, as in `<$p1>kg`; in 2026.52.0 and earlier, one outside them is plain text. In a
sub-step's own data table, a reference fills a cell or part of one, without quotes (`| qty | <$p2> |`,
`| ORD-<$p1> |`), but never a header cell or a vertical table's name cell. In a sub-step's own doc string, a
reference is written without quotes too, anywhere in its text: `{"low": "<$p1>"}`, where the quotes are the JSON's.

## Which steps go under one parent

A step is **imperative** when it says how the system is driven or inspected rather than what is true in business
terms, through whatever interface: a screen (clicking, typing into a field, opening a page, what a page shows), an
HTTP request or response, a command line, a database row, a queue message, a file, a protocol message such as a CAN
frame or a FIX message, a device such as a barcode scanner, or a simulator, test harness or clock the test drives.
A step that drives a simulator, harness or clock, such as `advance the simulation by "30" s`, is imperative even
alone, and goes under a parent such as `When "30" seconds pass`; one that states the date or time as a fact, such
as `Given today is "2026-11-23"`, isn't. A check in the project's review guidelines that flags such steps refines
this: follow its checks and guidance where it says more. In the starter guidelines these are
`declarative-steps`, for a procedure walked through step by step, and `implementation-detail`, for UI mechanics or
a technical mechanism in a step.

A step is imperative too when it is one of several moves that together make up one action, even when its words are
business words: `confirm the delivery address` and `pay with the saved card` are moves of a checkout. Such a move is
usually written as an instruction to whoever runs the Example, verb first or with "I": `open the cart`, `I confirm
the order`. The fact is the action the moves make up (`the customer checks out`), not each move. A business-worded
`When` that stands alone, such as the only `When` of an Example, states a fact, even when it is written as an
instruction, such as `When lend these books:`. A `Given` written as an instruction
is always a move, even alone: `Given add the products to the cart:` is how the fact `the cart holds:` is set up, so
it goes under that parent, with any check after it that only confirms it worked. An outcome stated in business terms
stays, even when it is seen through a channel: `Then the confirmation email should read:` is about what the guest
gets. A check on a part of the system, such as `the SMS gateway should have sent:` or a queue, is imperative.

Put imperative steps under one parent step per business fact:

- **One fact.** A group is a run of steps next to each other that together set up one fact, carry out one action, or
  check one outcome: "Alice is signed in", "the customer checks out", "the order is placed". A run that does two
  becomes two groups. One form filled in, one request sent or one record set up is never split, and the steps that
  bring one thing into the state the Examples rely on, such as listing a stock and opening its trading, are one
  fact, unless an Example of the spec has the one without the other. Several checks of one outcome are one; records
  that could each be there or not on their own, such as two orders, are a fact each, each parent stating what tells
  its record apart, unless the Example is about how many there are: then one parent states them all
  (`Given the member has "Emma", "Ulysses" and "Middlemarch" on loan`). Steps are of one fact, action or outcome
  when one phrase of the Example's title, its Rule, or the spec's title or description names them all, such as
  "rests on the book" for no trade made and the order on the book; what the spec names apart is one each, such as
  "matches … and reports each trade", or the door closing in "texted a code when the locker door closes". When the
  spec names neither, checks of one record, such as a count of rows and the row, are one outcome. A step that only
  sets up what the records live in, such as the map a simulator loads, goes with the first fact that needs it. A
  single imperative step can be a group of its own.
- **One role.** A group never crosses from `Given` to `When`, or from `When` to `Then`. A check that only confirms an
  action worked, such as `And I should see "Welcome, Alice"` after signing in, stays in that action's group: it is
  part of how the action is done. Imperative checks in the `Then` part become `Then` composite steps of their own,
  one per outcome.
- **What stays.** Steps that already state a business fact stay as they are, and so do composite steps and their
  sub-steps. A group stops at them.

## Nesting steps without changing the test

Putting steps under a new composite step is a pure refactoring: each sub-step, its references filled in from the
parent, reads as the step it was, so the test still calls the same step methods, in the same order, with the same
values. No step method is added, renamed or changed. [Checking the sub-steps](#checking-the-sub-steps) says how to
make sure of it.

### The sub-steps

- Each step the parent replaces becomes a sub-step: `* ` and then its text as written, without its keyword. Nothing
  else about it changes: not its wording, nor its place among the others, its own data table or doc string, or the
  comments between the steps.
- A value of it that the parent now states becomes a reference to the parent's value. When the parent states part of
  a value, the rest stays around the reference: `"ORD-<$p1>"`. Where its Example needs an Examples placeholder
  written without quotes (`<position>`) shown, the parent states it the same way, without quotes:
  `Given a "box" appears in lane "1" at <position> m`. In SpecBinder 2026.53.0 and later it is a value there, the
  parent's third, and the sub-step refers to it without quotes too, as it was written: `* the box is at <$p3> m`.
  In 2026.52.0 and earlier it is part of the parent's wording, not one of its values: no reference reaches it, and
  it stays as it is in the sub-step, which gets it as before.
- A cell of its data table that the parent now states becomes a reference.
- When its whole data table or doc string moves up to the parent, `"<$dataTable>"` or `"<$docString>"` goes at the
  end of its text, after a space: `* add the products to the cart: "<$dataTable>"`.
- Sub-steps take the parent step's indentation. Their own data tables and doc strings keep theirs, relative to the
  sub-step.

### The parent step

- **Where.** In place of the first step it replaces, at its indentation. Its data table or doc string, if it has
  one, goes right under it, indented as the spec indents a step's data table or doc string, and then its sub-steps:
  below them, it would be the last sub-step's.
- **Keyword.** The one the first step it replaces is written with: `Given`, `When`, `Then`, `And` or `But`. When that
  step is written with `*`, use the keyword of its role, or `And` after a step of the same role.
- **Wording.** One business fact, in the spec's own words: those of its title and story, its Rule and Example
  titles, and its other steps. When they disagree, or one word names two things, use the one that tells them apart;
  when they have no word for the fact, use the domain's plain word, without echoing a label, and say so in the
  report. When it isn't clear what a step does, read its step method. For a `Given`, what is true
  (`"alice@example.com" is signed in`), for a form filled in but not yet sent what it asks for
  (`Given the guest wants a room:`), and a target or limit as one (`with a target speed of "100" km/h`), not as the
  state it aims for; for a `When`, what happens (`the customer checks out`), and the attempt when the action
  succeeds in some of the places that share it and is refused in others (`the guest asks to book the room`);
  for a `Then`, the outcome (`the order is placed`, or `the order should be placed` where the spec's checks say
  "should"). No screens, buttons, fields, endpoints, commands or database tables. A parent with a data table or doc
  string leads into it, ending with a colon, as part of the fact it states: `Given the cart holds:` over the
  products and their quantities, `Given the order has the gift note:` over the note. A table that moves up whole
  keeps its header row, since the sub-step takes it as its own. When this spec or another spec file in its folder
  has a step in the same role that states the same fact, worded as this bullet asks of a parent, and every value it
  states would reach a sub-step, reuse its wording word for word: where it is used without sub-steps, it keeps its
  own step method. A step written as an instruction, such as `When lend these books:`, isn't worded so, even where it
  stands alone.
- **Values.** By default, the parent states the values the Example depends on, and no others; in a `Background:`,
  the values any Example it runs before depends on:
  - Those another step of the Example or of a Background before it refers to, such as the member a returned book
    is held for; those its title, its Rule or the spec's title or story relies on; those its outcome follows from,
    such as how long the car drives on before its speed is checked; and a check's expected values that the parent
    can't state its outcome without, as `Then the fine should be "0.00"` can't. A value the parent's words already
    say stays in its sub-step: a count of `"0"` under `Then no trade is made`, of `"1"` under `the trade`, or of
    `"2"` under a data table of two rows. A value that every Example of the spec shares, such as the one stock all
    its orders are for, is stated once, where its `Background:` sets it up, even where another step refers to it.
    Elsewhere a parent names it by what it is there, such as `the book on loan`.
  - Those that carry what this Example shows that the others under its Rule don't, or the others in the spec when
    its Rule has no other Example or the spec has no Rules: the password in an Example about a wrong password, but
    not the email address it signs in with. An Examples placeholder always counts, even inside a label: one in
    quotes, and in SpecBinder 2026.53.0 and later one without them too.
  - Labels stay in the sub-steps: the names of fields, buttons, links, pages, menus (not the option chosen from
    one), endpoints, columns, topics, queues and files, the maps a simulator loads and the ids of its models (but
    not a kind of thing the spec talks about, such as a truck), frame and message ids, protocol codes such as a FIX
    tag or side, and the texts a screen, a message or a check's doc string shows, such as `Loan limit reached` or an
    order book's JSON, whose meaning the parent's wording says instead
    (`Then the buy order should rest on the book`). A value inside such a text moves up only as a check's expected
    value does: the member in `Hold for M-311` does (`Then the book should be held for "M-311"`, the rest of the
    text staying around its reference), but not the room type in `No Suite is free for every night`
    (`Then the booking should be refused`).
    Data the outcome doesn't depend on stays too, such as the password in an Example about something else.
  - Every value the parent states, quoted or in its data table, reaches at least one sub-step through a reference,
    and every sub-step that has it, in its text or in its own table: under `Given the cart holds:`, with Notebook in
    its first row, `* the first cart line should be for "<$product[0]>"` (`[1]` in SpecBinder 2026.52.0 and
    earlier). A sub-step whose text only happens to match a value, such as a page number `"2"` next to a quantity
    of 2, keeps its own. Never state a value that no
    sub-step receives: changing it would change nothing the test does. When the fact's subject has no matching value
    in the sub-steps, such as "Alice" where the sub-steps type `alice@example.com`, write it without quotes
    (`Given Alice is signed in`), so that it isn't a value, or state the value the sub-steps have.
  - Copy each value exactly as the sub-steps have it, so it keeps its type: `"2"` stays `"2"`, never `"2.0"`.
  - **The same steps in several places.** When the same steps (worded the same but for their values, in the same
    order and the same role) go under a parent in more than one of the places given, those places share one parent:
    worded the same, stating every value that any of their Examples depends on, each place with its own values. An
    Example about a gift note gets `Given the cart holds "1" of "Backpack"`, because another Example's total
    depends on the quantity and the product. A place where that wording isn't true of it, such as a failed sign-in
    among sign-ins, gets a parent of its own. A step's values here are its quoted values, Examples placeholders in
    quotes included, its Examples placeholders without quotes in SpecBinder 2026.53.0 and later, the rows of its
    data table below the header, and its doc string's content, but not its labels: `press "Lend"` and
    `press "Return"` are different steps, and so are two FIX messages whose tags or codes differ, such as a buy and a
    sell. Keywords don't count: `Given search the catalogue for "Notebook"` and
    `And search the catalogue for "<product>"` are the same step.
  - With **all parameters** (`extract-composite-step`'s `--move-all-parameters-up`), the parent states every quoted
    value of the steps it replaces, labels included, and takes over every data table and doc string they have.
- **Data tables, row by row.** When the Example depends on every row of a sub-step's table, or with all parameters,
  the whole table moves up, leaving `"<$dataTable>"` on the sub-step. When it depends on only some rows, those rows
  move up: as quoted values when there are few, or into the parent's own table, and the sub-step keeps its table,
  with those cells as references to the parent's. A doc string a step sends or sets up can't be split: it moves up
  whole, leaving `"<$docString>"`, when the Example depends on all of it, or with all parameters. When it depends
  on only some of its values, such as the price band in an instrument's JSON, those move up as quoted values, and
  the doc string stays on its sub-step with references in their place. Otherwise it stays as it is.
- **More than five values.** Put every value the parent states in one vertical data table on the parent, in place of
  quoted values, and word the parent to introduce it (`Given Alice has an account with:`). Name each value after
  what it is, often the label it was typed into, in one word or words run together (`emailField`), never `p1` to
  `p5`; the sub-steps refer to it as `"<$email>"`. Vertical tables need SpecBinder 2026.52.0 or later. With an
  older SpecBinder, write the table with a header row and one row of values: `"<$email>"` refers to its cells the
  same way. When the values are those of several records of one kind, such as the trades of one order, write the
  table with a header row and one row per record instead: `"<$buyer[1]>"` refers to the `buyer` cell of the second
  row (`"<$buyer[2]>"` in SpecBinder 2026.52.0 and earlier). By default, needing more than five values usually
  means the steps set up more than one fact: consider two groups first, unless they are the values of one form,
  request or record.
- **One table or doc string.** A step has at most one data table or one doc string. When more than one would move up,
  put the rows of those that hold one record each (one row of values, or one value column) together in the parent's
  vertical table under distinct names, each sub-step's table referring to them cell by cell. A doc string, or a
  table of several records, that can't join them stays on its sub-step, as it is.

Before and after, by default, in an Example whose later steps check the email sent to `alice@example.com`, so the
parent states the address but not the password:

```gherkin
Given I open the "sign-in" page
And I enter "alice@example.com" into "Email"
And I enter "secret" into "Password"
And I click "Sign in"
```

```gherkin
Given "alice@example.com" is signed in
* I open the "sign-in" page
* I enter "<$p1>" into "Email"
* I enter "secret" into "Password"
* I click "Sign in"
```

With all parameters, the parent states six values, so they go in a vertical table:

```gherkin
Given Alice is signed in with these details:
  ! page          | sign-in           |
  | email         | alice@example.com |
  | emailField    | Email             |
  | password      | secret            |
  | passwordField | Password          |
  | button        | Sign in           |
* I open the "<$page>" page
* I enter "<$email>" into "<$emailField>"
* I enter "<$password>" into "<$passwordField>"
* I click "<$button>"
```

### Checking the sub-steps

Before writing, fill each sub-step's references back in from its parent:

- Each reference takes the value it stands for: `"<$p1>"` the parent's first value, `<$p3>` without quotes its
  third as the parent writes it (`<position>`), `"<$email>"` its `email` cell, `"<$product[0]>"` the `product`
  cell of the row its index picks, counted as the table above says for the project's SpecBinder, and
  `"ORD-<$p1>"` becomes `"ORD-"` followed by that value. Number the parent's values in the order its text has
  them, not the order a sub-step takes them: under `Then "BUYER1" buys "100" from "SELLER2"`, a row of buyer,
  seller and quantity is `"<$p1>", "<$p3>", "<$p2>"`. The references in a sub-step's own data table are filled in
  the same way.
- A sub-step ending in `"<$dataTable>"` or `"<$docString>"` drops it and takes the parent's data table or doc string
  back under it.

Each sub-step must then read exactly as the step it was, without its keyword. Every step the parent replaces comes
back once, in its place, and nothing else in the Example changes. A sub-step that doesn't has a reference to the wrong
value, or a value copied wrong: `search the catalogue for "2"` where the step was
`search the catalogue for "Notebook"`, or a doc string that has lost a line. Correct it, and check again. Then check
that each reference stands for the value that was in its place, not one that only equals it: with `2` nights and `2`
adults, `fill in "Adults"` refers to `"<$adults>"`, never `"<$nights>"`; and that every value the parent states is
referred to.
