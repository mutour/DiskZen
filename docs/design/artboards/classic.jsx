// 方向 1 — DiskZen Classic
// macOS 原生骨架,系统蓝主调,多彩文件类型 tag,严谨克制.
// 这版本最像真正的 Finder/系统设置,但用 DiskZen 自己的统计感强化"看得清".

const C1 = {
  bg: '#F2F1ED',
  sidebarBg: '#E8E6E1',
  sidebarItemSel: '#C7C4BD',
  contentBg: '#FBFAF7',
  detailBg: '#F2F1ED',
  border: 'rgba(0,0,0,0.08)',
  borderStrong: 'rgba(0,0,0,0.14)',
  text: '#1F1F1D',
  textMuted: '#6F6E6A',
  textFaint: '#9C9B97',
  accent: '#007AFF',
  accentSoft: 'rgba(0,122,255,.10)',
  rowAlt: 'rgba(0,0,0,0.02)',
  rowSel: 'rgba(0,122,255,.12)',
  // bar gradient by % of total
  barGreen: '#34C759',
  barYellow: '#FFCC00',
  barOrange: '#FF9500',
  barRed: '#FF3B30',
};

const c1Bar = (pct) => {
  if (pct >= 0.6) return C1.barRed;
  if (pct >= 0.3) return C1.barOrange;
  if (pct >= 0.1) return C1.barYellow;
  return C1.barGreen;
};

const C1TrafficLight = ({ c }) => (
  <div style={{ width: 12, height: 12, borderRadius: 6, background: c, border: '0.5px solid rgba(0,0,0,.15)' }} />
);

const C1SidebarSection = ({ title, children }) => (
  <div style={{ marginTop: 14 }}>
    <div style={{ fontSize: 11, fontWeight: 600, color: C1.textFaint, padding: '0 16px 4px', letterSpacing: 0.2 }}>{title}</div>
    {children}
  </div>
);

