/* ============ TaniSmart — IoT Farm Dashboard (mockup) ============
   Semua data disimulasikan di sisi browser. Tidak ada koneksi ke sensor asli.
   Untuk menghubungkan ke perangkat sungguhan, ganti fungsi `tick()` dengan
   pembacaan dari MQTT / WebSocket / REST API.
=================================================================== */
'use strict';

/* ---------- Ikon (inline SVG, stroke) ---------- */
const ICONS = {
  leaf:'<path d="M5 19c0-8 5-13 14-14 0 9-5 14-13 14"/><path d="M5 19c2-4 5-7 9-9"/>',
  grid:'<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  map:'<path d="M9 4 3 6v14l6-2 6 2 6-2V4l-6 2z"/><path d="M9 4v14M15 6v14"/>',
  chip:'<rect x="6" y="6" width="12" height="12" rx="2"/><path d="M9 2v4M15 2v4M9 18v4M15 18v4M2 9h4M2 15h4M18 9h4M18 15h4"/>',
  drop:'<path d="M12 3s6 6.2 6 10.5A6 6 0 0 1 6 13.5C6 9.200 12 3 12 3z"/>',
  chart:'<path d="M4 20V4M4 20h16"/><path d="m8 15 3-4 3 2 5-6"/>',
  bell:'<path d="M6 16V11a6 6 0 0 1 12 0v5l1.500 2h-15z"/><path d="M10 21h4"/>',
  gear:'<circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M4.200 4.200l2.100 2.100M17.700 17.700l2.100 2.100M2 12h3M19 12h3M4.200 19.800l2.100-2.100M17.700 6.300l2.100-2.100"/>',
  menu:'<path d="M4 7h16M4 12h16M4 17h16"/>',
  moon:'<path d="M20 14.500A8 8 0 0 1 9.500 4 8 8 0 1 0 20 14.500z"/>',
  sun:'<circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M2 12h2M20 12h2M4.900 4.900l1.400 1.400M17.700 17.700l1.400 1.400M4.900 19.100l1.400-1.400M17.700 6.300l1.400-1.400"/>',
  pin:'<path d="M12 21s7-6.100 7-11a7 7 0 0 0-14 0c0 4.900 7 11 7 11z"/><circle cx="12" cy="10" r="2.500"/>',
  info:'<circle cx="12" cy="12" r="9"/><path d="M12 11v5M12 8h.01"/>',
  thermo:'<path d="M14 14.800V5a2 2 0 0 0-4 0v9.800a4 4 0 1 0 4 0z"/>',
  humid:'<path d="M12 3s5 5 5 9a5 5 0 0 1-10 0c0-4 5-9 5-9z"/><path d="M9.500 13a2.500 2.500 0 0 0 2.500 2.500"/>',
  flask:'<path d="M9 3h6M10 3v6l-5.500 9.500A1.500 1.500 0 0 0 5.800 21h12.400a1.500 1.500 0 0 0 1.300-2.500L14 9V3"/><path d="M7.500 15h9"/>',
  cloudsun:'<circle cx="8" cy="8" r="3"/><path d="M8 1.500V3M2.500 8H1M3.800 3.800 4.900 4.900M12.200 3.800 11.100 4.900"/><path d="M8 20h9a4 4 0 0 0 .6-7.950A5.500 5.500 0 0 0 7 13.500 3.250 3.250 0 0 0 8 20z"/>',
  wind:'<path d="M3 8h10a3 3 0 1 0-3-3M3 12h15a3 3 0 1 1-3 3M3 16h7"/>',
  pump:'<circle cx="12" cy="12" r="8"/><path d="M12 8v4l3 2"/>',
  fan:'<circle cx="12" cy="12" r="1.500"/><path d="M12 10.500C12 6 9 4 7 5.500s-1 5 5 5M13.500 12c4.500 0 6.500 3 5 5s-5 1-5-5M12 13.500c0 4.500 3 6.500 5 5s1-5-5-5M10.500 12c-4.500 0-6.500-3-5-5s5-1 5 5z"/>',
  bulb:'<path d="M9 18h6M10 21h4M12 3a6 6 0 0 0-3.500 10.900c.600.500 1 1.200 1 2.100h5c0-.9.400-1.600 1-2.100A6 6 0 0 0 12 3z"/>',
  valve:'<path d="M3 12h5M16 12h5"/><path d="M8 7l8 10V7L8 17z"/><path d="M12 5V3"/>',
  alert:'<path d="M12 3 2 20h20z"/><path d="M12 10v4M12 17h.01"/>',
  check:'<circle cx="12" cy="12" r="9"/><path d="m8 12 3 3 5-6"/>',
  battery:'<rect x="2" y="7" width="17" height="10" rx="2"/><path d="M22 11v2"/>'
};
const icon = (n) => `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${ICONS[n] || ''}</svg>`;
const paintIcons = (root = document) => root.querySelectorAll('[data-icon]').forEach(el => { if (!el.firstChild || el.firstChild.nodeType === 3) el.innerHTML = icon(el.dataset.icon); });

