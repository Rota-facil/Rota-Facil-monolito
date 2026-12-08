package com.rota.facil.mcp.http.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/.well-known")
public class ProtectedResourceMetadataController {
    private final String resource;
    private final String issuer;

    public ProtectedResourceMetadataController(
            @Value("${oauth2.resource-id}") String resource,
            @Value("${oauth2.issuer}") String issuer
    ) {
        this.resource = resource;
        this.issuer = issuer;
    }

    @GetMapping({"/oauth-protected-resource", "/oauth-protected-resource/mcp"})
    public Map<String, Object> metadata() {
        return Map.of(
                "resource", resource,
                "authorization_servers", List.of(issuer),
                "scopes_supported", List.of("mcp:read", "mcp:write", "offline_access"),
                "bearer_methods_supported", List.of("header")
        );
    }
}
