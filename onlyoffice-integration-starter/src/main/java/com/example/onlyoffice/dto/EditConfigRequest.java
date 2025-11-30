package com.example.onlyoffice.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 构建编辑配置请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EditConfigRequest {

    /**
     * 业务文档信息。
     */
    private DocumentInfo document;

    /**
     * 当前操作用户。
     */
    private UserInfo user;

    /**
     * 回调附加数据，可在回调中透传（例如业务 ID / 模板信息等）。
     */
    private Map<String, Object> metadata;

    /**
     * 自定义编辑器配置，可覆盖默认值（如工具栏、语言等）。
     */
    private Map<String, Object> overrides;
}
