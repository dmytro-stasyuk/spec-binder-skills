# Adding findings to a spec's review

How a skill publishes findings about part of a spec beside the review the spec already has, instead of replacing
it. Shared by `automate-spec`, `move-under-new-rule`, `move-under-new-spec`, `extract-composite-step` and
`split-spec`. A review by `review-spec` is the spec's whole review, and replaces the one before it.

Build the findings as `review-spec` builds them, in step 5 of its [SKILL.md](../SKILL.md). Its "Tools" section
says how to call the `specbinder_*` tools, and how to quote `findings` when you reach them only through the IDE's
`execute_tool`. Read the spec through the IDE's file tool first, not from disk: findings name lines as the editor
has them.

## 1. With SpecBinder plugin 2026.23.0 or later

From SpecBinder plugin 2026.23.0, the publish tool, `specbinder_publish_spec_review`, can add findings to a
review: its description mentions `add`. Then:

1. **Get the scope.** Call `specbinder_get_review_scope` for each spec, passing the port from `--ide` as `idePort`
   when the request gives one. If the answer starts with `Error:`, stop and tell the author what it says, as step 1
   of `review-spec` does. Otherwise note whether your findings' kind is among the kinds it says to skip. You
   publish them all the same, but the IDE sets aside, out of sight, a finding of a kind the author has unticked,
   so you will tell them.
2. **Publish** each spec's findings together, in one call, passing:
   - `add: true`, so the findings already in the spec's review stay;
   - `replaceCategories` your findings' category, and `replaceLines` the lines your skill names, as `"12-40"` or
     `"8-11, 30-33"`, so that findings an earlier run of your skill left there, still open, give way to these.
     Findings of other skills stay, as do those your skill left elsewhere and those the author has dismissed or
     applied. When your skill says to replace none, leave both out;
   - `everyKind: true`, so a finding of a kind the author has unticked is set aside, not turned down.

   The answer numbers every finding of the review again, top to bottom, and names the numbers that changed. Give
   the author your findings' numbers as it gives them.
3. **Correct and publish again** if the tool turns any finding down. When your skill replaces its earlier
   findings, publish the whole set again, corrected, with the same arguments, which replaces the ones just
   published; otherwise publish only the corrected ones. Leave out a finding turned down because the author
   dismissed one like it: name it in your report instead.

When your findings' kind is unticked for the spec, say in your report that they are set aside, out of sight, and
that the author shows them by ticking that kind in the Review This Spec button's menu, or on the AI Review tab's
toolbar.

## 2. With an older plugin

When the publish tool's description doesn't mention `add`, publishing replaces the spec's whole review. Call
`specbinder_get_review_scope` and `specbinder_get_spec_review` for each spec. If your findings' kind is among the
kinds to skip, or the spec still has open findings, ask the author once for the whole run, saying which specs and
what. They can tick the kind in the IDE, or let your findings replace the open ones, or both, and you publish
without `add`; or you make the change in the spec file instead, as your skill says. To correct a finding the tool
turns down, publish the whole set again, since each publish replaces the review. Say in your report that with
SpecBinder plugin 2026.23.0 or later, the findings are added beside the review without asking.

`split-spec` never replaces a review: with an older plugin, it works in the chat instead, as its
[SKILL.md](../../split-spec/SKILL.md) says.
