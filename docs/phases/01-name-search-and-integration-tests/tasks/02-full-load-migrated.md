# 02: Full load migrated in place

**What to build:** Bring the saved full-load snapshot up to the new schema without a 16-minute reload. Restore the `full` snapshot, then start the updater on it as the owner so Flyway applies only V5. Put the `headwords` and `exampleFor` keyword mapping on the existing `example-sentence` index, re-run the tatoeba feed, time name search, and save the snapshot as `full` again. This is a one-off, so it isn't added to the README.

**Blocked by:** 01

**Covers:** R14.1, R14.8 [full load]

**Status:** `🟡` in progress (branch `phase/01-name-search-and-integration-tests-t02`)

- [ ] Flyway's history on the restored snapshot shows V5 applied, and no other migration re-ran.
- [ ] The tatoeba feed re-run completes, and full-load `example-sentence` documents carry `headwords` and `exampleFor`.
- [ ] R14.1's criterion holds: a name search (for example 田中, たなか, tanaka) takes 3–40 ms on the full load.
- [ ] A two-character query such as 田中 uses a trigram index.
- [ ] The snapshot is saved again as `full`, and restoring it shows the V5 objects and the new arrays.
