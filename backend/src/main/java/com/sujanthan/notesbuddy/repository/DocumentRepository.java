package com.sujanthan.notesbuddy.repository;

import com.sujanthan.notesbuddy.model.AppUser;
import com.sujanthan.notesbuddy.model.StudyDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<StudyDocument, Long> {
    List<StudyDocument> findByOwnerOrderByUploadedAtDesc(AppUser owner);
    Optional<StudyDocument> findByIdAndOwner(Long id, AppUser owner);
    long countByOwner(AppUser owner);
}
