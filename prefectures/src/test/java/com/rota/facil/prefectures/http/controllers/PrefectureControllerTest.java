package com.rota.facil.prefectures.http.controllers;
import com.rota.facil.prefectures.fixture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.*;
import com.rota.facil.prefectures.domain.enums.*;
import java.util.*;
import com.rota.facil.prefectures.business.useCases.prefectures.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import org.springframework.web.multipart.MultipartFile;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class PrefectureControllerTest {
 private final com.rota.facil.messaging.audit.AuditActor actor = new com.rota.facil.messaging.audit.AuditActor(UUID.randomUUID(), "Gestor teste", "gestor@example.test", "SUPERUSER");
 @InjectMocks PrefectureController controller;
 @Mock CreatePrefectureUseCase createPrefectureUseCase;
 @Test void createSuccess() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var request=PrefectureWriteFixture.create(); var expected=PrefectureWriteFixture.created(e);
 when(createPrefectureUseCase.execute(request)).thenReturn(expected);
 var result=controller.createPrefecture(request);
 assertEquals(HttpStatus.CREATED,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(createPrefectureUseCase).execute(request);
 }
 @Test void createFailure() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var request=PrefectureWriteFixture.create(); var expected=PrefectureWriteFixture.created(e);
 when(createPrefectureUseCase.execute(request)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.createPrefecture(request)); verify(createPrefectureUseCase).execute(request);
 }
 @Mock FetchPrefectureUseCase fetchPrefectureUseCase;
 @Test void fetchSuccess() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var expected=PrefectureFixture.response(e);
 when(fetchPrefectureUseCase.execute(id)).thenReturn(expected);
 var result=controller.fetchPrefecture(id);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(fetchPrefectureUseCase).execute(id);
 }
 @Test void fetchFailure() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var expected=PrefectureFixture.response(e);
 when(fetchPrefectureUseCase.execute(id)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.fetchPrefecture(id)); verify(fetchPrefectureUseCase).execute(id);
 }
 @Mock FetchPrefectureOverviewUseCase fetchPrefectureOverviewUseCase;
 @Test void overviewSuccess() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var expected=new PrefectureOverviewResponse(id,e.getName(),e.getUf(),e.getRegion(),1,2,3,4,5,6,7,8);
 when(fetchPrefectureOverviewUseCase.execute(id)).thenReturn(expected);
 var result=controller.fetchPrefectureOverview(id);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(fetchPrefectureOverviewUseCase).execute(id);
 }
 @Test void overviewFailure() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var expected=new PrefectureOverviewResponse(id,e.getName(),e.getUf(),e.getRegion(),1,2,3,4,5,6,7,8);
 when(fetchPrefectureOverviewUseCase.execute(id)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.fetchPrefectureOverview(id)); verify(fetchPrefectureOverviewUseCase).execute(id);
 }
 @Mock ListPrefecturesUseCase listPrefecturesUseCase;
 @Test void listSuccess() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var expected=List.of(PrefectureFixture.response(e));
 when(listPrefecturesUseCase.execute()).thenReturn(expected);
 var result=controller.listPrefectures();
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(listPrefecturesUseCase).execute();
 }
 @Test void listFailure() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var expected=List.of(PrefectureFixture.response(e));
 when(listPrefecturesUseCase.execute()).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.listPrefectures()); verify(listPrefecturesUseCase).execute();
 }
 @Mock UpdatePrefectureUseCase updatePrefectureUseCase;
 @Test void updateSuccess() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var request=PrefectureWriteFixture.update(); e.setName(request.name()); var expected=PrefectureFixture.response(e);
 when(updatePrefectureUseCase.execute(id,request)).thenReturn(expected);
 var result=controller.updatePrefecture(id,request);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(updatePrefectureUseCase).execute(id,request);
 }
 @Test void updateFailure() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); var request=PrefectureWriteFixture.update(); e.setName(request.name()); var expected=PrefectureFixture.response(e);
 when(updatePrefectureUseCase.execute(id,request)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.updatePrefecture(id,request)); verify(updatePrefectureUseCase).execute(id,request);
 }
 @Mock DeletePrefectureUseCase deletePrefectureUseCase;
 @Test void deleteSuccess() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); 
 var result=controller.deletePrefecture(id,actor);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertNull(result.getBody());
 verify(deletePrefectureUseCase).execute(id,actor);
 }
 @Test void deleteFailure() {
 var e=PrefectureFixture.prefecture(); var id=e.getId(); 
 doThrow(new IllegalStateException("failure")).when(deletePrefectureUseCase).execute(id,actor);
 assertThrows(IllegalStateException.class,()->controller.deletePrefecture(id,actor)); verify(deletePrefectureUseCase).execute(id,actor);
 }
}
