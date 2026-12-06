package com.chitra.controller;

import com.chitra.dto.HealthResponse;
import com.chitra.service.LlmEngineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthController {
    private final LlmEngineService llmEngineService;

    public HealthController(LlmEngineService llmEngineService) {
        this.llmEngineService = llmEngineService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> healthCheck() {
        boolean ollamaOk = llmEngineService.isOllamaAvailable();
        boolean geminiOk = llmEngineService.isGeminiAvailable();

        HealthResponse.OfflineLlmInfo offlineInfo = new HealthResponse.OfflineLlmInfo(
                ollamaOk,
                llmEngineService.getOllamaModel(),
                llmEngineService.getOllamaBaseUrl()
        );

        HealthResponse.OnlineLlmInfo onlineInfo = new HealthResponse.OnlineLlmInfo(
                geminiOk,
                llmEngineService.getLastUsedGeminiModel(),
                llmEngineService.getGeminiModelsChain()
        );

        return ResponseEntity.ok(new HealthResponse(offlineInfo, onlineInfo));
    }
}
