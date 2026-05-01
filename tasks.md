# DiskZen 任务追踪

> 状态约定: ⬜ 未开始  🟡 进行中  ✅ 完成  ⚠️ 阻塞 / 待决策
> 这是真理之源 — 每完成一项就把状态更新.

最近一次更新: 2026-05-01

---

## ✅ 已完成 (M1 / M2 / M3 / M4 / 多数 M5)

### Group A · UI 框架

| ID | 状态 | 任务 |
|----|------|------|
| A1 | ✅ | 顶部 toolbar (折叠左/右栏 + 标题 + 排序下拉) |
| A2 | ✅ | ⌘1 / ⌘2 折叠 (键盘 + 按钮) |
| A3 | 🟡 | 像素级与 design canvas 对齐 (大致到位, 留待视觉打磨阶段) |
| A4 | ⚠️ | macOS Swift 桥接 — 待你决策, 现在用纯 Compose 全覆盖 |

### Group B · 扫描

| ID | 状态 | 任务 |
|----|------|------|
| B1 | ✅ | ScanProgress (已扫项数 + 当前路径) |
| B2 | ✅ | Hero 扫描中显示进度文本 |
| B3 | ✅ | 类型分布条改 Top-N 占用项 (修"99% 是 Folder"误导) |
| B4 | ✅ | 扫描可取消 (Esc / 按钮) |

### Group C · Miller 多栏

| ID | 状态 | 任务 |
|----|------|------|
| C1 | ✅ | 单击文件夹钻入新列 |
| C2 | ✅ | ColumnData.parentPath, 列宽存 AppState |
| C3 | ✅ | 子列 Flow 异步算大小 |
| C4 | ✅ | 横向滚动 + 拖拽分隔条改宽 (140-800dp) |
| C5 | ✅ | 面包屑跟 chain |
| C6 | ✅ | 钻入时新列 scrollToItem(0) |
| C7 | ✅ | 父列里"已钻入项"浅蓝底高亮 |

### Group D · 磁盘容量

| ID | 状态 | 任务 |
|----|------|------|
| D1 | ✅ | DiskInfoProvider (java.nio.file.FileStore) |
| D2 | ✅ | 侧栏底部 DiskUsageBlock, >85% 转红 |
| D3 | ✅ | openFolder / softDelete 后刷新 |

### Group E · 大小同步

| ID | 状态 | 任务 |
|----|------|------|
| E1 | ✅ | softDelete 上溯每列父项 size 减少 |
| E2 | ✅ | hero 总容量从 columns[0] 重算 |
| E3 | ✅ | 磁盘面板同步刷新 |
| E4 | ✅ | 撤回反向加回 (重扫所有打开的列) |
| E5 | ✅ | 修跳位: 删 propagateSizeUpward, 不让子列扫描中部分总和缩水父列 |

### Group F · 工程

| ID | 状态 | 任务 |
|----|------|------|
| F1 | ✅ | tasks.md 真理之源 |
| F2 | ✅ | 主要 composable 都有 @Preview |
| F3 | ⬜ | `./gradlew :composeApp:run` 自检 (沙盒跑不了, 你那边跑) |
| F4 | ✅ | git commit 通道 (锁清理 + delete 授权) |

### 文件浏览能力

| 状态 | 项 |
|------|------|
| ✅ | 全盘 / 入口 (Storage 图标) |
| ✅ | ⌘+单击 多选 (toggle), Shift+单击 范围选 |
| ✅ | BatchBar (N 项 / 总大小 / 取消 / 删除) |
| ✅ | 排序: 大小 / 名称 / 修改时间 × 升降, 8 选项 |
| ✅ | 智能识别 7 种 (node_modules / DerivedData / .gradle / target / .next / .idea / .git) |
| ✅ | 右键: 拷贝路径 / Finder / 终端 / 移到保险箱 |
| ✅ | 行 hover 出现 [Finder][Trash] 微按钮 |
| ✅ | Space 调 macOS Quick Look 预览 |
| ✅ | ⌘F 搜索, 子串过滤可见列, Esc 退出 |

### 软删除 / 保险箱

