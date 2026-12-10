package com.rota.facil.places.domain.intermodule.ports.journey;

import java.util.UUID;

public interface ValidateInstitutionDeactivationPort {
    void execute(UUID institutionId);
}
