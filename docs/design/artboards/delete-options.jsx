// 删除交互的 5 种方案 — 各自一个紧凑 artboard
// 共享: Discord Blurple 主色 + Candy 风格

const DEL = {
  blurple: '#5865F2',
  blurpleSoft: 'rgba(88,101,242,0.10)',
  red: '#F23F42',
  redSoft: 'rgba(242,63,66,0.10)',
  green: '#23A55A',
  text: '#1B1A1F',
  textMuted: '#6E6B72',
  textFaint: '#A39FA8',
  border: 'rgba(20,15,30,0.08)',
  bg: '#FAF7F2', white: '#fff',
};

// ── 共享: 简化的一行 ──────────────────────────────────────
const ItemRow = ({ name, size, kind, hi, sel, children, onMouseEnter, onMouseLeave }) => (
  <div onMouseEnter={onMouseEnter} onMouseLeave={onMouseLeave} style={{
    display: 'flex', alignItems: 'center', gap: 8,
    padding: '0 10px', height: 30, margin: '1px 4px',
    borderRadius: 6, position: 'relative',
    background: hi ? DEL.blurple : (sel ? DEL.blurpleSoft : 'transparent'),
    color: hi ? '#fff' : DEL.text, fontSize: 12,
    cursor: 'pointer',
  }}>
    <span style={{
      width: 64, textAlign: 'right', fontFamily: '"SF Mono", monospace',
      fontSize: 10.5, fontVariantNumeric: 'tabular-nums', flexShrink: 0,
      color: hi ? 'rgba(255,255,255,.85)' : (size > 1 ? DEL.text : DEL.textMuted),
      fontWeight: size > 5 ? 700 : 500,
    }}>{fmtSize(size)}</span>
    <KindGlyph kind={kind} color={hi ? '#fff' : '#5865F2'} size={13} />
    <span style={{ flex: 1, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', fontWeight: 500 }}>{name}</span>
    {children}
  </div>
);

const titleBar = (
  <div style={{ height: 30, display: 'flex', alignItems: 'center', padding: '0 12px', flexShrink: 0 }}>
    <div style={{ display: 'flex', gap: 6 }}>
      {['#FF5F57', '#FEBC2E', '#28C840'].map(c => (
        <div key={c} style={{ width: 11, height: 11, borderRadius: 6, background: c }} />
      ))}
    </div>
  </div>
);

const cardChrome = {
  width: '100%', height: '100%', background: DEL.bg,
  fontFamily: '-apple-system, "PingFang SC", system-ui, sans-serif',
  display: 'flex', flexDirection: 'column', overflow: 'hidden',
};

const Annotation = ({ children }) => (
  <div style={{
    padding: '8px 14px', fontSize: 11, color: DEL.textMuted,
    background: '#FFF8DD', borderTop: `1px solid ${DEL.border}`,
    fontFamily: '"PingFang SC", system-ui, sans-serif', lineHeight: 1.5,
    flexShrink: 0,
  }}>{children}</div>
);

// ── 方案 A: Hover 行内按钮 ──────────────────────────────
function DeleteOptionA() {
  const [hover, setHover] = React.useState(2);
  const items = [
    { name: 'node_modules', size: 62.3, kind: 'folder' },
    { name: 'DerivedData', size: 28.1, kind: 'folder' },
    { name: '.git', size: 14.7, kind: 'folder' },
    { name: '产品发布会.mov', size: 9.8, kind: 'video' },
    { name: 'Pods', size: 7.4, kind: 'folder' },
    { name: 'backup-2025.zip', size: 5.2, kind: 'archive' },
  ];
  return (
    <div style={cardChrome}>
      {titleBar}
      <div style={{ padding: '8px 8px', flex: 1, background: '#fff', margin: '0 8px', borderRadius: 12, overflow: 'hidden' }}>
        <div style={{ fontSize: 11, fontWeight: 700, color: DEL.textFaint, padding: '4px 12px 8px', letterSpacing: 0.5 }}>
          A · 行内悬浮按钮
        </div>
        {items.map((it, i) => (
          <ItemRow key={i} {...it} sel={i === hover} onMouseEnter={() => setHover(i)}>
            {hover === i && (
              <div style={{ display: 'flex', gap: 4, marginLeft: 6 }}>
                <button title="在 Finder 中显示 (⌘R)" style={{
                  width: 22, height: 22, borderRadius: 5, border: 'none',
                  background: '#fff', boxShadow: `0 0 0 0.5px ${DEL.border}, 0 1px 2px rgba(0,0,0,.06)`,
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  color: DEL.textMuted, cursor: 'pointer', padding: 0,
                }}>
                  <Icon.search width={11} height={11} />
                </button>
                <button title="移到保险箱 (⌘⌫)" style={{
                  width: 22, height: 22, borderRadius: 5, border: 'none',
                  background: DEL.red, color: '#fff',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  cursor: 'pointer', padding: 0,
                  boxShadow: `0 1px 3px ${DEL.red}66`,
                }}>
                  <Icon.trash width={11} height={11} />
                </button>
              </div>
            )}
          </ItemRow>
        ))}
      </div>
      <Annotation>
        <b>悬浮即出现</b> · 不挤占行宽 · 红色按钮 + ⌘⌫ 快捷键 · <b>防误删</b>: 点击后底部 toast 5 秒撤回
      </Annotation>
    </div>
  );
}

// ── 方案 B: 长按确认 ──────────────────────────────────
function DeleteOptionB() {
  const [progress, setProgress] = React.useState(0.62);
  return (
    <div style={cardChrome}>
      {titleBar}
      <div style={{ padding: '8px 8px', flex: 1, background: '#fff', margin: '0 8px', borderRadius: 12, overflow: 'hidden' }}>
        <div style={{ fontSize: 11, fontWeight: 700, color: DEL.textFaint, padding: '4px 12px 8px', letterSpacing: 0.5 }}>
          B · 长按删除 (按住 600ms)
        </div>
        <ItemRow name="node_modules" size={62.3} kind="folder" sel />
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, padding: '0 10px', height: 30, margin: '1px 4px', borderRadius: 6, background: DEL.blurpleSoft, position: 'relative', fontSize: 12 }}>
          <span style={{ width: 64, textAlign: 'right', fontFamily: '"SF Mono", monospace', fontSize: 10.5, color: DEL.text, fontWeight: 700 }}>28.1 GB</span>
          <KindGlyph kind="folder" color={DEL.blurple} size={13} />
          <span style={{ flex: 1, fontWeight: 500 }}>DerivedData</span>
          <div style={{ position: 'relative', height: 22 }}>
            <button style={{
              position: 'relative', overflow: 'hidden',
              padding: '4px 10px', border: 'none',
              background: DEL.red, color: '#fff', fontSize: 11, fontWeight: 600,
              borderRadius: 5, cursor: 'pointer',
              fontFamily: 'inherit',
            }}>
              <span style={{ position: 'relative', zIndex: 1 }}>按住删除…</span>
              <div style={{
                position: 'absolute', left: 0, top: 0, bottom: 0,
                width: `${progress * 100}%`,
                background: 'rgba(255,255,255,.3)',
              }}/>
            </button>
          </div>
        </div>
        <ItemRow name=".git" size={14.7} kind="folder" />
        <ItemRow name="产品发布会.mov" size={9.8} kind="video" />
        <ItemRow name="Pods" size={7.4} kind="folder" />
        <ItemRow name="backup-2025.zip" size={5.2} kind="archive" />
      </div>
      <Annotation>
        <b>按住 600ms 才提交</b> · 进度条作为视觉反馈 · 中途松开取消 · 适合大文件夹的"再确认一次"
      </Annotation>
    </div>
  );
}

