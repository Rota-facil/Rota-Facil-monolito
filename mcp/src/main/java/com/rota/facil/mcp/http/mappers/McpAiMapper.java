package com.rota.facil.mcp.http.mappers;

import com.rota.facil.client.http.dto.request.mcp.McpHttpClientRequest;
import com.rota.facil.client.http.dto.request.mcp.McpHttpClientToolsRequest;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class McpAiMapper {
    @Value(value = "${control.plane.tunnel.id}")
    private String tunnelId;

    public McpHttpClientRequest map(String accessToken, RadarQuestionRequest request, List<FileEntity> uploadedFiles) {
        return new McpHttpClientRequest(
                "gpt-5.4-mini",
                    "requisito: você é um agente que se chama Radar, esse é o seu nome. Utilize respostas formatas em markdown\ninput:" + request.question()
                        + ((
                            !uploadedFiles.isEmpty()
                                    ? "\nindex + identificadores de arquivos enviados que devem ser enviados separadamente para cada feramenta solicitada:\n" + IntStream.range(0, uploadedFiles.size())
                                    .mapToObj(index -> index + " " + uploadedFiles.get(index).getOriginalFilename() + "id: " + uploadedFiles.get(index).getId() + "\n")
                                    .toList()
                                    : ""
                            ))
                ,
                true,
                List.of(
                        new McpHttpClientToolsRequest(
                                "mcp",
                                "rota_facil",
                                tunnelId,
                                accessToken,
                                "never"
                        )),
                (request.previousResponseId() != null) ? request.previousResponseId() : null
        );
    }
}
