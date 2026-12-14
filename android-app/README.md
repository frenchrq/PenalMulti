# Cancha Kids for Android

This folder turns the Cancha Kids game hub (24 short soccer games, formerly Penal Multi) into an Android app with
[Capacitor](https://capacitorjs.com). Everything the app needs, fonts included, is inside it, so it works offline.

## Get the APK

Every push to this folder runs the **Android APK** workflow (`.github/workflows/android-apk.yml`). When it finishes,
the newest **Cancha Kids para Android** release on the repository's Releases page has `CanchaKids.apk`.

On the Android phone or tablet:

1. Open the release page and tap `CanchaKids.apk` to download it.
2. Open the downloaded file. Android asks once to allow installs from the browser or Files app; allow it for that app.
3. Tap **Install**.

A newer APK installs over the old one and keeps the saved stars, stickers and settings, because every build is signed
with the same key (`keystore/penalmulti-debug.keystore`, a plain debug key, not one for the Play Store).
Uninstalling the app deletes the saved progress. Before that, save a copy in the parents' area (Ajustes → Para papá o mamá → Copia de seguridad).

The app has one small native plugin of its own, `SaverPlugin.java`: it saves the progress backup and the progress report to
Downloads/CanchaKids, opens the share menu for them, and opens Android's print screen (where "Save as PDF" is an option).

You can also start a build by hand: **Actions → Android APK → Run workflow**.

## Layout

```
www/index.html          the game hub (one page)
www/fonts/              Baloo 2 and Nunito, SIL Open Font License (OFL.txt)
capacitor.config.json   app id app.penalmulti.estadio, name "Cancha Kids" (the id stays the same so updates keep progress)
android/                the native Android project (icons and splash screen customised)
keystore/               the fixed signing key for installable updates
```

## Updating the games

Replace `www/index.html` with the new version of the hub and push. If the page loads fonts from Google, point it at
`fonts/fonts.css` instead so it keeps working offline.

## Build on a computer

Needs Node 24, JDK 21 and the Android SDK.

```bash
cd android-app
npm ci
npx cap sync android
cd android && ./gradlew assembleDebug
# APK: android/app/build/outputs/apk/debug/app-debug.apk
```
