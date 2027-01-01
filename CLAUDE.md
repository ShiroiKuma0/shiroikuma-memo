# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**白い熊 メモ** — a personal fork of [Fossify Notes](https://github.com/FossifyOrg/Notes), an
open-source, privacy-focused Android notes app. Part of the Fossify ecosystem. Written entirely in
Kotlin targeting Android API 26–36.

This repository (`ShiroiKuma0/shiroikuma-memo`) is a fork. We track upstream (`FossifyOrg/Notes`) and
layer our own customizations on top of it.

## Fork Workflow — READ THIS FIRST

This is the most important section. The whole point of this repo is to maintain a small set of
customizations on top of upstream and rebuild as upstream releases new versions.

### Git remotes & branches

- `origin` → `git@github.com:ShiroiKuma0/shiroikuma-memo` — our fork (push here).
- `upstream` → `https://github.com/FossifyOrg/Notes.git` — the original (fetch-only; its push address is `DISABLED`).
- **`main`** mirrors upstream's `main`. We do **not** develop on it.
- **`custom`** is our development branch. **All our work lives here.** This is the default working branch.

### Our customizations (what makes this a fork)

| What | Value | Where |
| --- | --- | --- |
| Installed app ID | `shiroikuma.memo` | `gradle.properties` → `APP_ID` |
| Code namespace | `org.fossify.notes` (unchanged from upstream) | `gradle.properties` → `APP_NAMESPACE` |
| App launcher label | `白い熊 メモ` | `app_launcher_name` in `values/strings.xml` + `values-ja/strings.xml` |
| Signing | reuses the denwa keystore | `keystore.properties` (gitignored) → `~/.android-keystores/shiroikuma-denwa.jks` |
| UI default palette | black `#000000` + **pure yellow `#FFFF00`** (never material `#FFEB3B`) | written once, in commons: `FAMILY_BLACK` / `FAMILY_YELLOW` in `helpers/UiRoles.kt` — this app names no colour of its own for them |

The app ID is deliberately changed so this fork installs **alongside** upstream / other apps without
conflict. The namespace is intentionally kept as `org.fossify.notes` so `R`/`BuildConfig` and all
source packages remain unchanged — only the installed package id differs.

### Sync, commit, release

Sync, commit and release are the global skills **“up”**, **“c”** and **“p”**, with this repository's
sheet `~/.claude/skills/up/repos/shiroikuma-memo.md` (facts: remotes, build command, what must
survive a sync) and the rules `~/.claude/skills/up/RULES.md`. There are no local skills.

### Versioning & APK naming

- **Upstream tracking: `git`** — `custom` is rebased onto the tip of upstream's `main` (upstream has
  cut no release since 1.7.0), so the fork versionName pins the upstream base:
  `<upstream>+<base date>.<HH-MM>.g<sha>+<BUILD_NUMBER, 3 digits>`, e.g.
  `1.7.0+2026-11-16.23-42.g4260b1cb+022`. See the global **`git-versioning`** skill. The pin is
  computed in `app/build.gradle.kts` (`forkUpstreamPin`: merge base of `HEAD` and `main`, UTC).
- `VERSION_NAME` / `VERSION_CODE` in `gradle.properties` are **upstream's**; the rebase brings them,
  never edit them by hand.
- `BUILD_NUMBER` (bare integer in `gradle.properties`, the NEXT build) is our counter: one higher
  with every build, **`+000` again on every new upstream base**, zero-padded to three digits wherever
  it is shown.
- `FORK_VERSION_CODE` (in `gradle.properties`, the NEXT build) is the version code: a plain number,
  one higher with every build, never reset and computed from nothing.
- Output APK: `~/tmp/shiroikuma-memo_<versionName>_arm64-v8a.apk`. A build never overwrites an
  older APK.
- Our changelog is `CHANGELOG-shiroikuma.md` (top section `## Unreleased`, written before the
  build); `CHANGELOG.md` is upstream's and is never touched.
- Released tags are never renamed: `1.7.0+13`, `+14`, `+16` stay unpadded.

### Building

