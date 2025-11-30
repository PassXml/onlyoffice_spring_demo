package com.example.onlyoffice.sb2.jwt;

import java.util.Map;

public interface OnlyOfficeJwtProvider {

    String sign(Map<String, Object> payload);

    boolean verify(String token);
}
