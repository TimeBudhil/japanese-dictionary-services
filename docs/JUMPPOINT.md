# japanese-dictionary-services: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-05_

## Next

- **Phase 02: Normalization and parsing:** `⬜`, blocked by nothing. Closes R5.1–R5.4, R6.1–R6.4. See [PLAN.md § 02](PLAN.md#02-normalization-and-parsing).
- **Next action:** no phase doc yet: run `to-phase-doc` on phase 02 (`/to-phase-doc 02`), then `to-tasks`. Decide O2 before R5 and O1 before R6.
- **After that:** 03 Search and ranking (needs 02), then 04 and 05 in order (02–05 run in order). Phase 07 Japanese analyzers is unblocked now (01 is `✅`) and can run beside 02–05 on a Docker machine; once 04 is done, 08 and 10 can run beside 05, and once 05 is done, 09 too.

## Open questions

- [O1](REQUIREMENTS.md#open-questions): tokenizer / deinflection library, decide before R6.
- [O2](REQUIREMENTS.md#open-questions): normalization own code or a library, decide before R5.

## Read rules

- **Start of a session:** this file, then the phase it names under Next.
- **What to build:** [REQUIREMENTS.md](REQUIREMENTS.md), only the R/N/D ids the phase lists (grep the id). Never the whole file.
- **Order and dependencies:** [PLAN.md](PLAN.md), only the current phase's section.
- **Terms:** [GLOSSARY.md](GLOSSARY.md) when writing phase docs or tasks.
- **The why behind a decision, or anything from the past:** [HISTORY.md](HISTORY.md), by grep only. Never opened by default.

## Update rules

| When this happens | Update |
|---|---|
| A requirement or decision is added or changed | REQUIREMENTS.md (next free id; ids never change), why + old text appended to HISTORY.md |
| A new term appears | GLOSSARY.md |
| Phases or their order change | PLAN.md |
| A task is claimed or finished, or a row is built | Status tags in the task file, REQUIREMENTS.md and PLAN.md |
| A phase is done | Archive it: summary to HISTORY.md, confirmed, then delete its `phases/NN-slug/` folder |
| A session ends | This file's "Next" |

Bump `_Last updated_` in each doc you change.

## The docs

| File | Holds |
|---|---|
| [JUMPPOINT.md](JUMPPOINT.md) | This file: next step, open questions, read/update rules, doc index (≤ 100 lines) |
| [REQUIREMENTS.md](REQUIREMENTS.md) | Summary, In-Scope R, Stretch S, Out-of-Scope X, Non-functional N, Decisions D, Open Questions O |
| [PLAN.md](PLAN.md) | Ordered phases of R-ids with dependencies and status (≤ 150 lines) |
| [GLOSSARY.md](GLOSSARY.md) | Domain terms |
| [HISTORY.md](HISTORY.md) | Append-only: decision reasons, superseded text, finished phases |
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. None exist now: phase 01 is archived and no other phase has a doc yet. |
