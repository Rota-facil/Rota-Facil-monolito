package com.rota.facil.mcp.http.controllers;

import com.rota.facil.mcp.business.useCase.radar.AnswerRadarQuestionUseCase;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.mcp.http.dto.response.radar.RadarAnswerResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/agents/radar")
@RequiredArgsConstructor
public class RadarController {
    private final AnswerRadarQuestionUseCase answerRadarQuestionUseCase;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RadarAnswerResponse> ask(
            @AuthenticationPrincipal UserEntity currentUser,
            @RequestPart("question") RadarQuestionRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
            ) {
        return ResponseEntity.ok(this.answerRadarQuestionUseCase.execute(currentUser, request, files));
    }
}
