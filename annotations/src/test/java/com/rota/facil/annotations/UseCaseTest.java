package com.rota.facil.annotations;

import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.junit.jupiter.api.Assertions.*;

class UseCaseTest {
    @UseCase
    static class SampleUseCase {}

    @Test
    void shouldTargetTypesOnly() {
        assertArrayEquals(new ElementType[]{ElementType.TYPE},
                UseCase.class.getAnnotation(Target.class).value());
    }

    @Test
    void shouldRetainAnnotationAtRuntime() {
        assertEquals(RetentionPolicy.RUNTIME,
                UseCase.class.getAnnotation(Retention.class).value());
        assertTrue(SampleUseCase.class.isAnnotationPresent(UseCase.class));
    }

    @Test
    void shouldDeclareSpringComponentStereotype() {
        assertTrue(UseCase.class.isAnnotationPresent(Component.class));
    }
}
