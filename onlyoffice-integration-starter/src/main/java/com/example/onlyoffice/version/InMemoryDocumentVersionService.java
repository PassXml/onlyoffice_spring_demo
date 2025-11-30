package com.example.onlyoffice.version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.util.StringUtils;

/**
 * 线程安全的内存版本存储，用于默认演示或集成测试。
 * <p>特点：基于 ConcurrentHashMap + synchronizedList，每个文档维护一条版本链。</p>
 * <p>缺点：重启即丢失数据，故不建议直接用于生产。</p>
 */
public class InMemoryDocumentVersionService implements DocumentVersionService {

    /** key -> 版本列表（按写入顺序追加） */
    private final Map<String, List<DocumentVersionInfo>> storage = new ConcurrentHashMap<>();
    /** 自增序列，便于在未显式传入版本号时自动生成。 */
    private final AtomicLong counter = new AtomicLong(0);

    /**
     * 追加版本记录，若调用方未提供 versionId/createdAt 则自动填充。
     */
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

    /**
     * 返回指定文档的版本列表，默认顺序为写入顺序。
     */
    @Override
    public List<DocumentVersionInfo> listVersions(String documentKey) {
        if (!StringUtils.hasText(documentKey)) {
            return List.of();
        }
        return new ArrayList<>(storage.getOrDefault(documentKey, List.of()));
    }
}
