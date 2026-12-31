"use strict";

// ---- Home ----
const KIND_COLOR = {
  REVIEW: "var(--sun)",
  PLAY: "var(--rose)",
  LIFE: "var(--violet)",
  TRIP: "var(--rose)",
  EXAM: "var(--violet)",
  CERT: "var(--violet)",
  MOVE: "var(--sun)",
};

async function renderHome() {
  $("#main").innerHTML = `<div class="home">
    <div style="display:grid;gap:20px">
      <div class="glass skel-card"><i class="skel-bar lg"></i><i class="skel-bar md"></i></div>
      <div class="glass skel-card"><i class="skel-bar md"></i><i class="skel-bar sm"></i><i class="skel-bar sm"></i></div>
    </div>
    <div class="glass skel-card"><i class="skel-bar lg"></i><i class="skel-bar md"></i><i class="skel-bar sm"></i></div>
  </div>`;
  const h = await api("/api/home");
  if (view !== "home") return;
  const badge = (it) => ({ REVIEW: "字", PLAY: "玩", LIFE: it.tool === "aplus" ? "考" : "晚" })[it.kind] || "·";
  const keyOf = { REVIEW: "R", PLAY: "P", LIFE: "A" };
  const pillarColors = ["var(--sun)", "var(--violet)", "var(--jade)", "var(--mint)", "var(--pearl)", "var(--rose)"];

  $("#main").innerHTML = `<div class="home">
    <div style="display:grid;gap:20px">
      <div class="glass">
        <div class="hero-time">${esc(h.now)}</div>
        <div class="her">${esc(h.herName)} ${esc(h.herTime)} · ${esc(h.herPart)} in Chengdu</div>
        <div class="status mono"><b>${esc(h.callLine)}</b>${h.trip != null ? ` · trip in <b>${h.trip}d</b>` : ""} · <b>${h.streak}d</b> streak</div>
      </div>
      <div class="glass">
        <h4>今日三件 · Today's three</h4>
        ${h.three.map((it) => `<button type="button" class="quest ${it.done ? "done" : ""}" data-kind="${esc(it.kind)}" data-tool="${esc(it.tool || "")}">
          <span class="badge" style="background:color-mix(in srgb, ${KIND_COLOR[it.kind] || "var(--sun)"} 20%, transparent);color:${KIND_COLOR[it.kind] || "var(--sun)"}">${it.done ? ico("check") : badge(it)}</span>
          <div><div class="t">${esc(it.title)}</div><div class="d">${esc(it.detail)}</div></div>
          ${it.done ? "" : `<kbd>${keyOf[it.kind] || ""}</kbd>`}
        </button>`).join("")}
      </div>
      ${h.road.length ? `<div class="glass">
        <h4>The road to 成都</h4>
        <div class="road">${h.road.map((m) => `<i title="${esc(m.label + " " + m.date)}" style="left:${(m.at * 100).toFixed(1)}%;background:${KIND_COLOR[m.kind] || "var(--sun)"}"></i>`).join("")}</div>
        <div class="mono muted" style="font-size:13px">${h.road.slice(0, 4).map((m) => `${esc(m.label)} ${esc(m.date)}`).join(" · ")}</div>
      </div>` : ""}
    </div>
    <div style="display:grid;gap:20px;align-content:start">
      <div class="glass">
        <h4>Your three years</h4>
        <div class="pillars">
          ${h.pillars.map((p, i) => `<div class="pillar">
            <span class="badge" style="background:color-mix(in srgb, ${pillarColors[i] || "var(--sun)"} 18%, transparent);color:${pillarColors[i] || "var(--sun)"}">${esc(p.glyph)}</span>
            <div><div class="v mono">${esc(p.value)}</div><div class="n">${esc(p.name)}</div></div>
          </div>`).join("")}
        </div>
      </div>
      ${h.examLine ? `<div class="glass"><h4>A+</h4><div>${esc(h.examLine)}</div></div>` : ""}
      ${h.occasions.length ? `<div class="glass"><h4>Coming up</h4>${h.occasions.map((o) => `<div class="occ">
        <b>${esc(o.name)}</b> <span class="muted">in ${o.days}d</span>
        <div class="zh" style="font-size:20px">${esc(o.greeting)}</div>
        <div class="muted">${esc(o.pinyin)} · ${esc(o.english)}</div>
      </div>`).join("")}</div>` : ""}
    </div>
  </div>`;

  const openQuest = (kind, tool) => {
    if (kind === "REVIEW") go("review");
    else if (kind === "LIFE" && tool === "aplus") go("aplus");
    else if (kind === "PLAY" && ["dinner", "texts", "sprint", "callouts"].includes(tool)) go("talk");
    else toast("Open that item on your phone today");
  };
  document.querySelectorAll(".quest").forEach((q) => { q.onclick = () => openQuest(q.dataset.kind, q.dataset.tool); });
  homeKeys = (k) => {
    const it = h.three.find((x) => keyOf[x.kind] === k.toUpperCase() && !x.done);
    if (it) { openQuest(it.kind, it.tool); return true; }
    return false;
  };
}

