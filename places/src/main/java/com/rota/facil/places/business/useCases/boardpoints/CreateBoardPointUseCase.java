package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.places.http.dto.request.boardpoints.CreateBoardPointRequest;
import com.rota.facil.places.http.dto.response.boardpoints.CreateBoardPointResponse;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.mappers.BoardPointMapper;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import com.rota.facil.annotations.UseCase;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

@UseCase
@RequiredArgsConstructor
public class CreateBoardPointUseCase {
    private final BoardPointRepository boardPointRepository;
    private final BoardPointMapper boardPointMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;


    public CreateBoardPointResponse execute(CreateBoardPointRequest request, UserEntity currentUser) {
        BoardPointEntity preSaved = this.boardPointMapper.map(request);
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Point point = geometryFactory.createPoint(new Coordinate(request.longitude(), request.latitude()));

        preSaved.setPrefectureId(currentUser.getPrefecture().getId());
        preSaved.setGeom(point);

        BoardPointEntity saved = this.boardPointRepository.save(preSaved);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "CREATE", "BOARD_POINT", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "criou o ponto de embarque", saved.getName(), saved.getId()), java.util.Map.of(),
                AuditDetails.snapshot("name", saved.getName(), "active", saved.getActive()), java.util.List.of("name", "active")
        ));
        return this.boardPointMapper.map(saved);
    }
}
