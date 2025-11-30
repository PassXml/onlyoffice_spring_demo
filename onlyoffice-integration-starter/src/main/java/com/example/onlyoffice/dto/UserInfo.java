package com.example.onlyoffice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 编辑用户信息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {

    /**
     * 用户唯一标识，通常使用业务用户 ID。
     */
    private String id;

    /**
     * 展示名称，会显示在编辑器界面。
     */
    private String name;

    /**
     * 是否允许编辑。
     */
    private boolean canEdit;

    /**
     * 是否允许下载。
     */
    private boolean canDownload;
}
