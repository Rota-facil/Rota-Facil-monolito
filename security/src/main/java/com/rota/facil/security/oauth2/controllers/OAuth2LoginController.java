package com.rota.facil.security.oauth2.controllers;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@RestController
public class OAuth2LoginController {
    @GetMapping(value = "/oauth2/connect/login", produces = MediaType.TEXT_HTML_VALUE)
    public String login(CsrfToken csrfToken,
                        @RequestParam(name = "error", required = false) String error,
                        @RequestParam(name = "expired", required = false) String expired,
                        @RequestParam(name = "ineligible", required = false) String ineligible) throws IOException {
        String feedback = "";
        if (error != null) {
            feedback = "Não foi possível entrar. Confira o e-mail e a senha da sua conta do Rota Fácil.";
        } else if (ineligible != null) {
            feedback = "Entre novamente com uma conta de administrador ou gestor de uma prefeitura ativa para conectar ao ChatGPT.";
        } else if (expired != null) {
            feedback = "Abra a conexão novamente no ChatGPT para continuar.";
        }
        return new ClassPathResource("oauth2/connect-login.html").getContentAsString(StandardCharsets.UTF_8)
                .replace("{{feedback}}", HtmlUtils.htmlEscape(feedback))
                .replace("{{csrfName}}", HtmlUtils.htmlEscape(csrfToken.getParameterName()))
                .replace("{{csrfToken}}", HtmlUtils.htmlEscape(csrfToken.getToken()));
    }

    @GetMapping("/oauth2/connect/assets/{name}")
    public ResponseEntity<Resource> asset(@PathVariable String name) {
        String type = switch (name) {
            case "logo.png" -> "image/png";
            case "google.svg" -> "image/svg+xml";
            case "plus-jakarta-sans.woff2", "inter.woff2" -> "font/woff2";
            case "OFL.txt", "inter-OFL.txt" -> "text/plain;charset=UTF-8";
            default -> null;
        };
        if (type == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(Duration.ofDays(1)))
                .contentType(MediaType.parseMediaType(type))
                .body(new ClassPathResource("oauth2/assets/" + name));
    }
}
