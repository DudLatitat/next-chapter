"""
Mine your real conversations: what is actually said between you two, and how much of it you know.

    pip install jieba
    python3 tools/audit/mine_chats.py CHATS.txt --her "她的微信名" --me "Your name" \
        [--known BACKUP.json] [--subtlex SUBTLEX-CH-WF.txt] > ~/nextchapter-private/chats.md

CHATS.txt: your own WeChat messages as plain text. Easiest ways to get it:
  * WeChat on a computer: select messages -> copy -> paste into a .txt file, or
  * phone: long-press -> Multi-select -> Forward -> "Combine and forward" to File Transfer,
    open it on the computer and copy the text.
Lines like "Name 2026/11/30 21:05" (WeChat's copy format) or "Name: message" are understood;
other lines are treated as a message from the last speaker.

PRIVATE: your chats, the backup and the report stay on your computer. Never put them in the repo
(the repo ignores private/ and *.chat.txt, but keep them outside it).
SUBTLEX-CH word frequencies (Cai & Brysbaert 2010, film/TV subtitles) are optional; without them
the coverage section only compares against what you already know.
"""
import argparse, collections, json, re, sys

HEADER_WECHAT = re.compile(r"^(?P<name>.+?)\s+\d{4}[/-]\d{1,2}[/-]\d{1,2}\s+\d{1,2}:\d{2}(:\d{2})?\s*$")
HEADER_COLON = re.compile(r"^(?P<name>[^:：]{1,30})[:：]\s*(?P<msg>.+)$")
QUESTION = re.compile(r"[?？]|吗|呢|什么|怎么|哪|几|多少|为什么|谁|是不是|有没有|好不好|要不要")

def han(s):
    return "".join(c for c in s if "一" <= c <= "鿿")

def parse(lines, names):
    """Yields (speaker, message). Speaker is a name from `names` or '?'."""
    speaker = "?"
    for raw in lines:
        line = raw.strip()
        if not line:
            continue
        m = HEADER_WECHAT.match(line)
        if m:
            speaker = m.group("name").strip()
            continue
        m = HEADER_COLON.match(line)
        if m and m.group("name").strip() in names:
            yield m.group("name").strip(), m.group("msg").strip()
            continue
        yield speaker, line

def load_subtlex(path):
    """Word -> rank (1 = most frequent). Accepts the SUBTLEX-CH-WF text file (tab separated)."""
    for enc in ("utf-8", "gb18030"):
        try:
            with open(path, encoding=enc) as f:
                rows = []
                for line in f:
                    parts = line.rstrip("\n").split("\t")
                    if len(parts) >= 2 and han(parts[0]) == parts[0] and parts[1].replace(",", "").isdigit():
                        rows.append((parts[0], int(parts[1].replace(",", ""))))
                rows.sort(key=lambda r: -r[1])
                return {w: i + 1 for i, (w, _) in enumerate(rows)}
        except UnicodeDecodeError:
            continue
    return {}

def known_from_backup(path, seg):
    """Words in the phrases you've reviewed at least twice (and every character in them)."""
    with open(path, encoding="utf-8") as f:
        s = json.load(f)
    words, chars = set(), set()
    for c in s.get("cards", []):
        if c.get("firstSeen") is None or c.get("reps", 0) < 2:
            continue
        h = han(c.get("hanzi", ""))
        chars.update(h)
        words.update(w for w in seg(h) if han(w))
    return words, chars

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("chats", nargs="+")
    ap.add_argument("--her", required=True)
    ap.add_argument("--me", required=True)
    ap.add_argument("--known")
    ap.add_argument("--subtlex")
    ap.add_argument("--top", type=int, default=60)
    a = ap.parse_args()
    import jieba
    jieba.setLogLevel(60)
    seg = lambda t: [w for w in jieba.lcut(t) if han(w)]

    lines = []
    for p in a.chats:
        with open(p, encoding="utf-8", errors="replace") as f:
            lines += f.readlines()
    msgs = [(sp, m) for sp, m in parse(lines, {a.her, a.me}) if han(m)]
    hers = [m for sp, m in msgs if sp == a.her]
    mine = [m for sp, m in msgs if sp == a.me]
    print(f"# What we actually say\n\n{len(msgs)} messages with Chinese: {len(hers)} from her, {len(mine)} from you, {len(msgs) - len(hers) - len(mine)} unattributed.\n")

    def freq(texts):
        words, bi, tri = collections.Counter(), collections.Counter(), collections.Counter()
        for t in texts:
            ws = seg(t)
            words.update(ws)
            bi.update("".join(ws[i:i + 2]) for i in range(len(ws) - 1))
            tri.update("".join(ws[i:i + 3]) for i in range(len(ws) - 2))
        return words, bi, tri

    hw, hb, ht = freq(hers)
    total = sum(hw.values())
    print("## Her most frequent words\n")
    print(", ".join(f"{w} {n}" for w, n in hw.most_common(a.top)))
    print("\n## Her most frequent chunks (2–3 words together)\n")
    chunks = [(c, n) for c, n in (hb + ht).most_common(a.top * 2) if n >= 2][: a.top]
    print(", ".join(f"{c} {n}" for c, n in chunks))
    # Split messages into sentences, keep the ones that ask something.
    sentences = [x.strip() for m in hers for x in re.findall(r"[^。！!？?\n]+[？?]?", m)]
    qs = collections.Counter(re.sub(r"\s+", "", x) for x in sentences if han(x) and QUESTION.search(x) and len(han(x)) <= 20)
    print("\n## Questions she asks most\n")
    for q, n in qs.most_common(30):
        print(f"- {q}  ×{n}")
    mw, _, _ = freq(mine)
    print("\n## Your most frequent words\n")
    print(", ".join(f"{w} {n}" for w, n in mw.most_common(a.top)))

    print("\n## Coverage: how much of what she writes you'd understand\n")
    if a.known:
        kw, kc = known_from_backup(a.known, seg)
        cov_w = sum(n for w, n in hw.items() if w in kw)
        cov_c = sum(n for w, n in hw.items() if all(ch in kc for ch in w))
        print(f"- Words you know (from phrases reviewed 2+ times): {len(kw)}")
        print(f"- Her running words you know: {100 * cov_w / max(1, total):.0f}% (by characters you know: {100 * cov_c / max(1, total):.0f}%)")
        print("- Comfortable understanding needs about 95–98% known words; below ~90% most messages have gaps.")
        gaps = [(w, n) for w, n in hw.most_common() if w not in kw][:40]
        print("\n### Her frequent words you don't know yet (learn these first)\n")
        print(", ".join(f"{w} {n}" for w, n in gaps))
    if a.subtlex:
        rank = load_subtlex(a.subtlex)
        if rank:
            print("\n### Her words vs. spoken-Chinese frequency (SUBTLEX-CH)\n")
            for cut in (500, 1000, 2000, 5000):
                c = sum(n for w, n in hw.items() if rank.get(w, 10 ** 9) <= cut)
                print(f"- Top {cut} words cover {100 * c / max(1, total):.0f}% of what she writes")
            rare = [(w, n) for w, n in hw.most_common() if rank.get(w, 10 ** 9) > 5000][:25]
            print("\n### Her words outside the top 5,000 (personal or Sichuan flavour)\n")
            print(", ".join(f"{w} {n}" for w, n in rare))

if __name__ == "__main__":
    main()
