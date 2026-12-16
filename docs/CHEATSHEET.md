# Cheatsheet – Sesiunea 27

Live coding pe hapifyMe și security testing (curl, OWASP ZAP, REST Assured). Coloana „Unde” trimite la secțiunea din *Curs 27 – Material auxiliar*.

Versiunea HTML (cu butoane de copiere): https://gdatcu.github.io/sl3-s27-practice/

> **Etică:** doar aplicațiile de curs sau Juice Shop local; pe serverul comun doar scanare pasivă, cu scope fix.

## C.1 Maven: rularea testelor

| Comandă | Ce face | Unde |
|---|---|---|
| `mvn clean test` | Rulează testele normale (live coding + securitate). Fără grupurile `known-bugs` și `injection`. | 5.6 |
| `mvn test -Dgroups=known-bugs -DexcludedGroups=none` | Doar bug-urile cunoscute: pică intenționat, fiecare eșec dovedește un bug pe hapifyMe. | 5.6 |
| `mvn test -Dgroups=injection -DexcludedGroups=none` | Doar testele de injecție (SQL, XSS), rulate separat de cele de brute-force. | 5.6 |
| `mvn test -Dtest=QuickLoginTest -Dheadless=true` | Un singur test, cu Chrome fără fereastră (Selenium „raw”). | 2.3 |
| `mvn test -Dtest=QuickLoginSelenideTest -Dselenide.headless=true` | Același test în Selenide, headless. | 2.7 |
| `export HAPIBLE_PASS='PAROLA'` | Parola conturilor de curs hapible (Git Bash). În PowerShell: `$env:HAPIBLE_PASS='PAROLA'`. Fără ea, testele cu login sunt SKIPPED. | 5.6 |

> Parolele nu se scriu niciodată în cod: în CI vin din GitHub Secrets (`HAPIBLE_PASS`, `HAPIFY_USER`).

## C.2 Verificări manuale cu curl

| Comandă | Ce verifici | Unde |
|---|---|---|
| `curl -I https://apps.qualiadept.eu/hapifyme/login_register.php` | Header-ele de securitate și cookie-ul `PHPSESSID` (HttpOnly, Secure, SameSite) pe hapifyMe. | 5.3 |
| `curl -sI "https://apps.qualiadept.eu/hapible/api/jobs?per_page=1"` | Același lucru pe hapible: aici `X-Frame-Options`, CSP și `nosniff` există. | 5.3 |
| `curl -s -o /dev/null -w "%{http_code}\n" https://apps.qualiadept.eu/hapifyme/api/` | Doar status code-ul: 200 înseamnă listare de directoare activă, 403/404 e corect. | 5.5 |
| `curl -s -X POST https://apps.qualiadept.eu/hapifyme/api/v1/auth/login -H "Content-Type: application/json" -d '{"log_email":"nu.exista@example.com","log_password":"Gresit123"}'` | Mesajul pentru un email inexistent. Compară-l cu cel pentru o parolă greșită pe un cont existent (user enumeration). | 5.3 |
| `curl -s -X POST https://apps.qualiadept.eu/hapifyme/api/v1/auth/login -H "Content-Type: application/json" -d '{"log_email":"x",'` | JSON trunchiat: azi dă 500 cu pagina HTML a serverului (A10). | 5.3 |
| `curl -s https://apps.qualiadept.eu/hapible/api/users -H "Authorization: Bearer TOKEN"` | Profilul propriu cu token (A01). Adaugă `?id=436` ca să încerci un IDOR: trebuie 403. | 5.3 |

> Testul de brute-force îl faci doar cu un username inexistent: pe hapible, a 6-a încercare greșită blochează IP-ul 15 minute (429), pentru toată clasa.

## C.3 OWASP ZAP în Docker

