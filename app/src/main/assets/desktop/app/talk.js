"use strict";

// ---- Talk 对话, Texting 微信, Lookup, Game Mode (zero DOM thrash), Typing Sprint ----
let talkScenes = null, talkOpen = null, tk = null, talkEnglish = false;
let textThreads = null, textOpen = null, tx = null, sprintOn = false, sp = null;

const talkBest = (id) => +(ls.get(`talk:best:${id}`) || 0);
const textBest = (id) => +(ls.get(`text:best:${id}`) || 0);
const sprintBest = () => +(ls.get("sprint:best") || 0);
const hanOnly = (x) => [...String(x || "")].filter((c) => /[\u4e00-\u9fff]/.test(c)).join("");

function plainPy(s) {
  const m = { ā: "a", á: "a", ǎ: "a", à: "a", ē: "e", é: "e", ě: "e", è: "e", ī: "i", í: "i", ǐ: "i", ì: "i",
    ō: "o", ó: "o", ǒ: "o", ò: "o", ū: "u", ú: "u", ǔ: "u", ù: "u", ǖ: "v", ǘ: "v", ǚ: "v", ǜ: "v", ü: "v" };
  return [...s.toLowerCase()].map((c) => m[c] || c).filter((c) => c >= "a" && c <= "z").join("");
}

function typedMatches(t, r) {
  t = t.trim();
  if (!t) return false;
  return hanOnly(t) ? hanOnly(t) === hanOnly(r.hanzi) : plainPy(t) === plainPy(r.pinyin);
}

async function renderTalk() {
  if (!talkScenes) {
    $("#main").innerHTML = skelPanel("talk");
    talkScenes = await api("/api/talk");
  }
  if (!textThreads) textThreads = await api("/api/texts").catch(() => []);
  if (view !== "talk") return;
  if (sprintOn) return sprintDraw();
  if (textOpen && textThreads.some((t) => t.id === textOpen)) return textDraw();
  const sc = talkScenes.find((x) => x.id === talkOpen);
  if (!sc) return talkList();
  if (!tk || tk.id !== sc.id) {
    tk = { id: sc.id, at: 0, said: [], pick: null, score: 0, msg: "" };
    setTimeout(talkPlayLine, 400);
  }
  talkDraw();
}

function talkList() {
  talkOpen = null; tk = null; textOpen = null; tx = null;
  sprintStop(); sprintOn = false; sp = null; gameStop();
  const shown = (talkScenes || []).filter((s) => s.beats && s.beats.length);
  const groups = [...new Set(shown.map((s) => s.groupTitle))];

  $("#main").innerHTML = `<div class="talk">
    <h2 style="margin:6px 0 2px">Talk · 对话</h2>
    <p class="muted" style="margin:0">They speak, you answer — hold Say it on your phone remote or type pinyin or characters.</p>
    ${groups.map((g) => `<div class="tgroup">${esc(g)}</div><div class="tscenes">${shown.filter((s) => s.groupTitle === g).map((s) => {
      const best = talkBest(s.id);
      return `<button type="button" class="tscene glass" data-s="${esc(s.id)}">
        <span class="ti">${esc(s.icon)}</span>
        <span><div class="tt">${esc(s.title)}</div><div class="tz">${esc(s.hanzi)}</div>
        <div class="tag">${s.beats.length} lines${best ? ` · best ${best}/${s.beats.length * 2}` : ""}</div></span>
      </button>`;
    }).join("")}</div>`).join("")}
    <div class="tgroup">Texting &amp; tools · 微信</div>
    <p class="muted" style="margin:0 0 10px;font-size:14px">Reply with a Chinese keyboard (Windows: Win + Space switches keyboards).</p>
    <div class="tscenes">
      ${(textThreads || []).map((t) => {
        const best = textBest(t.id);
        return `<button type="button" class="tscene glass" data-th="${esc(t.id)}">
          <span class="ti">${esc(t.avatar)}</span>
          <span><div class="tt">${esc(t.contact)}</div><div class="tz">${esc(t.title)}</div>
          <div class="tag">${t.turns.length} messages${best ? ` · best ${best}/${t.turns.length * 2}` : ""}</div></span>
        </button>`;
      }).join("")}
      <button type="button" class="tscene glass" id="gamego">
        <span class="ti" style="color:var(--rose)">${ico("mic")}</span>
        <span><div class="tt">Game mode</div><div class="tz">边玩边练</div>
        <div class="tag">Plays in the background while you game · hold-to-talk on phone</div></span>
      </button>
      <button type="button" class="tscene glass" id="lookgo">
        <span class="ti" style="color:var(--sun)">${ico("search")}</span>
        <span><div class="tt">How do I say…</div><div class="tz">查</div>
        <div class="tag">English in, Chinese to type out · offline</div></span>
      </button>
      <button type="button" class="tscene glass" id="sprintgo">
        <span class="ti" style="color:var(--jade)">${ico("keyboard")}</span>
        <span><div class="tt">Typing sprint</div><div class="tz">打字</div>
        <div class="tag">60 seconds${sprintBest() ? ` · best ${sprintBest()}/min` : ""}</div></span>
      </button>
    </div>
  </div>`;

  document.querySelectorAll(".tscene[data-s]").forEach((b) => { b.onclick = () => { talkOpen = b.dataset.s; renderTalk(); window.scrollTo(0, 0); }; });
  document.querySelectorAll(".tscene[data-th]").forEach((b) => { b.onclick = () => { textOpen = b.dataset.th; renderTalk(); window.scrollTo(0, 0); }; });
  $("#sprintgo").onclick = () => { sprintOn = true; renderTalk(); window.scrollTo(0, 0); };
  $("#gamego").onclick = () => gameSetup();
  $("#lookgo").onclick = () => {
    $("#main").innerHTML = `<div class="talk" style="max-width:760px">
      <div class="crumb" style="padding:0"><button type="button" class="btn ghost" id="tlist">← Talk</button><span class="tag">How do I say… · 查</span></div>
      <div id="lookbox"></div>
    </div>`;
    $("#tlist").onclick = talkList;
    lookupPanel($("#lookbox"), null);
  };
  api("/api/state", { view, english: "", hanzi: "", pinyin: "", shown: false, left: 0 }).catch(() => {});
}

