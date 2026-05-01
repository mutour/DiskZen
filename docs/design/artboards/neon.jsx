// 方向 4 — Neon Inspector (Dark)
// Discord 暗色 + 荧光多彩 + 数据感. 像一个磁盘的检查器, 而不是文件管理器.
// 黑色底 + 高饱和色块 + 渐变 + 强烈的视觉对比.

const C4 = {
  bg: '#0F1014',
  panel: '#16181E',
  panel2: '#1B1E26',
  panelHover: '#22262F',
  text: '#E8E9EE',
  textMuted: '#8B8E9A',
  textFaint: '#5A5D68',
  border: 'rgba(255,255,255,0.06)',
  borderStrong: 'rgba(255,255,255,0.12)',
  // neon palette
  pink: '#FF4D8F',
  purple: '#A78BFA',
  cyan: '#22D3EE',
  green: '#34D399',
  orange: '#FB923C',
  yellow: '#FBBF24',
};

const C4SidebarItem = ({ icon, label, sel, badge, accent }) => (
  <div style={{
    display: 'flex', alignItems: 'center', gap: 10,
    margin: '0 8px', padding: '7px 10px', borderRadius: 8,
    background: sel ? 'rgba(167,139,250,0.12)' : 'transparent',
    color: sel ? C4.text : C4.textMuted,
    fontSize: 13, fontWeight: sel ? 600 : 500,
    cursor: 'pointer', position: 'relative',
  }}>
    {sel && <div style={{ position: 'absolute', left: -8, top: 8, bottom: 8, width: 2, background: accent || C4.purple, borderRadius: 1 }} />}
    <div style={{ width: 16, height: 16, color: accent || C4.textMuted, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      {icon}
    </div>
    <span style={{ flex: 1 }}>{label}</span>
    {badge != null && (
      <span style={{
        fontSize: 10, fontWeight: 700, padding: '1px 6px', borderRadius: 8,
        background: C4.pink, color: '#fff',
      }}>{badge}</span>
    )}
  </div>
);

const C4Row = ({ item, total, sel, onClick, max }) => {
  const pct = item.size / total;
  const c = kindColor(item.kind, 'neon');
  // bar 用相对最大值, 让大文件看起来真的很大
  const barW = item.size / max;
  return (
    <div onClick={onClick} style={{
      display: 'grid', gridTemplateColumns: '28px 1fr 200px 80px 90px',
      alignItems: 'center', gap: 12,
      height: 38, padding: '0 16px',
      background: sel ? 'rgba(167,139,250,0.10)' : 'transparent',
      borderLeft: sel ? `2px solid ${c}` : '2px solid transparent',
      cursor: 'pointer',
      fontSize: 12.5, color: C4.text,
      borderBottom: `1px solid ${C4.border}`,
      transition: 'background .12s',
    }}>
      <div style={{
        width: 22, height: 22, borderRadius: 6, background: c + '22',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        color: c, flexShrink: 0,
      }}>
        <KindGlyph kind={item.kind} color={c} size={12} />
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0 }}>
        <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', fontWeight: pct > 0.1 ? 600 : 400 }}>{item.name}</span>
        {item.tag && (
          <span style={{
            fontSize: 9.5, fontWeight: 700, padding: '1px 5px', borderRadius: 3,
            background: c + '22', color: c, letterSpacing: 0.5,
            flexShrink: 0, textTransform: 'uppercase',
          }}>{item.tag}</span>
        )}
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
        <div style={{ flex: 1, height: 6, background: 'rgba(255,255,255,0.05)', borderRadius: 3, overflow: 'hidden', position: 'relative' }}>
          <div style={{
            position: 'absolute', inset: 0, width: `${barW * 100}%`,
            background: `linear-gradient(90deg, ${c}, ${c}88)`,
            borderRadius: 3,
            boxShadow: barW > 0.3 ? `0 0 10px ${c}aa` : 'none',
          }} />
        </div>
        <span style={{ fontSize: 10, color: C4.textFaint, fontVariantNumeric: 'tabular-nums', width: 36, textAlign: 'right' }}>
          {(pct * 100).toFixed(1)}%
        </span>
      </div>
      <span style={{ textAlign: 'right', fontVariantNumeric: 'tabular-nums', fontWeight: 600, color: pct > 0.2 ? c : C4.text, fontFamily: '"SF Mono", monospace', fontSize: 12 }}>
        {fmtSize(item.size)}
      </span>
      <span style={{ color: C4.textMuted, fontSize: 11 }}>{item.mtime}</span>
    </div>
  );
};

