# DiskZen 产品需求文档 (PRD)

| 项目        | 内容                                       |
| ----------- | ------------------------------------------ |
| 产品名称    | DiskZen                                    |
| 产品定位    | macOS 端可视化磁盘清理工具, 支持安全恢复    |
| 文档版本    | v0.1                                       |
| 更新日期    | 2026-05-01                                 |
| 负责人      | DiskZen Contributors                       |
| 技术栈      | Kotlin + Compose Multiplatform for Desktop |

---

## 1. 产品概述

### 1.1 一句话定位

> **DiskZen — 看得清、删得放心的 Mac 磁盘清理工具.**

### 1.2 背景与动机

macOS 用户长期面临磁盘空间不足的困扰, 现有解决方案存在以下痛点:

- **Finder 原生体验差**: 不显示文件夹累计大小, 需逐个右键"显示简介", 效率极低.
- **DaisyDisk / CleanMyMac 等付费工具门槛高**: 普通用户对一次性付费或订阅敏感.
- **GrandPerspective / OmniDiskSweeper 等免费工具 UI 老旧**: 不够现代, 操作不直观.
- **所有清理工具的共同风险**: 删除即不可逆 (即使有系统 Trash, 长期使用后用户也容易清空), 误删后恢复成本高.

DiskZen 的核心差异点是 **"看得清的可视化 + 删得放心的软删除回收站"**.

### 1.3 目标用户

| 用户类型     | 特征                                       | 核心诉求                       |
| ------------ | ------------------------------------------ | ------------------------------ |
| 开发者       | 大量缓存文件 (node_modules, DerivedData)   | 快速定位大文件夹, 批量清理     |
| 设计师 / 创作者 | 视频、PSD、素材库占用大                    | 按文件类型筛选, 预览后再决定   |
| 普通办公用户 | 不熟悉文件系统, 对误删极度敏感             | 一键扫描, 安全回收站           |

### 1.4 核心价值主张

1. **看得清** — 文件夹累计大小可视化 (横条占比 + 数值), 一眼定位空间黑洞.
2. **删得放心** — 应用内软删除回收站, 7 天内可一键恢复到原路径.
3. **跑得快** — 异步流式扫描, 边扫边显示, 不卡死.
4. **像 Mac 原生** — 三栏布局、原生菜单栏、深色模式, 符合 macOS 设计规范.

---

## 2. 用户故事 (User Stories)

| ID  | 角色   | 我想要                                 | 以便于                       |
| --- | ------ | -------------------------------------- | ---------------------------- |
| US-01 | 开发者 | 选择 ~ 目录扫描所有大文件夹             | 快速找到 node_modules 这类缓存 |
| US-02 | 开发者 | 多选文件夹批量删除                     | 一次清理多个无用项目          |
| US-03 | 普通用户 | 删错后能恢复                          | 避免重要文件丢失              |
| US-04 | 设计师 | 按文件类型筛选 (视频/图片/压缩包)       | 集中清理某一类大文件          |
| US-05 | 所有用户 | 看到扫描进度                          | 知道还要等多久                |
| US-06 | 所有用户 | 钻进子目录继续看                      | 逐层定位空间占用              |
| US-07 | 所有用户 | 设置回收站保留时长                    | 控制磁盘占用                  |
| US-08 | 所有用户 | 在 Finder 中显示某个文件               | 进一步操作或确认              |

---

## 3. 功能需求

### 3.1 优先级总览

| 优先级 | 版本     | 包含功能                                                                |
| ------ | -------- | ----------------------------------------------------------------------- |
| P0     | MVP v1.0 | 目录选择、递归扫描、列表展示与排序、软删除、回收站恢复、基本设置        |
| P1     | v1.1     | 大小可视化条、详情面板、文件类型筛选、Finder 集成、深色模式             |
| P2     | v2.0     | Treemap 可视化、重复文件检测、智能推荐 (开发缓存识别)、定时扫描提醒     |
| P3     | 后续     | iCloud 文件识别、与系统 Trash 协同、扫描结果缓存、多语言                |

### 3.2 P0 功能详细规格

#### F-01 目录选择

- 通过菜单 `File → Open Folder…` 或主界面"Choose Folder"按钮调起 macOS 原生 `NSOpenPanel`.
- 支持快捷键 `⌘O`.
- 侧边栏内置快捷入口: `Home`, `Downloads`, `Desktop`, `Documents`, `Applications`.
- 记录最近 5 次打开的目录, 通过 `File → Open Recent` 访问.
- 首次访问受保护目录 (Documents / Desktop / Downloads) 时, 由系统弹出权限请求.

