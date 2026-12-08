package com.rota.facil;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {
    @Test
    void shouldDeclareSpringBootApplication() {
        assertTrue(Application.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    void shouldConfigureDtoPageSerialization() {
        EnableSpringDataWebSupport support = Application.class.getAnnotation(EnableSpringDataWebSupport.class);
        assertNotNull(support);
        assertEquals(EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO, support.pageSerializationMode());
    }
}