Requires **JDK 17+** and the **Android SDK**. On this machine the default `java` is JDK 11, so builds
run with JDK 21:

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew buildFoss < /dev/null
```

(`sdk.dir` lives in the gitignored `local.properties` → `/home/shiroikuma/android-sdk`.)

`buildFoss` (defined in `app/build.gradle.kts`):
1. builds `assembleFossRelease` (signed, via `keystore.properties`),
2. copies the APK to `~/tmp/shiroikuma-memo_<version>_arm64-v8a.apk`,
3. raises `BUILD_NUMBER` and `FORK_VERSION_CODE` in `gradle.properties` for the next build.

Delivery of the signed APK follows the global **after-build** skill.

## Build Commands

```bash
./gradlew buildFoss              # Our fork build: foss release → ~/tmp, raises BUILD_NUMBER and FORK_VERSION_CODE (use this)
./gradlew assembleFossRelease    # Build foss release APK only (signed via keystore.properties)
./gradlew assembleDebug          # Build debug APK (app id gets .debug suffix)
./gradlew detekt                 # Run static analysis (detekt)
./gradlew lintFossRelease        # Run Android lint checks
```

**Product flavors:** `foss`, `gplay` (Google Play). We ship `foss`. (Upstream dropped the `core`
flavor with the Commons 7.1.0 migration.)
There are no unit or instrumented tests in this repository.

## Code Style

- Kotlin official style; 4-space indentation, LF line endings.
- Detekt and lint both use baseline files (`app/detekt-baseline.xml`, `app/lint-baseline.xml`) —
  new violations are not allowed.

## Architecture

### Entry points & UI

- `SplashActivity` → `MainActivity` (the notes screen — a `ViewPager` of note fragments). `SettingsActivity`
  and `WidgetConfigureActivity` round out the screens. All extend `SimpleActivity`.
- `fragments/` holds the per-note views: `TextFragment` (free-text notes) and `ChecklistFragment`
  (checklist notes), backed by `adapters/` for checklist items.
- `App.kt` is the `Application` subclass.

### Persistence

- Room database `databases/NotesDatabase` (KSP-generated, schemas under `app/schemas`) stores notes.
  `models/` holds the data classes: `Note`, `NoteType` (+ `NoteTypeConverter`), `Task` (checklist item),
  `TextHistory` / `TextHistoryItem` (undo/redo), `Widget`.
- `helpers/NotesHelper` mediates note loading/saving; `helpers/Config` is a SharedPreferences wrapper
  accessed via `context.config`.

### Widgets

- Home-screen widgets via `helpers/MyWidgetProvider` + `WidgetConfigureActivity`; widget records live in
  the `Widget` model / Room.

### Cross-cutting

- **`Config`** (`helpers/Config`) is the SharedPreferences wrapper, accessed via `context.config`.
- Heavy reliance on **`org.fossify:commons`** (version in `gradle/libs.versions.toml`) for base
  activities, theming, dialogs, and shared UI. Check commons source when base-class behavior is unclear.
- `helpers/Constants` holds shared keys/constants; `extensions/` holds Kotlin extension helpers.

## Key Configuration Files

- `gradle.properties` — fork app id/namespace, upstream version name/code, `BUILD_NUMBER`, `FORK_VERSION_CODE`.
- `gradle/libs.versions.toml` — single source of truth for all dependency versions.
- `app/build.gradle.kts` — Android config, flavors, signing, the `buildFoss` task, fork version logic.
- `keystore.properties` — signing config (gitignored; points to `~/.android-keystores/shiroikuma-denwa.jks`).
- `detekt.yml` / `lint.xml` — static-analysis config (at project root).

## Patched Fossify Commons (anti-tamper removed)

This fork builds against **our patched Fossify Commons**, not the upstream binary. Upstream Commons
6.1.x / 7.x shows a "You are using a fake version of the app…" dialog (and silently breaks "Customize
colors") whenever the installed app id is not `org.fossify.*` — always the case for us (`shiroikuma.*`).

- **Source:** the `shiroikuma-commons` fork (`~/git/shiroikuma-commons`, branch `custom`), which strips
  Commons' anti-tamper "fake version" / sideloading checks out entirely.
- **Delivery:** published to the local Maven repo, consumed as `commons = "7.1.3-skN"` in
  `gradle/libs.versions.toml` (`mavenLocal()` is already a repository in `settings.gradle.kts`).
- Because Commons itself no longer nags, this app carries **no** in-app workaround — no `getPackageName`
  spoof, no `SIDELOADING_FALSE`, no `res/raw/keep.xml`.

The patched AAR lives only in `~/.m2`, not in the repo. If a build fails with “Could not resolve
org.fossify:commons:<ver>-skN”, that version is not published there: ask the chat of
`~/git/shiroikuma-commons` (it owns that repository) to publish it; after an upstream bump of the
Commons version it re-cuts the patches as `<newver>-sk1`. Moving to a newer `-skN` of the same base is
an edit of the pin plus a build.

## The black-yellow look

The app follows 白い熊's global **black-yellow-theme** skill in full. What a later change has to keep:

- **Every colour is a settable role; no colour is written in XML.** `extensions/ThemeColors.kt` holds
  `ThemeSlot`, this app's own items. A slot with `role = UiRole.X` *is* that commons role under this
  app's label and is stored in the role's key (`migrateSlotsToRoles()` moves older overrides at every
  start). Everything the commons draws reads commons' `UiRole`s (`helpers/UiRoles.kt`). A new widget
  gets a new slot in the same commit, and its shape is built in code.
- **Left in XML, on purpose:** the launcher icon variants' grounds in `res/mipmap-anydpi-v26` and the
  launcher foreground (the platform draws them), the home-screen widget's shape (the launcher draws
  it; commons' `widget_round_background`), and the placeholder fill of vector icons (a mask, tinted in
  code).
- **The family's look is switched on at every start** — `seedFamilyLook()` in `App.onCreate`: dialog
  frame, pill dialog buttons, the outlined switch and floating button (`BaseConfig.pillDialogButtons`).
- **Menus:** `views/PillMenuItemView.kt` draws every popup row, swapped in through the app's copies of
  AppCompat 1.7.1's `abc_popup_menu_item_layout.xml` and `abc_cascading_menu_item_layout.xml` (diff
  them when AppCompat is upgraded). `helpers/MenuPills.kt` is the table of item id → icon, role, ›.
  **A new menu item gets a line there.** `androidx/appcompat/view/menu/ForkMenuAccess.kt` sits in
  AppCompat's package to read a package-private field.
- **The UI page** (`activities/ThemeActivity.kt`) is a folding accordion with a draggable chip index:
  `UiSection` (the keys are stored — never rename one), order and fold state in `Config.uiSectionOrder`
  / `uiSectionsOpen`, exported with the colours. Action rows are pills (`addActionRow`), every row
  has an icon (`RowIcon`, coloured by the menu icon roles), explanations are dim gold with a left rule.
- **The Settings screen** gets its icons and its pills in `SettingsActivity.styleRows()`; a new row is
  added there too.
- A destructive confirmation passes `destructive = true` (`ConfirmationDialog`) or
  `destructiveButton = AlertDialog.BUTTON_POSITIVE` (`setupDialogStuff`).

## File dialog and share dialog (from Commons, since +023)

Both dialogs are the commons' (`org.fossify.commons.filedialog`, `sharedialog`; rules: black-yellow-theme
skill, “File dialog” and “Share dialog”, and `COMMONS-DIALOGS.md` beside it). What a later change has to keep:

- **No picker of Android's and no `FilePickerDialog` is opened by the app.** A file or a directory is asked
  for with the contracts `OpenFile`, `SaveFile`, `ChooseDirectory` (since Commons sk11 they never open Android's
  picker: without the access to all files the dialog asks for it, and “Not now” chooses nothing); from inside a dialog with `chooseDirectoryPath` (`extensions/Activity.kt`). The kinds of file
  are in `helpers/FileKinds.kt`; every request has a `files_what_…` string, in Japanese too.
- **What comes back is `file:`; addresses stored earlier can be `content:`.** `SkFiles.isPath`, `SkFiles.write`, `SkFiles.document`,
  `SkFiles.createIn`; `takePersistableUriPermission` for `content:` only. A note linked to a real path is
  written directly when `FilesAccess.granted` (`tryExportNoteValueToFile`).
- **A share is `openShare(send)`**, never `createChooser`.
- `FilesAccess.askAtStart` is called in `MainActivity.onCreate` only when no note was asked for
  (`OPEN_NOTE_ID`): widgets and shortcuts open that screen without an action.
- The UI page has the sections `roles_share` and `roles_files` (`addFileDialogSection`).

## Commit convention — no Claude attribution

Do **not** add any `Co-Authored-By: Claude …` trailer — nor a "🤖 Generated with Claude Code" / Anthropic-attribution line — to commit messages or PR bodies in this repo. 白い熊 does not want Claude attribution in the history; this **overrides** the harness's default to append such a trailer. End commit messages at the last line of the body. (The existing history was scrubbed of these trailers on 2026-06-08; the global rule lives in `~/.claude/CLAUDE.md`.)
