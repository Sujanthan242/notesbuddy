package com.sujanthan.notesbuddy.controller;

import com.sujanthan.notesbuddy.dto.ApiDtos.AskRequest;
import com.sujanthan.notesbuddy.dto.ApiDtos.AskResponse;
import com.sujanthan.notesbuddy.dto.ApiDtos.StatusDto;
import com.sujanthan.notesbuddy.model.AppUser;
import com.sujanthan.notesbuddy.repository.ChunkRepository;
import com.sujanthan.notesbuddy.repository.DocumentRepository;
import com.sujanthan.notesbuddy.service.AiAnswerService;
import com.sujanthan.notesbuddy.service.ChatService;
import com.sujanthan.notesbuddy.service.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatService chatService;
    private final AiAnswerService aiAnswerService;
    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;
    private final CurrentUser currentUser;

    public ChatController(ChatService chatService, AiAnswerService aiAnswerService,
                          DocumentRepository documentRepository, ChunkRepository chunkRepository,
                          CurrentUser currentUser) {
        this.chatService = chatService;
        this.aiAnswerService = aiAnswerService;
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.currentUser = currentUser;
    }

    @PostMapping("/chat/ask")
    public AskResponse ask(Authentication auth, @RequestBody AskRequest request) {
        String question = request.question() == null ? "" : request.question().trim();
        if (question.length() < 3 || question.length() > 500)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Question must be 3 to 500 characters.");
        return chatService.ask(currentUser.get(auth), question);
    }

    @GetMapping("/status")
    public StatusDto status(Authentication auth) {
        AppUser user = currentUser.get(auth);
        return new StatusDto(aiAnswerService.mode(),
                documentRepository.countByOwner(user), chunkRepository.countByDocumentOwner(user));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<Map<String, String>> handle(ResponseStatusException e) {
        return org.springframework.http.ResponseEntity.status(e.getStatusCode())
                .body(Map.of("error", e.getReason() == null ? "Request failed." : e.getReason()));
    }
}
