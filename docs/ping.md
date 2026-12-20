# /ping

`GET /ping/{hostname}?timeoutMs=...` löst den Namen auf und prüft, ob die Adresse erreichbar ist.

Umsetzung: `DnsLookupController`, Ergebnis als `PingResult`, Netzwerkzugriff über `NetworkProbe`.

```bash
curl "http://localhost:8003/ping/gmk.lan?timeoutMs=2000"
```

```json
{"hostname":"gmk.lan","resolvedIp":"192.168.100.101","reachable":true,"responseTimeMs":3}
```

## Parameter

| Parameter | Grenzen | Standard |
| --- | --- | --- |
| `timeoutMs` | 1 bis 10000 | 1000 |

Andere Werte liefern 400.

## Statuscodes

| Status | Ursache |
| --- | --- |
| 200 | Ergebnis liegt vor |
| 400 | `timeoutMs` außerhalb der Grenzen |
| 404 | Hostname nicht auflösbar |
| 408 | Host nicht erreichbar |

## Grenzen der Prüfung

Die Prüfung nutzt `InetAddress.isReachable`. Java sendet nur dann ein ICMP-Echo, wenn der Prozess
`CAP_NET_RAW` hat. Die Container-Images laufen als Nicht-Root-Benutzer, die JVM hat diese Fähigkeit
nicht und öffnet stattdessen eine TCP-Verbindung auf Port 7 (Echo).

* `reachable: true` heißt in diesem Fall nur: Der Zielhost hat die Verbindung angenommen oder mit
  TCP-RST abgelehnt. Ob ein Dienst auf dem Host läuft, sagt das Ergebnis nicht.
* Verwirft eine Firewall Pakete auf Port 7, meldet der Endpunkt `reachable: false`, auch wenn der
  Host läuft.
