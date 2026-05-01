// 交互原型 — 完整可点击版本
// 整合: A (hover 行内按钮) + D (键盘 + Toast 撤回) + E (多选批量栏)
// 特性: 侧栏可收起 · ⌘ 多选 · ⌘⌫ 删除 · ⌘Z 撤回 · ⌘1/⌘2 折叠侧栏

const PT = {
  bg: '#FAF7F2',
  contentBg: '#FFFFFF',
  sidebarBg: '#F4EFE6',
  text: '#1B1A1F',
  textMuted: '#6E6B72',
  textFaint: '#A39FA8',
  border: 'rgba(20,15,30,0.08)',
  borderStrong: 'rgba(20,15,30,0.14)',
  blurple: '#5865F2',
  blurpleLight: '#7983F5',
  blurpleSoft: 'rgba(88,101,242,0.10)',
  blurpleHover: 'rgba(88,101,242,0.05)',
  green: '#23A55A',
  yellow: '#F0B232',
  red: '#F23F42',
  fuchsia: '#EB459E',
};

const ptColor = (kind) => ({
  folder: PT.blurple, video: PT.fuchsia, archive: PT.yellow,
  image: PT.green, doc: PT.blurple, audio: PT.red,
}[kind] || PT.textMuted);

// ── 多栏数据 ──────────────────────────────────────────────
const COLS_DATA = [
  {
    id: 'dev',
    parent: '开发',
    items: [
      { id: 'nm',    name: 'node_modules',       size: 62.3, kind: 'folder', hasChildren: true },
      { id: 'dd',    name: 'DerivedData',        size: 28.1, kind: 'folder', hasChildren: true },
      { id: 'git',   name: '.git',               size: 14.7, kind: 'folder', hasChildren: true },
      { id: 'web',   name: 'web',                size:  4.2, kind: 'folder', hasChildren: true },
      { id: 'be',    name: 'backend',            size:  2.6, kind: 'folder', hasChildren: true },
      { id: 'mov',   name: '产品发布会.mov',     size:  9.8, kind: 'video' },
      { id: 'pods',  name: 'Pods',               size:  7.4, kind: 'folder', hasChildren: true },
      { id: 'zip',   name: 'backup-2025-12.zip', size:  5.2, kind: 'archive' },
      { id: 'psd',   name: '设计稿合集.psd',     size:  3.6, kind: 'image' },
      { id: 'docs',  name: 'docs',               size: 0.83, kind: 'folder', hasChildren: true },
      { id: 'lock',  name: 'pnpm-lock.yaml',     size: 0.353, kind: 'doc' },
      { id: 'idea',  name: '.idea',              size: 0.097, kind: 'folder' },
      { id: 'kiro',  name: '.kiro',              size: 0.086, kind: 'folder' },
      { id: 'md',    name: 'DESIGN.md',          size: 0.024, kind: 'doc' },
    ],
  },
  {
    id: 'nm',
    parent: 'node_modules',
    items: [
      { id: 'pnpm',  name: '.pnpm',              size: 58.4, kind: 'folder', hasChildren: true },
      { id: 'modyaml', name: '.modules.yaml',    size: 0.064, kind: 'doc' },
      { id: 'bin',   name: '.bin',               size: 0.013, kind: 'folder' },
      { id: 'tses',  name: '@typescript-es…',    size: 0.0012, kind: 'folder' },
      { id: 'es',    name: '@eslint',            size: 0.000444, kind: 'folder' },
      { id: 'es2',   name: '@eslint-comm…',      size: 0.000195, kind: 'folder' },
      { id: 'epi',   name: 'eslint-plugin-i…',   size: 0.00016, kind: 'folder' },
      { id: 'emr',   name: 'eslint-module-…',    size: 0.000159, kind: 'folder' },
    ],
  },
  {
    id: 'pnpm',
    parent: '.pnpm',
    items: [
      { id: 'next1', name: 'next@16.2.1_@…',     size: 0.154, kind: 'folder', hasChildren: true },
      { id: 'next2', name: 'next@15.5.15_…',     size: 0.139, kind: 'folder', hasChildren: true },
      { id: 'swc1',  name: '@next+swc-da…',      size: 0.130, kind: 'folder', hasChildren: true },
      { id: 'swc2',  name: '@next+swc-da…',      size: 0.121, kind: 'folder', hasChildren: true },
      { id: 'fb1',   name: 'firebase+fire…',     size: 0.055, kind: 'folder' },
      { id: 'ts1',   name: 'typescript@5.4.5',   size: 0.032, kind: 'folder' },
      { id: 'fb2',   name: 'firebase@12.11.0',   size: 0.030, kind: 'folder' },
      { id: 'ts2',   name: 'typescript@5.9.3',   size: 0.023, kind: 'folder' },
      { id: 'mui',   name: '@mui+icons-m…',      size: 0.019, kind: 'folder' },
    ],
  },
  {
    id: 'swc2',
    parent: '@next+swc-da…',
    items: [
      { id: 'leaf',  name: 'node_modules',       size: 0.121, kind: 'folder' },
    ],
  },
];

