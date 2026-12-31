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
| `metiers_actions_sports.txt` | Professions, sports, board games, hobbies & concrete mimeable everyday actions | 359 |
| `objets_quotidien.txt` | Mime-first everyday objects (verbified actions + unmistakable concrete nouns): kitchen, bathroom, house/garden, clothing/accessories, tools, tech/office, toys & sports gear | 235 |
| `cinema_series_fictions.txt` | Movies, TV series, Disney/Pixar/DreamWorks, anime/manga, comics/BD, superheroes, video games, fairy tales & fictional characters passing the 10-second silent mime test | 169 |
| `lieux_nourriture_culture.txt` | Mega-visual landmarks, countries/places, verbified foods/drinks & distinct nouns, instruments, music styles, vehicles & holidays | 148 |
| `animaux_nature.txt` | Distinct mammals, birds, sea life, reptiles, insects, dinosaurs, mythical creatures, plants, landscapes, weather & space (look-alike groups collapsed) | 124 |
| `personnalites.txt` | Iconic historical figures, artists, musicians, actors, athletes, scientists & TV/web icons with instant signature gestures/poses | 86 |
| **Total** | **Deduplicated (case-, accent- & ligature-insensitive)** | **1,121** |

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
  `w_0001`..`w_1121`.
- Curated with a **mime-first overhaul** for ~26-year-old French party-game
  players (verbified everyday objects/foods, look-alike species/dishes/jobs
  collapsed, zero cross-file `noun` vs `verb + noun` collisions, 10-second
  silent mime test for fictions & personalities).

## Rebuilding & Auditing

```powershell
python tools/wordbank/build_wordbank.py --verify
```

Re-running `build_wordbank.py` produces a byte-for-byte identical JSON file
(verified SHA-256: `30f907ee6def39dc3cedcf5fc577acff36d27fb8f2773703721d469699cef178`).
