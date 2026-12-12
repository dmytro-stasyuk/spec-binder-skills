---
name: migrate-from-cucumber
description: Migrate a Java project's Cucumber-JVM specs to SpecBinder, a few spec files at a time or a whole module or project at once — each migrated .feature becomes a .specb with its own SpecBinder marker and test class, the step definitions, hooks and conversions it uses move out of the Cucumber glue into step interfaces that the specs still on Cucumber keep calling until they move too, and Spring or PicoContainer state, tag filters, parallel settings and reports are carried over. Every migration is checked by running the scenarios under Cucumber before and comparing each one's result after. Once the last spec has moved, removes Cucumber from the build if the user agrees. Use when asked to migrate, move, port or convert Cucumber specs, feature files, step definitions or a Cucumber project to SpecBinder.
argument-hint: <paths of .feature files or folders, or of a module or the project> [and move the specs next to their tests]
---

# Migrating Cucumber specs to SpecBinder

You move a Java project's Cucumber-JVM specs to SpecBinder: the spec files given, or every spec of a module or the
project. A migrated spec ends up with nothing of Cucumber behind it: a `.specb` file, a SpecBinder marker and test
class, and step methods on plain Java interfaces. The specs not migrated keep running under Cucumber in the same
build, calling the same step code, until a later run moves them too. Every run proves itself: you run the
scenarios before you change anything and again afterwards, and each one must end the way it did before.

Java only, built with Maven or Gradle; SpecBinder's tests run on JUnit 5, which the migration adds where the
project has only JUnit 4. Read these before step 2:

- [step-code.md](references/step-code.md): how step definitions, spec text and conversions become SpecBinder
  code.
- [hooks-and-state.md](references/hooks-and-state.md): hooks, and state from PicoContainer or Spring.
- [build-and-runs.md](references/build-and-runs.md): build changes, the runs before and after, tag filters,
  parallel settings, reports, and removing Cucumber.
- [java-wiring.md](../automate-spec/references/java-wiring.md): how SpecBinder generates code, names step methods
  and where markers and test classes go.

## Ground rules

- Change only test code, build files, spec files, and the CI files and scripts that set Cucumber tag filters.
  Never change production code (`src/main`), and never change an assertion to make a scenario end as it did.
