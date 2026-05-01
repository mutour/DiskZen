// 方向 3 — Zen Garden
// 安静、克制、典雅. 米白底、墨绿点缀. 文件大小用浓淡而非颜色表达占比.
// "保险箱" 在这版中作为视觉中心被强调 — 一个安静的小图章.
// 衬线 + 等宽数字, 像在阅读一本设计精良的清单.

const C3 = {
  bg: '#F4F1EA',
  paper: '#FBF9F4',
  ink: '#1F2A24',
  inkSoft: '#3E4A44',
  inkMuted: '#7A8580',
  inkFaint: '#B0B5AF',
  rule: 'rgba(31,42,36,0.10)',
  ruleSoft: 'rgba(31,42,36,0.05)',
  moss: '#3D5944',         // 主调墨绿
  mossLight: '#6A8A6F',
  amber: '#A87C4F',        // 暖琥珀提亮
  vault: '#3D5944',
  // 占比用浓淡 (不再用红黄绿色阶, 改为墨色饱和度)
  shade: (pct) => `rgba(61, 89, 68, ${0.15 + Math.min(0.6, pct * 1.2)})`,
};

const C3Mark = ({ children, size = 14 }) => (
  <span style={{
    fontFamily: '"SF Mono", "Menlo", monospace',
    fontSize: size, color: C3.inkMuted, letterSpacing: 0.4,
  }}>{children}</span>
);

const C3SidebarItem = ({ label, sel, num, glyph }) => (
  <div style={{
    display: 'flex', alignItems: 'baseline', gap: 8,
    padding: '6px 0',
    fontSize: 13, color: sel ? C3.ink : C3.inkSoft,
    fontWeight: sel ? 600 : 400,
    cursor: 'pointer',
    borderBottom: `0.5px solid ${C3.ruleSoft}`,
    position: 'relative',
  }}>
    {sel && <div style={{ position: 'absolute', left: -14, top: 12, width: 4, height: 4, borderRadius: 2, background: C3.moss }} />}
    <C3Mark size={10}>{glyph}</C3Mark>
    <span style={{ flex: 1 }}>{label}</span>
    {num != null && (
      <span style={{ fontFamily: '"SF Mono", "Menlo", monospace', fontSize: 11, color: C3.inkFaint, fontVariantNumeric: 'tabular-nums' }}>{num}</span>
    )}
  </div>
);

