package com.rota.facil.places.domain.intermodule.ports.journey;

import java.util.UUID;

public interface ValidateBoardPointDeactivationPort {
    void execute(UUID boardPointId);
}
