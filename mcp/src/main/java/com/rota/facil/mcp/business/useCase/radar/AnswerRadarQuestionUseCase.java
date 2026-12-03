package com.rota.facil.mcp.business.useCase.radar;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.client.http.controllers.McpAiHttpClient;
import com.rota.facil.client.http.dto.request.mcp.McpHttpClientRequest;
import com.rota.facil.client.http.dto.response.mcp.McpAiHttpClientResponse;
import com.rota.facil.files.business.useCases.GenericUploadFileUseCase;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.mcp.http.dto.response.radar.RadarAnswerResponse;
import com.rota.facil.mcp.http.mappers.McpAiMapper;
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
    private final McpAiHttpClient mcpAiHttpClient;
    private final McpAiMapper mcpAiMapper;

    public RadarAnswerResponse execute(UserEntity currentUser, RadarQuestionRequest request, List<MultipartFile> files) {
        UserTokenEntity tokenFound = this.findUserTokenByUserIdHelper.execute(currentUser.getId());

        List<FileEntity> uploadedFiles = new ArrayList<>();

        if (files != null) for (MultipartFile file : files) uploadedFiles.add(this.genericUploadFileUseCase.execute(file, currentUser));

        McpHttpClientRequest mcpRequest = this.mcpAiMapper.map(tokenFound.getAccessToken(), request, uploadedFiles);
        McpAiHttpClientResponse response = this.mcpAiHttpClient.ask(mcpRequest);

        return new RadarAnswerResponse(response.id(), response.getAnswer());
    }
}