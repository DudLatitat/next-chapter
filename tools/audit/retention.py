"""
Retention audit: why phrases do or don't stick, measured from your own data.

    python3 tools/audit/retention.py BACKUP.json [VOICE_LOG.json] > ~/nextchapter-private/retention.md

BACKUP.json = Settings -> Backup -> Save. VOICE_LOG.json = Settings -> Speaking check -> Export.
Both are personal: keep them (and the report) out of the repo. Nothing leaves your computer.

What it can measure depends on what the app has recorded:
  * every card: times reviewed (reps), times forgotten (lapses), current interval, deck, length
  * from build 1.126: every review (day, how: read/say/listen/quiet/talk, grade, days since last)
  * the voice log: expected vs heard tone per character (last 100 speaking attempts)
"""
import json, sys, collections, datetime, math

def load(p):
    with open(p, encoding="utf-8") as f:
        return json.load(f)

def han(s):
    return "".join(c for c in s if "一" <= c <= "鿿")

def pct(a, b):
    return f"{100 * a / b:.0f}%" if b else "–"

def length_bin(n):
    return "1" if n <= 1 else "2" if n == 2 else "3-4" if n <= 4 else "5-7" if n <= 7 else "8+"

def table(rows, head):
    out = ["| " + " | ".join(head) + " |", "|" + "---|" * len(head)]
    out += ["| " + " | ".join(str(c) for c in r) + " |" for r in rows]
    return "\n".join(out)

def card_stats(cards, key):
    g = collections.defaultdict(list)
    for c in cards:
        g[key(c)].append(c)
    rows = []
    for k, cs in sorted(g.items(), key=lambda kv: -len(kv[1])):
        # reps counts successful reviews only; forgetting is counted in lapses.
        lapses = sum(c.get("lapses", 0) for c in cs)
        reps = sum(c.get("reps", 0) for c in cs) + lapses
        leech = sum(1 for c in cs if c.get("lapses", 0) >= 3)
        stuck = sum(1 for c in cs if c.get("interval", 0) >= 21)
        rows.append((k, len(cs), reps, pct(lapses, reps), pct(leech, len(cs)), pct(stuck, len(cs))))
    return rows

