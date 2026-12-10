package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateBoardPointDeactivationPort;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteBoardPointUseCase {
    private final FindBoardPointByIdHelper findBoardPointByIdHelper;
    private final BoardPointRepository boardPointRepository;
    private final ValidateBoardPointDeactivationPort validateBoardPointDeactivationPort;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public void execute(UUID boardPointId, UserEntity currentUser) {
        BoardPointEntity boardPoint = findBoardPointByIdHelper.execute(
                boardPointId,
                currentUser.getPrefecture().getId()
        );

        validateBoardPointDeactivationPort.execute(boardPointId);

        boolean activeBefore = boardPoint.getActive();
        boardPoint.deactivate();
        boardPointRepository.save(boardPoint);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "BOARD_POINT", boardPoint.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "desativou o ponto de embarque", boardPoint.getName(), boardPoint.getId()), java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