- Never reword a step. The only spec edits are those [step-code.md](references/step-code.md#spec-text) lists:
  quoting values, naming a data table's columns, and splitting a Scenario Outline when the user chooses it.
- Change a spec file as [changing-a-spec-file.md](../review-spec/references/changing-a-spec-file.md) says; move one
  to another folder as [moving-specs.md](../restructure-spec-folders/references/moving-specs.md) says.
- Never commit. Leave the changes for the user to review.

## What can be migrated

Check these first, and if any fails, stop before changing anything and say why:

| Setup | Handled |
|---|---|
| Step definitions as Java methods with `@Given`/`@When`/`@Then` (`cucumber-java`) | yes |
| Step definitions as lambdas (`cucumber-java8`) or in Kotlin | no |
| State shared through nothing, PicoContainer, or Spring (`cucumber-spring`) | yes |
| State shared through Guice or another container | no |
| Cucumber started by a JUnit 5 suite (`@Suite` with `@IncludeEngines("cucumber")`) or the JUnit 4 runner (`@RunWith(Cucumber.class)`) | yes |
| Cucumber started by TestNG | no |
| Built with Maven or Gradle | yes |
| A build that runs on a JDK below 17, or compiles its tests for a Java release below 17 (SpecBinder needs 17) | no |
| SpecBinder older than 2026.54.0 already in the project | yes: the migration raises it to 2026.54.0 or later |

## Steps

1. **Find the specs.** The request names spec files or folders (a folder stands for every `.feature` file beneath
   it), or a module, or the project. Work one module at a time: a multi-module build runs steps 2 to 9 per module.
   - Files or folders: those specs. Leave out any already `.specb`, and say so.
   - A module or the project: every `.feature` file in it. You will ask before migrating them all (step 3).

   Note whether the request asks for the specs to move next to their tests ("and move the specs next to their
   tests").
2. **Check before changing anything.** Nothing changes in this step.
   - The setups above.
   - **Uncommitted changes.** Work out which files the migration will change (the specs, the step definition
     classes they use, the hooks classes, the build files, the runner configuration). If any has uncommitted
     changes (`git status`), stop and name them: the user commits or stashes them first, so that `git diff` shows
     only the migration and `git restore` undoes it.
   - **What each spec uses.** Run the Cucumber suite once with its JSON report switched on, as
     [build-and-runs.md](references/build-and-runs.md#the-run-before) says. This run is also the run before
     (step 4 reuses it): it gives each scenario's result, and for each step the Cucumber step method it matched
     and the values it picked out. From it and the step definition classes, list per spec: the step methods it
     uses and their classes, the hooks that run for it, its data tables, doc strings and parameter types, and its
     tags.
   - **Choices the user has to make** (the next step asks them):
     - the package problems in [build-and-runs.md](references/build-and-runs.md#when-the-package-wont-work): a
       Spring project's spec in a folder outside the app's packages, and a folder name that isn't a valid Java
       package name;
     - tags on single Examples tables, as [step-code.md](references/step-code.md#tags-on-one-examples-table)
       says;
     - spec file names with underscores, as
       [step-code.md](references/step-code.md#file-names-that-give-class-names-with-underscores) says.

     Earlier migrations may already have answered them: follow what they did, as the sections linked say, and
     ask only what the project doesn't show.
   - **What else changes:** where tag filters are set, parallel settings, report plugins and what reads their
     output, as [build-and-runs.md](references/build-and-runs.md) says; and every other place Cucumber is set up
     or started: `cucumber.*` settings in the build file, and runs of Cucumber outside the test runner
     (`--include-engine cucumber`, `io.cucumber.core.cli.Main`). Name them in the message step 3 sends when there is
     one, else in the report.
3. **Agree what happens.**
   - Spec files or folders: if step 2 found choices to make, ask them in one message, each with what its answers
     cost, and wait. Otherwise go on without asking.
   - A module or the project: ask for confirmation in one message, and wait. Say how many specs and scenarios
     move; which step definition classes change; how many spec lines change, and of what kind; the choices step 2
     found, with their answers to pick; every tool named in
     [build-and-runs.md](references/build-and-runs.md#reports) that will stop working because it reads Cucumber's
     own report files; and that you will ask before removing Cucumber at the end.
   - **If the user doesn't confirm** a module or the project, suggest a first batch: a few specs that share few
     step definition classes with the specs that will stay on Cucumber, need none of the choices, and between them
     use what the project typically uses (data tables, hooks, Spring). Say why you chose each. Migrate them if the
     user agrees; otherwise stop, having changed nothing.

   One answer to each choice covers the whole migration.
4. **Record the results before.** Keep the run from step 2: every scenario of every Cucumber spec in the module,
   with its result (passed, failed or skipped), keyed as
   [build-and-runs.md](references/build-and-runs.md#comparing-the-runs) says. Note the module's other tests'
   results too. If you changed anything since that run, run it again.
5. **Set up the build**, the first time a module gets a migrated spec, as
   [build-and-runs.md](references/build-and-runs.md#setting-up-the-build) says.
6. **Migrate each spec.**
   1. Rename it from `.feature` to `.specb` in its folder (`git mv`), to PascalCase too if the user chose that,
      or move it next to its tests when the request asks or earlier migrations did, as
      [moving-specs.md](../restructure-spec-folders/references/moving-specs.md) says.
   2. Edit its text as [step-code.md](references/step-code.md#spec-text) says.
   3. Give it a marker and a test class, as [step-code.md](references/step-code.md#marker-and-test-class) says.
   4. Move the step code it uses into step interfaces, and turn the Cucumber step methods that specs still on
      Cucumber use into one-line calls to them, deleting those that none uses, as
      [step-code.md](references/step-code.md) says.
   5. Move the hooks that run for it, and set up its state, as
      [hooks-and-state.md](references/hooks-and-state.md) says.

   Then carry over the tag filters, parallel settings and reports, as
   [build-and-runs.md](references/build-and-runs.md) says, and compile the test sources until there are no errors
   (see "Reading compile errors" in [java-wiring.md](../automate-spec/references/java-wiring.md)).
7. **Run after, and compare.** Build clean, run the module's tests, and compare each scenario's result with the
   run before, as [build-and-runs.md](references/build-and-runs.md#comparing-the-runs) says. Every scenario must
   end as it did before, and the number of scenarios must match. When one doesn't:
   - Find the cause in your own changes and fix it there: a step wired to the wrong code, a conversion that
     behaves differently, a hook that no longer runs. Run the scenario again, to rule out one that fails at random.
   - Never change an assertion or production code to make it end the same way.
   - If a difference remains, stop. Leave your changes in place, and report each scenario that differs, what you
     tried, and how to undo the migration (step 9).
8. **Clear away what nothing uses any more.** A Cucumber step method you turned into a call to an interface
   method, once no spec still on Cucumber uses it: delete it, and so each `@ParameterType`, `@DataTableType`,
   `@DocStringType`, `@DefaultParameterTransformer`, `@DefaultDataTableEntryTransformer` and
   `@DefaultDataTableCellTransformer` method no Cucumber method uses any more. A step definition class left with no step methods:
   delete it, and rename the interface that took over its steps from `…StepMethods` to the freed `…Steps` name. One
   left with only step methods no spec uses drops its `implements` of the step interfaces, and the accessors it had
   only for them. Leave the step methods no spec used even before this migration: they are listed, and go, only when
   Cucumber is removed. If you deleted anything, run step 7 again. Then, if no `.feature` spec is left in the
   module, ask before removing Cucumber, as [build-and-runs.md](references/build-and-runs.md#removing-cucumber)
   says, and if the user agrees, remove it and run step 7 again.
9. **Report**, briefly:
   - the specs migrated, each with its new path, marker and test class;
   - every spec line you changed, with what changed;
   - the step interfaces you created or changed, and the Cucumber step methods and classes you turned into calls
     or deleted;
   - the hooks you moved, and anything about them that behaves differently;
   - the build changes, and **separately**, each change to a CI file or script, for the team to watch on the next
     CI run;
   - the comparison: per spec, the scenarios before and after and their results; any differences left, with what
     you tried;
   - what stops working because it reads Cucumber's own reports (only for the specs migrated, while others stay
     on Cucumber), and documents in the repository that show a Cucumber command, or describe its runner, its
     reports or the build's expected results, that no longer fit, with what to say instead;
   - the choices made, and which were taken from earlier migrations;
   - that the user's own local build needs one clean build (`mvn clean` / `gradle clean`), or Cucumber keeps
     running the old `.feature` copies left in the build output;
   - after a first batch or a partial migration, the order you suggest for the specs left, in batches, with why;
   - how to undo it, naming the paths: `git restore --source=HEAD --staged --worktree -- <paths>` for the files
     changed, renamed or deleted (a plain `git restore` leaves renames and deletions staged), and
     `git clean -f -- <paths>` for the new ones.
