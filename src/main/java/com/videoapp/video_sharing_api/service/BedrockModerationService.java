package com.videoapp.video_sharing_api.service;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service

public class BedrockModerationService {
    private final BedrockRuntimeClient bedrockClient;
    private final ObjectMapper objectMapper;

    private static final String MODEL_ID = "amazon.nova-micro-v1:0";

    public BedrockModerationService(
            BedrockRuntimeClient bedrockClient,
            ObjectMapper objectMapper) {
        this.bedrockClient = bedrockClient;
        this.objectMapper = objectMapper;
    }

    public JsonNode moderateComment(String comment) throws Exception {

        String prompt = """
                You are a content moderation assistant for a video-sharing application.

                Check the comment for harassment, personal insults, threats,
                hate speech, discrimination and bullying.

                Do not reject respectful disagreement or constructive criticism.

                Return only a JSON object with these fields:
                allowed (boolean), category (string), reason (string).

                Comment: %s
                """.formatted(comment);

        String requestBody = objectMapper.writeValueAsString(
                java.util.Map.of(
                        "messages", java.util.List.of(
                                java.util.Map.of(
                                        "role", "user",
                                        "content", java.util.List.of(
                                                java.util.Map.of("text", prompt)
                                        )
                                )
                        ),
                        "inferenceConfig", java.util.Map.of(
                                "max_new_tokens", 200,
                                "temperature", 0.1
                        )
                )
        );

        InvokeModelRequest request = InvokeModelRequest.builder()
                .modelId(MODEL_ID)
                .contentType("application/json")
                .accept("application/json")
                .body(SdkBytes.fromUtf8String(requestBody))
                .build();

        InvokeModelResponse response = bedrockClient.invokeModel(request);

        JsonNode responseJson = objectMapper.readTree(
                response.body().asUtf8String()
        );

        String modelText = responseJson
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        return objectMapper.readTree(modelText);
    }
}