/* ---------- Util ---------- */
const $ = (s, r = document) => r.querySelector(s);
const clamp = (v, a, b) => Math.min(b, Math.max(a, v));
const pad = (n) => String(n).padStart(2, '0');
const fmt = (n, d = 0) => n.toLocaleString('id-ID', { minimumFractionDigits: d, maximumFractionDigits: d });
function rng(seed) { let s = seed >>> 0; return () => ((s = (s * 1664525 + 1013904223) >>> 0) / 4294967296); }

/* ---------- State ---------- */
const state = {
  moisture: 54.2, temp: 28.6, hum: 72, lux: 41800, ph: 6.4,
  tank: 68, thr: 40, auto: true, metric: 'moisture', range: 24, selZone: null,
  sync: 0
};
const metrics = {
  moisture: { label: 'Kelembapan tanah', unit: '%',  dec: 1, min: 20, max: 80,  sub: 'Kelembapan tanah rata-rata seluruh node' },
  temp:     { label: 'Suhu udara',       unit: '°C', dec: 1, min: 18, max: 38,  sub: 'Suhu udara rata-rata greenhouse & lahan terbuka' },
  hum:      { label: 'Kelembapan udara', unit: '%',  dec: 0, min: 40, max: 100, sub: 'Kelembapan relatif udara' }
};

/* Riwayat sintetis (168 jam = 7 hari) */
const HISTORY = (() => {
  const r = rng(42), out = { moisture: [], temp: [], hum: [] }, now = Date.now();
  for (let i = 167; i >= 0; i--) {
    const t = new Date(now - i * 3600e3), h = t.getHours() + t.getMinutes() / 60;
    const day = Math.sin((h - 9) / 24 * Math.PI * 2);
    // kelembapan tanah turun perlahan lalu naik saat irigasi (pola gigi gergaji)
    const saw = 56 - ((167 - i) % 30) * 0.55;
    out.moisture.push({ t, v: clamp(saw + r() * 2.5 - 1.2, 28, 72) });
    out.temp.push({ t, v: 26.5 + day * 5 + r() * 0.8 });
    out.hum.push({ t, v: clamp(74 - day * 14 + r() * 3, 45, 98) });
  }
  return out;
})();
const live = { moisture: [], temp: [], hum: [], lux: [], ph: [] };
for (let i = 0; i < 24; i++) {
  live.moisture.push(state.moisture + Math.sin(i / 3) * 1.5);
  live.temp.push(state.temp + Math.sin(i / 4) * 0.6);
  live.hum.push(state.hum + Math.cos(i / 3) * 2);
  live.lux.push(state.lux + Math.sin(i / 2) * 2500);
  live.ph.push(state.ph + Math.sin(i / 5) * 0.05);
}

/* Perangkat aktuator */
const devices = [
  { id: 'pump',  name: 'Pompa Irigasi Utama', ico: 'pump',  cls: '',     on: false, rate: 42 },
  { id: 'valve', name: 'Katup Zona B',        ico: 'valve', cls: '',     on: false },
  { id: 'fan',   name: 'Kipas Greenhouse 2',  ico: 'fan',   cls: 'fan',  on: true  },
  { id: 'lamp',  name: 'Lampu Grow Light',    ico: 'bulb',  cls: 'lamp', on: false }
];

