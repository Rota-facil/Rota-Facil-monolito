package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;
import com.rota.facil.places.domain.UpdateBoardPointData;
import com.rota.facil.places.http.dto.request.boardpoints.UpdateBoardPointRequest;
import com.rota.facil.places.http.dto.response.boardpoints.BoardPointResponse;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.mappers.BoardPointMapper;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateBoardPointUseCase {
    private final FindBoardPointByIdHelper findBoardPointByIdHelper;
    private final BoardPointRepository boardPointRepository;
    private final BoardPointMapper boardPointMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public BoardPointResponse execute(UUID boardPointId, UpdateBoardPointRequest request, UserEntity currentUser) {
        BoardPointEntity boardPoint = findBoardPointByIdHelper.execute(
                boardPointId,
                currentUser.getPrefecture().getId()
        );
        UpdateBoardPointData updateData = boardPointMapper.map(request);

        boardPoint.update(updateData);

        BoardPointEntity saved = boardPointRepository.save(boardPoint);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "BOARD_POINT", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                "Ponto de embarque atualizado", java.util.Map.of(), java.util.Map.of(), java.util.List.of()
        ));
        return boardPointMapper.mapToResponse(saved);
    }
}