function talkScene() { return (talkScenes || []).find((x) => x.id === talkOpen); }
function talkReport() {
  const sc = talkScene(), b = sc?.beats[tk.at], r = b && tk.pick != null ? b.replies[tk.pick] : null;
  api("/api/state", {
    view,
    english: b ? `${b.line.hanzi}  ·  ${b.line.english}` : "",
    hanzi: r ? r.hanzi : "",
    pinyin: r ? r.pinyin : "",
    shown: !!r,
    left: sc ? sc.beats.length - tk.at : 0,
  }).catch(() => {});
}

function talkDraw() {
  const sc = talkScene(), b = sc.beats[tk.at], done = !b;
  const bubble = (who, l) => `<div class="bub">
    <div class="who">${esc(who)}</div>
    <button type="button" class="playbtn" data-voice="${esc(l.voice)}" aria-label="Play ${esc(l.hanzi)}">${esc(l.hanzi)} ${ico("volume")}</button>
    <div>${tonePinyin(l.pinyin)}</div>
    ${talkEnglish ? `<div class="e">${esc(l.english)}</div>` : ""}
  </div>`;
  const mine = (s) => `<div class="bub me l${s.level}">
    ${s.reply
      ? `<button type="button" class="playbtn" data-voice="${esc(s.reply.voice)}">${esc(s.reply.hanzi)}</button>`
      : `<div class="zh" style="font-size:20px">(skipped)</div>`}
    <div class="tag">${["Try again next time", "Nearly", "Clear"][s.level]}${s.typed ? " · typed" : ""}</div>
  </div>`;
  const chat = sc.beats.slice(0, tk.at).map((x, i) => bubble(x.who, x.line) + mine(tk.said[i])).join("") +
    (b ? bubble(b.who, b.line) + (b.tip ? `<div class="ttip">Tip: ${esc(b.tip)}</div>` : "") : "");
  const max = sc.beats.length * 2;

  const side = done
    ? `<div style="text-align:center">
        <div style="font-size:44px">${tk.score >= max * 0.85 ? "🏮" : tk.score >= max * 0.6 ? "🥟" : "🌱"}</div>
        <h2 style="margin:4px 0">${tk.score} / ${max}</h2>
        <p class="muted">${tk.score > talkBest(sc.id) ? "New best!" : "Run it again — it gets easier fast."}</p>
        <div class="drow" style="justify-content:center">
          <button type="button" class="btn" id="tagain">Again · 再来</button>
          <button type="button" class="btn ghost" id="tback">Other scenes</button>
        </div>
      </div>`
    : `<div class="tag">Pick a reply, then say it on your phone or type it</div>
       ${b.replies.map((r, i) => `<button type="button" class="treply ${tk.pick === i ? "on" : ""}" data-r="${i}">
         <div class="h">${esc(r.hanzi)}</div>
         <div class="p">${tonePinyin(r.pinyin)}</div>
         ${talkEnglish || tk.pick === i ? `<div class="tag">${esc(r.english)}</div>` : ""}
         <kbd>${i + 1}</kbd>
       </button>`).join("")}
       <input id="ttype" class="ttype" placeholder="Type pinyin or 汉字, then Enter" autocomplete="off" aria-label="Type your answer">
       <p class="muted" style="font-size:13px;margin:8px 0 0">${esc(tk.msg) || "Or hold Say it on your phone remote."}</p>
       <div class="drow" style="margin-top:10px">
         <button type="button" class="btn ghost" id="teng">${talkEnglish ? "Hide" : "Show"} English <kbd>E</kbd></button>
         <button type="button" class="btn ghost" id="tskip">Skip</button>
       </div>`;

  $("#main").innerHTML = `<div class="talk">
    <div class="crumb" style="padding:0">
      <button type="button" class="btn ghost" id="tlist">← Scenes</button>
      <span class="tag">${esc(sc.title)} · ${esc(sc.hanzi)} · ${Math.min(tk.at + 1, sc.beats.length)}/${sc.beats.length}</span>
      <span class="pill sun" style="margin-left:auto">${tk.score} / ${max}</span>
    </div>
    <div class="tstage"><div class="tchat glass" id="tchat">${chat}</div><div class="tside glass">${side}</div></div>
  </div>`;

  const ch = $("#tchat");
  ch.scrollTop = ch.scrollHeight;
  $("#main").querySelectorAll("[data-voice]").forEach((el) => {
    if (el.dataset.voice) el.onclick = () => play(el.dataset.voice);
  });
  $("#tlist").onclick = talkList;
  if (done) {
    if (tk.score > talkBest(sc.id)) ls.set(`talk:best:${sc.id}`, String(tk.score));
    $("#tagain").onclick = () => { tk = null; renderTalk(); };
    $("#tback").onclick = talkList;
  } else {
    document.querySelectorAll(".treply").forEach((x) => { x.onclick = () => talkPick(+x.dataset.r); });
    $("#teng").onclick = () => { talkEnglish = !talkEnglish; talkDraw(); };
    $("#tskip").onclick = () => talkAnswer(null, 0, false);
    const inp = $("#ttype");
    inp.onkeydown = (e) => {
      if (e.key !== "Enter") return;
      const hit = b.replies.findIndex((r) => typedMatches(inp.value, r));
      if (hit >= 0) talkAnswer(hit, 2, true);
      else { tk.msg = "Not quite — check the reply and try again (tones optional)."; talkDraw(); $("#ttype").focus(); }
    };
  }
  talkReport();
}