// ---- Phrases (Cards & Table view toggle) ----
let deck = ls.get("nc-deck") || "";
let search = "";
let cards = [];
let phraseMode = ls.get("nc-phrases-mode") === "table" ? "table" : "cards";

function renderPhrases() {
  const decks = summary.decks;
  const total = decks.reduce((a, d) => a + d.count, 0);
  $("#main").innerHTML = `
    <div class="phrases">
      <aside class="glass" aria-label="Decks">
        <h4>Decks</h4>
        <button type="button" class="deck ${deck === "" ? "on" : ""}" data-d="" aria-pressed="${deck === ""}">
          <span class="name">All phrases</span><span class="num">${total}</span>
        </button>
        ${decks.map((d) => `
          <button type="button" class="deck ${deck === d.id ? "on" : ""}" data-d="${esc(d.id)}" aria-pressed="${deck === d.id}" aria-label="${esc(d.title)}, ${d.started} of ${d.count} started">
            <span><span class="name">${esc(d.title)}</span> <span class="zhn">${esc(d.hanzi)}</span></span>
            <span class="num">${d.started}/${d.count}</span>
            <span class="bar"><i style="width:${Math.round(100 * d.started / Math.max(1, d.count))}%"></i></span>
          </button>`).join("")}
      </aside>
      <section>
        <div class="toolbar">
          <input id="q" type="search" placeholder="Search Chinese, pinyin or English…  ( / )" aria-label="Search phrases" value="${esc(search)}">
          <span class="tag mono" id="count" aria-live="polite"></span>
          <div class="view-toggle" role="group" aria-label="Layout">
            <button type="button" class="icon ${phraseMode === "cards" ? "on" : ""}" id="vm-cards" aria-pressed="${phraseMode === "cards"}" aria-label="Card view" title="Card view">${ico("grid")}</button>
            <button type="button" class="icon ${phraseMode === "table" ? "on" : ""}" id="vm-table" aria-pressed="${phraseMode === "table"}" aria-label="Table view" title="Table view">${ico("table")}</button>
          </div>
          <button type="button" class="btn" id="add" title="Add a phrase (N)">${ico("plus")} Add phrase</button>
        </div>
        <div id="list"></div>
      </section>
    </div>`;

  document.querySelectorAll(".deck").forEach((el) => {
    el.onclick = () => { deck = el.dataset.d; ls.set("nc-deck", deck); watch(renderPhrases()); };
  });
  $("#vm-cards").onclick = () => {
    if (phraseMode === "cards") return;
    phraseMode = "cards"; ls.set("nc-phrases-mode", "cards");
    $("#vm-cards").classList.add("on"); $("#vm-cards").setAttribute("aria-pressed", "true");
    $("#vm-table").classList.remove("on"); $("#vm-table").setAttribute("aria-pressed", "false");
    drawPhraseList();
  };
  $("#vm-table").onclick = () => {
    if (phraseMode === "table") return;
    phraseMode = "table"; ls.set("nc-phrases-mode", "table");
    $("#vm-table").classList.add("on"); $("#vm-table").setAttribute("aria-pressed", "true");
    $("#vm-cards").classList.remove("on"); $("#vm-cards").setAttribute("aria-pressed", "false");
    drawPhraseList();
  };
  let timer;
  $("#q").oninput = () => {
    clearTimeout(timer);
    timer = setTimeout(() => { search = $("#q").value; watch(loadList()); }, 200);
  };
  $("#add").onclick = () => editor(null);
  report(null, false, 0);
  return loadList();
}

