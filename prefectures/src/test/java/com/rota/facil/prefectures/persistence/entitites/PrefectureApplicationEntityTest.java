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
class PrefectureApplicationEntityTest {
@Test @DisplayName("Solicitacao inicia em analise") void analysis(){var e=PrefectureFixture.application(); assertEquals(PrefectureValidationStatus.ANALYSIS,e.getStatus()); assertFalse(e.isApproved()); assertFalse(e.isRejected()); assertNotNull(e.getPublicAccessToken());}
@Test @DisplayName("Distingue aprovacao e rejeicao") void status(){var e=PrefectureFixture.application(); e.setStatus(PrefectureValidationStatus.APPROVED); assertTrue(e.isApproved()); assertFalse(e.isRejected()); e.setStatus(PrefectureValidationStatus.REJECTED); assertTrue(e.isRejected()); assertFalse(e.isApproved());}
}