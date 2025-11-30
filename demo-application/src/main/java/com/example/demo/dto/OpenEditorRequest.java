package com.example.demo.dto;

import lombok.Data;

/**
 * 生成 OnlyOffice 配置时的用户参数，由演示前端传入。
 */
@Data
public class OpenEditorRequest {

    private String userId;

    private String userName;

    private boolean editable = true;

    private boolean downloadable = true;
}
