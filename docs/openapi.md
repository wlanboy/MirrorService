# OpenAPI und Swagger UI

Der Dienst beschreibt seine Endpunkte mit springdoc (`springdoc-openapi-starter-webmvc-ui`).

| URL | Inhalt |
| --- | --- |
| `http://localhost:8003/swagger-ui.html` | Swagger UI zum Ausprobieren |
| `http://localhost:8003/v3/api-docs` | OpenAPI-Dokument als JSON |

Eine eingecheckte Fassung liegt in [openapi.json](../openapi.json). Das `springdoc-openapi-maven-plugin`
schreibt beim Build eine Fassung nach `target/openapi.json`. Dafür ruft es `http://localhost:8003/v3/api-docs`
auf und braucht deshalb einen laufenden Dienst.

## Quellen der Beschreibung

* `OpenApiConfig`: Titel, Beschreibung und Version. Die Version stammt aus `build-info.properties`,
  ohne diese Datei steht dort `dev`.
* `ApiExamples` und `MirrorApiResponses`: Beispiele und gemeinsame Antwortbeschreibungen.
* `Limits`: Grenzwerte, dieselben wie bei der Validierung.

## Anpassungen in OpenApiConfig

* `operationIdsWithHttpMethod`: Bedient eine Methode mehrere HTTP-Verben, hängt der Customizer das
  Verb an die `operationId` (`echo_get`, `echo_post`) statt zu nummerieren.
* `echoWithoutBodyOnGet`: Entfernt den Request-Body aus GET und HEAD bei `/echo/**`. Sonst schlägt
  das Ausführen in der Swagger UI fehl, weil Browser bei diesen Methoden keinen Body senden.
