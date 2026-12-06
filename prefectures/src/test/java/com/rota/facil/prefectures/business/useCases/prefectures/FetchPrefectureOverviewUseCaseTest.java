package com.rota.facil.prefectures.business.useCases.prefectures;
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
@ExtendWith(MockitoExtension.class)
class FetchPrefectureOverviewUseCaseTest {
@Mock FetchPrefectureByIdHelper helper;
@Mock FetchPrefectureOverviewPort port;
@InjectMocks FetchPrefectureOverviewUseCase useCase;
@Test @DisplayName("Deve executar com sucesso")
void success(){
var e=PrefectureFixture.prefecture(); var data=new FetchPrefectureOverviewPort.PrefectureOverviewData(10,6,4,3,2,1,5,8); when(helper.execute(e.getId())).thenReturn(e); when(port.execute(e.getId())).thenReturn(data); assertEquals(new PrefectureOverviewResponse(e.getId(),e.getName(),e.getUf(),e.getRegion(),10,6,4,3,2,1,5,8),useCase.execute(e.getId())); verify(port).execute(e.getId());
}
@Test @DisplayName("Deve propagar a falha esperada")
void error(){
var id=UUID.randomUUID(); when(helper.execute(id)).thenThrow(PrefectureNotFoundExceptions.class); assertThrows(PrefectureNotFoundExceptions.class,()->useCase.execute(id)); verifyNoInteractions(port);
}
}
