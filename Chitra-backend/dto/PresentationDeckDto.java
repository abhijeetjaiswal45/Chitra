package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PresentationDeckDto {
    @JsonProperty("deck_title")
    private String deckTitle = "Intelligence Briefing Deck";

    @JsonProperty("target_audience")
    private String targetAudience = "Common Public";

    @JsonProperty("classification_tier")
    private String classificationTier = "PUBLIC";

    @JsonProperty("summary_takeaway")
    private String summaryTakeaway;

    private List<SlideContentDto> slides = new ArrayList<>();

    public PresentationDeckDto() {}

    public String getDeckTitle() {
        return deckTitle;
    }

    public void setDeckTitle(String deckTitle) {
        this.deckTitle = deckTitle != null ? deckTitle : "Intelligence Briefing Deck";
    }

    public String getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public String getClassificationTier() {
        return classificationTier;
    }

    public void setClassificationTier(String classificationTier) {
        this.classificationTier = classificationTier;
    }

    public String getSummaryTakeaway() {
        return summaryTakeaway;
    }

    public void setSummaryTakeaway(String summaryTakeaway) {
        this.summaryTakeaway = summaryTakeaway;
    }

    public List<SlideContentDto> getSlides() {
        return slides;
    }

    public void setSlides(List<SlideContentDto> slides) {
        this.slides = slides != null ? slides : new ArrayList<>();
    }
}
