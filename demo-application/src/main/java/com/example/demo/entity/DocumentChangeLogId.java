package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentChangeLogId implements Serializable {

    @Column(name = "document_key", nullable = false, length = 128)
    private String documentKey;

    @Column(name = "version_id", nullable = false, length = 64)
    private String versionId;
}