// 行: 数字编号 · 名字 · 等宽大小 · 浓淡条
const C3Row = ({ item, total, sel, onClick, idx }) => {
  const pct = item.size / total;
  return (
    <div onClick={onClick} style={{
      display: 'grid', gridTemplateColumns: '28px 1fr 90px 130px',
      alignItems: 'center', gap: 16,
      padding: '12px 24px',
      borderBottom: `0.5px solid ${C3.rule}`,
      background: sel ? 'rgba(61,89,68,0.05)' : 'transparent',
      cursor: 'pointer',
      fontSize: 13, color: C3.ink,
      position: 'relative',
    }}>
      {sel && <div style={{ position: 'absolute', left: 0, top: 0, bottom: 0, width: 2, background: C3.moss }} />}
      <span style={{ fontFamily: '"SF Mono", "Menlo", monospace', fontSize: 11, color: C3.inkFaint, fontVariantNumeric: 'tabular-nums' }}>
        {String(idx + 1).padStart(2, '0')}
      </span>
      <div style={{ minWidth: 0 }}>
        <div style={{ display: 'flex', alignItems: 'baseline', gap: 8 }}>
          {item.kind === 'folder' && <span style={{ color: C3.moss, fontSize: 11 }}>▸</span>}
          <span style={{ fontWeight: pct > 0.1 ? 600 : 500, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
            {item.name}
          </span>
          {item.tag && (
            <span style={{ fontSize: 10, color: C3.inkMuted, letterSpacing: 0.5, fontFamily: '"SF Mono", "Menlo", monospace' }}>
              · {item.tag}
            </span>
          )}
        </div>
        <div style={{ fontSize: 10.5, color: C3.inkFaint, marginTop: 2 }}>{item.mtime}</div>
      </div>
      <span style={{
        fontFamily: '"SF Mono", "Menlo", monospace',
        textAlign: 'right',
        fontVariantNumeric: 'tabular-nums',
        fontWeight: pct > 0.2 ? 600 : 400,
        color: pct > 0.2 ? C3.ink : C3.inkSoft,
        fontSize: 12.5,
      }}>{fmtSize(item.size)}</span>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
        <div style={{ flex: 1, height: 2, background: C3.ruleSoft, position: 'relative' }}>
          <div style={{ position: 'absolute', inset: 0, width: `${Math.max(2, pct * 100)}%`, background: C3.shade(pct) }} />
        </div>
        <span style={{ fontFamily: '"SF Mono", "Menlo", monospace', fontSize: 10, color: C3.inkFaint, width: 38, textAlign: 'right' }}>
          {(pct * 100).toFixed(1)}%
        </span>
      </div>
    </div>
  );
};

function ZenArtboard({ density = 'cozy' }) {
  const [sel, setSel] = React.useState(0);
  const items = DZ_DATA.items;
  const total = items.reduce((a, b) => a + b.size, 0);
  const selected = items[sel];

  return (
    <div style={{
      width: '100%', height: '100%', display: 'flex', flexDirection: 'column',
      background: C3.bg, color: C3.ink, overflow: 'hidden',
      fontFamily: '"PingFang SC", "Songti SC", "Iowan Old Style", "Charter", Georgia, serif',
    }}>
      {/* Title bar */}
      <div style={{
        height: 38, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px',
        flexShrink: 0,
        borderBottom: `0.5px solid ${C3.rule}`,
      }}>
        <div style={{ display: 'flex', gap: 7 }}>
          {['#FF5F57', '#FEBC2E', '#28C840'].map(c => (
            <div key={c} style={{ width: 12, height: 12, borderRadius: 6, background: c, opacity: .7 }} />
          ))}
        </div>
        <div style={{ flex: 1, textAlign: 'center', fontFamily: '"SF Mono", "Menlo", monospace', fontSize: 11, letterSpacing: 2, color: C3.inkMuted }}>
          DISKZEN · 静观
        </div>
        <div style={{ width: 50 }} />
      </div>

      <div style={{ flex: 1, display: 'flex', minHeight: 0 }}>
        {/* Sidebar — 像清单的目录页 */}
        <div style={{
          width: 200, padding: '24px 24px 24px 32px', flexShrink: 0,
          borderRight: `0.5px solid ${C3.rule}`,
          overflow: 'auto',
        }}>
          {/* 印章 logo */}
          <div style={{
            width: 48, height: 48, borderRadius: 4,
            border: `1.5px solid ${C3.moss}`,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: C3.moss, marginBottom: 16,
            position: 'relative',
          }}>
            <span style={{ fontSize: 22, fontWeight: 600, fontFamily: '"Songti SC", serif' }}>禅</span>
          </div>
          <div style={{ fontSize: 11, color: C3.inkMuted, fontFamily: '"SF Mono", monospace', letterSpacing: 1, marginBottom: 4 }}>DISKZEN</div>
          <div style={{ fontSize: 13, color: C3.inkSoft, fontStyle: 'italic', lineHeight: 1.5, marginBottom: 24 }}>
            看清,
            <br/>而后放下.
          </div>

          <C3Mark size={10}>位置</C3Mark>
          <div style={{ marginTop: 6 }}>
            <C3SidebarItem glyph="01" label="个人" />
            <C3SidebarItem glyph="02" label="下载" num="3.2G" />
            <C3SidebarItem glyph="03" label="桌面" />
            <C3SidebarItem glyph="04" label="开发" sel num="187G" />
            <C3SidebarItem glyph="05" label="文稿" />
          </div>

          <div style={{ marginTop: 28 }}>
            <C3Mark size={10}>近期</C3Mark>
            <div style={{ marginTop: 6 }}>
              {DZ_DATA.recents.slice(0, 3).map((p, i) => (
                <div key={i} style={{ fontSize: 11, color: C3.inkMuted, padding: '3px 0', fontFamily: '"SF Mono", monospace' }}>{p}</div>
              ))}
            </div>
          </div>
        </div>

        {/* Main */}
        <div style={{
          flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0, background: C3.paper,
        }}>
          {/* Header — 像扉页 */}
          <div style={{ padding: '32px 32px 20px', borderBottom: `0.5px solid ${C3.rule}`, flexShrink: 0 }}>
            <div style={{ display: 'flex', alignItems: 'baseline', gap: 12, marginBottom: 16 }}>
              <C3Mark size={11}>{DZ_DATA.breadcrumb.join(' / ')}</C3Mark>
            </div>
            <div style={{ display: 'flex', alignItems: 'flex-end', justifyContent: 'space-between' }}>
              <div>
                <div style={{ fontSize: 28, fontWeight: 600, letterSpacing: -0.4 }}>开发</div>
                <div style={{ fontSize: 12, color: C3.inkMuted, marginTop: 4, fontStyle: 'italic' }}>
                  共 {items.length} 项,占用 {total.toFixed(1)} GB
                </div>
              </div>
              <div style={{ textAlign: 'right' }}>
                <div style={{ fontFamily: '"SF Mono", monospace', fontSize: 36, fontWeight: 300, color: C3.moss, lineHeight: 1, letterSpacing: -1 }}>
                  {total.toFixed(1)}
                  <span style={{ fontSize: 14, color: C3.inkMuted, marginLeft: 4 }}>GB</span>
                </div>
                <div style={{ fontSize: 10, color: C3.inkFaint, marginTop: 4, letterSpacing: 1, fontFamily: '"SF Mono", monospace' }}>
                  扫描完成 · {DZ_DATA.scanned.toLocaleString()} 项
                </div>
              </div>
            </div>
          </div>

          {/* List */}
          <div style={{ flex: 1, overflow: 'auto' }}>
            {items.map((it, i) => (
              <C3Row key={it.name} item={it} total={total} sel={i === sel} onClick={() => setSel(i)} idx={i} />
            ))}
          </div>
        </div>

        {/* Detail — 保险箱 */}
        <div style={{
          width: 220, padding: 24, flexShrink: 0,
          borderLeft: `0.5px solid ${C3.rule}`,
          background: C3.bg,
          display: 'flex', flexDirection: 'column', gap: 14,
        }}>
          <C3Mark size={10}>选中</C3Mark>
          <div>
            <div style={{ fontSize: 16, fontWeight: 600, lineHeight: 1.3, wordBreak: 'break-all' }}>{selected.name}</div>
            <div style={{ fontSize: 11, color: C3.inkMuted, marginTop: 4, fontStyle: 'italic' }}>{selected.tag}</div>
          </div>

          <div style={{
            fontFamily: '"SF Mono", monospace', fontSize: 11,
            color: C3.inkSoft, lineHeight: 2,
            paddingTop: 10, borderTop: `0.5px solid ${C3.rule}`,
          }}>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ color: C3.inkFaint }}>大小</span>
              <span style={{ fontWeight: 600, fontVariantNumeric: 'tabular-nums' }}>{fmtSize(selected.size)}</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ color: C3.inkFaint }}>占比</span>
              <span style={{ fontVariantNumeric: 'tabular-nums' }}>{((selected.size/total)*100).toFixed(2)}%</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ color: C3.inkFaint }}>修改</span>
              <span>{selected.mtime}</span>
            </div>
            {selected.children && (
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: C3.inkFaint }}>项目</span>
                <span style={{ fontVariantNumeric: 'tabular-nums' }}>{selected.children.toLocaleString()}</span>
              </div>
            )}
          </div>

          {/* 保险箱 stamp */}
          <div style={{ flex: 1 }} />
          <div style={{
            border: `1px solid ${C3.moss}`,
            borderRadius: 4,
            padding: '10px 12px',
            background: 'rgba(61,89,68,0.04)',
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 6 }}>
              <Icon.shield width={13} height={13} style={{ color: C3.moss }} />
              <span style={{ fontSize: 11, fontWeight: 600, color: C3.moss, letterSpacing: 0.5 }}>保险箱</span>
            </div>
            <div style={{ fontSize: 11, color: C3.inkSoft, fontStyle: 'italic', lineHeight: 1.5 }}>
              删除后保留 7 天,
              <br/>随时可取回原处.
            </div>
            <div style={{ fontSize: 10, color: C3.inkFaint, marginTop: 6, fontFamily: '"SF Mono", monospace' }}>
              当前 · {DZ_DATA.trashCount} 项 / {DZ_DATA.trashSize.toFixed(1)}G
            </div>
          </div>

          <button style={{
            border: `1px solid ${C3.moss}`,
            background: C3.moss, color: C3.paper,
            borderRadius: 3, padding: '9px 0',
            fontSize: 12, fontWeight: 500, cursor: 'pointer',
            fontFamily: 'inherit', letterSpacing: 1,
          }}>移入保险箱</button>
          <button style={{
            border: `0.5px solid ${C3.rule}`, background: 'transparent',
            borderRadius: 3, padding: '8px 0',
            fontSize: 11, color: C3.inkSoft, cursor: 'pointer',
            fontFamily: 'inherit', letterSpacing: 1,
          }}>在 Finder 中显示</button>
        </div>
      </div>
    </div>
  );
}

window.ZenArtboard = ZenArtboard;
