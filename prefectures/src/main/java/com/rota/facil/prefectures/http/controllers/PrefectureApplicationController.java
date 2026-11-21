package com.rota.facil.prefectures.http.controllers;

import com.rota.facil.prefectures.business.useCases.prefectures.CreatePrefectureApplicationUseCase;
import com.rota.facil.prefectures.business.useCases.prefectures.FetchPrefectureApplicationByPublicAccessTokenUseCase;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prefecture-applications")
public class PrefectureApplicationController {
    private final CreatePrefectureApplicationUseCase createPrefectureApplicationUseCase;
    private final FetchPrefectureApplicationByPublicAccessTokenUseCase fetchPrefectureApplicationByPublicAccessTokenUseCase;

    @PostMapping
    public ResponseEntity<CreatePrefectureApplicationResponse> create(
            @RequestBody CreatePrefectureApplicationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.createPrefectureApplicationUseCase.execute(request));
    }

    @GetMapping
    public ResponseEntity<PrefectureApplicationResponse> fetchByAccessToken(
            @RequestParam(name = "public_access_token") UUID publicAccessToken
    ) {
        return ResponseEntity.ok(fetchPrefectureApplicationByPublicAccessTokenUseCase.execute(publicAccessToken));
    }
}
