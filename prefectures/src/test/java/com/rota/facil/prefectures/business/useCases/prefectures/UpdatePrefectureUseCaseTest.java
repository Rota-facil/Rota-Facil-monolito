package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.prefectures.business.helpers.*;
import com.rota.facil.prefectures.domain.*;
import com.rota.facil.prefectures.domain.enums.*;
import com.rota.facil.prefectures.domain.intermodule.ports.files.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.*;
import com.rota.facil.prefectures.http.exceptions.*;
import com.rota.facil.prefectures.persistence.entitites.*;
import com.rota.facil.prefectures.persistence.mappers.*;
import com.rota.facil.prefectures.persistence.repositories.*;
import com.rota.facil.prefectures.spring.events.mappers.*;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.prefectures.fixture.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdatePrefectureUseCaseTest {
 @Mock PrefectureRepository repository;
 @Mock PrefectureMapper mapper;
 @Mock FetchPrefectureByIdHelper helper;
 @InjectMocks UpdatePrefectureUseCase useCase;
 @Test void updatesAndSaves(){var e=PrefectureFixture.prefecture();var r=PrefectureWriteFixture.update();var data=PrefectureFixture.update();var expected=new PrefectureResponse(e.getId(),r.name(),e.getUf(),e.getRegion());when(mapper.map(r)).thenReturn(data);when(helper.execute(e.getId())).thenReturn(e);when(repository.save(e)).thenReturn(e);when(mapper.mapToResponse(e)).thenReturn(expected);var result=useCase.execute(e.getId(),r);assertEquals(r.name(),e.getName());assertEquals(expected,result);verify(repository).save(e);verify(helper).execute(e.getId());verify(mapper).mapToResponse(e);}
 @Test void doesNotSaveWhenLookupFails(){var id=UUID.randomUUID();var r=PrefectureWriteFixture.update();when(mapper.map(r)).thenReturn(PrefectureFixture.update());when(helper.execute(id)).thenThrow(new IllegalStateException("lookup"));assertThrows(IllegalStateException.class,()->useCase.execute(id,r));verify(helper).execute(id);verifyNoInteractions(repository);}

}
