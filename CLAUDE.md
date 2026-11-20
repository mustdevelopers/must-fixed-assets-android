# MUST Fixed Asset Register (Android)

Native Android app (Kotlin, Jetpack Compose) for MUST staff to audit and register fixed assets by barcode. See README.md for the full overview.

## Keep README.md up to date (required)

The owner wants README.md amended **every time the project changes**. In the same piece of work as any change to the app (code, resources, build config, sample data):

1. Add a bullet to the **Changelog** section in README.md under today's date (newest date first; add a `### YYYY-MM-DD` heading if today isn't there yet). Write it in plain words: what changed for the user, and which screen.
2. Update any other README section the change makes out of date: features, screens table, project structure, sample login/test data, tech stack versions, "Current status" (move items from "Not done yet" to "Working" when they land).
3. Commit README.md together with the change.

## Project notes

- GitHub: https://github.com/Tama011-Tc/must-fixed-assets-android (private), branch `master`.
- Build: `gradlew.bat :app:assembleDebug`; JDK is Android Studio's bundled `jbr` if `JAVA_HOME` is unset.
- Sample login: `MUST001` / `audit123` (Tamani Chinyengo), in `data/SampleData.kt`.
- Screens talk only to `AppViewModel`; data goes through `AssetRepository` / `AuthService` so the Laravel API can be swapped in later.
- The owner's test phone (Xiaomi) blocks `adb shell input`, so UI flows past Welcome can't be driven remotely; screenshots via `adb exec-out screencap` work.
