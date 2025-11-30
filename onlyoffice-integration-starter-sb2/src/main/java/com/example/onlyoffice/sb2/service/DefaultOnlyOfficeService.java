package com.example.onlyoffice.sb2.service;

import com.example.onlyoffice.sb2.dto.CallbackPayload;
import com.example.onlyoffice.sb2.dto.DocumentInfo;
import com.example.onlyoffice.sb2.dto.EditConfigRequest;
import com.example.onlyoffice.sb2.dto.EditConfigResponse;
import com.example.onlyoffice.sb2.dto.OnlyOfficeConfig;
import com.example.onlyoffice.sb2.dto.UserInfo;
import com.example.onlyoffice.sb2.jwt.OnlyOfficeJwtProvider;
import com.example.onlyoffice.sb2.properties.OnlyOfficeProperties;
import com.example.onlyoffice.sb2.version.DocumentVersionInfo;
import com.example.onlyoffice.sb2.version.DocumentVersionService;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * Spring Boot 2 版本的默认 Service 实现，功能与 Boot3 版本保持一致。
 * 负责构建文档配置、签发 JWT、处理回调与版本记录。
 */
@RequiredArgsConstructor
public class DefaultOnlyOfficeService implements OnlyOfficeService {

    /** Document Server 状态码 2/6 代表需要落盘的保存动作。 */
    private static final List<Integer> SAVE_STATUSES = List.of(2, 6);

    private final OnlyOfficeProperties properties;
    private final OnlyOfficeJwtProvider jwtProvider;
    private final DocumentVersionService versionService;

    /** 构建编辑器配置并签发 JWT。 */
    @Override
    public EditConfigResponse createEditorConfig(EditConfigRequest request) {
        validateRequest(request);
        OnlyOfficeConfig config = buildConfig(request);
        Map<String, Object> payload = new LinkedHashMap<>(config.toPayloadMap());
        payload.put("iat", Instant.now().getEpochSecond());
        payload.put("iss", "onlyoffice-starter-sb2");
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

    /** 校验回调合法性并在必要时写入版本记录。 */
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

    /** 透传版本查询能力给调用方。 */
    @Override
    public List<DocumentVersionInfo> listVersions(String documentKey) {
        return versionService.listVersions(documentKey);
    }

    private OnlyOfficeConfig buildConfig(EditConfigRequest request) {
        return OnlyOfficeConfig.builder()
                .document(buildDocument(request.getDocument()))
                .editorConfig(buildEditorConfig(request))
                .build();
    }

    /** 组装 document 节点。 */
    private OnlyOfficeConfig.DocumentSection buildDocument(DocumentInfo document) {
        return OnlyOfficeConfig.DocumentSection.builder()
                .fileType(document.getFileType())
                .key(document.getKey())
                .title(document.getTitle())
                .url(document.getUrl())
                .permissions(OnlyOfficeConfig.DocumentPermissions.builder().build())
                .build();
    }

    /** 组装 editorConfig 节点。 */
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

    /** 组装 user 节点。 */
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

    /** 校验并返回回调地址。 */
    private String resolveCallbackUrl() {
        if (StringUtils.hasText(properties.getCallbackUrl())) {
            return properties.getCallbackUrl();
        }
        throw new OnlyOfficeException("callbackUrl 未配置");
    }

    /** 校验最小必填字段，避免出现空指针。 */
    private void validateRequest(EditConfigRequest request) {
        Assert.notNull(request, "请求体不可为空");
        Assert.notNull(request.getDocument(), "document 不可为空");
        Assert.hasText(request.getDocument().getKey(), "document key 不可为空");
        Assert.hasText(request.getDocument().getFileType(), "fileType 不可为空");
        Assert.notNull(request.getUser(), "user 不可为空");
    }
}
