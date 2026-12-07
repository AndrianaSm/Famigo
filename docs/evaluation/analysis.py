"""Reproduce the results of the Famigo controlled evaluation.

Usage:  python3 analysis.py [path/to/famigo_all_participants.csv]

Reads the anonymised export (one row per child per condition), compares
condition A (Weekly Family Meeting) with condition B (simple assignment) for
each child, and prints the table reported in the paper. Only the Python
standard library is needed.

Test: two-tailed paired-samples t-test (within-group design, df = n - 1).
For the yes/no extra task, yes = 1 and no = 0. With six children all
results are exploratory.
"""

import csv
import math
import statistics
import sys
from pathlib import Path

RATINGS = [
    ("r_enjoyed", "Q1 Enjoyed planning"),
    ("r_opinion_counted", "Q2 Opinion counted"),
    ("r_own_tasks", "Q3 Own tasks"),
    ("r_want_to_do", "Q4 Want to do tasks"),
    ("r_app_easy", "Q5 App was easy"),
]


def _betacf(a, b, x):
    """Continued fraction for the regularised incomplete beta function."""
    tiny = 1e-30
    qab, qap, qam = a + b, a + 1, a - 1
    c, d = 1.0, 1 - qab * x / qap
    d = 1 / (d if abs(d) > tiny else tiny)
    h = d
    for m in range(1, 300):
        m2 = 2 * m
        aa = m * (b - m) * x / ((qam + m2) * (a + m2))
        d = 1 / ((1 + aa * d) if abs(1 + aa * d) > tiny else tiny)
        c = 1 + aa / c
        h *= d * c
        aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2))
        d = 1 / ((1 + aa * d) if abs(1 + aa * d) > tiny else tiny)
        c = 1 + aa / c
        h *= d * c
        if abs(d * c - 1) < 1e-12:
            break
    return h


def _ibeta(a, b, x):
    if x <= 0:
        return 0.0
    if x >= 1:
        return 1.0
    front = math.exp(math.lgamma(a + b) - math.lgamma(a) - math.lgamma(b) + a * math.log(x) + b * math.log(1 - x))
    if x < (a + 1) / (a + b + 2):
        return front * _betacf(a, b, x) / a
    return 1 - front * _betacf(b, a, 1 - x) / b


def paired_t(a, b):
    """Two-tailed paired-samples t-test. Returns (t, df, p)."""
    diffs = [x - y for x, y in zip(a, b)]
    n = len(diffs)
    mean, sd = statistics.mean(diffs), statistics.stdev(diffs)
    df = n - 1
    if sd == 0:
        return 0.0, df, 1.0 if mean == 0 else 0.0
    t = mean / (sd / math.sqrt(n))
    return t, df, _ibeta(df / 2, 0.5, df / (df + t * t))


def main():
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(__file__).parent / "data" / "famigo_all_participants.csv"
    with open(path, encoding="utf-8-sig") as f:
        rows = list(csv.DictReader(f))
    by = {(r["participant"], r["condition"]): r for r in rows}
    kids = sorted({r["participant"] for r in rows})

    def values(col, cond):
        return [float(by[(p, cond)][col]) for p in kids]

    def line(label, a, b, test=None):
        t = p = "–"
        if test:
            t, df, p = f"{test[0]:.2f}", test[1], f"{test[2]:.3f}"
        print(f"| {label:<26} | {a:>9} | {b:>12} | {t:>6} | {p:>5} |")

    print(f"Children: {len(kids)} ({', '.join(kids)}), sessions: {len(rows)}")
    print(f"Paired-samples t-test, two-tailed, df = {len(kids) - 1}\n")
    print(f"| {'Measure':<26} | {'A Meeting':>9} | {'B Assignment':>12} | {'t':>6} | {'p':>5} |")
    print(f"|{'-' * 28}|{'-' * 11}|{'-' * 14}|{'-' * 8}|{'-' * 7}|")

    for col, label in [("done_of_8", "Tasks completed (of 8)"), ("recall_0_4", "Tasks recalled (of 4)")]:
        a, b = values(col, "A"), values(col, "B")
        line(label, f"{statistics.mean(a):.2f}", f"{statistics.mean(b):.2f}", paired_t(a, b))

    ea = [float(by[(p, "A")]["extra_task"] == "yes") for p in kids]
    eb = [float(by[(p, "B")]["extra_task"] == "yes") for p in kids]
    line("Extra task accepted (of 6)", f"{sum(ea):.0f}", f"{sum(eb):.0f}", paired_t(ea, eb))

    combined = {"A": [0.0] * len(kids), "B": [0.0] * len(kids)}
    for col, label in RATINGS:
        a, b = values(col, "A"), values(col, "B")
        for i in range(len(kids)):
            combined["A"][i] += a[i] / len(RATINGS)
            combined["B"][i] += b[i] / len(RATINGS)
        line(label, f"{statistics.mean(a):.2f}", f"{statistics.mean(b):.2f}", paired_t(a, b))
    ca, cb = combined["A"], combined["B"]
    line("Mean Q1-Q5 (post-hoc)", f"{statistics.mean(ca):.2f}", f"{statistics.mean(cb):.2f}", paired_t(ca, cb))

    print("\nPer child, mean of Q1-Q5 (A vs B):")
    for p, a, b in zip(kids, ca, cb):
        print(f"  {p}: {a:.1f} vs {b:.1f}  ({a - b:+.1f})")

    full = sum(float(r["done_of_8"]) == 8 for r in rows)
    untouched = {c: sum(float(by[(p, c)]["untouched"]) for p in kids) for c in "AB"}
    first = sum(r["extra_task"] == "yes" for r in rows if r["position"] == "1")
    second = sum(r["extra_task"] == "yes" for r in rows if r["position"] == "2")
    recall = {pos: statistics.mean(float(r["recall_0_4"]) for r in rows if r["position"] == pos) for pos in "12"}
    plan = {c: statistics.mean(values("planning_s", c)) for c in "AB"}
    print(f"\nSessions with all 8 tasks done: {full} of {len(rows)}")
    print(f"Untouched tasks: A {untouched['A']:.0f}, B {untouched['B']:.0f}")
    print(f"Extra task accepted by round: first {first} of {len(kids)}, second {second} of {len(kids)}")
    print(f"Tasks recalled by round: first {recall['1']:.2f}, second {recall['2']:.2f}")
    print(f"Mean planning time: A {plan['A']:.0f} s, B {plan['B']:.0f} s")


if __name__ == "__main__":
    main()