| Comandă | Ce face | Unde |
|---|---|---|
| `git clone https://github.com/gdatcu/sl3-s27-practice.git && cd sl3-s27-practice` | Primul pas: toate comenzile ZAP se rulează din rădăcina acestui repo (aici e `.zap/hapifyme-plan.yaml`). Fără Git: Code → Download ZIP pe GitHub, apoi deschizi terminalul în folderul dezarhivat. | 5.4 |
| `docker pull ghcr.io/zaproxy/zaproxy:stable` | Descarcă imaginea ZAP stabilă (2.17.1 la data cursului). | 5.4 |
| `mkdir -p zap-out && cp .zap/hapifyme-plan.yaml zap-out/plan.yaml` | Pregătește folderul de lucru montat în container (`/zap/wrk`). | 5.4 |
| `docker run --rm -v "$(pwd)/zap-out:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable zap.sh -cmd -autorun /zap/wrk/plan.yaml` | Scanare pasivă cu plan: scope fix pe `/hapifyme/`. Varianta pentru serverul comun. | 5.4 |
| `docker run --rm -p 3000:3000 bkimminich/juice-shop` | Pornește OWASP Juice Shop local, pe http://localhost:3000. | 5.7 |
| `docker run --rm -v "$(pwd)/zap-out:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t http://host.docker.internal:3000 -m 1 -r report.html -J report.json -I` | Baseline pe Juice Shop. `zap-baseline.py` urmează linkurile și în afara țintei: folosește-l doar local. | 5.4, 5.9 |
| `docker run --rm -v "$(pwd)/zap-out:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable zap-full-scan.py -t http://host.docker.internal:3000 -r full.html` | Scanare ACTIVĂ (atacuri reale). Doar pe Juice Shop, niciodată pe serverul comun. | 5.4, 5.7 |

> Docker Desktop trebuie să fie pornit (instalarea e în Sesiunea 25). Rapoartele apar în `sl3-s27-practice/zap-out/`. Pe Windows, în Git Bash, pune `MSYS_NO_PATHCONV=1` în fața lui `docker run`. În PowerShell folosește `${PWD}\zap-out` în loc de `$(pwd)/zap-out` și `copy .zap\hapifyme-plan.yaml zap-out\plan.yaml` în loc de `cp`.

## C.4 ZAP: opțiuni și coduri de ieșire

| Opțiune | Ce înseamnă | Unde |
|---|---|---|
| `-t URL` | Ținta scanării (`zap-baseline.py`, `zap-full-scan.py`). | 5.4 |
| `-m 1` | Spider-ul rulează un minut. | 5.4 |
| `-r report.html -J report.json -w report.md` | Rapoartele HTML, JSON și Markdown, scrise în folderul montat. | 5.4 |
| `-g gen.conf` | Generează fișierul cu toate regulile, punctul de plecare pentru `rules.tsv`. | 5.4 |
| `-c rules.tsv` | Folosește regulile tale (IGNORE, INFO, WARN, FAIL). | 5.4 |
| `-I` | Nu pică la simple avertismente (WARN). | 5.4 |
| `-S` (doar `zap-api-scan.py`) | Safe mode: sare peste scanarea activă. Tot trimite câte un request la fiecare endpoint. | 5.4 |
| Cod de ieșire `0` / `1` / `2` / `3` | Fără probleme / cel puțin un FAIL / doar WARN / altă eroare (ZAP nu a ajuns la site). | 5.4 |

## C.5 Reguli și plan ZAP

