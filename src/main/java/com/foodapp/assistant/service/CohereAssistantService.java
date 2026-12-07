package com.foodapp.assistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodapp.assistant.dto.AssistantQueryResponse;
import com.foodapp.assistant.dto.AssistantSourceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Service
public class CohereAssistantService {

    private static final String COHERE_CHAT_URL = "https://api.cohere.com/v2/chat";
    private static final List<Map<String, String>> SUPPORTED_MODELS = List.of(
            Map.of("name", "command-a-03-2025", "displayName", "Command A", "description", "Latest flagship Cohere Command A model"),
            Map.of("name", "command-r-plus-08-2024", "displayName", "Command R+ 08-2024", "description", "High-accuracy RAG & reasoning"),
            Map.of("name", "command-r-08-2024", "displayName", "Command R 08-2024", "description", "Fast balanced RAG model"),
            Map.of("name", "command-r-plus", "displayName", "Command R+", "description", "Enterprise RAG model"),
            Map.of("name", "command-r", "displayName", "Command R", "description", "Lightweight RAG model"),
            Map.of("name", "command-r7b-12-2024", "displayName", "Command R7B 12-2024", "description", "Compact 7B fast model"),
            Map.of("name", "command-r7b-arabic-02-2025", "displayName", "Command R7B Arabic 02-2025", "description", "Multilingual & Arabic Command R7B")
    );

    private final MenuRagService menuRagService;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${cohere.api.key:}")
    private String cohereApiKey;

    @Value("${cohere.api.token:}")
    private String cohereApiToken;

    @Value("${cohere.default-model:command-a-03-2025}")
    private String defaultModel;

    public CohereAssistantService(MenuRagService menuRagService, ObjectMapper objectMapper) {
        this.menuRagService = menuRagService;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public List<Map<String, String>> getSupportedModels() {
        return SUPPORTED_MODELS;
    }

    public boolean isCohereConfigured() {
        return resolveApiKey() != null;
    }

    public String getDefaultModel() {
        return defaultModel;
    }

    public AssistantQueryResponse ask(String rawQuery, String requestedModel) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.isEmpty()) {
            return new AssistantQueryResponse(
                    "Ask me anything about Zaika Foods — dishes, prices, veg/non-veg options, or delivery!",
                    defaultModel,
                    "local-rag",
                    List.of()
            );
        }

        String model = (requestedModel != null && !requestedModel.isBlank()) ? requestedModel.trim() : defaultModel;
        List<AssistantSourceDto> retrieved = menuRagService.retrieveRelevantContext(query, 5);

        String apiKey = resolveApiKey();
        if (apiKey != null) {
            try {
                String cohereReply = callCohereRagChat(apiKey, model, query, retrieved);
                if (cohereReply != null && !cohereReply.isBlank()) {
                    return new AssistantQueryResponse(cohereReply, model, "cohere-rag", retrieved);
                }
            } catch (Exception ex) {
                // Fall back to deterministic Local RAG if Cohere API call fails or rate-limits
            }
        }

        String localReply = synthesizeLocalRagReply(query, retrieved);
        return new AssistantQueryResponse(localReply, model, "local-rag", retrieved);
    }

    private String resolveApiKey() {
        if (cohereApiKey != null && !cohereApiKey.isBlank() && !cohereApiKey.equals("YOUR_VALUE_HERE")) {
            return cohereApiKey.trim();
        }
        if (cohereApiToken != null && !cohereApiToken.isBlank() && !cohereApiToken.equals("YOUR_VALUE_HERE")) {
            return cohereApiToken.trim();
        }
        return null;
    }

    private String callCohereRagChat(String apiKey, String model, String query, List<AssistantSourceDto> sources) throws Exception {
        List<Map<String, Object>> documents = new ArrayList<>();
        for (AssistantSourceDto src : sources) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("title", src.getTitle());
            data.put("category", src.getCategory());
            data.put("snippet", src.getSnippet());
            documents.add(Map.of(
                    "id", String.valueOf(src.getId()),
                    "data", data
            ));
        }

        List<Map<String, String>> messages = List.of(
                Map.of(
                        "role", "system",
                        "content", "You are Zaika Foods AI Assistant. Answer concisely and helpfully using ONLY the provided menu and policy documents. Include exact prices in ₹ when recommending dishes."
                ),
                Map.of("role", "user", "content", query)
        );

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("messages", messages);
        if (!documents.isEmpty()) {
            payload.put("documents", documents);
        }
        payload.put("temperature", 0.3);

        String body = objectMapper.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(COHERE_CHAT_URL))
                .timeout(Duration.ofSeconds(25))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode contentArr = root.path("message").path("content");
            if (contentArr.isArray() && !contentArr.isEmpty()) {
                return contentArr.get(0).path("text").asText("");
            }
        }
        return null;
    }

    private String synthesizeLocalRagReply(String query, List<AssistantSourceDto> sources) {
        if (sources.isEmpty()) {
            return "I couldn't find matching items right now. Try asking for burgers, biryani, pizza, veg dishes, or delivery info!";
        }

        StringBuilder sb = new StringBuilder();
        List<AssistantSourceDto> menuItems = sources.stream()
                .filter(s -> "MENU_ITEM".equals(s.getType()))
                .toList();
        List<AssistantSourceDto> policies = sources.stream()
                .filter(s -> "POLICY".equals(s.getType()))
                .toList();

        if (!menuItems.isEmpty()) {
            sb.append("Here are the best matches from our live Zaika menu:\n");
            for (AssistantSourceDto item : menuItems) {
                String diet = Boolean.TRUE.equals(item.getVeg()) ? "Veg" : "Non-Veg";
                String stock = Boolean.TRUE.equals(item.getInStock()) ? "In Stock" : "Out of Stock";
                sb.append(String.format("• %s (%s, %s) — ₹%s [%s]\n",
                        item.getTitle(), item.getCategory(), diet, item.getPrice(), stock));
            }
        }

        if (!policies.isEmpty()) {
            if (!sb.isEmpty()) sb.append("\n");
            for (AssistantSourceDto p : policies) {
                sb.append("• ").append(p.getSnippet()).append("\n");
            }
        }

        return sb.toString().trim();
    }
}
