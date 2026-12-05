# 03: Seed regenerated with the good-example sentence

**What to build:** Make seed mode match the migrated full load. From the full load, pick a sentence that marks 食べる with `~` and that sorts ahead of 170682 and 207310 under D97's order, then add its id to the seed generator's sentence list (D59). Regenerate the schema and seed files, then rebuild the compose stack from scratch in seed mode.

**Blocked by:** 02

**Covers:** R14.8 [seed criterion], R3.2 [seed stack]

**Status:** `🟡` in progress (branch `phase/01-name-search-and-integration-tests-t03`)

- [x] The chosen sentence's `exampleFor` contains 食べる on the full load, and it sorts ahead of 170682 and 207310 under D97.
- [x] The regenerated schema file contains the two X5 functions and their trigram indexes.
- [x] R14.8's criterion holds: seed sentence 170682 has `headwords` 最近, 猫, は, 鼠, を, 食べる.
- [x] After the stack is rebuilt in seed mode, `GET /api/v1/names?q=田中` returns 200 with 5543705 first.

Chosen sentence: 193344 "もっと果物を食べるべきです。" (exampleFor 食べる; only 81964 also has it on the full load; 193344 is shorter).
