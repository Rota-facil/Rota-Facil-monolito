package com.rota.facil.prefectures.http.controllers;

import com.rota.facil.prefectures.business.useCases.prefectures.CreatePrefectureApplicationUseCase;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prefecture-applications")
public class PrefectureApplicationController {
    private final CreatePrefectureApplicationUseCase createPrefectureApplicationUseCase;

    @PostMapping
    public ResponseEntity<CreatePrefectureApplicationResponse> create(
            @RequestBody CreatePrefectureApplicationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.createPrefectureApplicationUseCase.execute(request));
    }
}
