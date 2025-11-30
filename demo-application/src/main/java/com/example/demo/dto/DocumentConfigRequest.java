package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 业务侧请求 OnlyOffice 编辑配置的 DTO。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentConfigRequest {

    /** 文档唯一 key（业务侧主键）。 */
    private String documentKey;

    /** 文档标题。 */
    private String title;

    /** 文档类型（docx/xlsx/pptx）。 */
    private String fileType;

    /** 文档下载/访问地址。 */
    private String fileUrl;

    /** 用户 ID。 */
    private String userId;

    /** 用户姓名。 */
    private String userName;

    /** 是否允许编辑。 */
    private boolean editable;

    /** 是否允许下载。 */
    private boolean downloadable;
}
