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
class PrefectureApplicationControllerTest {
 @InjectMocks PrefectureApplicationController controller;
 @Mock CreatePrefectureApplicationUseCase createPrefectureApplicationUseCase;
 @Test void createSuccess() {
 var e=PrefectureFixture.application(); var id=e.getId(); var request=PrefectureWriteFixture.application(); List<MultipartFile> documents=List.of(); var expected=new CreatePrefectureApplicationResponse(id,e.getPublicAccessToken().toString());
 when(createPrefectureApplicationUseCase.execute(request,documents)).thenReturn(expected);
 var result=controller.create(request,documents);
 assertEquals(HttpStatus.CREATED,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(createPrefectureApplicationUseCase).execute(request,documents);
 }
 @Test void createFailure() {
 var e=PrefectureFixture.application(); var id=e.getId(); var request=PrefectureWriteFixture.application(); List<MultipartFile> documents=List.of(); var expected=new CreatePrefectureApplicationResponse(id,e.getPublicAccessToken().toString());
 when(createPrefectureApplicationUseCase.execute(request,documents)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.create(request,documents)); verify(createPrefectureApplicationUseCase).execute(request,documents);
 }
 @Mock EvaluatePrefectureApplicationUseCase evaluatePrefectureApplicationUseCase;
 @Test void evaluateSuccess() {
 var e=PrefectureFixture.application(); var id=e.getId(); var request=new EvaluatePrefectureApplicationRequest(PrefectureValidationStatus.REJECTED,"Motivo"); e.setStatus(request.status()); e.setRejectionReason(request.reasonOfRejection()); var expected=PrefectureFixture.response(e);
 when(evaluatePrefectureApplicationUseCase.execute(id,request)).thenReturn(expected);
 var result=controller.evaluatePrefectureApplication(id,request);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(evaluatePrefectureApplicationUseCase).execute(id,request);
 }
 @Test void evaluateFailure() {
 var e=PrefectureFixture.application(); var id=e.getId(); var request=new EvaluatePrefectureApplicationRequest(PrefectureValidationStatus.REJECTED,"Motivo"); e.setStatus(request.status()); e.setRejectionReason(request.reasonOfRejection()); var expected=PrefectureFixture.response(e);
 when(evaluatePrefectureApplicationUseCase.execute(id,request)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.evaluatePrefectureApplication(id,request)); verify(evaluatePrefectureApplicationUseCase).execute(id,request);
 }
 @Mock FetchPrefectureApplicationByPublicAccessTokenUseCase fetchPrefectureApplicationByPublicAccessTokenUseCase;
 @Test void tokenSuccess() {
 var e=PrefectureFixture.application(); var id=e.getId(); var token=e.getPublicAccessToken(); var expected=PrefectureFixture.response(e);
 when(fetchPrefectureApplicationByPublicAccessTokenUseCase.execute(token)).thenReturn(expected);
 var result=controller.fetchByAccessToken(token);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(fetchPrefectureApplicationByPublicAccessTokenUseCase).execute(token);
 }
 @Test void tokenFailure() {
 var e=PrefectureFixture.application(); var id=e.getId(); var token=e.getPublicAccessToken(); var expected=PrefectureFixture.response(e);
 when(fetchPrefectureApplicationByPublicAccessTokenUseCase.execute(token)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.fetchByAccessToken(token)); verify(fetchPrefectureApplicationByPublicAccessTokenUseCase).execute(token);
 }
 @Mock FetchPrefectureApplicationByIdUseCase fetchPrefectureApplicationByIdUseCase;
 @Test void fetchSuccess() {
 var e=PrefectureFixture.application(); var id=e.getId(); var expected=PrefectureFixture.response(e);
 when(fetchPrefectureApplicationByIdUseCase.execute(id)).thenReturn(expected);
 var result=controller.fetchById(id);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(fetchPrefectureApplicationByIdUseCase).execute(id);
 }
 @Test void fetchFailure() {
 var e=PrefectureFixture.application(); var id=e.getId(); var expected=PrefectureFixture.response(e);
 when(fetchPrefectureApplicationByIdUseCase.execute(id)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.fetchById(id)); verify(fetchPrefectureApplicationByIdUseCase).execute(id);
 }
 @Mock ListPrefecturesApplicationsUseCase listPrefecturesApplicationsUseCase;
 @Test void listSuccess() {
 var e=PrefectureFixture.application(); var id=e.getId(); Pageable pageable=PageRequest.of(0,10); Page<PrefectureApplicationResponse> expected=new PageImpl<>(List.of(PrefectureFixture.response(e)));
 when(listPrefecturesApplicationsUseCase.execute(pageable)).thenReturn(expected);
 var result=controller.list(pageable);
 assertEquals(HttpStatus.OK,result.getStatusCode()); assertEquals(expected,result.getBody());
 verify(listPrefecturesApplicationsUseCase).execute(pageable);
 }
 @Test void listFailure() {
 var e=PrefectureFixture.application(); var id=e.getId(); Pageable pageable=PageRequest.of(0,10); Page<PrefectureApplicationResponse> expected=new PageImpl<>(List.of(PrefectureFixture.response(e)));
 when(listPrefecturesApplicationsUseCase.execute(pageable)).thenThrow(new IllegalStateException("failure"));
 assertThrows(IllegalStateException.class,()->controller.list(pageable)); verify(listPrefecturesApplicationsUseCase).execute(pageable);
 }
}
