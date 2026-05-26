# DiskZen 设计规范 (DESIGN.md)

> 版本 v1.0 · macOS 磁盘清理工具 · 主方向: Candy Drives + Discord Blurple + Miller Columns

---

## 1. 设计理念

DiskZen 是一款给 macOS 开发者用的磁盘清理工具. 设计目标三句话:

1. **"一眼看清谁占大头"** — 大小前置, 数字带表格数字字体, 视觉上权重最重
2. **"删除要快, 但更要安全"** — 三层防护: 明确按钮 → Toast 5 秒撤回 → 保险箱 7 天兜底
3. **"克制的彩色"** — 用 Discord 调色板的纪律感: 一种主色 (Blurple), 配色仅用于文件类型区分, 不为装饰

不做的事:
- ❌ 不做"AI 风"的渐变背景
- ❌ 不做无意义的 emoji 和 sticker
- ❌ 不做圆环饼图 (空间利用率低, 不利于扫读)
- ❌ 不做需要解释的隐喻 (火焰图, 树状图等仅作为高级视图)

---

## 2. 色彩 Palette

### 2.1 主色 (Brand)

| Token | Hex | 用途 |
|---|---|---|
| `--blurple` | `#5865F2` | **主色**. 选中态高亮, 主按钮, 数字强调 |
| `--blurple-light` | `#7983F5` | 渐变端点 (详情面板封面) |
| `--blurple-soft` | `rgba(88,101,242,0.10)` | 选中态行底色 (focused 但未 hi) |
| `--blurple-hover` | `rgba(88,101,242,0.05)` | hover 态行底色 |

### 2.2 中性色 (Neutrals · Light)

| Token | Hex | 用途 |
|---|---|---|
| `--bg` | `#FAF7F2` | 窗口背景 (略微暖) |
| `--content-bg` | `#FFFFFF` | 内容区 / 卡片底 |
| `--sidebar-bg` | `#F4EFE6` | 侧栏 / 详情面板 (暖灰) |
| `--text` | `#1B1A1F` | 主文本 |
| `--text-muted` | `#6E6B72` | 次级文本 / 元数据 |
| `--text-faint` | `#A39FA8` | 占位 / 辅助说明 |
| `--border` | `rgba(20,15,30,0.08)` | 1px 分隔线 |
| `--border-strong` | `rgba(20,15,30,0.14)` | 卡片边缘 / 按钮边 |

### 2.3 辅助色 (仅用于文件类型区分)

文件类型颜色严格映射, 不可用于装饰:

| Kind | Hex | Token |
|---|---|---|
| folder | `#5865F2` | blurple |
| video | `#EB459E` | fuchsia |
| archive | `#F0B232` | yellow |
| image | `#23A55A` | green |
| doc | `#5865F2` | blurple (与 folder 同色, 因都是"内容容器") |
| audio | `#F23F42` | red |

### 2.4 状态色

| Token | Hex | 用途 |
|---|---|---|
| `--success` | `#23A55A` | 保险箱图标 / 成功 toast |
| `--warning` | `#F0B232` | 即将过期 / 旧文件提示 |
| `--danger` | `#F23F42` | 删除按钮 / 永久删除警告 |

---

## 3. 字体 Typography

### 3.1 字体栈

```css
font-family: -apple-system, "PingFang SC", "SF Pro", system-ui, sans-serif;
/* 数字与代码 */
font-family: "SF Mono", Menlo, "JetBrains Mono", monospace;
```

中文优先 PingFang SC, 英文 SF. 数字一律使用 `font-variant-numeric: tabular-nums` 保证对齐.

### 3.2 尺寸阶 (Type Scale)

