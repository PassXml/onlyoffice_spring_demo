package com.example.onlyoffice.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Document Server 回调内容，字段对应官方回调 JSON。
 * <ul>
 *     <li>{@code key}：文档唯一标识，用于匹配业务文档</li>
 *     <li>{@code status}：状态码（详见 OnlyOffice 文档），2/6 表示需保存</li>
 *     <li>{@code url}：当状态允许保存时提供的下载地址</li>
 *     <li>{@code token}：Document Server 生成的 JWT，需与 starter 校验</li>
 *     <li>{@code users}：当前参与编辑的用户列表</li>
 *     <li>{@code extra}：自定义扩展字段，starter 不做解析</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallbackPayload {

    /** 文档唯一标识，用于在业务系统定位文档。 */
    private String key;

    /** OnlyOffice 回调状态码，详见官方文档，2/6 表示需保存。 */
    private Integer status;

    /** 当状态允许保存时提供的下载地址。 */
    private String url;

    /** Document Server 生成的 JWT，服务端需据此验签。 */
    private String token;

    /** 当前参与编辑的用户列表。 */
    private List<String> users;

    /** 自定义扩展字段，透传业务相关元数据。 */
    private Map<String, Object> extra;
}
