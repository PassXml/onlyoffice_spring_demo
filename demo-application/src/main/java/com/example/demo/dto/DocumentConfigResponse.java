package com.example.demo.dto;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 返回给前端的配置。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentConfigResponse {

    /** 用于前端初始化的配置 Map。 */
    private Map<String, Object> config;

    /** 与配置对应的 JWT。 */
    private String token;
}