#### F-02 递归扫描

- 使用 `java.nio.file.Files.walk()` 在 `Dispatchers.IO` 线程池中执行.
- 扫描结果通过 Kotlin `Flow` 渐进推送给 UI 层, 不阻塞界面.
- **两阶段扫描策略**:
  1. **第一阶段** (即时): 列出当前目录的直接子项, 文件大小直接读取, 文件夹大小先显示为"计算中…".
  2. **第二阶段** (后台): 递归累加每个子文件夹的大小, 计算完一个刷新一行.
- 异常处理: 权限不足、符号链接、特殊文件 (socket, fifo) 不抛错, 静默跳过并记录到日志.
- 扫描过程可随时取消 (`Cancel` 按钮).

#### F-03 文件列表展示

- 列表列: `图标` `名称` `大小` `修改时间` `占比横条`.
- 默认按 `大小` 降序排序, 文件夹与文件混合排列 (不分组, 但文件夹有不同图标).
- 支持点击列头切换排序字段与升降序.
- 双击文件夹: 进入下一级, 面包屑同步更新.
- 双击文件: 在 Finder 中显示该文件 (调用 `Desktop.browseFileDirectory`).
- 单选 / 多选 (`⌘ + click`, `Shift + click`) 支持.
- 大目录用 `LazyColumn` 虚拟列表, 保证 10 万 + 项流畅滚动.

#### F-04 软删除机制

- 删除按钮位置: 详情面板底部, 以及右键菜单 `Move to DiskZen Trash`.
- 触发删除时弹出 sheet 确认:
  > Move N items (X.X GB) to DiskZen Trash?
  > You can restore them within 7 days.
- 实现逻辑:
  1. 在 `~/Library/Application Support/DiskZen/Trash/` 下以 UUID 命名子目录.
  2. 将原文件 / 文件夹 `Files.move()` 到该子目录.
  3. 同时写入元数据文件 `meta.json`, 记录: 原路径、删除时间、原始大小、文件类型.
- 失败处理: 跨卷移动失败时回退到 `copy + delete` 策略, 并提示用户.

#### F-05 回收站与恢复

- 侧边栏"回收站"入口实时显示已删除项数量.
- 回收站视图列出所有软删除项, 显示原路径、删除时间、剩余天数.
- 单项 / 批量 `Restore` 按钮 — 将文件 move 回原路径, 若原路径已存在同名文件则追加 ` (1)` 后缀.
- `Empty Trash` 按钮 — 二次确认后真正物理删除.
- 自动清理: 后台任务每天检查, 超过保留期 (默认 7 天) 的条目物理删除.

#### F-06 设置

| 设置项               | 默认值        | 说明                                   |
| -------------------- | ------------- | -------------------------------------- |
| Trash retention      | 7 days        | 回收站保留天数, 可选 1/7/30/Never      |
| Trash size limit     | Unlimited     | 回收站容量上限, 超限 LRU 清理           |
| Theme                | Follow system | Light / Dark / System                  |
| Show hidden files    | Off           | 是否显示 `.` 开头的文件                 |
| Skip system folders  | On            | 自动跳过 `/System`, `/private` 等       |

---

## 4. 信息架构与页面设计

### 4.1 信息架构

```
DiskZen (主窗口)
├── Sidebar (左)
│   ├── Quick Locations (Home / Downloads / ...)
│   ├── Recent Folders
│   └── DiskZen Trash (动态徽标)
├── Main Content (中)
│   ├── Toolbar (面包屑 + 排序 + 筛选 + 视图切换)
│   ├── File List
│   └── Status Bar (扫描状态 / 总大小)
└── Detail Panel (右, 可折叠)
    ├── 缩略图 / 图标
    ├── 元数据 (路径 / 大小 / 时间 / 权限)
    └── 操作按钮 (Reveal in Finder / Delete)
```

### 4.2 主要页面

#### P-01 欢迎页 (Empty State)

未选择目录时显示, 居中卡片包含:

- DiskZen logo + tagline: *"See what's eating your disk."*
- 主按钮 `Choose a Folder to Scan`
- 次按钮 `Scan Home Folder` (一键扫描 ~)
- 底部提示: *"Files you delete go to DiskZen Trash and can be restored within 7 days."*

