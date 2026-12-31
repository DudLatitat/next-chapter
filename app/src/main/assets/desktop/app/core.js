"use strict";

// ---- Storage, DOM, escaping, theme ----
const ls = {
  get(k) { try { return localStorage.getItem(k); } catch { return null; } },
  set(k, v) { try { if (v == null || v === "") localStorage.removeItem(k); else localStorage.setItem(k, v); } catch {} },
};

let token = ls.get("nc-token") || "";
const $ = (s) => document.querySelector(s);
const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
const calm = () => matchMedia("(prefers-reduced-motion: reduce)").matches;
const quiet = (msg) => Object.assign(new Error(msg), { quiet: true });

// Theme: Night-Sea (default) or Daylight
let theme = ls.get("nc-theme") === "light" ? "light" : "dark";
function applyTheme(t) {
  theme = t === "light" ? "light" : "dark";
  document.documentElement.dataset.theme = theme;
  ls.set("nc-theme", theme);
  const btn = $("#theme-btn");
  if (btn) {
    btn.innerHTML = ico(theme === "light" ? "moon" : "sun");
    btn.setAttribute("aria-label", theme === "light" ? "Switch to Night-Sea dark mode" : "Switch to Daylight light mode");
    btn.title = theme === "light" ? "Night-Sea dark mode" : "Daylight light mode";
  }
}
applyTheme(theme);

// ---- Crisp inline SVG UI chrome icons (zero emoji chrome) ----
const ICONS = {
  volume: '<path d="M11 5L6 9H2v6h4l5 4V5z"/><path d="M15.5 8.5a5 5 0 0 1 0 7"/><path d="M18.5 5.5a9 9 0 0 1 0 13"/>',
  edit: '<path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  mic: '<rect x="9" y="2" width="6" height="11" rx="3"/><path d="M5 10a7 7 0 0 0 14 0"/><path d="M12 17v5"/><path d="M8 22h8"/>',
  keyboard: '<rect x="2" y="5" width="20" height="14" rx="2"/><path d="M6 9h.01M10 9h.01M14 9h.01M18 9h.01M8 13h.01M12 13h.01M16 13h.01M7 16h10"/>',
  help: '<circle cx="12" cy="12" r="9"/><path d="M9.5 9a2.5 2.5 0 0 1 5 0c0 2-2.5 2-2.5 4"/><path d="M12 17h.01"/>',
  sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M4.93 4.93l1.41 1.41m11.32 11.32 1.41 1.41M2 12h2m16 0h2M4.93 19.07l1.41-1.41m11.32-11.32 1.41-1.41"/>',
  moon: '<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>',
  grid: '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>',
  table: '<rect x="3" y="4" width="18" height="16" rx="2"/><path d="M3 10h18M9 4v16"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  close: '<path d="M18 6 6 18M6 6l12 12"/>',
  play: '<polygon points="6 4 20 12 6 20 6 4"/>',
  pause: '<rect x="6" y="4" width="4" height="16" rx="1"/><rect x="14" y="4" width="4" height="16" rx="1"/>',
  stop: '<rect x="5" y="5" width="14" height="14" rx="2"/>',
  skip: '<polygon points="5 4 15 12 5 20 5 4"/><line x1="19" y1="5" x2="19" y2="19"/>',
  check: '<polyline points="20 6 9 17 4 12"/>',
  command: '<path d="M18 3a3 3 0 0 0-3 3v12a3 3 0 0 0 3 3 3 3 0 0 0 3-3 3 3 0 0 0-3-3H6a3 3 0 0 0-3 3 3 3 0 0 0 3 3 3 3 0 0 0 3-3V6a3 3 0 0 0-3-3 3 3 0 0 0-3 3 3 3 0 0 0 3 3h12a3 3 0 0 0 3-3 3 3 0 0 0-3-3z"/>',
  chevron: '<polyline points="9 18 15 12 9 6"/>',
};
function ico(name) {
  return `<svg viewBox="0 0 24 24" aria-hidden="true">${ICONS[name] || ""}</svg>`;
}

