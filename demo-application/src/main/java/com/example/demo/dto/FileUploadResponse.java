package com.example.demo.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

/**
 * 上传成功后返回的文件信息。
 */
@Value
@Builder
public class FileUploadResponse {

    String documentKey;

    String fileName;

    long size;

    Instant uploadedAt;

    String downloadUrl;
}
