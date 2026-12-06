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
class ListPrefecturesUseCaseTest {
@Mock PrefectureRepository repository;
@Mock PrefectureMapper mapper;
@InjectMocks ListPrefecturesUseCase useCase;
@Test @DisplayName("Deve executar com sucesso")
void success(){
var entity=PrefectureFixture.prefecture(); var expected=PrefectureFixture.response(entity); when(repository.findAllByActiveTrue()).thenReturn(List.of(entity)); when(mapper.mapToResponse(entity)).thenReturn(expected); assertEquals(List.of(expected),useCase.execute()); verify(mapper).mapToResponse(entity);
}
@Test @DisplayName("Deve propagar a falha esperada")
void error(){
when(repository.findAllByActiveTrue()).thenThrow(DataAccessResourceFailureException.class); assertThrows(DataAccessResourceFailureException.class,()->useCase.execute()); verifyNoInteractions(mapper);
}
}
