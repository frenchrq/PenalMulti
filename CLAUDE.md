# Cancha Kids: rules for working on this repo

Cancha Kids (formerly Penal Multi) is a set of short soccer learning games for Julián, an 8-year-old with autism (TEA) and
a cognitive delay. Víctor, his father, is the lead designer and decides direction. Claude acts as second designer:
small polish and fixes are fine to make and explain; bigger changes (new or removed games, rewards, screen-time rules)
are proposed to Víctor first.

## The goal

"Tener el juego que tendrá a Julián feliz y jugando alegremente considerando su condición." Judge every change by that.

- Calm, but not slow or babyish. He is a quick, modern kid used to YouTube's pace: short waits, quick responses,
  rewarding feedback.
- Predictable flow: he chooses when to move on ("Siguiente"); nothing advances by itself in a way that surprises him.
- Gentle with mistakes: one retry with a hint, then show the answer kindly. Never punish, never shame, never a harsh
  sound or flash. He has anger outbursts, so watch boredom and frustration.
- Quality over quantity.
- Respect the calm mode and the sound switch everywhere. No sudden loud sounds, no flashing.
- Screen time: about 1 hour a day by default (parents can change it). The breaks (recreo) are a reward, not a trap.
- He loves the player cards (cromos) and Ballon d'Or / World Cup trivia: these are the main motivators.

## Technical rules

- All text he sees is in Spanish (Chile). Code comments and repo docs can be English.
- `android-app/www/index.html` is the whole app: one HTML file, plain JS, no build step, no frameworks.
  Its main script is wrapped in one `{ ... }` block; new code goes inside it.
- Works fully offline: fonts and images are bundled (`www/fonts`, `www/img`). No network calls at runtime.
- Keep the Android app id `app.penalmulti.estadio` and the signing key in `android-app/keystore/`. Changing either
  stops updates from installing over the old app, and Julián would lose his stars and cards.
- Progress lives in `localStorage` (`ph-state`, `pm-team`, `pm-tables`, `pm-sound`, `ph-badges`). Never rename
  these keys without a migration. The parents' area has a backup (export/import as a `.json` file).
- Old WebViews matter (Huawei MatePad T10 Kids, Android 10, Huawei WebView). Avoid `?.`, `??`, `replaceAll`,
  `.at()`, class fields and `||=`. Give `color-mix`, `aspect-ratio` and `inset` fallbacks.
- Layout must work on phones and on a 10" tablet in both orientations (1280x800 and 800x1280).
- Console-style graphics and natural motion are wanted. Motion must still respect calm mode / reduced motion.
- No official club crests or logos as separate artwork. The one exception, Víctor's decision on Dec 14 2026: the real jerseys in
  `www/img/camisetas/` come from FM Slovakia kit packs (einherjer83 and others) and stay credited inside the app
  (`KIT_CREDIT`, shown in the Vestuario) and in the README. Real players appear only as our own drawn or stylised cards.
- Graphics: whenever new artwork is needed (card art, backgrounds, icons beyond simple SVG), it goes through
  Google Gemini (Nano Banana). Write the prompt with exact size and format; Víctor or a session with his browser
  generates it, and the result is added under `www/img/`.
- Facts in the trivia must be verified from reliable sources. Leave out anything not confirmed.
- The progress report and backup are for parents only, behind the hold-to-open gate. Nothing leaves the device unless
  a parent chooses to share it.

## Shipping

- Push to `android-app/**` on this branch runs `.github/workflows/android-apk.yml`, which builds `CanchaKids.apk`
  and publishes a release `apk-N`.
- Test in a browser at phone size and at 1280x800 / 800x1280 before shipping.

## Next up (agreed with Víctor)

- Build 9: "Mi Equipo" mode.
