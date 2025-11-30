package com.example.demo.dto;

import lombok.Data;

/**
 * 前端发起版本对比时的请求体。
 */
@Data
public class CompareRequest {

    /** 基准版本 ID。 */
    private String baseVersionId;

    /** 目标版本 ID。 */
    private String targetVersionId;

    /** 编辑用户 ID，可复用当前登录用户。 */
    private String userId;

    /** 编辑用户名称。 */
    private String userName;
}