const C1SidebarItem = ({ icon, label, sel, badge, color }) => (
  <div style={{
    display: 'flex', alignItems: 'center', gap: 8,
    margin: '0 8px', padding: '5px 8px', borderRadius: 6,
    background: sel ? C1.sidebarItemSel : 'transparent',
    fontSize: 13, color: C1.text, fontWeight: sel ? 500 : 400,
    cursor: 'pointer',
  }}>
    <div style={{ width: 16, height: 16, color: color || C1.textMuted, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      {icon}
    </div>
    <span style={{ flex: 1 }}>{label}</span>
    {badge != null && (
      <span style={{ fontSize: 11, color: C1.textFaint, fontVariantNumeric: 'tabular-nums' }}>{badge}</span>
    )}
  </div>
);

const C1Crumb = ({ items }) => (
  <div style={{ display: 'flex', alignItems: 'center', gap: 4, fontSize: 13, color: C1.text, fontWeight: 500 }}>
    {items.map((s, i) => (
      <React.Fragment key={i}>
        {i > 0 && <Icon.chevronRight width={10} height={10} style={{ color: C1.textFaint }} />}
        <span style={{ color: i === items.length - 1 ? C1.text : C1.textMuted, padding: '2px 4px', borderRadius: 4 }}>{s}</span>
      </React.Fragment>
    ))}
  </div>
);

const C1Row = ({ item, total, sel, onClick, density = 'cozy' }) => {
  const pct = item.size / total;
  const rowH = density === 'compact' ? 26 : 32;
  return (
    <div onClick={onClick} style={{
      display: 'grid',
      gridTemplateColumns: '1fr 86px 110px 130px',
      alignItems: 'center', gap: 12,
      height: rowH, padding: '0 16px',
      background: sel ? C1.rowSel : 'transparent',
      borderBottom: `0.5px solid ${C1.border}`,
      cursor: 'default',
      fontSize: 12.5, color: C1.text,
    }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0 }}>
        <KindGlyph kind={item.kind} color={kindColor(item.kind, 'classic')} size={16} />
        <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{item.name}</span>
        {item.tag && (
          <span style={{
            fontSize: 10, fontWeight: 500, padding: '1px 6px', borderRadius: 4,
            background: kindColor(item.kind, 'classic') + '22',
            color: kindColor(item.kind, 'classic'),
            flexShrink: 0,
          }}>{item.tag}</span>
        )}
      </div>
      <span style={{ textAlign: 'right', fontVariantNumeric: 'tabular-nums', color: pct > 0.3 ? C1.text : C1.textMuted, fontWeight: pct > 0.3 ? 600 : 400 }}>
        {fmtSize(item.size)}
      </span>
      <span style={{ color: C1.textMuted, fontSize: 11.5 }}>{item.mtime}</span>
      <div style={{ position: 'relative', height: 6, background: 'rgba(0,0,0,.06)', borderRadius: 3, overflow: 'hidden' }}>
        <div style={{ position: 'absolute', inset: 0, width: `${Math.max(2, pct * 100)}%`, background: c1Bar(pct), borderRadius: 3 }} />
      </div>
    </div>
  );
};

function ClassicArtboard({ density = 'cozy' }) {
  const [sel, setSel] = React.useState(0);
  const items = DZ_DATA.items;
  const total = items.reduce((a, b) => a + b.size, 0);
  const selected = items[sel];

  return (
    <div style={{
      width: '100%', height: '100%', display: 'flex', flexDirection: 'column',
      background: C1.bg, fontFamily: '-apple-system, "PingFang SC", "SF Pro", system-ui, sans-serif',
      color: C1.text, overflow: 'hidden',
    }}>
      {/* Title bar */}
      <div style={{
        height: 38, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px',
        borderBottom: `0.5px solid ${C1.border}`,
        background: 'linear-gradient(180deg, #F8F7F3 0%, #ECEAE5 100%)',
        flexShrink: 0,
      }}>
        <div style={{ display: 'flex', gap: 7 }}>
          <C1TrafficLight c="#FF5F57" /><C1TrafficLight c="#FEBC2E" /><C1TrafficLight c="#28C840" />
        </div>
        <div style={{ flex: 1, display: 'flex', justifyContent: 'center', fontSize: 13, fontWeight: 600 }}>
          DiskZen — 开发
        </div>
        <div style={{ width: 50 }}/>
      </div>

      {/* Body */}
      <div style={{ flex: 1, display: 'flex', minHeight: 0 }}>
        {/* Sidebar */}
        <div style={{ width: 184, background: C1.sidebarBg, borderRight: `0.5px solid ${C1.border}`, padding: '12px 0', overflow: 'auto', flexShrink: 0 }}>
          <C1SidebarSection title="收藏夹">
            <C1SidebarItem icon={<Icon.home width={14} height={14} />} label="个人" />
            <C1SidebarItem icon={<Icon.download width={14} height={14} />} label="下载" />
            <C1SidebarItem icon={<Icon.desktop width={14} height={14} />} label="桌面" />
            <C1SidebarItem icon={<Icon.document width={14} height={14} />} label="文稿" />
            <C1SidebarItem icon={<Icon.app width={14} height={14} />} label="应用程序" />
          </C1SidebarSection>
          <C1SidebarSection title="最近">
            <C1SidebarItem icon={<Icon.folder width={14} height={14} />} label="开发" sel />
            <C1SidebarItem icon={<Icon.folder width={14} height={14} />} label="Movies" />
            <C1SidebarItem icon={<Icon.folder width={14} height={14} />} label="Desktop" />
          </C1SidebarSection>
          <C1SidebarSection title="DiskZen">
            <C1SidebarItem
              icon={<Icon.shield width={14} height={14} />}
              label="保险箱"
              badge={DZ_DATA.trashCount}
              color="#34C759"
            />
          </C1SidebarSection>
        </div>

        {/* Main */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0, background: C1.contentBg }}>
          {/* Toolbar */}
          <div style={{
            height: 44, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px',
            borderBottom: `0.5px solid ${C1.border}`, flexShrink: 0,
          }}>
            <C1Crumb items={DZ_DATA.breadcrumb} />
            <div style={{ flex: 1 }} />
            <div style={{
              display: 'flex', alignItems: 'center', gap: 4,
              border: `0.5px solid ${C1.borderStrong}`, borderRadius: 6, padding: '3px 8px',
              fontSize: 12, color: C1.textMuted, background: '#fff',
            }}>
              <Icon.search width={11} height={11} /> 搜索
            </div>
          </div>

          {/* Stats strip — 这个是 DiskZen 在 Finder 之上加的核心卖点 */}
          <div style={{
            display: 'flex', alignItems: 'center', gap: 16, padding: '10px 16px',
            borderBottom: `0.5px solid ${C1.border}`, background: '#fff', flexShrink: 0, fontSize: 12,
          }}>
            <div>
              <div style={{ color: C1.textMuted, fontSize: 11 }}>当前目录占用</div>
              <div style={{ fontSize: 18, fontWeight: 600, fontVariantNumeric: 'tabular-nums' }}>
                {total.toFixed(1)} <span style={{ fontSize: 12, fontWeight: 500, color: C1.textMuted }}>GB</span>
              </div>
            </div>
            <div style={{ width: 0.5, height: 28, background: C1.border }} />
            <div>
              <div style={{ color: C1.textMuted, fontSize: 11 }}>项目数</div>
              <div style={{ fontSize: 18, fontWeight: 600, fontVariantNumeric: 'tabular-nums' }}>
                {DZ_DATA.scanned.toLocaleString()}
              </div>
            </div>
            <div style={{ width: 0.5, height: 28, background: C1.border }} />
            <div style={{ flex: 1 }}>
              <div style={{ color: C1.textMuted, fontSize: 11, marginBottom: 4 }}>类型分布</div>
              <div style={{ display: 'flex', height: 8, borderRadius: 4, overflow: 'hidden' }}>
                {[
                  ['folder', 0.55], ['video', 0.10], ['archive', 0.08],
                  ['image', 0.05], ['doc', 0.03], ['audio', 0.02],
                ].map(([k, w]) => (
                  <div key={k} style={{ width: `${w * 100}%`, background: kindColor(k, 'classic') }} />
                ))}
                <div style={{ flex: 1, background: 'rgba(0,0,0,.06)' }} />
              </div>
            </div>
          </div>

          {/* List header */}
          <div style={{
            display: 'grid', gridTemplateColumns: '1fr 86px 110px 130px',
            gap: 12, padding: '6px 16px',
            fontSize: 11, fontWeight: 600, color: C1.textMuted,
            borderBottom: `0.5px solid ${C1.border}`,
            background: C1.contentBg, flexShrink: 0,
          }}>
            <span>名称</span>
            <span style={{ textAlign: 'right' }}>大小 ↓</span>
            <span>修改时间</span>
            <span>占比</span>
          </div>

          {/* Rows */}
          <div style={{ flex: 1, overflow: 'auto', background: '#fff' }}>
            {items.map((it, i) => (
              <C1Row key={it.name} item={it} total={total} sel={i === sel} onClick={() => setSel(i)} density={density} />
            ))}
          </div>
        </div>

        {/* Detail panel */}
        <div style={{ width: 200, background: C1.detailBg, borderLeft: `0.5px solid ${C1.border}`, padding: 16, flexShrink: 0, fontSize: 12, display: 'flex', flexDirection: 'column', gap: 10 }}>
          <div style={{
            width: 80, height: 80, borderRadius: 14, alignSelf: 'center',
            background: kindColor(selected.kind, 'classic') + '18',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: kindColor(selected.kind, 'classic'),
          }}>
            <KindGlyph kind={selected.kind} color={kindColor(selected.kind, 'classic')} size={42} />
          </div>
          <div style={{ fontSize: 13, fontWeight: 600, textAlign: 'center', wordBreak: 'break-all' }}>{selected.name}</div>
          <div style={{ fontSize: 11, color: C1.textMuted, textAlign: 'center', marginTop: -4 }}>{selected.tag}</div>

          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '6px 10px', fontSize: 11.5, marginTop: 8 }}>
            <span style={{ color: C1.textMuted }}>大小</span><span style={{ fontVariantNumeric: 'tabular-nums', fontWeight: 500 }}>{fmtSize(selected.size)}</span>
            <span style={{ color: C1.textMuted }}>占比</span><span style={{ fontVariantNumeric: 'tabular-nums' }}>{((selected.size/total)*100).toFixed(1)}%</span>
            <span style={{ color: C1.textMuted }}>修改</span><span>{selected.mtime}</span>
            {selected.children && (
              <>
                <span style={{ color: C1.textMuted }}>包含</span>
                <span style={{ fontVariantNumeric: 'tabular-nums' }}>{selected.children.toLocaleString()} 项</span>
              </>
            )}
            <span style={{ color: C1.textMuted }}>路径</span><span style={{ fontSize: 10.5, color: C1.textMuted, wordBreak: 'break-all' }}>~/开发/{selected.name}</span>
          </div>

          <div style={{ flex: 1 }} />

          <button style={{
            border: 'none', background: '#fff', borderRadius: 6,
            padding: '6px 0', fontSize: 12, color: C1.text,
            border: `0.5px solid ${C1.borderStrong}`, cursor: 'pointer',
          }}>在 Finder 中显示</button>
          <button style={{
            border: 'none', background: '#FF3B30', borderRadius: 6,
            padding: '7px 0', fontSize: 12, color: '#fff', fontWeight: 500, cursor: 'pointer',
          }}>移到保险箱</button>
        </div>
      </div>

      {/* Status bar */}
      <div style={{
        height: 24, padding: '0 14px', display: 'flex', alignItems: 'center',
        gap: 14, fontSize: 11, color: C1.textMuted,
        borderTop: `0.5px solid ${C1.border}`, background: C1.bg, flexShrink: 0,
      }}>
        <span>{items.length} 项</span>
        <span>·</span>
        <span>{total.toFixed(1)} GB</span>
        <span>·</span>
        <span style={{ color: '#34C759' }}>● 扫描完成</span>
        <div style={{ flex: 1 }} />
        <span>保险箱: {DZ_DATA.trashSize.toFixed(1)} GB</span>
      </div>
    </div>
  );
}

window.ClassicArtboard = ClassicArtboard;
