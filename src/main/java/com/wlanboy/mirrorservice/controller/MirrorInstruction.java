package com.wlanboy.mirrorservice.controller;

import static com.wlanboy.mirrorservice.controller.Limits.STATUS_MAX;
import static com.wlanboy.mirrorservice.controller.Limits.STATUS_MIN;
import static com.wlanboy.mirrorservice.controller.Limits.WAIT_MAX_MS;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Map;

@Schema(description = "Instruktion für den Mirror-Service: definiert Statuscode, Verzögerung, Body und Headers der gespiegelten Antwort.")
public record MirrorInstruction(
    @Schema(description = "HTTP Statuscode der Antwort", defaultValue = "200", minimum = "" + STATUS_MIN, maximum = "" + STATUS_MAX)
    @Min(value = STATUS_MIN, message = "StatusCode muss mindestens " + STATUS_MIN + " sein")
    @Max(value = STATUS_MAX, message = "StatusCode darf maximal " + STATUS_MAX + " sein")
    Integer statusCode,

    @Schema(description = "Wartezeit in Millisekunden", defaultValue = "0", minimum = "0", maximum = "" + WAIT_MAX_MS)
    @Min(value = 0, message = "WaitMs darf nicht negativ sein")
    @Max(value = WAIT_MAX_MS, message = "WaitMs darf maximal " + WAIT_MAX_MS + " sein")
    Integer waitMs,

    @Schema(description = "Inhalt der Antwort", example = "Hello World")
    String responseBody,

    @Schema(
        description = "Zusätzliche Response-Header als Key-Value-Paare. Ohne eigene Angabe setzt der Dienst "
            + "Content-Security-Policy: sandbox und X-Content-Type-Options: nosniff. Set-Cookie wird nur "
            + "weitergegeben, wenn mirror.allow-set-cookie=true gesetzt ist.",
        additionalProperties = Schema.AdditionalPropertiesValue.USE_ADDITIONAL_PROPERTIES_ANNOTATION,
        example = "{\"X-Custom-Header\": \"Value\"}"
    )
    Map<String, String> responseHeaders
) {
    // Integer statt int: Jackson 3 lehnt fehlende Werte für primitive Typen ab
    // (FAIL_ON_NULL_FOR_PRIMITIVES), die Defaults werden deshalb hier gesetzt.
    // Ein ausdrücklich gesetzter statusCode=0 bleibt stehen und scheitert an @Min.
    public MirrorInstruction {
        if (statusCode == null) statusCode = 200;
        if (waitMs == null) waitMs = 0;
        if (responseHeaders == null) responseHeaders = Map.of();
    }
}
