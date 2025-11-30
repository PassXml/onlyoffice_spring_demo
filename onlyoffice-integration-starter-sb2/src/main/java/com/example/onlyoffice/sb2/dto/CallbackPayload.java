package com.example.onlyoffice.sb2.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OnlyOffice 文档回调载荷，承载文档标识、状态和扩展信息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallbackPayload {

    /** 文档唯一标识，用于在业务侧定位文档。 */
    private String key;

    /** OnlyOffice 回调状态码，2/6 表示需要保存。 */
    private Integer status;

    /** 当状态允许保存时用于下载文档内容的链接。 */
    private String url;

    /** Document Server 生成的 JWT，供服务端验签。 */
    private String token;

    /** 当前参与编辑的用户列表。 */
    private List<String> users;

    /** 透传的扩展字段，按需自定义结构。 */
    private Map<String, Object> extra;
}
