# Festive 2026 assets (made by the art step)

Source and build: hero cats `trio-art/hero-cats/build.py` + `export.py` (+ `check.py`), Santa art `trio-art/santa/build.py`. Zamoled gets no new art: its hero looks stay 0 to 4 (`LOOKS = 5`) and it has no Santa art.
All art is transparent PNG (palette, no dithering) or SVG, black-background safe. Credits: Noto Emoji (Apache-2.0) via svgmoji (MIT), see `NOTICE.md`.

## Naming rules
- Hero cat: Purrcast `cat_hero_<mood>_<look>.png` (loaded as `hero_<mood>_<look>`), Maps and Cats `assets/hero/hero-<mood>-<look>.svg`. Moods: smile, grin, smirk, confident, angry, shocked, sad, scared, loaf. Looks: 5 = claus, 6 = doom, 7 = santa. The app's look count goes from 5 to 8; the festive phase picks the look (5 season/afterglow, 6 doomsday, 7 christmas) instead of the random one.
- Purrcast Santa art (256 px high, loaded as `trio_<mood>` etc., so the file is `cat_<name>.png`): `cat_trio_<mood>`, `cat_pair_<mood>`, `cat_santacat_<mood>`, `cat_santa`. `<mood>` is the weather cat from `Glyphs.catFor`: smile, grin, smirk, kiss, plain, pout, cry, weary, love, joy, black (night cat, the MOON glyph; the Santa cat is the black cat in a hat and scarf), plus `day` (Christmas Day, Fri 25: heart-eyes cat, kissing Santa cat, Santa). Faces for `walk` (PIN) are not drawn: use `plain`.
- Maps and Cats Santa art: same names without the `cat_` prefix and with hyphens: `assets/santa/santa.png`, `santacat-<mood>.png`, `trio-day|plain.png`, `pair-day|plain.png`.
- Sizes: trio 372:140 (about 681x256), pair 248:140 (about 453x256), santa cat 128:140 (about 234x256), Santa 128:128 (256x256), all 256 px high. Notification large icons are square: fit the pair or trio inside, or use `cat_santacat_<mood>`. A 512 px high set lives in `trio-art/santa/png/512/` (not shipped; copy it if a hero card needs it).

## Added size
- hero PNG Purrcast: 780 KB
- hero SVG M&C: 178 KB
- Santa PNG Purrcast: 491 KB
- Santa PNG M&C: 171 KB
- Purrcast total: 1271 KB; Maps and Cats total: 349 KB

## Maps and Cats: lists to extend (not edited here)
- `mapsandcats/sw.js` SHELL: the hero line must cover looks 0 to 7: change `[0, 1, 2, 3, 4]` to `[0, 1, 2, 3, 4, 5, 6, 7]` (27 new files `assets/hero/hero-<mood>-<5|6|7>.svg`). Add the Santa art (only if the app uses it offline): `assets/santa/santa.png`, `assets/santa/santacat-{smile,grin,smirk,kiss,plain,pout,cry,weary,love,joy,black,day}.png`, `assets/santa/trio-{day,plain}.png`, `assets/santa/pair-{day,plain}.png`.
- `app.js` picks `Math.random() * 5` and `% 5` for the look: needs 8 (and the festive phase look).
- `mapsandcats/android/app/build.gradle.kts` copies `assets/**` from the web folder, so the Android shell needs no list change.
- Purrcast: `Glyphs.HERO_LOOKS` 5 to 8; Android resources are found by name, no list.

