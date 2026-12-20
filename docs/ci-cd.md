# CI/CD mit GitHub Actions

Die Workflows liegen in `.github/workflows`. Alle Actions sind auf einen Commit-Hash festgelegt.

| Workflow | Datei | Auslöser | Ergebnis |
| --- | --- | --- | --- |
| Java CI with Maven | `maven.yml` | Push und Pull Request auf `main` | `mvn -B package -DskipTests=true` mit Java 25 |
| Docker build and publish image | `dockerpublish.yml` | Push eines Tags, der auf `d` endet, oder manuell | Image `wlanboy/mirrorservice:latest` nach Docker Hub |
| Docker build and publish multiarch image | `multiarch.yml` | manuell (`workflow_dispatch`) | Mehrarchitektur-Image mit QEMU und Buildx |

Die Anmeldung bei Docker Hub läuft über `docker/login-action` mit Repository-Secrets.

## Alternativen

* Eine lokale Pipeline auf Kubernetes-Basis ersetzt die Workflows: [tekton-pipeline.md](../tekton/tekton-pipeline.md).
* Das `Jenkinsfile` beschreibt einen Build auf Jenkins mit dem Parameter `PUBLISHIMAGE` für die Veröffentlichung auf Docker Hub.
* Die Image-Varianten und ihre Tags: [docker.md](../docker.md).
