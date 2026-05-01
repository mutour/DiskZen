// 方向 02 v2 — Candy Drives + Miller Columns
// 主色: Discord Blurple (#5865F2)
// 多栏列表: 每栏一级目录, 从左到右钻入. 行高紧凑, 大小在前.

const C2 = {
  bg: '#FAF7F2',
  contentBg: '#FFFFFF',
  sidebarBg: '#F4EFE6',
  text: '#1B1A1F',
  textMuted: '#6E6B72',
  textFaint: '#A39FA8',
  border: 'rgba(20,15,30,0.08)',
  borderStrong: 'rgba(20,15,30,0.14)',
  // Discord Blurple as primary
  blurple: '#5865F2',
  blurpleLight: '#7983F5',
  blurpleSoft: 'rgba(88,101,242,0.10)',
  // Discord secondary palette (greens, pinks for accents)
  green: '#23A55A',
  yellow: '#F0B232',
  red: '#F23F42',
  fuchsia: '#EB459E',
};

// 用 blurple 主色 + 轻量辅助色给文件类型上色 (改用更克制的色板)
const c2Color = (kind) => {
  return {
    folder: '#5865F2',   // blurple
    video: '#EB459E',    // fuchsia
    archive: '#F0B232',  // yellow
    image: '#23A55A',    // green
    doc: '#5865F2',      // blurple (文档作为文件夹的延伸)
    audio: '#F23F42',    // red
  }[kind] || '#6E6B72';
};

