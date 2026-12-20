# Architektur

## Aufbau

```
src/main/java/com/wlanboy/mirrorservice
├── MirrorserviceApplication      Startklasse
├── config/OpenApiConfig          OpenAPI-Metadaten und Customizer
├── controller/
│   ├── MirrorController          /mirror
│   ├── DnsLookupController       /resolve und /ping
│   ├── EchoController            /echo/**
│   ├── MirrorInstruction         Eingabe für /mirror
│   ├── EchoResponse, PingResult  Antwortmodelle
│   ├── SecurityHeaders           Standard-Header und Set-Cookie-Filter
│   ├── Limits                    Grenzwerte der Endpunkte
│   └── ApiExamples, MirrorApiResponses   OpenAPI-Texte
└── network/NetworkProbe          DNS-Auflösung und Erreichbarkeitstest
```

`src/main/resources/static/index.html` ist die Startseite unter `/`.

## Entscheidungen

* **Jetty statt Tomcat.** `spring-boot-starter-tomcat` ist ausgeschlossen, die WebSocket-Module von
  Jetty ebenfalls. Das hält das Image klein.
* **Virtual Threads.** `/mirror` wartet, `/resolve` und `/ping` blockieren im Netzwerk. Auf Virtual
  Threads belegt das keinen OS-Thread, ein Pool muss nicht dimensioniert werden.
* **`NetworkProbe` als Schnittstelle zum Netzwerk.** Die blockierenden Aufrufe von `InetAddress`
  stehen in einer Komponente, damit Tests sie ersetzen können und ohne echtes DNS laufen.
* **`Limits` als einzige Quelle für Grenzwerte.** Validierung und OpenAPI lesen dieselben Konstanten.
* **`Integer` statt `int` in `MirrorInstruction`.** Jackson 3 lehnt fehlende Werte für primitive
  Typen ab. Die Standardwerte setzt der kompakte Konstruktor.
* **Spring AOT.** Die Images werden mit Spring AOT gebaut, Konfiguration, die den Kontextaufbau
  ändert, gehört deshalb in die eingebaute `application.yml`.

## Weitere Aspekte

Fehlerformat: [fehlerbehandlung.md](fehlerbehandlung.md). Sicherheit: [sicherheit.md](sicherheit.md).
Images: [docker.md](../docker.md).
