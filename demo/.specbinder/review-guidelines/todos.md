## `todos` — the author's todos, done

Kind: gap

- A todo is a comment line whose text, after the `#` and any spaces, starts with `todo` or `fixme`, in any case,
  followed by `-`, `:` or a space: `# todo - need examples for an empty cart`, `#      TODO: …`, `# fixme …`. A
  `#` line inside a doc string belongs to the doc string, not a comment. A todo is the author asking for work on
  the spec, not something to criticise: its finding does that work.
- Flag: a todo asking for something the spec doesn't have yet, such as more Examples, a counter-example or a Rule.
  Its fix writes it.
- Flag (split): a todo asking to split a Rule, an Example or the spec. Its fix splits it, as a split fix does.
- Flag (polish): a todo asking to reword, retitle, move or reorder something already in the spec. Its fix makes that
  change.
- Flag (question): a todo that can't be done as it stands: it needs a decision from the author ("ask the PO whether
  a closed tab counts as live"), it can be read more than one way, or it asks for a change to another spec file.
  Its fix does the most likely reading, as far as this spec goes, and the message names the other readings, a
  change to the other spec among them. When no reading is plausible ("todo - revisit"), it has no fix and asks
  what the todo means.
- Report each todo once, on its own line, quoting its text, however much its fix does. The fix does all the todo
  asks and removes the todo line: one edit takes in that line, turning it into the new lines when they belong
  exactly there, or else removing it, and the other edits put the work where it belongs, as a gap, split or move
  fix places it. Where the todo sits is a hint: a todo under a Rule points at that Rule when the work fits there.
- A todo asking for more Examples gets one for each case the spec doesn't show yet: the main case, and each
  counter-example or variation with an outcome of its own. Stop where another Example would only repeat an outcome
  already shown.
- Work out what to write from this spec and the project's other spec files only: their Rules, Examples and step
  phrasings. Unlike other gap fixes, don't read production code, tests or the documents the spec points to. Where
  the specs don't show an outcome, write the one that fits the Rule and its neighbouring Examples best, and say in
  the message which outcomes are proposals for the author to confirm.
- Write the work as the project's other guidelines would have it, so applying the fix draws no findings of its own.
  Don't report a finding from another check that a todo's fix already covers, such as a missing edge case that the
  todo's new Examples show.
- Leave alone a todo asking for work outside the spec, such as `# todo - automate this` or
  `# todo - wire the step method`, and one asking to rename the spec file, which the `title` category covers.
