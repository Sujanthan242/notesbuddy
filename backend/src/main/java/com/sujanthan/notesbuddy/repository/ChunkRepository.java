package com.sujanthan.notesbuddy.repository;

import com.sujanthan.notesbuddy.model.AppUser;
import com.sujanthan.notesbuddy.model.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChunkRepository extends JpaRepository<DocumentChunk, Long> {
    // Only the logged-in user's own chunks are ever searched.
    List<DocumentChunk> findByDocumentOwnerOrderByIdAsc(AppUser owner);
    long countByDocumentOwner(AppUser owner);
}
