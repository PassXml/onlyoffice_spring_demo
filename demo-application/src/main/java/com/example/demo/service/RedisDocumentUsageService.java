package com.example.demo.service;

import com.example.demo.dto.DocumentUsageResponse;
import com.example.demo.dto.DocumentUsageSummaryResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.BoundSetOperations;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 基于 Redis 的分布式实现，适合多节点部署场景。
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(value = "onlyoffice.usage.mode", havingValue = "redis")
public class RedisDocumentUsageService implements DocumentUsageService {

    private static final String DOCUMENT_SET_KEY = "onlyoffice:documents";
    private static final String DOCUMENT_META_KEY = "onlyoffice:documents:meta";
    private static final Duration ENTRY_TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redisTemplate;

    @Override
    public void refresh(String documentKey, List<String> users) {
        String activeKey = activeUsersKey(documentKey);
        if (CollectionUtils.isEmpty(users)) {
            cleanup(documentKey, activeKey);
            return;
        }
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            byte[] activeKeyBytes = redisTemplate.getStringSerializer().serialize(activeKey);
            byte[] documentKeyBytes = redisTemplate.getStringSerializer().serialize(documentKey);
            byte[] documentSetKeyBytes = redisTemplate.getStringSerializer().serialize(DOCUMENT_SET_KEY);
            byte[] metaKeyBytes = redisTemplate.getStringSerializer().serialize(DOCUMENT_META_KEY);
            connection.del(activeKeyBytes);
            for (String user : users) {
                byte[] userBytes = redisTemplate.getStringSerializer().serialize(user);
                connection.sAdd(activeKeyBytes, userBytes);
            }
            connection.expire(activeKeyBytes, ENTRY_TTL.getSeconds());
            connection.sAdd(documentSetKeyBytes, documentKeyBytes);
            connection.hSet(metaKeyBytes, documentKeyBytes,
                    redisTemplate.getStringSerializer().serialize(Instant.now().toString()));
            return null;
        });
    }

    @Override
    public void remove(String documentKey) {
        cleanup(documentKey, activeUsersKey(documentKey));
    }

    @Override
    public DocumentUsageSummaryResponse summary() {
        Set<String> documents = redisTemplate.opsForSet().members(DOCUMENT_SET_KEY);
        if (CollectionUtils.isEmpty(documents)) {
            return DocumentUsageSummaryResponse.builder()
                    .totalActiveUsers(0)
                    .documents(Collections.emptyList())
                    .build();
        }
        List<DocumentUsageResponse> responses = new ArrayList<>();
        int total = 0;
        for (String documentKey : documents) {
            BoundSetOperations<String, String> ops = redisTemplate.boundSetOps(activeUsersKey(documentKey));
            Long size = ops.size();
            if (size == null || size == 0) {
                String key = ops.getKey() != null ? ops.getKey() : activeUsersKey(documentKey);
                cleanup(documentKey, key);
                continue;
            }
            total += size.intValue();
            Set<String> members = ops.members();
            List<String> users = members == null ? Collections.emptyList() : new ArrayList<>(members);
            Collections.sort(users);
            responses.add(DocumentUsageResponse.builder()
                    .documentKey(documentKey)
                    .userCount(users.size())
                    .users(users)
                    .lastUpdatedAt(readLastUpdated(documentKey))
                    .build());
        }
        List<DocumentUsageResponse> sorted = responses.stream()
                .sorted((a, b) -> {
                    Instant left = Objects.requireNonNullElse(a.getLastUpdatedAt(), Instant.EPOCH);
                    Instant right = Objects.requireNonNullElse(b.getLastUpdatedAt(), Instant.EPOCH);
                    return right.compareTo(left);
                })
                .collect(Collectors.toList());
        return DocumentUsageSummaryResponse.builder()
                .totalActiveUsers(total)
                .documents(sorted)
                .build();
    }

    private void cleanup(String documentKey, String activeKey) {
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            byte[] activeKeyBytes = redisTemplate.getStringSerializer().serialize(activeKey);
            byte[] documentKeyBytes = redisTemplate.getStringSerializer().serialize(documentKey);
            byte[] documentSetKeyBytes = redisTemplate.getStringSerializer().serialize(DOCUMENT_SET_KEY);
            byte[] metaKeyBytes = redisTemplate.getStringSerializer().serialize(DOCUMENT_META_KEY);
            connection.del(activeKeyBytes);
            connection.sRem(documentSetKeyBytes, documentKeyBytes);
            connection.hDel(metaKeyBytes, documentKeyBytes);
            return null;
        });
    }

    private Instant readLastUpdated(String documentKey) {
        Object value = redisTemplate.opsForHash().get(DOCUMENT_META_KEY, documentKey);
        if (value == null) {
            return null;
        }
        try {
            return Instant.parse(String.valueOf(value));
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private String activeUsersKey(String documentKey) {
        return "onlyoffice:active:" + documentKey;
    }
}