// ── 方案 C: 滑动删除 ──────────────────────────────────
function DeleteOptionC() {
  return (
    <div style={cardChrome}>
      {titleBar}
      <div style={{ padding: '8px 8px', flex: 1, background: '#fff', margin: '0 8px', borderRadius: 12, overflow: 'hidden' }}>
        <div style={{ fontSize: 11, fontWeight: 700, color: DEL.textFaint, padding: '4px 12px 8px', letterSpacing: 0.5 }}>
          C · 滑动显示操作 (类 iOS Mail)
        </div>
        <ItemRow name="node_modules" size={62.3} kind="folder" />
        <ItemRow name="DerivedData" size={28.1} kind="folder" />

        {/* 滑出态 */}
        <div style={{ position: 'relative', height: 30, margin: '1px 4px', borderRadius: 6, overflow: 'hidden' }}>
          {/* 露出的操作 */}
          <div style={{ position: 'absolute', right: 0, top: 0, bottom: 0, display: 'flex', gap: 0 }}>
            <button style={{ width: 64, border: 'none', background: DEL.blurple, color: '#fff', fontSize: 10, fontWeight: 600, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 2, cursor: 'pointer', fontFamily: 'inherit' }}>
              <Icon.search width={12} height={12} /> Finder
            </button>
            <button style={{ width: 64, border: 'none', background: DEL.red, color: '#fff', fontSize: 10, fontWeight: 700, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 2, cursor: 'pointer', fontFamily: 'inherit' }}>
              <Icon.trash width={12} height={12} /> 保险箱
            </button>
          </div>
          {/* 滑出后的行 */}
          <div style={{
            position: 'absolute', left: 0, right: 128, top: 0, bottom: 0,
            background: '#fff', display: 'flex', alignItems: 'center', gap: 8, padding: '0 10px',
            fontSize: 12, boxShadow: '-1px 0 4px rgba(0,0,0,.08)',
            transform: 'translateX(0)',
          }}>
            <span style={{ width: 64, textAlign: 'right', fontFamily: '"SF Mono", monospace', fontSize: 10.5, color: DEL.text, fontWeight: 700 }}>14.7 GB</span>
            <KindGlyph kind="folder" color={DEL.blurple} size={13} />
            <span style={{ flex: 1, fontWeight: 500 }}>.git</span>
          </div>
        </div>

        <ItemRow name="产品发布会.mov" size={9.8} kind="video" />
        <ItemRow name="Pods" size={7.4} kind="folder" />
        <ItemRow name="backup-2025.zip" size={5.2} kind="archive" />
        <ItemRow name="设计稿合集.psd" size={3.6} kind="image" />
      </div>
      <Annotation>
        <b>双指左滑</b>(触控板)或<b>右键</b>露出操作 · 可发现性差但极快 · macOS 用户对此手势熟悉
      </Annotation>
    </div>
  );
}

