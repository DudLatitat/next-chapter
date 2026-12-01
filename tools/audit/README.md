# Audit tools (run on your own computer)

Evidence for the course design, from your own data. Everything here reads personal files:
keep the inputs and the reports **outside this repo** (for example `~/nextchapter-private/`).

| Script | Input | Answers |
|---|---|---|
| `retention.py` | backup JSON (+ voice log JSON) | load, consistency, what sticks by deck / length / age, most-forgotten cards, recall by review type and by days since last seen (build 1.126+), tone confusions, Spot mix-ups, placement scores |
| `mine_chats.py` | your exported WeChat text, `--her`, `--me` (+ `--known` backup, `--subtlex` frequency list) | her most frequent words, chunks and questions, yours, and how much of what she writes you'd understand |

Setup: `pip install jieba`. SUBTLEX-CH word frequencies (Cai & Brysbaert, 2010) are optional.

When the review log has 400+ real recall checks, FSRS parameters can be fitted to your memory
with the open-source FSRS optimizer (`pip install fsrs-optimizer`), using the `reviewLog`
events (card id, day, grade) from the backup.
