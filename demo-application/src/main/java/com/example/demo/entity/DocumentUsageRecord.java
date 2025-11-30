package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "document_usage")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUsageRecord {

    @Id
    @Column(name = "document_key", nullable = false, length = 128)
    private String documentKey;

    @Column(name = "users", columnDefinition = "TEXT")
    private String users;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