/* Node sensor */
const nodes = [
  { id: 'NODE-A01', zone: 'A1–A3', type: 'Tanah + pH',     bat: 87, rssi: 4, seen: 3,   st: 'online' },
  { id: 'NODE-A02', zone: 'B1–B3', type: 'Tanah',          bat: 64, rssi: 3, seen: 8,   st: 'online' },
  { id: 'NODE-B01', zone: 'C1–C3', type: 'Tanah',          bat: 41, rssi: 4, seen: 5,   st: 'online' },
  { id: 'NODE-G01', zone: 'GH-2',  type: 'Suhu + RH',      bat: 92, rssi: 4, seen: 2,   st: 'online' },
  { id: 'NODE-G02', zone: 'GH-2',  type: 'Cahaya (Lux)',   bat: 18, rssi: 2, seen: 14,  st: 'low'    },
  { id: 'NODE-W01', zone: 'Tangki',type: 'Level air',      bat: 73, rssi: 3, seen: 6,   st: 'online' }
];

/* Peta zona 4 baris × 6 kolom */
const ZR = 4, ZC = 6, zoneRows = 'ABCD';
const zones = [];
(() => { const r = rng(7); for (let i = 0; i < ZR * ZC; i++) zones.push({ id: zoneRows[Math.floor(i / ZC)] + (i % ZC + 1), v: 34 + r() * 36, irr: false }); })();

/* ---------- KPI ---------- */
const KPI = [
  { key: 'moisture', label: 'Kelembapan Tanah', ico: 'drop',   tone: 'blue',  unit: '%',   dec: 1, ok: [40, 70] },
  { key: 'temp',     label: 'Suhu Udara',       ico: 'thermo', tone: 'warm',  unit: '°C',  dec: 1, ok: [20, 32] },
  { key: 'hum',      label: 'Kelembapan Udara', ico: 'humid',  tone: 'blue',  unit: '%',   dec: 0, ok: [55, 85] },
  { key: 'lux',      label: 'Intensitas Cahaya',ico: 'sun',    tone: 'warm',  unit: 'lx',  dec: 0, ok: [10000, 70000] },
  { key: 'ph',       label: 'pH Tanah',         ico: 'flask',  tone: 'green', unit: '',    dec: 1, ok: [6, 7] }
];
function buildKPIs() {
  $('#kpis').innerHTML = KPI.map(k => `
    <article class="kpi tone-${k.tone}" id="kpi-${k.key}">
      <div class="kpi-top"><span class="kpi-ico" data-icon="${k.ico}"></span>${k.label}</div>
      <div class="kpi-val"><span class="v">–</span><small>${k.unit}</small></div>
      <div class="kpi-meta"><span class="delta">–</span><span class="stat"></span></div>
      <svg class="spark" viewBox="0 0 120 34" preserveAspectRatio="none"><path class="area"/><path class="ln"/></svg>
    </article>`).join('');
  paintIcons($('#kpis'));
}
function sparkPath(arr, w = 120, h = 34) {
  const mn = Math.min(...arr), mx = Math.max(...arr), span = (mx - mn) || 1;
  const pts = arr.map((v, i) => [i / (arr.length - 1) * w, h - 4 - (v - mn) / span * (h - 8)]);
  const d = pts.map((p, i) => (i ? 'L' : 'M') + p[0].toFixed(1) + ' ' + p[1].toFixed(1)).join(' ');
  return { line: d, area: d + ` L${w} ${h} L0 ${h}Z` };
}
function renderKPIs() {
  KPI.forEach(k => {
    const el = $('#kpi-' + k.key), arr = live[k.key], v = state[k.key];
    $('.v', el).textContent = fmt(v, k.dec);
    const diff = v - arr[0];
    const d = $('.delta', el);
    d.textContent = (diff >= 0 ? '▲ ' : '▼ ') + fmt(Math.abs(diff), k.dec) + ' (48 dtk)';
    d.className = 'delta ' + (diff >= 0 ? 'up' : 'down');
    const good = v >= k.ok[0] && v <= k.ok[1];
    $('.stat', el).innerHTML = `<span class="pill ${good ? 'ok' : 'warn'}"><i></i>${good ? 'Optimal' : (v < k.ok[0] ? 'Rendah' : 'Tinggi')}</span>`;
    const sp = sparkPath(arr);
    $('.ln', el).setAttribute('d', sp.line);
    $('.area', el).setAttribute('d', sp.area);
  });
}

