# SpecBinder skills for coding agents

A plugin for Claude Code and Codex that gives your coding agent skills for working with
[SpecBinder](https://specbinder.dev) Gherkin spec files (`.specb` / `.feature`): reviewing them, splitting those that
have grown too big, turning them into running tests, separating out the specs of a file that holds several, and
moving a Cucumber-JVM project's specs over to SpecBinder. Its review checks a spec against your
project's guidelines, which you can start from the starter guidelines it offers. The findings appear in the spec editor of
IntelliJ IDEA, where you can apply or dismiss them, or go through them with the agent in the same session.
[All skills](#skills) are listed below.

https://github.com/user-attachments/assets/0d52355f-a508-4166-817b-c7bbf325c2d1

## Requirements

- Claude Code or Codex.
- IntelliJ IDEA 2025.2 or later, with the [SpecBinder plugin](https://plugins.jetbrains.com/plugin/30540-specbinder-beta-)
  2026.20.0 or later installed; 2026.23.0 or later for `split-spec` to publish its findings. With 2026.23.0, the
  other skills that can publish their change as findings add them beside your review; with an older plugin, they
  ask first, since publishing would replace it.
- The IDE's MCP server enabled, with your agent connected to it. See the next section.
- For the skills that wire and run tests (`automate-spec`, `restructure-spec-folders`, `migrate-from-cucumber`), for
  `extract-composite-step`, for moving test code in `separate-out-specs`, and for `--verify` in `move-under-new-spec`
  and `move-under-new-rule`: a Java project built with Maven or Gradle.

## Setup

1. In IntelliJ IDEA, open **Settings › Tools › MCP Server** and enable the server. Click **Auto-Configure** for
   your agent if it is listed; otherwise add the server's address from that page to your agent's MCP
   configuration. Restart the agent so it picks up the connection.
2. Install the plugin, then restart the agent. Its MCP server list should now show the IDE's server with the
   `specbinder_*` tools on it.

   Claude Code:
   ```
   /plugin marketplace add dmytro-stasyuk/spec-binder-skills
   /plugin install specbinder@specbinder
   ```
   Codex:
   ```
   codex plugin marketplace add dmytro-stasyuk/spec-binder-skills
   codex plugin add specbinder@specbinder
   ```

## Usage

To see a review before writing your own specs, open the [`demo`](demo/) project in IntelliJ IDEA and review its
cart spec: it is written to draw all six kinds of finding.

Ask for a review in your agent's session. In Claude Code:

```
/specbinder:review-spec src/test/java/com/example/cart/Checkout.specb
```

In Codex, call the skill by its plain name, `review-spec`, or just ask ("review Checkout.specb").

![A spec in IntelliJ IDEA with review findings marked on its text, a count per kind, and each finding as a card with its proposed fix](docs/images/review-overview.png)

The agent reads the spec as the editor has it, reviews it and publishes its findings. Each finding is one of six
kinds, from most to least serious: **issue**, **split**, **gap**, **polish**, **question** and **praise**. It is
marked on the text it is about in that kind's look, and the agent lists the findings by number in the chat. Each kind has its own colour under **Settings › Editor › Color Scheme › General ›
Errors and Warnings** ("SpecBinder review: …") and its own count in the editor's top-right problems widget, and
its own group in the Problems tool window. Each also gets a card in the spec's **AI Review** tab, beside the spec
in split view, linked to its text. The tab is on unless you turn it off under **Settings › SpecBinder › Split
view**. From there you can:

- ask the agent to explain or fix a finding ("fix #2 and #3"), in the chat;
- apply the proposed fix, or dismiss a finding, from its card or Alt+Enter on its text. A fix is either a new
  wording for the quoted text or a rewrite of whole lines, shown as a diff on the card;
- edit the text yourself. The finding goes away once the text it quotes changes.

![A split finding's card, linked to the two lines it is about, with a fix that moves the unrelated outcome into a Rule of its own](docs/images/review-split.png)

![Applying a gap's fix adds the missing Scenario to the spec in one click, and the gap disappears from the counts](docs/images/review-applied.png)

The **Review This Spec** button on the spec's toolbar asks for a review in one click: it sends the review command
to the spec's open Claude Code session, or starts one for the spec when none is open. With another agent, ask for
the review in its session. When the review is ready, **Show** on the IDE's notification opens the AI Review tab at
the first finding. The button's arrow, and a toggle per kind on the AI Review tab's toolbar, list the six kinds
with a tick each. Untick a kind to leave it out of the spec's next review and set its current findings aside; tick
it again to bring them back. **Check All** and **Check None** pick quickly, and a spec you haven't chosen for
has every kind ticked. Naming kinds in the request itself ("review Cart.specb for issues and gaps only")
overrides the ticks for that review.

With SpecBinder IntelliJ plugin 2026.21.0 or later, lines selected in the editor narrow the review to the Examples
and Rules they are on (`--only-lines=12-30`), and **Review with AI**, in the SpecBinder submenu of the Project
view's and the spec editor's context menus, reviews a spec, the spec files selected, or every spec file in a
folder. A folder or several files are reviewed for every kind, in the order the Project view lists them, each spec
by a subagent of its own where the agent has them. The findings of kinds a spec has unticked are set aside on its
AI Review tab, and the agent sums up each spec's findings at the end.

![The Review Checks menu, listing the six kinds of finding, each with a tick](docs/images/review-kinds.png)

### More from a review

- When the **gap** kind is ticked, the review also works through each Rule for missing edge cases: boundaries,
  empty or missing input, errors, permissions, state and ordering, concurrency and time. Each gap comes with
  the missing Scenarios written out as its fix, ready to apply. It needs an `edge-cases` category in the project
  guidelines (see below), where you can add your own domain's edge cases.

  ![A gap finding with the missing Scenario written out, a question pointing at another spec, and an issue with a title its steps contradict](docs/images/review-gap-question-issue.png)

- A `# todo - …` (or `# fixme …`) comment you leave in a spec gets a finding whose fix does what it asks: writes
  the missing Scenarios or Rule, or splits, rewords or moves what it names, and removes the comment. A todo that
  needs your decision, or could mean more than one thing, becomes a **question** whose fix takes the most likely
  reading. Select a todo's line and review the selection to have just that todo done. It needs a `todos` category
  in the project guidelines.
- When you push back on a finding ("HTTP endpoints are fine in our specs"), the agent offers to add that as a
  guideline to your project's guidelines, so later reviews follow it.
- The starter guidelines include SpecBinder's layout and wording conventions, under the `format` category. They
  are **polish**: leave the category out, or comment out the checks you don't want, if your project follows
  conventions of its own.

## Skills

Run a skill as `/specbinder:<name>` in Claude Code or by its plain name in Codex, or just describe what you want
("review Cart.specb") and the agent picks the skill. Skills that work on one spec take its path, or else use the
file and cursor position from the IDE.

**Turn specs into tests (Java)**

| Skill | What it does |
|---|---|
| `automate-spec` | Wires a spec to a JUnit 5 test and writes step methods that exercise the production code the way the project's existing specs and tests do, reusing its existing steps. Runs the tests and reports. A step the code can't support yet fails with a message saying what's missing. On request it also builds the feature test-first, and adds the cases the spec doesn't cover to it ([options](#automating-a-spec)). |
| `migrate-from-cucumber` | Moves a Cucumber-JVM project's specs to SpecBinder: the `.feature` files or folders you give, a few at a time, or a whole module or project once you confirm it. The specs not moved keep running under Cucumber in the same build. It runs every scenario before and after and checks each one ends as it did ([more](#migrating-from-cucumber)). |

**Restructure specs**

| Skill | What it does |
|---|---|
| `restructure-spec-folders` | Restructures the spec folders so they reveal what the system does: by default by business capability and use case, never by technical layer or test type; or by a principle you give; or just tidies them. Moves each spec with its test class and the test code it shares, shows the plan first and rebuilds afterwards. |
| `split-spec` | Proposes how to split a spec that has grown too big or covers more than one thing, or a Rule or Example of it that you pick with `--only-lines`. It tries the story-splitting patterns, such as splitting by workflow step, by operation, by business rule or by kind of data, and publishes the best splits, up to three, to the AI Review tab beside your other findings: apply one, which closes the others, or dismiss them. For work not built yet, it also says which slice to build first and which could wait ([options](#splitting-a-spec)). |
| `move-under-new-spec` | Moves the Rules and Examples you pick, by the lines you give with `--only-lines` or by title, under a new top-level Feature of their own in the same file, with a title and user story written for them. It narrows the original's title and story where they no longer fit what's left, trims each `Background:` to the steps its own Examples rely on, listing every step it removes, and links the two with `Out of scope` lines. With `--verify` it runs the spec's tests before and after and puts back any step an Example turns out to need; with `--as-review-finding` it publishes the change to the AI Review tab for you to apply instead; with `--own-file` it goes on to move the new Feature into a file of its own. |
| `move-under-new-rule` | Moves the Examples you pick, by the lines you give with `--only-lines` or by title, under a new Rule of their own in the same spec, titled with the criterion they show and placed after the Rule it is closest to. It narrows the Rule they leave where it no longer fits what's left, and trims each Rule's `Background:` to the steps its own Examples rely on, listing every step it removes. With `--verify` it runs the spec's tests before and after and puts back any step an Example turns out to need; with `--as-review-finding` it publishes the change to the AI Review tab for you to apply instead. |
| `extract-composite-step` | Makes imperative steps declarative. The steps you pick with `--only-lines`, or those it finds in the Examples, Rules, specs or folders you give, go under a new step stating the business fact they set up, carry out or check, as a SpecBinder composite step. The steps stay as they are, as its `*` sub-steps, so the test still calls the same step methods with the same values: only the values the new step states reach them from it. It does the same wherever those steps appear in the spec. It needs composite steps turned on for the spec, and says how ([options](#extracting-a-composite-step)). |
| `separate-out-specs` | Moves the top-level Features of a spec file that holds several into spec files of their own, rewriting the links between them: every one but the first, or the ones you name or select with `--only-lines`, the first included, as long as one stays. Given several files or a folder, it does so for every file among them that holds more than one. In a Java project it also creates the new test classes, sorts the step methods between them and rebuilds. In IntelliJ IDEA, **Separate Out Specs into Their Own Files**, in the SpecBinder submenu of the Project view's and the spec editor's context menus, runs it on the files and folders selected, or on the specs selected in the editor. |

### Automating a spec

`automate-spec` takes these options, or the same said in plain words:

- `--implement` also builds the feature, test-first. One Example at a time, the agent writes its steps, sees them
  fail, writes just enough code to make them pass and tidies up. It builds nothing no Example asks for, and where
  the system already behaves differently from the spec, the spec wins. Its values:
  - `implement-using-subagent`: a subagent writes the code. It can't change the tests, and the agent checks what
    it changes and runs the tests itself;
  - `refactor-using-subagent`: once the feature is built, another subagent refactors the code, and the agent
    checks it the same way.
- `--add-uncovered-cases` adds the cases the spec doesn't cover, met in the code, to the spec as Examples or Rules
  with a title and a description of what each involves and what the system does now, for you to write or delete.
  Only Examples that don't pass yet lead to them, so a spec that passes already gets none. Its values:
  - `complete-with-steps`: full Examples instead, whose `Then` states what the system does now. Where
    that is a crash or plainly unintended, the `Then` proposes a better outcome, and with `--implement` the agent
    builds it once the Example is in the spec, so that it passes too;
  - `as-gap-review-findings`: gap findings in the spec's AI Review tab instead, to apply or dismiss.
- `--only-lines=12-30` works only on the Examples and Rules those lines are on, such as the lines selected in the
  editor.

Values are separated by commas: `--implement=implement-using-subagent,refactor-using-subagent`. With SpecBinder
IntelliJ plugin 2026.21.0 or later, the **Automate This Spec** button on the spec's toolbar automates the spec, or the
part of it selected in the editor, in the spec's Claude Code session, and its menu sets these options.

### Migrating from Cucumber

`migrate-from-cucumber` moves a Java project's Cucumber-JVM specs to SpecBinder (Java 17, JUnit 5, Maven or Gradle,
SpecBinder 2026.54.0 or later, which the migration adds or raises the project to):

```
/specbinder:migrate-from-cucumber src/test/resources/features/cart
```

- **What it moves.** The `.feature` files and folders you give. Given a module or the whole project, it asks you to
  confirm moving everything first; if you don't, it suggests a first few specs to try, and why.
- **What a migrated spec becomes.** A `.specb` file in the same folder (or next to its test, if you ask), with a
  SpecBinder marker and test class. The step definitions it uses move into plain Java interfaces, named the
  SpecBinder way and without Cucumber annotations; the Cucumber methods stay as one-line calls to them while specs
  still on Cucumber use them, and go once none does. Hooks, PicoContainer or Spring state, tag filters (in the
  build, in CI files and in scripts), parallel settings and reports are carried over.
- **What changes in a spec.** Only what matching by step text needs: values Cucumber picked out without double
  quotes get them (`I have 5 cukes` → `I have "5" cukes`), and data tables without column names get them. Steps are
  never reworded.
- **How it checks itself.** It runs the module's tests before changing anything and again afterwards, and every
  scenario must end as it did, with none lost or run twice. It fixes what it caused, or stops and tells you how
  to undo the migration with git. It changes test code, build files, spec files and CI files only, never
  production code, and never commits.
- **What it asks you.** Choices only you can make, all before it changes anything: for example, what to do with a
  Spring spec whose Rule can't find the app from the spec's folder, or with a tag on a single Examples table. Once
  the last spec has moved, it asks before removing Cucumber from the build.

It stops before changing anything, and says why, for step definitions written as lambdas or in Kotlin, Guice or
TestNG, and Java below 17.

### Extracting a composite step

`extract-composite-step` takes these options, or the same said in plain words:

- `--only-lines=12-30` works on the lines given, such as those selected in the editor. Lines on steps alone put
  those steps under one new step. A line on a title, or the lines of a whole Example, leaves the agent to find the
  imperative steps there and group them, one new step per fact.
- `--step="the customer checks out"` gives the new step's wording.
- `--move-all-parameters-up` makes the new step state every value of the steps it replaces, labels such as field
  and button names included. By default it states only the values the Example depends on.
- `--only-selection` changes only what you pick. By default the same steps elsewhere in the spec go under the same
  new step too.
- `--verify` builds and runs the spec's tests before and after, and compares each Example's result.
- `--as-review-finding` publishes the change to the AI Review tab for you to apply instead. When the steps you pick
  look like more than one fact, a second finding offers them split, one new step per fact; applying either closes
  the other.

The new steps need composite steps turned on for the spec, which SpecBinder leaves off by default:
`@Gherkin2JUnitOptions(enableCompositeSteps = true)` on the spec's marker class. The skill doesn't turn them on.
Turning them on also makes every step already written with `*`, in the specs that marker covers, a sub-step of the
step above it. That step's own step code is then no longer called, so whatever it did, such as a check, stops
happening.

### Splitting a spec

`split-spec` takes these options, or the same said in plain words:

- `--only-lines=12-30` splits the smallest part the lines are in: an Example, a Rule or the spec. Without it, the
  whole spec is split.
- `--for-delivery` treats the part as work not built yet, whatever its tests say.

It splits a spec into several specs in the same file, each with a title and user story of its own; a Rule into
narrower Rules; or an Example into Examples that each show one thing. Asking for a split is taken to mean the part
is too big, so it doesn't check its size. Each split it proposes is a split finding whose card names the pattern,
such as "split by operations", with the whole split as its fix, shown as a diff. The first is the one it
recommends. A split only divides what the part says: every Example ends up in one of the new parts, unchanged.

What it proposes depends on whether the part is built yet:
- **Built and tested:** the new parts are ones a reader would look for by name, such as a stage of a workflow, an
  operation or a kind of data.
- **Not built yet** (no test class, steps without step methods, or steps that throw `Not yet drivable`): the new
  parts are slices to build one at a time. It also considers building one costly variation first and the rest
  after it, and leaving speed, load or security for later. Each finding says which slice to start with and which
  could wait. When too little is known to split the part, it lists the questions to answer first.

When the part is already one thin slice, you get a praise finding saying why. When no split comes out even, with
each new part worth having on its own, you get a question finding naming what stands in the way. Findings of a
kind you have unticked are set aside, as they are for a review. Running it again on the same part replaces its
earlier proposals there, and a pattern you dismissed isn't proposed again for that part until its title changes.

Ask the agent to "split it and apply the best one", or run it without the IDE, and it lists the splits in the chat
and writes the one you pick into the file. After a spec is split, it offers to move the new specs into files of
their own with `separate-out-specs`.

## Project guidelines

A review checks a spec against your project's guidelines only: `.specbinder/review-guidelines.md`, and any
number of `.md` files in a `.specbinder/review-guidelines/` directory (subdirectories included). Nothing is
checked that isn't written there. A project without guidelines gets no review: the agent offers to set them up
first.

![Hovering a finding's category shows the guideline check that raised it](docs/images/review-guideline-link.png)

To start, ask the agent to set up review guidelines, or just ask for a review. It offers the starter guidelines
in [`skills/review-spec/starter-guidelines/`](skills/review-spec/starter-guidelines/), one file per category:
`user-perspective`, `implementation-detail`, `declarative-steps`, `structure`, `single-behaviour`, `title`,
`language`, `edge-cases`, `duplication`, `todos` and SpecBinder's `format` conventions. Take all of them, pick some, or write your own.
The ones you pick are copied into `.specbinder/review-guidelines/` and are yours from then on: edit them, delete
checks, add categories. Later changes to the starter guidelines don't reach your copies.

Files are read in path order, the single file first, and where two files disagree, the later one wins. The
guidelines are written in sections: a level-2 heading, a `Kind:` line, which every section needs, and bullets. A
bullet starting with `Flag:` is a check, naming what the review reports; other bullets are guidance for the
section's checks. A heading with a name in backticks, ``## `name` ``, makes its section a category, and its
findings show that name; any other section, including the part of a file before its first heading, has no category.
A single check can be reported as a different kind than its section's, as `- Flag (polish): ...`. The kind must be
one of the six above, since each is shown in its own way in the IDE. A review doesn't run while a section lacks
its `Kind:` line or a kind isn't one of the six: the agent names the file and line and offers to correct it. Each
finding has the kind of the check it comes from, and the agent reports nothing your guidelines don't check for:

```markdown
## `accessibility` — every user can complete the task

Kind: issue

- Flag: outcomes that are only shown by colour or only conveyed by sound.
- Flag (polish): images in a doc string without a description.

## Pricing

Kind: polish

- Flag: prices without a currency.
```

A review loads only the files that have checks of the kinds it reports, as ticked in the IDE.

## Acknowledgements

How a review words its findings, in plain words and a human voice, draws on Matt Wynne's
[`talking-to-humans`](https://github.com/mattwynne/skills/tree/main/skills/talking-to-humans) skill, and through it
on Giles Turnbull's essays [Use the words normal people would use](https://gilest.org/notes/normal-words.html) and
[Use the human voice, not the corporate voice](https://gilest.org/notes/human-voice.html).

`split-spec` builds on Richard Lawrence's story-splitting patterns and his flowchart, How to Split a User Story,
published by Humanizing Work in
[The Humanizing Work Guide to Splitting User Stories](https://www.humanizingwork.com/the-humanizing-work-guide-to-splitting-user-stories/).
The skill restates the patterns, and the way a split is judged, for specs in its own words.

## License

[GNU General Public License v3.0](LICENSE), the same as the SpecBinder library.
