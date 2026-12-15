# SL3 – Sesiunea 27: live coding și security testing (hapifyMe + hapible)

Proiect folosit în **Curs 27 – Material auxiliar**: Capitolul 2 (live coding) și Capitolul 5 (bonus: security testing manual și automat cu OWASP ZAP).

| Ce | Unde |
|---|---|
| Live coding 1: extragerea numărului de comandă (split și Regex) | `src/test/java/ro/hapifyme/livecoding/OrderNumberTest.java` |
| Live coding 2: login negativ cu Selenium „raw” și cu Selenide | `QuickLoginTest.java`, `QuickLoginSelenideTest.java` |
| Teste de securitate (OWASP Top 10:2025) | `src/test/java/ro/qualiadept/security/` |
| Plan ZAP (scanare pasivă, scope `/hapifyme/`) + rezumatul raportului | `.zap/hapifyme-plan.yaml`, `.zap/summary.py` (`.zap/rules.tsv` pentru `zap-baseline.py` local) |
| CI: teste, bug-uri cunoscute, injecție, ZAP baseline, ZAP API scan (la cerere) | `.github/workflows/security.yml` |

## Rezultate (GitHub Actions, 15 decembrie 2026)

| Job | Rezultat |
|---|---|
| `tests` | ✅ 21 de teste |
| `known-bugs` | ❌ 9 bug-uri reale pe hapifyMe (pică intenționat), 1 test sărit fără `HAPIFY_USER` |
| `injection` | ✅ 7 teste (job separat: protecția hostingului poate refuza conexiunile după prea multe request-uri suspecte) |
| `zap-baseline` | ✅ plan pasiv limitat la `/hapifyme/` (0 adrese în afara scope-ului): 19 tipuri de alerte, 0 High |

## Cheatsheet

- 🌍 **Online (pentru cursanți):** https://gdatcu.github.io/sl3-s27-practice/
- Markdown: [docs/CHEATSHEET.md](docs/CHEATSHEET.md)

## Rulare locală

```bash
# toate testele (fără bug-urile cunoscute)
mvn clean test

# doar bug-urile cunoscute (pică intenționat)
mvn test -Dgroups=known-bugs -DexcludedGroups=none

# doar testele de injecție
mvn test -Dgroups=injection -DexcludedGroups=none
```

Variabile de mediu (GitHub Secrets în CI, **niciodată în cod**):
- `HAPIBLE_PASS` – parola conturilor de curs hapible (lipsă → testele cu login sunt SKIPPED);
- `HAPIFY_USER` – un email de cont hapifyMe existent (pentru testul de user enumeration).

## Ce testăm pe fiecare aplicație

- **hapible**: controlul accesului (roluri, IDOR, token modificat) și autentificarea (mesaj identic, 429 după 5 încercări).
- **hapifyMe**: configurarea (header-e, listare directoare, fișiere publice), tratarea erorilor și scanarea OWASP ZAP.

## OWASP ZAP local (Docker)

```bash
mkdir -p zap-out
docker run --rm -v "$(pwd)/zap-out:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py -t https://apps.qualiadept.eu/hapifyme/login_register.php -m 1 -r report.html -J report.json -I
```

Plan cu scope fix (același ca în CI):

```bash
mkdir -p zap-out && cp .zap/hapifyme-plan.yaml zap-out/plan.yaml
docker run --rm -v "$(pwd)/zap-out:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable zap.sh -cmd -autorun /zap/wrk/plan.yaml
```

`zap-baseline.py` urmează linkurile și în afara aplicației țintă: folosește-l pe Juice Shop, local; pe serverul comun folosește planul.

## Etică

Scanăm doar aplicațiile de curs. Pe serverul comun rulăm **numai scanare pasivă** (baseline) și API scan în safe mode (`-S`), la cerere.
Scanarea activă (`zap-full-scan.py`) se rulează doar pe o copie locală, de exemplu OWASP Juice Shop.