async function loadList(keep) {
  const my = loadList.n = (loadList.n || 0) + 1;
  const box = $("#list");
  if (!keep && box) {
    box.innerHTML = `<div class="cards">${skelCards(6)}</div>`;
    box.setAttribute("aria-busy", "true");
    $("#count").textContent = "Loading…";
  }
  const y = window.scrollY;
  const got = await api(`/api/cards?deck=${encodeURIComponent(deck)}&q=${encodeURIComponent(search)}`);
  if (my !== loadList.n || view !== "phrases" || !$("#list")) return;
  cards = got;
  $("#count").textContent = `${cards.length} phrase${cards.length === 1 ? "" : "s"}`;
  $("#list").removeAttribute("aria-busy");
  drawPhraseList();
  if (keep) window.scrollTo(0, y);
}

function drawPhraseList() {
  const box = $("#list");
  if (!box) return;
  const q = search.trim().toLowerCase();
  if (!cards.length) {
    box.innerHTML = `<div class="cards">${emptyState(q)}</div>`;
    $("#eadd")?.addEventListener("click", () => editor(null));
    $("#eclear")?.addEventListener("click", () => { search = ""; $("#q").value = ""; watch(loadList()); $("#q").focus(); });
    return;
  }
  if (phraseMode === "table") {
    box.innerHTML = `<div class="ptbl-wrap"><table class="ptbl">
      <thead><tr><th>Chinese</th><th>Pinyin</th><th>English</th><th>Deck</th><th>Status</th><th style="text-align:right">Actions</th></tr></thead>
      <tbody>${cards.map((c, i) => `<tr>
        <td class="zhcell" lang="zh-CN">${hl(c.hanzi, q)}</td>
        <td>${tonePinyin(c.pinyin, q)}</td>
        <td>${hl(c.english, q)}</td>
        <td class="tag">${esc(deckName(c.deck))}</td>
        <td class="tag">${c.known ? '<span class="known">Known</span>' : c.isNew ? "New" : "Learning"}</td>
        <td class="actcell">
          <button type="button" class="icon" data-play="${i}" title="Play" aria-label="Play ${esc(c.hanzi)}">${ico("volume")}</button>
          <button type="button" class="icon" data-edit="${i}" data-id="${esc(c.id)}" title="Edit" aria-label="Edit ${esc(c.hanzi)}">${ico("edit")}</button>
        </td>
      </tr>`).join("")}</tbody>
    </table></div>`;
  } else {
    box.innerHTML = `<div class="cards">${cards.map((c, i) => `
      <div class="pc">
        <div class="h zh" lang="zh-CN">${hl(c.hanzi, q)}</div>
        <div class="p">${tonePinyin(c.pinyin, q)}</div>
        <div class="e">${hl(c.english, q)}</div>
        <div class="foot">
          <span class="tag">${esc(deckName(c.deck))}${c.known ? ' · <span class="known">known</span>' : c.isNew ? " · new" : ""}</span>
          <button type="button" class="icon" data-play="${i}" title="Play" aria-label="Play ${esc(c.hanzi)}">${ico("volume")}</button>
          <button type="button" class="icon" data-edit="${i}" data-id="${esc(c.id)}" title="Edit" aria-label="Edit ${esc(c.hanzi)}">${ico("edit")}</button>
        </div>
      </div>`).join("")}</div>`;
  }
  box.querySelectorAll("[data-play]").forEach((b) => { b.onclick = () => play(cards[+b.dataset.play]); });
  box.querySelectorAll("[data-edit]").forEach((b) => { b.onclick = () => editor(cards[+b.dataset.edit]); });
}

function emptyState(q) {
  const name = deck ? deckName(deck) : "your phrases";
  if (q) return `<div class="empty"><div class="big">查</div><h3>No match for “${esc(search.trim())}”</h3>
    <p>Nothing in ${esc(name)} matched in Chinese, pinyin, or English.</p>
    <button type="button" class="btn ghost" id="eclear">Clear search</button></div>`;
  if (deck === "mine" || !deck) return `<div class="empty"><div class="big">我的</div><h3>Your own phrases live here</h3>
    <p>Heard something you want to say next time? Add it and it goes first in line for review.</p>
    <button type="button" class="btn" id="eadd">${ico("plus")} Add phrase <kbd>N</kbd></button></div>`;
  return `<div class="empty"><div class="big">✦</div><h3>${esc(name)} is empty</h3><p>Pick another deck on the left.</p></div>`;
}

