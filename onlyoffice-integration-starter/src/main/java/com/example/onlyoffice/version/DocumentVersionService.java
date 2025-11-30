package com.example.onlyoffice.version;

import java.util.List;

/**
 * 文档版本存储策略接口，可自定义实现。
 */
public interface DocumentVersionService {

    /**
     * 保存新版本。
     */
    void saveVersion(DocumentVersionInfo versionInfo);

    /**
     * 查询指定文档的版本记录。
     */
    List<DocumentVersionInfo> listVersions(String documentKey);
}