/* ---------- Grafik tren (SVG) ---------- */
const chartEl = $('#chart'), tip = $('#tip');
function renderChart() {
  const m = metrics[state.metric];
  const data = HISTORY[state.metric].slice(-state.range);
  // sambungkan titik terakhir dengan nilai live
  const pts = data.map(d => ({ t: d.t, v: d.v }));
  pts[pts.length - 1] = { t: new Date(), v: state[state.metric] };

  const W = chartEl.clientWidth, H = chartEl.clientHeight;
  const M = { l: 38, r: 10, t: 10, b: 24 }, iw = W - M.l - M.r, ih = H - M.t - M.b;
  const mn = m.min, mx = m.max;
  const x = i => M.l + i / (pts.length - 1) * iw;
  const y = v => M.t + (1 - (clamp(v, mn, mx) - mn) / (mx - mn)) * ih;

  let g = '';
  for (let i = 0; i <= 4; i++) {
    const val = mn + (mx - mn) * i / 4, yy = y(val);
    g += `<g class="grid"><line x1="${M.l}" x2="${W - M.r}" y1="${yy}" y2="${yy}"/></g><text x="${M.l - 8}" y="${yy + 4}" text-anchor="end">${Math.round(val)}</text>`;
  }
  const ticks = state.range === 24 ? 6 : 7;
  for (let i = 0; i < ticks; i++) {
    const idx = Math.round(i / (ticks - 1) * (pts.length - 1)), t = pts[idx].t;
    const lbl = state.range === 24 ? `${pad(t.getHours())}:00` : t.toLocaleDateString('id-ID', { weekday: 'short' });
    g += `<text x="${x(idx)}" y="${H - 6}" text-anchor="${i === 0 ? 'start' : i === ticks - 1 ? 'end' : 'middle'}">${lbl}</text>`;
  }
  // pita optimal & ambang
  const bands = { moisture: [40, 70], temp: [20, 32], hum: [55, 85] }[state.metric];
  g += `<rect class="band" x="${M.l}" width="${iw}" y="${y(bands[1])}" height="${y(bands[0]) - y(bands[1])}" rx="4"/>`;
  if (state.metric === 'moisture') g += `<line class="thr" x1="${M.l}" x2="${W - M.r}" y1="${y(state.thr)}" y2="${y(state.thr)}"/><text class="thr-t" x="${W - M.r}" y="${y(state.thr) - 5}" text-anchor="end">Ambang ${state.thr}%</text>`;

  const d = pts.map((p, i) => (i ? 'L' : 'M') + x(i).toFixed(1) + ' ' + y(p.v).toFixed(1)).join(' ');
  g += `<path class="line" d="${d}"/>`;
  g += `<line class="cursor" id="cur" y1="${M.t}" y2="${M.t + ih}"/><circle class="dot" id="dot" r="5"/>`;
  g += `<rect id="hit" x="${M.l}" y="${M.t}" width="${iw}" height="${ih}" fill="transparent"/>`;
  chartEl.querySelector('svg')?.remove();
  chartEl.insertAdjacentHTML('afterbegin', `<svg viewBox="0 0 ${W} ${H}" role="img" aria-label="Grafik ${m.label}">${g}</svg>`);

  const hit = $('#hit'), cur = $('#cur'), dot = $('#dot');
  const show = (e) => {
    const rect = chartEl.getBoundingClientRect();
    const px = (e.touches ? e.touches[0].clientX : e.clientX) - rect.left;
    const i = clamp(Math.round((px - M.l) / iw * (pts.length - 1)), 0, pts.length - 1), p = pts[i];
    cur.setAttribute('x1', x(i)); cur.setAttribute('x2', x(i)); cur.style.opacity = 1;
    dot.setAttribute('cx', x(i)); dot.setAttribute('cy', y(p.v)); dot.style.opacity = 1;
    tip.style.left = x(i) + 'px'; tip.style.top = y(p.v) + 'px'; tip.style.opacity = 1;
    const when = state.range === 24 ? `${pad(p.t.getHours())}:00` : p.t.toLocaleDateString('id-ID', { weekday: 'short', day: 'numeric', month: 'short' }) + ` ${pad(p.t.getHours())}:00`;
    tip.innerHTML = `<b>${fmt(p.v, m.dec)} ${m.unit}</b>${when}`;
  };
  const hide = () => { cur.style.opacity = dot.style.opacity = tip.style.opacity = 0; };
  hit.addEventListener('mousemove', show); hit.addEventListener('touchmove', show, { passive: true });
  hit.addEventListener('mouseleave', hide); hit.addEventListener('touchend', hide);

  const vals = pts.map(p => p.v), avg = vals.reduce((a, b) => a + b, 0) / vals.length;
  $('#chartSub').textContent = m.sub;
  $('#chartFoot').innerHTML = `<span>Rata-rata<b>${fmt(avg, m.dec)} ${m.unit}</b></span><span>Minimum<b>${fmt(Math.min(...vals), m.dec)} ${m.unit}</b></span><span>Maksimum<b>${fmt(Math.max(...vals), m.dec)} ${m.unit}</b></span><span>Sekarang<b>${fmt(state[state.metric], m.dec)} ${m.unit}</b></span>`;
}