function editor(c) {
  const dlg = openDialog(`
    <h3 id="etitle">${c ? "Edit phrase" : "Add a phrase · 加一句"}</h3>
    <label for="eh">Chinese</label>
    <input id="eh" class="zh" lang="zh-CN" value="${esc(c?.hanzi)}" ${c && !c.custom ? "disabled title='Starter phrases keep their characters'" : ""}>
    <label for="ep">Pinyin <span class="tag">(auto-filled)</span></label>
    <input id="ep" value="${esc(c?.pinyin)}">
    <label for="ee">Meaning</label>
    <input id="ee" value="${esc(c?.english)}">
    ${c ? "" : `<p class="tag" style="margin-top:8px">Added to My phrases, first in line for review.</p>`}
    <div class="row">
      ${c?.custom ? `<button type="button" class="btn danger" id="del" style="margin-right:auto">Delete</button>` : ""}
      <button type="button" class="btn ghost" id="cancel">Cancel <kbd>Esc</kbd></button>
      <button type="button" class="btn" id="save">${c ? "Save" : "Add"}</button>
    </div>`, "", c ? "Edit phrase" : "Add a phrase");

  const f = (s) => dlg.querySelector(s);
  dlg.onkeydown = (e) => { if (e.key === "Enter" && e.target.tagName === "INPUT") f("#save").click(); };
  (c && !c.custom ? f("#ep") : f("#eh")).focus();

  f("#eh").onblur = async () => {
    if (!f("#eh").value || f("#ep").value) return;
    try {
      const p = (await api(`/api/pinyin?h=${encodeURIComponent(f("#eh").value)}`)).pinyin;
      if (!f("#ep").value) f("#ep").value = p;
    } catch {}
  };
  f("#cancel").onclick = () => dlg.close();

  let saving = false;
  f("#save").onclick = async () => {
    if (saving) return;
    if (!c && !f("#eh").value.trim()) { f("#eh").focus(); return toast("Enter the Chinese first"); }
    saving = true;
    try {
      await api("/api/card", { id: c?.id ?? null, hanzi: f("#eh").value, pinyin: f("#ep").value, english: f("#ee").value });
    } catch (e) {
      saving = false;
      return toast(e.quiet ? "Not saved: phone isn't reachable." : `Not saved: ${e.message}`, true);
    }
    dlg.close();
    toast(c ? "Saved" : "Phrase added");
    refreshSummary().catch(() => {});
    if (view !== "phrases") return;
    if (c) {
      await loadList(true);
      document.querySelector(`[data-edit][data-id="${CSS.escape(c.id)}"]`)?.focus({ preventScroll: true });
    } else renderPhrases();
  };

  // Inline two-step confirm delete inside the dialog (no window.confirm)
  if (c?.custom) {
    let armed = false;
    f("#del").onclick = async () => {
      if (!armed) {
        armed = true;
        f("#del").textContent = "Confirm delete?";
        return;
      }
      try { await api("/api/delete", { id: c.id }); }
      catch (e) { return toast(e.quiet ? "Not deleted: phone isn't reachable." : e.message, true); }
      dlg.close();
      toast("Phrase deleted");
      refreshSummary().then(() => { if (view === "phrases") renderPhrases(); }, () => {});
    };
  }
}

// ---- Review ----
let queue = [], shown = false, startSize = 0, busy = false, sess = null, said = null, autoGrade = null;

async function renderReview() {
  said = null;
  $("#main").innerHTML = skelPanel("review");
  const q = await api("/api/queue");
  if (view !== "review") return;
  queue = q;
  startSize = queue.length;
  shown = false;
  if (!sess || sess.over) sess = { ids: new Set(), again: 0, t0: Date.now(), t1: Date.now() };
  drawCard();
}

function spent(ms) {
  const s = Math.max(1, Math.round(ms / 1000));
  return s < 60 ? `${s} s` : `${Math.floor(s / 60)} min${s % 60 ? ` ${s % 60} s` : ""}`;
}

