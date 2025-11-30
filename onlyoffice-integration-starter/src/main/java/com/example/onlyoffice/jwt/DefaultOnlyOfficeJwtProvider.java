package com.example.onlyoffice.jwt;

import com.example.onlyoffice.service.OnlyOfficeException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

/**
 * 默认基于 HMAC-SHA256 的 JWT 实现。
 */
@RequiredArgsConstructor
public class DefaultOnlyOfficeJwtProvider implements OnlyOfficeJwtProvider {

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final ObjectMapper objectMapper;
    private final String secret;

    @Override
    public String sign(Map<String, Object> payload) {
        if (!StringUtils.hasText(secret)) {
            throw new OnlyOfficeException("JWT 密钥未配置");
        }
        try {
            String headerJson = objectMapper.writeValueAsString(Map.of("alg", "HS256", "typ", "JWT"));
            String payloadJson = objectMapper.writeValueAsString(payload);
            String header = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
            String body = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
            String signature = sign(header + "." + body);
            return header + "." + body + "." + signature;
        } catch (JsonProcessingException e) {
            throw new OnlyOfficeException("JWT 序列化失败", e);
        }
    }

    @Override
    public boolean verify(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return false;
        }
        String signature = sign(parts[0] + "." + parts[1]);
        return signature.equals(parts[2]);
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] digest = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(digest);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new OnlyOfficeException("JWT 签名失败", e);
        }
    }

    private String base64UrlEncode(byte[] source) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(source);
    }
}
