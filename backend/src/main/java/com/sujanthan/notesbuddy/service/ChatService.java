package com.sujanthan.notesbuddy.service;

import com.sujanthan.notesbuddy.dto.ApiDtos.AskResponse;
import com.sujanthan.notesbuddy.dto.ApiDtos.SourceDto;
import com.sujanthan.notesbuddy.model.AppUser;
import com.sujanthan.notesbuddy.model.DocumentChunk;
import com.sujanthan.notesbuddy.repository.ChunkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class ChatService {
    private static final int TOP_K = 4;
    private static final double MIN_SCORE = 0.05;

    private final ChunkRepository chunkRepository;
    private final EmbeddingService embeddingService;
    private final AiAnswerService aiAnswerService;

    public ChatService(ChunkRepository chunkRepository, EmbeddingService embeddingService,
                       AiAnswerService aiAnswerService) {
        this.chunkRepository = chunkRepository;
        this.embeddingService = embeddingService;
        this.aiAnswerService = aiAnswerService;
    }

    // Retrieval step of RAG: embed the question, rank every chunk by cosine
    // similarity, then hand the best matches to the answer service.
    @Transactional(readOnly = true)
    public AskResponse ask(AppUser owner, String question) {
        double[] questionVector = embeddingService.embed(question);
        List<SourceDto> sources = chunkRepository.findByDocumentOwnerOrderByIdAsc(owner).stream()
                .map(chunk -> toSource(chunk, embeddingService.cosine(
                        questionVector, embeddingService.fromStored(chunk.getEmbedding()))))
                .filter(s -> s.score() >= MIN_SCORE)
                .sorted(Comparator.comparingDouble(SourceDto::score).reversed())
                .limit(TOP_K)
                .toList();

        String answer = aiAnswerService.answer(question, sources);
        return new AskResponse(answer, aiAnswerService.mode(), sources);
    }

    private SourceDto toSource(DocumentChunk chunk, double score) {
        String content = chunk.getContent();
        String excerpt = content.length() > 500 ? content.substring(0, 500) + "..." : content;
        return new SourceDto(chunk.getDocument().getFileName(), chunk.getChunkIndex(),
                excerpt, Math.round(score * 1000.0) / 1000.0);
    }
}