/* ---------- Tangki ---------- */
function renderTank() {
  const t = state.tank;
  $('#water').style.height = t + '%';
  $('#tankPct').textContent = Math.round(t) + '%';
  $('#tankL').textContent = fmt(t / 100 * 5000) + ' L';
  const pump = devices[0], flow = pump.on ? pump.rate : 0;
  $('#flow').textContent = flow + ' L/mnt';
  $('#tankEta').textContent = flow ? Math.round(t / 100 * 5000 / flow) + ' mnt (pompa aktif)' : '—';
  const p = $('#tankPill');
  p.className = 'pill ' + (t < 20 ? 'bad' : t < 35 ? 'warn' : 'ok');
  p.innerHTML = '<i></i>' + (t < 20 ? 'Kritis' : t < 35 ? 'Rendah' : 'Normal');
}

/* ---------- Peta zona ---------- */
function zoneColor(v) {
  // kering(amber) → optimal(hijau) → basah(biru)
  const stops = [[30, [217, 130, 43]], [42, [233, 215, 122]], [55, [111, 191, 134]], [70, [43, 127, 196]]];
  if (v <= stops[0][0]) return `rgb(${stops[0][1]})`;
  for (let i = 1; i < stops.length; i++) if (v <= stops[i][0]) {
    const [a, ca] = stops[i - 1], [b, cb] = stops[i], f = (v - a) / (b - a);
    return `rgb(${ca.map((c, k) => Math.round(c + (cb[k] - c) * f)).join(',')})`;
  }
  return `rgb(${stops[3][1]})`;
}
function buildZones() {
  $('#zones').innerHTML = zones.map((z, i) => `<button class="zone" data-i="${i}" aria-label="Zona ${z.id}"><span>${z.id}</span><small></small></button>`).join('');
  $('#zones').addEventListener('click', e => { const b = e.target.closest('.zone'); if (b) { state.selZone = +b.dataset.i; renderZones(); } });
}
function renderZones() {
  document.querySelectorAll('.zone').forEach((el, i) => {
    const z = zones[i];
    el.style.background = zoneColor(z.v);
    $('small', el).textContent = Math.round(z.v) + '%';
    el.classList.toggle('sel', state.selZone === i);
    el.classList.toggle('irr', z.irr);
  });
  const d = $('#zoneDetail');
  if (state.selZone === null) { d.innerHTML = 'Pilih zona pada peta.'; return; }
  const z = zones[state.selZone];
  const st = z.v < state.thr ? 'Kering — perlu irigasi' : z.v > 65 ? 'Basah — tunda irigasi' : 'Optimal';
  d.innerHTML = `<b>Zona ${z.id}</b> · Kelembapan <b>${fmt(z.v, 1)}%</b> · ${st}${z.irr ? ' · <b style="color:var(--water)">sedang disiram</b>' : ''}`;
}

/* ---------- Perangkat ---------- */
function buildDevices() {
  $('#devices').innerHTML = devices.map(d => `
    <li class="device ${d.cls}" id="dev-${d.id}">
      <span class="d-ico" data-icon="${d.ico}"></span>
      <div class="d-txt"><b>${d.name}</b><small></small></div>
      <label class="switch"><input type="checkbox" data-id="${d.id}" aria-label="${d.name}"><i></i></label>
    </li>`).join('');
  paintIcons($('#devices'));
  $('#devices').addEventListener('change', e => {
    const dv = devices.find(x => x.id === e.target.dataset.id);
    dv.on = e.target.checked;
    log(dv.on ? 'info' : 'ok', `${dv.name} ${dv.on ? 'dinyalakan' : 'dimatikan'}`, 'Manual · Pak Darmawan');
    renderDevices(); renderTank();
  });
}
function renderDevices() {
  devices.forEach(d => {
    const li = $('#dev-' + d.id);
    li.classList.toggle('on', d.on);
    $('input', li).checked = d.on;
    $('small', li).textContent = d.on ? (d.id === 'pump' ? `Aktif · ${d.rate} L/mnt` : 'Aktif') : 'Mati';
  });
}

