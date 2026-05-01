// 保险箱微缩 — 把 "保险箱" 这个差异化卖点单独做一个小卡片
// 4 套风格各一个版本, 用 prop 切换主题

const VAULT_THEMES = {
  classic: {
    bg: '#FBFAF7', text: '#1F1F1D', muted: '#6F6E6A', border: 'rgba(0,0,0,.08)',
    accent: '#34C759', surface: '#F2F1ED',
  },
  candy: {
    bg: '#FFFFFF', text: '#1B1A1F', muted: '#6E6B72', border: 'rgba(20,15,30,.08)',
    accent: '#67E8B0', surface: '#F4EFE6',
  },
  zen: {
    bg: '#FBF9F4', text: '#1F2A24', muted: '#7A8580', border: 'rgba(31,42,36,.10)',
    accent: '#3D5944', surface: '#F4F1EA',
  },
  neon: {
    bg: '#0F1014', text: '#E8E9EE', muted: '#8B8E9A', border: 'rgba(255,255,255,.06)',
    accent: '#34D399', surface: '#16181E',
  },
};

function VaultArtboard({ theme = 'classic' }) {
  const t = VAULT_THEMES[theme];
  const trash = DZ_DATA.trash;
  const isDark = theme === 'neon';
  const isZen = theme === 'zen';

  return (
    <div style={{
      width: '100%', height: '100%', background: t.bg, color: t.text,
      display: 'flex', flexDirection: 'column', overflow: 'hidden',
      fontFamily: isZen
        ? '"PingFang SC", "Songti SC", Charter, Georgia, serif'
        : '-apple-system, "PingFang SC", "SF Pro", system-ui, sans-serif',
    }}>
      {/* Title bar */}
      <div style={{
        height: 36, display: 'flex', alignItems: 'center', gap: 10, padding: '0 14px',
        borderBottom: `0.5px solid ${t.border}`, flexShrink: 0,
        background: isDark ? t.surface : 'transparent',
      }}>
        <div style={{ display: 'flex', gap: 7 }}>
          {['#FF5F57', '#FEBC2E', '#28C840'].map(c => (
            <div key={c} style={{ width: 11, height: 11, borderRadius: 6, background: c }} />
          ))}
        </div>
      </div>

      {/* Header */}
      <div style={{ padding: '24px 28px 16px', borderBottom: `0.5px solid ${t.border}`, flexShrink: 0 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 8 }}>
          <div style={{
            width: 40, height: 40, borderRadius: 10,
            background: isDark ? t.accent + '22' : t.accent + '18',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: t.accent,
          }}>
            <Icon.shield width={22} height={22} />
          </div>
          <div>
            <div style={{ fontSize: 18, fontWeight: 700, letterSpacing: -0.3 }}>保险箱</div>
            <div style={{ fontSize: 11.5, color: t.muted, marginTop: 2, fontStyle: isZen ? 'italic' : 'normal' }}>
              已删除的项目会保留 7 天 · 随时可恢复
            </div>
          </div>
        </div>
        <div style={{ display: 'flex', gap: 16, marginTop: 14 }}>
          {[
            { label: '项目', val: DZ_DATA.trashCount },
            { label: '占用', val: DZ_DATA.trashSize.toFixed(1) + 'G' },
            { label: '最早过期', val: '3 天' },
          ].map(s => (
            <div key={s.label}>
              <div style={{ fontSize: 10, color: t.muted, letterSpacing: 0.5 }}>{s.label}</div>
              <div style={{ fontSize: 18, fontWeight: 700, fontVariantNumeric: 'tabular-nums', color: t.accent, fontFamily: isZen ? '"SF Mono", monospace' : 'inherit' }}>
                {s.val}
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* List */}
      <div style={{ flex: 1, overflow: 'auto', padding: '0 0 16px' }}>
        {trash.map((it, i) => {
          const expiringSoon = it.daysLeft <= 2;
          return (
            <div key={i} style={{
              display: 'flex', alignItems: 'center', gap: 12,
              padding: '14px 28px',
              borderBottom: `0.5px solid ${t.border}`,
              fontSize: 13,
            }}>
              <div style={{
                width: 32, height: 32, borderRadius: 8,
                background: t.surface, display: 'flex',
                alignItems: 'center', justifyContent: 'center',
                color: t.muted,
              }}>
                <KindGlyph kind="folder" color={t.muted} size={16} />
              </div>
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontWeight: 600, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{it.name}</div>
                <div style={{ fontSize: 11, color: t.muted, marginTop: 2 }}>
                  原: ~/Downloads/{it.name} · {fmtSize(it.size)}
                </div>
              </div>
              <div style={{ textAlign: 'right' }}>
                <div style={{
                  fontSize: 11, fontWeight: 600,
                  color: expiringSoon ? '#FF9500' : t.muted,
                  fontFamily: '"SF Mono", monospace',
                }}>
                  {it.daysLeft} 天后清除
                </div>
                <div style={{
                  fontSize: 9.5, color: t.muted, marginTop: 2, letterSpacing: 0.5,
                }}>
                  {expiringSoon ? '⚠ 即将过期' : '已保护'}
                </div>
              </div>
              <button style={{
                border: `1px solid ${t.accent}`, background: 'transparent',
                color: t.accent, borderRadius: 7,
                padding: '5px 12px', fontSize: 11.5, fontWeight: 600,
                cursor: 'pointer', fontFamily: 'inherit',
              }}>恢复</button>
            </div>
          );
        })}
      </div>

      {/* Footer */}
      <div style={{
        padding: '12px 28px', borderTop: `0.5px solid ${t.border}`,
        display: 'flex', alignItems: 'center', gap: 10, flexShrink: 0,
        background: isDark ? t.surface : 'transparent',
      }}>
        <div style={{ flex: 1, fontSize: 11, color: t.muted }}>
          所有删除的文件都在这里 · 只有「清空保险箱」会真正释放空间
        </div>
        <button style={{
          border: 'none', background: 'transparent', color: t.muted,
          fontSize: 11.5, cursor: 'pointer', fontFamily: 'inherit',
          padding: '6px 10px',
        }}>清空保险箱</button>
      </div>
    </div>
  );
}

window.VaultArtboard = VaultArtboard;
