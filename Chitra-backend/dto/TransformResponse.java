package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransformResponse {
    private String status = "success";
    private String title;

    @JsonProperty("slide_count")
    private int slideCount;

    @JsonProperty("classification_tier")
    private String classificationTier = "PUBLIC";

    @JsonProperty("pptx_download_url")
    private String pptxDownloadUrl;

    @JsonProperty("pdf_download_url")
    private String pdfDownloadUrl;

    @JsonProperty("deck_structure")
    private PresentationDeckDto deckStructure;

    @JsonProperty("advisory_structure")
    private SecurityAdvisoryDto advisoryStructure;

    @JsonProperty("executive_summary")
    private ExecutiveSummaryDto executiveSummary;

    private InfographicDto infographic;

    @JsonProperty("social_posts")
    private SocialPostsDto socialPosts;

    @JsonProperty("analysis_metadata")
    private DocumentAnalysisMetadata analysisMetadata;

    @JsonProperty("processing_time_seconds")
    private Double processingTimeSeconds;

    @JsonProperty("model_used")
    private String modelUsed;

    @JsonProperty("model_mode")
    private String modelMode;

    public TransformResponse() {}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getSlideCount() {
        return slideCount;
    }

    public void setSlideCount(int slideCount) {
        this.slideCount = slideCount;
    }

    public String getClassificationTier() {
        return classificationTier;
    }

    public void setClassificationTier(String classificationTier) {
        this.classificationTier = classificationTier;
    }

    public String getPptxDownloadUrl() {
        return pptxDownloadUrl;
    }

    public void setPptxDownloadUrl(String pptxDownloadUrl) {
        this.pptxDownloadUrl = pptxDownloadUrl;
    }

    public String getPdfDownloadUrl() {
        return pdfDownloadUrl;
    }

    public void setPdfDownloadUrl(String pdfDownloadUrl) {
        this.pdfDownloadUrl = pdfDownloadUrl;
    }

    public PresentationDeckDto getDeckStructure() {
        return deckStructure;
    }

    public void setDeckStructure(PresentationDeckDto deckStructure) {
        this.deckStructure = deckStructure;
    }

    public SecurityAdvisoryDto getAdvisoryStructure() {
        return advisoryStructure;
    }

    public void setAdvisoryStructure(SecurityAdvisoryDto advisoryStructure) {
        this.advisoryStructure = advisoryStructure;
    }

    public ExecutiveSummaryDto getExecutiveSummary() {
        return executiveSummary;
    }

    public void setExecutiveSummary(ExecutiveSummaryDto executiveSummary) {
        this.executiveSummary = executiveSummary;
    }

    public InfographicDto getInfographic() {
        return infographic;
    }

    public void setInfographic(InfographicDto infographic) {
        this.infographic = infographic;
    }

    public SocialPostsDto getSocialPosts() {
        return socialPosts;
    }

    public void setSocialPosts(SocialPostsDto socialPosts) {
        this.socialPosts = socialPosts;
    }

    public DocumentAnalysisMetadata getAnalysisMetadata() {
        return analysisMetadata;
    }

    public void setAnalysisMetadata(DocumentAnalysisMetadata analysisMetadata) {
        this.analysisMetadata = analysisMetadata;
    }

    public Double getProcessingTimeSeconds() {
        return processingTimeSeconds;
    }

    public void setProcessingTimeSeconds(Double processingTimeSeconds) {
        this.processingTimeSeconds = processingTimeSeconds;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    public void setModelUsed(String modelUsed) {
        this.modelUsed = modelUsed;
    }

    public String getModelMode() {
        return modelMode;
    }

    public void setModelMode(String modelMode) {
        this.modelMode = modelMode;
    }
}
