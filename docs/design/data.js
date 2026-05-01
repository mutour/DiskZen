// Shared mock data for all DiskZen artboards.
// Realistic file sizes for a developer's home folder, designed so the bar
// chart distribution feels true (one obvious offender, a few mid items, a
// long tail of small).

window.DZ_DATA = {
  breadcrumb: ['Macintosh HD', '用户', 'king', '开发'],
  totalSize: 187.4, // GB shown in scan
  totalUnit: 'GB',
  scanned: 12453,
  items: [
    // [icon, name, sizeGB, mtime, kind, badge]
    { kind: 'folder', name: 'node_modules', size: 62.3, mtime: '2 小时前', tag: '缓存', children: 18432 },
    { kind: 'folder', name: 'DerivedData', size: 28.1, mtime: '昨天', tag: 'Xcode', children: 4221 },
    { kind: 'folder', name: '.git', size: 14.7, mtime: '3 天前', tag: '版本控制', children: 9821 },
    { kind: 'video', name: '产品发布会.mov', size: 9.8, mtime: '上周', tag: '视频' },
    { kind: 'folder', name: 'Pods', size: 7.4, mtime: '4 天前', tag: 'iOS' },
    { kind: 'archive', name: 'backup-2025-12.zip', size: 5.2, mtime: '1 个月前', tag: '压缩包' },
    { kind: 'image', name: '设计稿合集.psd', size: 3.6, mtime: '上周', tag: '图像' },
    { kind: 'folder', name: 'Library', size: 2.8, mtime: '今天', tag: '系统' },
    { kind: 'doc', name: '需求文档归档.pdf', size: 1.4, mtime: '2 周前', tag: '文档' },
    { kind: 'folder', name: 'Projects-old', size: 0.9, mtime: '半年前', tag: '归档' },
    { kind: 'audio', name: 'podcast-raw.wav', size: 0.6, mtime: '3 周前', tag: '音频' },
    { kind: 'doc', name: 'README.md', size: 0.0008, mtime: '今天', tag: '文档' },
  ],
  trash: [
    { name: 'old-rendering.mov', size: 4.2, daysLeft: 6 },
    { name: 'screenshots-2024', size: 1.8, daysLeft: 3 },
    { name: 'Downloads-archive', size: 0.9, daysLeft: 1 },
  ],
  trashCount: 12,
  trashSize: 8.4,
  recents: ['~/开发', '~/Downloads', '~/Movies', '~/Desktop'],
};

// Format helper
window.fmtSize = (gb) => {
  if (gb >= 1) return gb.toFixed(1) + ' GB';
  if (gb >= 0.001) return (gb * 1024).toFixed(0) + ' MB';
  return (gb * 1024 * 1024).toFixed(0) + ' KB';
};

// Color for a kind (Discord-style multi-hue)
window.kindColor = (kind, theme = 'candy') => {
  const palettes = {
    candy: {
      folder: '#FF6B9D', video: '#9B6BFF', archive: '#FFB84D',
      image: '#5BCFFA', doc: '#67E8B0', audio: '#FF9D5C',
    },
    classic: {
      folder: '#007AFF', video: '#FF2D55', archive: '#FF9500',
      image: '#5AC8FA', doc: '#34C759', audio: '#AF52DE',
    },
    zen: {
      folder: '#5C7A6E', video: '#8B7355', archive: '#A89B6E',
      image: '#7B8C7B', doc: '#6B8E7F', audio: '#9C8B6E',
    },
    neon: {
      folder: '#FF4D8F', video: '#A78BFA', archive: '#FBBF24',
      image: '#22D3EE', doc: '#34D399', audio: '#FB923C',
    },
  };
  return (palettes[theme] || palettes.candy)[kind] || '#888';
};
