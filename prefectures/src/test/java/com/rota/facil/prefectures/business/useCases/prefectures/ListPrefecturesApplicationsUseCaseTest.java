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
class ListPrefecturesApplicationsUseCaseTest {
@Mock PrefectureApplicationRepository repository;
@Mock PrefectureApplicationMapper mapper;
@InjectMocks ListPrefecturesApplicationsUseCase useCase;
@Test @DisplayName("Deve executar com sucesso")
void success(){
var entity=PrefectureFixture.application(); var expected=PrefectureFixture.response(entity); var pageable=PageRequest.of(0,10); when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity),pageable,1)); when(mapper.map(entity)).thenReturn(expected); var result=useCase.execute(pageable); assertEquals(List.of(expected),result.getContent()); assertEquals(1,result.getTotalElements()); verify(repository).findAll(pageable);
}
@Test @DisplayName("Deve propagar a falha esperada")
void error(){
var pageable=PageRequest.of(0,10); when(repository.findAll(pageable)).thenThrow(DataAccessResourceFailureException.class); assertThrows(DataAccessResourceFailureException.class,()->useCase.execute(pageable)); verifyNoInteractions(mapper);
}
}
