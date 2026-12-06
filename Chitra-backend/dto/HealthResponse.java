package com.chitra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class HealthResponse {
    private String status = "healthy";
    private String engine = "NITROUS ENGINE (CHITRA)";

    @JsonProperty("offline_llm")
    private OfflineLlmInfo offlineLlm;

    @JsonProperty("online_llm")
    private OnlineLlmInfo onlineLlm;

    public HealthResponse() {}

    public HealthResponse(OfflineLlmInfo offlineLlm, OnlineLlmInfo onlineLlm) {
        this.status = "healthy";
        this.engine = "NITROUS ENGINE (CHITRA)";
        this.offlineLlm = offlineLlm;
        this.onlineLlm = onlineLlm;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEngine() {
        return engine;
    }

    public void setEngine(String engine) {
        this.engine = engine;
    }

    public OfflineLlmInfo getOfflineLlm() {
        return offlineLlm;
    }

    public void setOfflineLlm(OfflineLlmInfo offlineLlm) {
        this.offlineLlm = offlineLlm;
    }

    public OnlineLlmInfo getOnlineLlm() {
        return onlineLlm;
    }

    public void setOnlineLlm(OnlineLlmInfo onlineLlm) {
        this.onlineLlm = onlineLlm;
    }

    public static class OfflineLlmInfo {
        private boolean available;
        private String model;
        private String endpoint;

        public OfflineLlmInfo() {}

        public OfflineLlmInfo(boolean available, String model, String endpoint) {
            this.available = available;
            this.model = model;
            this.endpoint = endpoint;
        }

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }
    }

    public static class OnlineLlmInfo {
        private boolean available;
        private String model;

        @JsonProperty("models_chain")
        private List<String> modelsChain;

        public OnlineLlmInfo() {}

        public OnlineLlmInfo(boolean available, String model, List<String> modelsChain) {
            this.available = available;
            this.model = model;
            this.modelsChain = modelsChain;
        }

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public List<String> getModelsChain() {
            return modelsChain;
        }

        public void setModelsChain(List<String> modelsChain) {
            this.modelsChain = modelsChain;
        }
    }
}
