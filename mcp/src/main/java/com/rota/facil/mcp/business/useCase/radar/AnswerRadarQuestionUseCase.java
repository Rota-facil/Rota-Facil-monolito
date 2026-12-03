package com.rota.facil.mcp.business.useCase.radar;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.client.http.controllers.IntelligenceHttpClient;
import com.rota.facil.client.http.dto.request.intelligence.RadarAgentFileRequest;
import com.rota.facil.client.http.dto.request.intelligence.RadarAgentRequest;
import com.rota.facil.client.http.dto.response.intelligence.RadarAgentResponse;
import com.rota.facil.files.business.useCases.GenericUploadFileUseCase;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.mcp.http.dto.response.radar.RadarAnswerResponse;
import com.rota.facil.security.business.helpers.FindUserTokenByUserIdHelper;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@UseCase
@RequiredArgsConstructor
public class AnswerRadarQuestionUseCase {
    private final FindUserTokenByUserIdHelper findUserTokenByUserIdHelper;
    private final GenericUploadFileUseCase genericUploadFileUseCase;
    private final IntelligenceHttpClient intelligenceHttpClient;

    public RadarAnswerResponse execute(UserEntity currentUser, RadarQuestionRequest request, List<MultipartFile> files) {
        UserTokenEntity tokenFound = this.findUserTokenByUserIdHelper.execute(currentUser.getId());

        List<FileEntity> uploadedFiles = new ArrayList<>();

        if (files != null) for (MultipartFile file : files) uploadedFiles.add(this.genericUploadFileUseCase.execute(file, currentUser));

        RadarAgentRequest intelligenceRequest = new RadarAgentRequest(
                request.question(),
                request.previousResponseId(),
                uploadedFiles.stream()
                        .map(file -> new RadarAgentFileRequest(file.getId(), file.getOriginalFilename()))
                        .toList(),
                tokenFound.getAccessToken()
        );
        RadarAgentResponse response = this.intelligenceHttpClient.askRadarAgent(intelligenceRequest);

        return new RadarAnswerResponse(response.id(), response.answer());
    }
}
