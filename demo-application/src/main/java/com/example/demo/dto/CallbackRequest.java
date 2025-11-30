package com.example.demo.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Document Server 回调请求 DTO。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallbackRequest {

    private String key;

    private Integer status;

    private String url;

    private String token;

    private List<String> users;

    private Map<String, Object> extra;
}
