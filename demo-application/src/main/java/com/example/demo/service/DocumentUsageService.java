package com.example.demo.service;

import com.example.demo.dto.DocumentUsageSummaryResponse;
import java.util.List;

/**
 * 定义在线用户统计的统一接口，允许切换不同的存储实现（本地、Redis、数据库等）。
 */
public interface DocumentUsageService {

    void refresh(String documentKey, List<String> users);

    void remove(String documentKey);

    DocumentUsageSummaryResponse summary();
}
