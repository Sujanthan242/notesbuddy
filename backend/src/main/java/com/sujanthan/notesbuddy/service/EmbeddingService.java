package com.sujanthan.notesbuddy.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

// Local hashing embedding: turns text into a fixed-size vector without any
// paid API, so the app runs anywhere. Swap this class for a provider
// embedding model (Gemini/OpenAI) without touching the rest of the code.
@Service
public class EmbeddingService {
    private static final int DIMENSIONS = 256;

    public double[] embed(String text) {
        double[] vector = new double[DIMENSIONS];
        for (String word : tokenize(text)) {
            vector[Math.floorMod(word.hashCode(), DIMENSIONS)] += 1.0;
        }
        double length = Math.sqrt(Arrays.stream(vector).map(v -> v * v).sum());
        if (length > 0) {
            for (int i = 0; i < DIMENSIONS; i++) vector[i] /= length;
        }
        return vector;
    }

    public String toStored(double[] vector) {
        return Arrays.stream(vector)
                .mapToObj(v -> String.format(Locale.US, "%.5f", v))
                .collect(Collectors.joining(","));
    }

    public double[] fromStored(String stored) {
        return Arrays.stream(stored.split(",")).mapToDouble(Double::parseDouble).toArray();
    }

    public double cosine(double[] a, double[] b) {
        double dot = 0;
        for (int i = 0; i < Math.min(a.length, b.length); i++) dot += a[i] * b[i];
        return dot; // vectors are already normalised
    }

    public List<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(w -> w.length() > 2)
                .toList();
    }
}