| 状态 | 项 |
|------|------|
| ✅ | TrashManager: ~/Library/Application Support/DiskZen/Trash/<uuid>/ |
| ✅ | 5 秒 Toast + ⌘Z 撤回 |
| ✅ | 保险箱视图: 行可点选, 路径列 weight 让恢复按钮恒可见 |
| ✅ | 单项 Restore / 永久删除 / 在 Finder 中显示 |
| ✅ | 排序下拉 (删除时间 / 名称 / 大小 / 剩余 × 升降) |
| ✅ | 清空保险箱 + 二次确认 |
| ✅ | 启动时 purgeExpired (>7 天) |

### 设置 / 主题

| 状态 | 项 |
|------|------|
| ✅ | ⌘, 设置窗口 (General / Trash / Advanced) |
| ✅ | 持久化到 ~/Library/Preferences/com.diskzen.app.plist (java.util.prefs) |
| ✅ | Light / Dark / System 主题切换 (LocalDZScheme CompositionLocal) |
| ✅ | 跟随系统深色 (isSystemInDarkTheme) |

### 权限 / 引导

| 状态 | 项 |
|------|------|
| ✅ | 权限被拒横幅 (黄色), 一键跳到 系统设置 → 完全磁盘访问 |
| ✅ | 欢迎页 (空状态) |

### 应用图标 / 打包

| 状态 | 项 |
|------|------|
| ✅ | AppLogo 组件 (从 desktopMain/resources 读 PNG, 失败回退 Blurple 占位) |
| ✅ | scripts/install-icon.sh: 一键 PNG → 多分辨率 .icns + 复制到位 |
| ✅ | macOS DMG 包配置 (compose.desktop.application.nativeDistributions, 条件加载 .icns) |
| 🟡 | 用户跑 install-icon.sh 把真图落到位 (你那边一行命令) |

---

## 下一迭代 (P2 / P3 待办)

- [ ] 拖拽到保险箱图标 (Compose Desktop drag&drop, 实验 API)
- [ ] Treemap 视图 (P2, 大改)
- [ ] 重复文件检测 (P2, 哈希比对, 大改)
- [ ] 通知中心提示 — 清理完成 / 即将过期 (AWT TrayIcon)
- [ ] 多语言 (P3) — 加 values-en/strings.xml
- [ ] iCloud 文件识别 (P3) — 检查 `~/Library/Mobile Documents` 路径
- [ ] 与系统 Trash 协同 (P3) — `osascript` move to Finder Trash
- [ ] 扫描结果缓存 (P3) — sqlite 持久化扫描结果, 重启免重扫
- [ ] CLI 模式 `diskzen scan ~/Downloads --json` (P3, 单独 entry point)
- [ ] 像素级 design canvas 对齐 (A3)
- [ ] macOS Swift 原生桥 (A4, 待决策)

---

## 已知风险 / 阻塞

- 沙盒里没法跑 gradle, 每轮交付都基于静态阅读 + agent 复核. 编译错误需要你贴 stack 给我 (前 5-10 行就够).
- macOS 完全磁盘访问首次需用户授权 → 横幅 + 一键跳设置.
- 撤回操作目前是"重扫所有打开的列", 视觉会闪一下"计算中…", 后续可优化为局部 reinsert.
- 沙盒对 `.git/` 默认无写权限, 需要 `mcp__cowork__allow_cowork_file_delete` 授权 (你点同意即可).

---

## 键盘快捷键参考

| 键 | 功能 |
|---|---|
| ⌘O | 选目录 |
| ⌘1 / ⌘2 | 折叠左侧栏 / 详情面板 |
| ⌘F | 打开搜索 |
| ⌘Z | 撤回最近一次删除 |
| ⌘⌫ / Delete | 移到保险箱 (focused 或 selected) |
| ⌘, | 设置 |
| Space | Quick Look 预览 |
| Esc | 关闭搜索 / 取消扫描 |
| 单击 | 选中 + 钻入文件夹 |
| ⌘+单击 | 加入多选 (toggle) |
| Shift+单击 | 范围选 (anchor → 当前) |
| 右键 | 拷贝路径 / Finder / 终端 / 移到保险箱 |

---

## 提交建议

每轮变更结束后, 你那边一条命令:

```bash
cd <repo-root>
git add -A
git commit -m "feat: 范围选 + Quick Look + ⌘F 搜索"
```