const ALL_BY_ID = {};
for (const col of COLS_DATA) for (const it of col.items) ALL_BY_ID[it.id] = it;

// ── 顶部标题栏的折叠按钮 ────────────────────────────────
const CollapseBtn = ({ side, collapsed, onClick }) => (
  <button onClick={onClick} title={`${collapsed ? '展开' : '收起'}${side === 'left' ? '左侧栏 ⌘1' : '详情面板 ⌘2'}`} style={{
    width: 26, height: 22, borderRadius: 6, border: 'none', padding: 0,
    background: collapsed ? PT.blurpleSoft : 'transparent',
    color: collapsed ? PT.blurple : PT.textMuted,
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    cursor: 'pointer', transition: 'background 120ms',
  }}>
    <svg width="13" height="11" viewBox="0 0 13 11" fill="none" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round">
      <rect x="0.7" y="0.7" width="11.6" height="9.6" rx="1.5" />
      {side === 'left'
        ? <line x1="4.3" y1="0.7" x2="4.3" y2="10.3" strokeWidth="1" />
        : <line x1="8.7" y1="0.7" x2="8.7" y2="10.3" strokeWidth="1" />}
      {side === 'left' && !collapsed && <rect x="0.7" y="0.7" width="3.6" height="9.6" rx="1.5" fill="currentColor" fillOpacity="0.18" stroke="none" />}
      {side === 'right' && !collapsed && <rect x="8.7" y="0.7" width="3.6" height="9.6" rx="1.5" fill="currentColor" fillOpacity="0.18" stroke="none" />}
    </svg>
  </button>
);