// ---- API transport (header-only X-Token, never in URLs) ----
async function api(path, body) {
  let r;
  try {
    r = await fetch(path, {
      method: body ? "POST" : "GET",
      headers: { "Content-Type": "application/json", "X-Token": token },
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    offline();
    throw quiet("Phone not reachable");
  }
  backOnline();
  const pairing = path.startsWith("/api/pair");
  if (r.status === 401 && !pairing) {
    token = "";
    ls.set("nc-token", null);
    showPair();
    throw quiet("not paired");
  }
  const data = await r.json().catch(() => ({}));
  if (!r.ok && !pairing) throw new Error(data.message || `The phone answered ${r.status}`);
  return data;
}

// ---- Accessible popover="manual" Toasts ----
const TOAST_MAX = 3;
function announceSR(text) {
  if (typeof navigator !== "undefined" && typeof navigator.ariaNotify === "function") {
    try { navigator.ariaNotify(text); return; } catch {}
  }
  const sr = $("#sr-live");
  if (sr) { sr.textContent = ""; requestAnimationFrame(() => { sr.textContent = text; }); }
}

function toast(text, err) {
  const region = $("#toast-region");
  if (!region) return;
  const item = document.createElement("div");
  item.className = "toast-item" + (err ? " err" : "");
  item.innerHTML = `<span class="tmsg">${esc(text)}</span><button class="tclose" type="button" aria-label="Dismiss notification">${ico("close")}</button>`;
  region.appendChild(item);
  while (region.childElementCount > TOAST_MAX) region.firstChild.remove();
  try { if (!region.matches(":popover-open")) region.showPopover(); } catch {}
  announceSR(text);

  let timer = null;
  const ms = err ? 4800 : 2600;
  const dismiss = () => {
    clearTimeout(timer);
    item.remove();
    if (!region.childElementCount) {
      try { if (region.matches(":popover-open")) region.hidePopover(); } catch {}
    }
  };
  const arm = () => { clearTimeout(timer); timer = setTimeout(dismiss, ms); };
  item.querySelector(".tclose").onclick = dismiss;
  item.onmouseenter = () => clearTimeout(timer);
  item.onmouseleave = arm;
  item.onfocusin = () => clearTimeout(timer);
  item.onfocusout = arm;
  arm();
}

window.addEventListener("unhandledrejection", (e) => {
  e.preventDefault();
  if (!e.reason?.quiet) toast(e.reason?.message || "Something went wrong", true);
});

// ---- Blob-fetched voice audio (X-Token header only, LRU cached) ----
const voiceCache = new Map();
const VOICE_CACHE_MAX = 80;

async function voiceUrl(hash) {
  if (!hash || !token) return null;
  if (voiceCache.has(hash)) {
    const u = voiceCache.get(hash);
    voiceCache.delete(hash);
    voiceCache.set(hash, u);
    return u;
  }
  const r = await fetch(`/voice/${encodeURIComponent(hash)}.mp3`, { headers: { "X-Token": token } });
  if (!r.ok) return null;
  const url = URL.createObjectURL(await r.blob());
  voiceCache.set(hash, url);
  if (voiceCache.size > VOICE_CACHE_MAX) {
    const oldest = voiceCache.keys().next().value;
    URL.revokeObjectURL(voiceCache.get(oldest));
    voiceCache.delete(oldest);
  }
  return url;
}

function play(card) {
  const hash = typeof card === "string" ? card : card?.voice;
  if (!hash) return;
  voiceUrl(hash).then((url) => { if (url) new Audio(url).play().catch(() => {}); }).catch(() => {});
}

async function playWait(voice) {
  const url = await voiceUrl(voice).catch(() => null);
  if (!url) return;
  return new Promise((ok) => {
    const a = new Audio(url);
    const t = setTimeout(ok, 9000);
    const done = () => { clearTimeout(t); ok(); };
    a.onended = done;
    a.onerror = done;
    a.play().catch(done);
  });
}

// ---- Connection overlay banner (zero layout shift) ----
let isOffline = false, netTimer = null, stale = false;
function offline() {
  if (isOffline) return;
  isOffline = true;
  $("#net")?.classList.add("on");
  netTimer = setInterval(() => {
    fetch("/api/summary", { headers: { "X-Token": token } }).then((r) => { if (r.ok || r.status === 401) backOnline(); }, () => {});
  }, 5000);
}
function backOnline() {
  if (!isOffline) return;
  isOffline = false;
  clearInterval(netTimer);
  $("#net")?.classList.remove("on");
  if (!token) return;
  if (!$("header")) start();
  else if (stale) go(view);
  else refreshSummary().catch(() => {});
}

// ---- Tone-coloured pinyin & search highlights ----
const MARKS = { 1: "āēīōūǖ", 2: "áéíóúǘ", 3: "ǎěǐǒǔǚ", 4: "àèìòùǜ" };
function toneOf(syl) { for (const t of [1, 2, 3, 4]) if ([...syl].some((ch) => MARKS[t].includes(ch))) return t; return 5; }
const V = "aeiouüvāáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜ";
const SYL = new RegExp(`(?:[zcs]h|[bpmfdtnlgkhjqxzcsrwy])?[${V}]+(?:ng(?![${V}])|n(?![${V}])|r(?![${V}]))?`, "gi");

function ranges(text, q) {
  const out = [];
  if (!q) return out;
  const low = text.toLowerCase();
  let i = low.indexOf(q);
  while (i >= 0) { out.push([i, i + q.length]); i = low.indexOf(q, i + q.length); }
  return out;
}
function hl(text, q) {
  text = String(text ?? "");
  let out = "", at = 0;
  for (const [a, b] of ranges(text, q)) { out += esc(text.slice(at, a)) + `<mark>${esc(text.slice(a, b))}</mark>`; at = b; }
  return out + esc(text.slice(at));
}
function tonePinyin(p, q) {
  p = String(p ?? "");
  const cls = Array(p.length).fill(""), on = Array(p.length).fill(false);
  for (const m of p.matchAll(SYL)) for (let i = m.index; i < m.index + m[0].length; i++) cls[i] = "t" + toneOf(m[0]);
  for (const [a, b] of ranges(p, q)) for (let i = a; i < b; i++) on[i] = true;
  let out = "";
  for (let i = 0; i < p.length;) {
    let j = i;
    while (j < p.length && cls[j] === cls[i] && on[j] === on[i]) j++;
    let s = esc(p.slice(i, j));
    if (cls[i]) s = `<span class="${cls[i]}">${s}</span>`;
    if (on[i]) s = `<mark>${s}</mark>`;
    out += s;
    i = j;
  }
  return out;
}

// ---- Shared Skeletons ----
const skelCards = (n = 6) => Array.from({ length: n }, () =>
  `<div class="pc skel-card" aria-hidden="true"><i class="skel-bar lg"></i><i class="skel-bar md"></i><i class="skel-bar sm"></i></div>`
).join("");

const skelPanel = (cls = "review") => `<div class="${cls}"><div class="glass face skel-card" aria-busy="true" aria-label="Loading">
  <i class="skel-bar lg" style="width:38%"></i><i class="skel-bar md" style="width:62%"></i><i class="skel-bar sm" style="width:45%"></i></div></div>`;

// ---- Native <dialog closedby="any"> helper (zero stacked modals) ----
function openDialog(html, cls, label) {
  document.querySelectorAll("dialog.nc-dlg[open]").forEach((d) => d.close());
  const opener = document.activeElement;
  const dlg = document.createElement("dialog");
  dlg.className = "nc-dlg" + (cls ? " " + cls : "");
  dlg.setAttribute("closedby", "any");
  dlg.setAttribute("aria-label", label || "Dialog");
  dlg.innerHTML = `<div class="dlg-box glass">${html}</div>`;
  document.body.appendChild(dlg);
  dlg.addEventListener("close", () => {
    dlg.remove();
    if (opener && opener.isConnected && typeof opener.focus === "function") opener.focus();
  });
  // Light-dismiss fallback for browsers without closedby="any"
  dlg.addEventListener("pointerdown", (e) => {
    if (e.target === dlg) dlg.close();
  });
  dlg.showModal();
  return dlg;
}
const hasOpenDialog = () => !!document.querySelector("dialog.nc-dlg[open]");

// ---- Pairing ----
function showPair(message) {
  $("#app").innerHTML = `
    <div class="pair glass">
      <div class="zh" style="font-size:30px;color:var(--sun)">新篇章</div>
      <h2 style="margin:4px 0 6px">Next Chapter</h2>
      <p class="muted">Enter the 6-digit code from your phone<br>(Settings → Use on my computer). Only once.</p>
      <input id="code" inputmode="numeric" maxlength="6" autofocus autocomplete="off" aria-label="6-digit code from your phone">
      <p style="color:var(--coral);min-height:1.5em" role="alert">${esc(message || "")}</p>
      <button class="btn" id="go" type="button">Connect</button>
    </div>`;
  const goPair = async () => {
    let r;
    try { r = await api("/api/pair", { code: $("#code").value }); } catch { return; }
    if (r.token) { token = r.token; ls.set("nc-token", token); start(); }
    else showPair(r.message);
  };
  $("#go").onclick = goPair;
  $("#code").onkeydown = (e) => { if (e.key === "Enter") goPair(); };
  $("#code").focus();
}

// ---- App Shell ----
const VIEWS = ["phrases", "review", "aplus", "sky", "terminal", "talk", "home"];
let view = VIEWS.includes(ls.get("nc-view")) ? ls.get("nc-view") : "home";
let summary = null;
let homeKeys = null;
const deckName = (id) => (summary?.decks.find((d) => d.id === id) || {}).title || id;

async function start() {
  try { summary = await api("/api/summary"); } catch { return; }
  if (typeof deck !== "undefined" && deck && !summary.decks.some((d) => d.id === deck)) {
    deck = "";
    ls.set("nc-deck", null);
  }
  $("#app").innerHTML = `
    <header>
      <div class="brand"><span class="zh">新篇章</span><span class="en">Next Chapter</span></div>
      <nav aria-label="Pages">
        <button type="button" data-v="home" title="G then H">Home</button>
        <button type="button" data-v="phrases" title="G then P">Phrases</button>
        <button type="button" data-v="review" title="G then R">Review</button>
        <button type="button" data-v="aplus" title="G then A">A+</button>
        <button type="button" data-v="sky" title="G then S">Sky</button>
        <button type="button" data-v="talk" title="G then C">Talk 对话</button>
        <button type="button" data-v="terminal" title="G then T">IT Lab</button>
      </nav>
      <div class="stats">
        <span class="remote-dot" id="rdot" title="Phone remote connected"></span>
        <div class="status-strip" id="stats"></div>
        <button class="icon" id="cmdk-btn" type="button" aria-label="Command palette (Ctrl+K)" title="Quick jump (Ctrl+K)">${ico("command")}</button>
        <button class="icon" id="theme-btn" type="button"></button>
        <button class="icon" id="help" type="button" aria-label="Keyboard shortcuts (?)" title="Keyboard shortcuts (?)">${ico("help")}</button>
      </div>
    </header>
    <main id="main"></main>`;
  applyTheme(theme);
  document.querySelectorAll("nav button").forEach((b) => { b.onclick = () => go(b.dataset.v); });
  $("#help").onclick = toggleHelp;
  $("#cmdk-btn").onclick = openCommandPalette;
  $("#theme-btn").onclick = () => applyTheme(theme === "light" ? "dark" : "light");
  go("home");
  listen();
}

function go(v) {
  if (v === "terminal" && view === "terminal" && typeof labOpen !== "undefined" && labOpen) {
    labOpen = null;
    ls.set("nc-lab", null);
  }
  view = VIEWS.includes(v) ? v : "phrases";
  ls.set("nc-view", view);
  document.querySelectorAll("nav button").forEach((b) => {
    const on = b.dataset.v === view;
    b.classList.toggle("on", on);
    if (on) b.setAttribute("aria-current", "page"); else b.removeAttribute("aria-current");
  });
  renderStats();
  if (typeof skyTimer !== "undefined") clearInterval(skyTimer);
  if (typeof djStop === "function") djStop();
  if (typeof sprintStop === "function") {
    sprintStop();
    if (typeof sp !== "undefined" && sp) sp.running = false;
    if (typeof gameStop === "function") gameStop();
  }
  const map = { home: renderHome, review: renderReview, aplus: renderAPlus, sky: renderSky, terminal: renderLab, talk: renderTalk, phrases: renderPhrases };
  watch((map[view] || renderPhrases)());
}

function watch(p) {
  return Promise.resolve(p).then(() => { stale = false; }, (e) => {
    stale = true;
    if (!e?.quiet) toast(e?.message || "Couldn't load that", true);
  });
}

function renderStats() {
  const el = $("#stats");
  if (!el || !summary) return;
  const due = summary.due + summary.fresh;
  const parts = [
    `<span><b class="hi">${summary.streak}d</b> streak</span>`,
    `<span><b>${summary.known}</b> known</span>`,
  ];
  if (due) parts.push(`<span><b>${due}</b> due</span>`);
  el.innerHTML = parts.join('<span class="status-dot" aria-hidden="true"></span>');
}

async function refreshSummary() {
  summary = await api("/api/summary");
  if ($("#stats")) renderStats();
}

function report(card, shown, left) {
  api("/api/state", {
    view,
    english: card?.english || "",
    hanzi: card?.hanzi || "",
    pinyin: card?.pinyin || "",
    shown: !!shown,
    left: left || 0,
  }).catch(() => {});
}

// ---- Command Palette (Ctrl+K / Cmd+K) ----
function openCommandPalette() {
  const items = [
    { label: "Home", group: "Page", run: () => go("home") },
    { label: "Phrases", group: "Page", run: () => go("phrases") },
    { label: "Review flashcards", group: "Page", run: () => go("review") },
    { label: "A+ exam review", group: "Page", run: () => go("aplus") },
    { label: "Sky constellations", group: "Page", run: () => go("sky") },
    { label: "Talk & Texting", group: "Page", run: () => go("talk") },
    { label: "IT Lab & Terminal Dojo", group: "Page", run: () => go("terminal") },
    { label: "Add a phrase", group: "Action", run: () => editor(null) },
    { label: theme === "light" ? "Switch to Night-Sea dark mode" : "Switch to Daylight light mode", group: "Theme", run: () => applyTheme(theme === "light" ? "dark" : "light") },
    { label: "Keyboard shortcuts", group: "Help", run: () => toggleHelp() },
  ];
  if (summary?.decks) {
    summary.decks.forEach((d) => items.push({
      label: `Deck: ${d.title} (${d.hanzi})`,
      group: "Deck",
      run: () => { deck = d.id; ls.set("nc-deck", deck); go("phrases"); },
    }));
  }
  if (typeof Lab !== "undefined") {
    items.push({ label: "IT Lab: Command line tickets", group: "Lab", run: () => { view = "terminal"; openLab("terminal"); } });
    Lab.list.forEach((l) => items.push({ label: `IT Lab: ${l.title}`, group: "Lab", run: () => { view = "terminal"; openLab(l.id); } }));
  }

  const dlg = openDialog(`
    <input id="cmdk-in" class="cmdk-in" type="search" placeholder="Jump to page, deck, lab, or action…" autocomplete="off" aria-label="Quick jump">
    <div id="cmdk-list" class="cmdk-list" role="listbox"></div>`, "cmdk", "Quick jump");
  const inp = dlg.querySelector("#cmdk-in");
  const list = dlg.querySelector("#cmdk-list");
  let idx = 0, filtered = items;

  const draw = () => {
    const q = inp.value.trim().toLowerCase();
    filtered = q ? items.filter((it) => it.label.toLowerCase().includes(q) || it.group.toLowerCase().includes(q)) : items;
    idx = Math.min(idx, Math.max(0, filtered.length - 1));
    list.innerHTML = filtered.length
      ? filtered.slice(0, 12).map((it, i) => `<button type="button" class="cmdk-item ${i === idx ? "on" : ""}" data-ci="${i}" role="option" aria-selected="${i === idx}">
          <span class="ct">${esc(it.label)}</span><span class="cg">${esc(it.group)}</span></button>`).join("")
      : `<div class="muted" style="padding:12px">No matching commands.</div>`;
    list.querySelectorAll(".cmdk-item").forEach((b) => {
      b.onclick = () => { const it = filtered[+b.dataset.ci]; dlg.close(); it?.run(); };
    });
  };
  inp.oninput = () => { idx = 0; draw(); };
  inp.onkeydown = (e) => {
    if (e.key === "ArrowDown") { e.preventDefault(); idx = (idx + 1) % Math.max(1, Math.min(12, filtered.length)); draw(); }
    else if (e.key === "ArrowUp") { e.preventDefault(); const n = Math.max(1, Math.min(12, filtered.length)); idx = (idx - 1 + n) % n; draw(); }
    else if (e.key === "Enter") { e.preventDefault(); const it = filtered[idx]; if (it) { dlg.close(); it.run(); } }
  };
  draw();
  inp.focus();
}

// ---- Keyboard Shortcuts ----
const KEYS = [
  ["Anywhere", [["Quick jump palette", "Ctrl K"], ["Home", "G H"], ["Phrases", "G P"], ["Review", "G R"], ["A+", "G A"], ["Sky", "G S"], ["Talk", "G C"], ["IT Lab", "G T"], ["Add a phrase", "N"], ["Search phrases", "/"], ["This help", "?"], ["Close a dialog", "Esc"]]],
  ["Home", [["Today's three: review · play · A+", "R · P · A"]]],
  ["Review and A+", [["Show answer", "Space"], ["Again · Hard", "1 · 2"], ["Good · Easy", "3 · 4"], ["Play phrase", "P"]]],
  ["Terminal dojo", [["Focus terminal", "Enter"], ["Leave terminal", "Esc"], ["Command history", "↑ ↓"], ["Pick answer", "1 2 3 4"], ["Hint", "H"], ["Port Rush: start · skip", "Enter"]]],
];

function toggleHelp() {
  const existing = document.querySelector("dialog.nc-dlg.keys[open]");
  if (existing) { existing.close(); return; }
  const kb = (s) => s.split(" ").map((k) => k === "·" ? " " : `<kbd>${esc(k)}</kbd>`).join(" ");
  const dlg = openDialog(`
    <h3>Keyboard shortcuts</h3>
    <div class="cols">${KEYS.map(([h, list]) => `<h5>${h}</h5>${list.map(([what, k]) => `<div class="k"><span>${what}</span><span>${kb(k)}</span></div>`).join("")}`).join("")}</div>
    <p class="tag" style="margin-top:14px">G then a letter: press G, release, then the letter. Shortcuts pause while typing in an input.</p>
    <div class="row"><button class="btn" id="kclose" type="button">Got it</button></div>`, "keys", "Keyboard shortcuts");
  dlg.querySelector("#kclose").onclick = () => dlg.close();
  dlg.querySelector("#kclose").focus();
}

function focusSearch() {
  if (view !== "phrases") go("phrases");
  setTimeout(() => { const q = $("#q"); if (q) { q.focus(); q.select(); } }, 0);
}

let chord = 0;
document.addEventListener("keydown", (e) => {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k" && $("header")) {
    e.preventDefault();
    openCommandPalette();
    return;
  }
  if (e.ctrlKey || e.metaKey || e.altKey) return;
  const t = e.target;
  const typing = t.isContentEditable || /^(INPUT|TEXTAREA|SELECT)$/.test(t.tagName);
  if (e.key === "Escape") {
    if (!hasOpenDialog() && typing) t.blur();
    return;
  }
  if (typing || !$("header")) return;
  if (e.key === "?") { e.preventDefault(); toggleHelp(); return; }
  if (hasOpenDialog()) return;
  const k = e.key.toLowerCase();
  if (chord && Date.now() - chord < 1500) {
    chord = 0;
    const to = { h: "home", p: "phrases", r: "review", a: "aplus", s: "sky", t: "terminal", c: "talk" }[k];
    if (to) { e.preventDefault(); go(to); return; }
  }
  chord = 0;
  if (k === "g") { chord = Date.now(); return; }
  if (e.key === "/") { e.preventDefault(); focusSearch(); return; }
  if (k === "n") { e.preventDefault(); editor(null); return; }
  if (view === "terminal") {
    if (typeof labOpen !== "undefined" && labOpen === "terminal") djKey(e, k);
    else if (typeof curLab === "function" && curLab()?.key) curLab().key(e);
    return;
  }
  if (view === "talk") { talkKey(e, k); return; }
  if (view === "home" && homeKeys && !chord && /^[rpa]$/i.test(k) && homeKeys(k)) { e.preventDefault(); return; }
  if (view === "aplus" && typeof aq !== "undefined" && aq.length) {
    if (e.code === "Space") { e.preventDefault(); aReveal(); }
    else if ("1234".includes(e.key)) aGrade(+e.key);
    return;
  }
  if (view !== "review" || typeof queue === "undefined" || !queue.length) return;
  if (e.code === "Space") { e.preventDefault(); reveal(); }
  else if ("1234".includes(e.key)) grade(+e.key);
  else if (k === "p") play(queue[0]);
});

// ---- Phone remote long-poll ----
let listening = false;
async function listen() {
  if (listening) return;
  listening = true;
  const pause = () => new Promise((ok) => setTimeout(ok, 3000));
  let last = -1;
  while (token) {
    try { last = (await api("/api/remote?after=-1")).last; break; } catch { await pause(); }
  }
  while (token) {
    try {
      const r = await api(`/api/remote?after=${last}`);
      last = r.last;
      for (const c of r.cmds) act(c);
    } catch { await pause(); }
  }
  listening = false;
}

function act(c) {
  const dot = $("#rdot");
  if (dot) {
    dot.style.display = "inline-block";
    clearTimeout(act.t);
    act.t = setTimeout(() => { dot.style.display = "none"; }, 60000);
  }
  const behavior = calm() ? "auto" : "smooth";
  if (c.cmd === "tab") return go(VIEWS[c.value] || "phrases");
  if (c.cmd === "scroll") return window.scrollBy({ top: c.value, behavior });
  if (c.cmd === "top") return window.scrollTo({ top: 0, behavior });
  if (view === "aplus") { if (c.cmd === "show") aReveal(); else if (c.cmd === "grade") aGrade(c.value); return; }
  if (view === "terminal") {
    if (labOpen === "terminal") { if (c.cmd === "show") djHint(); else if (c.cmd === "grade") djChoose(c.value - 1); }
    else curLab()?.remote?.(c.cmd, c.value);
    return;
  }
  if (view === "talk") { talkRemote(c); return; }
  if (view !== "review") { if (c.cmd === "show" || c.cmd === "grade") go("review"); return; }
  if (c.cmd === "said") return heard(c.value, c.text);
  if (c.cmd === "show") reveal();
  else if (c.cmd === "grade") grade(c.value);
  else if (c.cmd === "play") play(queue[0]);
}

// Boot once all deferred app modules are loaded
window.addEventListener("DOMContentLoaded", () => {
  if (token) start(); else showPair();
});
