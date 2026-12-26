package com.wlanboy.mirrorservice.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * Liefert src/main/resources/static/llms.txt mit charset aus. Der Static-Resource-Handler setzt nur
 * "text/plain" ohne charset. Nicht Teil der API, daher nicht im OpenAPI-Dokument.
 */
@Hidden
@RestController
public class LlmsTxtController {

    private static final Resource LLMS_TXT = new ClassPathResource("static/llms.txt");

    @GetMapping(value = "/llms.txt", produces = "text/plain;charset=UTF-8")
    public Resource llmsTxt() {
        return LLMS_TXT;
    }
}
