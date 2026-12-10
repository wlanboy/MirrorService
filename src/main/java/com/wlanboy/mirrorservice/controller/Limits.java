package com.wlanboy.mirrorservice.controller;

/**
 * Grenzwerte der Endpunkte. Validierung und OpenAPI-Beschreibungen lesen beide von hier,
 * damit Doku und Verhalten nicht auseinanderlaufen.
 */
final class Limits {

    /** /mirror: erlaubter Statuscode der gespiegelten Antwort. */
    static final int STATUS_MIN = 100;
    static final int STATUS_MAX = 599;

    /** /mirror: maximale Verzögerung in Millisekunden. */
    static final int WAIT_MAX_MS = 60_000;

    /** /ping: Timeout in Millisekunden. */
    static final int PING_TIMEOUT_MIN_MS = 1;
    static final int PING_TIMEOUT_MAX_MS = 10_000;
    static final int PING_TIMEOUT_DEFAULT_MS = 1_000;

    /** /echo: Bodies darüber werden abgeschnitten. */
    static final int ECHO_MAX_BODY_KIB = 64;
    static final int ECHO_MAX_BODY_BYTES = ECHO_MAX_BODY_KIB * 1024;

    private Limits() {
    }
}
