package com.rota.facil.prefectures.fixture;
import com.rota.facil.prefectures.domain.enums.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.persistence.entitites.*;
public final class PrefectureWriteFixture {
 private PrefectureWriteFixture() {}
 public static CreatePrefectureRequest create(){return new CreatePrefectureRequest("Prefeitura Teste",BrazilianState.RN,Region.NORTH_EAST,new PrefectureUserRequest("Admin Teste","admin@example.com","12345678900","test-password"));}
 public static CreatePrefectureResponse created(PrefectureEntity e){return new CreatePrefectureResponse(e.getId(),e.getName(),e.getUf(),e.getRegion());}
 public static UpdatePrefectureRequest update(){return new UpdatePrefectureRequest("Novo nome",null,null);}
 public static CreatePrefectureApplicationRequest application(){return new CreatePrefectureApplicationRequest("Prefeitura Teste","Municipio Teste",BrazilianState.RN,Region.NORTH_EAST,"1234567","12345678000100","institucional@example.com","84999999999","Responsavel Teste","responsavel@example.com","84988888888","12345678900");}
}
