package com.example.onlyoffice.sb2.version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.util.StringUtils;

/**
 * Spring Boot 2 版本的内存版本存储，适用于演示/测试环境。
 */
public class InMemoryDocumentVersionService implements DocumentVersionService {

    /** key -> 版本列表，采用同步列表保证线程安全。 */
    private final Map<String, List<DocumentVersionInfo>> storage = new ConcurrentHashMap<>();
    /** 自增序列，用于在未指定 versionId 时生成一个唯一 ID。 */
    private final AtomicLong counter = new AtomicLong(0);

    @Override
    public void saveVersion(DocumentVersionInfo versionInfo) {
        if (versionInfo == null || !StringUtils.hasText(versionInfo.getDocumentKey())) {
            return;
        }
        DocumentVersionInfo finalInfo = DocumentVersionInfo.builder()
                .documentKey(versionInfo.getDocumentKey())
                .versionId(StringUtils.hasText(versionInfo.getVersionId())
                        ? versionInfo.getVersionId()
                        : String.valueOf(counter.incrementAndGet()))
                .downloadUrl(versionInfo.getDownloadUrl())
                .createdAt(versionInfo.getCreatedAt() == null ? Instant.now() : versionInfo.getCreatedAt())
                .build();
        storage.computeIfAbsent(finalInfo.getDocumentKey(), key -> Collections.synchronizedList(new ArrayList<>()))
                .add(finalInfo);
    }

    @Override
    public List<DocumentVersionInfo> listVersions(String documentKey) {
        if (!StringUtils.hasText(documentKey)) {
            return List.of();
        }
        return new ArrayList<>(storage.getOrDefault(documentKey, List.of()));
    }
}
