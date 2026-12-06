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
class CreatePrefectureUseCaseTest {
 @Mock CreatePrefectureHelper helper;
 @Mock PrefectureMapper mapper;
 @InjectMocks CreatePrefectureUseCase useCase;
 @Test void returnsCreatedPrefecture(){var r=PrefectureWriteFixture.create();var e=PrefectureFixture.prefecture();when(helper.execute(r)).thenReturn(e);when(mapper.map(e)).thenReturn(PrefectureWriteFixture.created(e));var result=useCase.execute(r);assertEquals(e.getId(),result.id());assertEquals(r.name(),result.name());assertEquals(r.uf(),result.uf());assertEquals(r.region(),result.region());verify(helper).execute(r);verify(mapper).map(e);}
 @Test void propagatesHelperFailure(){var r=PrefectureWriteFixture.create();when(helper.execute(r)).thenThrow(new IllegalStateException("save"));assertThrows(IllegalStateException.class,()->useCase.execute(r));verify(helper).execute(r);verifyNoInteractions(mapper);}

}
