package com.example.onlyoffice.jwt;

import java.util.Map;

/**
 * JWT 签发与校验策略，可通过自定义 Bean 替换。
 */
public interface OnlyOfficeJwtProvider {

    String sign(Map<String, Object> payload);

    boolean verify(String token);
}
