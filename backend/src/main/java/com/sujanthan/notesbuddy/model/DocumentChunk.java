package com.sujanthan.notesbuddy.model;

import jakarta.persistence.*;

@Entity
@Table(name = "document_chunks")
public class DocumentChunk {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int chunkIndex;

    @Lob @Column(columnDefinition = "TEXT")
    private String content;

    // Embedding stored as comma-separated numbers. On PostgreSQL this maps
    // cleanly to a pgvector column later; keeping it portable for local dev.
    @Lob @Column(columnDefinition = "TEXT")
    private String embedding;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private StudyDocument document;

    public Long getId() { return id; }
    public int getChunkIndex() { return chunkIndex; }
    public void setChunkIndex(int chunkIndex) { this.chunkIndex = chunkIndex; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getEmbedding() { return embedding; }
    public void setEmbedding(String embedding) { this.embedding = embedding; }
    public StudyDocument getDocument() { return document; }
    public void setDocument(StudyDocument document) { this.document = document; }
}
