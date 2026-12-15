"""Rezumat Markdown din raportul JSON al ZAP (pentru GitHub Step Summary).

Utilizare: python3 summary.py report.json "nume" [prefix]
Cu prefix, numara doar instantele de sub acea adresa (scope-ul nostru). Raportul JSON al ZAP
contine TOT ce a gasit spider-ul; regula OUTOFSCOPE din rules.tsv filtreaza doar lista din consola.
"""
import json
import sys

RISK = {"3": "🔴 High", "2": "🟠 Medium", "1": "🟡 Low", "0": "🔵 Informational"}

path, name = sys.argv[1], sys.argv[2]
prefix = sys.argv[3] if len(sys.argv) > 3 else ""
try:
    data = json.load(open(path, encoding="utf-8"))
except FileNotFoundError:
    print(f"### ZAP {name}: raportul lipseste (vezi log-ul)")
    sys.exit(0)

rows = []
for site in data.get("site", []):
    for a in site.get("alerts", []):
        inst = [i for i in a.get("instances", []) if i.get("uri", "").startswith(prefix)]
        if inst:
            rows.append((int(a.get("riskcode", 0)), a.get("alert"), a.get("pluginid"), len(inst), inst[0].get("uri")))
rows.sort(key=lambda r: (-r[0], r[1]))
print(f"### ZAP {name}: {len(rows)} tipuri de alerte" + (f" sub `{prefix}`" if prefix else ""))
print()
print("| Risc | Regula | ID | Instante | Exemplu |")
print("|---|---|---|---|---|")
for risk, alert, pid, n, uri in rows:
    print(f"| {RISK.get(str(risk), risk)} | {alert} | {pid} | {n} | {uri} |")
