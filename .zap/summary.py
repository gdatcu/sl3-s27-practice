"""Rezumat Markdown din raportul JSON al ZAP (pentru GitHub Step Summary)."""
import json
import sys

RISK = {"3": "🔴 High", "2": "🟠 Medium", "1": "🟡 Low", "0": "🔵 Informational"}

path, name = sys.argv[1], sys.argv[2]
try:
    data = json.load(open(path, encoding="utf-8"))
except FileNotFoundError:
    print(f"### ZAP {name}: raportul lipseste (vezi log-ul)")
    sys.exit(0)

alerts = [a for site in data.get("site", []) for a in site.get("alerts", [])]
alerts.sort(key=lambda a: -int(a.get("riskcode", 0)))
print(f"### ZAP {name}: {len(alerts)} tipuri de alerte")
print()
print("| Risc | Regula | ID | Instante |")
print("|---|---|---|---|")
for a in alerts:
    print(f"| {RISK.get(a.get('riskcode'), a.get('riskcode'))} | {a.get('alert')} | {a.get('pluginid')} | {a.get('count')} |")
