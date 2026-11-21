package com.rota.facil.files.http.controllers;

import com.rota.facil.files.business.useCases.prefectures.ListPrefectureApplicationDocumentsUseCase;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.dto.response.FileWithValidationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/files/prefecture-applications/documents")
@RequiredArgsConstructor
public class PrefectureApplicationDocumentsController {
    private final ListPrefectureApplicationDocumentsUseCase listPrefectureApplicationDocumentsUseCase;

    @GetMapping("/{applicationId}")
    public ResponseEntity<List<FileResponse>> listDocuments(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(this.listPrefectureApplicationDocumentsUseCase.execute(applicationId));
    }
}
