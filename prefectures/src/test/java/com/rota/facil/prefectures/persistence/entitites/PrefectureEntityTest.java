package com.rota.facil.prefectures.persistence.entitites;
import com.rota.facil.prefectures.persistence.entitites.*;
import com.rota.facil.prefectures.persistence.repositories.*;
import com.rota.facil.prefectures.persistence.mappers.*;
import com.rota.facil.prefectures.business.helpers.*;
import com.rota.facil.prefectures.http.exceptions.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.*;
import com.rota.facil.prefectures.domain.intermodule.ports.overview.*;
import com.rota.facil.prefectures.domain.enums.*;
import com.rota.facil.prefectures.domain.UpdatePrefectureData;
import com.rota.facil.prefectures.fixture.PrefectureFixture;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.domain.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class PrefectureEntityTest {
@Test @DisplayName("Atualiza nome preservando campos ausentes") void update(){var e=PrefectureFixture.prefecture(); var uf=e.getUf(); var region=e.getRegion(); e.update(PrefectureFixture.update()); assertEquals("Novo nome",e.getName()); assertEquals(uf,e.getUf()); assertEquals(region,e.getRegion());}
@Test @DisplayName("Desativa prefeitura") void deactivate(){var e=PrefectureFixture.prefecture(); assertTrue(e.getActive()); e.deactivate(); assertFalse(e.getActive());}
}