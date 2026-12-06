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
class PrefectureMapperTest {
 private final PrefectureMapper mapper=Mappers.getMapper(PrefectureMapper.class);
 @Test void create(){var r=PrefectureWriteFixture.create(); var e=mapper.map(r); assertEquals(r.name(),e.getName()); assertEquals(r.uf(),e.getUf()); assertEquals(r.region(),e.getRegion());}
 @Test void update(){var r=PrefectureWriteFixture.update(); var d=mapper.map(r); assertEquals(r.name(),d.name()); assertEquals(r.uf(),d.uf()); assertEquals(r.region(),d.region());}
 @Test void created(){var e=PrefectureFixture.prefecture(); assertEquals(PrefectureWriteFixture.created(e),mapper.map(e));}
 @Test void response(){var e=PrefectureFixture.prefecture(); assertEquals(PrefectureFixture.response(e),mapper.mapToResponse(e));}
 @Test void nullInputs(){assertNull(mapper.map((CreatePrefectureRequest)null)); assertNull(mapper.map((UpdatePrefectureRequest)null)); assertNull(mapper.map((PrefectureEntity)null)); assertNull(mapper.mapToResponse(null));}
}
