# DiskZen

> See what's eating your disk. — A safe-to-delete macOS disk cleanup tool with a 7-day vault.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF.svg?logo=kotlin)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.10.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-macOS%2012%2B-black.svg?logo=apple)](https://www.apple.com/macos)

DiskZen is an open-source macOS disk-cleaning tool built with Kotlin + Compose Multiplatform Desktop. The differentiator: **everything you "delete" first lands in an in-app vault that you can restore from for 7 days** — no more accidental data loss when sweeping through `node_modules` or old `DerivedData`.

See [`docs/DiskZen-需求文档.md`](docs/DiskZen-需求文档.md) for the full PRD and [`docs/design/DESIGN.md`](docs/design/DESIGN.md) for the visual spec.

---

## Features

- **Miller-column drill-in** — click a folder, a new column slides in showing its contents. Resize columns by dragging the separators.
- **Progressive folder size** — first-pass listing is instant; recursive sums stream in column-by-column without blocking the UI.
- **Soft delete with 5-second undo toast** — delete sends to `~/Library/Application Support/DiskZen/Trash/`, recoverable for 7 days. ⌘Z undoes within the toast window.
- **Multi-select** — ⌘+click to toggle, Shift+click for a range. Batch bar appears at the bottom for bulk vault operations.
- **Smart recognition** — auto-tags `node_modules`, `DerivedData`, `.gradle`, `target`, `.next`, `.idea`, `.git` so you know what's safely re-buildable.
- **Native integrations** — Reveal in Finder, Open in Terminal, Quick Look (Space), copy path, all wired to the OS.
- **Full disk capacity panel** — sidebar shows total / used / free with a horizontal bar that turns red when low.
- **Permission guidance** — first scan of `~/Library` etc. triggers a banner with a one-click jump to System Settings → Full Disk Access.
- **Live size sync** — delete a file inside `node_modules`, all parent column sizes + the hero total + disk meter all update in real time.
- **Top-N usage bar** — shows which 8 specific items eat the most space, color-coded by file type. Hover for details.
- **Sort** — by size / name / modified time, ascending or descending, switch in the toolbar.
- **Search** — ⌘F filters the visible columns by name substring. Esc to close.
- **Vault** — recover individual items, see remaining days, sort, permanently purge with confirmation.
- **Settings** — ⌘, opens General / Trash / Advanced. Light / Dark / System theme, retention period, hidden files, system folder skipping. Persisted via `java.util.prefs` to `~/Library/Preferences/com.diskzen.app.plist`.
- **Dark mode** — full theme switching including system follow.
- **Keyboard shortcuts** — see [Keyboard reference](#keyboard-reference) below.

---

## Quick start

### Build & run

Requires JDK 17+ on the host (the Kotlin 2.3 toolchain handles up to JDK 25 at runtime).

```bash
git clone https://github.com/<your-fork>/DiskZen.git
cd DiskZen

./gradlew :composeApp:run            # dev run (with Compose Hot Reload)
./gradlew :composeApp:packageDmg     # build a DMG installer
```

### Install the app icon

Drop a 1024×1024 PNG (anything you like) and run:

```bash
./scripts/install-icon.sh ~/Downloads/your-icon.png
```

This generates a multi-resolution `.icns` for the DMG and copies the runtime PNG to the right resource path.

---

## Project layout

```
DiskZen/
├── docs/                              # PRD + DESIGN.md + design canvas exports
├── scripts/install-icon.sh            # PNG → .icns converter
├── settings.gradle.kts
├── build.gradle.kts                   # top-level: only declares plugins
├── gradle.properties
├── gradle/libs.versions.toml          # version catalog
├── composeApp/
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/composeResources/
│       │   ├── values/strings.xml     # all user-facing strings
│       │   └── drawable/              # (placeholder) shared assets
│       └── desktopMain/
│           ├── kotlin/com/diskzen/
│           │   ├── App.kt             # main + Window + 三栏装配
│           │   ├── AppState.kt        # state container (Compose state, no DI)
│           │   ├── data/store/        # Settings persistence (java.util.prefs)
│           │   ├── domain/
│           │   │   ├── disk/          # FileStore-based capacity reader
│           │   │   ├── model/         # FileItem, KindResolver
│           │   │   ├── scan/          # progressive Flow scanner + sorter
│           │   │   ├── smart/         # recognition rules
│           │   │   └── trash/         # TrashManager (move + restore + purge)
│           │   └── ui/
│           │       ├── theme/         # design tokens + dark/light schemes
│           │       ├── icons/         # ImageVector icons + AppLogo
│           │       ├── browser/       # hero + Miller column + row + search
│           │       ├── sidebar/       # locations + disk usage block
│           │       ├── detail/        # 200dp right panel
│           │       ├── toolbar/       # collapse + sort dropdown
│           │       ├── toast/         # undo + batch bar
│           │       ├── banner/        # permission banner
│           │       ├── settings/      # ⌘, window with tabs
│           │       ├── vault/         # recover/purge UI
│           │       └── welcome/       # empty state
│           └── resources/             # logback + app-icon.png
```

---

## Keyboard reference

| Key | Action |
|---|---|
| `⌘O` | Open folder |
| `⌘1` / `⌘2` | Toggle left sidebar / right detail panel |
| `⌘F` | Open search |
| `⌘Z` | Undo last delete |
| `⌘⌫` / `Delete` | Move to vault (focused or selected) |
| `⌘,` | Settings |
| `Space` | Quick Look preview |
| `Esc` | Close search / cancel scan |
| Click | Select + drill into folder |
| `⌘`+click | Toggle selection (multi-select) |
| `Shift`+click | Range select (anchor → current) |
| Right-click | Copy path / Reveal in Finder / Open in Terminal / Move to vault |

---

## Tech stack

- **Kotlin** 2.3.21 — JDK 17 target, runs on JDK 25
- **Compose Multiplatform** 1.10.0 — desktop-only target
- **Gradle** 9.4 — Kotlin DSL
- **kotlinx-coroutines** 1.10.2 — Flow for progressive scan
- **kotlinx-serialization** 1.10.0 — vault meta.json
- **material-icons-extended** 1.7.3 — Material icon set (mixed with CMP 1.10 main)
- **slf4j + logback** — logging

State management: plain `mutableStateOf` + `mutableStateListOf` in a single `AppState` class. No MVI library, no DI framework — the app is small enough that the indirection isn't worth the complexity.

---

## Roadmap

See [`tasks.md`](tasks.md) for the canonical status board. Highlights of what's next:

- [ ] Drag-and-drop to vault icon
- [ ] Treemap view (alternative visualization)
- [ ] Duplicate file detection (hash-based)
- [ ] System notifications (clean-up complete / vault expiring)
- [ ] i18n (currently zh-CN, English follows)
- [ ] iCloud file detection
- [ ] System Trash integration
- [ ] Scan result caching (sqlite)
- [ ] CLI mode: `diskzen scan ~/Downloads --json`

---

## Contributing

PRs welcome. The repo philosophy is in [`AGENTS.md`](AGENTS.md):

1. Think before coding — surface tradeoffs, don't hide confusion.
2. Simplicity first — minimum code that solves the problem.
3. Surgical changes — touch only what you must.
4. Goal-driven execution — define success criteria, loop until verified.

For non-trivial changes, open an issue first to align on approach.

---

## License

[MIT](LICENSE) © 2026 DiskZen Contributors
