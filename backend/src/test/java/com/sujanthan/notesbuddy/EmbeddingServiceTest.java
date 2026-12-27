package com.sujanthan.notesbuddy;

import com.sujanthan.notesbuddy.service.EmbeddingService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EmbeddingServiceTest {
    private final EmbeddingService service = new EmbeddingService();

    @Test
    void similarTextScoresHigherThanUnrelatedText() {
        double[] question = service.embed("What is dependency injection in Spring?");
        double[] related = service.embed("Spring dependency injection creates objects and wires them together.");
        double[] unrelated = service.embed("Photosynthesis converts sunlight into energy in plants.");

        assertTrue(service.cosine(question, related) > service.cosine(question, unrelated));
    }
}