| Token | Size | Line | 用途 |
|---|---|---|---|
| `display` | **36px / 700 / -1.2px** | 1 | 总容量数字 |
| `h1` | 18px / 700 | 1.3 | 页面标题 |
| `h2` | 14px / 700 | 1.3 | 侧栏品牌名 / 详情面板标题 |
| `body` | 13px / 500 | 1.4 | 侧栏项 / 主菜单 |
| `body-sm` | 12px / 500 | 1.4 | 详情面板 / 按钮 |
| `caption` | 11.5px / 500 | 1.4 | 表格行 / 面包屑 |
| `meta` | 11px / 500 | 1.5 | 元数据 (修改时间, 路径) |
| `mono` | 10.5px / 500 | 1 | 大小数字 / kbd |
| `micro` | 10px / 700 | 1 | section 标签 (大写, letter-spacing 0.5–1) |
| `nano` | 9.5px / 700 | 1 | 角标 / 徽章 |

### 3.3 字重规则

- 大小数字 > 5GB: **700** · > 1GB: **500** · 其他: **400**
- 选中行: name **600**, 其他行: **500**
- 表头 / 标签: **600–700**, 大写, letter-spacing 0.3–1px

---

## 4. 间距 Spacing

8px 基线网格. 但行高密度更紧凑 (开发者工具风格).

| Token | px | 用途 |
|---|---|---|
| `xs` | 4 | 行内 gap, 紧密元素 |
| `sm` | 6 | icon ↔ 文本 |
| `md` | 8 | 标准 gap |
| `lg` | 10 | 卡片内边距 |
| `xl` | 14 | 标题栏内边距 / panel padding |
| `2xl` | 20 | hero 区块内边距 |

### 4.1 行高 (List Density)

- **紧凑** (默认): 26px — 多栏列表 / 大批量数据
- **舒适**: 32px — 详情列表 / 设置项
- **稀疏**: 40px — 侧栏导航

---

## 5. 圆角 Radius

| Token | px | 用途 |
|---|---|---|
| `r-xs` | 3 | kbd, 小标签 |
| `r-sm` | 4 | 行 / 微型按钮 |
| `r-md` | 6 | 标准按钮 / 进度条 |
| `r-lg` | 10 | 卡片 / Toast / 主按钮 |
| `r-xl` | 12 | Toast / 详情面板封面 |
| `r-2xl` | 16 | 侧栏 / 主内容区 |
| `r-full` | 999 | Pill / 搜索框 |

---

## 6. 阴影 Shadow

阴影克制使用. 优先 0.5px hairline 边线, 仅在浮起元素上加 shadow.

```css
/* 选中态 (浮起 1 层) */
--shadow-1: 0 1px 2px rgba(0,0,0,.06), 0 0 0 0.5px rgba(0,0,0,.06);

/* Toast / 浮动卡片 */
--shadow-2: 0 12px 32px rgba(0,0,0,.28), 0 0 0 0.5px rgba(255,255,255,.06);

/* Brand 按钮发光 */
--shadow-brand: 0 4px 12px rgba(88,101,242,.55);

/* 危险按钮发光 */
--shadow-danger: 0 1px 3px rgba(242,63,66,.40);

/* 窗口 */
--shadow-window: 0 30px 80px rgba(0,0,0,.18), 0 8px 24px rgba(0,0,0,.10), 0 0 0 0.5px rgba(0,0,0,.18);
```

---

## 7. 组件规范 Components

### 7.1 文件行 (Row)

```
[ 大小 64px ][ 类型图标 13px ][ 文件名 1fr ][ hover 操作 / chevron 9px ]
```

- 高度 **26px** (紧凑)
- 大小列右对齐, 表格数字字体
- 大小 < 1GB 用 `text-muted`, > 1GB 用 `text`, > 5GB 加粗 700
- 文件夹有 `chevronRight` 提示可钻入
- hover 时 chevron 替换为 `[Finder][删除]` 双按钮 (各 18×18px)
- 选中态分两级:
  - **focused** (主选, 1 个): 实色 Blurple 底, 白字
  - **selected** (多选): Blurple-soft 底, 黑字

