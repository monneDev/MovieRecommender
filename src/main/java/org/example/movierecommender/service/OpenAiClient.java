package org.example.movierecommender.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.movierecommender.model.ChatCompletionsRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class OpenAiClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${openai.api.key}")
    private String apiKey;

    public OpenAiClient(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("https://api.openai.com").build();
    }

    public List<String> suggestTitles(String userPrompt, int count, String type) {

        String systemPrompt = """
            You are a helpful %s recommender.
            The user will describe what kind of %s they want.
            Respond ONLY with a JSON array of exactly %s %s titles.
            Example: ["Inception", "Interstellar", "Arrival", "The Martian", "Blade Runner 2049"]
            Do not include any explanation or text outside the JSON array.
            """.formatted(type, type, count, type);

        ChatCompletionsRequest requestDto = new ChatCompletionsRequest();
        requestDto.setModel("gpt-4");
        requestDto.setTemperature(1);
        requestDto.setMax_tokens(200);
        requestDto.setTop_p(1.0);
        requestDto.setFrequency_penalty(0);
        requestDto.setPresence_penalty(0);
        requestDto.getMessages().add(new ChatCompletionsRequest.Message("system", systemPrompt));
        requestDto.getMessages().add(new ChatCompletionsRequest.Message("user", userPrompt));

        String responseJson = webClient.post()
                .uri("/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return extractTitlesFromResponse(responseJson);
    }

    private List<String> extractTitlesFromResponse(String responseJson) {
        try {
            // Parser response fra ai til JSON træ
            JsonNode root = objectMapper.readTree(responseJson);

            // Henter værdien af content ud fra stien i træet
            String content = root
                    .path("choices").get(0)
                    .path("message").path("content").asText();

            // Rydder op så værdien af content er et JSON-array
            content = content.trim()
                    .replaceAll("^```json", "")
                    .replaceAll("^```", "")
                    .replaceAll("```$", "")
                    .trim();

            // Tager fat i hver enkelt item i JSON-array og tilføjer det til et List
            JsonNode arrayNode = objectMapper.readTree(content);

            List<String> titles = new ArrayList<>();
            if (arrayNode.isArray()) {
                for (JsonNode n : arrayNode) {
                    titles.add(n.asText());
                }
            }
            return titles;
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
