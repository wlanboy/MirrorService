# /echo

`/echo` und jeder Pfad darunter geben den Request zurück, so wie der Dienst ihn empfangen hat. Das
zeigt, was Ingress, Istio-Sidecar oder Proxy am Request verändern.

Umsetzung: `EchoController`, Antwort als `EchoResponse`.

Erlaubte Methoden: GET, HEAD, POST, PUT, PATCH, DELETE und OPTIONS.

```bash
curl -H "Authorization: Bearer abc" "http://localhost:8003/echo/some/path?x=1"
```

```json
{"method":"GET","url":"http://localhost:8003/echo/some/path","path":"/echo/some/path","query":"x=1",
 "remoteAddress":"127.0.0.1","peerAddress":"127.0.0.1",
 "headers":{"Host":["localhost:8003"],"User-Agent":["curl/8.18.0"],"Accept":["*/*"],"Authorization":["Bearer ***"]},
 "body":"","bodyBytes":0,"bodyTruncated":false}
```

## Felder

| Feld | Inhalt |
| --- | --- |
| `method`, `path`, `query` | Methode, Pfad und Query des Requests |
| `url` | URL nach der Auswertung der Forwarded-Header |
| `remoteAddress` | Client-Adresse nach der Auswertung der Forwarded-Header |
| `peerAddress` | Adresse des direkten TCP-Gegenübers, meist Ingress-Pod oder Sidecar |
| `headers` | Header genau wie empfangen, auch `Forwarded` und `X-Forwarded-*` |
| `body`, `bodyBytes`, `bodyTruncated` | Body bis höchstens 64 KiB, `bodyTruncated` ist `true` bei längerem Body |

## Maskierung

* `Authorization` und `Proxy-Authorization`: Das Schema bleibt, der Wert wird maskiert (`Bearer ***`).
* Cookies: Die Namen bleiben, die Werte werden maskiert (`session=***`).

## Forwarded-Header

`server.forward-headers-strategy: framework` lässt Spring die Header auswerten. Beginnt `url` hinter
einem TLS-Ingress weiter mit `http://`, sendet der Ingress kein `X-Forwarded-Proto`.

Der `FormContentFilter` ist abgeschaltet, weil er bei PUT, PATCH und DELETE den Body vorab liest und
`/echo` sonst einen leeren Body zeigen würde.
