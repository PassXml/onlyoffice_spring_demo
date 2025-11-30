package com.example.demo.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

/**
 * 内存中文件元数据，用于演示文件生命周期管理。
 */
@Value
@Builder
public class FileMetadata {

    /**
     * OnlyOffice 使用的文档 key，保持与业务系统主键一致。
     */
    String documentKey;

    /**
     * 原始文件名。
     */
    String originalFilename;

    /**
     * 文件扩展名（docx/pptx等）。
     */
    String extension;

    /**
     * 文件磁盘路径，供下载接口读取。
     */
    String storagePath;

    /**
     * 文件大小（字节）。
     */
    long size;

    /**
     * 上传时间，用于列表展示。
     */
    Instant uploadedAt;

    /**
     * 上传人标识与姓名，演示权限场景。
     */
    String ownerId;
    String ownerName;
}
