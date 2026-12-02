package com.rota.facil.mcp.business.useCase.radar;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.client.http.controllers.McpAiHttpClient;
import com.rota.facil.client.http.dto.response.mcp.McpAiHttpClientResponse;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.mcp.http.dto.response.radar.RadarAnswerResponse;
import com.rota.facil.mcp.http.mappers.McpAiMapper;
import com.rota.facil.security.business.helpers.FindUserTokenByUserIdHelper;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class AnswerRadarQuestionUseCase {
    private final FindUserTokenByUserIdHelper findUserTokenByUserIdHelper;
    private final McpAiHttpClient mcpAiHttpClient;
    private final McpAiMapper mcpAiMapper;

    public RadarAnswerResponse execute(UserEntity currentUser, RadarQuestionRequest request) {
        UserTokenEntity tokenFound = this.findUserTokenByUserIdHelper.execute(currentUser.getId());
        McpAiHttpClientResponse response = this.mcpAiHttpClient.ask(this.mcpAiMapper.map(tokenFound.getAccessToken(), request));

        return new RadarAnswerResponse(response.id(), response.getAnswer());
    }
}