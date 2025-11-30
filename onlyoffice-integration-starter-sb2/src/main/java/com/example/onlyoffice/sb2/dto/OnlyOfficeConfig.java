package com.example.onlyoffice.sb2.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OnlyOffice 编辑器初始化配置的强类型表示，包含 document 与 editorConfig 两大部分。
 * 通过 {@link #toPayloadMap()} 可转换为 JWT 载荷或 Map 供前端直接消费。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OnlyOfficeConfig {

    /** 文档节点定义。 */
    private DocumentSection document;

    /** 编辑器节点定义。 */
    @JsonProperty("editorConfig")
    private EditorSection editorConfig;

    /**
     * 顶层扩展段内容（例如 width/height/customization），会作为额外属性直接输出。
     */
    @JsonIgnore
    @Builder.Default
    private Map<String, Object> extraSections = new LinkedHashMap<>();

    /**
     * 以 Map 形式返回当前配置，可用于生成 JWT 或直接序列化。
     */
    public Map<String, Object> toPayloadMap() {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (document != null) {
            payload.put("document", document.toPayloadMap());
        }
        if (editorConfig != null) {
            payload.put("editorConfig", editorConfig.toPayloadMap());
        }
        if (!extraSections.isEmpty()) {
            payload.putAll(extraSections);
        }
        return payload;
    }

    /**
     * 顶层扩展字段，直接展开到 JSON 根节点。
     */
    @JsonAnyGetter
    public Map<String, Object> anyExtraSections() {
        return extraSections;
    }

    /**
     * 追加顶层扩展字段。
     */
    public void addExtraSection(String key, Object value) {
        if (key != null && value != null) {
            extraSections.put(key, value);
        }
    }

    /** OnlyOffice document 节点。 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DocumentSection {

        private String fileType;

        private String key;

        private String title;

        private String url;

        private DocumentPermissions permissions;

        Map<String, Object> toPayloadMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            putIfNotNull(map, "fileType", fileType);
            putIfNotNull(map, "key", key);
            putIfNotNull(map, "title", title);
            putIfNotNull(map, "url", url);
            if (permissions != null) {
                map.put("permissions", permissions.toPayloadMap());
            }
            return map;
        }
    }

    /** 文档权限设置。 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentPermissions {

        @Builder.Default
        private boolean download = true;

        @Builder.Default
        private boolean edit = true;

        Map<String, Object> toPayloadMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("download", download);
            map.put("edit", edit);
            return map;
        }
    }

    /** OnlyOffice editorConfig 节点。 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class EditorSection {

        private String callbackUrl;

        private EditorUser user;

        /** 传递给 OnlyOffice 的自定义项，与 metadata 对应。 */
        private Map<String, Object> customization;

        /** editorConfig 下的扩展字段。 */
        @JsonIgnore
        @Builder.Default
        private Map<String, Object> extraOptions = new LinkedHashMap<>();

        Map<String, Object> toPayloadMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            putIfNotNull(map, "callbackUrl", callbackUrl);
            if (user != null) {
                map.put("user", user.toPayloadMap());
            }
            if (customization != null) {
                map.put("customization", customization);
            }
            if (!extraOptions.isEmpty()) {
                map.putAll(extraOptions);
            }
            return map;
        }

        @JsonAnyGetter
        public Map<String, Object> anyExtraOptions() {
            return extraOptions;
        }

        public void addExtraOption(String key, Object value) {
            if (key != null && value != null) {
                extraOptions.put(key, value);
            }
        }
    }

    /** 编辑器用户信息。 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class EditorUser {

        private String id;

        private String name;

        private EditorPermissions permissions;

        Map<String, Object> toPayloadMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            putIfNotNull(map, "id", id);
            putIfNotNull(map, "name", name);
            if (permissions != null) {
                map.put("permissions", permissions.toPayloadMap());
            }
            return map;
        }
    }

    /** 用户权限设置。 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EditorPermissions {

        private boolean edit;

        private boolean download;

        Map<String, Object> toPayloadMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("edit", edit);
            map.put("download", download);
            return map;
        }
    }

    private static void putIfNotNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }
}
