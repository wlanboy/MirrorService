# Monitoring

Der Actuator läuft auf dem eigenen Management-Port `8081`, getrennt vom API-Port `8003`. Nach außen
wird nur 8003 veröffentlicht, Probes und Prometheus greifen intern auf 8081 zu.

## Endpunkte

| Pfad | Inhalt |
| --- | --- |
| `/actuator/health` | Zustand, nur `UP` oder `DOWN` ohne Details |
| `/actuator/health/liveness` | Liveness-Probe |
| `/actuator/health/readiness` | Readiness-Probe |
| `/actuator/info` | Build-Informationen |
| `/actuator/metrics` | Micrometer-Metriken |
| `/actuator/prometheus` | Metriken im Prometheus-Format |

```bash
curl http://localhost:8081/actuator/health
```

```json
{"status":"UP","groups":["liveness","readiness"]}
```

## Konfiguration

* `management.endpoints.web.exposure.include: prometheus,health,info,metrics`
* `management.endpoint.health.show-details: never`
* `management.endpoint.health.probes.enabled: true`

Die Probes im Helm-Chart zeigen auf die Pfade `liveness` und `readiness`, siehe
[mirror-chart.md](../mirror-chart/mirror-chart.md).