function drawCard(flip) {
  const c = queue[0];
  if (!c && sess?.ids.size) {
    sess.over = true;
    const n = sess.ids.size;
    $("#main").innerHTML = `<div class="review"><div class="glass face shown" role="status">
      <div style="font-size:44px;color:var(--sun)">✦</div>
      <h2 style="margin:6px 0">Session done · <span class="zh">复习完了</span></h2>
      <div class="sumgrid">
        <div><b>${n}</b><span>phrase${n === 1 ? "" : "s"} reviewed</span></div>
        <div><b class="${sess.again ? "t1" : "t3"}">${sess.again}</b><span>Again</span></div>
        <div><b>${spent(sess.t1 - sess.t0)}</b><span>time spent</span></div>
      </div>
      <p class="muted">${sess.again ? "Missed phrases return soon. Saying them aloud helps them stick." : "Zero misses this session."}</p>
      <button type="button" class="btn" id="back">Back to phrases <kbd>G</kbd> <kbd>P</kbd></button>
    </div></div>`;
    $("#back").onclick = () => go("phrases");
    $("#back").focus();
    report(null, false, 0);
    return;
  }
  if (!c) {
    $("#main").innerHTML = `<div class="review"><div class="glass face" style="text-align:center">
      <div style="font-size:48px;color:var(--jade)">✓</div>
      <h2 style="margin:6px 0">All caught up · 都复习完了</h2>
      <p class="muted">New phrases arrive tomorrow. Add your own under Phrases.</p>
    </div></div>`;
    report(null, false, 0);
    return;
  }
  const done = startSize ? Math.min(1, (startSize - queue.length) / startSize) : 0;
  $("#main").innerHTML = `
    <div class="review">
      <div style="display:flex;justify-content:space-between;margin-bottom:6px">
        <span class="muted mono">${queue.length} to go</span><span class="tag mono">${Math.round(done * 100)}%</span>
      </div>
      <div class="progress" role="progressbar" aria-label="Session progress" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${Math.round(done * 100)}">
        <i style="width:${Math.round(done * 100)}%"></i>
      </div>
      <div class="flash"><div class="glass face ${flip ? "flip" : ""} ${shown ? "shown" : ""}" aria-live="polite">
        <div class="deckline">${c.isNew ? "✦ new · " : ""}${esc(deckName(c.deck))}</div>
        <div class="english">${esc(c.english)}</div>
        ${shown
          ? `<div class="hanzi zh" lang="zh-CN">${esc(c.hanzi)}</div><div class="pinyin">${tonePinyin(c.pinyin)}</div>${saidStrip(c)}`
          : `<div class="ask">Say it aloud in Chinese, then reveal the answer.</div>`}
      </div></div>
      ${shown
        ? `<div class="grades">
            <button type="button" class="btn g1" data-g="1">Again <kbd>1</kbd></button>
            <button type="button" class="btn g2" data-g="2">Hard <kbd>2</kbd></button>
            <button type="button" class="btn g3" data-g="3">Good <kbd>3</kbd></button>
            <button type="button" class="btn g4" data-g="4">Easy <kbd>4</kbd></button>
            <button type="button" class="btn ghost" id="play" aria-label="Play phrase">${ico("volume")} <kbd>P</kbd></button>
          </div>`
        : `<div class="grades" style="grid-template-columns:1fr"><button type="button" class="btn" id="show">Show answer <kbd>Space</kbd></button></div>`}
      <div class="hint">Space · 1–4 · P · <kbd>?</kbd> shortcuts · or use your phone remote</div>
    </div>`;
  if (!shown) $("#show").onclick = reveal;
  else {
    document.querySelectorAll("[data-g]").forEach((b) => { b.onclick = () => grade(+b.dataset.g); });
    $("#play").onclick = () => play(c);
  }
  report(c, shown, queue.length);
}

function heard(level, marks) {
  if (!queue.length) return;
  said = { level: Math.max(0, Math.min(2, Number(level) || 0)), marks: String(marks || "") };
  clearTimeout(autoGrade);
  if (!shown) { shown = true; play(queue[0]); }
  drawCard(true);
  if (said.level === 2) autoGrade = setTimeout(() => { if (said) grade(3); }, 1600);
}

function saidStrip(c) {
  if (!said) return "";
  if (said.marks === "quiet") return `<div class="said miss">Didn't catch that. Try again a little louder.</div>`;
  let k = 0;
  const chars = [...c.hanzi].map((ch) => {
    if (!/[\u4e00-\u9fff]/.test(ch)) return esc(ch);
    const raw = said.marks[k++];
    const safe = raw === "R" || raw === "T" || raw === "M" ? raw : "M";
    return `<span class="m${safe}">${esc(ch)}</span>`;
  }).join("");
  const label = ["Not quite. Listen and try again", "Close!", "Clear — counting as Good"][said.level] || "";
  return `<div class="said lvl${said.level}"><div class="chars">${chars}</div><div style="display:inline-flex;align-items:center;gap:6px">${ico("mic")} ${esc(label)}</div></div>`;
}

