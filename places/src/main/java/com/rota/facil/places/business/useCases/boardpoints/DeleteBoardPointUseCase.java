package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.messaging.events.internal.ValidateBoardPointDeactivationEvent;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteBoardPointUseCase {
    private final FindBoardPointByIdHelper findBoardPointByIdHelper;
    private final BoardPointRepository boardPointRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void execute(UUID boardPointId, UserEntity currentUser) {
        BoardPointEntity boardPoint = findBoardPointByIdHelper.execute(
                boardPointId,
                currentUser.getPrefecture().getId()
        );

        eventPublisher.publishEvent(new ValidateBoardPointDeactivationEvent(boardPointId));

        boardPoint.deactivate();
        boardPointRepository.save(boardPoint);
        eventPublisher.publishEvent(new AuditEventRequestedEvent(
                "DELETE", "BOARD_POINT", boardPoint.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                "Ponto de embarque desativado", java.util.Map.of("active", true),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
