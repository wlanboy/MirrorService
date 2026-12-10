package com.wlanboy.mirrorservice.controller;

/** Beispielwerte für die OpenAPI-Doku, die mehrere Endpunkte gemeinsam nutzen. */
final class ApiExamples {

    static final String PROBLEM_JSON = "application/problem+json";

    // Problem Details (spring.mvc.problemdetails.enabled), wie Spring sie bei Validierungsfehlern liefert.
    // detail hängt von der Fehlerart ab: Body/Query-Parameter (/mirror) oder Methodenparameter (/ping).
    private static final String BAD_REQUEST_HEAD = "{\"title\": \"Bad Request\", \"status\": 400, \"detail\": \"";

    static final String BAD_REQUEST_MIRROR = BAD_REQUEST_HEAD + "Invalid request content.\"}";
    static final String BAD_REQUEST_PING = BAD_REQUEST_HEAD + "Validation failure\"}";

    private ApiExamples() {
    }
}
