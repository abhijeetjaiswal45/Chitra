package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InfographicMetric {
    private String label = "Indicator";
    private String value = "Active";
    private String context;

    public InfographicMetric() {}

    public InfographicMetric(String label, String value, String context) {
        this.label = label;
        this.value = value;
        this.context = context;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }
}
