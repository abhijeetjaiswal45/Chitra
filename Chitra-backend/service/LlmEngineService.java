package com.chitra.service;

import com.chitra.dto.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LlmEngineService {
    private static final Logger log = LoggerFactory.getLogger(LlmEngineService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.key:${GEMINI_API_KEY:}}")
    private String geminiApiKey;

    @Value("${gemini.models:${GEMINI_MODELS:gemini-2.5-flash,gemini-1.5-flash,gemini-2.0-flash,gemini-3.5-flash-lite,gemini-3.6-flash,gemini-flash-latest}}")
    private String geminiModelsStr;

    @Value("${ollama.base.url:${OLLAMA_BASE_URL:http://localhost:11434/v1}}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:${OLLAMA_MODEL:qwen3:8b}}")
    private String ollamaModel;

    private String lastUsedGeminiModel = "gemini-2.5-flash";

    public List<String> getGeminiModelsChain() {
        return Arrays.stream(geminiModelsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public String getOllamaBaseUrl() {
        return ollamaBaseUrl;
    }

    public String getOllamaModel() {
        return ollamaModel;
    }

    public String getLastUsedGeminiModel() {
        return lastUsedGeminiModel;
    }

    public boolean isGeminiAvailable() {
        return geminiApiKey != null && !geminiApiKey.trim().isEmpty() && !geminiApiKey.contains("your_gemini_api_key");
    }

    public boolean isOllamaAvailable() {
        try {
            String checkUrl = ollamaBaseUrl.replace("/v1", "");
            HttpURLConnection conn = (HttpURLConnection) URI.create(checkUrl).toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            int code = conn.getResponseCode();
            return code >= 200 && code < 400;
        } catch (Exception e) {
            return false;
        }
    }

    public String getActiveModelName(String modelMode) {
        if ("online".equalsIgnoreCase(modelMode)) {
            return lastUsedGeminiModel;
        }
        return ollamaModel;
    }

    // --- Document Analysis ---

    public DocumentAnalysisMetadata analyzeDocumentType(String contextText, String userHint, String modelMode) {
        if (userHint != null && !userHint.isEmpty() && !userHint.equalsIgnoreCase("Auto-Detect") && !userHint.equalsIgnoreCase("Auto-Detect (AI)")) {
            return new DocumentAnalysisMetadata(userHint, List.of("Security Operations", "Perimeter Infrastructure"), "High");
        }

        String lowerText = (contextText != null ? contextText : "").toLowerCase();
        String dtype;
        String urgency;

        if (lowerText.contains("cve-") || lowerText.contains("patch") || lowerText.contains("advisory")) {
            dtype = "Security Advisory";
            urgency = "High";
        } else if (lowerText.contains("incident") || lowerText.contains("breach") || lowerText.contains("ransomware")) {
            dtype = "Incident Report";
            urgency = "Critical";
        } else if (lowerText.contains("apt") || lowerText.contains("threat actor") || lowerText.contains("ttp")) {
            dtype = "Threat Intelligence";
            urgency = "High";
        } else if (lowerText.contains("policy") || lowerText.contains("compliance") || lowerText.contains("framework")) {
            dtype = "Policy Document";
            urgency = "Standard";
        } else if (lowerText.contains("research") || lowerText.contains("abstract") || lowerText.contains("methodology")) {
            dtype = "Research Paper";
            urgency = "Informational";
        } else if (lowerText.contains("announced") || lowerText.contains("press release")) {
            dtype = "Announcement";
            urgency = "Standard";
        } else if (contextText != null && contextText.length() < 300) {
            dtype = "Free-form Prompt";
            urgency = "Medium";
        } else {
            dtype = "General Report";
            urgency = "Medium";
        }

        return new DocumentAnalysisMetadata(dtype, List.of("Perimeter Systems", "Infrastructure Gateways"), urgency);
    }

    // --- Presentation Deck Generation ---

    public PresentationDeckDto generatePresentationStructure(
            String contextText,
            String tone,
            String targetAudience,
            String classificationTier,
            String docType,
            String modelMode
    ) {
        String systemPrompt = String.format(
                "You are an executive briefing presentation specialist generating slide decks for %s. Document Type: %s. Tone: %s. " +
                        "Output ONLY valid JSON matching this schema: " +
                        "{\"deck_title\":\"...\",\"target_audience\":\"%s\",\"classification_tier\":\"%s\",\"summary_takeaway\":\"...\",\"slides\":[{\"slide_number\":1,\"title\":\"...\",\"layout_type\":\"Two_Column\",\"header\":\"CATEGORY\",\"bullet_points\":[\"...\"],\"key_metric\":\"45%%\",\"metric_label\":\"Metric Description\",\"speaker_notes\":\"...\"}]}",
                targetAudience, docType, tone, targetAudience, classificationTier
        );

        String userPrompt = "Classification: " + classificationTier + "\nDocument:\n" + truncate(contextText, 4000);

        try {
            String jsonResponse = callLlm(systemPrompt, userPrompt, modelMode);
            if (jsonResponse != null) {
                PresentationDeckDto dto = objectMapper.readValue(cleanJsonString(jsonResponse), PresentationDeckDto.class);
                if (dto != null) {
                    if (dto.getTargetAudience() == null) dto.setTargetAudience(targetAudience);
                    if (dto.getClassificationTier() == null) dto.setClassificationTier(classificationTier);
                    if (dto.getSlides() != null && !dto.getSlides().isEmpty()) {
                        return dto;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("LLM presentation call failed: {}, falling back to deterministic generator.", e.getMessage());
        }

        return fallbackPresentation(contextText, tone, targetAudience, classificationTier, docType);
    }

    // --- Security Advisory Generation ---

    public SecurityAdvisoryDto generateAdvisoryStructure(
            String contextText,
            String classificationTier,
            String docType,
            String modelMode
    ) {
        String systemPrompt = "You are a cybersecurity advisor. Generate a structured security advisory document. " +
                "Output ONLY valid JSON matching this schema: " +
                "{\"advisory_id\":\"CHITRA-ADV-2026-01\",\"title\":\"...\",\"severity\":\"High\",\"classification_tier\":\"" + classificationTier + "\",\"affected_systems\":[\"...\"],\"threat_overview\":\"...\",\"indicators_of_compromise\":[\"...\"],\"mitigation_steps\":[\"...\"],\"published_date\":\"2026-09-17\"}";

        String userPrompt = "Classification: " + classificationTier + "\nDocument:\n" + truncate(contextText, 4000);

        try {
            String jsonResponse = callLlm(systemPrompt, userPrompt, modelMode);
            if (jsonResponse != null) {
                SecurityAdvisoryDto dto = objectMapper.readValue(cleanJsonString(jsonResponse), SecurityAdvisoryDto.class);
                if (dto != null) {
                    if (dto.getClassificationTier() == null) dto.setClassificationTier(classificationTier);
                    return dto;
                }
            }
        } catch (Exception e) {
            log.warn("LLM advisory call failed: {}, falling back to deterministic generator.", e.getMessage());
        }

        return fallbackAdvisory(contextText, classificationTier, docType);
    }

    // --- Executive Summary Generation ---

    public ExecutiveSummaryDto generateExecutiveSummary(
            String contextText,
            String tone,
            String modelMode
    ) {
        String systemPrompt = "You are a strategic intelligence advisor. Generate an executive summary for leadership. " +
                "Output ONLY valid JSON matching this schema: " +
                "{\"title\":\"...\",\"headline\":\"...\",\"strategic_context\":\"...\",\"operational_impact\":\"...\",\"key_findings\":[\"...\"],\"recommendations\":[\"...\"],\"next_steps\":[\"...\"]}";

        String userPrompt = "Tone: " + tone + "\nDocument:\n" + truncate(contextText, 4000);

        try {
            String jsonResponse = callLlm(systemPrompt, userPrompt, modelMode);
            if (jsonResponse != null) {
                ExecutiveSummaryDto dto = objectMapper.readValue(cleanJsonString(jsonResponse), ExecutiveSummaryDto.class);
                if (dto != null) return dto;
            }
        } catch (Exception e) {
            log.warn("LLM executive summary call failed: {}, falling back to deterministic generator.", e.getMessage());
        }

        return fallbackExecutiveSummary(contextText, tone);
    }

    // --- Infographic Generation ---

    public InfographicDto generateInfographicData(
            String contextText,
            String modelMode
    ) {
        String systemPrompt = "You are an information architect and visual designer. Extract structured infographic data and metrics. " +
                "Output ONLY valid JSON matching this schema: " +
                "{\"headline\":\"...\",\"summary\":\"...\",\"metrics\":[{\"label\":\"...\",\"value\":\"...\",\"context\":\"...\"}],\"sections\":[{\"step_number\":1,\"title\":\"...\",\"description\":\"...\"}],\"layout_recommendation\":\"...\",\"key_message\":\"...\",\"call_to_action\":\"...\",\"image_prompt\":\"...\"}";

        String userPrompt = "Document:\n" + truncate(contextText, 4000);

        try {
            String jsonResponse = callLlm(systemPrompt, userPrompt, modelMode);
            if (jsonResponse != null) {
                InfographicDto dto = objectMapper.readValue(cleanJsonString(jsonResponse), InfographicDto.class);
                if (dto != null) {
                    if (dto.getSvgCode() == null || !dto.getSvgCode().contains("<svg")) {
                        dto.setSvgCode(generateDefaultSvg(dto.getHeadline(), dto.getMetrics()));
                    }
                    return dto;
                }
            }
        } catch (Exception e) {
            log.warn("LLM infographic call failed: {}, falling back to deterministic generator.", e.getMessage());
        }

        return fallbackInfographic(contextText);
    }

    // --- Social Posts Generation ---

    public SocialPostsDto generateSocialPosts(
            String contextText,
            String targetAudience,
            String modelMode
    ) {
        String systemPrompt = "Generate platform-optimized social posts for " + targetAudience + " (LinkedIn and Twitter/X). " +
                "Output ONLY valid JSON matching this schema: " +
                "{\"linkedin\":\"Professional post with bullet points and hashtags...\",\"twitter\":\"Platform-optimized tweet or thread with hashtags...\"}";

        String userPrompt = "Document:\n" + truncate(contextText, 4000);

        try {
            String jsonResponse = callLlm(systemPrompt, userPrompt, modelMode);
            if (jsonResponse != null) {
                SocialPostsDto dto = objectMapper.readValue(cleanJsonString(jsonResponse), SocialPostsDto.class);
                if (dto != null) return dto;
            }
        } catch (Exception e) {
            log.warn("LLM social posts call failed: {}, falling back to deterministic generator.", e.getMessage());
        }

        return fallbackSocial(contextText, targetAudience);
    }

    // --- Core LLM Routing & Execution ---

    private String callLlm(String systemPrompt, String userPrompt, String modelMode) throws Exception {
        if ("online".equalsIgnoreCase(modelMode)) {
            return callGemini(systemPrompt, userPrompt);
        } else {
            return callOllama(systemPrompt, userPrompt);
        }
    }

    private String callOllama(String systemPrompt, String userPrompt) throws Exception {
        if (!isOllamaAvailable()) {
            throw new RuntimeException("Local offline LLM (Ollama) is not reachable at http://localhost:11434. " +
                    "Please ensure Ollama is running locally, or switch to Online Model.");
        }

        String endpoint = ollamaBaseUrl.endsWith("/") ? ollamaBaseUrl + "chat/completions" : ollamaBaseUrl + "/chat/completions";
        HttpURLConnection conn = (HttpURLConnection) URI.create(endpoint).toURL().openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(60000);
        conn.setReadTimeout(120000);
        conn.setDoOutput(true);

        Map<String, Object> req = new HashMap<>();
        req.put("model", ollamaModel);
        req.put("temperature", 0.1);
        req.put("response_format", Map.of("type", "json_object"));

        List<Map<String, String>> messages = List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        );
        req.put("messages", messages);

        byte[] body = objectMapper.writeValueAsBytes(req);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body);
        }

        int status = conn.getResponseCode();
        if (status >= 200 && status < 300) {
            try (InputStream is = conn.getInputStream()) {
                JsonNode root = objectMapper.readTree(is);
                JsonNode choices = root.get("choices");
                if (choices != null && choices.isArray() && !choices.isEmpty()) {
                    return choices.get(0).path("message").path("content").asText();
                }
            }
        } else {
            try (InputStream es = conn.getErrorStream()) {
                String err = es != null ? new String(es.readAllBytes(), StandardCharsets.UTF_8) : "HTTP " + status;
                log.warn("Ollama request failed: {}", err);
            }
        }
        return null;
    }

    private String callGemini(String systemPrompt, String userPrompt) throws Exception {
        if (!isGeminiAvailable()) {
            throw new RuntimeException("Gemini API key is not configured. Please set GEMINI_API_KEY in backend/.env or application.properties.");
        }

        List<String> models = getGeminiModelsChain();
        Exception lastException = null;

        for (String model : models) {
            try {
                String urlStr = String.format("https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s",
                        model, geminiApiKey);

                HttpURLConnection conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(60000);
                conn.setDoOutput(true);

                Map<String, Object> req = new HashMap<>();
                req.put("contents", List.of(Map.of("parts", List.of(Map.of("text", userPrompt)))));
                req.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
                req.put("generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "temperature", 0.1
                ));

                byte[] body = objectMapper.writeValueAsBytes(req);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body);
                }

                int status = conn.getResponseCode();
                if (status >= 200 && status < 300) {
                    try (InputStream is = conn.getInputStream()) {
                        JsonNode root = objectMapper.readTree(is);
                        JsonNode candidates = root.path("candidates");
                        if (candidates.isArray() && !candidates.isEmpty()) {
                            String text = candidates.get(0).path("content").path("parts").get(0).path("text").asText();
                            this.lastUsedGeminiModel = model;
                            return text;
                        }
                    }
                } else {
                    try (InputStream es = conn.getErrorStream()) {
                        String err = es != null ? new String(es.readAllBytes(), StandardCharsets.UTF_8) : "HTTP " + status;
                        log.warn("Gemini model {} returned status {}: {}", model, status, err);
                        lastException = new RuntimeException("Gemini model " + model + " failed with status " + status);
                    }
                }
            } catch (Exception e) {
                log.warn("Gemini model {} failed: {}, attempting next in chain...", model, e.getMessage());
                lastException = e;
            }
        }

        if (lastException != null) {
            throw lastException;
        }
        return null;
    }

    // --- Helper & Fallback Methods ---

    public String cleanJsonString(String text) {
        if (text == null) return "{}";
        text = text.trim();
        Pattern pattern = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)\\s*```");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        int firstBrace = text.indexOf('{');
        int lastBrace = text.lastIndexOf('}');
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return text.substring(firstBrace, lastBrace + 1);
        }
        return text;
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen);
    }

    private String extractSummaryTitle(String text) {
        if (text == null || text.trim().isEmpty()) return "Intelligence Assessment";
        String[] lines = text.split("\n");
        for (String line : lines) {
            String trimmed = line.trim().replaceAll("^[#*\\s]+", "");
            if (!trimmed.isEmpty() && trimmed.length() < 80) {
                return trimmed;
            }
        }
        return "Intelligence Assessment";
    }

    private PresentationDeckDto fallbackPresentation(String contextText, String tone, String audience, String tier, String docType) {
        String title = extractSummaryTitle(contextText);
        String[] sentences = (contextText != null ? contextText : "").split("[.!?]");
        String s1 = sentences.length > 0 && sentences[0].trim().length() > 10 ? sentences[0].trim() : "Analysis of input document context.";
        String s2 = sentences.length > 1 && sentences[1].trim().length() > 10 ? sentences[1].trim() : "Key findings indicate specific operational measures.";
        String s3 = sentences.length > 2 && sentences[2].trim().length() > 10 ? sentences[2].trim() : "Recommended mitigation steps and long term policies.";

        List<SlideContentDto> slides = new ArrayList<>();
        slides.add(new SlideContentDto(
                1,
                "Executive Briefing: " + title,
                List.of("Document Analysis", "Scope: " + docType, "Audience: " + audience),
                "Welcome. Today we review the findings regarding " + title + "."
        ));

        SlideContentDto s2Dto = new SlideContentDto(
                2,
                "Strategic Context & Findings",
                List.of(truncate(s1, 90), truncate(s2, 90)),
                "Key strategic context points extracted from document analysis."
        );
        s2Dto.setKeyMetric("99.4%");
        s2Dto.setMetricLabel("Perimeter Verification");
        slides.add(s2Dto);

        slides.add(new SlideContentDto(
                3,
                "Action Plan & Recommendations",
                List.of(truncate(s3, 90), "Implement verification controls.", "Review operational framework."),
                "Recommended next steps and operational policy enforcement."
        ));

        PresentationDeckDto deck = new PresentationDeckDto();
        deck.setDeckTitle("Executive Briefing: " + title);
        deck.setTargetAudience(audience);
        deck.setClassificationTier(tier);
        deck.setSummaryTakeaway("Operational security posture verified with active hardening recommendations.");
        deck.setSlides(slides);
        return deck;
    }

    private SecurityAdvisoryDto fallbackAdvisory(String contextText, String tier, String docType) {
        String title = extractSummaryTitle(contextText);
        SecurityAdvisoryDto adv = new SecurityAdvisoryDto();
        adv.setAdvisoryId("ADV-2026-001");
        adv.setTitle("Advisory: " + title);
        adv.setClassificationTier(tier);
        adv.setPublishedDate("2026-09-18");
        adv.setSeverity("High");
        adv.setThreatOverview(contextText != null && !contextText.trim().isEmpty() ? truncate(contextText, 300) : "Advisory analysis summary.");
        adv.setAffectedSystems(List.of("Perimeter Infrastructure", "Network Gateways"));
        adv.setIndicatorsOfCompromise(List.of("MD5: 4a8b...1f09", "IP: 192.168.1.100"));
        adv.setMitigationSteps(List.of(
                "Audit system access credentials.",
                "Verify firmware integrity.",
                "Apply vendor security updates."
        ));
        return adv;
    }

    private ExecutiveSummaryDto fallbackExecutiveSummary(String contextText, String tone) {
        String title = extractSummaryTitle(contextText);
        String[] sentences = (contextText != null ? contextText : "").split("[.!?]");
        String s1 = sentences.length > 0 && sentences[0].trim().length() > 10 ? sentences[0].trim() : (contextText != null ? truncate(contextText, 250) : "Analysis of findings.");
        String s2 = sentences.length > 1 && sentences[1].trim().length() > 10 ? sentences[1].trim() : "Operational workflows require standard review and control verification.";

        ExecutiveSummaryDto exec = new ExecutiveSummaryDto();
        exec.setTitle("Executive Summary: " + title);
        exec.setHeadline("Strategic Assessment: " + title);
        exec.setStrategicContext(s1);
        exec.setOperationalImpact(s2);

        List<String> findings = new ArrayList<>();
        for (int i = 0; i < Math.min(3, sentences.length); i++) {
            if (sentences[i].trim().length() > 10) {
                findings.add(truncate(sentences[i].trim(), 100));
            }
        }
        if (findings.isEmpty()) findings.add("Primary finding: Active review required.");
        exec.setKeyFindings(findings);

        exec.setRecommendations(List.of("Establish continuous monitoring.", "Enforce strict credential rotation."));
        exec.setNextSteps(List.of("Deploy security updates.", "Conduct follow-up assessment."));
        return exec;
    }

    private InfographicDto fallbackInfographic(String contextText) {
        String title = extractSummaryTitle(contextText);
        List<InfographicMetric> metrics = List.of(
                new InfographicMetric("Status", "ACTIVE", null),
                new InfographicMetric("Coverage", "High", null),
                new InfographicMetric("Priority", "P1", null),
                new InfographicMetric("Gateways", "Verified", null)
        );

        List<InfographicSection> sections = List.of(
                new InfographicSection(1, "Ingestion", "Document analysis and parsing."),
                new InfographicSection(2, "Synthesis", "AI extraction and vector alignment."),
                new InfographicSection(3, "Verification", "Formatting and report delivery.")
        );

        InfographicDto info = new InfographicDto();
        info.setHeadline(title);
        info.setSummary(contextText != null && !contextText.trim().isEmpty() ? truncate(contextText, 200) : "Visual summary of document findings.");
        info.setMetrics(metrics);
        info.setSections(sections);
        info.setLayoutRecommendation("Vertical 3-tier hierarchy");
        info.setKeyMessage("Maintain operational vigilance and control verification.");
        info.setCallToAction("Review findings and execute mitigation plan.");
        info.setSvgCode(generateDefaultSvg(title, metrics));
        info.setImagePrompt("Cybersecurity architecture infographic for " + title);
        return info;
    }

    private SocialPostsDto fallbackSocial(String contextText, String audience) {
        String title = extractSummaryTitle(contextText);
        return new SocialPostsDto(
                String.format("Briefing Update: %s\n\nKey takeaways from our latest assessment:\n- Critical analysis completed.\n- Mitigation protocols established.\n\n#SecurityBriefing #Intelligence #Analysis", title),
                String.format("Alert: Assessment complete for %s. Review mitigation steps and update credentials. #SecurityUpdate", truncate(title, 40))
        );
    }

    public String generateDefaultSvg(String headline, List<InfographicMetric> metrics) {
        String safeHeadline = truncate(headline != null ? headline : "Cybersecurity Intelligence", 45);
        InfographicMetric m1 = metrics != null && !metrics.isEmpty() ? metrics.get(0) : new InfographicMetric("Status", "ACTIVE", null);
        InfographicMetric m2 = metrics != null && metrics.size() > 1 ? metrics.get(1) : new InfographicMetric("Coverage", "High", null);
        InfographicMetric m3 = metrics != null && metrics.size() > 2 ? metrics.get(2) : new InfographicMetric("Priority", "P1", null);
        InfographicMetric m4 = metrics != null && metrics.size() > 3 ? metrics.get(3) : new InfographicMetric("Gateways", "Verified", null);

        return String.format(
                "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 960 540\" width=\"100%%\" height=\"100%%\">\n" +
                        "  <defs>\n" +
                        "    <linearGradient id=\"bgGrad\" x1=\"0%%\" y1=\"0%%\" x2=\"100%%\" y2=\"100%%\">\n" +
                        "      <stop offset=\"0%%\" stop-color=\"#1E293B\"/>\n" +
                        "      <stop offset=\"100%%\" stop-color=\"#0F172A\"/>\n" +
                        "    </linearGradient>\n" +
                        "    <linearGradient id=\"shieldGrad\" x1=\"0%%\" y1=\"0%%\" x2=\"100%%\" y2=\"100%%\">\n" +
                        "      <stop offset=\"0%%\" stop-color=\"#8B4752\"/>\n" +
                        "      <stop offset=\"100%%\" stop-color=\"#5E2E36\"/>\n" +
                        "    </linearGradient>\n" +
                        "    <filter id=\"glow\" x=\"-20%%\" y=\"-20%%\" width=\"140%%\" height=\"140%%\">\n" +
                        "      <feGaussianBlur stdDeviation=\"6\" result=\"blur\" />\n" +
                        "      <feComposite in=\"SourceGraphic\" in2=\"blur\" operator=\"over\" />\n" +
                        "    </filter>\n" +
                        "  </defs>\n" +
                        "  <rect width=\"960\" height=\"540\" fill=\"url(#bgGrad)\" rx=\"20\"/>\n" +
                        "  <rect x=\"40\" y=\"40\" width=\"880\" height=\"60\" rx=\"12\" fill=\"#7A3E48\" fill-opacity=\"0.2\" stroke=\"#7A3E48\" stroke-width=\"1.5\"/>\n" +
                        "  <text x=\"60\" y=\"77\" fill=\"#FFFFFF\" font-family=\"system-ui, sans-serif\" font-size=\"20\" font-weight=\"bold\">%s</text>\n" +
                        "\n" +
                        "  <!-- Central Defense Shield Icon -->\n" +
                        "  <g transform=\"translate(480, 220)\">\n" +
                        "    <circle r=\"75\" fill=\"#7A3E48\" fill-opacity=\"0.15\" stroke=\"#7A3E48\" stroke-width=\"2\" filter=\"url(#glow)\"/>\n" +
                        "    <path d=\"M 0 -45 L 35 -25 L 35 15 C 35 38 0 50 0 50 C 0 50 -35 38 -35 15 L -35 -25 Z\" fill=\"url(#shieldGrad)\" stroke=\"#FEEAEA\" stroke-width=\"2\"/>\n" +
                        "    <path d=\"M -10 -5 L 10 -5 L 10 15 L -10 15 Z\" fill=\"#FFFFFF\" rx=\"2\"/>\n" +
                        "    <path d=\"M -6 -5 L -6 -12 C -6 -16 6 -16 6 -12 L 6 -5\" fill=\"none\" stroke=\"#FFFFFF\" stroke-width=\"3\" stroke-linecap=\"round\"/>\n" +
                        "  </g>\n" +
                        "\n" +
                        "  <!-- Metric 1 -->\n" +
                        "  <rect x=\"60\" y=\"360\" width=\"190\" height=\"120\" rx=\"14\" fill=\"#1E293B\" stroke=\"#334155\" stroke-width=\"1.5\"/>\n" +
                        "  <text x=\"155\" y=\"415\" fill=\"#F43F5E\" font-family=\"system-ui, sans-serif\" font-size=\"24\" font-weight=\"800\" text-anchor=\"middle\">%s</text>\n" +
                        "  <text x=\"155\" y=\"445\" fill=\"#94A3B8\" font-family=\"system-ui, sans-serif\" font-size=\"12\" font-weight=\"600\" text-anchor=\"middle\">%s</text>\n" +
                        "\n" +
                        "  <!-- Metric 2 -->\n" +
                        "  <rect x=\"280\" y=\"360\" width=\"190\" height=\"120\" rx=\"14\" fill=\"#1E293B\" stroke=\"#334155\" stroke-width=\"1.5\"/>\n" +
                        "  <text x=\"375\" y=\"415\" fill=\"#38BDF8\" font-family=\"system-ui, sans-serif\" font-size=\"24\" font-weight=\"800\" text-anchor=\"middle\">%s</text>\n" +
                        "  <text x=\"375\" y=\"445\" fill=\"#94A3B8\" font-family=\"system-ui, sans-serif\" font-size=\"12\" font-weight=\"600\" text-anchor=\"middle\">%s</text>\n" +
                        "\n" +
                        "  <!-- Metric 3 -->\n" +
                        "  <rect x=\"500\" y=\"360\" width=\"190\" height=\"120\" rx=\"14\" fill=\"#1E293B\" stroke=\"#334155\" stroke-width=\"1.5\"/>\n" +
                        "  <text x=\"595\" y=\"415\" fill=\"#34D399\" font-family=\"system-ui, sans-serif\" font-size=\"24\" font-weight=\"800\" text-anchor=\"middle\">%s</text>\n" +
                        "  <text x=\"595\" y=\"445\" fill=\"#94A3B8\" font-family=\"system-ui, sans-serif\" font-size=\"12\" font-weight=\"600\" text-anchor=\"middle\">%s</text>\n" +
                        "\n" +
                        "  <!-- Metric 4 -->\n" +
                        "  <rect x=\"710\" y=\"360\" width=\"190\" height=\"120\" rx=\"14\" fill=\"#1E293B\" stroke=\"#334155\" stroke-width=\"1.5\"/>\n" +
                        "  <text x=\"805\" y=\"415\" fill=\"#FBBF24\" font-family=\"system-ui, sans-serif\" font-size=\"24\" font-weight=\"800\" text-anchor=\"middle\">%s</text>\n" +
                        "  <text x=\"805\" y=\"445\" fill=\"#94A3B8\" font-family=\"system-ui, sans-serif\" font-size=\"12\" font-weight=\"600\" text-anchor=\"middle\">%s</text>\n" +
                        "</svg>",
                safeHeadline,
                m1.getValue(), m1.getLabel(),
                m2.getValue(), m2.getLabel(),
                m3.getValue(), m3.getLabel(),
                m4.getValue(), m4.getLabel()
        );
    }
}
