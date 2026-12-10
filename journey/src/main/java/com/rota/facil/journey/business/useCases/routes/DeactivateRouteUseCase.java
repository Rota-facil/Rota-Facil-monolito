package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdAndPrefectureIdHelper;
import com.rota.facil.journey.business.helpers.routes.ValidateUpdateRouteHelper;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeactivateRouteUseCase {
    private final RouteRecurringRepository routeRecurringRepository;
    private final ValidateUpdateRouteHelper validateUpdateRouteHelper;
    private final FindRouteByIdAndPrefectureIdHelper findRouteByIdAndPrefectureIdHelper;
    private final RouteRepository routeRepository;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public void execute(UserEntity currentUser, UUID routeId) {
        RouteEntity routeFound = this.findRouteByIdAndPrefectureIdHelper.execute(routeId, currentUser.getPrefecture().getId());

        this.validateUpdateRouteHelper.execute(routeId);

        boolean activeBefore = routeFound.getActive();
        routeFound.deactivate();

        this.routeRecurringRepository.deleteAllByRouteId(routeId);

        this.routeRepository.save(routeFound);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "ROUTE", routeFound.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "desativou a rota", routeFound.getName(), routeFound.getId()), java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
