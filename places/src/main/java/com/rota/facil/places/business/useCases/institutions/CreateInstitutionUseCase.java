package com.rota.facil.places.business.useCases.institutions;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.places.http.dto.request.institutions.CreateInstitutionRequest;
import com.rota.facil.places.http.dto.response.institutions.CreateInstitutionResponse;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.places.persistence.mappers.InstitutionMapper;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import com.rota.facil.annotations.UseCase;

@UseCase
@RequiredArgsConstructor
public class CreateInstitutionUseCase {
    private final InstitutionRepository institutionRepository;
    private final InstitutionMapper institutionMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    public CreateInstitutionResponse execute(CreateInstitutionRequest request, UserEntity currentUser) {
        InstitutionEntity preSaved = this.institutionMapper.map(request);
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Point point = geometryFactory.createPoint(new Coordinate(request.longitude(), request.latitude()));

        preSaved.setGeom(point);
        preSaved.setPrefectureId(currentUser.getPrefecture().getId());

        InstitutionEntity saved = this.institutionRepository.save(preSaved);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "CREATE", "INSTITUTION", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "criou a instituição", saved.getName(), saved.getId()), java.util.Map.of(), AuditDetails.snapshot("name", saved.getName(), "active", saved.getActive()),
                java.util.List.of("name", "active")
        ));
        return this.institutionMapper.map(saved);
    }
}
