package com.sujanthan.notesbuddy.service;

import com.sujanthan.notesbuddy.dto.ApiDtos.DocumentDto;
import com.sujanthan.notesbuddy.model.AppUser;
import com.sujanthan.notesbuddy.model.DocumentChunk;
import com.sujanthan.notesbuddy.model.StudyDocument;
import com.sujanthan.notesbuddy.repository.DocumentRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentService {
    private static final int CHUNK_SIZE = 800;
    private static final int CHUNK_OVERLAP = 120;

    private final DocumentRepository documentRepository;
    private final EmbeddingService embeddingService;

    public DocumentService(DocumentRepository documentRepository, EmbeddingService embeddingService) {
        this.documentRepository = documentRepository;
        this.embeddingService = embeddingService;
    }

    @Transactional
    public DocumentDto upload(AppUser owner, MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 10 * 1024 * 1024)
            throw new IllegalArgumentException("File must be between 1 byte and 10 MB.");
        String raw = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        // Keep only the file name, never a path from the uploader.
        String name = raw.replaceAll(".*[/\\\\]", "").trim();
        String lower = name.toLowerCase();
        if (!(lower.endsWith(".pdf") || lower.endsWith(".txt") || lower.endsWith(".md")))
            throw new IllegalArgumentException("Only PDF, .txt or .md notes are allowed.");
        byte[] head = file.getBytes();
        if (lower.endsWith(".pdf") && !(head.length > 4 && head[0] == '%' && head[1] == 'P'))
            throw new IllegalArgumentException("This file is not a real PDF.");
        String text = extractText(file, name);
        if (text.isBlank()) {
            throw new IllegalArgumentException("No readable text found in this file.");
        }

        StudyDocument document = new StudyDocument();
        document.setFileName(name);
        document.setFileType(lower.endsWith(".pdf") ? "PDF" : "TEXT");
        document.setOwner(owner);

        List<String> pieces = chunk(text);
        for (int i = 0; i < pieces.size(); i++) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setChunkIndex(i + 1);
            chunk.setContent(pieces.get(i));
            chunk.setEmbedding(embeddingService.toStored(embeddingService.embed(pieces.get(i))));
            chunk.setDocument(document);
            document.getChunks().add(chunk);
        }
        document.setChunkCount(pieces.size());
        return toDto(documentRepository.save(document));
    }

    public List<DocumentDto> list(AppUser owner) {
        return documentRepository.findByOwnerOrderByUploadedAtDesc(owner).stream().map(this::toDto).toList();
    }

    @Transactional
    public void delete(AppUser owner, Long id) {
        // Another user's document looks the same as a missing one: 404.
        StudyDocument doc = documentRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Document not found."));
        documentRepository.delete(doc);
    }

    private String extractText(MultipartFile file, String name) throws IOException {
        if (name.toLowerCase().endsWith(".pdf")) {
            try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {
                return new PDFTextStripper().getText(pdf);
            }
        }
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    // Split into overlapping chunks so an answer near a boundary is not lost.
    List<String> chunk(String text) {
        String clean = text.replaceAll("\\s+", " ").trim();
        List<String> pieces = new ArrayList<>();
        int start = 0;
        while (start < clean.length()) {
            int end = Math.min(start + CHUNK_SIZE, clean.length());
            pieces.add(clean.substring(start, end).trim());
            if (end == clean.length()) break;
            start = end - CHUNK_OVERLAP;
        }
        return pieces;
    }

    private DocumentDto toDto(StudyDocument d) {
        return new DocumentDto(d.getId(), d.getFileName(), d.getFileType(), d.getChunkCount(), d.getUploadedAt());
    }
}
