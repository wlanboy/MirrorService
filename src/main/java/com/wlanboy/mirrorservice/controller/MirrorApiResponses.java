package com.wlanboy.mirrorservice.controller;

import static com.wlanboy.mirrorservice.controller.Limits.STATUS_MAX;
import static com.wlanboy.mirrorservice.controller.Limits.STATUS_MIN;
import static com.wlanboy.mirrorservice.controller.Limits.WAIT_MAX_MS;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.http.ProblemDetail;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/** Gemeinsame OpenAPI-Antworten der beiden /mirror-Handler (Query-Parameter und JSON-Body). */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Erfolgreiche Antwort mit konfiguriertem Body",
        content = @Content(mediaType = "text/plain", examples = {
            @ExampleObject(name = "Einfache Antwort", value = "OK"),
            @ExampleObject(name = "JSON-Body", value = "{\"result\": \"ok\"}")
        })
    ),
    @ApiResponse(responseCode = "400",
        description = "Ungültige Instruktion: statusCode außerhalb von " + STATUS_MIN + " bis " + STATUS_MAX
            + ", waitMs außerhalb von 0 bis " + WAIT_MAX_MS + " oder der JSON-Body ist ungültig. Ein per statusCode=400 "
            + "angeforderter Fehler kommt dagegen als text/plain mit dem konfigurierten Body.",
        content = @Content(mediaType = ApiExamples.PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class), examples = {
            @ExampleObject(name = "Validierungsfehler", value = ApiExamples.BAD_REQUEST_MIRROR)
        })
    ),
    @ApiResponse(responseCode = "4XX", description = "Konfigurierter Client-Fehler",
        content = @Content(mediaType = "text/plain", examples = {
            @ExampleObject(name = "Unauthorized (401)", summary = "statusCode=401", value = "Authentication required"),
            @ExampleObject(name = "Not Found (404)", summary = "statusCode=404", value = "Resource not found"),
            @ExampleObject(name = "Too Many Requests (429)", summary = "statusCode=429", value = "Rate limit exceeded")
        })
    ),
    @ApiResponse(responseCode = "5XX", description = "Konfigurierter Server-Fehler oder interner Fehler",
        content = @Content(mediaType = "text/plain", examples = {
            @ExampleObject(name = "Internal Server Error (500)", summary = "statusCode=500", value = "Unexpected error"),
            @ExampleObject(name = "Service Unavailable (503)", summary = "statusCode=503, waitMs=3000", value = "Service temporarily unavailable"),
            @ExampleObject(name = "Gateway Timeout (504)", summary = "statusCode=504, waitMs=30000", value = "Upstream timeout")
        })
    )
})
@interface MirrorApiResponses {
}