const C2Pill = ({ kind, label }) => {
  const c = c2Color(kind);
  return (
    <div style={{
      display: 'inline-flex', alignItems: 'center', gap: 6,
      padding: '3px 8px 3px 4px', borderRadius: 999,
      background: c + '18', color: c,
      fontSize: 11, fontWeight: 600,
    }}>
      <div style={{ width: 14, height: 14, borderRadius: '50%', background: c, color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
        <KindGlyph kind={kind} color="#fff" size={9} />
      </div>
      {label}
    </div>
  );
};

const C2SidebarItem = ({ icon, label, sel, badge, accent = '#1B1A1F' }) => (
  <div style={{
    display: 'flex', alignItems: 'center', gap: 10,
    margin: '0 8px', padding: '7px 10px', borderRadius: 10,
    background: sel ? '#fff' : 'transparent',
    boxShadow: sel ? '0 1px 2px rgba(0,0,0,.06), 0 0 0 0.5px rgba(0,0,0,.06)' : 'none',
    fontSize: 13, color: C2.text, fontWeight: sel ? 600 : 500,
    cursor: 'pointer',
  }}>
    <div style={{ width: 22, height: 22, borderRadius: 7, background: accent, color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
      {icon}
    </div>
    <span style={{ flex: 1 }}>{label}</span>
    {badge != null && (
      <span style={{
        fontSize: 10, fontWeight: 700, padding: '1px 6px', borderRadius: 8,
        background: C2.blurple, color: '#fff', minWidth: 18, textAlign: 'center',
      }}>{badge}</span>
    )}
  </div>
);

// ─────────────────────────────────────────────────────────────
// Miller Columns 多栏列表
// 每栏数据示例: 模仿用户截图的层级结构
// ─────────────────────────────────────────────────────────────
const COLS = [
  {
    parent: '开发',
    items: [
      { name: 'node_modules', size: 62.3, kind: 'folder', sel: true },
      { name: 'DerivedData', size: 28.1, kind: 'folder' },
      { name: '.git', size: 14.7, kind: 'folder' },
      { name: 'web', size: 4.2, kind: 'folder' },
      { name: 'backend', size: 2.6, kind: 'folder' },
      { name: 'output', size: 1.4, kind: 'folder' },
      { name: '产品发布会.mov', size: 9.8, kind: 'video' },
      { name: 'Pods', size: 7.4, kind: 'folder' },
      { name: 'backup-2025-12.zip', size: 5.2, kind: 'archive' },
      { name: '设计稿合集.psd', size: 3.6, kind: 'image' },
      { name: 'docs', size: 0.83, kind: 'folder' },
      { name: 'pnpm-lock.yaml', size: 0.353, kind: 'doc' },
      { name: '.idea', size: 0.097, kind: 'folder' },
      { name: '.kiro', size: 0.086, kind: 'folder' },
      { name: 'DESIGN.md', size: 0.024, kind: 'doc' },
      { name: '.DS_Store', size: 0.010, kind: 'doc' },
    ],
  },
  {
    parent: 'node_modules',
    items: [
      { name: '.pnpm', size: 58.4, kind: 'folder', sel: true },
      { name: '.modules.yaml', size: 0.064, kind: 'doc' },
      { name: '.bin', size: 0.013, kind: 'folder' },
      { name: '@typescript-es…', size: 0.0012, kind: 'folder' },
      { name: '@eslint', size: 0.000444, kind: 'folder' },
      { name: '@eslint-comm…', size: 0.000195, kind: 'folder' },
      { name: 'eslint-plugin-i…', size: 0.00016, kind: 'folder' },
      { name: 'eslint-module-…', size: 0.000159, kind: 'folder' },
      { name: 'eslint-import-r…', size: 0.000147, kind: 'folder' },
      { name: 'eslint-config-n…', size: 0.000107, kind: 'folder' },
      { name: 'typescript-eslint', size: 0.000104, kind: 'folder' },
      { name: 'eslint-plugin-r…', size: 0.000102, kind: 'folder' },
      { name: 'eslint-plugin-js…', size: 0.000097, kind: 'folder' },
      { name: 'eslint-plugin-r…', size: 0.000091, kind: 'folder' },
      { name: 'eslint-import-r…', size: 0.000088, kind: 'folder' },
    ],
  },
  {
    parent: '.pnpm',
    items: [
      { name: 'next@16.2.1_@…', size: 0.154, kind: 'folder' },
      { name: 'next@15.5.15_…', size: 0.139, kind: 'folder' },
      { name: '@next+swc-da…', size: 0.130, kind: 'folder' },
      { name: '@next+swc-da…', size: 0.121, kind: 'folder', sel: true, hi: true },
      { name: 'firebase+fire…', size: 0.055, kind: 'folder' },
      { name: 'typescript@5.4.5', size: 0.032, kind: 'folder' },
      { name: 'firebase@12.11.0', size: 0.030, kind: 'folder' },
      { name: 'typescript@5.9.3', size: 0.023, kind: 'folder' },
      { name: '@mui+icons-m…', size: 0.019, kind: 'folder' },
      { name: '@img+sharp-li…', size: 0.016, kind: 'folder' },
      { name: '@firebase+aut…', size: 0.015, kind: 'folder' },
      { name: 'web-streams-p…', size: 0.009, kind: 'folder' },
      { name: '@firebase+dat…', size: 0.0087, kind: 'folder' },
      { name: 'lightningcss-d…', size: 0.0085, kind: 'folder' },
      { name: 'react-dom@19.…', size: 0.0073, kind: 'folder' },
    ],
  },
  {
    parent: '@next+swc-da…',
    items: [
      { name: 'node_modules', size: 0.121, kind: 'folder', sel: true },
    ],
  },
];

const C2ColumnRow = ({ item, total, isHover, onMouseEnter, onMouseLeave, onClick }) => {
  const pct = item.size / total;
  const c = c2Color(item.kind);
  return (
    <div onClick={onClick} onMouseEnter={onMouseEnter} onMouseLeave={onMouseLeave} style={{
      display: 'flex', alignItems: 'center', gap: 6,
      height: 24, padding: '0 8px',
      cursor: 'pointer',
      background: item.hi ? C2.blurple : (item.sel ? C2.blurpleSoft : (isHover ? 'rgba(88,101,242,0.05)' : 'transparent')),
      color: item.hi ? '#fff' : C2.text,
      fontSize: 11.5,
      borderRadius: 4,
      margin: '1px 4px',
      position: 'relative',
    }}>
      <span style={{
        width: 64, textAlign: 'right',
        fontVariantNumeric: 'tabular-nums',
        color: item.hi ? 'rgba(255,255,255,.85)' : (pct > 0.05 ? C2.text : C2.textMuted),
        fontWeight: pct > 0.1 ? 700 : 500,
        fontFamily: '"SF Mono", Menlo, monospace',
        fontSize: 10.5,
        flexShrink: 0,
      }}>{fmtSize(item.size)}</span>
      <KindGlyph kind={item.kind} color={item.hi ? '#fff' : c} size={13} />
      <span style={{ flex: 1, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', fontWeight: 500 }}>{item.name}</span>
      {isHover && !item.hi ? (
        <div style={{ display: 'flex', gap: 3, marginLeft: 4 }}>
          <button title="在 Finder 中显示 (⌘R)" onClick={(e) => e.stopPropagation()} style={{
            width: 18, height: 18, borderRadius: 4, border: 'none', padding: 0,
            background: '#fff', boxShadow: '0 0 0 0.5px rgba(20,15,30,0.14), 0 1px 2px rgba(0,0,0,.06)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: C2.textMuted, cursor: 'pointer',
          }}>
            <Icon.search width={9} height={9} />
          </button>
          <button title="移到保险箱 (⌘⌫)" onClick={(e) => e.stopPropagation()} style={{
            width: 18, height: 18, borderRadius: 4, border: 'none', padding: 0,
            background: C2.red, color: '#fff',
            display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer',
            boxShadow: `0 1px 3px ${C2.red}66`,
          }}>
            <Icon.trash width={9} height={9} />
          </button>
        </div>
      ) : (
        item.kind === 'folder' && (
          <Icon.chevronRight width={9} height={9} style={{ color: item.hi ? 'rgba(255,255,255,.7)' : C2.textFaint, flexShrink: 0 }} />
        )
      )}
    </div>
  );
};

const C2Column = ({ col, total, isLast, colIdx }) => {
  const [hover, setHover] = React.useState(null);
  return (
    <div style={{
      width: 218, flexShrink: 0,
      borderRight: isLast ? 'none' : `0.5px solid ${C2.border}`,
      overflow: 'auto',
      background: '#fff',
      display: 'flex', flexDirection: 'column',
    }}>
      <div style={{
        padding: '6px 12px',
        borderBottom: `0.5px solid ${C2.border}`,
        background: '#FAFAFA',
        flexShrink: 0,
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 10, color: C2.textMuted, fontWeight: 600, letterSpacing: 0.3, textTransform: 'uppercase' }}>
          <Icon.folder width={9} height={9} />
          <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{col.parent}</span>
          <span style={{ flex: 1 }}/>
          <span style={{ fontVariantNumeric: 'tabular-nums', fontFamily: '"SF Mono", monospace' }}>{col.items.length}</span>
        </div>
      </div>
      <div style={{ flex: 1, overflow: 'auto', padding: '4px 0' }}>
        {col.items.map((it, i) => (
          <C2ColumnRow
            key={i}
            item={it}
            total={col.items[0].size * 1.05}
            isHover={hover === i}
            onMouseEnter={() => setHover(i)}
            onMouseLeave={() => setHover(h => h === i ? null : h)}
          />
        ))}
      </div>
    </div>
  );
};

// Sidebar collapse toggle button (in title bar area)
const C2CollapseBtn = ({ side, collapsed, onClick }) => (
  <button onClick={onClick} title={`${collapsed ? '展开' : '收起'}${side === 'left' ? '左侧栏 ⌘1' : '右侧栏 ⌘2'}`} style={{
    width: 26, height: 22, borderRadius: 6, border: 'none', padding: 0,
    background: collapsed ? C2.blurpleSoft : 'transparent',
    color: collapsed ? C2.blurple : C2.textMuted,
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    cursor: 'pointer',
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

function CandyArtboard({ density = 'cozy' }) {
  const [leftCollapsed, setLeftCollapsed] = React.useState(false);
  const [rightCollapsed, setRightCollapsed] = React.useState(false);
  const items = DZ_DATA.items;
  const total = items.reduce((a, b) => a + b.size, 0);

  // 类型分布
  const groups = {};
  for (const it of items) groups[it.kind] = (groups[it.kind] || 0) + it.size;
  const groupList = Object.entries(groups).sort((a, b) => b[1] - a[1]);

  // 选中链 (面包屑): 开发 > node_modules > .pnpm > @next+swc-da…
  const breadcrumb = ['开发', 'node_modules', '.pnpm', '@next+swc-darwin-arm64@16.2.1'];

  // 当前 selected (最深一栏的高亮项)
  const selected = { name: '@next+swc-darwin-arm64@16.2.1', size: 0.121, kind: 'folder', tag: '依赖' };

  return (
    <div style={{
      width: '100%', height: '100%', display: 'flex', flexDirection: 'column',
      background: C2.bg, color: C2.text, overflow: 'hidden',
      fontFamily: '-apple-system, "PingFang SC", "SF Pro", system-ui, sans-serif',
    }}>
      {/* Title bar */}
      <div style={{
        height: 40, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px',
        flexShrink: 0,
      }}>
        <div style={{ display: 'flex', gap: 7 }}>
          {['#FF5F57', '#FEBC2E', '#28C840'].map(c => (
            <div key={c} style={{ width: 12, height: 12, borderRadius: 6, background: c }} />
          ))}
        </div>
        <div style={{ width: 14 }} />
        <C2CollapseBtn side="left" collapsed={leftCollapsed} onClick={() => setLeftCollapsed(v => !v)} />
        <div style={{ flex: 1, textAlign: 'center', fontSize: 12, fontWeight: 600, color: C2.textMuted, letterSpacing: 0.2 }}>
          DiskZen — 开发
        </div>
        <C2CollapseBtn side="right" collapsed={rightCollapsed} onClick={() => setRightCollapsed(v => !v)} />
        <div style={{ display: 'none', gap: 7 }}>
          {['#FF5F57'].map(c => (
            <div key={c} style={{ width: 12, height: 12, borderRadius: 6, background: c }} />
          ))}
        </div>
      </div>

      <div style={{ flex: 1, display: 'flex', minHeight: 0, padding: '0 10px 10px', gap: 10, position: 'relative' }}>
        {/* Sidebar */}
        {!leftCollapsed && (
        <div style={{
          width: 196, background: C2.sidebarBg, borderRadius: 16,
          padding: '12px 0', overflow: 'auto', flexShrink: 0,
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, padding: '4px 16px 14px' }}>
            <div style={{
              width: 28, height: 28, borderRadius: 8,
              background: C2.blurple,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              boxShadow: `0 4px 14px ${C2.blurple}55`,
            }}>
              <div style={{ width: 14, height: 14, borderRadius: 4, background: '#fff' }} />
            </div>
            <div>
              <div style={{ fontSize: 14, fontWeight: 700, letterSpacing: -0.3, lineHeight: 1.1 }}>DiskZen</div>
              <div style={{ fontSize: 9.5, color: C2.textMuted, fontFamily: '"SF Mono", monospace', letterSpacing: 0.3 }}>v1.0</div>
            </div>
          </div>

          <div style={{ fontSize: 10, fontWeight: 700, color: C2.textFaint, padding: '6px 18px', letterSpacing: 1 }}>位置</div>
          <C2SidebarItem icon={<Icon.home width={11} height={11} />} label="个人" accent={C2.blurple} />
          <C2SidebarItem icon={<Icon.download width={11} height={11} />} label="下载" accent="#3BA55D" />
          <C2SidebarItem icon={<Icon.desktop width={11} height={11} />} label="桌面" accent="#F0B232" />
          <C2SidebarItem icon={<Icon.folder width={11} height={11} />} label="开发" sel accent={C2.blurple} />
          <C2SidebarItem icon={<Icon.app width={11} height={11} />} label="应用程序" accent="#EB459E" />

          <div style={{ fontSize: 10, fontWeight: 700, color: C2.textFaint, padding: '14px 18px 6px', letterSpacing: 1 }}>类型</div>
          {groupList.map(([k, v]) => (
            <div key={k} style={{
              display: 'flex', alignItems: 'center', gap: 8,
              padding: '4px 18px', fontSize: 12, color: C2.textMuted,
            }}>
              <div style={{ width: 8, height: 8, borderRadius: 2, background: c2Color(k) }} />
              <span style={{ flex: 1, textTransform: 'capitalize' }}>{k}</span>
              <span style={{ fontVariantNumeric: 'tabular-nums', fontSize: 11, fontFamily: '"SF Mono", monospace' }}>{v.toFixed(1)}G</span>
            </div>
          ))}

          <div style={{ marginTop: 16 }}>
            <C2SidebarItem icon={<Icon.shield width={12} height={12} />} label="保险箱" accent="#23A55A" badge={DZ_DATA.trashCount} />
          </div>
        </div>
        )}

        {/* Main */}
        <div style={{
          flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0,
          background: C2.contentBg, borderRadius: 16, overflow: 'hidden',
        }}>
          {/* Hero strip */}
          <div style={{
            padding: '14px 20px 12px',
            background: `linear-gradient(135deg, ${C2.blurple}10 0%, #F4F2FF 100%)`,
            borderBottom: `1px solid ${C2.border}`,
            flexShrink: 0,
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 11, color: C2.textMuted, fontFamily: '"SF Mono", monospace' }}>
              {breadcrumb.map((s, i) => (
                <React.Fragment key={i}>
                  {i > 0 && <Icon.chevronRight width={9} height={9} style={{ color: C2.textFaint }} />}
                  <span style={{
                    color: i === breadcrumb.length - 1 ? C2.blurple : C2.textMuted,
                    fontWeight: i === breadcrumb.length - 1 ? 700 : 500,
                    padding: '1px 6px', borderRadius: 4,
                    background: i === breadcrumb.length - 1 ? '#fff' : 'transparent',
                  }}>{s}</span>
                </React.Fragment>
              ))}
              <div style={{ flex: 1 }} />
              <div style={{
                display: 'flex', alignItems: 'center', gap: 6,
                fontSize: 11, color: C2.textMuted, padding: '3px 10px',
                background: '#fff', borderRadius: 999, border: `0.5px solid ${C2.border}`,
              }}>
                <Icon.search width={11} height={11} /> 搜索
              </div>
            </div>

            <div style={{ display: 'flex', alignItems: 'flex-end', gap: 18, marginTop: 12 }}>
              <div>
                <div style={{ fontSize: 36, fontWeight: 700, letterSpacing: -1.2, lineHeight: 1, fontVariantNumeric: 'tabular-nums', color: C2.blurple }}>
                  {total.toFixed(1)}
                  <span style={{ fontSize: 16, fontWeight: 600, color: C2.textMuted, marginLeft: 4 }}>GB</span>
                </div>
                <div style={{ fontSize: 11, color: C2.textMuted, marginTop: 2 }}>
                  {DZ_DATA.scanned.toLocaleString()} 项 · 扫描完成
                </div>
              </div>

              <div style={{ flex: 1, marginLeft: 8 }}>
                <div style={{ display: 'flex', height: 22, borderRadius: 6, overflow: 'hidden', background: 'rgba(0,0,0,.04)' }}>
                  {groupList.map(([k, v]) => (
                    <div key={k} title={`${k} ${v.toFixed(1)}GB`}
                      style={{
                        width: `${(v/total) * 100}%`,
                        background: c2Color(k),
                        position: 'relative',
                      }}>
                      {(v/total) > 0.18 && (
                        <span style={{
                          position: 'absolute', inset: 0, display: 'flex',
                          alignItems: 'center', justifyContent: 'center',
                          fontSize: 9.5, color: '#fff', fontWeight: 700,
                        }}>{(v/total*100).toFixed(0)}%</span>
                      )}
                    </div>
                  ))}
                </div>
                <div style={{ display: 'flex', gap: 6, marginTop: 6, flexWrap: 'wrap' }}>
                  {groupList.slice(0, 4).map(([k]) => <C2Pill key={k} kind={k} label={k} />)}
                </div>
              </div>
            </div>
          </div>

          {/* Miller Columns */}
          <div style={{ flex: 1, display: 'flex', minHeight: 0, overflow: 'auto' }}>
            {COLS.map((col, i) => (
              <C2Column key={i} col={col} total={total} isLast={i === COLS.length - 1} />
            ))}
            {/* trailing empty column for visual balance */}
            <div style={{ flex: 1, minWidth: 80, background: '#FAFAFA' }}/>
          </div>
        </div>

        {/* Detail panel */}
        {!rightCollapsed && (
        <div style={{
          width: 196, background: C2.sidebarBg, borderRadius: 16,
          padding: 14, flexShrink: 0, fontSize: 12,
          display: 'flex', flexDirection: 'column', gap: 10,
        }}>
          <div style={{
            height: 80, borderRadius: 12,
            background: `linear-gradient(135deg, ${C2.blurple}, ${C2.blurpleLight})`,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: '#fff', position: 'relative', overflow: 'hidden',
            boxShadow: `0 4px 16px ${C2.blurple}40`,
          }}>
            <KindGlyph kind="folder" color="#fff" size={38} />
            <div style={{
              position: 'absolute', top: 6, right: 6, fontSize: 9.5, fontWeight: 700,
              background: 'rgba(255,255,255,.22)', padding: '2px 6px', borderRadius: 6, color: '#fff',
              backdropFilter: 'blur(6px)', fontFamily: '"SF Mono", monospace',
            }}>121MB</div>
          </div>

          <div style={{ fontSize: 13, fontWeight: 700, wordBreak: 'break-all', lineHeight: 1.3 }}>
            @next+swc-darwin-arm64@16.2.1
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginTop: -4 }}>
            <C2Pill kind="folder" label="依赖包" />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '5px 10px', fontSize: 11 }}>
            <span style={{ color: C2.textMuted }}>大小</span>
            <span style={{ fontVariantNumeric: 'tabular-nums', fontWeight: 700, fontFamily: '"SF Mono", monospace' }}>121.6 MB</span>
            <span style={{ color: C2.textMuted }}>包含</span>
            <span style={{ fontVariantNumeric: 'tabular-nums' }}>1 项</span>
            <span style={{ color: C2.textMuted }}>修改</span><span>3 天前</span>
            <span style={{ color: C2.textMuted }}>层级</span>
            <span style={{ fontFamily: '"SF Mono", monospace', fontSize: 10, color: C2.textMuted }}>4 / 4</span>
          </div>

          <div style={{
            marginTop: 4, padding: 10, borderRadius: 10,
            background: '#fff', border: `0.5px solid ${C2.border}`,
          }}>
            <div style={{ fontSize: 10, fontWeight: 700, color: C2.blurple, letterSpacing: 0.5, textTransform: 'uppercase', marginBottom: 4 }}>
              ✦ 智能识别
            </div>
            <div style={{ fontSize: 11, lineHeight: 1.5, color: C2.text }}>
              这是 <b>SWC 的 Mac 平台二进制</b> · 删除后下次构建会自动重新下载.
            </div>
          </div>

          <div style={{ flex: 1 }} />

          <button style={{
            border: 'none', background: '#fff', borderRadius: 10,
            padding: '7px 0', fontSize: 11.5, color: C2.text, fontWeight: 600,
            border: `0.5px solid ${C2.borderStrong}`, cursor: 'pointer',
          }}>在 Finder 中显示</button>
          <button style={{
            border: 'none', borderRadius: 10,
            padding: '8px 0', fontSize: 12, fontWeight: 700, color: '#fff',
            background: C2.blurple,
            boxShadow: `0 4px 12px ${C2.blurple}55`,
            cursor: 'pointer',
            display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
            fontFamily: 'inherit',
          }}>
            移到保险箱
            <kbd style={{
              fontSize: 10, fontFamily: '"SF Mono", monospace', fontWeight: 600,
              padding: '1px 5px', borderRadius: 3,
              background: 'rgba(255,255,255,.22)', color: '#fff',
            }}>⌘⌫</kbd>
          </button>
        </div>
        )}

        {/* Floating undo toast — appears 5s after a delete */}
        <div style={{
          position: 'absolute', bottom: 18, left: '50%', transform: 'translateX(-50%)',
          background: '#1B1A1F', color: '#fff',
          padding: '9px 12px 9px 14px', borderRadius: 12,
          display: 'flex', alignItems: 'center', gap: 12,
          fontSize: 12, boxShadow: '0 12px 32px rgba(0,0,0,.28), 0 0 0 0.5px rgba(255,255,255,.06)',
          minWidth: 380,
        }}>
          <Icon.shield width={14} height={14} style={{ color: C2.green, flexShrink: 0 }} />
          <span style={{ flex: 1 }}>已移到保险箱 · <b>DerivedData</b> <span style={{ color: 'rgba(255,255,255,.6)', fontFamily: '"SF Mono", monospace', fontSize: 11 }}>(28.1 GB)</span></span>
          <button style={{
            border: 'none', background: 'transparent', color: C2.blurpleLight,
            fontSize: 12, fontWeight: 700, cursor: 'pointer', padding: '2px 4px',
            fontFamily: 'inherit', display: 'flex', alignItems: 'center', gap: 5,
          }}>
            ↶ 撤回
            <kbd style={{
              fontSize: 10, fontFamily: '"SF Mono", monospace',
              padding: '1px 4px', borderRadius: 3,
              background: 'rgba(255,255,255,.1)', color: 'rgba(255,255,255,.65)',
            }}>⌘Z</kbd>
          </button>
          <span style={{ fontSize: 10, color: 'rgba(255,255,255,.4)', fontFamily: '"SF Mono", monospace', minWidth: 18, textAlign: 'right' }}>5s</span>
        </div>
      </div>
    </div>
  );
}

window.CandyArtboard = CandyArtboard;