function reveal() { if (shown || !queue.length) return; shown = true; drawCard(true); play(queue[0]); }

async function grade(g) {
  if (!shown || !queue.length || busy) return;
  const c = queue[0];
  busy = true;
  clearTimeout(autoGrade);
  try { await api("/api/grade", { id: c.id, grade: g }); }
  catch (e) { toast(e.quiet ? "Not saved: phone isn't reachable. Try again in a moment." : `Not saved: ${e.message}`, true); return; }
  finally { busy = false; }
  if (queue[0] !== c) return;
  queue.shift();
  shown = false;
  said = null;
  if (sess) { sess.ids.add(c.id); if (g === 1) sess.again++; sess.t1 = Date.now(); }
  if (g === 1) queue.push(c);
  if (view === "review") drawCard();
  refreshSummary().catch(() => {});
}

// ---- A+ ----
let aq = [], aShown = false, aStart = 0, aInfo = null, aBusy = false;

async function renderAPlus() {
  $("#main").innerHTML = skelPanel("review");
  const info = await api("/api/aplus");
  if (view !== "aplus") return;
  aInfo = info;
  aq = aInfo.queue;
  aStart = aq.length;
  aShown = false;
  drawA();
}

function examLine() {
  if (!aInfo.exam) return `<p class="muted">Set your exam date on the phone (Life → A+) to see a countdown.</p>`;
  const days = Math.ceil((new Date(aInfo.exam + "T00:00:00") - new Date(new Date().toDateString())) / 86400000);
  return days >= 0 ? `<div class="exam">${days}</div><div class="muted">day${days === 1 ? "" : "s"} to the exam</div>` : `<p class="muted">Exam date passed. How did it go?</p>`;
}

function drawA(flip) {
  const c = aq[0];
  const side = `<aside class="glass" style="padding:20px;align-self:start" aria-label="Domain mastery">
      ${examLine()}
      <h4 style="margin:18px 0 4px;font-family:var(--sans);font-size:12px;letter-spacing:1.4px;text-transform:uppercase;color:var(--muted)">Domain mastery</h4>
      ${aInfo.domains.map((d) => `<div class="dom ${aInfo.weakest === d.n ? "weak" : ""}">
        <div class="top"><span>${esc(d.name)}${aInfo.weakest === d.n ? " · focus" : ""}</span><span class="muted">${Math.round(d.strength * 100)}% · ${d.share}%</span></div>
        <div class="bar"><i style="width:${Math.round(d.strength * 100)}%"></i></div>
      </div>`).join("")}
      <p class="tag" style="margin-top:14px">Known = remembered 7+ days · ${aInfo.done} reviewed today.</p>
    </aside>`;

  if (!c) {
    $("#main").innerHTML = `<div class="aplus"><div class="glass face" style="text-align:center">
      <div style="font-size:48px;color:var(--jade)">✓</div>
      <h2 style="margin:6px 0">A+ done for today</h2>
      <p class="muted">New cards arrive tomorrow. Your weakest domain is highlighted on the right.</p>
    </div>${side}</div>`;
    report(null, false, 0);
    return;
  }
  const done = aStart ? Math.min(1, (aStart - aq.length) / aStart) : 0;
  const dom = (aInfo.domains.find((d) => d.n === c.domain) || {}).name || "";
  $("#main").innerHTML = `
    <div class="aplus"><div>
      <div style="display:flex;justify-content:space-between;margin-bottom:6px">
        <span class="muted mono">${aq.length} to go</span><span class="tag mono">${Math.round(done * 100)}%</span>
      </div>
      <div class="progress" role="progressbar" aria-label="Session progress" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${Math.round(done * 100)}">
        <i style="width:${Math.round(done * 100)}%;background:linear-gradient(90deg,var(--violet),var(--violet-hi))"></i>
      </div>
      <div class="flash"><div class="glass face ${flip ? "flip" : ""} ${aShown ? "shown" : ""}" aria-live="polite">
        <div class="deckline">${c.isNew ? "✦ new · " : ""}${esc(dom)}</div>
        <div class="q">${esc(c.q)}</div>
        ${aShown ? `<div class="a">${esc(c.a)}</div>` : `<div class="ask">Answer in your head or aloud, then reveal.</div>`}
      </div></div>
      ${aShown
        ? `<div class="grades" style="grid-template-columns:repeat(4,1fr)">
            <button type="button" class="btn g1" data-g="1">Again <kbd>1</kbd></button>
            <button type="button" class="btn g2" data-g="2">Hard <kbd>2</kbd></button>
            <button type="button" class="btn g3" data-g="3">Good <kbd>3</kbd></button>
            <button type="button" class="btn g4" data-g="4">Easy <kbd>4</kbd></button>
          </div>`
        : `<div class="grades" style="grid-template-columns:1fr"><button type="button" class="btn" id="ashow" style="background:var(--violet);color:#fff">Show answer <kbd>Space</kbd></button></div>`}
    </div>${side}</div>`;
  if (!aShown) $("#ashow").onclick = aReveal;
  else document.querySelectorAll("[data-g]").forEach((b) => { b.onclick = () => aGrade(+b.dataset.g); });
  api("/api/state", { view, english: c.q, hanzi: aShown ? c.a : "", pinyin: "", shown: aShown, left: aq.length }).catch(() => {});
}

