package com.example.onlyoffice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档元信息 DTO。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentInfo {

    /**
     * 文档唯一 key，OnlyOffice 用于区分版本。
     */
    private String key;

    /**
     * 文档标题。
     */
    private String title;

    /**
     * 文档访问地址（用于 OnlyOffice 拉取）。
     */
    private String url;

    /**
     * 文档类型（docx、xlsx、pptx 等）。
     */
    private String fileType;
}
