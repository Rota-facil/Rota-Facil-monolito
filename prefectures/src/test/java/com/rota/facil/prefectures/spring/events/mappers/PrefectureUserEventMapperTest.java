package com.rota.facil.prefectures.spring.events.mappers;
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
class PrefectureUserEventMapperTest {
 private final PrefectureUserEventMapper mapper=Mappers.getMapper(PrefectureUserEventMapper.class);
 @Test void event(){var r=PrefectureWriteFixture.create().prefectureUser(); var e=PrefectureFixture.prefecture(); var event=mapper.map(r,e.getId(),e.getName()); assertEquals(e.getId(),event.prefectureId()); assertEquals(e.getName(),event.prefectureName()); assertEquals(r.name(),event.name()); assertEquals(r.email(),event.email()); assertEquals(r.cpf(),event.cpf()); assertEquals(r.password(),event.password());}
 @Test void nullInputs(){assertNull(mapper.map(null,null,null));}
}
