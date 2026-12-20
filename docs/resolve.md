# /resolve

`GET /resolve/{hostname}` löst einen Hostnamen per DNS auf und gibt alle Adressen zurück. Der Aufruf
prüft die Namensauflösung aus Sicht des Containers oder Pods, also mit dessen Resolver und
Suchdomänen.

Umsetzung: `DnsLookupController`, DNS-Zugriff über `NetworkProbe`.

```bash
curl http://localhost:8003/resolve/gmk.lan
```

```json
["192.168.100.101"]
```

## Fehler

Ein Name, der sich nicht auflösen lässt, liefert 404 als Problem Details. `instance` enthält den
angefragten Pfad:

```json
{"title":"Not Found","status":404,"detail":"Hostname could not be resolved.","instance":"/resolve/unknown.lan"}
```

Mehr dazu in [fehlerbehandlung.md](fehlerbehandlung.md).
