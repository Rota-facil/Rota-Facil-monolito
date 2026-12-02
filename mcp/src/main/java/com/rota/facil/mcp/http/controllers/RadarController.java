package com.rota.facil.mcp.http.controllers;

import com.rota.facil.mcp.business.useCase.radar.AnswerRadarQuestionUseCase;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.mcp.http.dto.response.radar.RadarAnswerResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agents/radar")
@RequiredArgsConstructor
public class RadarController {
    private final AnswerRadarQuestionUseCase answerRadarQuestionUseCase;

    @PostMapping
    public ResponseEntity<RadarAnswerResponse> ask(
            @AuthenticationPrincipal UserEntity currentUser,
            @RequestBody RadarQuestionRequest request
    ) {
        return ResponseEntity.ok(this.answerRadarQuestionUseCase.execute(currentUser, request));
    }
}
