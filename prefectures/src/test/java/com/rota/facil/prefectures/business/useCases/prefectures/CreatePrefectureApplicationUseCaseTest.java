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
class CreatePrefectureApplicationUseCaseTest {
 @Mock PrefectureApplicationRepository repository;
 @Mock PrefectureApplicationMapper mapper;
 @Mock UploadPrefectureApplicationDocsPort upload;
 @InjectMocks CreatePrefectureApplicationUseCase useCase;
 @Test void savesUploadsAndReturnsToken(){var r=PrefectureWriteFixture.application();var e=PrefectureFixture.application();List<MultipartFile> files=List.of();var expected=new CreatePrefectureApplicationResponse(e.getId(),e.getPublicAccessToken().toString());when(mapper.map(r)).thenReturn(e);when(repository.save(e)).thenReturn(e);when(mapper.mapCreate(e)).thenReturn(expected);var result=useCase.execute(r,files);assertEquals(e.getId(),result.id());assertEquals(e.getPublicAccessToken().toString(),result.publicAccessToken());var order=inOrder(repository,upload,mapper);order.verify(repository).save(e);order.verify(upload).execute(e.getId(),files);order.verify(mapper).mapCreate(e);}
 @Test void doesNotUploadWhenSaveFails(){var r=PrefectureWriteFixture.application();var e=PrefectureFixture.application();when(mapper.map(r)).thenReturn(e);when(repository.save(e)).thenThrow(new IllegalStateException("save"));assertThrows(IllegalStateException.class,()->useCase.execute(r,List.of()));verifyNoInteractions(upload);verify(mapper,never()).mapCreate(any());}

}
