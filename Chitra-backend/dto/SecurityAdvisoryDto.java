package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SecurityAdvisoryDto {
    @JsonProperty("advisory_id")
    private String advisoryId = "CHITRA-ADV-2026-01";

    private String title = "Security Advisory";

    private String severity = "High";

    @JsonProperty("classification_tier")
    private String classificationTier = "PUBLIC";

    @JsonProperty("affected_systems")
    private List<String> affectedSystems = new ArrayList<>();

    @JsonProperty("threat_overview")
    private String threatOverview = "Security assessment identified perimeter device vulnerabilities.";

    @JsonProperty("indicators_of_compromise")
    private List<String> indicatorsOfCompromise = new ArrayList<>();

    @JsonProperty("mitigation_steps")
    private List<String> mitigationSteps = new ArrayList<>();

    @JsonProperty("published_date")
    private String publishedDate = "2026-09-17";

    public SecurityAdvisoryDto() {}

    public String getAdvisoryId() {
        return advisoryId;
    }

    public void setAdvisoryId(String advisoryId) {
        this.advisoryId = advisoryId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "Security Advisory";
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity != null ? severity : "High";
    }

    public String getClassificationTier() {
        return classificationTier;
    }

    public void setClassificationTier(String classificationTier) {
        this.classificationTier = classificationTier;
    }

    public List<String> getAffectedSystems() {
        return affectedSystems;
    }

    public void setAffectedSystems(List<String> affectedSystems) {
        this.affectedSystems = affectedSystems != null ? affectedSystems : new ArrayList<>();
    }

    public String getThreatOverview() {
        return threatOverview;
    }

    public void setThreatOverview(String threatOverview) {
        this.threatOverview = threatOverview;
    }

    public List<String> getIndicatorsOfCompromise() {
        return indicatorsOfCompromise;
    }

    public void setIndicatorsOfCompromise(List<String> indicatorsOfCompromise) {
        this.indicatorsOfCompromise = indicatorsOfCompromise != null ? indicatorsOfCompromise : new ArrayList<>();
    }

    public List<String> getMitigationSteps() {
        return mitigationSteps;
    }

    public void setMitigationSteps(List<String> mitigationSteps) {
        this.mitigationSteps = mitigationSteps != null ? mitigationSteps : new ArrayList<>();
    }

    public String getPublishedDate() {
        return publishedDate;
    }

    public void setPublishedDate(String publishedDate) {
        this.publishedDate = publishedDate;
    }
}
