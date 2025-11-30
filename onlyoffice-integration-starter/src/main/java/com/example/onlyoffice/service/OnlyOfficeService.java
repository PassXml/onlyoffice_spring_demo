package com.example.onlyoffice.service;

import com.example.onlyoffice.dto.CallbackPayload;
import com.example.onlyoffice.dto.EditConfigRequest;
import com.example.onlyoffice.dto.EditConfigResponse;
import com.example.onlyoffice.version.DocumentVersionInfo;
import java.util.List;

/**
 * 对外暴露的 OnlyOffice 集成核心接口，所有业务系统均通过该接口与 Document Server 交互。
 * <p>
 * 设计目标：
 * <ul>
 *     <li>隔离具体 HTTP/JWT/回调细节，调用方只需面向 DTO 编程；</li>
 *     <li>提供扩展点，支持自定义实现以接入企业自有存储或审计逻辑；</li>
 *     <li>统一管理版本控制能力，避免业务侧重复实现。</li>
 * </ul>
 * </p>
 */
public interface OnlyOfficeService {

    /**
     * 根据业务请求生成可供前端初始化的编辑器配置。
     *
     * @param request 业务层构造的请求体，包含文档元信息、用户权限、自定义元数据等
     * @return {@link EditConfigResponse}，其中包括强类型配置对象以及（可选的）JWT token
     */
    EditConfigResponse createEditorConfig(EditConfigRequest request);

    /**
     * 处理 Document Server 回调，统一完成 JWT 校验、版本记录等动作。
     *
     * @param payload 回调内容（Document Server 以 JSON 提供）
     * @return true 表示校验通过/已经记录版本；false 表示校验失败或请求异常
     */
    boolean processCallback(CallbackPayload payload);

    /**
     * 查询指定文档的历史版本信息，可用于下载历史版本或展示审计列表。
     *
     * @param documentKey 业务文档唯一 key
     * @return 同一文档的版本列表，按实现策略可返回时间顺序或倒序
     */
    List<DocumentVersionInfo> listVersions(String documentKey);
}
