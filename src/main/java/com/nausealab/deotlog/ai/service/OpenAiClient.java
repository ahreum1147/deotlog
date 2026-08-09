package com.nausealab.deotlog.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nausealab.deotlog.ai.dto.response.OpenAiAnalysisResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class OpenAiClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OpenAiClient(
            @Value("${openai.api-key}") String apiKey,
            ObjectMapper objectMapper
    ) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader(
                        "Authorization",
                        "Bearer " + apiKey
                )
                .defaultHeader(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();

        this.objectMapper = objectMapper;
    }

    /**
     * 입덧 기록을 분석하여 구조화된 AI 분석 결과 반환
     */
    public OpenAiAnalysisResponse analyze(String prompt) {

        Map<String, Object> responseFormat = Map.of(
                "type", "json_schema",
                "name", "nausea_analysis",
                "description", "임신 중 입덧 기록을 분석한 결과",
                "strict", true,
                "schema", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "aiSummary", Map.of(
                                        "type", "string",
                                        "description", "입덧 기록에 대한 종합적인 요약"
                                ),
                                "triggerFactor", Map.of(
                                        "type", "string",
                                        "description", "입덧 증상을 유발하거나 악화시킨 것으로 추정되는 요인"
                                ),
                                "foodAnalysis", Map.of(
                                        "type", "string",
                                        "description", "기록된 음식과 입덧 증상의 관계에 대한 분석"
                                ),
                                "emotionAnalysis", Map.of(
                                        "type", "string",
                                        "description", "기록된 감정과 입덧 증상의 관계에 대한 분석"
                                )
                        ),
                        "required", new String[]{
                                "aiSummary",
                                "triggerFactor",
                                "foodAnalysis",
                                "emotionAnalysis"
                        },
                        "additionalProperties", false
                )
        );

        Map<String, Object> requestBody = Map.of(
                "model", "gpt-5-mini",
                "input", prompt,
                "text", Map.of(
                        "format", responseFormat
                )
        );

        String responseBody = restClient.post()
                .uri("/responses")
                .body(requestBody)
                .retrieve()
                .body(String.class);

        return parseResponse(responseBody);
    }

    /**
     * OpenAI Responses API 응답에서
     * 실제 JSON 분석 결과를 추출
     */
    private OpenAiAnalysisResponse parseResponse(
            String responseBody
    ) {

        try {

            JsonNode root = objectMapper.readTree(responseBody);

            JsonNode output = root.get("output");

            if (output == null || !output.isArray()) {
                throw new IllegalStateException(
                        "OpenAI 응답에 output이 없습니다."
                );
            }

            for (JsonNode outputItem : output) {

                if (!"message".equals(
                        outputItem.path("type").asText()
                )) {
                    continue;
                }

                JsonNode content = outputItem.get("content");

                if (content == null || !content.isArray()) {
                    continue;
                }

                for (JsonNode contentItem : content) {

                    if (!"output_text".equals(
                            contentItem.path("type").asText()
                    )) {
                        continue;
                    }

                    String jsonText =
                            contentItem.path("text").asText();

                    return objectMapper.readValue(
                            jsonText,
                            OpenAiAnalysisResponse.class
                    );
                }
            }

            throw new IllegalStateException(
                    "OpenAI 응답에서 분석 결과를 찾을 수 없습니다."
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "OpenAI 응답을 분석 결과로 변환하지 못했습니다.",
                    e
            );
        }
    }
}