# DiskZen

> See what's eating your disk. — macOS visual disk cleanup with a 7-day safety vault.

DiskZen is a macOS disk-cleaning tool built with Kotlin + Compose Multiplatform for Desktop. The differentiator: **safe to delete** — every removal first goes into an in-app vault that you can restore from for 7 days, before any bytes are actually unlinked.

See [`docs/DiskZen-需求文档.md`](docs/DiskZen-需求文档.md) for the full PRD and [`docs/design/DESIGN.md`](docs/design/DESIGN.md) for the visual spec.

---

## Status — milestone 1 complete

M1 deliverable (per the PRD's milestone table) is done:

- Project skeleton (Kotlin 2.3.21 + Compose Multiplatform 1.10.0 + Gradle 9.4 wrapper)
- Three-pane layout: 196dp sidebar / flex main / 200dp detail panel
- macOS title bar with collapse buttons (⌘1 / ⌘2)
- Folder picker (native `NSOpenPanel` via AWT FileDialog) — invoked from File → Open Folder…, sidebar "Choose Folder", Welcome screen, or `⌘O`
- Welcome / empty state screen
- First-level directory listing (no recursive size yet — that arrives in M2)
- Hero strip with breadcrumb, total size, and kind-distribution bar
- Detail panel with kind-coloured cover, metadata grid, and primary/secondary actions
- File-kind classifier (folder / video / archive / image / doc / audio) driving icon and accent colour

What's intentionally **not** in M1: recursive folder size, two-phase scan, multi-select, soft-delete vault, settings window, dark mode. Those are M2–M4.

---

## Building & running

Requires JDK 17+ on the host (Kotlin 2.3 supports JDK up to 25, bytecode targets 17 for broad compatibility).

```bash
./gradlew :composeApp:run            # dev run, with Compose Hot Reload bundled
./gradlew :composeApp:packageDmg     # produce DiskZen.dmg under composeApp/build/
```

`@Preview` UI 预览: 在 IntelliJ IDEA / Android Studio 中打开任一带 `@Preview` 的 composable, 侧栏会渲染. Compose Hot Reload (CMP 1.10 起内置) 让 `:composeApp:run` 期间编辑代码即时生效, 不必重启.

文案本地化: 所有用户文案集中在 `composeApp/src/commonMain/composeResources/values/strings.xml`. 增加 `values-en/strings.xml` 即可加英文版.

升级 Kotlin / Compose 版本后, 一定要先 clean 再跑, 否则旧的资源生成缓存会让 `import com.diskzen.resources.*` 报红:

```bash
./gradlew --stop
rm -rf .gradle build composeApp/build composeApp/.gradle
./gradlew :composeApp:run
```

---

## Layout

```
DiskZen/
├── docs/                              # PRD + DESIGN.md + 设计稿原型
├── settings.gradle.kts
├── build.gradle.kts                   # 顶层只声明插件
├── gradle.properties
├── gradle/libs.versions.toml          # 版本目录
├── composeApp/
│   ├── build.gradle.kts
│   └── src/desktopMain/
│       ├── kotlin/com/diskzen/
│       │   ├── App.kt                 # main + Window + 三栏装配
│       │   ├── AppState.kt            # 顶层 Compose state
│       │   ├── domain/
│       │   │   ├── model/             # FileItem, KindResolver
│       │   │   └── scan/Scanner.kt    # M1: 仅列出直接子项
│       │   └── ui/
│       │       ├── theme/             # 设计 token + 格式化
│       │       ├── icons/DZIcons.kt   # SVG → Compose Canvas
│       │       ├── window/            # 标题栏 + 折叠按钮
│       │       ├── sidebar/
│       │       ├── browser/           # Hero + Miller column + Row
│       │       ├── detail/
│       │       └── welcome/
│       └── resources/logback.xml
```

---

## License

TBD.
