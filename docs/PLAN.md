# japanese-dictionary-services: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-11-26_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | Name search and integration tests | R3.2, R14.1, R14.8 | N1.5 | none | `⬜` |
| 02 | Normalization and parsing | R5.1–R5.4, R6.1–R6.4 | none | none | `⬜` |
| 03 | Search and ranking | R7.1–R7.6, R1.5 | none | 02 | `⬜` |
| 04 | Sentences | R4.1–R4.5 | none | 02, 03 | `⬜` |
| 05 | Lists, word of the day, furigana | R8.1–R8.4, R10.1, R9.1–R9.2 | none | 04 | `⬜` |
| 06 | Containerized stack | R15.1 | N1.8, N1.1, N1.2 | 01, 05 | `⬜` |

**Parallel:** 01 is Docker-only work and can run beside 02–05 on a Docker machine; 02–05 run in order (D101). Already done before this plan: R11, R1 (but R1.4, R1.5), R2, R3 (R3.2 🔵). Then the front-end.

## 01: Name search and integration tests

- **Closes:** R3.2 (name search on seed data), R14.1 (X5 migration, timed on the full load), R14.8 (X12 sentence headwords); checks N1.5 (an integration test per built module, green on CI).
- **Why here:** The code is written without Docker and sits at 🔵 (D100); only its Docker steps are left, done in order on a Docker machine. Until step 3, name search returns 500 and CI is red. 1. Updater: `./mvnw verify` (X5 and X12 ITs never ran). 2. `sh docker/snapshot.sh restore full`, start the updater on it as the owner (Flyway applies only V5), put the `headwords`/`exampleFor` keyword mapping on the existing index (updater CONTEXT.md), re-run the `tatoeba` feed, time name search (R14.1), `snapshot.sh save` as `full`. 3. Add a full-load sentence that marks 食べる with `~` to `SENTENCES` in `generate-seed.py`, regenerate schema and seed, `docker compose down -v && docker compose up -d` (R4.2's order). 4. Here: `./mvnw verify`, then push for CI.
- **Done when:** `./mvnw verify` is green on CI, closing R3.2, R14.1, R14.8, N1.5.
- **Phase doc:** [phases/01-name-search-and-integration-tests/phase.md](phases/01-name-search-and-integration-tests/phase.md) · tasks not written yet

## 02: Normalization and parsing

- **Closes:** R5.1–R5.4 (`normalization`: romaji, era years, numerals, `NormalizationApi`), R6.1–R6.4 (`parsing`: input type, deinflection, sentence splitting, `ParsingApi`).
- **Why here:** Step 1 of the build order (D101): search is built on top of normalization and parsing. O2 and O1 are decided in their own session first.
- **Done when:** _None stated._
- **Phase doc:** not written yet

## 03: Search and ranking

- **Closes:** R7.1–R7.6 (`search`: unified endpoint, flow, ranking, tag filter, input report), R1.5 (words using this kanji).
- **Why here:** Step 2 of the build order (D101). R7.5 waits on X10.
- **Done when:** _None stated._
- **Phase doc:** not written yet

## 04: Sentences

- **Closes:** R4.1–R4.5 (`sentences`: detail, word search, text search, `SentencesApi`, segments), added to search.
- **Why here:** Step 3 of the build order (D101). X2 first for R1.4 and R4.3's match quality.
- **Done when:** _None stated._
- **Phase doc:** not written yet

## 05: Lists, word of the day, furigana

- **Closes:** R8.1–R8.4 (premade lists), R10.1 (word of the day), then R9.1–R9.2 (furigana).
- **Why here:** Step 4 of the build order (D101). R8.3 needs X3; R8.4 needs O3, X6; R9 needs R14.7.
- **Done when:** _None stated._
- **Phase doc:** not written yet

## 06: Containerized stack

- **Closes:** R15.1 (this service's Dockerfile); checks N1.8 (containerized e2e) and N1.1–N1.2 (timing on the full load).
- **Why here:** Step 5 of the build order (D101): what's left of phase 01's Docker steps, then this service's image and e2e tests. Then the front-end.
- **Done when:** _None stated._
- **Phase doc:** not written yet

## Not planned

_None stated._