// ── 方案 D: 键盘 + Toast 撤回 ──────────────────────────
function DeleteOptionD() {
  return (
    <div style={cardChrome}>
      {titleBar}
      <div style={{ padding: '8px 8px', flex: 1, background: '#fff', margin: '0 8px', borderRadius: 12, overflow: 'hidden', position: 'relative' }}>
        <div style={{ fontSize: 11, fontWeight: 700, color: DEL.textFaint, padding: '4px 12px 8px', letterSpacing: 0.5 }}>
          D · 选中 + 键盘 + Toast 撤回
        </div>
        <ItemRow name="node_modules" size={62.3} kind="folder" sel />
        <ItemRow name="DerivedData" size={28.1} kind="folder" hi />
        <ItemRow name=".git" size={14.7} kind="folder" />
        <ItemRow name="产品发布会.mov" size={9.8} kind="video" />
        <ItemRow name="Pods" size={7.4} kind="folder" />

        {/* 键盘提示 */}
        <div style={{
          position: 'absolute', top: 32, right: 12,
          display: 'flex', gap: 4, alignItems: 'center',
          fontSize: 10, color: DEL.textMuted, fontFamily: '"SF Mono", monospace',
        }}>
          <kbd style={{ padding: '2px 5px', background: '#F4F2EE', borderRadius: 3, fontSize: 10, border: `0.5px solid ${DEL.border}` }}>Space</kbd> 预览
          <kbd style={{ padding: '2px 5px', background: '#F4F2EE', borderRadius: 3, fontSize: 10, border: `0.5px solid ${DEL.border}`, marginLeft: 4 }}>⌫</kbd> 删除
        </div>

        {/* Toast */}
        <div style={{
          position: 'absolute', bottom: 12, left: 12, right: 12,
          background: '#222',  color: '#fff',
          padding: '10px 12px', borderRadius: 10,
          display: 'flex', alignItems: 'center', gap: 10,
          fontSize: 12, boxShadow: '0 8px 24px rgba(0,0,0,.25)',
        }}>
          <Icon.shield width={14} height={14} style={{ color: DEL.green }} />
          <span style={{ flex: 1 }}>已移到保险箱 · <b>node_modules</b> (62.3 GB)</span>
          <button style={{
            border: 'none', background: 'transparent', color: DEL.blurple,
            fontSize: 12, fontWeight: 700, cursor: 'pointer', padding: '2px 6px',
            fontFamily: 'inherit',
          }}>↶ 撤回</button>
          <span style={{ fontSize: 10, color: 'rgba(255,255,255,.4)', fontFamily: '"SF Mono", monospace' }}>5s</span>
        </div>
      </div>
      <Annotation>
        <b>选中后 ⌫ 直接删</b> · 底部 Toast 5 秒可撤回 · 即使误删, 保险箱 7 天兜底 · 双层防护
      </Annotation>
    </div>
  );
}

