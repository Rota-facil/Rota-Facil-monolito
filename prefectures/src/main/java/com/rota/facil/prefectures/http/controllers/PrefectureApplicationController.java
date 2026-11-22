package com.rota.facil.prefectures.http.controllers;

import com.rota.facil.prefectures.business.useCases.prefectures.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.EvaluatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prefecture-applications")
public class PrefectureApplicationController {
    private final CreatePrefectureApplicationUseCase createPrefectureApplicationUseCase;
    private final FetchPrefectureApplicationByPublicAccessTokenUseCase fetchPrefectureApplicationByPublicAccessTokenUseCase;
    private final FetchPrefectureApplicationByIdUseCase fetchPrefectureApplicationByIdUseCase;
    private final ListPrefecturesApplicationsUseCase listPrefecturesApplicationsUseCase;
    private final EvaluatePrefectureApplicationUseCase evaluatePrefectureApplicationUseCase;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CreatePrefectureApplicationResponse> create(
            @Valid @RequestPart("request") CreatePrefectureApplicationRequest request,
            @RequestPart(value = "files") List<MultipartFile> files
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.createPrefectureApplicationUseCase.execute(request, files));
    }

    @PostMapping("/evaluate/{applicationId}")
    public ResponseEntity<PrefectureApplicationResponse> evaluatePrefectureApplication(
        @PathVariable UUID applicationId,
        @RequestBody EvaluatePrefectureApplicationRequest request
    ) {
        return ResponseEntity.ok(this.evaluatePrefectureApplicationUseCase.execute(applicationId, request));
    }

    @GetMapping
    public ResponseEntity<PrefectureApplicationResponse> fetchByAccessToken(
            @RequestParam(name = "public_access_token") UUID publicAccessToken
    ) {
        return ResponseEntity.ok(this.fetchPrefectureApplicationByPublicAccessTokenUseCase.execute(publicAccessToken));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<PrefectureApplicationResponse> fetchById(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(this.fetchPrefectureApplicationByIdUseCase.execute(applicationId));
    }

    @GetMapping("/list")
    public ResponseEntity<Page<PrefectureApplicationResponse>> list(
            @ParameterObject @PageableDefault Pageable pageable
    ) {
        return ResponseEntity.ok(this.listPrefecturesApplicationsUseCase.execute(pageable));
    }
}
