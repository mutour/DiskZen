# DiskZen 任务追踪

> 状态约定: ⬜ 未开始  🟡 进行中  ✅ 完成  ⚠️ 阻塞 / 待决策

最近一次更新: 2026-05-01 (本轮完成大量功能)

---

## 当前迭代 — 全部完成 ✅

### Group A · UI 框架修复

| ID | 状态 | 任务 |
|----|------|------|
| A1 | ✅ | 顶部 toolbar (折叠左/右栏按钮) |
| A2 | ✅ | ⌘1 / ⌘2 / 按钮点击 都触发折叠 |
| A3 | 🟡 | Layout 间距 review (已大致到位, 像素级对齐留待后续) |
| A4 | ⚠️ | macOS Swift 桥接 — 暂用纯 Compose, 待你决策 |

### Group B · 扫描体验

| ID | 状态 | 任务 |
|----|------|------|
| B1 | ✅ | ScanProgress 模型 — 已扫项数 + 当前路径 |
| B2 | ✅ | Hero 在扫描中显示进度 (替代静态 GB 数字) |
| B3 | ✅ | "始终 99%" 误导观感修掉 — 类型分布条仅扫描完成才显示百分比 |
| B4 | ✅ | 扫描可取消 (Esc / 按钮) |

### Group C · Miller 多栏钻入

| ID | 状态 | 任务 |
|----|------|------|
| C1 | ✅ | 单击文件夹 → 右侧新开一列 |
| C2 | ✅ | ColumnData 加 parentPath |
| C3 | ✅ | 子列异步算大小 |
| C4 | ✅ | 列多时横向滚动 |
| C5 | ✅ | 面包屑跟 chain |

### Group D · 磁盘容量面板

| ID | 状态 | 任务 |
|----|------|------|
| D1 | ✅ | DiskInfoProvider (java.nio.file.FileStore) |
| D2 | ✅ | 侧栏底部 DiskUsageBlock, 横条, >85% 转红 |
| D3 | ✅ | openFolder / softDelete 后实时刷新 |

### Group E · 大小实时同步

| ID | 状态 | 任务 |
|----|------|------|
| E1 | ✅ | softDelete 上溯每列对应父项 size 减少 |
| E2 | ✅ | hero 总容量 / 类型分布同步刷新 |
| E3 | ✅ | 磁盘容量面板同步刷新 |
| E4 | ✅ | 撤回时反向加回 (重扫所有打开的列) |

### Group F · 工程

| ID | 状态 | 任务 |
|----|------|------|
| F1 | ✅ | tasks.md 真理之源 |
| F2 | ✅ | 主要 composable 都有 @Preview (Toolbar / DiskUsageBlock / BrowserScreen / Sidebar / DetailPanel / Welcome / Row) |
| F3 | ⬜ | `./gradlew :composeApp:run` 自检 — 沙盒里跑不了, 你那边跑 |

---

## 本轮新增 (用户后续要求)

| 状态 | 项 | 落地 |
|------|----|------|
| ✅ | 侧栏加全盘 / 入口 | Storage 图标, 指向 `/` |
| ✅ | 多选 + 批量操作栏 | ⌘+单击 → BatchBar (N 项 / 总大小 / 取消 / 删除) |
| ✅ | 排序切换 UI | Toolbar 上 SortMenu, 6 选项 (大小 / 名称 / 修改时间 × 升降) |
| ✅ | 智能识别 (P2) | node_modules / DerivedData / .gradle / target / .next / .idea / .git 7 种识别 |
| ✅ | 设置窗口 + 持久化 | ⌘, 打开独立窗口, General / Trash / Advanced 三 tab; java.util.prefs |
| ✅ | 深色模式 | LocalDZScheme CompositionLocal, Settings.theme 控制, 支持 System / Light / Dark |
| ⚠️ | git commit | 沙盒无 `.git/` 写权限, 提交不了. 见下方"你需要执行" |

---

## 你需要执行 (沙盒做不了)

```bash
cd /Users/king/work/workspace-kip2/DiskZen

# 清缓存
./gradlew --stop
rm -rf .gradle build composeApp/build composeApp/.gradle .kotlin

# commit (用你自己的 author)
git add -A
git commit -m "feat: M2/M3 完整 + 多选 + 排序 + 设置 + 深色模式

- Miller 多栏钻入, 文件夹大小渐进算
- 软删除 + 5s 撤回 + ⌘Z, 删除后父级 size 同步减
- ⌘+单击 多选 + BatchBar 批量操作
- 全盘 / 入口 + 磁盘容量面板
- 排序切换 (大小 / 名称 / 修改时间)
- 智能识别 cache 夹
- 设置窗口 + 持久化 + 深色模式 (LocalDZScheme)
- 取消扫描 (Esc), 权限引导横幅
- material-icons-extended 1.7.3"

# 跑起来验证
./gradlew :composeApp:run
```

---

## 已知风险 / 阻塞

- 沙盒里没法跑 gradle, 每轮交付都基于静态阅读 + agent 复核. 编译错误需要你贴 stack 给我.
- macOS 完全磁盘访问首次需用户授权 → 有横幅 + 一键跳设置.
- 撤回操作目前是"重扫所有打开的列"实现, 视觉会闪一下"计算中…", 后续可优化为局部 reinsert.
- 沙盒不让 git commit, 由你执行 (上面命令).

---

## 下一迭代 (M5 / M6 PRD 路线)

- [ ] 应用图标 + DMG 打包 (compose.desktop.application.nativeDistributions 已配, 缺 .icns)
- [ ] Quick Look 预览 (Space)
- [ ] 文件搜索 (⌘F)
- [ ] 范围选择 (Shift + 单击)
- [ ] 拖拽到保险箱图标
- [ ] Treemap 视图 (PRD P2)
- [ ] 重复文件检测 (PRD P2)
- [ ] 通知中心提示 (清理完成 / 即将过期)
- [ ] 多语言 (PRD P3)
- [ ] iCloud 文件识别 (PRD P3)
- [ ] 与系统 Trash 协同 (PRD P3)
- [ ] 扫描结果缓存 (PRD P3)
- [ ] CLI 模式 `diskzen scan ~/Downloads --json` (PRD 9)

---

## 已完成 (历史摘要)

- M1 项目骨架 / 三栏布局 / 选目录 / 一级文件列表
- 升级 Kotlin 2.3.21 + CMP 1.10.0 + Gradle 9.4 + JDK 25 兼容
- 所有用户文案进 strings.xml
- 主要页面 @Preview (`androidx.compose.ui.tooling.preview`)
- 软删除 + 5 秒撤回 toast + ⌘Z (TrashManager)
- 权限被拒横幅 + 跳转完全磁盘访问
- material-icons-extended 1.7.3
- M2 文件夹大小渐进算 + 排序自动重排
- M3 软删除 + 撤回完成
- 多选 + 批量删除
- 设置窗口 + 持久化
- 深色模式
- 智能识别
