# MUST Fixed Asset Register (Android)

A native Android app for **Malawi University of Science and Technology (MUST)** staff to **audit** and **register** the university's fixed assets by scanning their barcode tags.

- **Audit:** scan the tag on an asset to pull up its record and confirm it's physically there.
- **Register:** record a new asset (category, location, ownership), then scan a fresh tag to link it.

It's the mobile companion to the university's Laravel facilities-management system. Right now it's a **working prototype**: real camera scanning, but sample data held in memory (see [Current status](#current-status)).

---

## Contents

- [Features](#features)
- [Screens and flow](#screens-and-flow)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Sample login and test data](#sample-login-and-test-data)
- [Project structure](#project-structure)
- [How it works](#how-it-works)
- [Connecting to the Laravel backend](#connecting-to-the-laravel-backend)
- [Design system](#design-system)
- [Current status](#current-status)
- [Changelog](#changelog)

---

## Features

- **Live barcode and QR scanning** with the phone's back camera (Google ML Kit, on-device, works offline), with a torch toggle.
- **Manual code entry** when a tag is damaged or won't scan.
- **Audit an asset:** see its category, location, department, custodian, serial number, tag, purchase date and cost (MWK) when known, when it was registered and by whom, and when it was last audited. One tap records it as present today.
- **Register an asset:** a validated form, then a tag scan. The app refuses a tag that's already linked to another asset. There's no name field: a new asset is named after its sub-category (or category), e.g. "Laptop".
- **Clear outcomes:** "Item not found", "Tag already in use" and "Tag captured" sheets, plus confirmation messages after an audit or registration.
- **Staff sign-in** with a staff ID and password. Home greets the signed-in user by first name. A turned-off account gets a clear "This account has been turned off" message.
- **Admin side (user accounts):** users with the **Admin** role see a **Manage users** card on Home. There they can list everyone who can sign in, create new accounts (full name, staff ID, password, role), and edit existing ones: change the name or role, set a new password, or turn an account off. Admins can't demote or turn off their own account, and staff IDs must be unique.
- **MUST branding:** the university crest as the phone app icon and on the Welcome and Sign In screens, and MUST's official green, navy, red and grey throughout (see [MUST colours](#must-colours)).
- **Accessible:** screen-reader labels and headings, layouts that scroll on small screens and with large system fonts, portrait only.

## Screens and flow

```
Welcome ──► Sign In ──► Home ──┬──► Audit scan ──► Asset found ──► (Confirm present)
                               │          └──► Item not found / Enter code
                               │
                               ├──► Register: Details ──► Scan tag ──► Tag captured ──► (Register) ──► Home
                               │                               └──► Tag already in use / Enter code
                               │
                               └──► Manage users (admins only) ──┬──► Add user ──► (Create account)
                                                                 └──► Edit user ──► (Save changes)
```

| Screen | File | What it does |
|---|---|---|
| Welcome | `ui/screens/WelcomeScreen.kt` | Hero photo, MUST crest and app name, what the app does, "Sign in to get started". |
| Sign In | `ui/screens/SignInScreen.kt` | MUST crest, staff ID and password, inline errors, show/hide password. |
| Home | `ui/screens/HomeScreen.kt` | "Hi *first name*, what are you doing today?", **Audit** and **Register** cards, a **Manage users** card for admins, sign out. |
| Audit scan | `ui/screens/AuditScanScreen.kt` | Camera scanner. Looks the code up on the register; "Item not found" sheet if there's no match. |
| Asset found | `ui/screens/AssetFoundScreen.kt` | The asset's full record and audit status ("Never audited", "Audited today", "Audited *date*"); "Confirm asset is present". |
| Register: details | `ui/screens/RegisterDetailsScreen.kt` | Asset (category, sub-category, serial number, condition), Location (MUST campus, building, room) and Ownership (department, custodian) sections; required fields are checked when you press "Next: scan barcode". |
| Register: scan tag | `ui/screens/RegisterScanScreen.kt` | Scans the new tag; shows a summary to confirm, or "Tag already in use". |
| Manage users (admin) | `ui/screens/ManageUsersScreen.kt` | Everyone who can sign in, admins first: name, staff ID, Admin/Staff and "Turned off" labels. Tap a person to edit; "Add user" at the bottom. |
| Add / Edit user (admin) | `ui/screens/UserFormScreen.kt` | Full name, staff ID (fixed once created), password (optional when editing: blank keeps the current one), role (Staff or Admin) and, when editing, a "Can sign in" switch. |

The Android back button goes back one screen, or closes an open sheet first.

## Tech stack

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 (Compose BOM 2026.02.01) |
| Camera | CameraX 1.6.2 (`camera2`, `lifecycle`, `view`) |
| Barcode decoding | Google ML Kit Barcode Scanning 17.3.0 |
| State | `androidx.lifecycle` ViewModel + Compose state |
| Build | Gradle (Kotlin DSL), Android Gradle Plugin 9.5.1, Kotlin 2.2.10, version catalog in `gradle/libs.versions.toml` |
| SDK levels | `minSdk` 26 (Android 8.0), `targetSdk` / `compileSdk` 37 |
| Package | `mw.ac.must.fixedassets` |

Permissions: **CAMERA** (asked the first time a scanner opens) and **INTERNET** (to reach the web app's API). The camera is marked optional, so the app installs on devices without one (manual entry still works).

## Getting started

### Requirements

- Android Studio (recent stable; the project uses AGP 9.5) with its bundled JDK
- Android SDK 37
- A phone with **USB debugging** on, or an emulator. Scanning real tags needs a real phone's camera.

### Run it

1. Clone the repo:
   ```bash
   git clone https://github.com/Tama011-Tc/must-fixed-assets-android.git
   ```
2. Open the folder in Android Studio and let Gradle sync.
3. Pick your phone or emulator and press **Run** ▶.

From the command line:

```bash
./gradlew :app:assembleDebug        # build app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug         # build and install on the connected device
```

On Windows use `gradlew.bat`. If Gradle can't find Java, point `JAVA_HOME` at Android Studio's bundled JDK (e.g. `C:\Program Files\Android\Android Studio\jbr`).

### Previews

`ui/Previews.kt` has Compose previews of every screen (open it in Android Studio and use the Split/Design view). The camera shows as a dark placeholder in previews.

## Sample login and test data

**Logins:**

| Staff ID | Password | Name | Role |
|---|---|---|---|
| `MUST001` | `audit123` | Tamani Chinyengo | Admin (sees **Manage users**) |
| `MUST002` | `staff123` | Chikondi Banda | Staff |

These are prototype values in `data/SampleData.kt`, not real accounts. Accounts an admin creates in the app are kept in memory only, so they're gone when the app is closed.

**Assets on the sample register:**

| Tag | Asset | Location |
|---|---|---|
| `FA-000118` | Dell Latitude 5440 laptop | Room 105, Classes Block A |
| `FA-000231` | Executive desk, oak | Room 210, Administration Block |
| `999000` | Printer | 24, Administration Block |

**To try the flows**, type these with "Enter code manually" or print them as barcodes:

- Audit `FA-000118` → asset found.
- Audit `FA-999999` → item not found.
- Register with tag `FA-000232` → captured (new tag).
- Register with tag `FA-000231` → tag already in use.

The sample data also lists the dropdown options: categories and sub-categories, departments, conditions (New, Good, Fair, Poor), and the MUST campuses for **Location / site**:

- Ndata Campus – Thyolo, with buildings: Administration Block, Library, Cafeteria, Clinic, Auditorium, Classes Blocks A–D, Workshop (Ceramics and Engineering), Residence Halls 1–8 and Chinese Camp Residence
- BT City Campus – Blantyre
- Chigumula Campus – Blantyre
- Nathenje Campus – Lilongwe

The three newer campuses don't have building lists yet, so the Register form shows a text box to type the building. Add their buildings in `SampleData.sites` to turn that into a dropdown.

Data lives in memory: **anything you audit or register is lost when the app is closed.**

## Project structure

```
app/src/main/
├── AndroidManifest.xml              Camera permission, portrait MainActivity
├── java/mw/ac/must/fixedassets/
│   ├── MainActivity.kt              Edge-to-edge entry point; hosts the Compose app
│   ├── AppViewModel.kt              Screens, back stack, signed-in user, audit/register actions
│   ├── data/
│   │   ├── Models.kt                Role, StaffUser, StaffAccount, AccountRequest, Asset, Lookups, AssetCodes
│   │   ├── Repositories.kt          AssetRepository + AuthService interfaces, AppError, in-memory versions
│   │   ├── AppServices.kt           Picks sample data or the server (must.apiBaseUrl)
│   │   ├── api/ApiClient.kt         HTTPS JSON client for the web app's API (Sanctum token)
│   │   ├── api/ApiServices.kt       API versions of AssetRepository and AuthService
│   │   ├── api/TokenStore.kt        Session token encrypted with an Android Keystore key
│   │   ├── RegisterDraft.kt         Register form state and validation
│   │   ├── UserDraft.kt             Admin "Add / Edit user" form state and validation
│   │   └── SampleData.kt            Sample logins, assets, categories, sites, departments
│   └── ui/
│       ├── FixedAssetApp.kt         Picks the screen for the current state; snackbar; back handling
│       ├── Formats.kt               Dates ("20 Nov 2026") and money ("MWK 1,250,000")
│       ├── Previews.kt              Compose previews of every screen
│       ├── components/
│       │   ├── CameraBarcodeScanner.kt  CameraX preview + ML Kit analysis, permission prompt, torch
│       │   ├── Scanner.kt               Shared dark scanner layout and viewfinder
│       │   ├── Sheets.kt                Bottom sheets (enter code, problem, captured)
│       │   └── Components.kt            Buttons, fields, top bar, detail rows, chips, etc.
│       ├── icons/AppIcons.kt        Vector icons
│       ├── screens/                 One file per screen (see table above)
│       └── theme/                   Colours (AppColors), typography, theme
└── res/
    ├── drawable-nodpi/must_crest.webp   MUST crest
    ├── mipmap-*/ic_launcher_foreground.png  App icon: MUST crest (white background in drawable/ic_launcher_background.xml)
    ├── drawable-nodpi/welcome_hero.jpg  Welcome screen photo
    └── values/                          App name, theme
```

## How it works

- **Navigation** is a simple back stack in `AppViewModel` (a list of `Screen` objects) rather than the Navigation library. `navigate()` pushes, `back()` pops, `resetTo()` clears (used after sign-in, sign-out and registering). `FixedAssetApp` cross-fades between screens.
- **Data access** goes through two interfaces in `data/Repositories.kt`:
  - `AuthService`: `signIn(staffId, password)` returns `Success(user)`, `WrongCredentials` or `Disabled`; `accounts`, `find(staffId)`, `create(account)` and `update(account)` back the admin screens.
  - `AssetRepository`: `assets`, `find(code)`, `add(asset)`, `markAudited(tag, date, by)`.

  The screens only talk to `AppViewModel`, which only talks to these interfaces, so swapping the sample implementations for real ones doesn't touch the UI.
- **Tag codes** are compared trimmed and upper-cased, so `fa-000118` matches `FA-000118`.
- **Scanning:** `CameraBarcodeScanner` runs ML Kit on each camera frame (keeping only the latest frame) and reports a decoded code once. The same code isn't reported again within 2 seconds, so a "not found" result doesn't loop.
- **The register form** (`RegisterDraft`) lives in the ViewModel, so it survives going to the scanner and back. Choosing a new category clears the sub-category; choosing a new site clears the building. Errors only show after the first "Next" press.
- **Roles:** every `StaffUser` is `Staff` or `Admin`. The Manage users card only shows for admins, and `AppViewModel` checks the role again before opening the admin screens or saving an account. Staff IDs are compared trimmed and upper-cased, like tag codes.
- **Auditing** sets `lastAuditedOn` to today and `lastAuditedBy` to the signed-in user. **Registering** stamps `registeredOn` and `registeredBy` the same way.

## Connecting to the Laravel backend

The app never talks to the database directly (that would put database passwords on every phone). It reads and writes the shared fixed asset database **through the web app's API**, the same database the web app uses. The client code is ready (`data/api/`); the web app needs to provide the endpoints below.

### Switching the app to the server

Add the API address to `local.properties` (not committed) and rebuild:

```
must.apiBaseUrl=https://assets.must.ac.mw
```

Leave it out to run on the built-in sample data. Release builds only accept `https://`; debug builds also accept `http://` so you can point the app at a Laravel dev server on your PC (for example `http://192.168.1.20:8000`).

### API the web app must provide

All routes are under `/api/mobile`, return JSON, and (apart from login) need `Authorization: Bearer <token>` from **Laravel Sanctum** (already installed in facilities-management). Results may be wrapped in `{"data": …}`.

| Method & path | Body | Returns |
|---|---|---|
| `POST /api/mobile/login` | `staff_id`, `password`, `device_name` | `{token, user}`. 401/422 wrong details, 403 account turned off, 429 too many tries |
| `POST /api/mobile/logout` | | Revokes the token |
| `GET /api/mobile/me` | | `{user}` (used to restore a saved session) |
| `GET /api/mobile/lookups` | | `{categories: {name: [sub-categories]}, sites: {campus: [buildings]}, departments: [], conditions: []}` |
| `GET /api/mobile/assets/{tag}` | | `{asset}` or 404 |
| `POST /api/mobile/assets` | `tag`, `category`, `subcategory`, `serial_number`, `condition`, `site`, `building`, `room`, `department`, `custodian` | 201 `{asset}`; 409 if the tag is taken |
| `POST /api/mobile/assets/{tag}/audits` | | `{asset}` with `last_audited_on` / `last_audited_by` set by the server |
| `GET /api/mobile/users` | | `[user]` with `active`, `created_on`, `created_by` (admins only) |
| `POST /api/mobile/users` | `staff_id`, `name`, `role` (`admin`/`staff`), `active`, `password` | 201 `{user}`; 409/422 if the staff ID is taken (admins only) |
| `PATCH /api/mobile/users/{staff_id}` | `name`, `role`, `active`, optional `password` | `{user}` (admins only). Sent as POST with `_method=PATCH` |

`user` = `{staff_id, name, role}`. `asset` = `{tag, name, category, subcategory, room, building, site, department, custodian, serial_number, condition, purchase_date, cost, registered_on, registered_by, last_audited_on, last_audited_by}`, dates as `YYYY-MM-DD`.

### Security the server must enforce

The app's own checks are for showing the right screens; the server is the real gatekeeper.

- Hash passwords (Laravel does by default) and never return them.
- Check the admin role on every `/users` route; stop admins demoting or turning off their own account.
- Rate-limit `/login` (for example `throttle:5,1`) and refuse turned-off accounts.
- Set `registered_by`, audit user and dates from the signed-in user on the server, not from the request.
- Validate every field (lengths, allowed tags, known categories/sites).
- Serve the API over HTTPS only, and give tokens an expiry (`sanctum.expiration`).

## Design system

### MUST colours

The app uses the official colours of Malawi University of Science and Technology, taken from [must.ac.mw](https://www.must.ac.mw) and the crest. They're defined once in `ui/theme/Color.kt` (`MustBrand`) and in `res/values/colors.xml`. Every other colour in the app is built from them.

| Brand colour | Hex | Used for |
|---|---|---|
| MUST green | `#55B166` | Buttons, the Audit card, the scanner's success frame |
| MUST navy | `#10274A` | Headings and main text, text on green buttons |
| MUST red | `#E62E2D` | Scanner line, "not found" / "already in use" frame |
| MUST grey | `#C1C1C1` | Borders, tag outline on the scanner |
| MUST off-white | `#F6F6F5` | Page background |

Shades made from those colours, so text stays readable:

| Token | Hex | Why |
|---|---|---|
| `PrimaryText` (deep MUST green) | `#2E7D3E` | Green text and icons on white. The brand green is too light for small text. |
| `PrimarySoft` | `#E6F4E9` | Light green chip and badge backgrounds |
| `Danger` (deep MUST red) | `#C81E1E` | Error messages. The brand red is slightly too light for small text. |
| `InkSecondary` / `InkMuted` | `#4A5568` / `#64748B` | Secondary and muted text, navy-tinted greys |
| Scanner screens | `#0F172A`, `#1C2B4A`, `#2D3E51`, `#1E293B` | The dark navy family from the must.ac.mw header and footer |

Text on green buttons is MUST navy rather than white: white on `#55B166` is too faint to read comfortably, especially outdoors.

### Building screens

- Use `AppColors` (or `MustBrand`) from `ui/theme/Color.kt`. Don't hard-code new colour values.
- Screens are built from shared components in `ui/components/Components.kt` (`PrimaryButton`, `LabeledField`, `AppTopBar`, `DetailRow`, `StatusChip`, …). Reuse these for new screens.
- The layouts follow the "MOBILE APP AUDIT AND REG" Figma design.
- Light theme only for now.

## Current status

**Working:** API client for the shared database (switch on with `must.apiBaseUrl`), secure session storage, idle sign-out, sign-in lockout, every screen and flow above, live camera scanning, manual entry, validation, MUST branding, admin user management (create, edit, change role, reset password, turn off), unit tests for the account rules (`app/src/test/.../UserAccountsTest.kt`).

**Not done yet:**

- The web app's `/api/mobile` endpoints (see "Connecting to the Laravel backend"). Until they exist the app runs on sample data in memory, so nothing is saved between launches.
- Offline storage and sync.
- Dark mode.
- UI tests, and unit tests beyond user accounts.
- Release signing and a Play Store / internal distribution build.

## Changelog

Newest first. This section is updated every time the project changes.

### 2026-11-27
- **Repository tidy-up (no change in the app):** the Kotlin build cache (`.kotlin/`) and Java crash logs (`hs_err_pid*.log`) are now ignored by git so they don't get committed by mistake.
- **Ready to connect to the shared database:** the app can now read and write assets and user accounts through the web app's API (Laravel Sanctum tokens) instead of sample data. It switches over when `must.apiBaseUrl` is set in `local.properties`; until then it runs on sample data as before. The endpoints the web app needs are listed under "Connecting to the Laravel backend".
- **Smoother with a server:** looking up a tag, registering, auditing, signing in and saving users now run in the background with a spinner on the button, so the screen never freezes while waiting. If the network is down, the scanners show "Couldn’t check this tag" with **Try again**.
- **Double taps fixed:** tapping **Confirm & register**, **Confirm asset is present**, **Sign in** or **Create account** twice no longer saves twice.
- **Enter code manually** (Audit and Register scanners): fixed letters going missing when typing in small letters.
- **Camera:** if camera access was refused for good, the scanner now offers **Open Settings** instead of a button that did nothing, and starts the camera by itself when you come back with access allowed. The Register scanner now has the torch button too.
- **Scanned values are checked:** only real tag codes (letters, numbers, dashes, up to 64 characters) are looked up; anything else, such as a website QR code, shows an explanation.
- **Security:** the app signs you out after 15 minutes in the background; 5 wrong passwords lock sign-in for 30 seconds; the password is no longer kept in Android's saved screen state; the saved session is encrypted with a key in the phone's secure hardware (Android Keystore); Android backups and phone-to-phone transfers of app data are turned off; release builds only connect over HTTPS and ignore user-installed certificates; passwords are no longer stored with account records in the app; text fields have length limits.
- **Add user:** passwords now need at least 8 characters.
- **Sign In:** there is now a gap between the password box and the Sign in button when the keyboard is open.
- **Ndata Campus buildings:** added **Clinic** and **Auditorium** to the Building list in the Register form (Location section).
- **Add user:** fixed letters going missing from the Staff ID when it was typed in small letters (for example `must010` came out as `MST010`). The ID is now kept as typed and saved in capitals (`MUST010`).

### 2026-11-25
- **Admin side for user accounts:** accounts now have a role, Staff or Admin. Admins get a new **Manage users** card on **Home**, which opens a list of everyone who can sign in. From there an admin can **Add user** (full name, staff ID, password, role) or tap a person to **Edit user**: change their name or role, set a new password, or turn their account off. Admins can't demote or turn off their own account, and a staff ID can't be used twice.
- **Sign In:** a turned-off account now gets "This account has been turned off. Contact the asset office." instead of the wrong-password message.
- **Sample accounts:** `MUST001` (Tamani Chinyengo) is now an admin. Added `MUST002` / `staff123` (Chikondi Banda) as a regular staff account.
- Added unit tests for the account rules (creating, duplicate staff IDs, turning accounts off, admins locking themselves out, staff blocked from the admin screens).

### 2026-11-20
- **Scan asset tag (Register):** removed the "Prototype: choose which tag is in front of the camera" tag picker, and tapping the viewfinder no longer fakes a scan. Only the live camera and "Enter code manually" remain, same as the Audit scanner.
- **App icon:** the phone's app icon is now the MUST crest on a white background, replacing the green boxes icon. The crest fills most of the icon; on phones with round icons the ribbon tips may be trimmed slightly. Themed (monochrome) icons are turned off so the crest always shows in colour.
- **Register form:** removed the "Asset name" field. New assets are named after their sub-category (or category if none is chosen).
- **Location / site:** now lists the four MUST campuses: Ndata Campus – Thyolo, BT City Campus – Blantyre, Chigumula Campus – Blantyre and Nathenje Campus – Lilongwe. "Staff Housing – Ndata" is no longer a site. The other three campuses have no building list yet, so you type the building.
- **Register form:** removed the Purchase section (purchase date and cost). New assets are saved without them, and the Asset found screen only shows the Financial section when an asset has purchase details.
- **Ndata Campus buildings:** replaced with the real list: Administration Block, Library, Cafeteria, Classes Block A, B, C and D, Workshop (Ceramics and Engineering), Residence Hall 1–8 and Chinese Camp Residence. The sample laptop now sits in Classes Block A.
- **MUST colours across the app:** the old dark green (`#0F5C4D`) is replaced by MUST's official green `#55B166`, and text is now MUST navy `#10274A`. Borders use MUST grey `#C1C1C1`, the background is MUST off-white `#F6F6F5`, and errors and the scanner line use MUST red `#E62E2D`. The scanner screens use MUST's dark navy. Green buttons now have navy text, and the app icon background is navy.
- **Welcome:** MUST crest beside "Fixed Asset Register" on a light pill so the name stays readable over the photo. The photo now takes a share of the screen height and the text scrolls above a pinned "Sign in" button, so nothing is cut off on small screens or with large fonts. Headings are announced to screen readers.
- **Sign In:** MUST crest replaces the generic green logo.
- **Home:** removed the "Assets on the register" / "Last registered" section at the bottom.
- **Sample account:** `MUST001` is now Tamani Chinyengo (Home says "Hi Tamani").
- Added this README and published the project to GitHub.
- Earlier the same day: fixed scanner UI bugs on the Audit and Register scan screens.

### 2026-11-18
- First version: all screens, CameraX + ML Kit barcode scanning, sample data.