function NeonArtboard() {
  const [sel, setSel] = React.useState(0);
  const items = DZ_DATA.items;
  const total = items.reduce((a, b) => a + b.size, 0);
  const max = Math.max(...items.map(i => i.size));
  const selected = items[sel];

  const groups = {};
  for (const it of items) groups[it.kind] = (groups[it.kind] || 0) + it.size;
  const groupList = Object.entries(groups).sort((a, b) => b[1] - a[1]);

  return (
    <div style={{
      width: '100%', height: '100%', display: 'flex', flexDirection: 'column',
      background: C4.bg, color: C4.text, overflow: 'hidden',
      fontFamily: '-apple-system, "PingFang SC", "SF Pro", system-ui, sans-serif',
    }}>
      {/* Title bar */}
      <div style={{
        height: 38, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px',
        flexShrink: 0, borderBottom: `1px solid ${C4.border}`,
        background: C4.panel,
      }}>
        <div style={{ display: 'flex', gap: 7 }}>
          {['#FF5F57', '#FEBC2E', '#28C840'].map(c => (
            <div key={c} style={{ width: 12, height: 12, borderRadius: 6, background: c }} />
          ))}
        </div>
        <div style={{ flex: 1, textAlign: 'center', fontSize: 12, fontWeight: 600, color: C4.textMuted, fontFamily: '"SF Mono", monospace', letterSpacing: 0.5 }}>
          DiskZen
        </div>
        <div style={{ width: 50 }} />
      </div>

      <div style={{ flex: 1, display: 'flex', minHeight: 0 }}>
        {/* Sidebar */}
        <div style={{
          width: 196, background: C4.panel, padding: '14px 0',
          borderRight: `1px solid ${C4.border}`, flexShrink: 0, overflow: 'auto',
        }}>
          {/* logo */}
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, padding: '0 16px 14px' }}>
            <div style={{
              width: 26, height: 26, borderRadius: 8,
              background: `conic-gradient(from 180deg, ${C4.pink}, ${C4.purple}, ${C4.cyan}, ${C4.green}, ${C4.pink})`,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              boxShadow: `0 0 16px ${C4.purple}66`,
            }}>
              <div style={{ width: 8, height: 8, borderRadius: '50%', background: C4.bg }} />
            </div>
            <span style={{ fontSize: 14, fontWeight: 700, letterSpacing: -0.2 }}>DiskZen</span>
          </div>

          <div style={{ fontSize: 10, fontWeight: 700, color: C4.textFaint, padding: '6px 16px', letterSpacing: 1.5 }}>位置</div>
          <C4SidebarItem icon={<Icon.home width={12} height={12} />} label="个人" accent={C4.purple} />
          <C4SidebarItem icon={<Icon.download width={12} height={12} />} label="下载" accent={C4.cyan} />
          <C4SidebarItem icon={<Icon.desktop width={12} height={12} />} label="桌面" accent={C4.green} />
          <C4SidebarItem icon={<Icon.folder width={12} height={12} />} label="开发" sel accent={C4.pink} />

          <div style={{ fontSize: 10, fontWeight: 700, color: C4.textFaint, padding: '14px 16px 6px', letterSpacing: 1.5 }}>类型</div>
          {groupList.map(([k, v]) => (
            <div key={k} style={{
              display: 'flex', alignItems: 'center', gap: 8,
              padding: '4px 16px', fontSize: 11.5, color: C4.textMuted,
            }}>
              <div style={{ width: 8, height: 8, borderRadius: 2, background: kindColor(k, 'neon'), boxShadow: `0 0 6px ${kindColor(k, 'neon')}` }} />
              <span style={{ flex: 1, textTransform: 'capitalize' }}>{k}</span>
              <span style={{ fontVariantNumeric: 'tabular-nums', fontFamily: '"SF Mono", monospace', fontSize: 10 }}>{v.toFixed(1)}G</span>
            </div>
          ))}

          <div style={{ marginTop: 16 }}>
            <C4SidebarItem icon={<Icon.shield width={12} height={12} />} label="保险箱" accent={C4.green} badge={DZ_DATA.trashCount} />
          </div>
        </div>

        {/* Main */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0, background: C4.bg }}>
          {/* Hero */}
          <div style={{
            padding: '18px 22px',
            background: `radial-gradient(ellipse at top right, ${C4.purple}22 0%, transparent 60%), ${C4.bg}`,
            borderBottom: `1px solid ${C4.border}`,
            flexShrink: 0,
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 11, color: C4.textMuted, marginBottom: 8, fontFamily: '"SF Mono", monospace' }}>
              <span style={{ color: C4.cyan }}>~/</span>
              {DZ_DATA.breadcrumb.slice(1).map((s, i) => (
                <React.Fragment key={i}>
                  <Icon.chevronRight width={9} height={9} />
                  <span style={{ color: i === DZ_DATA.breadcrumb.length - 2 ? C4.text : C4.textMuted }}>{s}</span>
                </React.Fragment>
              ))}
              <div style={{ flex: 1 }} />
              <div style={{
                display: 'flex', alignItems: 'center', gap: 6,
                padding: '3px 10px', borderRadius: 6, background: C4.panel,
                border: `1px solid ${C4.border}`, color: C4.textMuted,
              }}>
                <Icon.search width={11} height={11} /> 搜索
              </div>
            </div>

            <div style={{ display: 'flex', alignItems: 'flex-end', gap: 22 }}>
              <div>
                <div style={{ fontSize: 12, color: C4.textMuted, marginBottom: 4 }}>当前目录占用</div>
                <div style={{ display: 'flex', alignItems: 'baseline', gap: 6 }}>
                  <span style={{
                    fontSize: 44, fontWeight: 700, lineHeight: 1, fontVariantNumeric: 'tabular-nums', letterSpacing: -1.5,
                    background: `linear-gradient(135deg, ${C4.pink}, ${C4.purple})`,
                    WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent',
                    backgroundClip: 'text',
                  }}>{total.toFixed(1)}</span>
                  <span style={{ fontSize: 18, fontWeight: 600, color: C4.textMuted }}>GB</span>
                </div>
              </div>
              <div style={{
                padding: '8px 14px', borderRadius: 8, background: C4.panel,
                border: `1px solid ${C4.border}`,
              }}>
                <div style={{ fontSize: 10, color: C4.textFaint, marginBottom: 2, letterSpacing: 1 }}>项目数</div>
                <div style={{ fontSize: 18, fontWeight: 600, fontVariantNumeric: 'tabular-nums' }}>{DZ_DATA.scanned.toLocaleString()}</div>
              </div>
              <div style={{
                padding: '8px 14px', borderRadius: 8, background: C4.panel,
                border: `1px solid ${C4.border}`,
              }}>
                <div style={{ fontSize: 10, color: C4.textFaint, marginBottom: 2, letterSpacing: 1 }}>最大项</div>
                <div style={{ fontSize: 14, fontWeight: 600, color: C4.pink }}>node_modules</div>
              </div>
              <div style={{ flex: 1 }} />
              <div>
                <div style={{ fontSize: 10, color: C4.textFaint, marginBottom: 4, letterSpacing: 1 }}>类型分布</div>
                <div style={{ display: 'flex', height: 6, width: 220, borderRadius: 3, overflow: 'hidden', background: C4.panel }}>
                  {groupList.map(([k, v]) => (
                    <div key={k} style={{ width: `${(v/total) * 100}%`, background: kindColor(k, 'neon'), boxShadow: `inset 0 0 4px ${kindColor(k, 'neon')}88` }} />
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* List header */}
          <div style={{
            display: 'grid', gridTemplateColumns: '28px 1fr 200px 80px 90px',
            gap: 12, padding: '8px 16px',
            fontSize: 10, fontWeight: 700, color: C4.textFaint,
            letterSpacing: 1.2, textTransform: 'uppercase',
            borderBottom: `1px solid ${C4.border}`,
            background: C4.panel, flexShrink: 0,
          }}>
            <span />
            <span>名称</span>
            <span>占比</span>
            <span style={{ textAlign: 'right' }}>大小 ↓</span>
            <span>修改</span>
          </div>

          <div style={{ flex: 1, overflow: 'auto', background: C4.bg }}>
            {items.map((it, i) => (
              <C4Row key={it.name} item={it} total={total} max={max} sel={i === sel} onClick={() => setSel(i)} />
            ))}
          </div>
        </div>

        {/* Detail */}
        <div style={{
          width: 210, background: C4.panel, padding: 16, flexShrink: 0,
          borderLeft: `1px solid ${C4.border}`,
          display: 'flex', flexDirection: 'column', gap: 12,
        }}>
          <div style={{
            height: 90, borderRadius: 12,
            background: `radial-gradient(ellipse at top, ${kindColor(selected.kind, 'neon')}44 0%, ${C4.panel2} 70%)`,
            border: `1px solid ${kindColor(selected.kind, 'neon')}33`,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            position: 'relative', overflow: 'hidden',
          }}>
            <KindGlyph kind={selected.kind} color={kindColor(selected.kind, 'neon')} size={42} />
            <div style={{
              position: 'absolute', bottom: 6, right: 8,
              fontSize: 9.5, fontWeight: 700, letterSpacing: 1,
              color: kindColor(selected.kind, 'neon'), textTransform: 'uppercase',
              fontFamily: '"SF Mono", monospace',
            }}>{selected.tag}</div>
          </div>

          <div style={{ fontSize: 13, fontWeight: 700, wordBreak: 'break-all', lineHeight: 1.3 }}>{selected.name}</div>

          <div style={{
            fontFamily: '"SF Mono", monospace', fontSize: 11, lineHeight: 1.9,
            paddingTop: 8, borderTop: `1px solid ${C4.border}`,
          }}>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ color: C4.textFaint }}>SIZE</span>
              <span style={{ color: kindColor(selected.kind, 'neon'), fontWeight: 700, fontVariantNumeric: 'tabular-nums' }}>{fmtSize(selected.size)}</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ color: C4.textFaint }}>SHARE</span>
              <span style={{ fontVariantNumeric: 'tabular-nums' }}>{((selected.size/total)*100).toFixed(2)}%</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ color: C4.textFaint }}>MTIME</span>
              <span style={{ color: C4.textMuted }}>{selected.mtime}</span>
            </div>
            {selected.children && (
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: C4.textFaint }}>ITEMS</span>
                <span style={{ fontVariantNumeric: 'tabular-nums' }}>{selected.children.toLocaleString()}</span>
              </div>
            )}
          </div>

          <div style={{ flex: 1 }} />

          <button style={{
            border: `1px solid ${C4.borderStrong}`, background: C4.panel2,
            color: C4.text, borderRadius: 7, padding: '8px 0',
            fontSize: 12, fontWeight: 500, cursor: 'pointer', fontFamily: 'inherit',
          }}>在 Finder 中显示</button>
          <button style={{
            border: 'none', borderRadius: 7, padding: '9px 0',
            background: `linear-gradient(135deg, ${C4.pink}, ${C4.purple})`,
            color: '#fff', fontSize: 12, fontWeight: 700, cursor: 'pointer',
            boxShadow: `0 4px 16px ${C4.pink}55`, fontFamily: 'inherit',
          }}>移到保险箱</button>
        </div>
      </div>

      {/* Status bar */}
      <div style={{
        height: 24, padding: '0 14px', display: 'flex', alignItems: 'center',
        gap: 12, fontSize: 10.5, color: C4.textMuted,
        borderTop: `1px solid ${C4.border}`, background: C4.panel, flexShrink: 0,
        fontFamily: '"SF Mono", monospace', letterSpacing: 0.3,
      }}>
        <span style={{ color: C4.green }}>●</span>
        <span>SCAN COMPLETE</span>
        <span style={{ color: C4.textFaint }}>·</span>
        <span>{items.length} items</span>
        <span style={{ color: C4.textFaint }}>·</span>
        <span>{total.toFixed(1)} GB</span>
        <div style={{ flex: 1 }} />
        <span>VAULT: {DZ_DATA.trashSize.toFixed(1)} GB</span>
      </div>
    </div>
  );
}

window.NeonArtboard = NeonArtboard;
