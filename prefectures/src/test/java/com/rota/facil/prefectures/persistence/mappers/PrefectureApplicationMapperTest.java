package com.rota.facil.prefectures.persistence.mappers;
import com.rota.facil.prefectures.fixture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.*;
import com.rota.facil.prefectures.domain.enums.*;
import java.util.*;
import org.mapstruct.factory.Mappers;
import com.rota.facil.prefectures.persistence.entitites.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PrefectureApplicationMapperTest {
 private final PrefectureApplicationMapper mapper=Mappers.getMapper(PrefectureApplicationMapper.class);
 @Test void create(){var r=PrefectureWriteFixture.application(); var e=mapper.map(r); assertEquals(r.name(),e.getName()); assertEquals(r.state(),e.getState()); assertEquals(r.region(),e.getRegion()); assertEquals(r.cnpj(),e.getCnpj()); assertEquals(r.responsibleEmail(),e.getResponsibleEmail());}
 @Test void created(){var e=PrefectureFixture.application(); var r=mapper.mapCreate(e); assertEquals(e.getId(),r.id()); assertEquals(e.getPublicAccessToken().toString(),r.publicAccessToken());}
 @Test void response(){var e=PrefectureFixture.application(); assertEquals(PrefectureFixture.response(e),mapper.map(e));}
 @Test void toPrefecture(){var e=mapper.map(PrefectureWriteFixture.application()); var r=mapper.mapToCreatePrefecture(e); assertEquals(e.getName(),r.name()); assertEquals(e.getState(),r.uf()); assertEquals(e.getRegion(),r.region()); assertEquals(e.getResponsibleName(),r.prefectureUser().name()); assertEquals(e.getResponsibleEmail(),r.prefectureUser().email()); assertEquals(e.getResponsibleCpf(),r.prefectureUser().cpf()); assertTrue(r.prefectureUser().password().startsWith("trocar_senha_"));}
 @Test void nullInputs(){assertNull(mapper.map((CreatePrefectureApplicationRequest)null)); assertNull(mapper.map((PrefectureApplicationEntity)null)); assertNull(mapper.mapCreate(null));}
}
