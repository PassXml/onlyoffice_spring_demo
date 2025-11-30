package com.example.demo.repository;

import com.example.demo.entity.DocumentChangeLog;
import com.example.demo.entity.DocumentChangeLogId;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentChangeLogRepository extends JpaRepository<DocumentChangeLog, DocumentChangeLogId> {

    Optional<DocumentChangeLog> findByIdDocumentKeyAndIdVersionId(String documentKey, String versionId);
}
