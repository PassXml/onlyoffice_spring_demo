package com.example.onlyoffice.version;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档版本信息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentVersionInfo {

    /**
     * 业务文档 key。
     */
    private String documentKey;

    /**
     * 版本号，内部自增或外部传入。
     */
    private String versionId;

    /**
     * Document Server 回传的下载地址，可用于持久化。
     */
    private String downloadUrl;

    /**
     * 版本生成时间。
     */
    private Instant createdAt;
}
