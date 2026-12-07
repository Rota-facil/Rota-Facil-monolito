package com.rota.facil.prefectures.fixture;
import com.rota.facil.prefectures.persistence.entitites.*;
import com.rota.facil.prefectures.domain.enums.*;
import com.rota.facil.prefectures.domain.UpdatePrefectureData;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.*;
import java.util.UUID;
public final class PrefectureFixture {
 private PrefectureFixture() {}
 public static PrefectureEntity prefecture(){return PrefectureEntity.builder().id(UUID.randomUUID()).name("Prefeitura Teste").uf(BrazilianState.RN).region(Region.NORTH_EAST).build();}
 public static PrefectureApplicationEntity application(){return PrefectureApplicationEntity.builder().id(UUID.randomUUID()).name("Prefeitura Teste").state(BrazilianState.RN).build();}
 public static PrefectureResponse response(PrefectureEntity e){return new PrefectureResponse(e.getId(),e.getName(),e.getUf(),e.getRegion());}
 public static PrefectureApplicationResponse response(PrefectureApplicationEntity e){return new PrefectureApplicationResponse(e.getId(),e.getName(),e.getMunicipality(),e.getState(),e.getIbgeCode(),e.getCnpj(),e.getInstitutionalEmail(),e.getInstitutionalPhone(),e.getResponsibleName(),e.getResponsibleEmail(),e.getResponsiblePhone(),e.getResponsibleCpf(),e.getStatus(),e.getRejectionReason(),null,e.getReviewedAt(),e.getCreatedAt(),e.getUpdatedAt());}
 public static UpdatePrefectureData update(){return new UpdatePrefectureData("Novo nome",null,null);}
}
