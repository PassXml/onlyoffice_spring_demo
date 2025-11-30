package com.example.onlyoffice.sb2.dto;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 构建编辑配置请求，封装文档、用户及扩展配置。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EditConfigRequest {

    /** 业务文档信息。 */
    private DocumentInfo document;

    /** 当前操作用户信息。 */
    private UserInfo user;

    /** 回调附加数据，可在回调中透传业务上下文。 */
    private Map<String, Object> metadata;

    /** 自定义编辑器配置，可覆盖默认值。 */
    private Map<String, Object> overrides;
}
