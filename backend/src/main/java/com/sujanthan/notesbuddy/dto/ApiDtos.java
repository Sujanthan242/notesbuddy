package com.sujanthan.notesbuddy.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ApiDtos {
    public record DocumentDto(Long id, String fileName, String fileType,
                              int chunkCount, LocalDateTime uploadedAt) {}
    public record AskRequest(String question) {}
    public record SourceDto(String documentName, int chunkIndex, String excerpt, double score) {}
    public record AskResponse(String answer, String mode, List<SourceDto> sources) {}
    public record StatusDto(String aiMode, long documentCount, long chunkCount) {}
    public record RegisterRequest(String name, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token, String name, String email) {}
}
