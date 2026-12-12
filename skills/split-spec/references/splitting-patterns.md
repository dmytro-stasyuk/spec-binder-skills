# Splitting patterns for specs

The patterns below, the check before splitting and the way a split is judged build on Richard Lawrence's
story-splitting patterns and flowchart, published by Humanizing Work in
[The Humanizing Work Guide to Splitting User Stories](https://www.humanizingwork.com/the-humanizing-work-guide-to-splitting-user-stories/).
They are restated here for specs, in our own words. The guide explains the thinking behind them.

## A spec is a story

- A **spec**, one top-level `Ability:` (or `Feature:`) block, is a story: its header says who wants what and why.
  Splitting it gives smaller stories, each a spec with a header of its own.
- A **Rule** is one of the story's acceptance criteria. Splitting it gives narrower criteria, each a Rule.
- An **Example** illustrates a criterion. Splitting it gives Examples that each show one thing.

The patterns were made for stories, so they fit a spec best. Most of them carry over to a Rule, and some to an
Example; each pattern below says where it applies.

## Before splitting

A part is worth splitting only when it is worth having as it is, size apart. Check a spec or a Rule for this:
- **It is worth something on its own.** It describes behaviour that a user, or someone else outside the system,
  would notice and care about. A part about a technical layer, a component or a task, such as how orders are
  stored, holds nothing a slice could deliver: cutting it gives smaller pieces of nothing. Don't split it. Say what
  it is missing, and suggest folding it into the behaviour it serves, or rewriting it as that behaviour.
- **It can be tested.** Its Examples, or, where it has none yet, its Rules' titles, say what observably happens.

An Example that shows a case is always worth having.

## Two views

The view, from step 2 of the skill, decides which patterns apply and how a split is judged:
- **Reading**, for behaviour already built: the spec documents it. The slices are parts a reader would look for by
  name: an aspect, a stage, an operation, a kind of data. The six content patterns apply: workflow steps,
  operations, business rule variations, variations in data, interface variations and a simple core. The
  non-functional pattern applies only where the part already has Rules or Examples about a quality such as speed.
- **Delivery**, for work not built yet: the slices are pieces to build, check and ship one at a time. Every pattern
  applies, and a split is also judged by which slice to start with and which could wait.

## The patterns

Each pattern has a category, the name its findings carry, and a question to ask of the part. When the answer is
yes, it says how to cut the part into slices.

### Workflow steps — `split-by-workflow-steps`

Applies to a spec, a Rule or an Example, in either view.

Does the part follow someone through several stages, one after another, where each stage is a Rule, a group of
Examples, or a `When` → `Then` round of one Example?
- **Delivery:** the first slice goes from the first stage to the last by the plainest path, leaving out the stages
  in between, or their special cases. Later slices each add a stage or a case back. Don't make one slice per stage
  in order: a slice that stops halfway gives nobody anything.
- **Reading:** one slice per stage a reader would look up by name, each keeping the `Given`s that bring it to its
  stage.
- **An Example with several `When` → `Then` rounds:** one Example per round, each starting, in its `Given`s, from
  the state the round before it left.

A library's "borrowing a book" spec whose Rules cover reserving a book, collecting it at the desk, renewing it and
returning it: in the delivery view, first "borrowing a book from the shelf" from the desk straight to the return,
then reserving, then renewing; in the reading view, a spec for each of the four stages.

### Operations — `split-by-operations`

Applies to a spec, a Rule or an Example, in either view.

Does the part do several different things to the same thing: add, look up, change, remove? A word such as
"manage", "maintain", "administer" or "configure" in its title or story is a sign.
- One slice per operation, or per group of operations that only make sense together, such as adding a payment card
  and seeing the cards already added. Each slice keeps the Examples whose `When` performs its operation.
- **A Rule** whose Examples trigger different events splits into a Rule per event.
- **An Example** that performs two operations splits into one per operation.

"Managing my address book": adding a contact, editing one, deleting one.

### Business rule variations — `split-by-business-rules`

Applies to a spec or a Rule, in either view.

Does a term in the part's title or story stand for several rules, each of which could be a story or a criterion of
its own, such as "discounts", "eligible" or "flexible dates"? Do its Examples fall into groups that each follow a
different rule?
- One slice per rule. In the delivery view, the first slice can hold the rule most people need, and later slices
  add the others.

"Discounts at checkout": a percentage discount code; buy two, get one free; a discount for loyalty members.

### Variations in data — `split-by-data-variations`

Applies to a spec, a Rule or an Example, in either view.

Does the part do the same thing to different kinds of data, such as different currencies, file formats, languages,
kinds of account or sizes of order? Do its Examples differ mainly in the kind of data they handle?
- **Delivery:** the simplest or most common kind first; later slices add the other kinds.
- **Reading:** one slice per kind only when each kind behaves differently enough that a reader would look it up on
  its own. Kinds that behave alike are Examples of one Rule and stay together.
- **A `Scenario Outline`** whose rows show different behaviours, such as accepted and rejected input, splits into
  one outline per behaviour; a behaviour left with a single row becomes an ordinary Example.

Importing bank statements: CSV first, then OFX, then PDF.

### Interface variations — `split-by-interface`

Applies to a spec or a Rule, in either view.

Does the part take in the same data in several ways, such as typed in, picked from a list or a calendar, imported
from a file or sent through an API? Or does much of it go into a rich control where a plain one would do?
- One way in first, usually the plainest; later slices add the others. Each slice keeps the Examples for its own
  way in.

Giving a delivery address: typing it in, picking a saved one, looking it up from a postcode.

### A simple core — `split-by-simple-core`

Applies to a spec, a Rule or an Example, in either view.

Is there a simple version of the part that gives most of its value, or teaches the most about it? Do some of its
Rules or Examples read like "and what about …?" additions to it?
- The simple version is the first slice; each addition, or group of related additions, is a slice of its own.
- **Reading:** the core behaviour and the refinements a reader would look up apart from it. An Example that shows
  where a Rule's criterion stops holding is not a refinement: it stays with its Rule.
- **An Example** whose `Then`s check the main outcome and a refinement splits into one for each.

"Searching the catalogue": first by title; then with filters for format and year; with spelling suggestions;
sorted by popularity.

### Major effort — `split-by-major-effort`

Applies to a spec or a Rule, in the delivery view only.

Do several variations share one big piece of work, so that whichever is built first costs the most, and the others
are cheap once it is done?
- One slice for one of the variations, and one for the rest, once the first works. Which variation goes first can
  be decided later: give the first slice the Examples of the one that looks most valuable, and say in the message
  that the choice can still change.

Unlike variations in data, where each kind is a piece of work of its own, here the first slice carries a cost the
others share.

Paying by card, by PayPal, by bank transfer or with a gift card: the first payment method brings the connection to
the payment provider, and the others reuse it.

### Non-functional requirements — `split-by-non-functional`

Applies to a spec, a Rule or an Example. In the reading view, only where the part already has Rules or Examples
about such a quality.

Is much of the part about how well it works, such as how fast, how many at once, how secure or how available,
rather than what it does?
- **Delivery:** a slice in which it works, and slices that make it fast, safe or able to cope with load, each
  holding the Examples or `Then`s that check that quality. The first slice is done when its own Examples pass; the
  quality it leaves out isn't done until its own slice is.
- **Reading:** the Rules about those qualities become a spec or Rule of their own, apart from the behaviour.
- **An Example** that checks the result and how fast it came splits into one for each.

Search results for a catalogue of 10,000 titles: first that the right titles come back; then that they come back
within two seconds.

### Spike — no category

Applies in the delivery view only, as a last resort, when no other pattern gives a split that passes "Judging a
split" because too little is known about how the part will work.

- Look first for a small piece of the part that is understood well enough to build now. If there is one, that
  piece is the first slice of a split by a simple core.
- Otherwise, name the one to three questions that most hold the split back, such as how the payment provider
  reports a declined card, or how many records an import has to handle. The part is split again once they are
  answered. A spec can't hold a spike, which is an investigation rather than behaviour: the questions are the
  `question` finding of step 6 of the skill.

## Finding the first slice

In the delivery view, the first slice is the one to build first. To find it:
1. **Find the hard part:** the part most likely to surprise, often one that depends on what people do or prefer,
   or on a system the work hasn't used before.
2. **Find the variations:** wherever the part has many of something, such as rules, kinds of data, kinds of user
   or ways in.
3. **Keep one of each:** the first slice is one path through the hard part, with one variation of each kind. The
   other variations are later slices.

Most of the patterns do exactly this for one kind of variation.

## Judging a split

Check each candidate in this order. A candidate that fails a check isn't published.

1. **The slices are roughly even.** Count their Examples, and a spec's Rules too. One big slice beside a sliver
   isn't a split yet: try the other patterns on the big slice, as step 3 of the skill says, or drop the candidate.
2. **Each slice stands on its own.** It describes behaviour someone values without the other slices, not a layer,
   a component or setup for another slice, and it can be tested, as "Before splitting" asks of the part. In the
   reading view, each slice also names something a reader would look for by that name.
3. **In the delivery view, something can wait.** At least one slice could be built later, or dropped, without
   spoiling the others. When every slice has to be built, low-value work is likely hidden in all of them, and
   another pattern may bring it out.
4. **In the delivery view, there is a clear start.** One slice is the obvious one to build first: it brings value
   early, teaches the most, or takes on the biggest risk, as "Finding the first slice" says. Name it in the
   message.

Rank the candidates that pass:
- **Delivery:** the one that lets the most wait first, then the one whose slices are most even.
- **Reading:** the one whose slices are most even first, then the one whose slices a reader would find most easily
  by their titles.
