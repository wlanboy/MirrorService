package com.wlanboy.mirrorservice.controller;

import static com.wlanboy.mirrorservice.controller.Limits.PING_TIMEOUT_DEFAULT_MS;
import static com.wlanboy.mirrorservice.controller.Limits.PING_TIMEOUT_MAX_MS;
import static com.wlanboy.mirrorservice.controller.Limits.PING_TIMEOUT_MIN_MS;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wlanboy.mirrorservice.network.NetworkProbe;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

// DNS-Lookups und isReachable blockieren. Die Requests laufen auf virtuellen Threads
// (spring.threads.virtual.enabled), daher wird dafür kein eigener Thread-Pool gebraucht.
@RestController
@Tag(name = "DNS Lookup", description = "Führt DNS-Auflösungen und Erreichbarkeitstests für Hostnamen durch.")
public class DnsLookupController {

    private static final Logger log = LoggerFactory.getLogger(DnsLookupController.class);

    // Englisch wie Springs eigene Problem-Details-Texte (z. B. "Invalid request content.").
    static final String UNKNOWN_HOST_DETAIL = "Hostname could not be resolved.";

    private final NetworkProbe networkProbe;

    public DnsLookupController(NetworkProbe networkProbe) {
        this.networkProbe = networkProbe;
    }

    @Operation(
        summary = "Host anpingen",
        description = "Prüft die Erreichbarkeit eines Hosts per InetAddress.isReachable und gibt Antwortzeit sowie aufgelöste IP zurück. "
            + "Im Container läuft der Dienst als Nicht-root-Benutzer und hat damit kein CAP_NET_RAW. Java sendet dann kein ICMP, "
            + "sondern baut eine TCP-Verbindung zu Port 7 (echo) auf. reachable=true heißt in diesem Fall nur, dass der Zielhost "
            + "den Verbindungsaufbau angenommen oder mit RST abgelehnt hat. Filtert eine Firewall Port 7, meldet der Endpunkt "
            + "auch für erreichbare Hosts reachable=false."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Host ist erreichbar",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PingResult.class), examples = {
                @ExampleObject(name = "Erreichbar", value = "{\"hostname\": \"google.com\", \"resolvedIp\": \"142.250.185.46\", \"reachable\": true, \"responseTimeMs\": 12}")
            })
        ),
        @ApiResponse(responseCode = "408", description = "Host nicht erreichbar (Timeout)",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PingResult.class), examples = {
                @ExampleObject(name = "Timeout", value = "{\"hostname\": \"192.0.2.1\", \"resolvedIp\": \"192.0.2.1\", \"reachable\": false, \"responseTimeMs\": 1000}")
            })
        ),
        @ApiResponse(responseCode = "400", description = "timeoutMs liegt außerhalb von " + PING_TIMEOUT_MIN_MS + " bis " + PING_TIMEOUT_MAX_MS,
            content = @Content(mediaType = ApiExamples.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class), examples = {
                @ExampleObject(name = "Ungültiger Timeout", value = ApiExamples.BAD_REQUEST_PING)
            })
        ),
        @ApiResponse(responseCode = "404", description = "Hostname konnte nicht aufgelöst werden",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PingResult.class), examples = {
                @ExampleObject(name = "Unbekannter Host", value = "{\"hostname\": \"unbekannt.local\", \"resolvedIp\": null, \"reachable\": false, \"responseTimeMs\": 0}")
            })
        ),
        @ApiResponse(responseCode = "500", description = "Unerwarteter Fehler",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PingResult.class), examples = {
                @ExampleObject(name = "Fehler", value = "{\"hostname\": \"example.com\", \"resolvedIp\": null, \"reachable\": false, \"responseTimeMs\": 0}")
            })
        )
    })
    @GetMapping("/ping/{hostname}")
    public ResponseEntity<PingResult> ping(
            @Parameter(description = "Hostname oder IP-Adresse", example = "example.com") @PathVariable String hostname,
            @Schema(description = "Timeout in Millisekunden (" + PING_TIMEOUT_MIN_MS + " bis " + PING_TIMEOUT_MAX_MS + ")",
                example = "" + PING_TIMEOUT_DEFAULT_MS, minimum = "" + PING_TIMEOUT_MIN_MS, maximum = "" + PING_TIMEOUT_MAX_MS)
            @RequestParam(defaultValue = "" + PING_TIMEOUT_DEFAULT_MS) @Min(PING_TIMEOUT_MIN_MS) @Max(PING_TIMEOUT_MAX_MS) int timeoutMs) {
        try {
            InetAddress address = networkProbe.getByName(hostname);
            long start = System.nanoTime();
            boolean reachable = networkProbe.isReachable(address, timeoutMs);
            long elapsed = (System.nanoTime() - start) / 1_000_000;
            PingResult result = new PingResult(hostname, address.getHostAddress(), reachable, elapsed);
            return reachable
                ? ResponseEntity.ok(result)
                : ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(result);
        } catch (UnknownHostException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new PingResult(hostname, null, false, 0));
        } catch (IOException | RuntimeException e) {
            log.warn("Ping auf '{}' fehlgeschlagen", hostname, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new PingResult(hostname, null, false, 0));
        }
    }

    @Operation(
        summary = "DNS-Auflösung durchführen",
        description = "Führt eine lokale DNS-Auflösung für den angegebenen Hostnamen durch und gibt die gefundenen IP-Adressen zurück."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "DNS-Auflösung erfolgreich",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(type = "string")), examples = {
                @ExampleObject(name = "IPv4", summary = "Einzelne IPv4-Adresse", value = "[\"93.184.216.34\"]"),
                @ExampleObject(name = "IPv4 + IPv6", summary = "Mehrere Adressen", value = "[\"93.184.216.34\", \"2606:2800:21f:cb07:6820:80da:af6b:8b2c\"]")
            })
        ),
        @ApiResponse(responseCode = "404", description = "Hostname konnte nicht aufgelöst werden (Problem Details nach RFC 9457)",
            content = @Content(mediaType = ApiExamples.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class), examples = {
                @ExampleObject(name = "Unbekannter Host", value = "{\"title\": \"Not Found\", \"status\": 404, \"detail\": \"" + UNKNOWN_HOST_DETAIL + "\", \"instance\": \"/resolve/unbekannt.local\"}")
            })
        ),
        @ApiResponse(responseCode = "500", description = "Unerwarteter Fehler", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/resolve/{hostname}")
    public List<String> resolveDns(@Parameter(description = "Hostname oder IP-Adresse", example = "example.com") @PathVariable String hostname)
            throws UnknownHostException {
        // getAllByName liefert mindestens eine Adresse oder wirft UnknownHostException.
        return Arrays.stream(networkProbe.getAllByName(hostname))
            .map(InetAddress::getHostAddress)
            .toList();
    }

    // Gilt nur für diesen Controller und greift nur bei /resolve: /ping fängt UnknownHostException
    // selbst und antwortet mit PingResult. instance ist der Request-Pfad und enthält damit den Hostnamen.
    @ExceptionHandler(UnknownHostException.class)
    ProblemDetail unknownHost(HttpServletRequest request) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, UNKNOWN_HOST_DETAIL);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
