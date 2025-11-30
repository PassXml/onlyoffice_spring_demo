package com.example.demo.service;

import com.example.demo.dto.DocumentUsageResponse;
import com.example.demo.dto.DocumentUsageSummaryResponse;
import com.example.demo.entity.DocumentUsageRecord;
import com.example.demo.repository.DocumentUsageRepository;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 基于关系型数据库的实现，适合需要持久化或跨 Region 同步的场景。
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(value = "onlyoffice.usage.mode", havingValue = "database")
public class DatabaseDocumentUsageService implements DocumentUsageService {

    private final DocumentUsageRepository repository;

    @Override
    public void refresh(String documentKey, List<String> users) {
        if (CollectionUtils.isEmpty(users)) {
            repository.deleteById(documentKey);
            return;
        }
        DocumentUsageRecord record = DocumentUsageRecord.builder()
                .documentKey(documentKey)
                .users(String.join(",", users))
                .updatedAt(Instant.now())
                .build();
        repository.save(record);
    }

    @Override
    public void remove(String documentKey) {
        repository.deleteById(documentKey);
    }

    @Override
    public DocumentUsageSummaryResponse summary() {
        List<DocumentUsageRecord> records = repository.findAll();
        List<DocumentUsageResponse> responses = records.stream()
                .map(record -> {
                    List<String> users = parseUsers(record.getUsers());
                    return DocumentUsageResponse.builder()
                            .documentKey(record.getDocumentKey())
                            .userCount(users.size())
                            .users(users)
                            .lastUpdatedAt(record.getUpdatedAt())
                            .build();
                })
                .sorted((a, b) -> b.getLastUpdatedAt().compareTo(a.getLastUpdatedAt()))
                .collect(Collectors.toList());
        int total = responses.stream().mapToInt(DocumentUsageResponse::getUserCount).sum();
        return DocumentUsageSummaryResponse.builder()
                .totalActiveUsers(total)
                .documents(responses)
                .build();
    }

    private List<String> parseUsers(String users) {
        if (users == null || users.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(users.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .sorted()
                .collect(Collectors.toList());
    }
}
