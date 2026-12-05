# Phase 01: Name search and integration tests

_Written 2026-11-23 · closes R3.2, R14.1, R14.8 · checks N1.5 · decisions D90, D91, D93, D96–D99 (and the updater's U18) · blocked by: none · status `✅`_

## Problem Statement

Name search is built but not usable: `GET /api/v1/names?q=田中` returns 500, because the
database functions it calls do not exist yet. The service has no integration test, although
D93 and N1.5 require one per module, so nothing proves that vocabulary, kanji or names work
against real Postgres and Elasticsearch except a manual check. Nothing runs the tests
automatically. The session after this one builds example sentences, and its "sentences for a
word" search (R4.2) has nothing it can query efficiently: the sentence's index words are
stored as one unsplit string, both in Postgres and as a single ES keyword.

## Solution

The updater gets the X5 migration (trigram extension, two text functions, two trigram
indexes on `name_entry`), so name search works and is fast on the full load. The updater's
tatoeba spoke gets X12: it parses each sentence's index words and writes two keyword arrays,
`headwords` and `exampleFor`, to the `example-sentence` document. The dictionary service gets
a shared integration-test setup that starts the whole app against Postgres and Elasticsearch
containers filled with the seed data, one integration test for each built module (names,
vocabulary, kanji), and a CI workflow that runs them on every push. After this, R3.2 is
checked on seed data and R4 can start with nothing blocking it.

## User Stories

1. As an API consumer, I want `GET /api/v1/names?q=田中` to return 200 with 田中 (5543705) first, so that a name search page works.
2. As an API consumer, I want a name search by kana reading (たなか) to find the name, so that learners who can't read the kanji can still find it.
3. As an API consumer, I want a name search by English translation (tanaka, any case) to find the name, so that English-first users can look names up.
4. As an API consumer, I want an exact match to rank before a prefix match, and a prefix match before a later translation word that starts with the query, so that the best hit is on top (D90).
5. As an API consumer, I want retired names never to appear in name search, so that search shows only current data (D76).
6. As an API consumer, I want a name search on the full load to answer in tens of milliseconds, so that search-as-you-type is possible (N1.1).
7. As an API consumer, I want a two-character query like 田中 to use the trigram index, so that short Japanese names are fast too.
8. As the updater, I want the X5 objects added by a new Flyway migration, so that the schema stays owned by the updater (D3, D91, U13).
9. As a developer of the updater, I want a test that proves the two X5 functions exist and find a name after a JMnedict run, so that a broken migration fails the build.
10. As a developer of the dictionary service, I want the read-only role to be able to call the X5 functions, so that name search works under D23.
11. As the tatoeba spoke, I want to parse each index-word token into its headword, so that the service can search sentences by word (D97).
12. As the tatoeba spoke, I want to strip `(reading)`, `[nn]` sense numbers, `{form}` surface forms and the `~` marker from each token, so that `其の[01]{その}` becomes `其の` and `猫(ねこ)[01]` becomes `猫`.
13. As the tatoeba spoke, I want `headwords` in token order with duplicates dropped, so that a sentence that uses 魚 twice lists it once.
14. As the tatoeba spoke, I want `exampleFor` to hold the headwords of tokens marked `~`, so that the service can rank Tatoeba's checked good examples first.
15. As the tatoeba spoke, I want to keep `indexWords` unchanged and add no Postgres column, so that existing readers and the schema are not affected.
16. As a developer of the updater, I want the token cases covered by the parser's unit test, so that each odd format is checked on its own.
17. As a developer of the updater, I want the tatoeba module test to show the two arrays on the indexed document, so that the parser output reaches ES.
18. As a developer of the dictionary service, I want the service's copy of the `example-sentence` mapping to have the two new keyword fields, so that the seed stack matches the updater's index.
19. As a developer, I want the full-load snapshot migrated in place (Flyway applies only V5, then the tatoeba feed is re-run), so that I don't wait 16 minutes for a full load.
20. As a developer, I want the snapshot saved again as `full` after X5 and X12, so that later sessions restore data that matches the schema.
21. As a developer, I want a seed sentence that marks 食べる with `~`, taken from the full load, so that R4.2's ordering can be tested on seed data (D59).
22. As a developer, I want the schema and seed files regenerated after X5 and X12, so that seed mode matches the full load.
23. As a developer, I want one shared integration-test setup that starts the app against Postgres and ES containers, so that each module's test is short.
24. As a developer, I want the containers loaded from the same `docker/` init and seed files as the compose stack, so that seed data has one source.
25. As a developer, I want the containers started once and shared by every integration test, so that the suite stays fast.
26. As a developer, I want the integration tests to connect as the read-only role, so that they prove the app works with production's permissions.
27. As a developer, I want a names integration test that checks R3.1 and R3.2's acceptance criteria over HTTP, so that R3 becomes ✅.
28. As a developer, I want a vocabulary integration test that checks R1.1–R1.3's acceptance criteria, so that R1's ✅ is backed by an automated test.
29. As a developer, I want a kanji integration test that checks R2.1–R2.4's acceptance criteria, so that R2's ✅ is backed by an automated test.
30. As a developer, I want the integration tests to go through the real security chains, so that a chain that blocks a public read fails the test.
31. As a developer, I want `./mvnw test` to stay free of Docker, so that controller tests still run anywhere (N1.4).
32. As a developer, I want `./mvnw verify` to run the integration tests, so that one command checks everything.
33. As a developer, I want a GitHub Actions workflow that runs `./mvnw verify` on every push and pull request, so that a broken module is caught without someone remembering to run it.
34. As a returning developer, I want the updater committed before this repo, so that this repo never calls functions that don't exist yet (D96).
35. As a developer without Docker, I want to write the code and controller-level changes first and mark them 🔵, so that the Docker steps can follow on another machine.

## Implementation Decisions

- **Updater, X5:** a new migration, V5, adds the `pg_trgm` extension, the two IMMUTABLE functions `name_entry_jp_text(kanji, readings)` and `name_entry_en_text(translations)`, and their two GIN trigram indexes, word for word as the X5 spec in the updater's PLAN.md gives them. Applied migrations are not touched (U13).
- **Updater, X12:** the tatoeba parser derives the headword of each index-word token by removing a `(reading)`, a `[nn]` sense number, a `{form}` surface form and a trailing `~`. The ES document `example-sentence` gets two keyword arrays: `headwords` (token order, duplicates dropped) and `exampleFor` (headwords of the `~` tokens, same rules). `indexWords` and the `example_sentence` table stay as they are. Only the tatoeba feed needs a re-run.
- **Dictionary service, names:** the code is unchanged. The name search queries already call the X5 functions (D91). They work once the migration exists and `schema.sql` is regenerated.
- **Dictionary service, ES mapping:** the hand-kept mapping copy for `example-sentence` gets `headwords` and `exampleFor` as keyword fields. The `sentences` module's document copy gets the fields when R4 is built, not now (D2).
- **Integration-test setup:** one abstract base class in the test sources boots the full application with MockMvc. It starts one Postgres 16 container and one ES 9.x container (D57) once per JVM and shares them with every subclass. Postgres runs the compose stack's init scripts and seed files, including the read-only role, and the app connects as that role. ES gets the stack's mappings and bulk seed files. Images and versions match the compose file.
- **Integration tests:** one class per module, named `<Module>ModuleIT`. Each one checks its requirement rows' acceptance criteria through HTTP endpoints.
- **Build:** the Testcontainers dependencies (Postgres, Elasticsearch, JUnit) are added to the test scope. The Failsafe plugin runs `*IT` classes during `verify`. Surefire keeps running only the existing tests.
- **CI:** one GitHub Actions workflow on push and pull request. It sets up JDK 25 and runs `./mvnw verify` on a runner that has Docker. Nothing gets deployed (O4).
- **Seed:** one more full-load sentence id goes into the seed generator's sentence list: a sentence that marks 食べる with `~` and that sorts ahead of 170682 and 207310 under D97. Schema and seed are regenerated after X5 and X12 reach the full load.
- **Data steps:** restore `full`, start the updater against it as the owner so Flyway applies V5, run the tatoeba feed, save the snapshot as `full` again. This is a one-off, so it isn't added to the README.
- **Commit order:** the updater first, then this repo (D96, U18).

## Testing Decisions

- **A good test** checks only external behavior: an HTTP response here, rows and ES documents after a feed run in the updater, parser output for an input line. It does not check private methods, query text or catalog tables.
- **Seams:** three, all approved.
  1. **Dictionary service, HTTP:** the new shared setup, full app plus seed containers. `NamesModuleIT`, `VocabularyModuleIT` and `KanjiModuleIT` call the endpoints.
  2. **Updater, module tests:** the existing `IntegrationTest` base, which runs a feed against a fixture file. `JmnedictModuleIT` gets a check that a query through the two X5 functions finds the fixture name. `TatoebaModuleIT` gets a check that the indexed document has the expected `headwords` and `exampleFor`.
  3. **Updater, parser test:** the existing `TatoebaParserTest` gets the token cases `其の[01]{その}`, `猫(ねこ)[01]`, `食べる{食べない}`, a `~` token, and a repeated word.
- **What each service test checks:** the acceptance criteria of the rows it covers.
  - Names: 5543705 returns 200, an unknown id returns 404, `q=田中` returns 5543705 first, and `q=Tanaka` and `q=たなか` find it.
  - Vocabulary: 1358280 returns 食べる with senses in order, `q=日本` ranks 日本 first, `page=600&size=20` returns 400.
  - Kanji: 猫 has stroke paths, ⺉ returns a bare row, 化 + 木 returns 休 then 体, `strokes=11&joyo=true` returns only those, and the radicals response is grouped by stroke count.
- **Prior art:**
  - The updater's `support/IntegrationTest` (shared containers, `@ServiceConnection`, one cached context) is the model for the new base class.
  - The updater's module ITs and `SenseListOrderMigrationIT` are the model for checking a migration.
  - This repo's `*ControllerTests` show how the real security configs are imported.
- **Status rules:**
  - Code written without Docker makes R3.2 and R14.1 🔵 and R14.8 🔵.
  - A green `./mvnw verify` on seed data makes R3.2 ✅.
  - X5 measured 3–40 ms on the full load makes R14.1 ✅.
  - The new arrays present on the full load make R14.8 ✅.
  - N1.5 is fully met once every built module has an IT and CI is green.

## Out of Scope

- The sentences endpoints R4.1–R4.4 and the service's sentence document fields. They are the session after this one.
- R4.5 (sentence segments), which needs parsing (R6).
- R1.5 (words using this kanji).
- X2 (kuromoji and ICU analyzers), X3, X6, X10.
- Integration tests for modules that are not built yet (sentences, search, lists, normalization, parsing).
- Deployment, a hosted ES, rate limits and observability (O4).
- Performance testing beyond the X5 timing check (N1.1's 1,000-query run).
- Changes to the compose stack's ports or modes.

## Further Notes

- This session had no Docker, so the Docker steps (snapshot, feed re-run, seed regeneration, `./mvnw verify`) need a machine with Docker.
- PLAN.md is at 8,017 of its 8 KB budget. Trim it before adding to it.
- The seed's ES documents carry the updater's `_class` value. If the new arrays are missing from the regenerated seed, the tatoeba re-run did not reach the snapshot.
- Docker session steps (from the old PLAN.md, D100), done in order on a Docker machine. Until step 3, name search returns 500 and CI is red.
  1. Updater: `./mvnw verify` (X5 and X12 ITs never ran).
  2. `sh docker/snapshot.sh restore full`, start the updater on it as the owner (Flyway applies only V5), put the `headwords`/`exampleFor` keyword mapping on the existing index (updater CONTEXT.md), re-run the `tatoeba` feed, time name search (R14.1), `snapshot.sh save` as `full`.
  3. Add a full-load sentence that marks 食べる with `~` to `SENTENCES` in `generate-seed.py`, regenerate schema and seed, `docker compose down -v && docker compose up -d` (R4.2's order).
  4. Here: `./mvnw verify`, then push for CI. Closes R3.2, R14.1, R14.8, N1.5.
