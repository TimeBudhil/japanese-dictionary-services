# japanese-dictionary-services: Glossary

_Last updated: 2026-11-26_

## Terms

| Term | Meaning | Avoid |
|---|---|---|
| bare row | A `kanji` row with only KanjiVG stroke paths (radical forms such as ⺉); `codepoint IS NULL` identifies them | |
| candidate | A hit a module returns to `search` before ranking | |
| Dictionary service | This repo: the read-only dictionary API, a Spring Modulith monolith; writes nothing, reads Postgres + ES | |
| ent_seq | JMdict / JMnedict entry id; primary key of vocab and names | |
| feed / spoke | Updater terms: one tracked upstream file / the module importing one source | |
| Front-end | Future web UI (React SPA on S3 + CloudFront); keeps user lists, history and import/export on the device | |
| full load / snapshot | All feeds imported (~16 min) / its saved volumes (restore ~30 s) | |
| headwords / exampleFor | X12's keyword arrays on `example-sentence`: each index word's headword / those marked `~` (Tatoeba's checked good example) | |
| index words | `example_sentence.index_words`: a space-separated list of headwords, a loose link to vocab with no foreign key | |
| `kanji` (module) | Kanji, radicals, radical search (Postgres only) | |
| keb / reb | JMdict kanji writing / kana reading | |
| `lists` (module) | Premade read-only lists, and word of the day | |
| match tier | Ranking class: exact > deinflected > prefix > partial | |
| `names` (module) | Names, search by kanji, reading or translation (Postgres only) | |
| `normalization` (module) | Romaji → kana, era years, numerals | |
| old JLPT | `kanji.jlpt`: the old 1–4 scale, `oldJlpt` in the API | |
| `parsing` (module) | Input type, deinflection, sentence splitting | |
| RADKFILE stand-in | A radical written as a kanji containing it (犯 for 犭); returned as stored | |
| retired entry | Gone upstream; row kept, ES document deleted | |
| `search` (module) | Orchestrator: normalize, parse, call modules, rank | |
| seed / empty mode | How the dev stack starts: small seed data, or empty for a full load | |
| sense / gloss | One meaning of an entry / one English translation in it | |
| `sentences` (module) | Example sentences (Postgres + ES) | |
| Updater | `japanese-dictionary-updater-component`: scheduled import of upstream dictionary files; the only writer of Postgres + ES | |
| User service | Future, Stretch: learner accounts (Cognito) and syncing lists across devices (D94) | |
| `vocabulary` (module) | Vocab details (Postgres) + search candidates (ES); the template other modules copy | |
