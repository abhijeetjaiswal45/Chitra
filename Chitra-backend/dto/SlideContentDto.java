package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SlideContentDto {
    @JsonProperty("slide_number")
    private int slideNumber = 1;

    private String title = "Overview";

    @JsonProperty("layout_type")
    private String layoutType = "Two_Column";

    private String header;

    @JsonProperty("bullet_points")
    private List<String> bulletPoints = new ArrayList<>();

    @JsonProperty("key_metric")
    private String keyMetric;

    @JsonProperty("metric_label")
    private String metricLabel;

    @JsonProperty("speaker_notes")
    private String speakerNotes;

    public SlideContentDto() {}

    public SlideContentDto(int slideNumber, String title, List<String> bulletPoints, String speakerNotes) {
        this.slideNumber = slideNumber;
        this.title = title;
        this.bulletPoints = bulletPoints != null ? bulletPoints : new ArrayList<>();
        this.speakerNotes = speakerNotes;
    }

    public int getSlideNumber() {
        return slideNumber;
    }

    public void setSlideNumber(int slideNumber) {
        this.slideNumber = slideNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "Overview";
    }

    public String getLayoutType() {
        return layoutType;
    }

    public void setLayoutType(String layoutType) {
        this.layoutType = layoutType;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public List<String> getBulletPoints() {
        return bulletPoints;
    }

    public void setBulletPoints(List<String> bulletPoints) {
        this.bulletPoints = bulletPoints != null ? bulletPoints : new ArrayList<>();
    }

    public String getKeyMetric() {
        return keyMetric;
    }

    public void setKeyMetric(String keyMetric) {
        this.keyMetric = keyMetric;
    }

    public String getMetricLabel() {
        return metricLabel;
    }

    public void setMetricLabel(String metricLabel) {
        this.metricLabel = metricLabel;
    }

    public String getSpeakerNotes() {
        return speakerNotes;
    }

    public void setSpeakerNotes(String speakerNotes) {
        this.speakerNotes = speakerNotes;
    }
}
