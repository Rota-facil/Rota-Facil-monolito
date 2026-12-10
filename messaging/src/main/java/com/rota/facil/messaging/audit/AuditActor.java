package com.rota.facil.messaging.audit;

import java.util.UUID;

/** Identity projection shared without introducing a dependency on the users module. */
public record AuditActor(UUID id, String name, String email, String role) {}
