package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.messaging.send.PrefectureApplicationEvaluatedEventSend;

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
class EvaluatePrefectureApplicationUseCaseTest {
 @Mock CreatePrefectureHelper helper;
 @Mock PrefectureApplicationRepository repository;
 @Mock PrefectureApplicationMapper mapper;
 @Mock private PrefectureApplicationEvaluatedEventSend prefectureApplicationEvaluatedEventSend;
 @InjectMocks EvaluatePrefectureApplicationUseCase useCase;
 @Test void approvesAndCreatesPrefecture(){var e=PrefectureFixture.application();var r=new EvaluatePrefectureApplicationRequest(PrefectureValidationStatus.APPROVED,null);var create=PrefectureWriteFixture.create();when(repository.findById(e.getId())).thenReturn(Optional.of(e));when(repository.save(e)).thenReturn(e);when(mapper.mapToCreatePrefecture(e)).thenReturn(create);when(mapper.map(e)).thenAnswer(i->PrefectureFixture.response(e));var result=useCase.execute(e.getId(),r);assertTrue(e.isApproved());assertEquals(r.status(),result.status());assertNull(result.rejectionReason());verify(helper).execute(create);verify(repository).save(e);var event=ArgumentCaptor.forClass(PrefectureApplicationEvaluatedEvent.class);verify(prefectureApplicationEvaluatedEventSend).execute(event.capture());assertEquals("APPROVED",event.getValue().status());assertEquals(e.getName(),event.getValue().prefectureName());}
 @Test void rejectsWithReason(){var e=PrefectureFixture.application();var r=new EvaluatePrefectureApplicationRequest(PrefectureValidationStatus.REJECTED,"Documento ausente");when(repository.findById(e.getId())).thenReturn(Optional.of(e));when(repository.save(e)).thenReturn(e);when(mapper.map(e)).thenAnswer(i->PrefectureFixture.response(e));var result=useCase.execute(e.getId(),r);assertTrue(e.isRejected());assertEquals(r.reasonOfRejection(),result.rejectionReason());assertEquals(r.status(),result.status());verify(repository).save(e);verifyNoInteractions(helper);var event=ArgumentCaptor.forClass(PrefectureApplicationEvaluatedEvent.class);verify(prefectureApplicationEvaluatedEventSend).execute(event.capture());assertEquals(r.reasonOfRejection(),event.getValue().rejectionReason());}
 @Test void leavesApprovedApplicationUnchanged(){var e=PrefectureFixture.application();e.setStatus(PrefectureValidationStatus.APPROVED);when(repository.findById(e.getId())).thenReturn(Optional.of(e));when(mapper.map(e)).thenReturn(PrefectureFixture.response(e));var result=useCase.execute(e.getId(),new EvaluatePrefectureApplicationRequest(PrefectureValidationStatus.REJECTED,"Motivo"));assertEquals(PrefectureValidationStatus.APPROVED,result.status());assertTrue(e.isApproved());verify(repository,never()).save(any());verifyNoInteractions(helper,prefectureApplicationEvaluatedEventSend);}
 @Test void failsWhenApplicationMissing(){var id=UUID.randomUUID();when(repository.findById(id)).thenReturn(Optional.empty());assertThrows(PrefectureApplicationNotFoundException.class,()->useCase.execute(id,new EvaluatePrefectureApplicationRequest(PrefectureValidationStatus.APPROVED,null)));verify(repository,never()).save(any());verifyNoInteractions(helper,mapper,prefectureApplicationEvaluatedEventSend);}

}
