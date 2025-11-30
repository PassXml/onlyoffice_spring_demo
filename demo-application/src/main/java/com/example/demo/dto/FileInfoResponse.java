package com.example.demo.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

/**
 * 文件列表展示用 DTO。
 */
@Value
@Builder
public class FileInfoResponse {

    String documentKey;

    String fileName;

    long size;

    Instant uploadedAt;

    String downloadUrl;
}