## Every new file
| Path | Size | Bytes | Purpose | Loaded by |
|---|---|---|---|---|
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_smile_5.png` | 512x512 | 31290 | hero cat look 5 claus (season), mood smile | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_grin_5.png` | 512x512 | 31701 | hero cat look 5 claus (season), mood grin | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_smirk_5.png` | 512x512 | 30827 | hero cat look 5 claus (season), mood smirk | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_confident_5.png` | 512x512 | 30699 | hero cat look 5 claus (season), mood confident | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_angry_5.png` | 512x512 | 32336 | hero cat look 5 claus (season), mood angry | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_shocked_5.png` | 512x512 | 32534 | hero cat look 5 claus (season), mood shocked | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_sad_5.png` | 512x512 | 32711 | hero cat look 5 claus (season), mood sad | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_scared_5.png` | 512x512 | 32047 | hero cat look 5 claus (season), mood scared | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_loaf_5.png` | 512x512 | 30212 | hero cat look 5 claus (season), mood loaf | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_smile_6.png` | 512x512 | 27415 | hero cat look 6 doom (Doomsday Week), mood smile | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_grin_6.png` | 512x512 | 27767 | hero cat look 6 doom (Doomsday Week), mood grin | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_smirk_6.png` | 512x512 | 26753 | hero cat look 6 doom (Doomsday Week), mood smirk | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_confident_6.png` | 512x512 | 26891 | hero cat look 6 doom (Doomsday Week), mood confident | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_angry_6.png` | 512x512 | 28293 | hero cat look 6 doom (Doomsday Week), mood angry | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_shocked_6.png` | 512x512 | 28505 | hero cat look 6 doom (Doomsday Week), mood shocked | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_sad_6.png` | 512x512 | 29355 | hero cat look 6 doom (Doomsday Week), mood sad | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_scared_6.png` | 512x512 | 28079 | hero cat look 6 doom (Doomsday Week), mood scared | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_loaf_6.png` | 512x512 | 26967 | hero cat look 6 doom (Doomsday Week), mood loaf | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_smile_7.png` | 512x512 | 29496 | hero cat look 7 santa (Christmas Week), mood smile | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_grin_7.png` | 512x512 | 30111 | hero cat look 7 santa (Christmas Week), mood grin | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_smirk_7.png` | 512x512 | 28971 | hero cat look 7 santa (Christmas Week), mood smirk | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_confident_7.png` | 512x512 | 28698 | hero cat look 7 santa (Christmas Week), mood confident | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_angry_7.png` | 512x512 | 30096 | hero cat look 7 santa (Christmas Week), mood angry | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_shocked_7.png` | 512x512 | 30684 | hero cat look 7 santa (Christmas Week), mood shocked | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_sad_7.png` | 512x512 | 30653 | hero cat look 7 santa (Christmas Week), mood sad | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_scared_7.png` | 512x512 | 29901 | hero cat look 7 santa (Christmas Week), mood scared | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_hero_loaf_7.png` | 512x512 | 25572 | hero cat look 7 santa (Christmas Week), mood loaf | Purrcast (`hero_<mood>_<look>` via `emojiBitmap`, `HERO_LOOKS` 5 to 8) |
| `mapsandcats/assets/hero/hero-smile-5.svg` | vector 512 viewBox | 7493 | hero cat look 5 claus (season), mood smile | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-grin-5.svg` | vector 512 viewBox | 8254 | hero cat look 5 claus (season), mood grin | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-smirk-5.svg` | vector 512 viewBox | 7301 | hero cat look 5 claus (season), mood smirk | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-confident-5.svg` | vector 512 viewBox | 7471 | hero cat look 5 claus (season), mood confident | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-angry-5.svg` | vector 512 viewBox | 7378 | hero cat look 5 claus (season), mood angry | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-shocked-5.svg` | vector 512 viewBox | 7376 | hero cat look 5 claus (season), mood shocked | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-sad-5.svg` | vector 512 viewBox | 8172 | hero cat look 5 claus (season), mood sad | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-scared-5.svg` | vector 512 viewBox | 7924 | hero cat look 5 claus (season), mood scared | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-loaf-5.svg` | vector 512 viewBox | 7900 | hero cat look 5 claus (season), mood loaf | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-smile-6.svg` | vector 512 viewBox | 6185 | hero cat look 6 doom (Doomsday Week), mood smile | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-grin-6.svg` | vector 512 viewBox | 7086 | hero cat look 6 doom (Doomsday Week), mood grin | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-smirk-6.svg` | vector 512 viewBox | 6127 | hero cat look 6 doom (Doomsday Week), mood smirk | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-confident-6.svg` | vector 512 viewBox | 6300 | hero cat look 6 doom (Doomsday Week), mood confident | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-angry-6.svg` | vector 512 viewBox | 6201 | hero cat look 6 doom (Doomsday Week), mood angry | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-shocked-6.svg` | vector 512 viewBox | 6196 | hero cat look 6 doom (Doomsday Week), mood shocked | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-sad-6.svg` | vector 512 viewBox | 6995 | hero cat look 6 doom (Doomsday Week), mood sad | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-scared-6.svg` | vector 512 viewBox | 6747 | hero cat look 6 doom (Doomsday Week), mood scared | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-loaf-6.svg` | vector 512 viewBox | 6873 | hero cat look 6 doom (Doomsday Week), mood loaf | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-smile-7.svg` | vector 512 viewBox | 5553 | hero cat look 7 santa (Christmas Week), mood smile | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-grin-7.svg` | vector 512 viewBox | 6679 | hero cat look 7 santa (Christmas Week), mood grin | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-smirk-7.svg` | vector 512 viewBox | 5936 | hero cat look 7 santa (Christmas Week), mood smirk | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-confident-7.svg` | vector 512 viewBox | 5679 | hero cat look 7 santa (Christmas Week), mood confident | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-angry-7.svg` | vector 512 viewBox | 5886 | hero cat look 7 santa (Christmas Week), mood angry | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-shocked-7.svg` | vector 512 viewBox | 5587 | hero cat look 7 santa (Christmas Week), mood shocked | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-sad-7.svg` | vector 512 viewBox | 6643 | hero cat look 7 santa (Christmas Week), mood sad | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-scared-7.svg` | vector 512 viewBox | 6235 | hero cat look 7 santa (Christmas Week), mood scared | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `mapsandcats/assets/hero/hero-loaf-7.svg` | vector 512 viewBox | 5721 | hero cat look 7 santa (Christmas Week), mood loaf | Maps and Cats (`app.js`, sw.js precache; Android shell copies `assets/**`) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_black.png` | 454x256 | 11569 | plain cat and Santa cat (black) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_cry.png` | 454x256 | 14564 | plain cat and Santa cat (cry) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_day.png` | 454x256 | 14913 | plain cat and Santa cat (day) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_grin.png` | 454x256 | 13787 | plain cat and Santa cat (grin) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_joy.png` | 454x256 | 14975 | plain cat and Santa cat (joy) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_kiss.png` | 454x256 | 13873 | plain cat and Santa cat (kiss) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_love.png` | 454x256 | 15193 | plain cat and Santa cat (love) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_plain.png` | 454x256 | 13184 | plain cat and Santa cat (plain) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_pout.png` | 454x256 | 13869 | plain cat and Santa cat (pout) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_smile.png` | 454x256 | 14006 | plain cat and Santa cat (smile) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_smirk.png` | 454x256 | 13683 | plain cat and Santa cat (smirk) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_pair_weary.png` | 454x256 | 14958 | plain cat and Santa cat (weary) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santa.png` | 234x256 | 5538 | Noto Santa Claus alone | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_black.png` | 234x256 | 7409 | Santa cat alone (black) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_cry.png` | 234x256 | 9082 | Santa cat alone (cry) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_day.png` | 234x256 | 8680 | Santa cat alone (day) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_grin.png` | 234x256 | 8716 | Santa cat alone (grin) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_joy.png` | 234x256 | 9206 | Santa cat alone (joy) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_kiss.png` | 234x256 | 8680 | Santa cat alone (kiss) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_love.png` | 234x256 | 9302 | Santa cat alone (love) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_plain.png` | 234x256 | 8435 | Santa cat alone (plain) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_pout.png` | 234x256 | 8682 | Santa cat alone (pout) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_smile.png` | 234x256 | 8662 | Santa cat alone (smile) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_smirk.png` | 234x256 | 8621 | Santa cat alone (smirk) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_santacat_weary.png` | 234x256 | 9031 | Santa cat alone (weary) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_black.png` | 680x256 | 16627 | trio of plain cat, Santa cat and Santa (black) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_cry.png` | 680x256 | 19132 | trio of plain cat, Santa cat and Santa (cry) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_day.png` | 680x256 | 19355 | trio of plain cat, Santa cat and Santa (day) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_grin.png` | 680x256 | 18523 | trio of plain cat, Santa cat and Santa (grin) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_joy.png` | 680x256 | 19310 | trio of plain cat, Santa cat and Santa (joy) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_kiss.png` | 680x256 | 18567 | trio of plain cat, Santa cat and Santa (kiss) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_love.png` | 680x256 | 19647 | trio of plain cat, Santa cat and Santa (love) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_plain.png` | 680x256 | 17865 | trio of plain cat, Santa cat and Santa (plain) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_pout.png` | 680x256 | 18587 | trio of plain cat, Santa cat and Santa (pout) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_smile.png` | 680x256 | 18641 | trio of plain cat, Santa cat and Santa (smile) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_smirk.png` | 680x256 | 18423 | trio of plain cat, Santa cat and Santa (smirk) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `purrcast/app/src/main/res/drawable-nodpi/cat_trio_weary.png` | 680x256 | 19463 | trio of plain cat, Santa cat and Santa (weary) | Purrcast (`emojiBitmap("trio_<mood>")` etc., Christmas Week) |
| `mapsandcats/assets/santa/pair-day.png` | 454x256 | 14913 | Santa art: pair-day | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/pair-plain.png` | 454x256 | 13184 | Santa art: pair-plain | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santa.png` | 234x256 | 5538 | Santa art: santa | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-black.png` | 234x256 | 7409 | Santa art: santacat-black | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-cry.png` | 234x256 | 9082 | Santa art: santacat-cry | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-day.png` | 234x256 | 8680 | Santa art: santacat-day | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-grin.png` | 234x256 | 8716 | Santa art: santacat-grin | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-joy.png` | 234x256 | 9206 | Santa art: santacat-joy | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-kiss.png` | 234x256 | 8680 | Santa art: santacat-kiss | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-love.png` | 234x256 | 9302 | Santa art: santacat-love | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-plain.png` | 234x256 | 8435 | Santa art: santacat-plain | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-pout.png` | 234x256 | 8682 | Santa art: santacat-pout | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-smile.png` | 234x256 | 8662 | Santa art: santacat-smile | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-smirk.png` | 234x256 | 8621 | Santa art: santacat-smirk | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/santacat-weary.png` | 234x256 | 9031 | Santa art: santacat-weary | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/trio-day.png` | 680x256 | 19355 | Santa art: trio-day | Maps and Cats (Christmas Week) |
| `mapsandcats/assets/santa/trio-plain.png` | 680x256 | 17865 | Santa art: trio-plain | Maps and Cats (Christmas Week) |
