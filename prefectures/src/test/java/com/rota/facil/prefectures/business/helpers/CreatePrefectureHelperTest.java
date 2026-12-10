package com.rota.facil.prefectures.business.helpers;

import com.rota.facil.messaging.send.CreateDefaultAdminUserEventSend;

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
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreatePrefectureHelperTest {
 @Mock private CreateDefaultAdminUserEventSend createDefaultAdminUserEventSend;
 @Mock PrefectureMapper mapper;
 @Mock PrefectureUserEventMapper eventMapper;
 @Mock PrefectureRepository repository;
 @InjectMocks CreatePrefectureHelper useCase;
 @Test void savesAndPublishesAdminEvent(){
 var r=PrefectureWriteFixture.create(); var e=PrefectureFixture.prefecture();
 var u=r.prefectureUser(); var event=new CreateDefaultAdminUserEvent(e.getId(),e.getName(),u.name(),u.email(),u.cpf(),u.password());
 when(mapper.map(r)).thenReturn(e); when(repository.save(e)).thenReturn(e);
 when(eventMapper.map(u,e.getId(),e.getName())).thenReturn(event);
 var result=useCase.execute(r); assertEquals(e.getId(),result.getId()); assertEquals(r.name(),result.getName());
 var order=inOrder(repository,createDefaultAdminUserEventSend); order.verify(repository).save(e); order.verify(createDefaultAdminUserEventSend).execute(event);
 verify(mapper).map(r); verify(eventMapper).map(u,e.getId(),e.getName());
 }
 @Test void stopsWhenSaveFails(){var r=PrefectureWriteFixture.create();var e=PrefectureFixture.prefecture();when(mapper.map(r)).thenReturn(e);when(repository.save(e)).thenThrow(new IllegalStateException("save"));assertThrows(IllegalStateException.class,()->useCase.execute(r));verify(repository).save(e);verifyNoInteractions(eventMapper,createDefaultAdminUserEventSend);}

}
