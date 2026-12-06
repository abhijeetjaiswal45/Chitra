package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExecutiveSummaryDto {
    private String title = "Executive Intelligence Briefing";
    private String headline = "Security Posture & Action Assessment";

    @JsonProperty("strategic_context")
    private String strategicContext = "Analysis of identified operational findings and mitigation vectors.";

    @JsonProperty("operational_impact")
    private String operationalImpact = "No confirmed exfiltration; perimeter device updates recommended.";

    @JsonProperty("key_findings")
    private List<String> keyFindings = new ArrayList<>();

    private List<String> recommendations = new ArrayList<>();

    @JsonProperty("next_steps")
    private List<String> nextSteps = new ArrayList<>();

    public ExecutiveSummaryDto() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "Executive Intelligence Briefing";
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getStrategicContext() {
        return strategicContext;
    }

    public void setStrategicContext(String strategicContext) {
        this.strategicContext = strategicContext;
    }

    public String getOperationalImpact() {
        return operationalImpact;
    }

    public void setOperationalImpact(String operationalImpact) {
        this.operationalImpact = operationalImpact;
    }

    public List<String> getKeyFindings() {
        return keyFindings;
    }

    public void setKeyFindings(List<String> keyFindings) {
        this.keyFindings = keyFindings != null ? keyFindings : new ArrayList<>();
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations != null ? recommendations : new ArrayList<>();
    }

    public List<String> getNextSteps() {
        return nextSteps;
    }

    public void setNextSteps(List<String> nextSteps) {
        this.nextSteps = nextSteps != null ? nextSteps : new ArrayList<>();
    }
}