/* ---------- Log ---------- */
const logs = [];
function log(type, title, sub) {
  const t = new Date(), ts = `${pad(t.getHours())}:${pad(t.getMinutes())}`;
  logs.unshift({ type, title, sub, ts });
  if (logs.length > 30) logs.pop();
  renderLog();
}
function renderLog() {
  const ico = { info: 'info', warn: 'alert', bad: 'alert', ok: 'check' };
  $('#alerts').innerHTML = logs.length ? logs.map(l => `
    <li><span class="a-dot ${l.type}" data-icon="${ico[l.type]}"></span>
      <div><b>${l.title}</b><small>${l.ts} · ${l.sub}</small></div></li>`).join('') : '<li class="empty">Tidak ada aktivitas.</li>';
  paintIcons($('#alerts'));
  const n = logs.filter(l => l.type === 'warn' || l.type === 'bad').length;
  $('#navBadge').textContent = n; $('#navBadge').style.display = n ? '' : 'none';
}

/* ---------- Tabel node ---------- */
function renderNodes() {
  $('#nodeRows').innerHTML = nodes.map(n => {
    const bc = n.bat < 25 ? 'var(--bad)' : n.bat < 50 ? 'var(--warm)' : 'var(--brand)';
    const sig = [1, 2, 3, 4].map((s, i) => `<i class="${i < n.rssi ? 'f' : ''}" style="height:${4 + i * 3}px"></i>`).join('');
    const st = n.st === 'online' ? '<span class="pill ok"><i></i>Online</span>' : '<span class="pill warn"><i></i>Baterai rendah</span>';
    return `<tr><td class="mono">${n.id}</td><td>${n.zone}</td><td>${n.type}</td>
      <td><div class="bat"><span class="bat-bar"><i style="width:${n.bat}%;background:${bc}"></i></span>${Math.round(n.bat)}%</div></td>
      <td><span class="sig ${n.rssi < 3 ? 'weak' : ''}" title="${n.rssi}/4">${sig}</span></td>
      <td>${n.seen} dtk lalu</td><td>${st}</td></tr>`;
  }).join('');
}

/* ---------- Simulasi live ---------- */
const R = rng(Date.now() & 0xffff);
const wander = (v, step, lo, hi) => clamp(v + (R() - 0.5) * step, lo, hi);
function tick() {
  const pump = devices[0], valve = devices[1];
  const watering = pump.on;
  // sensor
  state.moisture = clamp(state.moisture + (watering ? 0.55 : -0.12) + (R() - 0.5) * 0.25, 18, 85);
  state.temp = wander(state.temp, 0.3, 22, 36);
  state.hum = wander(state.hum, 1.2, 50, 95) - (devices[2].on ? 0.05 : 0);
  state.lux = wander(state.lux, 1800, 22000, 68000) + (devices[3].on ? 200 : 0);
  state.ph = wander(state.ph, 0.04, 5.8, 7.2);
  Object.keys(live).forEach(k => { live[k].push(state[k]); live[k].shift(); });

  // tangki
  state.tank = clamp(state.tank - (watering ? 0.22 : 0.005) + (state.tank < 30 && R() < 0.02 ? 6 : 0), 3, 100);

  // zona: semua turun pelan; zona B naik jika katup/ pompa aktif
  zones.forEach((z, i) => {
    z.irr = watering && (valve.on ? z.id[0] === 'B' : i % ZC < 2);
    z.v = clamp(z.v + (z.irr ? 0.9 : -0.08) + (R() - 0.5) * 0.25, 20, 78);
  });

  // otomatis
  if (state.auto) {
    if (!pump.on && state.moisture < state.thr) {
      pump.on = true; valve.on = true;
      log('warn', 'Kelembapan tanah di bawah ambang', `${fmt(state.moisture, 1)}% < ${state.thr}% · pompa dinyalakan otomatis`);
    } else if (pump.on && state.moisture > state.thr + 12) {
      pump.on = false; valve.on = false;
      log('ok', 'Irigasi otomatis selesai', `Kelembapan tanah ${fmt(state.moisture, 1)}%`);
    }
  }
  if (state.tank < 20 && !tick.lowWarned) { tick.lowWarned = true; log('bad', 'Level tangki air kritis', `Sisa ${Math.round(state.tank)}% — isi ulang segera`); }
  if (state.tank > 35) tick.lowWarned = false;

  // node
  nodes.forEach(n => { n.seen = R() < 0.3 ? 1 + Math.floor(R() * 3) : n.seen + 2; if (n.seen > 18) n.seen = 1 + Math.floor(R() * 4); if (R() < 0.01 && n.st === 'online') n.rssi = clamp(n.rssi + (R() < .5 ? -1 : 1), 2, 4); n.bat = clamp(n.bat - 0.002, 0, 100); });
  state.sync = 0;

  renderKPIs(); renderTank(); renderZones(); renderDevices(); renderNodes();
}

