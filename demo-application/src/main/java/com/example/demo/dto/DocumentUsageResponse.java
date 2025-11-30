package com.example.demo.dto;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * 单个文档的在线编辑用户统计结果。
 */
@Value
@Builder
public class DocumentUsageResponse {

    String documentKey;

    int userCount;

    List<String> users;

    Instant lastUpdatedAt;
}
