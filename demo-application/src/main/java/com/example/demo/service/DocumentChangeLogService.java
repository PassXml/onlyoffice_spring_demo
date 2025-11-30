package com.example.demo.service;

import com.example.demo.entity.DocumentChangeLog;
import com.example.demo.entity.DocumentChangeLogId;
import com.example.demo.repository.DocumentChangeLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentChangeLogService {

    private static final TypeReference<List<Map<String, Object>>> LIST_TYPE =
            new TypeReference<>() {};

    private final DocumentChangeLogRepository repository;
    private final ObjectMapper objectMapper;

    public void save(String documentKey, String versionId, List<Map<String, Object>> diffs,
                     List<Map<String, Object>> comments) {
        if (documentKey == null || versionId == null) {
            return;
        }
        DocumentChangeLog log = DocumentChangeLog.builder()
                .id(new DocumentChangeLogId(documentKey, versionId))
                .diffsJson(writeJson(diffs))
                .commentsJson(writeJson(comments))
                .updatedAt(Instant.now())
                .build();
        repository.save(log);
    }

    public List<Map<String, Object>> loadDiffs(String documentKey, String versionId) {
        return repository.findByIdDocumentKeyAndIdVersionId(documentKey, versionId)
                .map(DocumentChangeLog::getDiffsJson)
                .map(this::readJson)
                .orElse(Collections.emptyList());
    }

    public List<Map<String, Object>> loadComments(String documentKey, String versionId) {
        return repository.findByIdDocumentKeyAndIdVersionId(documentKey, versionId)
                .map(DocumentChangeLog::getCommentsJson)
                .map(this::readJson)
                .orElse(Collections.emptyList());
    }

    private String writeJson(List<Map<String, Object>> data) {
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            log.warn("序列化版本差异失败", e);
            return null;
        }
    }

    private List<Map<String, Object>> readJson(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, LIST_TYPE);
        } catch (Exception e) {
            log.warn("反序列化版本差异失败", e);
            return Collections.emptyList();
        }
    }
}
