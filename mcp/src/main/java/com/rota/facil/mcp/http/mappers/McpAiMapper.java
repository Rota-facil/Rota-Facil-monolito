package com.rota.facil.mcp.http.mappers;

import com.rota.facil.client.http.dto.request.mcp.McpHttpClientAllowedToolsRequest;
import com.rota.facil.client.http.dto.request.mcp.McpHttpClientRequest;
import com.rota.facil.client.http.dto.request.mcp.McpHttpClientToolsRequest;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class McpAiMapper {
    @Value(value = "${control.plane.tunnel.id}")
    private String tunnelId;

    public McpHttpClientRequest map(String accessToken, RadarQuestionRequest request) {
        return new McpHttpClientRequest(
                "gpt-5.4-mini",
                    "requisito: você é um agente que se chama Radar, esse é o seu nome. Utilize respostas formatas em markdown\ninput:" + request.question(),
                true,
                List.of(
                        new McpHttpClientToolsRequest(
                                "mcp",
                                "rota_facil",
                                tunnelId,
                                accessToken,
                                "never"
                        )
                )
        );
    }
}
