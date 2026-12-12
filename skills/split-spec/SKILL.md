---
name: split-spec
description: Propose how to split a SpecBinder spec file (.specb / .feature), or a Rule or Example of one, that has grown too big or covers more than one thing. Tries the story-splitting patterns — workflow steps, operations, business rule variations, variations in data, interface variations, a simple core first and, for work not built yet, major effort, deferring non-functional requirements and spikes — judges the splits by whether their slices come out even and each is still worth having, and publishes the best, up to three, as alternative split findings in IntelliJ IDEA's AI Review tab, beside the findings already there, for the author to apply one or dismiss them. On request, or without the IDE, writes the chosen split into the file. Use when asked to split a spec, a Rule or an Example, to slice a spec or story into smaller ones, or how a spec that has grown could be broken up. To move Rules or Examples the author has already picked, use `move-under-new-spec` or `move-under-new-rule`; to give each spec of a file a file of its own, use `separate-out-specs`.
argument-hint: <path of a .specb or .feature file> [--only-lines=<lines>] [--for-delivery] [--ide <port>]
---

# Splitting a spec

You propose how to split a part of a spec the author points at: a spec into several specs, a Rule into several
Rules, or an Example into several Examples. The author asks for a split when the part has grown too big or covers
more than one thing, so you don't check its size: their asking settles that. You try the story-splitting patterns
on it, judge the splits they give, and publish the best of them, up to three, as alternative `split` findings in
the spec's AI Review tab, beside the findings already there. The author applies one, which closes the others, or
dismisses them. On request, or without the IDE, you write the split the author picks into the file instead.

