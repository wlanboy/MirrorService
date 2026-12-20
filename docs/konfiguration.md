# Konfiguration

Die Konfiguration steht in `src/main/resources/application.yml`. Spring Boot erlaubt, jeden Wert per
Umgebungsvariable zu überschreiben.

## Eigene Einstellungen

| Schlüssel | Umgebungsvariable | Standard | Bedeutung |
| --- | --- | --- | --- |
| `server.port` | `PORT` | 8003 | Port der API |
| `mirror.allow-set-cookie` | `MIRROR_ALLOW_SET_COOKIE` | `false` | `Set-Cookie` aus `responseHeaders` weitergeben, siehe [sicherheit.md](sicherheit.md) |
| `management.server.port` | `MANAGEMENT_SERVER_PORT` | 8081 | Port des Actuator, siehe [monitoring.md](monitoring.md) |

`management.server.port` muss in der eingebauten Konfiguration stehen. Spring AOT legt beim Build
fest, ob ein eigener Management-Kontext entsteht. Eine Änderung zur Laufzeit wirkt nur für den Wert,
nicht für die Existenz des Kontexts.

## Laufzeitverhalten

| Schlüssel | Wert | Zweck |
| --- | --- | --- |
| `spring.threads.virtual.enabled` | `true` | Requests laufen auf Virtual Threads |
| `server.shutdown` | `graceful` | Laufende Requests beim Beenden abschließen |
| `spring.lifecycle.timeout-per-shutdown-phase` | `30s` | Zeitfenster dafür |
| `server.forward-headers-strategy` | `framework` | `X-Forwarded-*` auswerten |
| `spring.main.banner-mode` | `off` | Weniger Ausgabe beim Start |
| `spring.jmx.enabled` | `false` | Kein JMX, spart Start und Speicher |
| `spring.mvc.formcontent.filter.enabled` | `false` | Kein Vorlesen von Formular-Bodies, siehe [echo.md](echo.md) |
| `spring.mvc.problemdetails.enabled` | `true` | Fehler als RFC 9457 |
| `server.error.include-stacktrace` / `include-message` | `never` | Keine Interna in Fehlern |

## Kubernetes

Im Helm-Chart kommen zusätzliche Variablen über `extraEnv` in die Pods. Die Grace Period des Pods
muss größer sein als das Shutdown-Zeitfenster von 30 Sekunden, siehe
[mirror-chart.md](../mirror-chart/mirror-chart.md).