function talkPlayLine() { const b = talkScene()?.beats[tk.at]; if (b) play(b.line); }
function talkPick(i) {
  const b = talkScene()?.beats[tk.at];
  if (!b || !b.replies[i]) return;
  tk.pick = i;
  tk.msg = "Now say it into your phone (Say it), or type it.";
  talkDraw();
  play(b.replies[i]);
}
function talkAnswer(i, level, typed) {
  const b = talkScene()?.beats[tk.at];
  if (!b) return;
  tk.said.push({ reply: i == null ? null : b.replies[i], level, typed });
  tk.score += level; tk.at++; tk.pick = null; tk.msg = "";
  talkDraw();
  setTimeout(talkPlayLine, 500);
}
function talkKey(e, k) {
  if (textOpen && k === "h") { e.preventDefault(); if (tx) { tx.hint = Math.min(3, tx.hint + 1); textDraw(); } return; }
  if (!tk || !talkScene()) return;
  if (k === "1" || k === "2") { e.preventDefault(); talkPick(+k - 1); }
  else if (k === "e") { talkEnglish = !talkEnglish; talkDraw(); }
  else if (k === "p") talkPlayLine();
  else if (e.key === "Enter" && !talkScene().beats[tk.at]) { tk = null; renderTalk(); }
}
function talkRemote(c) {
  if (gm && gm.running) { gameRemote(c); return; }
  if (!tk || !talkScene()?.beats[tk.at]) return;
  if (c.cmd === "grade" && (c.value === 1 || c.value === 2)) talkPick(c.value - 1);
  else if (c.cmd === "show") { talkEnglish = !talkEnglish; talkDraw(); }
  else if (c.cmd === "play") talkPlayLine();
  else if (c.cmd === "said" && tk.pick != null) {
    if (c.value >= 1) talkAnswer(tk.pick, c.value, false);
    else {
      tk.msg = c.text === "quiet" ? "Didn't catch that — a little louder, closer to the phone." : "Not quite yet. Listen again and retry.";
      talkDraw();
      play(talkScene().beats[tk.at].replies[tk.pick]);
    }
  }
}

