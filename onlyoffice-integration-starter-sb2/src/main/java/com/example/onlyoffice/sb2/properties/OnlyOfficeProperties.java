package com.example.onlyoffice.sb2.properties;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * OnlyOffice 配置项，支持自动绑定。
 */
@Data
@ConfigurationProperties(prefix = "onlyoffice")
public class OnlyOfficeProperties {

    /**
     * Document Server 对外地址，例如 http://localhost:8080/。
     */
    private String serverUrl;

    /**
     * Spring Boot 服务暴露的回调地址，供 Document Server 通知。
     */
    private String callbackUrl;

    /**
     * JWT 密钥，必须与 Document Server 配置保持一致。
     */
    private String jwtSecret;

    /**
     * 读取/回写文件的基础 URL，可结合对象存储或业务接口。
     */
    private String fileBaseUrl;

    /**
     * 请求超时时间，默认 5 秒。
     */
    private Duration requestTimeout = Duration.ofSeconds(5);

    /**
     * 是否启用 JWT 校验。
     */
    private boolean jwtEnabled = true;
}
