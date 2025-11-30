package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "document_change_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentChangeLog {

    @EmbeddedId
    private DocumentChangeLogId id;

    @Column(name = "diffs", columnDefinition = "TEXT")
    private String diffsJson;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String commentsJson;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
