# Word Bank Sources & License Provenance

All entries bundled in `app/src/main/assets/words_fr.json` are generated
deterministically by `tools/wordbank/build_wordbank.py` (Python 3.12 stdlib
only) from **original curated French seed packs** committed directly under
`tools/wordbank/seeds/`.

## License Compliance

- **Repository license:** MIT License (`LICENSE`).
- **External corpora ingested:** None. Zero CC-BY-SA, GPL, LGPL, or
  restrictive dictionary corpora are included or downloaded.
- All card entries are short, factual, common-culture names, objects,
  animals, professions, places, dishes, and everyday mimeable actions
  authored specifically for this project.

## Seed Packs (`tools/wordbank/seeds/`)

| File | Category | Unique Kept Entries |
| --- | --- | ---: |
| `metiers_actions_sports.txt` | Professions, sports, board games, hobbies & concrete mimeable everyday actions | 471 |
| `objets_quotidien.txt` | Concrete everyday objects: kitchen, bathroom, house/furniture, clothing/accessories, tools, tech/office, toys, camping & sports gear | 387 |
| `lieux_nourriture_culture.txt` | French & world landmarks, cities/countries/places, dishes, desserts, fruits/veggies, drinks, instruments, music styles, vehicles & holidays | 367 |
| `cinema_series_fictions.txt` | Movies, TV series, Disney/Pixar/DreamWorks, anime/manga, comics/BD, superheroes, video games, fairy tales & fictional characters | 350 |
| `animaux_nature.txt` | Mammals, birds, sea life, reptiles, insects, dinosaurs, mythical creatures, trees, flowers, plants, landscapes, weather & space | 237 |
| `personnalites.txt` | Iconic historical figures, artists, musicians, actors, directors, athletes, scientists, writers, TV & web icons | 220 |
| **Total** | **Deduplicated (case-, accent- & ligature-insensitive)** | **2,032** |

## Quality & Determinism Rules

- Unicode `NFC` display normalization; straight ASCII apostrophes (`'`);
  collapsed internal whitespace; trimmed ends.
- Deduplication and sorting fold French ligatures (`œ`/`Œ -> oe`, `æ`/`Æ -> ae`)
  before `NFD` decomposition, strip combining marks, case-fold, and collapse
  whitespace.
- Hard length bounds: `2..32` characters.
- No control characters, no profanity blocklist tokens (with explicit
  safe-phrase allowlist for harmless French terms `"chili con carne"` and
  `"pique-nique"`), and no abstract bureaucratic terms.
- Deterministic sort by `(normalized_key, display_text)` with sequential IDs
  `w_0001`..`w_2032`.
- Curated specifically for ~26-year-old French party-game players (9/12 instant
  recognition + Round 3 mimeability; zero FR/EN duplicates or cut-off phrases).

## Rebuilding & Auditing

```powershell
python tools/wordbank/build_wordbank.py --verify
```

Re-running `build_wordbank.py` produces a byte-for-byte identical JSON file
(verified SHA-256: `28f0e16ecbd288ef9551d81c5216d56f624e7030342cbe5135e4d63d084c7da6`).