#### P-02 扫描中

主内容区显示扫描进度:

- 顶部进度条 (不确定模式, 因为总数未知)
- 文本 `Scanning…  12,453 items found  ·  45.2 GB so far`
- 当前正在扫描的路径 (文字滚动)
- `Cancel` 按钮

#### P-03 主浏览页

三栏布局, 详见第 1 节示意图. 关键交互:

- 面包屑可点击任意一级回退.
- 列表项 hover 显示淡灰背景, 选中显示主题色背景.
- 占比横条颜色: 绿 (<10%) / 黄 (10-30%) / 橙 (30-60%) / 红 (>60%).

#### P-04 回收站页

- 顶栏: `← Back to Files`  `Empty Trash`
- 列表列: `名称` `原路径` `大小` `删除时间` `剩余天数` `操作 (Restore)`
- 底部状态: `12 items  ·  2.3 GB  ·  oldest expires in 3 days`

#### P-05 设置窗口

- 独立窗口 (非 sheet), 调起方式 `⌘,` 或菜单 `DiskZen → Settings…`
- 分 Tab: `General` / `Trash` / `Advanced`
- macOS 原生设置窗口风格 (左右两栏, 标签 + 表单)

### 4.3 视觉规范

- **字体**: SF Pro (macOS 系统默认), 列表正文 13pt, 标题 15pt.
- **主色**: macOS 系统蓝 (`#007AFF`), 自适应深色模式.
- **行高**: 列表行 28pt (紧凑) / 36pt (宽松, 可设置).
- **图标**: SF Symbols 风格, 使用 `compose-icons` 库引入 SF Symbols 替代品.
- **圆角**: 列表项 6pt, 按钮 6pt, 卡片 10pt.

---

## 5. 非功能需求

### 5.1 性能

| 指标             | 目标                                       |
| ---------------- | ------------------------------------------ |
| 启动时间         | 冷启动 < 1.5s                              |
| 扫描 100 GB 目录 | 第一阶段 < 1s, 第二阶段后台 < 30s          |
| 列表滚动         | 10 万行流畅 60fps                          |
| 内存占用         | 100 万项扫描结果常驻 < 500 MB              |
| 删除 1 GB 文件   | < 500ms (同卷 move 操作)                   |

### 5.2 安全与隐私

- 不上传任何用户文件、路径、元数据到云端.
- 不内置任何分析 SDK (匿名崩溃报告需用户主动开启).
- 软删除回收站使用应用沙盒目录, 其他应用不可访问.
- 永远不主动删除以下路径: `/System`, `/Library`, `/private`, `/usr`, `~/Library/Mobile Documents` (iCloud).

### 5.3 兼容性

- macOS 12 (Monterey) 及以上.
- 同时支持 Apple Silicon (arm64) 与 Intel (x86_64), 通过 universal binary 分发.
- JDK 17+ (随应用打包, 用户无需单独安装).

### 5.4 可用性

- 支持完整键盘导航 (`Tab` / 方向键 / `Enter` / `Space`).
- 支持 VoiceOver.
- 支持系统级深色模式自动切换.
- 全文案默认英文, 预留 i18n 接口.

---

## 6. 技术方案要点

### 6.1 技术栈

```
- 语言:   Kotlin 2.0+
- UI 框架: Compose Multiplatform 1.7+ (Desktop only)
- 构建:   Gradle Kotlin DSL
- JDK:    OpenJDK 17 (打包时通过 jpackage 内嵌)
- 异步:   Kotlin Coroutines + Flow
- 序列化: kotlinx.serialization (用于 meta.json)
- 日志:   slf4j + logback
- 测试:   JUnit 5 + Compose UI Test
```

### 6.2 模块划分

```
diskzen/
├── composeApp/
│   └── src/desktopMain/kotlin/
│       ├── ui/            # Compose 组件与页面
│       │   ├── home/
│       │   ├── browser/
│       │   ├── trash/
│       │   └── settings/
│       ├── domain/        # 业务模型与用例
│       │   ├── scan/
│       │   ├── trash/
│       │   └── settings/
│       ├── data/          # 文件系统访问与持久化
│       │   ├── fs/
│       │   └── store/
│       └── App.kt         # 应用入口
└── build.gradle.kts
```

