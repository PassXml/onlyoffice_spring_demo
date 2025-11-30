package com.example.onlyoffice.service;

import com.example.onlyoffice.dto.CallbackPayload;
import com.example.onlyoffice.dto.DocumentInfo;
import com.example.onlyoffice.dto.EditConfigRequest;
import com.example.onlyoffice.dto.EditConfigResponse;
import com.example.onlyoffice.dto.OnlyOfficeConfig;
import com.example.onlyoffice.dto.UserInfo;
import com.example.onlyoffice.jwt.OnlyOfficeJwtProvider;
import com.example.onlyoffice.properties.OnlyOfficeProperties;
import com.example.onlyoffice.version.DocumentVersionInfo;
import com.example.onlyoffice.version.DocumentVersionService;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 默认实现：负责根据业务 DTO 拼装 OnlyOffice 配置、签发 JWT、校验回调并记录版本信息。
 * 该实现旨在覆盖 80%+ 的通用场景，若业务存在特殊需求（如自定义权限、日志审计），
 * 可通过自定义 {@link OnlyOfficeService} Bean 覆盖该实现。
 */
@RequiredArgsConstructor
public class DefaultOnlyOfficeService implements OnlyOfficeService {

    /** Document Server 状态码：2->Save，6->ForceSave，代表需要落盘版本。 */
    private static final List<Integer> SAVE_STATUSES = List.of(2, 6);

    private final OnlyOfficeProperties properties;
    private final OnlyOfficeJwtProvider jwtProvider;
    private final DocumentVersionService versionService;

    /**
     * 构建编辑器初始化配置，并在需要时签发 JWT。
     */
    @Override
    public EditConfigResponse createEditorConfig(EditConfigRequest request) {
        validateRequest(request);
        OnlyOfficeConfig config = buildConfig(request);
        Map<String, Object> payload = new LinkedHashMap<>(config.toPayloadMap());
        payload.put("iat", Instant.now().getEpochSecond());
        payload.put("iss", "onlyoffice-starter");
        String token = properties.isJwtEnabled() ? jwtProvider.sign(payload) : null;
        if (token != null) {
            config.addExtraSection("token", token);
        }
        if (!CollectionUtils.isEmpty(request.getOverrides())) {
            request.getOverrides().forEach(config::addExtraSection);
        }
        return EditConfigResponse.builder()
                .config(config)
                .token(token)
                .build();
    }

    /**
     * 校验回调合法性并根据状态决定是否记录版本。
     */
    @Override
    public boolean processCallback(CallbackPayload payload) {
        if (payload == null) {
            return false;
        }
        if (properties.isJwtEnabled() && !jwtProvider.verify(payload.getToken())) {
            return false;
        }
        if (payload.getStatus() != null && SAVE_STATUSES.contains(payload.getStatus())) {
            DocumentVersionInfo versionInfo = DocumentVersionInfo.builder()
                    .documentKey(payload.getKey())
                    .downloadUrl(payload.getUrl())
                    .createdAt(Instant.now())
                    .build();
            versionService.saveVersion(versionInfo);
        }
        return true;
    }

    /**
     * 返回指定文档的历史版本列表，底层由 {@link DocumentVersionService} 决定存储策略。
     */
    @Override
    public List<DocumentVersionInfo> listVersions(String documentKey) {
        return versionService.listVersions(documentKey);
    }

    /**
     * 组装 OnlyOffice 所需的 document 节点，包括文件元信息与权限。
     */
    private OnlyOfficeConfig buildConfig(EditConfigRequest request) {
        return OnlyOfficeConfig.builder()
                .document(buildDocument(request.getDocument()))
                .editorConfig(buildEditorConfig(request))
                .build();
    }

    /**
     * 组装 OnlyOffice 所需的 document 节点，包括文件元信息与权限。
     */
    private OnlyOfficeConfig.DocumentSection buildDocument(DocumentInfo document) {
        return OnlyOfficeConfig.DocumentSection.builder()
                .fileType(document.getFileType())
                .key(document.getKey())
                .title(document.getTitle())
                .url(document.getUrl())
                .permissions(OnlyOfficeConfig.DocumentPermissions.builder().build())
                .build();
    }

    /**
     * 组装 editorConfig 节点，包含回调地址、用户信息以及自定义配置。
     */
    private OnlyOfficeConfig.EditorSection buildEditorConfig(EditConfigRequest request) {
        OnlyOfficeConfig.EditorSection editorConfig = OnlyOfficeConfig.EditorSection.builder()
                .callbackUrl(resolveCallbackUrl())
                .user(buildUser(request.getUser()))
                .customization(request.getMetadata())
                .build();
        if (!CollectionUtils.isEmpty(request.getOverrides())) {
            request.getOverrides().forEach(editorConfig::addExtraOption);
        }
        return editorConfig;
    }

    /**
     * 转换用户信息为 OnlyOffice 识别的结构体。
     */
    private OnlyOfficeConfig.EditorUser buildUser(UserInfo userInfo) {
        return OnlyOfficeConfig.EditorUser.builder()
                .id(userInfo.getId())
                .name(userInfo.getName())
                .permissions(OnlyOfficeConfig.EditorPermissions.builder()
                        .edit(userInfo.isCanEdit())
                        .download(userInfo.isCanDownload())
                        .build())
                .build();
    }

    /**
     * 回调地址缺失时立即抛出异常，避免构建不可用的配置。
     */
    private String resolveCallbackUrl() {
        if (StringUtils.hasText(properties.getCallbackUrl())) {
            return properties.getCallbackUrl();
        }
        throw new OnlyOfficeException("callbackUrl 未配置");
    }

    /**
     * 对请求体进行基础校验，确保最小必填字段存在。
     */
    private void validateRequest(EditConfigRequest request) {
        Assert.notNull(request, "请求体不可为空");
        Assert.notNull(request.getDocument(), "document 不可为空");
        Assert.hasText(request.getDocument().getKey(), "document key 不可为空");
        Assert.hasText(request.getDocument().getFileType(), "fileType 不可为空");
        Assert.notNull(request.getUser(), "user 不可为空");
    }
}
