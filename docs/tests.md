# Tests

```bash
./mvnw test
```

Die Tests liegen in `src/test/java/com/wlanboy/mirrorservice` und nutzen Spring Boot Test mit MockMvc.

| Klasse | Prüft |
| --- | --- |
| `MirrorserviceApplicationTests` | Der Kontext startet |
| `MirrorControllerTest` | Statuscode, Wartezeit und Body bei GET, POST, PUT, PATCH und DELETE |
| `MirrorControllerNegTest` | Werte außerhalb der Grenzen und ungültiges JSON |
| `MirrorControllerHeaderTest` | Standard-Header und eigene `responseHeaders` |
| `MirrorControllerSetCookieOptInTest` | `Set-Cookie` mit `mirror.allow-set-cookie=true` |
| `DnsLookupControllerTest` | `/resolve` und `/ping` mit ersetztem `NetworkProbe` |
| `EchoControllerTest` | Echo, Maskierung, Kürzen des Bodys, Forwarded-Header |

## Hinweise

* Die Netzwerktests brauchen kein DNS. `NetworkProbe` wird durch einen Mock ersetzt.
* `EchoControllerTest` konfiguriert den `ForwardedHeaderFilter` ausdrücklich, damit `X-Forwarded-*`
  ausgewertet wird.
* Der GitHub-Workflow baut mit `-DskipTests=true`. Die Tests laufen lokal oder in der Tekton-Pipeline,
  siehe [ci-cd.md](ci-cd.md).