| Fragment | Ce face | Unde |
|---|---|---|
| `10033\tFAIL\t(Directory Browsing)` | În `rules.tsv`: regula pică pipeline-ul. Format: ID, TAB, acțiune, TAB, comentariu. | 5.4, 5.5 |
| `10049\tIGNORE\t(Non-Storable Content)` | Alertă informativă fără impact: o ignori, cu motivul scris în comentariu. | 5.5 |
| `*\tOUTOFSCOPE\t^https://apps\.qualiadept\.eu/(?!hapifyme/).*` | Curăță doar lista din consolă; raportul și request-urile rămân. Scope-ul real îl pui în plan. | 5.5 |
| `includePaths: ["https://apps.qualiadept.eu/hapifyme/.*"]` | În plan (`context`): spider-ul nu are voie să iasă din `/hapifyme/`. | 5.4 |
| `- type: spider` cu `url: .../hapifyme/api/` | Al doilea punct de pornire: spider-ul găsește doar ce e legat prin linkuri. | 5.4 |
| `- id: 10049` + `threshold: "off"` | În `passiveScan-config`: echivalentul lui IGNORE. | 5.4 |

## C.6 REST Assured: teste de securitate

| Cod | Ce verifică | Unde |
|---|---|---|
| `given().baseUri(HAPIBLE_API).auth().oauth2(token).queryParam("id", 436).get("/users").then().statusCode(403);` | IDOR: alt profil decât al tău trebuie să dea 403 (A01). | 5.6 |
| `given().baseUri(HAPIBLE_API).get("/users").then().statusCode(401);` | Fără token: endpoint-ul protejat cere autentificare. | 5.6 |
| `.then().statusCode(anyOf(equalTo(403), equalTo(404)));` | Fișiere sensibile (`.env`, `vendor/`, `composer.json`) nu trebuie să fie publice (A02). | 5.6 |
| `Assert.assertEquals(r.header("X-Content-Type-Options"), "nosniff");` | Un header de securitate, verificat pe răspuns. | 5.6 |
| `@Test(groups = "known-bugs")` | Bug încă nereparat: pică intenționat, în jobul separat. | 5.6 |
| `<excludedGroups>known-bugs,injection</excludedGroups>` | În `pom.xml` (surefire): grupurile excluse din rularea normală. | 5.6 |

## C.7 Live coding: fragmente de reținut

| Cod | Ce face | Unde |
|---|---|---|
| `driver.findElement(By.id("emailId")).sendKeys("nu.exista.s27@example.com");` | Selectori reali pe hapifyMe: `#emailId`, `#passwordId`, `input[name=login_button]`. | 2.3 |
| `new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.visibilityOfElementLocated(By.id("log_inv")))` | Așteptare explicită până apare eroarea, în loc de `Thread.sleep`. | 2.3 |
| `driver.quit();` în `@AfterMethod(alwaysRun = true)` | Închide browserul și când testul pică. | 2.3 |
| `Pattern.compile("#(\\d+)")` + `matcher.find()` + `group(1)` | Numărul comenzii, și când e urmat de punctuație (varianta Regex). | 2.7 |
| `$("#log_inv").shouldHave(exactText("Email or password was incorrect"));` | Selenide: așteaptă singur (implicit 4 s). | 2.7 |

## C.8 OWASP Top 10:2025 pe scurt

| Cod | Categorie | Exemplu din curs |
|---|---|---|
| `A01` | Broken Access Control (include SSRF) | IDOR pe hapible: 403 ✅ |
| `A02` | Security Misconfiguration | Header-e lipsă, listare directoare pe hapifyMe ❌ |
| `A03` | Software Supply Chain Failures | Bootstrap 3.4.1, `vendor/` public ❌ |
| `A04` | Cryptographic Failures | HTTPS, parole și token-uri slabe |
| `A05` | Injection | SQL și XSS în login și căutare: tratate corect ✅ |
| `A06` | Insecure Design | O singură aplicare per job (409) ✅ |
| `A07` | Authentication Failures | User enumeration și fără limită de login pe hapifyMe ❌ |
| `A08` | Software or Data Integrity Failures | Token cu `uid` modificat respins (401) ✅ |
| `A09` | Security Logging & Alerting Failures | Greu de testat din exterior: întrebi echipa |
| `A10` | Mishandling of Exceptional Conditions | JSON trunchiat → 500 pe hapifyMe ❌ |

