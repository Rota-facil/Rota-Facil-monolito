package com.rota.facil.configurations;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpenAPIConfigurationTest {
    @Test
    void shouldDeclareJwtBearerSecurityScheme() {
        SecurityScheme scheme = OpenAPIConfiguration.class.getAnnotation(SecurityScheme.class);
        assertNotNull(scheme);
        assertEquals("bearerAuth", scheme.name());
        assertEquals(SecuritySchemeType.HTTP, scheme.type());
        assertEquals("bearer", scheme.scheme());
        assertEquals("JWT", scheme.bearerFormat());
    }

    @Test
    void shouldReferenceDeclaredSecurityScheme() {
        OpenAPIDefinition definition = OpenAPIConfiguration.class.getAnnotation(OpenAPIDefinition.class);
        assertNotNull(definition);
        assertEquals(1, definition.security().length);
        assertEquals("bearerAuth", definition.security()[0].name());
    }
}
