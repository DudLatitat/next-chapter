"""Collects character anatomy (parts, what each part contributes) for every character the app uses,
plus the parts themselves, into app/src/main/assets/anatomy.json.

Data: Make Me a Hanzi dictionary.txt (github.com/skishore/makemeahanzi), Arphic Public License.
Usage: python3 tools/make_anatomy.py <path to dictionary.txt>
Output: {"好": {"d": definition, "p": "hǎo", "i": "⿰女子", "t": "ideographic", "h": hint, "s": semantic, "f": phonetic}}
"""
import json, pathlib, sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "app/src/main/java/com/dudlatitat/nextchapter/data"
OUT = ROOT / "app/src/main/assets/anatomy.json"

def is_cjk(c):
    return "一" <= c <= "鿿" or "㐀" <= c <= "䶿" or "⺀" <= c <= "⿕"

def used_chars():
    found = set()
    for f in SRC.glob("*.kt"):
        found.update(c for c in f.read_text(encoding="utf-8") if "一" <= c <= "鿿")
    return found

def parts(ids):
    return [c for c in ids if is_cjk(c) and not ("⿰" <= c <= "⿻")]

def main(path):
    dic = {}
    for line in pathlib.Path(path).read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line:
            d = json.loads(line)
            dic[d["character"]] = d
    wanted = used_chars()
    for c in list(wanted):
        if c in dic:
            wanted.update(parts(dic[c].get("decomposition", "")))
    data = {}
    for c in sorted(wanted):
        d = dic.get(c)
        if not d:
            continue
        ety = d.get("etymology") or {}
        data[c] = {
            "d": d.get("definition") or "",
            "p": ", ".join(d.get("pinyin") or []),
            "i": d.get("decomposition") or "",
            "t": ety.get("type") or "",
            "h": (ety.get("hint") or "").replace("\u00a0", " "),
            "s": ety.get("semantic") or "",
            "f": ety.get("phonetic") or "",
        }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"{len(data)} characters, {OUT.stat().st_size // 1024} KB")

main(sys.argv[1])
