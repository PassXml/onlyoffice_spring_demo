package com.example.demo.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * 全局在线编辑统计。
 */
@Value
@Builder
public class DocumentUsageSummaryResponse {

    int totalActiveUsers;

    List<DocumentUsageResponse> documents;
}
