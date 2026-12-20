# Build und lokaler Betrieb

## Voraussetzungen

Java 25 und Maven 3.9, alternativ der Maven-Wrapper `./mvnw`. Mit SDKMAN:

```bash
sdk install java 25-tem
sdk install maven 3.9.9
```

## Bauen und starten

```bash
mvn package -DskipTests=true      # JAR bauen
mvn spring-boot:run               # starten, mit devtools
java -jar target/mirrorservice-0.3.1-SNAPSHOT.jar
```

Die API hört auf Port 8003, der Actuator auf 8081. Den API-Port ändert die Umgebungsvariable `PORT`.

## Native Executable

Benötigt ein lokales GraalVM 25 (`GRAALVM_HOME`) sowie `build-essential` und `zlib1g-dev`:

```bash
./mvnw -Pnative native:compile
./target/mirrorservice
```

Ohne lokales GraalVM baut ein Container das Binary, siehe [docker.md](../docker.md).

## Container

```bash
docker build -f Dockerfile.25 -t mirrorservice:latest .
docker run --rm --name mirrorservice -m 256M -p 8003:8003 mirrorservice:latest
```

Alle Varianten, Größen und Startzeiten stehen in [docker.md](../docker.md). Das Mehrarchitektur-Image
baut `multiarch-build.sh`.

## Kubernetes

Deployment per Helm-Chart: [mirror-chart.md](../mirror-chart/mirror-chart.md).