// ── 行 ──────────────────────────────────────────────────
const Row = ({ item, focused, selected, hovered, onClick, onMouseEnter, onMouseLeave, onDelete, onReveal }) => {
  const c = ptColor(item.kind);
  const hi = focused;
  const sel = selected || focused;
  return (
    <div
      onClick={onClick}
      onMouseEnter={onMouseEnter}
      onMouseLeave={onMouseLeave}
      style={{
        display: 'flex', alignItems: 'center', gap: 6,
        height: 26, padding: '0 8px',
        cursor: 'pointer',
        background: hi ? PT.blurple : (sel ? PT.blurpleSoft : (hovered ? PT.blurpleHover : 'transparent')),
        color: hi ? '#fff' : PT.text,
        fontSize: 11.5, borderRadius: 5,
        margin: '1px 4px',
        userSelect: 'none',
      }}
    >
      <span style={{
        width: 64, textAlign: 'right',
        fontVariantNumeric: 'tabular-nums',
        color: hi ? 'rgba(255,255,255,.85)' : (item.size > 1 ? PT.text : PT.textMuted),
        fontWeight: item.size > 5 ? 700 : 500,
        fontFamily: '"SF Mono", Menlo, monospace', fontSize: 10.5, flexShrink: 0,
      }}>{fmtSize(item.size)}</span>
      <KindGlyph kind={item.kind} color={hi ? '#fff' : c} size={13} />
      <span style={{ flex: 1, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', fontWeight: 500 }}>{item.name}</span>
      {hovered ? (
        <div style={{ display: 'flex', gap: 3, marginLeft: 4 }}>
          <button title="在 Finder 中显示" onClick={(e) => { e.stopPropagation(); onReveal && onReveal(item); }} style={{
            width: 18, height: 18, borderRadius: 4, border: 'none', padding: 0,
            background: hi ? 'rgba(255,255,255,.2)' : '#fff',
            boxShadow: hi ? 'none' : `0 0 0 0.5px ${PT.borderStrong}, 0 1px 2px rgba(0,0,0,.06)`,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: hi ? '#fff' : PT.textMuted, cursor: 'pointer',
          }}>
            <Icon.search width={9} height={9} />
          </button>
          <button title="移到保险箱 ⌘⌫" onClick={(e) => { e.stopPropagation(); onDelete && onDelete(item); }} style={{
            width: 18, height: 18, borderRadius: 4, border: 'none', padding: 0,
            background: PT.red, color: '#fff',
            display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer',
            boxShadow: `0 1px 3px ${PT.red}66`,
          }}>
            <Icon.trash width={9} height={9} />
          </button>
        </div>
      ) : (
        item.hasChildren && (
          <Icon.chevronRight width={9} height={9} style={{ color: hi ? 'rgba(255,255,255,.7)' : PT.textFaint, flexShrink: 0 }} />
        )
      )}
    </div>
  );
};

// ── 一栏 ────────────────────────────────────────────────
function Column({ col, focusedId, selectedSet, onPick, onDelete, onReveal, isLast }) {
  const [hover, setHover] = React.useState(null);
  return (
    <div style={{
      width: 224, flexShrink: 0,
      borderRight: isLast ? 'none' : `0.5px solid ${PT.border}`,
      overflow: 'hidden', background: '#fff',
      display: 'flex', flexDirection: 'column',
    }}>
      <div style={{
        padding: '6px 12px', borderBottom: `0.5px solid ${PT.border}`,
        background: '#FAFAFA', flexShrink: 0,
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 10, color: PT.textMuted, fontWeight: 600, letterSpacing: 0.3, textTransform: 'uppercase' }}>
          <Icon.folder width={9} height={9} />
          <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{col.parent}</span>
          <span style={{ flex: 1 }}/>
          <span style={{ fontVariantNumeric: 'tabular-nums', fontFamily: '"SF Mono", monospace' }}>{col.items.length}</span>
        </div>
      </div>
      <div style={{ flex: 1, overflow: 'auto', padding: '4px 0' }}>
        {col.items.map((it, i) => (
          <Row
            key={it.id}
            item={it}
            focused={focusedId === it.id}
            selected={selectedSet.has(it.id)}
            hovered={hover === i}
            onMouseEnter={() => setHover(i)}
            onMouseLeave={() => setHover(h => h === i ? null : h)}
            onClick={(e) => onPick(it, col.id, e)}
            onDelete={onDelete}
            onReveal={onReveal}
          />
        ))}
      </div>
    </div>
  );
}

// ── 侧栏 ────────────────────────────────────────────────
const SidebarItem = ({ icon, label, sel, badge, accent = PT.text }) => (
  <div style={{
    display: 'flex', alignItems: 'center', gap: 10,
    margin: '0 8px', padding: '7px 10px', borderRadius: 10,
    background: sel ? '#fff' : 'transparent',
    boxShadow: sel ? '0 1px 2px rgba(0,0,0,.06), 0 0 0 0.5px rgba(0,0,0,.06)' : 'none',
    fontSize: 13, color: PT.text, fontWeight: sel ? 600 : 500,
    cursor: 'pointer',
  }}>
    <div style={{ width: 22, height: 22, borderRadius: 7, background: accent, color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
      {icon}
    </div>
    <span style={{ flex: 1 }}>{label}</span>
    {badge != null && (
      <span style={{
        fontSize: 10, fontWeight: 700, padding: '1px 6px', borderRadius: 8,
        background: PT.blurple, color: '#fff', minWidth: 18, textAlign: 'center',
      }}>{badge}</span>
    )}
  </div>
);

// ── 主 ──────────────────────────────────────────────────
function PrototypeApp() {
  // 选中状态: focusedId 是当前主选 (单选, 用于 detail), selected 是多选集合
  const [focusedId, setFocusedId] = React.useState('swc2');
  const [selected, setSelected] = React.useState(new Set());
  const [pathChain, setPathChain] = React.useState(['dev', 'nm', 'pnpm']); // 已展开列的栈
  const [leftCol, setLeftCol] = React.useState(false);
  const [rightCol, setRightCol] = React.useState(false);
  const [toast, setToast] = React.useState(null); // { items: [{id,name,size}], at }
  const [deletedSet, setDeletedSet] = React.useState(new Set());
  const toastTimer = React.useRef();

  const focused = ALL_BY_ID[focusedId];

  // 计算当前显示的列: pathChain 决定打开哪些, 末尾 + focused 这一列
  const visibleCols = React.useMemo(() => {
    return COLS_DATA.filter(c => pathChain.includes(c.id) || c.id === COLS_DATA[0].id || c.items.some(it => it.id === focusedId));
  }, [pathChain, focusedId]);

  // 当前 selection 的 ids 数组 (含 focused 单击作为 1 项时的 fallback)
  const effectiveSelected = selected.size > 0 ? selected : new Set([focusedId]);
  const selectedItems = [...effectiveSelected].map(id => ALL_BY_ID[id]).filter(Boolean).filter(it => !deletedSet.has(it.id));
  const totalSelectedSize = selectedItems.reduce((a, it) => a + it.size, 0);
  const multiActive = selected.size > 1;

  // ── 行点击 ──
  const handlePick = (it, colId, e) => {
    if (e.metaKey || e.ctrlKey) {
      // 多选切换
      setSelected(prev => {
        const next = new Set(prev);
        if (next.has(it.id)) next.delete(it.id);
        else { next.add(it.id); if (focusedId) next.add(focusedId); }
        return next;
      });
      return;
    }
    // 单选 + 钻入
    setSelected(new Set());
    setFocusedId(it.id);
    if (it.hasChildren) {
      const child = COLS_DATA.find(c => c.id === it.id);
      if (child) {
        // 设 pathChain 为 colId 之前的所有列 + colId
        const rootIdx = COLS_DATA.findIndex(c => c.id === colId);
        const chain = COLS_DATA.slice(0, rootIdx + 1).map(c => c.id);
        if (!chain.includes(it.id)) chain.push(it.id);
        setPathChain(chain);
      }
    } else {
      const rootIdx = COLS_DATA.findIndex(c => c.id === colId);
      const chain = COLS_DATA.slice(0, rootIdx + 1).map(c => c.id);
      setPathChain(chain);
    }
  };

  // ── 删除 ──
  const showToast = (items) => {
    if (toastTimer.current) clearTimeout(toastTimer.current);
    setToast({ items, at: Date.now() });
    toastTimer.current = setTimeout(() => setToast(null), 5500);
  };

  const handleDelete = (item) => {
    const items = item ? [item] : selectedItems;
    if (!items.length) return;
    setDeletedSet(prev => {
      const next = new Set(prev);
      items.forEach(it => next.add(it.id));
      return next;
    });
    setSelected(new Set());
    showToast(items);
  };

  const handleUndo = () => {
    if (!toast) return;
    setDeletedSet(prev => {
      const next = new Set(prev);
      toast.items.forEach(it => next.delete(it.id));
      return next;
    });
    setToast(null);
    if (toastTimer.current) clearTimeout(toastTimer.current);
  };

  const handleReveal = (item) => {
    showToast([{ ...item, _reveal: true }]);
    if (toastTimer.current) clearTimeout(toastTimer.current);
    toastTimer.current = setTimeout(() => setToast(null), 2200);
  };

  // ── 键盘 ──
  React.useEffect(() => {
    const onKey = (e) => {
      const meta = e.metaKey || e.ctrlKey;
      // ⌘1 / ⌘2 折叠
      if (meta && e.key === '1') { e.preventDefault(); setLeftCol(v => !v); return; }
      if (meta && e.key === '2') { e.preventDefault(); setRightCol(v => !v); return; }
      // ⌘Z 撤回
      if (meta && (e.key === 'z' || e.key === 'Z')) { e.preventDefault(); handleUndo(); return; }
      // ⌘⌫ 删除
      if (meta && (e.key === 'Backspace' || e.key === 'Delete')) { e.preventDefault(); handleDelete(); return; }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [toast, selectedItems, focusedId]);

  // 过滤已删除的项: 给每列重新构建 items 视图
  const colsView = COLS_DATA.map(col => ({
    ...col,
    items: col.items.filter(it => !deletedSet.has(it.id)),
  }));
  const renderCols = colsView.filter(c => pathChain.includes(c.id));
  const lastChainId = pathChain[pathChain.length - 1];
  // 如果 focused 子节点列存在, 也加入
  const focusedChild = colsView.find(c => c.id === focusedId);
  if (focusedChild && !renderCols.find(c => c.id === focusedChild.id)) renderCols.push(focusedChild);

  // 面包屑
  const breadcrumb = [...pathChain.map(id => COLS_DATA.find(c => c.id === id)?.parent || id)];
  if (focused && !pathChain.includes(focused.id)) breadcrumb.push(focused.name);

  // 总量 + 类型分布 (基于第一列, 排除已删除)
  const rootItems = colsView[0].items;
  const total = rootItems.reduce((a, b) => a + b.size, 0);
  const groups = {};
  for (const it of rootItems) groups[it.kind] = (groups[it.kind] || 0) + it.size;
  const groupList = Object.entries(groups).sort((a, b) => b[1] - a[1]);

  return (
    <div style={{
      width: '100%', height: '100%', display: 'flex', flexDirection: 'column',
      background: PT.bg, color: PT.text, overflow: 'hidden',
      fontFamily: '-apple-system, "PingFang SC", "SF Pro", system-ui, sans-serif',
    }}>
      {/* Title bar */}
      <div style={{ height: 40, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px', flexShrink: 0 }}>
        <div style={{ display: 'flex', gap: 7 }}>
          {['#FF5F57', '#FEBC2E', '#28C840'].map(c => (
            <div key={c} style={{ width: 12, height: 12, borderRadius: 6, background: c }} />
          ))}
        </div>
        <div style={{ width: 10 }}/>
        <CollapseBtn side="left" collapsed={leftCol} onClick={() => setLeftCol(v => !v)} />
        <div style={{ flex: 1, textAlign: 'center', fontSize: 12, fontWeight: 600, color: PT.textMuted, letterSpacing: 0.2 }}>
          DiskZen — 开发
        </div>
        <CollapseBtn side="right" collapsed={rightCol} onClick={() => setRightCol(v => !v)} />
      </div>

      <div style={{ flex: 1, display: 'flex', minHeight: 0, padding: '0 10px 10px', gap: 10, position: 'relative' }}>
        {/* 左侧栏 */}
        {!leftCol && (
          <div style={{ width: 196, background: PT.sidebarBg, borderRadius: 16, padding: '12px 0', overflow: 'auto', flexShrink: 0 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, padding: '4px 16px 14px' }}>
              <div style={{ width: 28, height: 28, borderRadius: 8, background: PT.blurple, display: 'flex', alignItems: 'center', justifyContent: 'center', boxShadow: `0 4px 14px ${PT.blurple}55` }}>
                <div style={{ width: 14, height: 14, borderRadius: 4, background: '#fff' }} />
              </div>
              <div>
                <div style={{ fontSize: 14, fontWeight: 700, letterSpacing: -0.3, lineHeight: 1.1 }}>DiskZen</div>
                <div style={{ fontSize: 9.5, color: PT.textMuted, fontFamily: '"SF Mono", monospace', letterSpacing: 0.3 }}>v1.0</div>
              </div>
            </div>
            <div style={{ fontSize: 10, fontWeight: 700, color: PT.textFaint, padding: '6px 18px', letterSpacing: 1 }}>位置</div>
            <SidebarItem icon={<Icon.home width={11} height={11} />} label="个人" accent={PT.blurple} />
            <SidebarItem icon={<Icon.download width={11} height={11} />} label="下载" accent="#3BA55D" />
            <SidebarItem icon={<Icon.desktop width={11} height={11} />} label="桌面" accent="#F0B232" />
            <SidebarItem icon={<Icon.folder width={11} height={11} />} label="开发" sel accent={PT.blurple} />
            <SidebarItem icon={<Icon.app width={11} height={11} />} label="应用程序" accent="#EB459E" />
            <div style={{ fontSize: 10, fontWeight: 700, color: PT.textFaint, padding: '14px 18px 6px', letterSpacing: 1 }}>类型</div>
            {groupList.map(([k, v]) => (
              <div key={k} style={{ display: 'flex', alignItems: 'center', gap: 8, padding: '4px 18px', fontSize: 12, color: PT.textMuted }}>
                <div style={{ width: 8, height: 8, borderRadius: 2, background: ptColor(k) }} />
                <span style={{ flex: 1, textTransform: 'capitalize' }}>{k}</span>
                <span style={{ fontVariantNumeric: 'tabular-nums', fontSize: 11, fontFamily: '"SF Mono", monospace' }}>{v.toFixed(1)}G</span>
              </div>
            ))}
            <div style={{ marginTop: 16 }}>
              <SidebarItem icon={<Icon.shield width={12} height={12} />} label="保险箱" accent={PT.green} badge={DZ_DATA.trashCount + deletedSet.size} />
            </div>
          </div>
        )}

        {/* 主内容 */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0, background: PT.contentBg, borderRadius: 16, overflow: 'hidden' }}>
          {/* Hero strip */}
          <div style={{ padding: '14px 20px 12px', background: `linear-gradient(135deg, ${PT.blurple}10 0%, #F4F2FF 100%)`, borderBottom: `1px solid ${PT.border}`, flexShrink: 0 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 11, color: PT.textMuted, fontFamily: '"SF Mono", monospace' }}>
              {breadcrumb.map((s, i) => (
                <React.Fragment key={i}>
                  {i > 0 && <Icon.chevronRight width={9} height={9} style={{ color: PT.textFaint }} />}
                  <span style={{ color: i === breadcrumb.length - 1 ? PT.blurple : PT.textMuted, fontWeight: i === breadcrumb.length - 1 ? 700 : 500, padding: '1px 6px', borderRadius: 4, background: i === breadcrumb.length - 1 ? '#fff' : 'transparent', maxWidth: 180, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', display: 'inline-block' }}>{s}</span>
                </React.Fragment>
              ))}
              <div style={{ flex: 1 }} />
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 11, color: PT.textMuted, padding: '3px 10px', background: '#fff', borderRadius: 999, border: `0.5px solid ${PT.border}` }}>
                <Icon.search width={11} height={11} /> 搜索
              </div>
            </div>
            <div style={{ display: 'flex', alignItems: 'flex-end', gap: 18, marginTop: 12 }}>
              <div>
                <div style={{ fontSize: 36, fontWeight: 700, letterSpacing: -1.2, lineHeight: 1, fontVariantNumeric: 'tabular-nums', color: PT.blurple }}>
                  {total.toFixed(1)}
                  <span style={{ fontSize: 16, fontWeight: 600, color: PT.textMuted, marginLeft: 4 }}>GB</span>
                </div>
                <div style={{ fontSize: 11, color: PT.textMuted, marginTop: 2 }}>
                  {DZ_DATA.scanned.toLocaleString()} 项 · 扫描完成
                </div>
              </div>
              <div style={{ flex: 1, marginLeft: 8 }}>
                <div style={{ display: 'flex', height: 22, borderRadius: 6, overflow: 'hidden', background: 'rgba(0,0,0,.04)' }}>
                  {groupList.map(([k, v]) => (
                    <div key={k} title={`${k} ${v.toFixed(1)}GB`} style={{ width: `${(v/total) * 100}%`, background: ptColor(k), position: 'relative' }}>
                      {(v/total) > 0.18 && (
                        <span style={{ position: 'absolute', inset: 0, display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: 9.5, color: '#fff', fontWeight: 700 }}>{(v/total*100).toFixed(0)}%</span>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* 多栏列表 */}
          <div style={{ flex: 1, display: 'flex', minHeight: 0, overflow: 'auto' }}>
            {renderCols.map((col, i) => (
              <Column
                key={col.id}
                col={col}
                focusedId={focusedId}
                selectedSet={selected}
                onPick={handlePick}
                onDelete={handleDelete}
                onReveal={handleReveal}
                isLast={i === renderCols.length - 1}
              />
            ))}
            <div style={{ flex: 1, minWidth: 80, background: '#FAFAFA' }}/>
          </div>
        </div>

        {/* 详情面板 */}
        {!rightCol && (
          <div style={{ width: 200, background: PT.sidebarBg, borderRadius: 16, padding: 14, flexShrink: 0, fontSize: 12, display: 'flex', flexDirection: 'column', gap: 10 }}>
            <div style={{ height: 80, borderRadius: 12, background: `linear-gradient(135deg, ${PT.blurple}, ${PT.blurpleLight})`, display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#fff', position: 'relative', overflow: 'hidden', boxShadow: `0 4px 16px ${PT.blurple}40` }}>
              <KindGlyph kind={focused?.kind || 'folder'} color="#fff" size={38} />
              <div style={{ position: 'absolute', top: 6, right: 6, fontSize: 9.5, fontWeight: 700, background: 'rgba(255,255,255,.22)', padding: '2px 6px', borderRadius: 6, color: '#fff', backdropFilter: 'blur(6px)', fontFamily: '"SF Mono", monospace' }}>
                {focused ? fmtSize(focused.size) : '—'}
              </div>
            </div>
            <div style={{ fontSize: 13, fontWeight: 700, wordBreak: 'break-all', lineHeight: 1.3 }}>
              {focused?.name || '未选中'}
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '5px 10px', fontSize: 11 }}>
              <span style={{ color: PT.textMuted }}>大小</span>
              <span style={{ fontVariantNumeric: 'tabular-nums', fontWeight: 700, fontFamily: '"SF Mono", monospace' }}>{focused ? fmtSize(focused.size) : '—'}</span>
              <span style={{ color: PT.textMuted }}>类型</span>
              <span style={{ textTransform: 'capitalize' }}>{focused?.kind || '—'}</span>
              <span style={{ color: PT.textMuted }}>修改</span><span>3 天前</span>
            </div>
            <div style={{ marginTop: 4, padding: 10, borderRadius: 10, background: '#fff', border: `0.5px solid ${PT.border}` }}>
              <div style={{ fontSize: 10, fontWeight: 700, color: PT.blurple, letterSpacing: 0.5, textTransform: 'uppercase', marginBottom: 4 }}>
                ✦ 智能识别
              </div>
              <div style={{ fontSize: 11, lineHeight: 1.5, color: PT.text }}>
                这是 <b>SWC 的 Mac 平台二进制</b> · 删除后下次构建会自动重新下载.
              </div>
            </div>
            <div style={{ flex: 1 }} />
            <button onClick={() => focused && handleReveal(focused)} style={{
              border: 'none', background: '#fff', borderRadius: 10,
              padding: '7px 0', fontSize: 11.5, color: PT.text, fontWeight: 600,
              boxShadow: `0 0 0 0.5px ${PT.borderStrong}`, cursor: 'pointer', fontFamily: 'inherit',
            }}>在 Finder 中显示</button>
            <button onClick={() => handleDelete()} style={{
              border: 'none', borderRadius: 10,
              padding: '8px 0', fontSize: 12, fontWeight: 700, color: '#fff',
              background: PT.blurple, boxShadow: `0 4px 12px ${PT.blurple}55`, cursor: 'pointer',
              display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8, fontFamily: 'inherit',
            }}>
              移到保险箱
              <kbd style={{ fontSize: 10, fontFamily: '"SF Mono", monospace', fontWeight: 600, padding: '1px 5px', borderRadius: 3, background: 'rgba(255,255,255,.22)', color: '#fff' }}>⌘⌫</kbd>
            </button>
          </div>
        )}

        {/* 多选批量栏 (E) */}
        {multiActive && (
          <div style={{
            position: 'absolute', bottom: 18, left: '50%', transform: 'translateX(-50%)',
            background: PT.blurple, color: '#fff',
            padding: '10px 14px', borderRadius: 12,
            display: 'flex', alignItems: 'center', gap: 10,
            fontSize: 12, boxShadow: `0 12px 32px ${PT.blurple}55, 0 0 0 0.5px rgba(255,255,255,.1)`,
            minWidth: 380, zIndex: 10,
          }}>
            <span style={{ background: 'rgba(255,255,255,.22)', borderRadius: 8, padding: '2px 9px', fontWeight: 700, fontFamily: '"SF Mono", monospace' }}>{selected.size} 项</span>
            <span style={{ flex: 1, fontWeight: 600 }}>共 {fmtSize(totalSelectedSize)}</span>
            <button onClick={() => setSelected(new Set())} style={{
              border: '1px solid rgba(255,255,255,.3)', background: 'transparent',
              color: '#fff', fontSize: 11, padding: '4px 10px', borderRadius: 6,
              cursor: 'pointer', fontFamily: 'inherit', fontWeight: 600,
            }}>取消</button>
            <button onClick={() => handleDelete()} style={{
              border: 'none', background: '#fff', color: PT.blurple,
              fontSize: 11.5, padding: '5px 12px', borderRadius: 6,
              cursor: 'pointer', fontFamily: 'inherit', fontWeight: 700,
              display: 'flex', alignItems: 'center', gap: 6,
            }}>
              移到保险箱
              <kbd style={{ fontSize: 10, fontFamily: '"SF Mono", monospace', fontWeight: 600, padding: '1px 4px', borderRadius: 3, background: PT.blurpleSoft }}>⌘⌫</kbd>
            </button>
          </div>
        )}

        {/* 撤回 Toast (D) */}
        {toast && !multiActive && (
          <div style={{
            position: 'absolute', bottom: 18, left: '50%', transform: 'translateX(-50%)',
            background: '#1B1A1F', color: '#fff',
            padding: '9px 12px 9px 14px', borderRadius: 12,
            display: 'flex', alignItems: 'center', gap: 12,
            fontSize: 12, boxShadow: '0 12px 32px rgba(0,0,0,.28), 0 0 0 0.5px rgba(255,255,255,.06)',
            minWidth: 380, zIndex: 10,
            animation: 'toastIn 240ms ease-out',
          }}>
            <Icon.shield width={14} height={14} style={{ color: PT.green, flexShrink: 0 }} />
            <span style={{ flex: 1 }}>
              {toast.items[0]?._reveal
                ? <>已在 Finder 中显示 · <b>{toast.items[0].name}</b></>
                : (toast.items.length === 1
                    ? <>已移到保险箱 · <b>{toast.items[0].name}</b> <span style={{ color: 'rgba(255,255,255,.6)', fontFamily: '"SF Mono", monospace', fontSize: 11 }}>({fmtSize(toast.items[0].size)})</span></>
                    : <>已移到保险箱 · <b>{toast.items.length} 项</b> <span style={{ color: 'rgba(255,255,255,.6)', fontFamily: '"SF Mono", monospace', fontSize: 11 }}>({fmtSize(toast.items.reduce((a, it) => a + it.size, 0))})</span></>
                  )
              }
            </span>
            {!toast.items[0]?._reveal && (
              <button onClick={handleUndo} style={{
                border: 'none', background: 'transparent', color: PT.blurpleLight,
                fontSize: 12, fontWeight: 700, cursor: 'pointer', padding: '2px 4px',
                fontFamily: 'inherit', display: 'flex', alignItems: 'center', gap: 5,
              }}>
                ↶ 撤回
                <kbd style={{ fontSize: 10, fontFamily: '"SF Mono", monospace', padding: '1px 4px', borderRadius: 3, background: 'rgba(255,255,255,.1)', color: 'rgba(255,255,255,.65)' }}>⌘Z</kbd>
              </button>
            )}
          </div>
        )}
      </div>

      <style>{`
        @keyframes toastIn {
          from { opacity: 0; transform: translate(-50%, 8px); }
          to { opacity: 1; transform: translate(-50%, 0); }
        }
        kbd { font-family: "SF Mono", Menlo, monospace; }
      `}</style>
    </div>
  );
}

window.PrototypeApp = PrototypeApp;
