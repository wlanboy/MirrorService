# Fehlerbehandlung

## Problem Details

Validierungsfehler, ungültiges JSON und unbekannte Hosts bei `/resolve` und `/ping` kommen als
Problem Details nach RFC 9457 mit `Content-Type: application/problem+json`. Der Schalter dafür ist
`spring.mvc.problemdetails.enabled`.

```json
{"title":"Bad Request","status":400,"detail":"Invalid request content."}
```

| Status | Auslöser |
| --- | --- |
| 400 | Wert außerhalb der Grenzen, ungültiges JSON |
| 404 | Hostname nicht auflösbar (`/resolve`, `/ping`) |
| 408 | Host bei `/ping` nicht erreichbar |

## Ausnahme: gespiegelte Fehlercodes

Ein Statuscode, den der Aufrufer bei `/mirror` anfordert, ist eine gewollte Antwort. `statusCode=400`
liefert `text/plain` mit dem konfigurierten Body und kein Problem Details.

## Keine internen Details

`server.error.include-stacktrace` und `server.error.include-message` stehen auf `never`. Ein Mirror-
und Proxy-Dienst soll keine Implementierungsdetails preisgeben. Die Texte der Problem Details sind
feste Meldungen in englischer Sprache.
