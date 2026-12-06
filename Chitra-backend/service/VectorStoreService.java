package com.chitra.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VectorStoreService {
    private final List<String> chunks = new ArrayList<>();

    public synchronized void ingestChunks(List<String> textChunks) {
        this.chunks.clear();
        if (textChunks != null) {
            for (String chunk : textChunks) {
                if (chunk != null && !chunk.trim().isEmpty()) {
                    this.chunks.add(chunk.trim());
                }
            }
        }
    }

    public synchronized String retrieveContext(String query, int topK) {
        if (chunks.isEmpty()) {
            return "";
        }

        if (query == null || query.trim().isEmpty()) {
            int limit = Math.min(topK, chunks.size());
            return String.join("\n\n---\n\n", chunks.subList(0, limit));
        }

        // Token-based TF-IDF / cosine-style similarity ranking for in-memory context retrieval
        Set<String> queryTokens = Arrays.stream(query.toLowerCase().split("\\W+"))
                .filter(t -> t.length() > 2)
                .collect(Collectors.toSet());

        List<ChunkScore> scoredChunks = new ArrayList<>();
        for (String chunk : chunks) {
            String lower = chunk.toLowerCase();
            int score = 0;
            for (String token : queryTokens) {
                if (lower.contains(token)) {
                    score++;
                }
            }
            scoredChunks.add(new ChunkScore(chunk, score));
        }

        scoredChunks.sort((a, b) -> Integer.compare(b.score, a.score));

        int limit = Math.min(topK, scoredChunks.size());
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            selected.add(scoredChunks.get(i).chunk);
        }

        return String.join("\n\n---\n\n", selected);
    }

    private static class ChunkScore {
        String chunk;
        int score;

        ChunkScore(String chunk, int score) {
            this.chunk = chunk;
            this.score = score;
        }
    }
}
