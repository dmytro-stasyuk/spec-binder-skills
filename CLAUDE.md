# CLAUDE.md

This repository is the SpecBinder skills plugin (plugin name `specbinder`) for coding agents: it installs in
Claude Code and in Codex. It has no build: it is plugin manifests, a marketplace file and skills.

- `.claude-plugin/plugin.json` (read by Claude Code) and `.codex-plugin/plugin.json` (read by Codex) are the same
  plugin's manifests: keep their name, description and keywords in step. `.claude-plugin/marketplace.json` lets
  the repository itself be added as a marketplace, by Claude Code and by Codex.
- Skills are agent-neutral. Write "the agent", not Claude; don't name one agent's tools or commands in a skill,
  except where a step only exists for that agent; and name other skills by plain name in backticks
  (`automate-spec`), never with a plugin prefix.
- `skills/review-spec/`: the `review-spec` skill (`SKILL.md`) and its starter review guidelines
  (`starter-guidelines/`, one file per category). A review reads only the project's own guidelines; the starter
  files are copied into a project when its author asks for them.
- `demo/`: a small IntelliJ project whose cart spec draws all six kinds of review finding; the README's
  screenshots in `docs/images/` were taken from it. Its `.specbinder/review-guidelines/` are copies of the starter
  guidelines plus `strengths.md`: refresh the copies from `starter-guidelines/` before retaking the screenshots.

The `review-spec` skill depends on MCP tools that the SpecBinder IntelliJ plugin adds to the IDE's MCP server:
`specbinder_get_review_scope`, `specbinder_publish_spec_review` and `specbinder_get_spec_review`. Every skill
that changes a spec file depends on `specbinder_edit_spec` too, with the IDE's own `replace_text_in_file` as its
fallback, as `skills/review-spec/references/changing-a-spec-file.md` says. Every skill that publishes findings
other than `review-spec` (`split-spec`, and `automate-spec`, `move-under-new-rule`, `move-under-new-spec` and
`extract-composite-step` when asked for findings) depends on the publish tool's `add`, `replaceCategories` and
`replaceLines` too, which add findings to a spec's review instead of replacing it, as
`skills/review-spec/references/adding-findings-to-a-review.md` says. Their names, parameters and result text are
defined by that plugin, which is a separate project: when either side changes, update the other.

- `skills/migrate-from-cucumber/`: moves a Cucumber-JVM project's specs to SpecBinder. Its design and the reasons
  behind it are in `docs/ADRs/0001-migrating-cucumber-jvm-projects-to-specbinder.md`. It is tried on the Cucumber
  projects in `test-projects/migrate-from-cucumber/` (see their README): run it there after changing it.

- Stage changes with `git add` when done. The user commits.
- Keep user-facing text free of Cucumber references, except where the subject is migrating from Cucumber
  (`migrate-from-cucumber`, its README section and CHANGELOG entries, and its test projects). The plugin is
  presented as SpecBinder's.

## Changelog and releases

- Whenever a change alters what a user of the plugin sees — how the review skill behaves, what the starter
  guidelines flag, the setup it needs — add an entry to `CHANGELOG.md` under `## Unreleased`, in `Added`,
  `Changed`, `Fixed` or `Removed`. Entries are for end users: describe the effect on a review, not the skill's
  wording or the tool calls behind it. Changes to docs, the workflow or this file get no entry.
- Mark an entry `**⚠️ BREAKING:** ` when an existing user loses something: the release needs a newer SpecBinder
  IntelliJ plugin, or a project's guidelines (`.specbinder/review-guidelines.md` or
  `.specbinder/review-guidelines/`) are read differently. Say which IntelliJ plugin version is needed when that is
  the reason.
- Never edit `version` in `.claude-plugin/plugin.json` or `.codex-plugin/plugin.json`, or the released sections of
  `CHANGELOG.md`, by hand.
  Pushing the `rc` tag runs `.github/workflows/release.yml`, which bumps the version, stamps `## Unreleased` into
  a `## [X.Y.Z] - date` section and creates the GitHub Release. See `docs/releasing.md`.
