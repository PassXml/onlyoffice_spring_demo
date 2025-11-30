package com.example.onlyoffice.sb2.service;

import com.example.onlyoffice.sb2.dto.CallbackPayload;
import com.example.onlyoffice.sb2.dto.EditConfigRequest;
import com.example.onlyoffice.sb2.dto.EditConfigResponse;
import com.example.onlyoffice.sb2.version.DocumentVersionInfo;
import java.util.List;

/**
 * Spring Boot 2 版本的核心服务接口，与 Boot3 版本保持一致，负责对接 OnlyOffice Document Server。
 */
public interface OnlyOfficeService {

    /**
     * 根据业务请求构建编辑器初始化配置。
     *
     * @param request 业务层 DTO
     * @return 构建好的配置及 JWT
     */
    EditConfigResponse createEditorConfig(EditConfigRequest request);

    /**
     * 处理回调请求，校验 JWT 并记录版本。
     *
     * @param payload Document Server 回调内容
     * @return true 表示校验通过
     */
    boolean processCallback(CallbackPayload payload);

    /**
     * 查询指定文档的历史版本。
     *
     * @param documentKey 文档 key
     * @return 版本列表
     */
    List<DocumentVersionInfo> listVersions(String documentKey);
}
