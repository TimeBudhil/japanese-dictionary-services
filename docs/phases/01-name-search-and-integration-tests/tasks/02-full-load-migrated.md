# 02: Full load migrated in place

**What to build:** Bring the saved full-load snapshot up to the new schema without a 16-minute reload. Restore the `full` snapshot, then start the updater on it as the owner so Flyway applies only V5. Put the `headwords` and `exampleFor` keyword mapping on the existing `example-sentence` index, re-run the tatoeba feed, time name search, and save the snapshot as `full` again. This is a one-off, so it isn't added to the README.

**Blocked by:** 01

**Covers:** R14.1, R14.8 [full load]

**Status:** `🟡` in progress (branch `phase/01-name-search-and-integration-tests-t02`)

- [x] Flyway's history on the fresh full load shows V1–V5 applied, all successful.
- [x] The tatoeba feed completes, and full-load `example-sentence` documents carry `headwords` and `exampleFor` (both keyword fields in the index mapping).
- [x] R14.1's criterion holds: a name search (for example 田中, たなか, tanaka) takes 3–40 ms on the full load.
- [x] A two-character query such as 田中 uses a trigram index.
- [x] The snapshot is saved as `full`, and restoring it shows the V5 objects and the new arrays.

The fresh load replaced restore-and-migrate by the user's choice, because no `full` snapshot existed on this machine.
Fix made on the way: `docker/postgres/init/01-seed-data.sh` is now executable, because Postgres init failed with "bad interpreter: Permission denied" on this Docker.
Measured with EXPLAIN (ANALYZE) as `dictionary_reader` on the service's name-search SQL: 田中 1.5–1.8 ms (Bitmap Index Scan on `name_entry_jp_text_idx`), たなか 1.5–1.6 ms, tanaka 3.2–3.4 ms (`name_entry_en_text_idx`); all under the 40 ms ceiling.
The `example-sentence` mapping with both keyword fields was already on the index when the updater started (created by the compose ES init), so the updater did not add it.
