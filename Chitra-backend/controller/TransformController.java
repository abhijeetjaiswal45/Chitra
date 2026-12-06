package com.chitra.controller;

import com.chitra.dto.*;
import com.chitra.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class TransformController {
    private static final Logger log = LoggerFactory.getLogger(TransformController.class);

    private final DocumentParserService parserService;
    private final VectorStoreService vectorStoreService;
    private final LlmEngineService llmEngineService;
    private final PptxGeneratorService pptxGeneratorService;
    private final PdfGeneratorService pdfGeneratorService;

    @Value("${artifact.dir:${ARTIFACT_DIR:./artifacts}}")
    private String artifactDir;

    public TransformController(
            DocumentParserService parserService,
            VectorStoreService vectorStoreService,
            LlmEngineService llmEngineService,
            PptxGeneratorService pptxGeneratorService,
            PdfGeneratorService pdfGeneratorService
    ) {
        this.parserService = parserService;
        this.vectorStoreService = vectorStoreService;
        this.llmEngineService = llmEngineService;
        this.pptxGeneratorService = pptxGeneratorService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @PostMapping(value = "/transform", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TransformResponse> transformDocument(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "prompt_text", required = false) String promptText,
            @RequestParam(value = "model_mode", defaultValue = "offline") String modelMode,
            @RequestParam(value = "document_type", defaultValue = "Auto-Detect") String documentType,
            @RequestParam(value = "tone", defaultValue = "Executive Briefing") String tone,
            @RequestParam(value = "target_audience", defaultValue = "Common Public") String targetAudience,
            @RequestParam(value = "classification_tier", defaultValue = "RESTRICTED") String classificationTier,
            @RequestParam(value = "deliverable_formats", defaultValue = "all") String deliverableFormats
    ) {
        long startTime = System.currentTimeMillis();

        // Ensure artifact directory exists
        File dir = new File(artifactDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            String contextText = "";
            String baseName = "Document";

            if (file != null && !file.isEmpty()) {
                byte[] fileBytes = file.getBytes();
                String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
                List<Map<String, Object>> pages = parserService.extractTextFromFile(fileBytes, filename);
                List<String> chunks = new ArrayList<>();
                for (Map<String, Object> p : pages) {
                    Object content = p.get("content");
                    if (content != null && !content.toString().trim().isEmpty()) {
                        chunks.add(content.toString().trim());
                    }
                }
                contextText = String.join("\n\n", chunks);
                vectorStoreService.ingestChunks(chunks);

                String nameWithoutExt = filename;
                int dotIdx = filename.lastIndexOf('.');
                if (dotIdx > 0) {
                    nameWithoutExt = filename.substring(0, dotIdx);
                }
                baseName = nameWithoutExt.replace(" ", "_");
            }

            if (contextText.isEmpty() && promptText != null && !promptText.trim().isEmpty()) {
                contextText = promptText.trim();
                baseName = "Prompt_Analysis";
                vectorStoreService.ingestChunks(List.of(contextText));
            }

            if (contextText.isEmpty()) {
                contextText = "Security advisory: Perimeter network gateways require firmware verification and access credential rotation.";
                vectorStoreService.ingestChunks(List.of(contextText));
            }

            // Document type reasoning & classification
            DocumentAnalysisMetadata docAnalysis = llmEngineService.analyzeDocumentType(contextText, documentType, modelMode);

            // Parse requested deliverables
            List<String> formatsList = Arrays.stream(deliverableFormats.split(","))
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .toList();
            boolean generateAll = formatsList.contains("all") || formatsList.isEmpty();

            long timestamp = System.currentTimeMillis() / 1000;
            String pptxUrl = null;
            String pdfUrl = null;
            PresentationDeckDto deckStructure = null;
            SecurityAdvisoryDto advisoryStructure = null;
            ExecutiveSummaryDto execSummary = null;
            InfographicDto infographicData = null;
            SocialPostsDto socialPosts = null;

            // 1. Presentation Deck with Speaker Notes
            if (generateAll || formatsList.contains("presentation") || formatsList.contains("pptx")) {
                deckStructure = llmEngineService.generatePresentationStructure(
                        contextText,
                        tone,
                        targetAudience,
                        classificationTier,
                        docAnalysis.getDetectedType(),
                        modelMode
                );
                String pptxFilename = String.format("deck_%s_%d.pptx", baseName, timestamp);
                String pptxPath = new File(dir, pptxFilename).getAbsolutePath();
                pptxGeneratorService.createDeck(deckStructure, pptxPath);
                pptxUrl = "/api/v1/download/" + pptxFilename;
            }

            // 2. Security Advisory PDF
            if (generateAll || formatsList.contains("advisory") || formatsList.contains("pdf")) {
                advisoryStructure = llmEngineService.generateAdvisoryStructure(
                        contextText,
                        classificationTier,
                        docAnalysis.getDetectedType(),
                        modelMode
                );
                String pdfFilename = String.format("advisory_%s_%d.pdf", baseName, timestamp);
                String pdfPath = new File(dir, pdfFilename).getAbsolutePath();
                pdfGeneratorService.createAdvisoryPdf(advisoryStructure, pdfPath);
                pdfUrl = "/api/v1/download/" + pdfFilename;
            }

            // 3. Executive Summary
            if (generateAll || formatsList.contains("executive_summary")) {
                execSummary = llmEngineService.generateExecutiveSummary(contextText, tone, modelMode);
            }

            // 4. Infographic Content
            if (generateAll || formatsList.contains("infographic") || formatsList.contains("visual")) {
                infographicData = llmEngineService.generateInfographicData(contextText, modelMode);
            }

            // 5. Social Posts (LinkedIn & Twitter/X)
            if (generateAll || formatsList.contains("linkedin") || formatsList.contains("twitter") || formatsList.contains("social_text")) {
                socialPosts = llmEngineService.generateSocialPosts(contextText, targetAudience, modelMode);
            }

            double elapsed = Math.round((System.currentTimeMillis() - startTime) / 10.0) / 100.0;

            String primaryTitle = baseName;
            if (deckStructure != null && deckStructure.getDeckTitle() != null) {
                primaryTitle = deckStructure.getDeckTitle();
            } else if (execSummary != null && execSummary.getTitle() != null) {
                primaryTitle = execSummary.getTitle();
            } else if (advisoryStructure != null && advisoryStructure.getTitle() != null) {
                primaryTitle = advisoryStructure.getTitle();
            }

            String modelName = llmEngineService.getActiveModelName(modelMode);

            TransformResponse response = new TransformResponse();
            response.setStatus("success");
            response.setTitle(primaryTitle);
            response.setSlideCount(deckStructure != null && deckStructure.getSlides() != null ? deckStructure.getSlides().size() : 0);
            response.setClassificationTier(classificationTier);
            response.setPptxDownloadUrl(pptxUrl);
            response.setPdfDownloadUrl(pdfUrl);
            response.setDeckStructure(deckStructure);
            response.setAdvisoryStructure(advisoryStructure);
            response.setExecutiveSummary(execSummary);
            response.setInfographic(infographicData);
            response.setSocialPosts(socialPosts);
            response.setAnalysisMetadata(docAnalysis);
            response.setProcessingTimeSeconds(elapsed);
            response.setModelUsed(modelName);
            response.setModelMode(modelMode);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Transform operation failed: {}", e.getMessage(), e);
            String errMsg = e.getMessage() != null ? e.getMessage() : "Unknown transformation error";
            if (!errMsg.startsWith("Error:")) {
                errMsg = "Error: " + errMsg;
            }
            HttpStatus status = (errMsg.contains("not reachable") || errMsg.contains("Ollama"))
                    ? HttpStatus.SERVICE_UNAVAILABLE
                    : HttpStatus.INTERNAL_SERVER_ERROR;

            throw new ResponseStatusException(status, errMsg);
        }
    }
}
