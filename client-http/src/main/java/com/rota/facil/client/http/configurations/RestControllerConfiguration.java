package com.rota.facil.client.http.configurations;

import com.rota.facil.client.http.controllers.IntelligenceHttpClient;
import com.rota.facil.client.http.controllers.McpAiHttpClient;
import com.rota.facil.client.http.controllers.OSRMHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Configuration
public class RestControllerConfiguration {
    @Value(value = "${intelligence.base.url}")
    private String intelligenceBaseUrl;

    @Value(value = "${osrm.base.url}")
    private String osrmBaseUrl;

    @Value(value = "${mcp.ai.base.url}")
    private String mcpAiBaseUrl;

    @Value(value = "${control.plane.api.key}")
    private String mcpAiApiKey;

    @Bean
    public IntelligenceHttpClient intelligenceController(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(10 * 1000);
        requestFactory.setReadTimeout(660 * 1000);

        RestClient restClient = restClientBuilder
                .baseUrl(intelligenceBaseUrl)
                .requestFactory(requestFactory)
                .defaultHeader("Content-Type", "application/json")
                .defaultStatusHandler(status -> status.is4xxClientError(), (request, response) -> {
                    String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                    String message = extractErrorMessage(body, objectMapper);
                    int statusCode = response.getStatusCode().value();
                    throw new RuntimeException(message);
                })
                .build();

        HttpServiceProxyFactory proxyFactory =HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return proxyFactory.createClient(IntelligenceHttpClient.class);
    }

    @Bean
    public OSRMHttpClient osrmHttpClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(10 * 1000);
        requestFactory.setReadTimeout(660 * 1000);

        RestClient restClient = restClientBuilder
                .requestFactory(requestFactory)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("Authorization", "Bearer " + mcpAiApiKey)
                .baseUrl(osrmBaseUrl)
                .defaultStatusHandler(status -> status.is4xxClientError(), (request, response) -> {
                    String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                    String message = extractErrorMessage(body, objectMapper);
                    int statusCode = response.getStatusCode().value();
                    throw new RuntimeException(message);
                })
                .build();

        HttpServiceProxyFactory proxyFactory =HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return proxyFactory.createClient(OSRMHttpClient.class);
    }

    @Bean
    public McpAiHttpClient mcpAiHttpClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(10 * 1000);
        requestFactory.setReadTimeout(660 * 1000);

        RestClient restClient = restClientBuilder
                .requestFactory(requestFactory)
                .defaultHeader("Content-Type", "application/json")
                .baseUrl(mcpAiBaseUrl)
                .defaultStatusHandler(status -> status.is4xxClientError(), (request, response) -> {
                    String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                    String message = extractErrorMessage(body, objectMapper);
                    int statusCode = response.getStatusCode().value();
                    throw new RuntimeException(message);
                })
                .build();

        HttpServiceProxyFactory proxyFactory =HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return proxyFactory.createClient(McpAiHttpClient.class);
    }

    private String extractErrorMessage(String body, ObjectMapper objectMapper) {
        if (body == null || body.isBlank()) {
            return "Erro ao processar requisicao";
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode detail = root.path("detail");
            if (detail.isObject()) {
                JsonNode message = detail.path("message");
                if (message.isTextual()) {
                    return message.asText();
                }
            }
            JsonNode message = root.path("message");
            if (message.isTextual()) {
                return message.asText();
            }
        } catch (Exception ignored) {
        }
        return body;
    }

    @Bean RestClient.Builder restClient() {
        return RestClient.builder();
    }
}
