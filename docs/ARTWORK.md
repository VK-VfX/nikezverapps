# Artwork provenance

| Artwork | Where | How it was made |
|---|---|---|
| App icons (Purrcast, Maps and Cats, Zamoled launcher icons) and the profile picture | `docs/icons/`, each app's `res/` | Generated with Google Gemini by the owner (confirmed by the owner 2026-11-17 for the app icons; the profile picture is not confirmed, add it here when known). Zamoled's launcher icon is also written out as vector paths in `zamoled/app/src/main/res/drawable/ic_launcher_foreground.xml`. |
| Cat artwork inside the apps | `mapsandcats/assets/cats`, hero cats | Google Noto Emoji (Apache-2.0) via svgmoji (MIT). |
| Hero cat (mask, cape, collar, faces) | `trio-art/hero-cats/build.py` | Drawn in code by the project on top of the Noto cat head. Looks 0-4 are the colour masks. Festive 2026 looks: 5 claus (season), 6 doom (Doomsday Week), 7 santa (Christmas Week), nine emotions each, same method. |
| Santa trio (plain Noto cat, Santa cat, Santa Claus) | `trio-art/santa/` | Noto cat faces and the Noto Santa Claus (U+1F385) from svgmoji, Apache-2.0 / MIT (owner-approved exception to cats-only, Christmas Week only). The hat, beard and coat of the Santa cat are drawn by the project in `build.py`. Credits in `NOTICE.md` and `trio-art/santa/NOTICE.txt`. |
| Night Photos | Zamoled `assets/photos` | Unsplash photographers, credited in `CREDITS.txt`. |

Notes for the owner (not legal advice):
- Gemini's terms let you use what you generate, including in apps. Whether purely AI-generated images carry copyright is unsettled in many countries (the US Copyright Office says no unless a person adds creative work), so you may not be able to stop others copying the icons. A hand-edited version or an icon drawn by you would be stronger.
- Do not use an icon that looks like a real brand's logo. Check each generated icon once against that.
- Keep the prompt and date of generation for each icon if you can; it helps if anyone asks where they came from.
