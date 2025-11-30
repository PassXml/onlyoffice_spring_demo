package com.example.onlyoffice.sb2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档元信息 DTO，描述文档标识、标题和访问方式。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentInfo {

    /** 文档唯一 key，OnlyOffice 用于区分版本。 */
    private String key;

    /** 文档标题，显示在编辑器界面的标题栏。 */
    private String title;

    /** 文档访问地址（仅供 Document Server 读取）。 */
    private String url;

    /** 文档类型（docx、xlsx、pptx 等）。 */
    private String fileType;
}