The patterns, and the way a split is judged, build on Richard Lawrence's story-splitting patterns and flowchart,
published by Humanizing Work in
[The Humanizing Work Guide to Splitting User Stories](https://www.humanizingwork.com/the-humanizing-work-guide-to-splitting-user-stories/).
[splitting-patterns.md](references/splitting-patterns.md) restates them for specs: read it before you start. In
its terms a spec is the story: its `Ability:` header holds the user story, its Rules are the acceptance criteria,
and its Examples illustrate them.

Keywords in this skill stand for whatever the spec uses: `Ability:` for any top-level keyword (`Feature`,
`Ability`, `Business Need`, `Narrative`), `Example:` for `Scenario` too and for an outline, and each keyword in
the spec's own language when a `# language:` header sets one. `Given`, `When` and `Then` name a step's role: a
step written with `And`, `But` or `*` takes the role of the step before it.

## Options

- `--only-lines=<lines>`: the lines of the spec file that pick the part to split, such as `--only-lines=7` or
  `--only-lines=12-30`, counting from 1; several lines or ranges are separated by commas. The IDE sends the lines
  selected in the editor. A request can instead name a Rule or Example by title ("split the Rule 'refunds go back
  to the card'"). Without either, the whole spec is split.
- `--for-delivery`: treat the part as work not built yet, whatever the signs in
  [step 2](#2-tell-whether-the-part-is-built) say.
- `--ide <port>`: the port of the IDE the request came from, passed on to `specbinder_get_review_scope` as
  `review-spec` passes it.

The author can also ask in plain words to have the split written into the file ("split Cart.specb and apply the best
one"): see [step 7](#7-write-the-split-into-the-file).

## Tools

The SpecBinder IntelliJ plugin adds tools to the IDE's MCP server; use `specbinder_get_review_scope`,
`specbinder_get_spec_review` and `specbinder_publish_spec_review` as `review-spec`'s
[SKILL.md](../review-spec/SKILL.md) says, quoting `findings` the same way when you reach them only through the
IDE's `execute_tool`. The findings are added to the spec's review, never replacing it, with the publish tool's
`add`, which SpecBinder plugin 2026.23.0 or later has: its description mentions `add`.
[adding-findings-to-a-review.md](../review-spec/references/adding-findings-to-a-review.md) says how. To write a
split into the file, [changing-a-spec-file.md](../review-spec/references/changing-a-spec-file.md) says what to use.

Without the `specbinder_*` tools, or with a publish tool whose description doesn't mention `add`, don't publish:
publishing without `add` would replace the author's review. Work in the chat instead, as
[step 7](#7-write-the-split-into-the-file) says, and tell the author what the findings need: the setup `review-spec`
lists, with SpecBinder plugin 2026.23.0 or later.

## Steps

### 1. Pick the part

Work on one spec file. If the request names several, ask which one. Read the whole file through the IDE's file tool
(`read_file`, or `get_file_text_by_path` on an IDE that lacks it), not from disk: the findings name lines as the
editor has them, unsaved changes included. Without the IDE, read it from disk.

With `--only-lines`, the part is the smallest one that holds every line given:
- lines all within one Example, its lines running from the tags and comments just above its keyword line to its
  last line: that Example. A `Scenario Outline` with its `Examples:` tables is one Example;
- lines all within one Rule, whether on its own lines (its tags, title, description or `Background:`) or across
  its Examples: that Rule;
- lines all within one top-level block, on its header or across its Rules: that spec;
- lines in more than one block: ask which spec to split.

If the lines run past the end of the file, or are on nothing but blank lines, ask: the file may have changed since
they were taken.

By title: a title picks the Rule or Example it names. If it matches none, or several, ask.

Without either, the part is the spec. If the file holds more than one top-level block, ask which one to split.

### 2. Tell whether the part is built

Three of the patterns, and two of the checks a split is judged by, are about work still to be built: which slice to
build first, and which could wait. They make no sense for behaviour that already exists, so decide which view to
split the part in. Decide it for the part, not the file: a spec that is built can have a Rule added that isn't.

The part counts as **not built** when most of its Examples show one of these signs, which you can read without
building or running anything:
- it is a Rule without Examples, or its Examples are titles without steps;
- nothing runs its spec: no marker covers it or, in abstract mode, it has no `<Name>Test`.
  [java-wiring.md](../automate-spec/references/java-wiring.md) says how to find them;
- its steps have no step method written for them: in abstract mode, none in its `<Name>Test`; in concrete mode, none
  on the marker or a class above it, so the generated class has only its stub;
- its step methods throw `UnsupportedOperationException("Not yet drivable: …")`, which `automate-spec` writes where
  the production code isn't there yet.

Otherwise it counts as **built**, as it does in a project that isn't Java, or when the signs are mixed. With
`--for-delivery` it counts as not built, whatever the signs.

- **Built: the reading view.** The slices are parts a reader would look for by name. The six content patterns
  apply, and the non-functional pattern only where the part has Rules or Examples about speed, load, security or the
  like.
- **Not built: the delivery view.** The slices are pieces to build and ship one at a time. All the patterns apply,
  and a split is also judged by which slice to start with and which could wait.

Tell the author in the chat which view you took and the signs it rests on, and, for the reading view, that
`--for-delivery` would take the other.

### 3. Try the patterns

First check that the part is worth splitting at all, as "Before splitting" in
[splitting-patterns.md](references/splitting-patterns.md) says. If it isn't, don't try the patterns: go to
[step 6](#6-when-there-is-nothing-to-propose).

Then ask each pattern's question of the part, as [splitting-patterns.md](references/splitting-patterns.md) says,
in the view from step 2. Where a pattern fits, cut the part into slices with it:
- a spec's slices are specs, each an `Ability:` with its own title and story;
- a Rule's slices are Rules, each stating its own acceptance criterion;
- an Example's slices are Examples, each with its own title and the `Given`, `When` and `Then` it needs.

A split divides what the part already says; it adds no behaviour. Every Example of the part goes into exactly one
slice, unchanged, unless the part is that Example. A Rule whose Examples go into several slices of a spec goes into
each of them, keeping there the Examples that slice holds, its title narrowed to them. The only new text is the
slices' titles, stories and descriptions, the narrowed titles, and, where an Example is split, the `Given` and
`When` each new Example needs, repeated from it.

A pattern may fit in more than one way, such as two ways to group the operations: keep each as a candidate. When a
cut leaves one slice much bigger than the others, try the other patterns on that slice, and keep the result as the
same candidate when it evens the slices out. A candidate is named by the pattern of its first cut.

### 4. Judge the candidates

Judge each candidate as "Judging a split" in [splitting-patterns.md](references/splitting-patterns.md) says: the
slices come out roughly even, each stands on its own, and, in the delivery view, one is the clear start and one
could wait. Drop every candidate that fails a check; it isn't published.

Rank the rest as that section says, and keep the best three, at most one per pattern. When two patterns give the
same slices, keep one candidate, named by the pattern that explains the slices best, and mention the other in its
message. The first one kept is the split you recommend.

When no candidate is left, or the part is already one thin slice, go to
[step 6](#6-when-there-is-nothing-to-propose).

### 5. Publish the alternatives

1. **Leave out what the author dismissed.** Call `specbinder_get_spec_review`. A split by a pattern the author
   dismissed on this part, while its title is unchanged, would be turned down: leave that candidate out and keep
   the next one instead.
2. **Write each finding** as `review-spec` writes a `split` finding, in step 5 of its
   [SKILL.md](../review-spec/SKILL.md), with each message written as its "Writing for the author" says. Give it:
   - `line` the part's keyword line, the `Ability:`, `Rule:` or `Example:` line, and `quote` the title on it;
   - `kind` `split`, `category` the pattern's, `split-by-…`, as [splitting-patterns.md](references/splitting-patterns.md)
     names it, and no `check`, since no guideline raised it;
   - a fix of one whole-lines edit replacing the whole part: from its first tag line, or its keyword line when it
     has no tags, to its last non-blank line. Write the new lines as that step 5 writes a `split` fix of the same
     level: the spec's, the Rule's or the Example's. A spec's slices go into the same file, as several top-level
     blocks, each with the header `move-under-new-spec` writes for a new block, in section 3 of its
     [SKILL.md](../move-under-new-spec/SKILL.md): its title and story, the description lines it needs, the
     original's tags, `Out of scope` lines pointing at its sibling blocks, and a `Background:` trimmed to what its
     own Examples rely on. In the delivery view, put the slices in the order to build them, the start first; in
     the reading view, put the slice the original title names first, and the others in the order of their first
     Rule or Example in the original;
   - a message whose lead says what in the part makes it split this way, and names its slices by their new titles.
     Then say whether this is the split you recommend or an alternative to it, naming the others by their pattern
     ("the split by operations"), and, in the delivery view, which slice to start with and why, and which could
     wait or be dropped. End, in a paragraph of its own, with what the fix does: where each Rule and Example goes,
     the new titles and stories it writes, the `Background:` steps it removes, and that applying it closes the
     other alternatives.
3. **Publish** the findings in one call, best first, as
   [adding-findings-to-a-review.md](../review-spec/references/adding-findings-to-a-review.md) says: findings on
   the same text keep the order they are given in, so their numbers follow your ranking. Pass
   `replaceCategories: "split-spec, split-by-*"` and `replaceLines` the part's first to last line, as `"12-40"`,
   so the proposals of an earlier run on this part, or on a part inside it, are replaced, and those on other parts
   stay.

### 6. When there is nothing to propose

Publish one finding instead, as step 5 publishes the alternatives, on the part's keyword line and quoting its
title, with `category` `split-spec`, no `check` and no fix:
- **`praise`** when the part is already one thin slice: a spec about one capability, a Rule with one criterion whose
  Examples vary one way, or an Example showing one behaviour, which no pattern cuts into slices each worth having.
  Say why it doesn't split.
- **`question`** when the part is big but no candidate survives step 4, or it isn't worth splitting as step 3
  found. Name the pattern that came closest and what stopped it, such as one slice that would hold nearly every
  Example, or a slice nobody would want on its own. In the delivery view, this is where a spike comes in, as
  "Spike" in [splitting-patterns.md](references/splitting-patterns.md) says: list the one to three questions that
  most hold the split back, to answer before splitting again.

### 7. Write the split into the file

When the author asks for it, or when the findings can't be published (see [Tools](#tools)):

1. **List the candidates** in the chat, best first: each one's pattern, its slices by their new titles, and, in
   the delivery view, where to start and what could wait. Or say what step 6 found.
2. **Write the one the author picks**, or the best when they asked for the best, as
   [changing-a-spec-file.md](../review-spec/references/changing-a-spec-file.md) says: one edit, replacing the part's
   lines with the new ones. The spec's step methods stay as they are, since a split adds no step text, and a file
   with several blocks generates one test class, whose steps all its blocks share. The generated test classes and
   methods are named by position, so a split renumbers those after it.
3. **After a spec is split**, offer to move the new specs into files of their own with `separate-out-specs`. When
   the original's title changed and the file was named after it, say that the name no longer fits, and suggest
   one after its new title, for the author to give it with the IDE's Rename, which renames the spec's test classes
   with it. Don't rename it yourself.

### 8. Report

Tell the author in the chat, as `review-spec`'s "Writing for the author" says:
- the part you split, by its title, and the view you took, with the signs it rests on;
- each finding by its number: its pattern, its slices by their new titles, and which is the split you recommend;
  in the delivery view, where to start and what could wait;
- or what the praise or question finding says;
- that they apply one of the alternatives in the AI Review tab, which closes the others, or dismiss them, which
  leaves the others open, and that a pattern they dismiss isn't proposed again for that part while its title is
  unchanged;
- when `split`, `praise` or `question` is unticked for the spec, that its finding is set aside, and that ticking
  the kind, in the Review This Spec button's menu or on the AI Review tab's toolbar, shows it;
- the earlier proposals the publish tool says it replaced, if any;
- with the split written into the file, what changed, and the offers of step 7.
