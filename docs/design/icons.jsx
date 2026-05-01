// Shared icon glyphs (SVG, monochrome — colored via currentColor or wrapper)
const Icon = {
  folder: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="currentColor" {...props}>
      <path d="M3 6a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6z"/>
    </svg>
  ),
  video: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="currentColor" {...props}>
      <rect x="3" y="6" width="14" height="12" rx="2"/>
      <path d="M17 10l5-3v10l-5-3z"/>
    </svg>
  ),
  archive: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="currentColor" {...props}>
      <rect x="3" y="4" width="18" height="4" rx="1"/>
      <path d="M5 9h14v10a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V9zm5 4h4v2h-4z"/>
    </svg>
  ),
  image: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="currentColor" {...props}>
      <rect x="3" y="4" width="18" height="16" rx="2"/>
      <circle cx="9" cy="10" r="2" fill="#fff"/>
      <path d="M5 18l4-5 3 3 3-4 5 6H5z" fill="#fff"/>
    </svg>
  ),
  doc: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="currentColor" {...props}>
      <path d="M6 2h8l5 5v13a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z"/>
      <path d="M14 2v5h5" fill="#fff" opacity=".4"/>
    </svg>
  ),
  audio: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="currentColor" {...props}>
      <path d="M9 18V8l10-3v10"/>
      <circle cx="6" cy="18" r="3"/>
      <circle cx="16" cy="15" r="3"/>
    </svg>
  ),
  chevronDown: (props = {}) => (
    <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" {...props}>
      <path d="M3 4.5l3 3 3-3"/>
    </svg>
  ),
  chevronRight: (props = {}) => (
    <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" {...props}>
      <path d="M4.5 3l3 3-3 3"/>
    </svg>
  ),
  trash: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" {...props}>
      <path d="M2.5 4.5h11M6 4.5V3a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v1.5M4 4.5v8.5a1.5 1.5 0 0 0 1.5 1.5h5a1.5 1.5 0 0 0 1.5-1.5V4.5"/>
    </svg>
  ),
  search: (props = {}) => (
    <svg viewBox="0 0 14 14" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" {...props}>
      <circle cx="6" cy="6" r="4.5"/>
      <path d="M9.5 9.5L13 13"/>
    </svg>
  ),
  home: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="currentColor" {...props}>
      <path d="M8 1l7 6v8a1 1 0 0 1-1 1h-3v-5H9v5H6v-5H5v5H2a1 1 0 0 1-1-1V7l7-6z"/>
    </svg>
  ),
  download: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" {...props}>
      <path d="M8 2v9m0 0l-3-3m3 3l3-3M2 13h12"/>
    </svg>
  ),
  desktop: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.5" {...props}>
      <rect x="2" y="3" width="12" height="8" rx="1"/>
      <path d="M6 14h4M8 11v3" strokeLinecap="round"/>
    </svg>
  ),
  document: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.5" {...props}>
      <path d="M3 2h7l3 3v9a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1V3a1 1 0 0 1 1-1z"/>
    </svg>
  ),
  app: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="currentColor" {...props}>
      <rect x="2" y="2" width="5" height="5" rx="1"/>
      <rect x="9" y="2" width="5" height="5" rx="1"/>
      <rect x="2" y="9" width="5" height="5" rx="1"/>
      <rect x="9" y="9" width="5" height="5" rx="1"/>
    </svg>
  ),
  movie: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.5" {...props}>
      <rect x="2" y="3" width="12" height="10" rx="1"/>
      <path d="M2 6h12M5 3v10M11 3v10" strokeLinecap="round"/>
    </svg>
  ),
  shield: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="currentColor" {...props}>
      <path d="M8 1l6 2v5c0 4-2.5 6.5-6 7-3.5-.5-6-3-6-7V3l6-2z"/>
    </svg>
  ),
  vault: (props = {}) => (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" {...props}>
      <rect x="3" y="4" width="18" height="16" rx="2"/>
      <circle cx="12" cy="12" r="4.5"/>
      <path d="M12 8.5v.5M12 15v.5M8 12h.5M15.5 12h.5M9.5 9.5l.4.4M14.1 14.1l.4.4M9.5 14.5l.4-.4M14.1 9.9l.4-.4"/>
    </svg>
  ),
  sortDesc: (props = {}) => (
    <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" {...props}>
      <path d="M3 3h7M3 6h5M3 9h3"/>
    </svg>
  ),
  filter: (props = {}) => (
    <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" {...props}>
      <path d="M2 3h8L7 7v3l-2 1V7L2 3z"/>
    </svg>
  ),
  grid: (props = {}) => (
    <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.4" {...props}>
      <rect x="2" y="2" width="3.5" height="3.5"/>
      <rect x="6.5" y="2" width="3.5" height="3.5"/>
      <rect x="2" y="6.5" width="3.5" height="3.5"/>
      <rect x="6.5" y="6.5" width="3.5" height="3.5"/>
    </svg>
  ),
  list: (props = {}) => (
    <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" {...props}>
      <path d="M2 3h8M2 6h8M2 9h8"/>
    </svg>
  ),
  spark: (props = {}) => (
    <svg viewBox="0 0 16 16" fill="currentColor" {...props}>
      <path d="M8 1l1.5 4.5L14 8l-4.5 1.5L8 14l-1.5-4.5L2 8l4.5-1.5L8 1z"/>
    </svg>
  ),
};

// Glyph for the file kind (used in file rows)
const KindGlyph = ({ kind, color, size = 18 }) => {
  const Cmp = Icon[kind] || Icon.doc;
  return <Cmp width={size} height={size} style={{ color, flexShrink: 0 }} />;
};

window.Icon = Icon;
window.KindGlyph = KindGlyph;