### 6.3 关键技术选型说明

- **状态管理**: 不引入 MVI 库, 直接使用 Compose `State` + `ViewModel` 模式. 简单够用.
- **依赖注入**: 不引入 Koin / Hilt, 用顶层 `object AppModule` 手动管理. 项目规模不需要.
- **持久化**: 设置使用 `java.util.prefs.Preferences` (写入 `~/Library/Preferences/com.diskzen.app.plist`); 回收站元数据用 JSON 文件.
- **打包**: `compose.desktop.application.nativeDistributions { targetFormats(Dmg) }`.

### 6.4 性能关键路径

1. **扫描**: `Files.walk()` 单线程足够 (磁盘 IO bound), 不要并发遍历同一磁盘.
2. **大小计算**: 使用 `BasicFileAttributes` 一次性读取, 避免重复系统调用.
3. **UI 更新**: Flow 推送时使用 `conflate()` 或 `sample(100ms)` 节流, 避免 UI 过度重组.
4. **列表**: 必须 `LazyColumn` + 稳定 `key` (用文件路径).

---

## 7. 开发里程碑

| 里程碑 | 时间   | 交付内容                                                              |
| ------ | ------ | --------------------------------------------------------------------- |
| M1     | 第 1 周 | 项目骨架, 三栏布局, 选目录, 列出一级文件 (无大小计算)                   |
| M2     | 第 2 周 | 异步递归扫描, 文件夹大小计算, 排序                                     |
| M3     | 第 3 周 | 软删除 + 回收站 + 恢复 + 自动清理                                       |
| M4     | 第 4 周 | 详情面板, 占比横条, 设置窗口, 深色模式                                  |
| M5     | 第 5 周 | DMG 打包, 应用图标, 关于页, 内测                                        |
| M6     | 第 6 周 | Bug 修复, 性能优化, 1.0 正式版发布                                      |

---

## 8. 风险与依赖

| 风险                                | 影响 | 缓解措施                                          |
| ----------------------------------- | ---- | ------------------------------------------------- |
| macOS 权限弹窗影响首次体验           | 中   | 欢迎页文案明确说明会有权限请求                    |
| 跨卷 move 失败 (软删除)              | 高   | 检测到跨卷时退化到 copy + delete, 并提示          |
| 大目录扫描慢导致用户认为卡死         | 高   | 第一阶段必须 < 1s 给出反馈, 显示进度文字          |
| Compose Desktop macOS 原生菜单 bug   | 中   | 提前验证菜单栏与快捷键支持                        |
| App Store 沙盒限制访问任意目录       | 高   | v1.0 不上架 App Store, 直接 DMG 分发              |
| 软删除占用磁盘反而更多               | 中   | 设置回收站容量上限 + 默认 7 天清理                |

---

## 9. 待定事项 (Open Questions)

1. 是否需要支持扫描结果导出为 CSV / JSON?
2. 应用图标设计方向: 极简几何 (类似 Things) 还是拟物 (类似 DaisyDisk)?
3. 是否需要 Sparkle 框架做应用内自动更新? (v1.0 可暂缓)
4. 定价模式: 完全免费 / 付费一次性 / 免费 + 高级版订阅?
5. 是否需要 CLI 模式 (`diskzen scan ~/Downloads --json`) 给开发者用?

---

## 10. 附录

### 10.1 竞品对照

| 工具             | 价格     | 可视化      | 软删除恢复 | UI 现代度 |
| ---------------- | -------- | ----------- | ---------- | --------- |
| DaisyDisk        | $9.99    | 环形 treemap | ✗          | 高        |
| GrandPerspective | 免费     | 方块 treemap | ✗          | 低        |
| OmniDiskSweeper  | 免费     | 列表        | ✗          | 中        |
| CleanMyMac       | $39.95/年 | 类别仪表盘  | ✗          | 高        |
| **DiskZen**      | TBD      | 列表 + 横条 | **✓**      | 高        |

### 10.2 术语表

- **软删除 (Soft Delete)**: 文件从原位置移动到应用管理的隔离区, 但未真正释放磁盘空间, 可恢复.
- **物理删除 (Hard Delete)**: 调用文件系统 unlink, 真正释放磁盘空间, 不可恢复.
- **第一阶段扫描**: 仅遍历当前层级, 立即返回结果.
- **第二阶段扫描**: 后台递归累加子目录大小.
