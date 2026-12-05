# 04: Service verify and CI green

**What to build:** Run this repo's integration tests against the regenerated seed data and get CI green. The integration-test setup, the three module ITs and the CI workflow are already written; this task runs them, fixes what fails, pushes, and confirms that the GitHub Actions run passes. After it passes, update the status tags of R3.2, R14.1, R14.8 and N1.5 to match what was checked.

**Blocked by:** 03

**Covers:** R3.2, N1.5

**Status:** `🟡` in progress (branch `phase/01-name-search-and-integration-tests-t04`)

- [ ] `./mvnw test` stays green with no Docker needed (N1.4).
- [ ] `./mvnw verify` locally runs NamesModuleIT, VocabularyModuleIT and KanjiModuleIT, all green.
- [ ] R3.2's criterion holds: NamesModuleIT shows `q=田中` returning 5543705 first on seed data, and `q=Tanaka` and `q=たなか` find it.
- [ ] The integration tests connect as the read-only role and go through the real security chains.
- [ ] N1.5's criterion holds: the GitHub Actions run of `./mvnw verify` is green on the pushed branch.
