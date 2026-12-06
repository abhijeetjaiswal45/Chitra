package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DocumentAnalysisMetadata {
    @JsonProperty("detected_type")
    private String detectedType = "General Report";

    @JsonProperty("key_entities")
    private List<String> keyEntities = new ArrayList<>();

    private String urgency = "Medium";

    public DocumentAnalysisMetadata() {}

    public DocumentAnalysisMetadata(String detectedType, List<String> keyEntities, String urgency) {
        this.detectedType = detectedType;
        this.keyEntities = keyEntities != null ? keyEntities : new ArrayList<>();
        this.urgency = urgency;
    }

    public String getDetectedType() {
        return detectedType;
    }

    public void setDetectedType(String detectedType) {
        this.detectedType = detectedType;
    }

    public List<String> getKeyEntities() {
        return keyEntities;
    }

    public void setKeyEntities(List<String> keyEntities) {
        this.keyEntities = keyEntities != null ? keyEntities : new ArrayList<>();
    }

    public String getUrgency() {
        return urgency;
    }

    public void setUrgency(String urgency) {
        this.urgency = urgency;
    }
}
