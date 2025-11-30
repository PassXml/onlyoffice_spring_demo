package com.example.demo.service;

import com.example.demo.dto.CallbackRequest;
import com.example.demo.dto.CompareRequest;
import com.example.demo.dto.DocumentConfigRequest;
import com.example.demo.dto.DocumentConfigResponse;
import com.example.demo.dto.DocumentUsageSummaryResponse;
import com.example.demo.dto.DocumentVersionResponse;
import com.example.demo.dto.CompareResponse;
import com.example.onlyoffice.dto.CallbackPayload;
import com.example.onlyoffice.dto.DocumentInfo;
import com.example.onlyoffice.dto.EditConfigRequest;
import com.example.onlyoffice.dto.EditConfigResponse;
import com.example.onlyoffice.dto.UserInfo;
import com.example.onlyoffice.service.OnlyOfficeService;
import com.example.onlyoffice.version.DocumentVersionInfo;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 业务层包装，隔离 starter DTO 与业务 DTO，集中处理参数转换、默认配置等逻辑。
 * 这样可以保持 Controller 轻量，同时在需要扩展时只改 Facade 即可。
 */
@Service
@RequiredArgsConstructor
public class DocumentFacade {

    private final OnlyOfficeService onlyOfficeService;
    private final DocumentUsageService documentUsageService;
    private final DocumentChangeLogService documentChangeLogService;

    /**
     * 组装业务请求 -> starter DTO，并获取编辑器配置。
     */
    public DocumentConfigResponse createConfig(DocumentConfigRequest request) {
        DocumentInfo documentInfo = DocumentInfo.builder()
                .key(request.getDocumentKey())
                .fileType(request.getFileType())
                .title(request.getTitle())
                .url(request.getFileUrl())
                .build();
        UserInfo userInfo = UserInfo.builder()
                .id(request.getUserId())
                .name(request.getUserName())
                .canEdit(request.isEditable())
                .canDownload(request.isDownloadable())
                .build();
        EditConfigRequest editConfigRequest = EditConfigRequest.builder()
                .document(documentInfo)
                .user(userInfo)
                .metadata(Map.of("theme", "light"))
                .build();
        EditConfigResponse response = onlyOfficeService.createEditorConfig(editConfigRequest);
        return DocumentConfigResponse.builder()
                .config(response.getConfig().toPayloadMap())
                .token(response.getToken())
                .build();
    }

    /**
     * 将业务层回调 DTO 转换为 starter 回调 DTO，并交给服务端校验/入库。
     */
    public boolean handleCallback(CallbackRequest request) {
        CallbackPayload payload = CallbackPayload.builder()
                .key(request.getKey())
                .status(request.getStatus())
                .token(request.getToken())
                .url(request.getUrl())
                .users(request.getUsers())
                .extra(request.getExtra())
                .build();
        boolean ok = onlyOfficeService.processCallback(payload);
        if (ok) {
            documentUsageService.refresh(payload.getKey(), payload.getUsers());
            persistChangeLog(payload.getKey(), request.getExtra());
        }
        return ok;
    }

    /**
     * 查询历史版本并将 starter DTO 转换为业务 DTO。
     */
    public List<DocumentVersionResponse> listVersions(String documentKey) {
        return onlyOfficeService.listVersions(documentKey).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取当前在线编辑统计信息。
     */
    public DocumentUsageSummaryResponse listActiveUsers() {
        return documentUsageService.summary();
    }

    /**
     * 生成历史版本比对所需的配置。
     */
    public CompareResponse createCompareConfig(String documentKey, CompareRequest request) {
        DocumentVersionInfo base = findVersion(documentKey, request.getBaseVersionId());
        DocumentVersionInfo target = findVersion(documentKey, request.getTargetVersionId());
        EditConfigRequest compareRequest = EditConfigRequest.builder()
                .document(DocumentInfo.builder()
                        .key(documentKey + "-compare-" + System.currentTimeMillis())
                        .fileType(extractExtension(target.getDownloadUrl(), request.getTargetVersionId()))
                        .title("版本对比")
                        .url(target.getDownloadUrl())
                        .build())
                .user(UserInfo.builder()
                        .id(request.getUserId())
                        .name(request.getUserName())
                        .canEdit(false)
                        .canDownload(true)
                        .build())
                .metadata(Map.of(
                        "mode", "view",
                        "reviewBaseUrl", base.getDownloadUrl(),
                        "reviewCompareUrl", target.getDownloadUrl(),
                        "reviewName", "版本差异"
                ))
                .build();
        EditConfigResponse response = onlyOfficeService.createEditorConfig(compareRequest);
        return CompareResponse.builder()
                .config(response.getConfig().toPayloadMap())
                .token(response.getToken())
                .baseDiffs(documentChangeLogService.loadDiffs(documentKey, base.getVersionId()))
                .targetDiffs(documentChangeLogService.loadDiffs(documentKey, target.getVersionId()))
                .comments(documentChangeLogService.loadComments(documentKey, target.getVersionId()))
                .build();
    }

    private DocumentVersionInfo findVersion(String documentKey, String versionId) {
        return onlyOfficeService.listVersions(documentKey).stream()
                .filter(v -> versionId.equals(v.getVersionId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("版本不存在: " + versionId));
    }

    private String extractExtension(String downloadUrl, String defaultExtension) {
        if (downloadUrl != null && downloadUrl.contains(".")) {
            String ext = downloadUrl.substring(downloadUrl.lastIndexOf('.') + 1);
            return ext.isBlank() ? defaultExtension : ext;
        }
        return defaultExtension != null ? defaultExtension : "docx";
    }

    private void persistChangeLog(String documentKey, Map<String, Object> extra) {
        if (extra == null || extra.isEmpty()) {
            return;
        }
        List<Map<String, Object>> diffs = extractList(extra.get("changeshistory"));
        List<Map<String, Object>> comments = extractList(extra.get("comments"));
        if ((diffs == null || diffs.isEmpty()) && (comments == null || comments.isEmpty())) {
            return;
        }
        List<DocumentVersionInfo> versions = onlyOfficeService.listVersions(documentKey);
        if (versions.isEmpty()) {
            return;
        }
        DocumentVersionInfo latest = versions.get(versions.size() - 1);
        documentChangeLogService.save(documentKey, latest.getVersionId(),
                diffs == null ? List.of() : diffs,
                comments == null ? List.of() : comments);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extractList(Object value) {
        if (value instanceof List<?>) {
            return ((List<?>) value).stream()
                    .filter(Map.class::isInstance)
                    .map(item -> (Map<String, Object>) item)
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * 辅助方法：将 starter 的版本信息映射为业务响应 DTO。
     */
    private DocumentVersionResponse toDto(DocumentVersionInfo info) {
        return DocumentVersionResponse.builder()
                .documentKey(info.getDocumentKey())
                .versionId(info.getVersionId())
                .downloadUrl(info.getDownloadUrl())
                .createdAt(info.getCreatedAt())
                .build();
    }
}
