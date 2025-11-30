package com.example.demo.service;

import com.example.demo.dto.DocumentUsageResponse;
import com.example.demo.dto.DocumentUsageSummaryResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 基于 ConcurrentHashMap 的本地实现，默认启用，适合单节点或调试环境。
 */
@Service
@ConditionalOnProperty(value = "onlyoffice.usage.mode", havingValue = "local", matchIfMissing = true)
public class LocalDocumentUsageService implements DocumentUsageService {

    private final ConcurrentMap<String, UsageRecord> activeDocuments = new ConcurrentHashMap<>();

    @Override
    public void refresh(String documentKey, List<String> users) {
        if (CollectionUtils.isEmpty(users)) {
            activeDocuments.remove(documentKey);
            return;
        }
        UsageRecord record = new UsageRecord();
        record.users = ConcurrentHashMap.newKeySet();
        record.users.addAll(users);
        record.lastUpdated = Instant.now();
        activeDocuments.put(documentKey, record);
    }

    @Override
    public void remove(String documentKey) {
        activeDocuments.remove(documentKey);
    }

    @Override
    public DocumentUsageSummaryResponse summary() {
        List<DocumentUsageResponse> documents = new ArrayList<>();
        int total = 0;
        for (var entry : activeDocuments.entrySet()) {
            UsageRecord record = entry.getValue();
            List<String> users = new ArrayList<>(record.users);
            Collections.sort(users);
            documents.add(DocumentUsageResponse.builder()
                    .documentKey(entry.getKey())
                    .userCount(users.size())
                    .users(users)
                    .lastUpdatedAt(record.lastUpdated)
                    .build());
            total += users.size();
        }
        List<DocumentUsageResponse> sorted = documents.stream()
                .sorted((a, b) -> b.getLastUpdatedAt().compareTo(a.getLastUpdatedAt()))
                .collect(Collectors.toList());
        return DocumentUsageSummaryResponse.builder()
                .totalActiveUsers(total)
                .documents(sorted)
                .build();
    }

    private static class UsageRecord {
        Set<String> users;
        Instant lastUpdated;
    }
}
