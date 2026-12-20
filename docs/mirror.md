# /mirror

`/mirror` liefert eine Antwort, die der Aufrufer festlegt: Statuscode, Verzögerung, Body und Header.
Das taugt zum Testen von Timeouts, Retries, Fehlerbehandlung und Proxy-Verhalten.

Umsetzung: `MirrorController`, Eingabe als `MirrorInstruction`.

## Aufrufe

| Methode | Eingabe |
| --- | --- |
| GET, HEAD | Query-Parameter |
| POST, PUT, PATCH, DELETE | JSON-Body |

```bash
curl -i "http://localhost:8003/mirror?statusCode=201&waitMs=1000&responseBody=created"

curl -i -X POST -H "Content-Type: application/json" \
  -d '{"statusCode": 503, "waitMs": 3000, "responseBody": "unavailable", "responseHeaders": {"Retry-After": "30"}}' \
  http://localhost:8003/mirror
```

## Felder

| Feld | Bedeutung | Grenzen | Standard |
| --- | --- | --- | --- |
| `statusCode` | Statuscode der Antwort | 100 bis 599 | 200 |
| `waitMs` | Wartezeit vor der Antwort in Millisekunden | 0 bis 60000 | 0 |
| `responseBody` | Inhalt der Antwort | keine Grenze | leer |
| `responseHeaders` | Zusätzliche Header als Schlüssel-Wert-Paare | keine Grenze | keine |

Werte außerhalb der Grenzen führen zu 400, siehe [fehlerbehandlung.md](fehlerbehandlung.md).
Die Grenzen stehen zentral in der Klasse `Limits`. Validierung und OpenAPI lesen beide von dort.

## Antwort

Der Body kommt als `text/plain`. Ein angeforderter Fehlercode wie `statusCode=400` ist eine
gewollte Antwort und kein Fehler des Dienstes. Er kommt deshalb mit dem konfigurierten Body zurück
und nicht als Problem Details.

Der Dienst setzt zusätzlich Sicherheits-Header und filtert `Set-Cookie`. Die Regeln stehen in
[sicherheit.md](sicherheit.md).

## Wartezeit

`waitMs` blockiert den Request-Thread. Der Dienst läuft auf Virtual Threads, die Wartezeit
belegt daher keinen OS-Thread, siehe [architektur.md](architektur.md).