def main():
    s = load(sys.argv[1])
    vlog = load(sys.argv[2]) if len(sys.argv) > 2 else None
    cards = s.get("cards", [])
    seen = [c for c in cards if c.get("firstSeen") is not None]
    today = max([c.get("last") or 0 for c in seen] + [0])
    print(f"# Retention audit\n\nData up to day {today} ({datetime.date.fromordinal(719163 + today) if today else '?'}).\n")

    # ---- load and consistency ----
    days = s.get("days", {})
    active = sorted(int(d) for d, v in days.items() if (v.get("reviews", 0) or 0) > 0)
    first_seen = collections.Counter(c["firstSeen"] for c in seen)
    print("## 1. Load and consistency\n")
    print(f"- Cards: {len(cards)} total, {len(seen)} started, {len(cards) - len(seen)} never seen.")
    if active:
        span = active[-1] - active[0] + 1
        print(f"- Practice days: {len(active)} of the {span} days since you started ({pct(len(active), span)}).")
        last30 = [d for d in active if d > today - 30]
        print(f"- Last 30 days: {len(last30)} practice days.")
        revs = [days[str(d)].get("reviews", 0) for d in active]
        print(f"- Reviews per practice day: median {sorted(revs)[len(revs) // 2]}, max {max(revs)}.")
    if first_seen:
        intro_days = sorted(first_seen)
        print(f"- New cards per day they were introduced: median {sorted(first_seen.values())[len(first_seen) // 2]}, max {max(first_seen.values())}, on {len(intro_days)} days.")
        print(f"- New cards in the last 30 days: {sum(v for d, v in first_seen.items() if d > today - 30)}.")
    print()

    # ---- per-card outcomes ----
    print("## 2. What stuck (per card, all time)\n")
    print("lapse rate = forgotten / all reviews (remembered + forgotten) · leeches = forgotten 3+ times · stuck = interval 21+ days\n")
    print("### By deck\n")
    print(table(card_stats(seen, lambda c: c.get("deck", "?")), ["deck", "cards", "reviews", "lapse rate", "leeches", "stuck"]))
    print("\n### By length (characters)\n")
    print(table(card_stats(seen, lambda c: length_bin(len(han(c.get("hanzi", ""))))), ["length", "cards", "reviews", "lapse rate", "leeches", "stuck"]))
    print("\n### By age (when introduced)\n")
    print(table(card_stats(seen, lambda c: "last 30 days" if c["firstSeen"] > today - 30 else "30-90 days" if c["firstSeen"] > today - 90 else "older"), ["introduced", "cards", "reviews", "lapse rate", "leeches", "stuck"]))
    leeches = sorted(seen, key=lambda c: -c.get("lapses", 0))[:15]
    print("\n### Your 15 most-forgotten cards\n")
    print(table([(c.get("hanzi"), c.get("english", "")[:40], c.get("deck"), c.get("lapses", 0), c.get("reps", 0) + c.get("lapses", 0)) for c in leeches if c.get("lapses", 0) > 0], ["phrase", "meaning", "deck", "lapses", "reviews"]))
    print()

    # ---- review log (build 1.126+) ----
    log = s.get("reviewLog", [])
    print("## 3. Review by review (from build 1.126)\n")
    if not log:
        print("No review log yet: it starts recording in build 1.126. Re-run this after ~2 weeks of practice.\n")
    else:
        graded = [e for e in log if e.get("how") != "talk" and e.get("gap", -1) > 0]
        def recall_rows(key, order=None):
            g = collections.defaultdict(lambda: [0, 0])
            for e in graded:
                g[key(e)][0] += 1
                g[key(e)][1] += 1 if e.get("g", 0) >= 1 else 0
            keys = [k for k in (order or sorted(g, key=str)) if k in g]
            return [(k, g[k][0], pct(g[k][1], g[k][0])) for k in keys]
        print(f"{len(log)} events; {len(graded)} were real recall checks (seen before).\n")
        print("### Recall by how you reviewed\n")
        print(table(recall_rows(lambda e: e.get("how")), ["how", "reviews", "remembered"]))
        print("\n### Forgetting curve: recall by days since last seen\n")
        gb = lambda g: "1" if g <= 1 else "2-3" if g <= 3 else "4-7" if g <= 7 else "8-21" if g <= 21 else "22+"
        print(table(recall_rows(lambda e: gb(e.get("gap", 0)), ["1", "2-3", "4-7", "8-21", "22+"]), ["days since", "reviews", "remembered"]))
        talk = [e for e in log if e.get("how") == "talk"]
        if talk:
            print(f"\n### Conversation answers\n\n{len(talk)} spoken answers, {pct(sum(1 for e in talk if e.get('g', 0) >= 2), len(talk))} right.")
        if len(graded) >= 400:
            print("\nEnough reviews to fit FSRS parameters: run the FSRS optimizer on these events (see tools/audit/README.md).")
        print()

    # ---- tones ----
    print("## 4. Tones (voice log)\n")
    attempts = vlog if isinstance(vlog, list) else (vlog or {}).get("attempts", []) if isinstance(vlog, dict) else []
    m = collections.Counter()
    for a in attempts:
        for exp, acc, guess in zip(a.get("expected", []), a.get("accepted", []) or [[]] * 99, a.get("guessTone", [])):
            if guess is None or exp == 5:
                continue
            ok = guess in (acc or [exp])
            m[(exp, exp if ok else guess)] += 1
    if not m:
        print("No voice log (or no judged tones). Export it from Settings -> Speaking check.\n")
    else:
        rows = []
        for t in (1, 2, 3, 4):
            n = sum(v for (e, _), v in m.items() if e == t)
            rows.append((f"tone {t}", n, *[pct(m[(t, h)], n) for h in (1, 2, 3, 4)]))
        print("Rows: the tone you should say. Columns: what the pitch check heard.\n")
        print(table(rows, ["target", "n", "heard 1", "heard 2", "heard 3", "heard 4"]))
        print()

    # ---- characters, path, placement ----
    print("## 5. Look-alikes, path, placement\n")
    mix = sorted(s.get("lookAlikeMisses", {}).items(), key=lambda kv: -kv[1])[:10]
    print("- Spot mix-ups: " + (", ".join(f"{k} ×{v}" for k, v in mix) if mix else "none yet"))
    pd = s.get("pathDone", {})
    print(f"- Path packs done: {len(pd)}" + (f" ({', '.join(sorted(pd, key=pd.get))})" if pd else ""))
    for p in s.get("placements", []):
        total = sum(p.get("scores", {}).values())
        print(f"- Placement day {p.get('day')}: {total}/80, free speech {p.get('freeChars', 0)} characters in {p.get('freeVoiced', 0)} s")
    print()

if __name__ == "__main__":
    main()
