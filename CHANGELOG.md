# Changelog

All notable changes to the SpecBinder skills plugin for coding agents will be documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com),
and this project adheres to [Semantic Versioning](https://semver.org).

## Unreleased

### Added

- New `migrate-from-cucumber` skill moves a Java project's Cucumber-JVM specs to SpecBinder: the `.feature` files or
  folders you give, or a whole module or project once you confirm it, suggesting a first few specs to try if you
  don't. Each migrated spec becomes a `.specb` file with a SpecBinder marker and test class, and the step
  definitions it uses move into plain Java interfaces without Cucumber annotations, which the specs still on
  Cucumber keep calling, so both run side by side in the same build. Hooks, PicoContainer or Spring state, tag
  filters (in the build, CI files and scripts), parallel settings and reports are carried over. The only spec
  edits are quoting the values Cucumber picked out and naming the columns of data tables that have none. It runs
  the tests before and after and checks that every scenario ends as it did, fixing what it caused or stopping
  with how to undo it. It never changes production code or commits, asks before anything changes for the choices
  only you can make, and asks before removing Cucumber once the last spec has moved. It needs SpecBinder 2026.54.0
  or later, which it adds to the project or raises it to.
- New `todos` starter guidelines: a `# todo - …` or `# fixme …` comment you leave in a spec gets a review finding
  whose fix does what it asks and removes the comment. A todo asking for something missing is a gap whose fix
  writes the Examples or Rule, as many Examples as there are cases the spec doesn't show yet. One asking to split,
  reword or move something is a split or a polish that makes the change. One that needs your decision, could
  mean more than one thing, or asks to change another spec file is a question whose fix takes the most likely
  reading. What the fix writes is drawn from your specs, and any outcome they don't show is marked as a proposal
  to confirm. Selecting a todo's line and reviewing the selection gives that todo's finding. Add the category to
  your project's guidelines to use it.
- New `move-under-new-spec` skill moves the Rules and Examples you pick, by the lines you give with `--only-lines`
  or by title, under a new top-level Feature of their own in the same spec file, right after the one they came from.
  It writes a title and user story for them, narrows the original's title and story where they no longer fit what's
  left, and links the two with `Out of scope` lines. Examples picked without their Rule go under a Rule that states
  what they show. When what you pick would leave a Feature with nothing in it, it changes nothing and asks what you
  want instead, suggesting a new title and story for that Feature, a file of its own, or leaving part of it behind.
  Each `Background:` keeps only the steps its own Examples rely on, keeping any step in doubt, and every step
  removed is listed. With `--verify`, in a Java project, it runs the spec's tests before and after and puts back any
  step an Example turns out to need. With `--as-review-finding`, it publishes the change as a split finding in the
  AI Review tab for you to apply or dismiss, instead of writing it. With `--own-file`, it goes on to move the new
  Feature into a file of its own.
- New `move-under-new-rule` skill moves the Examples you pick, by the lines you give with `--only-lines` or by
  title, under a new Rule of their own in the same spec, titled with the criterion they show and placed after the
  Rule it is closest to. It narrows the Rule they leave where it no longer fits what's left, and trims each Rule's
  `Background:` to the steps its own Examples rely on, keeping any step in doubt and listing every step removed.
  When the Examples you pick are all of a Rule's Examples and show its criterion, it says they already have a Rule
  of their own and changes nothing. When the Examples you pick are in more than one Feature, it changes nothing and
  asks what you want instead, suggesting only one Feature's Examples, a new Rule in each, or a new Feature for them.
  `--verify` and `--as-review-finding` work as in `move-under-new-spec`.
- `review-spec` and `automate-spec` understand data tables written vertically, whose first row opens with `!` in
  place of the first `|`. In the starter `format` guidelines, a table line over 140 characters is fixed by turning
  the table around, from normal to vertical or back, when every line then fits. `automate-spec` wires a vertical
  table's step as it would the table written normally, and writes a table it adds to a spec vertically when only
  that layout fits. Vertical tables need SpecBinder 2026.52.0 or later.
- Each review finding now names the guideline check that flagged it, so in IntelliJ IDEA its card in the AI Review
  tab links to that check: hover to read it, click to open the guideline file on it and tune it. Needs
  SpecBinder IntelliJ plugin 2026.20.0 or later.
- The plugin can also be installed in Codex, from the same repository, with `codex plugin marketplace add` and
  `codex plugin add`. Its skills no longer assume Claude Code.
- New `automate-spec` skill for Java projects wires a spec to a JUnit 5 test and writes its steps against the
  production code.
- With `--implement`, `automate-spec` also builds the feature a spec describes, test-first: one Example at a time,
  it writes the Example's steps, sees them fail and writes just enough code to make them pass. Where the system
  already behaves differently from the spec, the spec wins. With `implement-using-subagent`, a separate agent
  writes the code, without changing the tests, and its changes are checked; with `refactor-using-subagent`,
  another one refactors the code once it is built, and its changes are thrown out if a test breaks.
- `automate-spec` lists the cases the spec doesn't cover that it meets in the code. With `--add-uncovered-cases`
  it adds them to the spec, as Examples or Rules with a title and a description of what each involves and what
  the system does now; as full Examples with `complete-with-steps`; or as gap findings in the spec's AI
  Review tab with `as-gap-review-findings`. Where the system crashes or does something plainly unintended, a full
  Example proposes a better outcome instead, and with `--implement` the agent builds it once the Example is in the
  spec, so that it passes too; the report marks it as a proposal for you to keep or change. Only Examples that
  don't pass yet lead to them: on a spec whose Examples all pass already, `automate-spec` says so and changes
  nothing, whatever the options.
- `automate-spec` can work on part of a spec: the Examples and Rules that the lines `--only-lines` gives are on,
  or those named in the request. With SpecBinder IntelliJ plugin 2026.21.0 or later, the Automate This Spec button on
  the spec's toolbar sends the lines selected in the editor, and its menu sets the options above.
- Once a spec's steps are wired, `automate-spec` removes the step methods that no spec calls any more, such as one
  for a step the spec has reworded or dropped, and lists them in its report. It keeps those whose step is still in
  a spec that isn't generated yet.
- `review-spec` can review part of a spec: the Examples and Rules that the lines `--only-lines` gives are on. With
  SpecBinder IntelliJ plugin 2026.21.0 or later, the Review This Spec button and Review with AI send the lines
  selected in the editor.
- `review-spec` can review several spec files or folders in one go: every spec file among them, in the order the
  IDE's Project view lists them, for every kind of finding, each spec by a subagent of its own where the agent has
  them, and then sums up each spec's findings. The findings of kinds a spec has unticked are set aside on its AI
  Review tab. Needs SpecBinder IntelliJ plugin 2026.21.0 or later, whose Review with AI, in the SpecBinder submenu
  of the Project view's and the spec editor's context menus, sends the files and folders selected.
- New `restructure-spec-folders` skill restructures the spec folders, with their test code, so they reveal what
  the system does: by business capability by default, or by a principle you give, or as a tidy-up of the current
  tree.
- When the gap kind is ticked, a review also looks for missing edge cases in each Rule and offers the missing
  Examples as fixes. Projects can add their own edge cases in their guidelines.
- New `separate-out-specs` skill moves the top-level Features of a spec file that holds several into spec files
  of their own, rewriting the links between them, and in a Java project creates their test classes and sorts the
  step methods between them, rebuilding until everything compiles.
- `separate-out-specs` can move the specs that the lines `--only-lines` gives are on, the first one included, as long
  as one stays in the file. When the first moves out and the file's name no longer fits the spec left at its top,
  it suggests a new name. Given several files or a folder, it lists the files among them that hold more than one
  spec and separates them all out, in the order the IDE's Project view lists them, rebuilding once. With SpecBinder IntelliJ plugin 2026.21.0 or later, Separate
  Out Specs into Their Own Files, in the SpecBinder submenu of the Project view's and the spec editor's context
  menus, sends the files and folders selected, or the lines selected in the editor.
- A split finding's fix now leaves the spec fully split: an Example becomes complete Examples, a Rule becomes
  narrow Rules with its Examples shared out between them, and a spec covering several aspects becomes several
  Features in the same file, each with its own title, story and Rules.
- When you disagree with a finding, the agent offers to add your reason to the project's review guidelines.
- A review doesn't run while a section of your guidelines has no `Kind:` line, or a kind isn't one of the six. The
  agent says where it is and offers to correct it.
- The starter guidelines include SpecBinder's layout and wording conventions, under a `format` category, as polish.
- The starter guidelines also flag the Examples of one Rule that trigger different events, an Example whose
  `When` isn't the capability the spec is about, a `Given` the outcome doesn't depend on, a Rule whose many
  Examples vary in more than one way, and sibling Example titles that don't tell the Examples apart.
- **⚠️ BREAKING:** Each finding now also gets a card in the spec's AI Review tab in IntelliJ IDEA, with its
  proposed fix as a diff and buttons to apply or dismiss it. The tab is on unless you turn it off under
  Settings › SpecBinder › Split view. Needs SpecBinder IntelliJ plugin 2026.20.0 or later.
- Every finding is one of six kinds: issue, split, gap, polish, question or praise. Each kind has its own look,
  count and Problems view group in IntelliJ IDEA. The starter guidelines give each category a kind and a few checks
  their own, and each finding has the kind of the check it comes from. A project's guidelines can set a category's
  kind with a `Kind:` line under its heading, or a single check's as `- Flag (polish): ...`.
- You choose which kinds each spec's review reports, from the spec's toolbar or its AI Review tab in IntelliJ
  IDEA. The agent reports only the ticked ones, and unticking a kind sets its current findings aside until you
  tick it again. Naming kinds in your request overrides the ticks for that review. Findings are numbered top to
  bottom as they appear in the spec.
- A review asked for with IntelliJ IDEA's Review This Spec button checks that the Claude Code session is connected
  to that same IDE. If it's connected to another one, such as a second IDE window running a sandbox, the agent
  reviews nothing and tells you how to reconnect it, rather than publishing findings to an IDE you aren't looking
  at.
- A finding you dismiss in IntelliJ IDEA stays out of later reviews of the spec until you edit the text it was
  about or restore it, however many times the spec is reviewed again.
- A finding whose fix reaches beyond its quoted text, such as splitting an example in two, can now come with a
  rewrite of whole lines, which you can review as a diff and apply in one step. If you edit those lines while
  the agent is still reviewing, the finding is left out, rather than offering a rewrite that would undo your
  edit.
- Project review guidelines can be split across several `.md` files in a `.specbinder/review-guidelines/`
  directory, subdirectories included, alongside or instead of `.specbinder/review-guidelines.md`. Files are read
  in path order, and where two disagree, the later one wins.
- You can switch a guideline off by commenting it out with IntelliJ IDEA's line-comment shortcut
  (`[//]: # (…)`); a review ignores commented-out lines. Commenting out a check's first line switches off the
  whole check.
- A project's `.specbinder/review-guidelines.md` can define its own review categories: a ``## `name` `` heading
  followed by "Flag:" checks, in the same format as the starter guidelines. Findings for those checks show that
  category name in the spec editor.
- The starter guidelines also flag spec text that is hard to read in plain terms: an official or legal voice
  ("shall"), filler such as "successfully", double negatives, and a passive `When` that hides who acts. They flag
  a Rule title that names a topic rather than stating what holds, and sibling Example titles phrased in
  different shapes.
- A new `duplication` starter category flags a spec that says the same thing twice: two Examples of the same
  case, two Rules stating one criterion, two blocks covering one aspect, and a spec that another spec file already
  covers. Each fix removes or merges the repeat. The checks for a repeated `Then` and for repeated `Given`s now
  live in this category too, and it suggests a Scenario Outline for Examples that differ only in their values.
- The Rules, Examples and other parts of a spec that a finding's message names are links on its card in IntelliJ
  IDEA: the quoted title is the link, and a click puts the cursor at the start of that title in the spec, or in
  the other spec file it is in, however the spec has changed since the review. Needs SpecBinder IntelliJ plugin
  2026.20.0 or later.
- A missing Example the review finds is now marked on the title of the Rule it belongs under, or on the spec's
  title when the spec has no Rules, rather than on the last line of the Example it would follow, and is placed
  under the Rule whose criterion it shows. A missing case that no Rule's criterion covers comes as a new Rule,
  marked on the spec's title. Needs SpecBinder IntelliJ plugin 2026.20.0 or later.
- The starter guidelines flag Rule description lines that only repeat the Rule's title, retell what its Examples
  show or add nothing a reader needs, as polish whose fix removes them. This replaces the check for a
  description that only restates the title.
- A gap finding now always comes with the missing Example or Rule as its fix, even when what should happen is
  yours to decide: its `Then` is the review's proposal, from what the system does now where the agent can tell,
  and the message names the other outcomes you could choose. Needs SpecBinder IntelliJ plugin 2026.20.0 or later.
- The starter guidelines flag a spec file whose name doesn't say what the spec is about, and propose a new name
  after the spec's title. A name that is an issue tracker's key, such as `BR-123.specb`, is left as it is, and a
  new name keeps any key the old one has. With SpecBinder IntelliJ plugin 2026.20.0 or later, applying the fix
  opens the IDE's Rename dialog on the new name, which renames the spec's test code with it; with an older
  plugin, the finding gives the new name in its message.
- New `extract-composite-step` skill makes imperative steps declarative in a Java project: the steps you pick, or
  those it finds in the Examples, Rules, specs or folders you give, go under a new step stating the business fact,
  such as `Given the guest wants a room:`, and the test still runs them with the same values. The same steps
  elsewhere in the spec get the same new step. With `--verify` it runs the spec's tests before and after, and with
  `--as-review-finding` it publishes the change as findings in the AI Review tab instead. It needs composite steps
  turned on for the spec, and SpecBinder 2026.52.0 or later.
- New `split-spec` skill proposes how to split a spec that has grown too big or covers more than one thing, or a
  Rule or Example of it you select. Up to three splits, each named by the story-splitting pattern it follows, such
  as "split by operations", are added to the AI Review tab beside your other findings, for you to apply one or
  dismiss them. For work not built yet, it also says which slice to build first and which could wait. Needs
  SpecBinder IntelliJ plugin 2026.23.0 or later.

### Changed

- A finding's message now leads with its point, so in IntelliJ IDEA the AI Review tab can show that sentence
  first and the rest of the message under it, as detail that is easy to skip when scanning the cards.
- **⚠️ BREAKING:** Reviews no longer apply built-in guidelines. A spec is checked only against the project's own
  guidelines in `.specbinder/review-guidelines.md` and `.specbinder/review-guidelines/`, and a project without
  any gets no review until it has some. The agent offers to set them up from the starter guidelines, all of them
  or the categories you pick, copied into `.specbinder/review-guidelines/` for you to edit. A project's guideline
  files no longer change or remove default checks, since there are none: repeating a category's heading only
  matters within the project's own files. Every section of the guidelines needs a `Kind:` line. Only a heading with
  a name in backticks makes a section a category; findings from any other section show no category.
- Every finding now comes with a proposed fix you can apply, except praise. A question's fix makes the change the
  agent would recommend, and its message names the other answers you could choose instead. When the agent can't
  propose one, the summary says why.
- In the starter guidelines, an Example that belongs under another Rule of the spec, by its acceptance criterion
  or by the event its `When` triggers, is now an issue whose fix moves it there. It is a split only when no Rule
  covers it yet, and its fix starts a Rule of its own.
- When a guideline compares the spec with the project's other specs, such as the starter check for a spec that
  covers an aspect another spec file already covers, a review now looks through the project's other spec files
  first, so it finds such a spec rather than only one it happened to know about.
- The starter guidelines also ask about a Rule or Example that another spec file of the project already has,
  naming that file and its Rule or Example for you to decide which spec it belongs in. The question's fix, like
  that of the one about a spec covering an aspect another spec file already covers, takes what both specs say out
  of the spec under review and leaves it to the other one: a repeated Example keeps only the outcomes the other
  doesn't check.
- In the starter guidelines, the checks that suggest moving `Given` steps every Example repeats into a
  `Background:`, and turning Examples that differ only in their values into a `Scenario Outline`, now come with a
  fix that does it.
- Review findings are now written in plain words: each names the Rules and Examples it is about by their quoted
  title, rather than by a shorthand of its own or a line number that goes stale once an earlier fix moves
  lines, and may take up to three short sentences where one couldn't say it clearly. Each is said the way a
  colleague would tell you, rather than as a notice or a headline. The summary in the chat reads the same way.
- A finding with a fix now also says in plain words what the fix does, such as which Rule and Examples it removes
  or where it moves an Example, so you can tell what applying it will change without working it out from the diff.
  It starts on a line of its own, below the problem, so you can find it at a glance.
- In the starter guidelines, a `Then` that only repeats what other Examples of the spec already show is now
  polish whose fix removes it, rather than a split. An unrelated `Then` is a split only when no other Example
  shows it, and its fix makes it an Example of its own.
- A review now proposes splitting a spec into several in the same file more readily: it reads each Rule against
  the spec's title and user story, and flags Rules the story doesn't ask for, or a spec of more than about five
  Rules, or a Rule of more than about five Examples, that answer different questions, such as what each case shows
  and how results combine. The split also moves an Example to the aspect it shows, even when its Rule goes
  elsewhere.
- In the starter guidelines, a long spec of more than about five Rules or twenty Examples now gets a split finding
  even when all its Rules stay on the one aspect its header states, when they fall into groups that each cover a
  narrower part of it. The fix makes each group a spec of its own, with its own title and story.
- `restructure-spec-folders` now starts on more ways of asking for it: reorganise or reorganize, organise, group, sort,
  clean up, rearrange or move your specs or their folders, as well as restructure and tidy.
- `restructure-spec-folders` no longer runs your tests before it moves anything; it only checks that the project
  builds. Afterwards it checks that every scenario of every moved spec still runs, exactly once, and also runs the
  tests that use any shared code or files it moved. It finds and fixes leftover references to old class and
  package names, in run configurations and CI files too, and fixes the failures the move caused. Any other
  failure is listed for you to confirm, and the restructure is reported as done only once every test passes or
  you have.
- `restructure-spec-folders` now shows the layout it proposes as the folder tree it would become, with what each
  folder covers, which folders are new, and where each spec comes from, rather than a table or a one-line
  description. When it offers you a choice of layouts, it shows each one as a tree.
- The starter guidelines no longer flag the long description of an Example that has no steps yet, or of a Rule
  that has no Examples yet, since it says what the case will show. Once its steps are written, they flag the
  description lines that only retell them, with a fix that removes them.
- When your agent is connected to IntelliJ IDEA, the skills now change a spec in its editor instead of writing the
  file over on disk, so the Rules and Examples you folded stay folded; moving an Example used to unfold them. A
  folded Rule the skill adds an Example to opens, so you see it, and one Undo in the IDE takes the whole change
  back. This needs the SpecBinder IntelliJ plugin 2026.23.0 or later; with an older one your folds are kept too,
  but a change takes one Undo per place it touches.
- When composite steps are on for a spec, a review's fix for steps that walk through a procedure or name interface
  detail, such as a button to click, now puts them under a new step stating the business fact, instead of
  rewriting them, so applying it keeps the test running. With composite steps off, the finding says how to turn
  them on, so that `extract-composite-step` can make the change safely.
- When `move-under-new-rule`, `move-under-new-spec` and `extract-composite-step` publish their change as findings,
  and when `automate-spec` publishes the cases it came across as gap findings, they now add them beside the spec's
  review instead of asking to replace it. Running one again on the same part replaces its earlier proposal there,
  while that is still open; `automate-spec` instead leaves out a case an open finding already proposes. This needs
  the SpecBinder IntelliJ plugin 2026.23.0 or later; with an older one they ask first, as before.

### Fixed

- **⚠️ BREAKING:** A finding that an Example belongs under another Rule now always comes with a fix that moves
  it there, which you can review and apply in one step. Before, such findings could arrive with no fix at all.
  Needs SpecBinder IntelliJ plugin 2026.20.0 or later.
- A fix that rewrites or removes a description no longer takes the blank line after it too, which ran the
  description or the Rule's title into the Example below once the fix was applied.
- Reviews whose findings contain apostrophes or quotes now publish at the first try for agents that reach the IDE
  through a single command-line tool. Before, the first attempt could fail and the agent had to work out the
  quoting before trying again.

### Removed

## [0.1.0] - 2026-09-17

### Added

- The `/specbinder:review-spec` command reviews a spec file against spec-writing guidelines — written from the user's point of view, describing what the system does rather than how it is built — and shows each finding as a warning on the text it is about in the IntelliJ IDEA spec editor. From there you can ask Claude to explain or fix a finding, apply its suggested wording, or dismiss it.
- A project can adjust the review guidelines with a `.specbinder/review-guidelines.md` file. Its rules add to the defaults and take precedence where they disagree.
