package com.rota.facil.prefectures.business.helpers;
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
class FetchPrefectureByIdHelperTest {
@Mock PrefectureRepository repository;
@InjectMocks FetchPrefectureByIdHelper useCase;
@Test @DisplayName("Deve executar com sucesso")
void success(){
var entity=PrefectureFixture.prefecture();
when(repository.findByIdAndActiveTrue(entity.getId())).thenReturn(Optional.of(entity));
var result=useCase.execute(entity.getId());
assertEquals(entity.getId(),result.getId()); assertEquals(entity.getName(),result.getName()); verify(repository).findByIdAndActiveTrue(entity.getId());
}
@Test @DisplayName("Deve propagar a falha esperada")
void error(){
var id=UUID.randomUUID(); when(repository.findByIdAndActiveTrue(id)).thenReturn(Optional.empty()); assertThrows(PrefectureNotFoundExceptions.class,()->useCase.execute(id)); verify(repository).findByIdAndActiveTrue(id);
}
}