// ---- Texting 微信 ----
function textAccepts(turn, typed) {
  const t = hanOnly(typed);
  return !!t && turn.accept.some((g) => g.every((w) => t.includes(hanOnly(w))));
}
function textThread() { return (textThreads || []).find((t) => t.id === textOpen); }

function textDraw() {
  const th = textThread();
  if (!tx || tx.id !== th.id) {
    tx = { id: th.id, turn: 0, lines: [], hint: 0, score: 0, nudge: "", shown: 0 };
    textArrive();
    return;
  }
  const t = th.turns[tx.turn], max = th.turns.length * 2;
  const bub = (l) => l.mine
    ? `<div class="bub me wechat"><div class="zh" style="font-size:20px">${esc(l.text)}</div>${l.hinted ? `<div class="tag">with a hint</div>` : ""}</div>`
    : `<div class="bub"><div class="who">${esc(th.avatar)} ${esc(th.contact)}</div>
        ${l.voice && !l.open
          ? `<button type="button" class="playbtn voicemsg" data-i="${l.i}" style="font-size:17px">${ico("volume")} 0:0${Math.min(9, Math.max(1, Math.round(l.text.length / 3)))}″</button>`
          : `<button type="button" class="playbtn" data-voice="${esc(l.v)}" style="font-size:22px">${esc(l.text)}</button>
             <div class="e">${tonePinyin(l.pinyin)} · ${esc(l.english)}</div>`}
      </div>`;

  const side = !t
    ? `<div style="text-align:center">
        <h2 style="margin:4px 0">★ ${tx.score} / ${max}</h2>
        <p class="muted">${tx.score >= max ? "No hints needed." : "Try again without hints for full stars."}</p>
        <div class="drow" style="justify-content:center">
          <button type="button" class="btn" id="xagain">Again · 再来</button>
          <button type="button" class="btn ghost" id="xback">Other chats</button>
        </div>
      </div>`
    : `<div class="tag">Reply in Chinese, then Enter</div>
       <input id="xin" class="ttype" placeholder="用中文回复…" autocomplete="off" aria-label="Your reply" style="font-size:20px">
       <p style="color:var(--coral);font-size:13px;margin:6px 0 0;min-height:1em">${esc(tx.nudge)}</p>
       ${tx.hint >= 1 ? `<div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:6px">${t.words.map((w) => `<button type="button" class="chipf xw">${esc(w)}</button>`).join("")}</div>` : ""}
       ${tx.hint >= 2 ? `<div style="margin-top:8px">${tonePinyin(t.examples[0].pinyin)}</div>` : ""}
       ${tx.hint >= 3 ? `<div class="muted" style="margin-top:4px">${esc(t.examples[0].hanzi)} · ${esc(t.examples[0].english)}</div>` : ""}
       ${tx.hint >= 1 && t.tip ? `<div class="ttip" style="margin-top:8px">Tip: ${esc(t.tip)}</div>` : ""}
       <div class="drow" style="margin-top:10px">
         <button type="button" class="btn ghost" id="xhint">Hint <kbd>H</kbd></button>
         <button type="button" class="btn ghost" id="xlook">${ico("search")} How do I say…</button>
       </div>
       <div id="lookbox"></div>`;

  $("#main").innerHTML = `<div class="talk">
    <div class="crumb" style="padding:0">
      <button type="button" class="btn ghost" id="tlist">← Talk</button>
      <span class="tag">${esc(th.contact)} · ${esc(th.title)}${tx.typing ? " · 对方正在输入…" : ""}</span>
      <span class="pill sun" style="margin-left:auto">★ ${tx.score}</span>
    </div>
    <div class="tstage">
      <div class="tchat glass" id="tchat">${tx.lines.map(bub).join("")}${tx.typing ? `<div class="bub"><div>…</div></div>` : ""}</div>
      <div class="tside glass">${side}</div>
    </div>
  </div>`;

  const ch = $("#tchat");
  ch.scrollTop = ch.scrollHeight;
  $("#tlist").onclick = talkList;
  $("#main").querySelectorAll("[data-voice]").forEach((el) => { if (el.dataset.voice) el.onclick = () => play(el.dataset.voice); });
  document.querySelectorAll(".voicemsg").forEach((el) => {
    el.onclick = () => { const l = tx.lines[+el.dataset.i]; l.open = true; play(l.v); textDraw(); };
  });
  if (!t) {
    if (tx.score > textBest(th.id)) ls.set(`text:best:${th.id}`, String(tx.score));
    $("#xagain").onclick = () => { tx = null; textDraw(); };
    $("#xback").onclick = talkList;
    return;
  }
  const inp = $("#xin");
  inp.focus();
  inp.onkeydown = (e) => {
    if (e.key !== "Enter" || e.isComposing) return;
    const v = inp.value;
    if (!v.trim()) return;
    if (textAccepts(t, v)) {
      tx.lines.push({ mine: true, text: v.trim(), hinted: tx.hint > 0 });
      tx.score += tx.hint ? 1 : 2; tx.turn++; tx.hint = 0; tx.nudge = "";
      textArrive();
    } else {
      tx.nudge = hanOnly(v) ? `Close! Try using: ${t.words[0]}` : "Switch your keyboard to Chinese and pick the characters.";
      textDraw();
    }
  };
  document.querySelectorAll(".xw").forEach((b) => { b.onclick = () => { inp.value += b.textContent; inp.focus(); }; });
  $("#xhint").onclick = () => { tx.hint = Math.min(3, tx.hint + 1); textDraw(); };
  $("#xlook").onclick = () => lookupPanel($("#lookbox"), (h) => { const i = $("#xin"); i.value += h; i.focus(); });
}

async function textArrive() {
  const th = textThread(), t = th.turns[tx.turn], me = tx;
  if (!t) return textDraw();
  for (const m of t.them) {
    me.typing = true;
    textDraw();
    await new Promise((ok) => setTimeout(ok, me.lines.length ? 900 : 400));
    if (tx !== me) return;
    me.typing = false;
    me.lines.push({ mine: false, text: m.hanzi, pinyin: m.pinyin, english: m.english, voice: m.voice, v: m.v, i: me.lines.length });
    if (m.voice) play(m.v);
  }
  textDraw();
}

// ---- Lookup ("How do I say…") ----
function lookupPanel(box, onUse) {
  box.innerHTML = `<div class="glass" style="padding:14px;margin-top:10px">
    <input id="lq" class="ttype" placeholder="Type English, e.g. are you home yet" autocomplete="off" aria-label="How do I say">
    <div id="lres" style="margin-top:10px"></div>
    <div class="tag" style="margin-top:8px">Dictionary: CC-CEDICT (mdbg.net), CC BY-SA 4.0</div>
  </div>`;
  const q = $("#lq");
  q.focus();
  let t = 0;
  q.oninput = () => {
    clearTimeout(t);
    t = setTimeout(async () => {
      const v = q.value.trim();
      if (!v) { $("#lres").innerHTML = ""; return; }
      const r = await api(`/api/lookup?q=${encodeURIComponent(v)}`).catch(() => null);
      if (!r || q.value.trim() !== v) return;
      const row = (x) => `<div class="treply" style="cursor:default">
        <div class="h">${esc(x.hanzi)}</div>
        <div class="p">${tonePinyin(x.pinyin)}</div>
        <div class="tag mono" style="color:var(--sun)">type: ${esc(x.keys)}</div>
        <div class="tag">${esc(x.english)}</div>
        <div class="drow">
          <button type="button" class="icon lplay" data-voice="${esc(x.voice)}" aria-label="Play ${esc(x.hanzi)}">${ico("volume")}</button>
          ${onUse ? `<button type="button" class="btn ghost luse" data-h="${esc(x.hanzi)}">Use it</button>` : ""}
        </div>
      </div>`;
      $("#lres").innerHTML =
        (r.phrases.length ? `<div class="tag">Phrases</div>${r.phrases.map(row).join("")}` : "") +
        (r.words.length ? `<div class="tag" style="margin-top:8px">Words</div>${r.words.map(row).join("")}` : "") +
        (!r.phrases.length && !r.words.length ? `<p class="muted">Nothing found. Try fewer words.</p>` : "") +
        (!r.hasDict ? `<p class="tag">(Word dictionary not included in this build; phrases still work.)</p>` : "");
      box.querySelectorAll(".lplay").forEach((b) => { b.onclick = () => play(b.dataset.voice); });
      box.querySelectorAll(".luse").forEach((b) => { b.onclick = () => onUse(b.dataset.h); });
    }, 250);
  };
}

// ---- Game mode (Web Worker clock + surgical DOM updates, zero innerHTML thrash) ----
let gm = null;
let gmOpts = (() => { try { return JSON.parse(ls.get("game:opts")) || null; } catch { return null; } })() ||
  { conv: true, calls: true, fn: false, english: true, wait: 7 };

const gclock = (() => {
  try {
    const w = new Worker(URL.createObjectURL(new Blob(["setInterval(() => postMessage(0), 250)"], { type: "text/javascript" })));
    const subs = new Set();
    w.onmessage = () => subs.forEach((f) => f());
    return { every(f) { subs.add(f); return () => subs.delete(f); } };
  } catch {
    return { every(f) { const t = setInterval(f, 250); return () => clearInterval(t); } };
  }
})();

const sleep = (ms) => new Promise((ok) => {
  let left = ms;
  const off = gclock.every(() => { left -= 250; if (left <= 0) { off(); ok(); } });
});

function gameStop() {
  if (gm) { gm.running = false; gm.onSaid?.(null); }
  gm = null;
  try { speechSynthesis.cancel(); } catch {}
}

function speakEn(text) {
  return new Promise((ok) => {
    try {
      const u = new SpeechSynthesisUtterance(text);
      const v = speechSynthesis.getVoices().find((x) => x.lang.startsWith("en") && x.localService);
      if (v) u.voice = v;
      u.lang = "en-US"; u.rate = 1.05;
      const t = setTimeout(ok, 6000);
      u.onend = () => { clearTimeout(t); ok(); };
      u.onerror = u.onend;
      speechSynthesis.speak(u);
    } catch { ok(); }
  });
}

function beep() {
  try {
    const c = new AudioContext(), o = c.createOscillator(), g = c.createGain();
    o.frequency.value = 880; g.gain.value = 0.06;
    o.connect(g); g.connect(c.destination);
    o.start(); o.stop(c.currentTime + 0.12);
  } catch {}
}

async function gameSetup() {
  gameStop();
  const o = gmOpts;
  $("#main").innerHTML = `<div class="talk" style="max-width:760px">
    <div class="crumb" style="padding:0"><button type="button" class="btn ghost" id="tlist">← Talk</button><span class="tag">Game mode · 边玩边练</span></div>
    <div class="glass" style="padding:24px">
      <h2 style="margin:0 0 6px">Practice while you play</h2>
      <p class="muted" style="margin:0 0 14px">Start it, then switch to your game. Lines play through your headset; on the beep, <b>hold Say it on your phone remote</b> to answer.</p>
      <label style="display:flex;align-items:center;gap:10px;margin:10px 0"><input type="checkbox" id="gconv" ${o.conv ? "checked" : ""}> Conversations (family, daily life, teammates)</label>
      <label style="display:flex;align-items:center;gap:10px;margin:10px 0"><input type="checkbox" id="gcalls" ${o.calls ? "checked" : ""}> CS callouts in Chinese</label>
      <label style="display:flex;align-items:center;gap:10px;margin:10px 0"><input type="checkbox" id="gfn" ${o.fn ? "checked" : ""}> Fortnite callouts in Chinese</label>
      <label style="display:flex;align-items:center;gap:10px;margin:10px 0"><input type="checkbox" id="geng" ${o.english ? "checked" : ""}> Speak English cues aloud (offline PC voice)</label>
      <label style="display:block;margin:14px 0 6px">Time to answer: <b id="gwv" class="mono">${o.wait}</b> s</label>
      <input type="range" id="gwait" min="4" max="12" value="${o.wait}" style="width:100%">
      <div style="margin-top:18px"><button type="button" class="btn" id="gstart">${ico("play")} Start</button></div>
    </div>
  </div>`;
  $("#tlist").onclick = talkList;
  $("#gwait").oninput = () => { $("#gwv").textContent = $("#gwait").value; };
  $("#gstart").onclick = async () => {
    gmOpts = { conv: $("#gconv").checked, calls: $("#gcalls").checked, fn: $("#gfn").checked, english: $("#geng").checked, wait: +$("#gwait").value };
    ls.set("game:opts", JSON.stringify(gmOpts));
    if (!gmOpts.conv && !gmOpts.calls && !gmOpts.fn) return toast("Pick conversations or callouts", true);
    const items = [];
    if (gmOpts.conv) (talkScenes || await api("/api/talk")).forEach((sc) => sc.beats.forEach((b) => items.push({ kind: "conv", who: b.who, line: b.line, answer: b.replies[0], scene: sc.title })));
    if (gmOpts.calls) { const calls = await api("/api/callouts"); for (let k = 0; k < 2; k++) calls.forEach((c) => items.push({ kind: "call", game: "CS", cue: c.english, answer: c })); }
    if (gmOpts.fn) { const calls = await api("/api/callouts?game=fortnite"); for (let k = 0; k < 2; k++) calls.forEach((c) => items.push({ kind: "call", game: "Fortnite", cue: c.english, answer: c })); }
    items.sort(() => Math.random() - 0.5);
    gm = { items, i: 0, running: true, paused: false, right: 0, done: 0, stage: "cue", heard: null, left: 0 };
    gameDraw();
    gameLoop(gm);
  };
}

function gameReport() {
  const it = gm && gm.items[gm.i % gm.items.length];
  if (!it) return;
  const cue = it.kind === "conv" ? `${it.who}: ${it.line.hanzi} · ${it.line.english}` : `${it.game || "Callout"}: ${it.cue}`;
  api("/api/state", {
    view: "game",
    english: gm.paused ? `Paused · ${cue}` : cue,
    hanzi: it.answer.hanzi,
    pinyin: it.answer.pinyin,
    shown: gm.stage === "answer",
    left: gm.left,
  }).catch(() => {});
}

function gameStageText() {
  if (!gm) return "";
  if (gm.paused) return "Paused";
  if (gm.stage === "answer") return `Your turn · ${gm.left}s`;
  if (gm.stage === "model") return "Listen";
  return "…";
}

function gameTickText() {
  const st = $("#gstage");
  if (st) st.textContent = gameStageText();
}

function gameDraw() {
  if (!gm || view !== "talk") return;
  const it = gm.items[gm.i % gm.items.length];
  const res = gm.heard ? ["Not quite", "Close", "Clear"][gm.heard.level] : "";
  $("#main").innerHTML = `<div class="talk" style="max-width:900px">
    <div class="crumb" style="padding:0">
      <button type="button" class="btn ghost" id="gback">${ico("stop")} Stop</button>
      <span class="tag mono">Game mode · ${gm.done} answered · ${gm.right} right</span>
      <button type="button" class="btn ghost" id="gpause" style="margin-left:auto">${gm.paused ? `${ico("play")} Resume` : `${ico("pause")} Pause`}</button>
      <button type="button" class="btn ghost" id="gskip">${ico("skip")} Skip</button>
    </div>
    <div class="glass" style="padding:40px;text-align:center">
      ${it.kind === "conv"
        ? `<div class="tag">${esc(it.scene)} · ${esc(it.who)}</div>
           <div class="zh" style="font-size:44px;margin:10px 0">${esc(it.line.hanzi)}</div>
           <div>${tonePinyin(it.line.pinyin)}</div><div class="muted">${esc(it.line.english)}</div>`
        : `<div class="tag">${esc(it.game || "Callout")} · Call it out in Chinese</div>
           <div style="font:600 40px var(--display);margin:14px 0">${esc(it.cue)}</div>`}
      <div id="gstage" style="margin-top:24px;font-size:22px;color:${gm.stage === "answer" ? "var(--sun)" : "var(--muted)"}">${esc(gameStageText())}</div>
      ${gm.heard ? `<div style="margin-top:8px;color:${gm.heard.level === 2 ? "var(--jade)" : gm.heard.level === 1 ? "var(--sun)" : "var(--coral)"}">${esc(res)}</div>` : ""}
      ${gm.stage === "model" ? `<div class="zh" style="font-size:30px;margin-top:14px;color:var(--sun)">${esc(it.answer.hanzi)}</div>
        <div>${tonePinyin(it.answer.pinyin)}</div><div class="tag">${esc(it.kind === "conv" ? it.answer.english : it.cue)}</div>` : ""}
    </div>
  </div>`;
  $("#gback").onclick = () => { gameStop(); talkList(); };
  $("#gpause").onclick = () => { gm.paused = !gm.paused; gameDraw(); gameReport(); };
  $("#gskip").onclick = () => { gm.skip = true; gm.onSaid?.(null); };
}

async function gameLoop(me) {
  while (gm === me && me.running) {
    if (me.paused) { await sleep(300); continue; }
    const it = me.items[me.i % me.items.length];
    me.stage = "cue"; me.heard = null; me.skip = false;
    gameDraw(); gameReport();
    if (it.kind === "conv") await playWait(it.line.voice);
    else if (gmOpts.english) await speakEn(it.cue);
    else await sleep(800);
    if (gm !== me) return;
    me.stage = "answer"; me.left = gmOpts.wait;
    gameDraw(); gameReport(); beep();
    const heardVal = await new Promise((ok) => {
      let ms = gmOpts.wait * 1000, done = false;
      let off = () => {};
      const finish = (v) => { if (!done) { done = true; off(); me.onSaid = null; ok(v); } };
      me.onSaid = finish;
      off = gclock.every(() => {
        if (gm !== me) return finish(null);
        if (me.paused) return;
        ms -= 250;
        const s = Math.ceil(ms / 1000);
        if (s !== me.left) { me.left = s; gameTickText(); gameReport(); }
        if (ms <= 0) finish(null);
      });
    });
    if (gm !== me) return;
    me.heard = heardVal;
    me.done++;
    if (heardVal && heardVal.level >= 1) me.right++;
    if (!me.skip) {
      me.stage = "model";
      gameDraw(); gameReport();
      await playWait(it.answer.voice);
      await sleep(1200);
    }
    me.i++;
  }
}

function gameRemote(c) {
  if (c.cmd === "said") gm.onSaid?.({ level: c.value, text: c.text });
  else if (c.cmd === "show") { gm.paused = !gm.paused; gameDraw(); gameReport(); }
  else if (c.cmd === "grade" && c.value === 4) { gm.skip = true; gm.onSaid?.(null); }
  else if (c.cmd === "play") {
    const it = gm.items[gm.i % gm.items.length];
    if (it.kind === "conv") play(it.line); else speakEn(it.cue);
  }
}

// ---- Typing sprint ----
function sprintStop() { if (sp) clearInterval(sp.timer); }
async function sprintDraw() {
  if (!sp || sp.done === undefined) {
    sp = { pool: await api("/api/sprint"), i: 0, chars: 0, lines: 0, left: 60, running: false, done: false, py: false };
  }
  const c = sp.pool[sp.i % Math.max(1, sp.pool.length)];
  const cpm = sp.chars;
  $("#main").innerHTML = `<div class="talk" style="max-width:760px">
    <div class="crumb" style="padding:0">
      <button type="button" class="btn ghost" id="tlist">← Talk</button>
      <span class="tag">Typing sprint · 打字</span>
      ${sp.running ? `<span class="pill ${sp.left <= 10 ? "" : "sun"}" id="sptime" style="margin-left:auto">${sp.left}s</span>` : ""}
    </div>
    <div class="glass" style="padding:30px;text-align:center">${sp.running && c
      ? `<div style="font:600 28px var(--display)">${esc(c.english)}</div>
         <div class="tag mono" style="margin:6px 0 16px">${sp.lines} lines · ${sp.chars} characters</div>
         <input id="spin" class="ttype" style="font-size:26px;text-align:center" placeholder="Type in Chinese" autocomplete="off" aria-label="Type in Chinese">
         <div class="drow" style="justify-content:center;margin-top:12px">
           <button type="button" class="btn ghost" id="spskip">Skip</button>
           <button type="button" class="btn ghost" id="sppy">${sp.py ? "Hide pinyin" : "Pinyin"}</button>
           <button type="button" class="icon" id="sphear" aria-label="Listen">${ico("volume")}</button>
         </div>
         ${sp.py ? `<div style="margin-top:10px">${tonePinyin(c.pinyin)}</div>` : ""}`
      : sp.done
        ? `<h2>${cpm} characters / min</h2>
           <p class="muted">${sp.lines} lines typed right${cpm > sp.bestBefore && sp.bestBefore ? " · new best!" : ""}</p>
           <button type="button" class="btn" id="spgo">Again · 再来</button>`
        : `<p>English appears; type it in Chinese with your pinyin keyboard. Advances automatically. 60 seconds.</p>
           ${sprintBest() ? `<p class="tag mono">Best: ${sprintBest()} chars/min</p>` : ""}
           <button type="button" class="btn" id="spgo">${ico("play")} Start · 开始</button>`}
    </div>
  </div>`;
  $("#tlist").onclick = talkList;
  if ($("#spgo")) $("#spgo").onclick = () => {
    sp = { pool: sp.pool.sort(() => Math.random() - 0.5), i: 0, chars: 0, lines: 0, left: 60, running: true, done: false, py: false, bestBefore: sprintBest() };
    sp.timer = setInterval(() => {
      sp.left--;
      const pill = $("#sptime");
      if (pill) pill.textContent = `${sp.left}s`;
      if (sp.left <= 0) {
        sprintStop(); sp.running = false; sp.done = true;
        if (sp.chars > sprintBest()) ls.set("sprint:best", String(sp.chars));
        if (view === "talk" && sprintOn) sprintDraw();
      }
    }, 1000);
    sprintDraw();
  };
  const inp = $("#spin");
  if (inp) {
    inp.focus();
    inp.oninput = () => {
      if (hanOnly(inp.value) && hanOnly(inp.value) === hanOnly(c.hanzi)) {
        sp.chars += hanOnly(c.hanzi).length; sp.lines++; sp.i++; sp.py = false;
        sprintDraw();
      }
    };
    $("#spskip").onclick = () => { sp.i++; sp.py = false; sprintDraw(); };
    $("#sppy").onclick = () => { sp.py = !sp.py; sprintDraw(); };
    $("#sphear").onclick = () => play(c);
  }
}
