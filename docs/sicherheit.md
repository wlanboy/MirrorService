# Sicherheit

`/mirror` gibt jeden Body und jeden Header zurück, den der Aufrufer verlangt. Jeder kann damit einen
Link bauen, der HTML mit Skript ausliefert, ein Cookie setzt oder per `Location` auf eine andere
Seite weiterleitet. Die folgenden Vorgaben begrenzen das Risiko.

Umsetzung: `SecurityHeaders` und die Konfiguration `mirror.*`.

## Standard-Header

Jede Mirror-Antwort enthält diese Header, sofern der Aufrufer sie nicht selbst in `responseHeaders`
setzt:

| Header | Wirkung |
| --- | --- |
| `Content-Security-Policy: sandbox` | Blockiert Skripte und Formulare und gibt der Seite einen opaken Origin. Sie kann Cookies und Storage der Service-Domain nicht lesen. |
| `X-Content-Type-Options: nosniff` | Verhindert, dass Browser einen `text/plain`-Body als HTML darstellen. |

Ein Test mit anderer Richtlinie setzt den Header selbst, zum Beispiel
`responseHeaders[Content-Security-Policy]=default-src 'self'`.

## Set-Cookie

Der Dienst verwirft `Set-Cookie` und liefert stattdessen `X-Mirror-Blocked-Header: Set-Cookie`.
Zum Durchreichen dient `mirror.allow-set-cookie=true`, als Umgebungsvariable
`MIRROR_ALLOW_SET_COOKIE=true`. Im Helm-Chart gehört sie in `extraEnv`.

## Offene Weiterleitung

`Location` bleibt unbeschränkt, der Dienst ist damit ein Open Redirect. Er gehört auf eine eigene
Domain und nicht als Subdomain neben andere Anwendungen:

* `.lan` steht nicht in der Public Suffix List. Der Browser behandelt `mirror.gmk.lan` und
  `app.gmk.lan` deshalb als dieselbe Site.
* Ein Cookie mit `Domain=.gmk.lan` erreicht jede Anwendung unter `gmk.lan`.
* Eine Weiterleitung vom Mirror auf eine andere Anwendung gilt als Same-Site-Request. Der Browser
  sendet `SameSite`-Cookies mit.

## Weitere Vorgaben

* Keine Stacktraces und keine Exception-Meldungen in Fehlerantworten, siehe [fehlerbehandlung.md](fehlerbehandlung.md).
* `/echo` maskiert `Authorization`, `Proxy-Authorization` und Cookie-Werte, siehe [echo.md](echo.md).
* Actuator läuft auf einem eigenen Port und zeigt keine Health-Details, siehe [monitoring.md](monitoring.md).
* Die Container laufen als Nicht-Root-Benutzer mit schreibgeschütztem Root-Dateisystem, siehe
  [mirror-chart.md](../mirror-chart/mirror-chart.md).
