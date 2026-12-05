# 01: Updater ITs green

**What to build:** On a machine with Docker, run the updater's full test suite, which includes the integration tests. The X5 and X12 code is already written and merged but its integration tests have never run. A green run proves the V5 migration's two name-search functions find the JMnedict fixture name, and that the tatoeba feed writes `headwords` and `exampleFor` to the indexed `example-sentence` document. Fix anything that fails in the updater and commit it there first (D96).

**Blocked by:** None (can start immediately)

**Covers:** R14.1 [migration IT], R14.8 [parser and module IT]

**Status:** `🟡` in progress (branch `phase/01-name-search-and-integration-tests-t01`)

- [ ] The updater's `./mvnw verify` is green.
- [ ] The JMnedict module IT finds the fixture name through both X5 functions.
- [ ] The tatoeba module IT shows the expected `headwords` and `exampleFor` on the indexed document.
- [ ] The parser test's token cases (reading, sense number, surface form, `~`, repeated word) pass.
