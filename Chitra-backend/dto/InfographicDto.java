package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InfographicDto {
    private String headline = "Cyber Defense & Intelligence Dashboard";
    private String summary = "Key telemetry and remediation metrics.";
    private List<InfographicMetric> metrics = new ArrayList<>();
    private List<InfographicSection> sections = new ArrayList<>();

    @JsonProperty("layout_recommendation")
    private String layoutRecommendation = "Three-tier card structure.";

    @JsonProperty("key_message")
    private String keyMessage = "Proactive perimeter hardening prevents unauthorized access.";

    @JsonProperty("call_to_action")
    private String callToAction = "Audit connected devices and apply updates.";

    @JsonProperty("svg_code")
    private String svgCode;

    @JsonProperty("image_prompt")
    private String imagePrompt;

    public InfographicDto() {}

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline != null ? headline : "Cyber Defense & Intelligence Dashboard";
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<InfographicMetric> getMetrics() {
        return metrics;
    }

    public void setMetrics(List<InfographicMetric> metrics) {
        this.metrics = metrics != null ? metrics : new ArrayList<>();
    }

    public List<InfographicSection> getSections() {
        return sections;
    }

    public void setSections(List<InfographicSection> sections) {
        this.sections = sections != null ? sections : new ArrayList<>();
    }

    public String getLayoutRecommendation() {
        return layoutRecommendation;
    }

    public void setLayoutRecommendation(String layoutRecommendation) {
        this.layoutRecommendation = layoutRecommendation;
    }

    public String getKeyMessage() {
        return keyMessage;
    }

    public void setKeyMessage(String keyMessage) {
        this.keyMessage = keyMessage;
    }

    public String getCallToAction() {
        return callToAction;
    }

    public void setCallToAction(String callToAction) {
        this.callToAction = callToAction;
    }

    public String getSvgCode() {
        return svgCode;
    }

    public void setSvgCode(String svgCode) {
        this.svgCode = svgCode;
    }

    public String getImagePrompt() {
        return imagePrompt;
    }

    public void setImagePrompt(String imagePrompt) {
        this.imagePrompt = imagePrompt;
    }
}