### 7.2 多栏列 (Miller Column)

- 宽度 **224px** (固定)
- 顶部 head: 24px 高, 灰底 (#FAFAFA), 显示 父目录 / 项目数
- 列间分隔: 0.5px hairline
- 横向溢出可滚动

### 7.3 按钮 Button

| 类型 | 背景 | 文字 | 阴影 | 用途 |
|---|---|---|---|---|
| Primary | Blurple | 白 | shadow-brand | "移到保险箱" 主操作 |
| Secondary | 白 | 黑 | hairline border | "在 Finder 中显示" |
| Danger 微型 | red `#F23F42` | 白 | shadow-danger | hover 行内删除 |
| Ghost | 透明 | text-muted | 无 | 工具栏 / 折叠按钮 |

主按钮内嵌 kbd 标识快捷键 (字号 10, 半透明白底).

### 7.4 Toast (撤回提示)

- 宽 **min 380px**, 高 36px
- 背景 `#1B1A1F`, 文字白
- 圆角 12px, shadow-2
- 内容: `[图标][文案][撤回按钮 + ⌘Z][剩余秒数]`
- 5 秒后自动消失, 撤回按钮文字 Blurple-light
- 进入动画: 240ms ease-out, translateY(8px) → 0

### 7.5 多选批量栏 (Batch Bar)

- 出现条件: 选中数 > 1
- 与 Toast 同位置, 但用 Blurple 实色填充
- 内容: `[N 项徽章][总大小][取消][移到保险箱 ⌘⌫]`
- 主按钮反白 (白底 Blurple 字)

### 7.6 侧栏 (Sidebar)

- 宽 **196px**, padding 12 0
- Section 标题: 10px / 700 / 大写 / letter-spacing 1px / textFaint 颜色
- Item: 高 30px, 圆角 10px, 22×22px 彩色图标块 (实色填充, 白图标)
- 选中态: 白底 + shadow-1 (浮起感)
- 可通过标题栏 ◧/◨ 按钮折叠, 或 ⌘1 / ⌘2

### 7.7 详情面板 (Detail Panel)

- 宽 **200px**, 与右侧栏同 sidebar-bg
- 顶部 80px 封面: Blurple → Blurple-light 渐变, 居中放大类型图标 (38px), 右上角胶囊显示大小
- 元数据用 grid `auto 1fr` 布局, label muted, value 黑
- "✦ 智能识别" 卡片: 白底 hairline, 内置文案解释该文件类型 (例: SWC 二进制可重下)
- 底部固定双按钮: Secondary "在 Finder 中显示" + Primary "移到保险箱 ⌘⌫"

---

## 8. 交互原则 Interaction

### 8.1 删除流程 (核心)

三种入口, 全部走相同的"5 秒可撤回 → 7 天保险箱"流程:

1. **Hover 行内删除** (A) — 单个文件最快, 一次点击
2. **键盘 ⌘⌫** (D) — 选中后秒删, 配合 ⌘Z 撤回
3. **多选批量栏** (E) — ⌘ 多选后, 底部出现批量栏, 一次清多个

防误删三层:
- L1: 删除按钮明确红色, 无快捷键的从不触发
- L2: Toast 5 秒可撤回 (⌘Z), 这是日常的撤回路径
- L3: 保险箱 7 天保留, 误删后还能进保险箱恢复

### 8.2 选择模型

- **单击**: 设为 focused, 清空 selected, 钻入下一栏 (若是文件夹)
- **⌘ 单击**: toggle selected 多选, 不钻入
- **⇧ 单击** (待实现): 范围选择
- focused 与 selected 的区别: focused 决定详情面板内容; selected 决定批量操作目标
- 当 selected 为空时, 操作目标 = focused (单元素)

### 8.3 钻入与面包屑

- 多栏列表从左到右钻入, 当前 focused 始终是最右一栏的高亮项
- 顶部面包屑反映 pathChain + focused
- 最后一段 (focused) 用白底胶囊 + Blurple 文字加粗

### 8.4 键盘速查

| 快捷键 | 动作 |
|---|---|
| `⌘1` | 折叠 / 展开 左侧栏 |
| `⌘2` | 折叠 / 展开 详情面板 |
| `⌘⌫` / `Delete` | 移到保险箱 (focused 或 selected) |
| `⌘Z` | 撤回最近一次删除 |
| `Space` (待) | 快速预览 |
| `⌘F` (待) | 搜索 |
| `↑ ↓` (待) | 同栏移动 |
| `← →` (待) | 跨栏移动 |

### 8.5 反馈节奏

- hover → 按钮浮现: 即时 (无动画)
- 选中 → 行变色: 即时
- 删除 → 行消失 + Toast 出现: 240ms ease-out
- Toast 自动消失: 5500ms 后
- 折叠侧栏: 即时切换 (后续可加 180ms 宽度过渡)

---

## 9. 文件类型语义

| Kind | Icon | 颜色 | 智能识别提示示例 |
|---|---|---|---|
| folder | folder | blurple | 项目文件夹, 含 N 项 |
| video | video | fuchsia | 视频文件, 通常较大 |
| archive | archive | yellow | 压缩包, 已解压可删 |
| image | image | green | 图像 / 设计稿 |
| doc | doc | blurple | 文档 / 配置 |
| audio | audio | red | 音频文件 |

特殊识别 (P2 阶段):
- `node_modules` / `DerivedData` / `.next` / `target` → "构建缓存, 删除可重建"
- `*.log` 旧日志 → "30+ 天未访问"
- 重复大文件 → "可能与 X 重复"

---

## 10. 输出与无障碍

- 最小点击命中: 18×18px (hover 行内按钮已是底线), 主按钮 ≥ 28px
- 文字最小: 9.5px (仅用于角标 / 大写微标签); 可读正文 ≥ 11.5px
- 色彩对比: 主色 Blurple #5865F2 vs 白底 = 4.91:1 (WCAG AA 通过)
- 选中态不仅靠色彩区分, 同时改变字重 + 加 chevron / 角标

---

## 11. 文件组织

```
diskzen/
├── DiskZen 交互原型.html        # 主交互演示 (本规范的实现)
├── DiskZen 主浏览页.html         # 单页静态展示版
├── DiskZen 删除交互探索.html     # 5 种删除方案对比
├── data.js                      # 共享 mock 数据 + fmtSize / kindColor
├── icons.jsx                    # SVG 图标库 + KindGlyph
├── design-canvas.jsx            # design canvas 组件
├── tweaks-panel.jsx             # tweaks 面板
└── artboards/
    ├── prototype.jsx            # 交互原型核心 (PrototypeApp)
    ├── candy.jsx                # Candy 静态版
    ├── classic.jsx              # 方向 1 (备选)
    ├── zen.jsx                  # 方向 3 (备选)
    ├── neon.jsx                 # 方向 4 (备选)
    ├── vault.jsx                # 保险箱视图
    └── delete-options.jsx       # 5 种删除方案的微缩
```

---

## 12. 待补充

下一阶段需要规范的:
- [ ] 欢迎页 / 空状态
- [ ] 扫描中状态 (进度 + 实时大小累加动画)
- [ ] 设置窗口 (扫描排除路径 / 保险箱保留天数 / 自动清理规则)
- [ ] 保险箱内的恢复 / 永久删除 sheet
- [ ] 智能推荐卡片 (P2): "这周可清理 X GB" 概览
- [ ] Dark Mode (基于 Neon Inspector 备选方向延伸)
- [ ] 键盘 ↑↓←→ 导航
- [ ] Space 快速预览 (Quick Look)
- [ ] 拖拽到保险箱图标
- [ ] 通知中心提示 (清理完成 / 保险箱即将过期)
