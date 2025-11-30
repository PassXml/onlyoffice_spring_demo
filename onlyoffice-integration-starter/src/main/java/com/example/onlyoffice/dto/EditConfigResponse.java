package com.example.onlyoffice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 生成编辑配置后的返回内容。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EditConfigResponse {

    /**
     * 完整配置体，适用于直接下发给前端 OnlyOffice SDK。
     */
    private OnlyOfficeConfig config;

    /**
     * 签发的 JWT，OnlyOffice 前端初始化时需携带。
     */
    private String token;
}