/* kejadian acak agar log terasa hidup */
const randomEvents = [
  ['info', 'Data sensor tersinkron', 'Gateway LoRa · 6/6 node'],
  ['info', 'Pembaruan firmware tersedia', 'NODE-G01 · v2.4.1'],
  ['warn', 'Suhu greenhouse tinggi', 'Pertimbangkan menyalakan kipas'],
  ['ok',   'Pemeliharaan terjadwal selesai', 'Kalibrasi sensor pH']
];
function randomEvent() { const e = randomEvents[Math.floor(R() * randomEvents.length)]; log(e[0], e[1], e[2]); }

/* ---------- Jam ---------- */
function clock() {
  const n = new Date();
  $('#clockTime').textContent = `${pad(n.getHours())}:${pad(n.getMinutes())}:${pad(n.getSeconds())}`;
  $('#clockDate').textContent = n.toLocaleDateString('id-ID', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
  state.sync++; $('#syncAgo').textContent = state.sync + ' dtk';
}

/* ---------- Event UI ---------- */
function bindUI() {
  $('#metricSeg').addEventListener('click', e => { const b = e.target.closest('button'); if (!b) return; state.metric = b.dataset.m; [...b.parentNode.children].forEach(c => c.classList.toggle('on', c === b)); renderChart(); });
  $('#rangeSeg').addEventListener('click', e => { const b = e.target.closest('button'); if (!b) return; state.range = +b.dataset.r; [...b.parentNode.children].forEach(c => c.classList.toggle('on', c === b)); renderChart(); });
  $('#autoMode').addEventListener('change', e => { state.auto = e.target.checked; log('info', `Mode otomatis ${state.auto ? 'aktif' : 'nonaktif'}`, 'Pengaturan irigasi'); });
  $('#thrRange').addEventListener('input', e => { state.thr = +e.target.value; $('#thr').textContent = state.thr; renderChart(); renderZones(); });
  $('#clearLog').addEventListener('click', () => { logs.length = 0; renderLog(); });
  $('#themeBtn').addEventListener('click', () => {
    const dark = document.documentElement.dataset.theme !== 'dark';
    document.documentElement.dataset.theme = dark ? 'dark' : '';
    $('#themeBtn').innerHTML = icon(dark ? 'sun' : 'moon');
    renderChart();
  });
  const sb = $('#sidebar'), sc = $('#scrim');
  const toggle = (o) => { sb.classList.toggle('open', o); sc.classList.toggle('show', o); };
  $('#menuBtn').addEventListener('click', () => toggle(true));
  sc.addEventListener('click', () => toggle(false));
  document.querySelectorAll('nav a').forEach(a => a.addEventListener('click', e => { e.preventDefault(); document.querySelectorAll('nav a').forEach(x => x.classList.toggle('active', x === a)); toggle(false); }));
  let rt; new ResizeObserver(() => { clearTimeout(rt); rt = setTimeout(renderChart, 80); }).observe(chartEl);
}

/* ---------- Init ---------- */
function init() {
  paintIcons(); buildKPIs(); buildDevices(); buildZones(); bindUI();
  devices[2].on = true; // kipas menyala sejak awal
  log('ok', 'Dashboard terhubung ke gateway', 'LoRaWAN · 6 node aktif');
  log('warn', 'Baterai NODE-G02 tinggal 18%', 'Segera ganti baterai sensor cahaya');
  log('info', 'Irigasi pagi selesai', '06:30 · 18 menit · 760 L');
  state.selZone = 8;
  renderKPIs(); renderChart(); renderTank(); renderZones(); renderDevices(); renderNodes(); clock();
  setInterval(clock, 1000);
  setInterval(tick, 2000);
  setInterval(() => { if (R() < 0.5) randomEvent(); }, 15000);
  setInterval(() => { if (document.visibilityState === 'visible') renderChart(); }, 10000);
}
init();
