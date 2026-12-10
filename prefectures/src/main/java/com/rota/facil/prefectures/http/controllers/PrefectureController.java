package com.rota.facil.prefectures.http.controllers;

import com.rota.facil.prefectures.business.useCases.prefectures.CreatePrefectureUseCase;
import com.rota.facil.prefectures.business.useCases.prefectures.DeletePrefectureUseCase;
import com.rota.facil.prefectures.business.useCases.prefectures.FetchPrefectureUseCase;
import com.rota.facil.prefectures.business.useCases.prefectures.FetchPrefectureOverviewUseCase;
import com.rota.facil.prefectures.business.useCases.prefectures.ListPrefecturesUseCase;
import com.rota.facil.prefectures.business.useCases.prefectures.UpdatePrefectureUseCase;
import com.rota.facil.prefectures.http.dto.request.prefecture.CreatePrefectureRequest;
import com.rota.facil.prefectures.http.dto.request.prefecture.UpdatePrefectureRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.CreatePrefectureResponse;
import com.rota.facil.prefectures.http.dto.response.prefecture.PrefectureResponse;
import com.rota.facil.prefectures.http.dto.response.prefecture.PrefectureOverviewResponse;
import jakarta.validation.Valid;
import com.rota.facil.messaging.audit.AuditActor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prefectures")
public class PrefectureController {
    private final CreatePrefectureUseCase createPrefectureUseCase;
    private final DeletePrefectureUseCase deletePrefectureUseCase;
    private final FetchPrefectureUseCase fetchPrefectureUseCase;
    private final FetchPrefectureOverviewUseCase fetchPrefectureOverviewUseCase;
    private final ListPrefecturesUseCase listPrefecturesUseCase;
    private final UpdatePrefectureUseCase updatePrefectureUseCase;

    @PostMapping
    public ResponseEntity<CreatePrefectureResponse> createPrefecture(@Valid @RequestBody CreatePrefectureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createPrefectureUseCase.execute(request));
    }

    @GetMapping("/{prefectureId}")
    public ResponseEntity<PrefectureResponse> fetchPrefecture(@PathVariable UUID prefectureId) {
        return ResponseEntity.ok(fetchPrefectureUseCase.execute(prefectureId));
    }

    @GetMapping("/{prefectureId}/overview")
    public ResponseEntity<PrefectureOverviewResponse> fetchPrefectureOverview(
            @PathVariable UUID prefectureId
    ) {
        return ResponseEntity.ok(fetchPrefectureOverviewUseCase.execute(prefectureId));
    }

    @GetMapping
    public ResponseEntity<List<PrefectureResponse>> listPrefectures() {
        return ResponseEntity.ok(listPrefecturesUseCase.execute());
    }

    @PutMapping("/{prefectureId}")
    public ResponseEntity<PrefectureResponse> updatePrefecture(
            @PathVariable UUID prefectureId,
            @Valid @RequestBody UpdatePrefectureRequest request
    ) {
        return ResponseEntity.ok(updatePrefectureUseCase.execute(prefectureId, request));
    }

    @DeleteMapping("/{prefectureId}")
    public ResponseEntity<Void> deletePrefecture(@PathVariable UUID prefectureId,
            @AuthenticationPrincipal(expression = "new com.rota.facil.messaging.audit.AuditActor(id, name, email, role.name())") AuditActor actor) {
        deletePrefectureUseCase.execute(prefectureId, actor);
        return ResponseEntity.ok().build();
    }
}
