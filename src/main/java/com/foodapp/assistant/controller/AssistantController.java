package com.foodapp.assistant.controller;

import com.foodapp.assistant.dto.AssistantQueryRequest;
import com.foodapp.assistant.dto.AssistantQueryResponse;
import com.foodapp.assistant.service.CohereAssistantService;
import com.foodapp.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final CohereAssistantService cohereAssistantService;

    public AssistantController(CohereAssistantService cohereAssistantService) {
        this.cohereAssistantService = cohereAssistantService;
    }

    @PostMapping("/query")
    public ResponseEntity<ApiResponse<AssistantQueryResponse>> query(@RequestBody AssistantQueryRequest request) {
        AssistantQueryResponse result = cohereAssistantService.ask(
                request != null ? request.getQuery() : "",
                request != null ? request.getModel() : null
        );
        return ResponseEntity.ok(ApiResponse.success("Assistant response generated", result));
    }

    @GetMapping("/models")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getModels() {
        return ResponseEntity.ok(ApiResponse.success("Supported Cohere Command models", Map.of(
                "defaultModel", cohereAssistantService.getDefaultModel(),
                "cohereConfigured", cohereAssistantService.isCohereConfigured(),
                "ragMode", cohereAssistantService.isCohereConfigured() ? "cohere-rag" : "local-rag",
                "models", cohereAssistantService.getSupportedModels(),
                "hfSpaceUrl", "https://coherelabs-c4ai-command.hf.space",
                "dockerSpaceUrl", "http://localhost:7860"
        )));
    }
}
