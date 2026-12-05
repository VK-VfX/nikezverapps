# Supercat rules (owner's definitive logic)

Saved as the owner stated it. These rules are shared by Purrcast, Zamoled and Maps and Cats and checked against `docs/hero-cat-vectors.json`.

## The owner's words
- The streak is observed in any one of the 3 apps; all share the same streak days, whichever app is highest.
- The supercat only appears on the **10th day** of the streak.
- After that day it grows **happier each day**, normally, but still **reacts to the weather** at the user's location.
- If the streak breaks, the supercat can **save it, up to 7 days** at most.
- If all 7 days are used, the supercat goes back to the **normal Google Noto cat**, keeping a **sad face** until the **3rd day** of the streak, where it shows **confidence**.
- The special wallpaper must look **way better than any other wallpaper**.
- **Special effects (animation)** when the streak is **more than 20 days**.

## How it is built (my calls are marked)
- **Shared streak** is `Streak.adopt` (highest alive sibling wins), already live.
- **Saving** is the Streak Shield: one save bridges 1 to 7 missed days, then recharges after 7 visit days in a row.
- **Phase** from `count`, `ready` (shield), `charge`:
  - `HERO`: `count >= 10` and the shield is ready.
  - otherwise the normal Noto cat: `recoveryDay = ready ? count : charge + 1`; days 1 and 2 are `SAD` (Noto crying cat), day 3 onward `CONFIDENT` (Noto smirking cat). *(my call: confident cat = the smirk cat, no extra asset)*
  - A spent shield means the cat is normal until it recharges (7 days) and the streak is still 10 or more, then the supercat is back.
- **Happier each day** (`joy`): day 10 = 0, 11-13 = 1, 14-20 = 2, 21-29 = 3, 30+ = 4. Joy 1 turns smirk/confident weather moods into smile; joy 2+ turns smile/smirk/confident into grin. *(my call: the tiers)*
- **Weather always wins**: angry, sad, shocked, scared and loaf (night) are never changed by joy.
- **Animation** when `count > 20`: living effects on the special wallpaper and the Cat Club card (no animation when the phone's remove-animations setting is on).
- The cat still needs all three apps installed and the "Show hero cat" switch on *(my call, as before)*.

## Festive looks (2026): looks 5, 6 and 7
Three extra looks sit next to the five colour masks, nine emotions each, same file names (`hero-<emotion>-<look>`), drawn by `trio-art/hero-cats/build.py`. Which look shows when is the festive contract in `docs/FESTIVE.md`; the art rules are here.
- **5 claus** (season): green hooded cloak with white fur trim, riveted iron faceplate with teal-ringed lit eye slits (#3DF5D0), floppy red Santa peak with a white pom, red collar with a gold bell.
- **6 doom** (Doomsday Week): the same faceplate and green hood and cloak, glowing teal eye slits with no ring, **no Santa parts and no red anywhere** (anger marks, bolt and sparkles are teal), iron-grey clasp (#B7BDC8) with a teal gem, no blush, stern.
- **7 santa** (Christmas Week): the red hero cat (look 0 design) with a red Santa hat (white band and pom); the cape stays; the gold forehead star gives way to the hat.
- **Eyes are lit slits in 5 and 6**, so the mood is told by the slit shape (smile = arches, grin = wide lens with a pupil, smirk = half lid, confident = visor bar plus a gold star, angry = slanted wedge, shocked = full circles, sad = drooping wedge with a shine, scared = thin vertical slit, loaf = closed sleepy curve), then brows, mouth and extras (anger marks, sweat drops, tears, shock bolt). Checked at 64 px: all nine are told apart.
- **Same weather logic as before**: decoration (wallpaper, card, trio) uses the calm set (smile, grin, smirk, confident); angry, shocked, sad, scared and loaf appear only when the weather says so (bad weather, night). Joy still never changes weather moods.
- Look 5, 6 and 7 are shipped in Purrcast (PNG) and Maps and Cats (SVG). Zamoled keeps its five looks (`LOOKS = 5`).

## Santa trio art (Christmas Week, `trio-art/santa`)
Plain Noto cat (the weather face), the same face as a Santa cat (hat, white beard, red coat) and the Noto Santa Claus, per Purrcast weather face (smile, grin, smirk, kiss, plain, pout, cry, weary, love, joy, black for night) plus `day` for Christmas Day (heart eyes beside a kiss). Santa and Santa cat are drawn art only, never emoji characters in text.

## Reaction cats (Purrcast 2.8.0, `trio-art/reactions`)
Weather cats are a separate set from the hero cat: 23 states x 4 looks (normal, season, Doomsday Week, Christmas Week), picked by `core/Reaction.java` (vectors: `docs/reaction-vectors.json`). The hero cat stays on the streak card and Cat Club. Perfect weather = feels-like 22 to 29 C, no rain, wind under 20 km/h. Doomsday looks use teal and iron only (no red, no Santa). Missing art falls back to the old drawing.
