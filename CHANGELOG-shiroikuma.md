# 白い熊 メモ — changelog

Our own history, newest on top. Upstream's is in `CHANGELOG.md`, untouched. Releases before
`1.7.0+16` are on the [releases page](https://github.com/ShiroiKuma0/shiroikuma-memo/releases).

## 1.7.0+2026-11-16.23-42.g4260b1cb+025 — 2027-01-01

### 白い熊 メモ
- **The version name carries the upstream commit the fork sits on**:
  `1.7.0+2026-11-16.23-42.g4260b1cb+022` — upstream's version, the date, time (UTC) and first eight
  characters of the base commit, then the build counter. Upstream has cut no release since 1.7.0, so
  `1.7.0` alone said nothing about how current the fork is.
- The version code is a plain number of its own (`130022`), one higher with every build; it is no
  longer computed from upstream's code and the counter.
- The build counter starts again at `+000` on every new upstream base.
- A build refuses to overwrite an APK of the same name in `~/tmp`.
- **The file dialog of 白い熊 Commons for every disk operation**: *Open file*, *Export as file*, *Import
  directory*, exporting and importing all notes in Settings, the export directory, *Export* and *Import*
  on the UI page, adding a font, the directory of the automatic backups. Android's picker and share sheet are
  not opened any more: without the access to all files the dialog asks for it each time, and “Not now”
  chooses nothing.
- **A note opened or exported through the dialog is a real path**, so it can be kept in step with its
  file (*Update file when the note changes*) without a grant that Android may take back.
- **The share dialog of 白い熊 Commons** for *Share*: the apps as pills in an order of your own, direct
  targets, hidden apps.
- **“Access to all files” is asked for at the start** of the app by hand, once per start, when it is
  not granted; not when a widget or a shortcut opens a note, and not when another app shares or opens
  something.
- UI page: the new sections **Share dialog** and **File dialog** — their colour roles, the access with
  its state, the tag list file of the dialog's search, and the four measures of its filters.
- *Import folder* is **Import directory**.
- The old two-step *Export as file* dialog (name, ending, directory) is gone; the save dialog asks for
  all three at once.
- **Japanese for every string**: 57 strings of the fork had none (Export / Import, Automation, the
  access row and others).
- Commons `7.1.3-sk12` (was `7.1.3-sk1`; build `+023` had `sk10`, in which Android's picker still came
  where the access was missing, and `+024` had `sk11`).
- From Commons `sk12`: a file written into a chosen directory under a name that is taken gets a number
  (“x (1).zip”) in place of failing.
- This file: our history moved here from `CHANGELOG.md`, which is upstream's text again.

### Upstream Fossify Notes
Nothing new: the base is still upstream `main` at `4260b1cb`.

## 1.7.0+021 — 2026-11-22

### 白い熊 メモ
Built on Fossify Notes 1.7.0 plus upstream `main` up to `4260b1cb` (48 commits past the previous
base), and shiroikuma-commons 7.1.3-sk1 (unchanged).

**Changed**
- **Rebased onto current upstream `main`.** Upstream has cut no release after 1.7.0, so the version
  stays `1.7.0` and the fork counter simply carries on (`+021`, versionCode 130021).
- Upstream's own migration to Commons 7.1.0 → 7.1.3 now sits under the fork; it matches what `+020`
  had already done here (`is_google_play_build` in place of `hide_google_relations`), so the app
  behaves the same.
- Build tooling from upstream: Android Gradle Plugin 9.4.1 (was 9.2.1), Gradle wrapper 9.9.1,
  KSP 2.3.12, the Kotlin serialization plugin, Room 2.8.5 (was 2.8.4), ConstraintLayout 2.2.2 (was
  2.2.1), refreshed lint baselines.
- Updated translations from upstream: Arabic, Breton, Chinese (Simplified), Hebrew, Portuguese,
  Slovenian, Tamil.

**Removed**
- The `core` product flavour — upstream dropped it with the Commons 7.1.0 migration. The fork ships
  `foss`, as before.

### Upstream Fossify Notes `1.7.0`…`4260b1cb` (48 commits past the previous base)
- Migration to Commons 7.1.0 → 7.1.3 (`is_google_play_build` in place of `hide_google_relations`).
- The `core` product flavour is gone.
- Build tooling: Android Gradle Plugin 9.4.1, Gradle wrapper 9.9.1, KSP 2.3.12, the Kotlin
  serialization plugin, Room 2.8.5, ConstraintLayout 2.2.2, refreshed lint baselines.
- Translations: Arabic, Breton, Chinese (Simplified), Hebrew, Portuguese, Slovenian, Tamil.

## 1.7.0+020 — 2026-11-22

### 白い熊 メモ
Built on Fossify Notes 1.7.0 and shiroikuma-commons 7.1.3-sk1 (was 6.1.6-sk19).

**Changed**
- **Moved to Commons 7.** The app now builds against the patched Commons `7.1.3-sk1` — every fork
  patch of the 6.1.6 line (the removed "fake version" checks, the colour roles, the pills, the
  outlined switches) replayed onto upstream Commons 7.1.3.
- Commons 7 replaced the bool `hide_google_relations` with `is_google_play_build` (inverted
  meaning); the "More apps from us" menu item and the two Commons FAQ entries read the new one and
  stay hidden in this build, as before. The foss and gplay flavours define it (false / true).

**Removed**
- The unused `pretend_thank_you_installed` bool — upstream dropped the "thank you" feature locks in
  Commons 7.

Commons 7's timed donation / rating prompt never appears: the patched Commons makes it a no-op.

## 1.7.0+019 — 2026-11-21

### 白い熊 メモ
Built on Fossify Notes 1.7.0 and shiroikuma-commons 6.1.6-sk19 (was 6.1.6-sk1).

**Added**
- **Every colour is a settable role, and none is written in XML.** The UI page shows the app's own
  roles and the roles of everything Commons draws — text, text fields and pickers, buttons, dialogs,
  switches, check boxes and radio buttons, menus, lists, bars, toasts — each in the section of its
  item, each with a *Default* button in its picker.
- New roles of this app: explanations on the UI page (dim gold), the warning line, the search match,
  the checklist's drag handle and its "checked items" heading, the tab underline, the lock on a
  locked note, the locked and unlocked marks of the unlock dialog, the title, text and frame of the
  open-note cards, and six menu icon roles (open, write, share, view, lock, delete).
- **The UI page is a folding accordion with a draggable chip index.** Every section is folded by
  default; a chip jumps to its section; a long-press drags a chip, the chips reorder live and the
  sections follow. Order and fold state are stored and exported with the colours.
- An **App settings** pill on top of the UI page, and a **Maintenance** section with *Reset section
  order* and *Reset all colours*.
- **Pill menus**: every row of the ⋮ menu is a full-width outlined pill with an icon coloured by
  what the row does, a › when it opens something, and red throughout when it deletes. Every row has
  an icon now.
- A **白い熊 メモ UI** row in the ⋮ menu.
- Icons on every row of the Settings screen and of the UI page, in the menu icon colours.

**Changed**
- **Buttons are outlined pills everywhere**: dialog buttons, the Export / Import panels (Export is
  the main pill), "Show content" on a locked note, the empty checklist's action, the add-line button
  of the new-items dialog, the widget screen's OK and note picker, Regenerate.
- **Switches are the outlined pill with a solid dot**, and the floating buttons are outlined.
- Deleting a note confirms with a red pill.
- Rows that open something on the UI page and in Settings are pills that hug their label;
  explanations are dim gold with a thin rule down the left; rows are only as tall as their content.
- Automation has a section of its own on the UI page; All-files access is a pill with its state
  beneath.
- The open-note cards are framed instead of filled; the font picker's rows have icons and a line
  before *Add font…*.
- A done checklist item is drawn at full opacity in its own role instead of being faded.
- Sub-page titles and back arrows are the top-bar roles (yellow by default; the title was white).
- Launcher shortcut icons are built in code: a disc in the accent under the glyph.
- The export covers the commons colour roles and the UI page's section order and fold state.
- The build counter is zero-padded to three digits (`1.7.0+019`), so builds sort in order.

**Removed**
- The 設定 double-button in the top bar, with its colour and font role.
- **Customize colors** in Settings, along with the stock theme system (system, white and
  black-and-white themes, launcher icon colour switching) that Commons sk18 removed.

## 1.7.0+16 — 2026-09-04

### 白い熊 メモ
Built on Fossify Notes 1.7.0.

**Added**
- **Automation data door** — an exported `ContentProvider` at `shiroikuma.memo.automation` with
  `describe` / `export` / `import` / `cancel`, so 白い熊 応用管理 can back this app up together with
  its data and restore it onto a wiped phone. The caller is identified by exact package name, uid
  cross-check and a pinned signing certificate; the payload moves through a file descriptor the
  caller supplied, never a path or a URI. `import` exists only here, never as a broadcast.
- `describe` returns a header — app id, version, format `2`, minimum readable format `1`, and a
  `contains` list naming what would be lost — without exporting anything, so a caller can list this
  app and judge compatibility before streaming a byte.
- Manifest `<meta-data>` advertising the contract and format versions, readable without waking the
  app, so a frozen app can still be listed for backup.
- **`CANCEL_EXPORT` action**, routed through the exported receiver so a caller can actually reach
  it. It stops the export at an entry boundary, deletes the partial file, and answers
  `ERROR:cancelled`; it is a silent no-op when nothing is running.
- **「Use authorization token?」 switch** in the Export/Import section; the token row now appears
  only while it is on.

**Changed**
- **The automation gate ships open**: the master switch now defaults to on and the token is opt-in,
  because a pasted secret cannot survive the wipe this feature exists to recover from. A token sent
  to the app while it is not asking for one is ignored, never refused. Both checks moved into a
  single function shared by every entry point.
- **Exports are written atomically** — to `<name>.zip.part`, renamed into place only once the
  archive is complete — from the automation path and the Export/Import page alike, so a cancelled,
  failed or killed export leaves the backup directory exactly as it found it.
- Only one export runs at a time; the guard is process-local and released in a `finally`.
- An automation import is spooled to the cache and applied one archive entry at a time rather than
  read whole into memory, since the size of what arrives is the caller's choice.
- Data-door progress is driven by a timer as well as by the work — at least one message every 20
  seconds while the numbers are not moving — because the caller's descriptor may be a pipe and a
  single write can block for as long as the caller is slow to drain it.
- `<queries>` now names both 白い熊 応用管理 and 白い熊 自由作業盤: without it a reply's
  `setPackage` fails silently on Android 11+, and package visibility filtering would also make an
  invisible caller fail the identity check outright.
- The automation switches are excluded from the export in both directions, as the token already was.

**Fixed**
- **A restore could report success while the settings never reached disk.** Settings imports now
  commit synchronously: 応用管理 force-stops the app the instant an import reports success, and an
  asynchronous write was simply lost to that kill.