// ── 方案 E: 多选 + 批量栏 ──────────────────────────────
function DeleteOptionE() {
  return (
    <div style={cardChrome}>
      {titleBar}
      <div style={{ padding: '8px 8px', flex: 1, background: '#fff', margin: '0 8px', borderRadius: 12, overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
        <div style={{ fontSize: 11, fontWeight: 700, color: DEL.textFaint, padding: '4px 12px 8px', letterSpacing: 0.5 }}>
          E · 勾选多个 + 底部批量栏
        </div>
        <div style={{ flex: 1 }}>
          {[
            { name: 'node_modules', size: 62.3, kind: 'folder', checked: true },
            { name: 'DerivedData', size: 28.1, kind: 'folder', checked: true },
            { name: '.git', size: 14.7, kind: 'folder' },
            { name: '产品发布会.mov', size: 9.8, kind: 'video' },
            { name: 'Pods', size: 7.4, kind: 'folder', checked: true },
            { name: 'backup-2025.zip', size: 5.2, kind: 'archive' },
          ].map((it, i) => (
            <div key={i} style={{
              display: 'flex', alignItems: 'center', gap: 8,
              padding: '0 10px', height: 30, margin: '1px 4px',
              borderRadius: 6, fontSize: 12,
              background: it.checked ? DEL.blurpleSoft : 'transparent',
            }}>
              <div style={{
                width: 14, height: 14, borderRadius: 4, flexShrink: 0,
                background: it.checked ? DEL.blurple : '#fff',
                border: it.checked ? 'none' : `1.5px solid ${DEL.textFaint}`,
                display: 'flex', alignItems: 'center', justifyContent: 'center',
              }}>
                {it.checked && <svg width="9" height="9" viewBox="0 0 9 9" fill="none" stroke="#fff" strokeWidth="2" strokeLinecap="round"><path d="M1.5 4.5l2 2 4-4"/></svg>}
              </div>
              <span style={{ width: 56, textAlign: 'right', fontFamily: '"SF Mono", monospace', fontSize: 10.5, fontWeight: 700 }}>{fmtSize(it.size)}</span>
              <KindGlyph kind={it.kind} color={DEL.blurple} size={13} />
              <span style={{ flex: 1, fontWeight: 500 }}>{it.name}</span>
            </div>
          ))}
        </div>

        {/* 浮动批量栏 */}
        <div style={{
          background: DEL.blurple, color: '#fff',
          padding: '10px 14px', borderRadius: 10, margin: '8px 4px 4px',
          display: 'flex', alignItems: 'center', gap: 10,
          fontSize: 12, boxShadow: `0 6px 18px ${DEL.blurple}55`,
        }}>
          <span style={{
            background: 'rgba(255,255,255,.2)', borderRadius: 8,
            padding: '2px 8px', fontWeight: 700,
          }}>3 项</span>
          <span style={{ flex: 1, fontWeight: 600 }}>共 97.8 GB</span>
          <button style={{
            border: '1px solid rgba(255,255,255,.3)', background: 'transparent',
            color: '#fff', fontSize: 11, padding: '4px 10px', borderRadius: 6,
            cursor: 'pointer', fontFamily: 'inherit', fontWeight: 600,
          }}>取消</button>
          <button style={{
            border: 'none', background: '#fff', color: DEL.blurple,
            fontSize: 11.5, padding: '4px 12px', borderRadius: 6,
            cursor: 'pointer', fontFamily: 'inherit', fontWeight: 700,
          }}>移到保险箱 →</button>
        </div>
      </div>
      <Annotation>
        <b>⌘ + 点击</b>勾选多个 · 选中后底部出现批量栏 · 大按钮 + 数量统计 · 适合 PRD 里的 US-02 批量清理
      </Annotation>
    </div>
  );
}

window.DeleteOptions = { A: DeleteOptionA, B: DeleteOptionB, C: DeleteOptionC, D: DeleteOptionD, E: DeleteOptionE };