function aReveal() { if (aShown || !aq.length) return; aShown = true; drawA(true); }

async function aGrade(g) {
  if (!aShown || !aq.length || aBusy) return;
  const c = aq[0];
  aBusy = true;
  try { await api("/api/aplus/grade", { id: c.id, grade: g }); }
  catch (e) { toast(e.quiet ? "Not saved: phone isn't reachable." : `Not saved: ${e.message}`, true); return; }
  finally { aBusy = false; }
  if (aq[0] !== c) return;
  aq.shift();
  aShown = false;
  if (g === 1) aq.push(c);
  try {
    const fresh = await api("/api/aplus");
    aInfo.domains = fresh.domains;
    aInfo.weakest = fresh.weakest;
    aInfo.done = fresh.done;
  } catch {}
  if (view === "aplus") drawA();
}

// ---- Sky ----
let skyTimer = null;
function hash(str) {
  let h = 2166136261;
  for (const ch of str) { h ^= ch.codePointAt(0); h = Math.imul(h, 16777619); }
  return h >>> 0;
}
function rand(seed) {
  return () => { seed = (Math.imul(seed, 1664525) + 1013904223) >>> 0; return seed / 4294967296; };
}

async function renderSky() {
  $("#main").innerHTML = skelPanel("sky");
  const all = await api("/api/cards");
  if (view !== "sky") return;
  $("#main").innerHTML = `<div class="sky">
    <canvas id="skyc" role="img" aria-label="Your sky: each phrase you have started is a star"></canvas>
    <div class="tip" id="tip"></div>
    <div class="legend" id="legend"></div>
  </div>`;
  const cv = $("#skyc"), ctx = cv.getContext("2d"), dpr = window.devicePixelRatio || 1;
  const W = cv.clientWidth, H = cv.clientHeight;
  cv.width = W * dpr; cv.height = H * dpr; ctx.scale(dpr, dpr);

  const decks = summary.decks.filter((d) => all.some((c) => c.deck === d.id));
  const stars = [], groups = [];
  decks.forEach((d, i) => {
    const a = (i / decks.length) * Math.PI * 2 - Math.PI / 2;
    const cx = W / 2 + Math.cos(a) * W * 0.38, cy = H / 2 - 10 + Math.sin(a) * H * 0.30;
    const mine = all.filter((c) => c.deck === d.id && !c.isNew);
    const pts = mine.map((c) => {
      const r = rand(hash(c.id)), ang = r() * Math.PI * 2, dist = Math.sqrt(r()) * Math.min(W, H) * 0.10;
      const s = { x: cx + Math.cos(ang) * dist, y: cy + Math.sin(ang) * dist, c, known: c.known, size: c.known ? 1.6 + r() * 1.4 : 0.9, phase: r() * 6.28 };
      stars.push(s);
      return s;
    });
    const total = all.filter((c) => c.deck === d.id).length;
    const complete = total > 0 && all.filter((c) => c.deck === d.id).every((c) => c.known);
    groups.push({ d, cx, cy, pts, total, known: mine.filter((c) => c.known).length, complete });
  });

  groups.filter((g) => g.complete).forEach((g) => {
    const left = g.pts.slice(), path = [left.shift()];
    while (left.length) {
      const last = path[path.length - 1];
      left.sort((p, q) => (p.x - last.x) ** 2 + (p.y - last.y) ** 2 - ((q.x - last.x) ** 2 + (q.y - last.y) ** 2));
      path.push(left.shift());
    }
    g.path = path;
  });

  const known = stars.filter((s) => s.known).length;
  const completedCount = groups.filter((g) => g.complete).length;
  $("#legend").innerHTML = `<span style="color:var(--sun)">✦ ${known} star${known === 1 ? "" : "s"} in your sky</span>
    <span>bright = known · faint = learning · <span style="color:var(--gold-real)">gold = said for real ★</span></span>
    <span>${completedCount} constellation${completedCount === 1 ? "" : "s"}</span>
    <span>Hover a star to read · click to listen</span>`;

  let t = 0;
  function draw() {
    ctx.clearRect(0, 0, W, H);
    groups.forEach((g) => {
      if (g.path) {
        ctx.strokeStyle = "rgba(255,207,122,.35)";
        ctx.lineWidth = 1;
        ctx.beginPath();
        g.path.forEach((p, i) => (i ? ctx.lineTo(p.x, p.y) : ctx.moveTo(p.x, p.y)));
        ctx.stroke();
      }
      ctx.fillStyle = g.complete ? "rgba(255,207,122,.92)" : "rgba(169,177,214,.6)";
      ctx.font = "600 13px Nunito, Segoe UI, sans-serif";
      ctx.textAlign = "center";
      const ly = Math.min(g.cy + Math.min(W, H) * 0.125, H - 22);
      ctx.fillText(`${g.d.title} ${g.d.hanzi}`, g.cx, ly);
      ctx.font = "11px JetBrains Mono, monospace";
      ctx.fillText(`${g.known}/${g.total}`, g.cx, ly + 15);
    });
    stars.forEach((s) => {
      const tw = s.known || s.c.real ? 0.65 + 0.35 * Math.sin(t + s.phase) : 0.35;
      const rgb = s.c.real ? "255,200,90" : "255,240,210", halo = s.size * (s.c.real ? 6 : 4);
      const grd = ctx.createRadialGradient(s.x, s.y, 0, s.x, s.y, halo);
      grd.addColorStop(0, `rgba(${rgb},${tw})`);
      grd.addColorStop(1, `rgba(${rgb},0)`);
      ctx.fillStyle = grd;
      ctx.beginPath();
      ctx.arc(s.x, s.y, halo, 0, 6.29);
      ctx.fill();
      ctx.fillStyle = `rgba(255,255,255,${tw})`;
      ctx.beginPath();
      ctx.arc(s.x, s.y, s.size * 0.7, 0, 6.29);
      ctx.fill();
    });
  }
  draw();
  if (!calm()) skyTimer = setInterval(() => { t += 0.12; draw(); }, 100);

  const tip = $("#tip");
  cv.onmousemove = (e) => {
    const r = cv.getBoundingClientRect(), x = e.clientX - r.left, y = e.clientY - r.top;
    let best = null, bd = 144;
    stars.forEach((s) => { const d = (s.x - x) ** 2 + (s.y - y) ** 2; if (d < bd) { bd = d; best = s; } });
    if (!best) { tip.style.display = "none"; return; }
    tip.innerHTML = `<div class="h">${esc(best.c.hanzi)}</div><div>${tonePinyin(best.c.pinyin)}</div>
      <div class="muted">${esc(best.c.english)}</div>
      ${best.c.real ? `<div style="color:var(--sun)">★ said for real ×${best.c.real}</div>` : ""}`;
    tip.style.display = "block";
    tip.style.left = (e.clientX + 14) + "px";
    tip.style.top = (e.clientY + 14) + "px";
  };
  cv.onmouseleave = () => { tip.style.display = "none"; };
  cv.onclick = (e) => {
    const r = cv.getBoundingClientRect(), x = e.clientX - r.left, y = e.clientY - r.top;
    const s = stars.find((pt) => (pt.x - x) ** 2 + (pt.y - y) ** 2 < 144);
    if (s) play(s.c);
  };
  report(null, false, 0);
}
