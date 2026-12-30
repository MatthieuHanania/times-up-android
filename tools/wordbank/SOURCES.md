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
| `personnalites.txt` | Famous historical figures, artists, musicians, actors, directors, athletes, scientists, writers, TV & web icons | 1,083 |
| `cinema_series_fictions.txt` | Movies, TV series, Disney/Pixar/DreamWorks, anime/manga, comics/BD, superheroes, video games, fairy tales & fictional characters | 1,052 |
| `lieux_nourriture_culture.txt` | French & world landmarks, cities/countries/places, dishes, desserts, fruits/veggies, drinks, instruments, music styles, vehicles & holidays | 869 |
| `objets_quotidien.txt` | Concrete everyday objects: kitchen, bathroom, house/furniture, clothing/accessories, tools, tech/office, toys, camping & sports gear | 764 |
| `animaux_nature.txt` | Mammals, birds, sea life, reptiles, insects, dinosaurs, mythical creatures, trees, flowers, plants, landscapes, weather & space | 741 |
| `metiers_actions_sports.txt` | Professions, sports, board games, hobbies & concrete mimeable everyday actions | 668 |
| **Total** | **Deduplicated (case- & accent-insensitive)** | **5,177** |

## Quality & Determinism Rules

- Unicode `NFC` display normalization; straight ASCII apostrophes (`'`);
  collapsed internal whitespace; trimmed ends.
- Deduplication uses `NFD` decomposition with combining marks stripped,
  case-folded, and whitespace-collapsed.
- Hard length bounds: `2..32` characters.
- No control characters, no profanity blocklist tokens (with explicit
  safe-phrase allowlist for harmless French terms `"chili con carne"` and
  `"pique-nique"`), and no abstract bureaucratic terms.
- Deterministic sort by `(normalized_key, display_text)` with sequential IDs
  `w_0001`..`w_5177`.

## Rebuilding & Auditing

```powershell
python tools/wordbank/build_wordbank.py --verify
```

Re-running `build_wordbank.py` produces a byte-for-byte identical JSON file
(verified SHA-256: `9635494d506cf9ed779154c1b3ab6979741961c709b71bc5f52fbf7649139f85`).
