package com.example.onlyoffice.config;

import com.example.onlyoffice.jwt.DefaultOnlyOfficeJwtProvider;
import com.example.onlyoffice.jwt.OnlyOfficeJwtProvider;
import com.example.onlyoffice.properties.OnlyOfficeProperties;
import com.example.onlyoffice.service.DefaultOnlyOfficeService;
import com.example.onlyoffice.service.OnlyOfficeService;
import com.example.onlyoffice.version.DocumentVersionService;
import com.example.onlyoffice.version.InMemoryDocumentVersionService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OnlyOffice 自动配置：按照 Spring Boot Starter 约定注册所需 Bean。
 * <p>主要职责：</p>
 * <ul>
 *     <li>启用 {@link OnlyOfficeProperties} 属性绑定；</li>
 *     <li>在未自定义 Bean 的前提下提供默认的 JWT Provider、版本存储和核心 Service；</li>
 *     <li>通过条件注解确保 Starter 轻量、可配置。</li>
 * </ul>
 */
@Configuration
@ConditionalOnClass(OnlyOfficeService.class)
@EnableConfigurationProperties(OnlyOfficeProperties.class)
public class OnlyOfficeAutoConfiguration {

    /**
     * 注册默认 JWT Provider，除非业务层自行提供。
     *
     * @param objectMapper Jackson 序列化工具
     * @param properties   配置项，提供 JWT 密钥
     */
    @Bean
    @ConditionalOnMissingBean
    public OnlyOfficeJwtProvider onlyOfficeJwtProvider(com.fasterxml.jackson.databind.ObjectMapper objectMapper,
                                                       OnlyOfficeProperties properties) {
        return new DefaultOnlyOfficeJwtProvider(objectMapper, properties.getJwtSecret());
    }

    /**
     * 注册内存版本存储实现，便于新手快速体验；生产环境可自定义 Bean。
     */
    @Bean
    @ConditionalOnMissingBean
    public DocumentVersionService documentVersionService() {
        return new InMemoryDocumentVersionService();
    }

    /**
     * 注册核心 Service，只有在配置了 server-url 时才会创建，确保 starter 不会在未配置场景下误加载。
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "onlyoffice", name = "server-url")
    public OnlyOfficeService onlyOfficeService(OnlyOfficeProperties properties,
                                               OnlyOfficeJwtProvider jwtProvider,
                                               DocumentVersionService documentVersionService) {
        return new DefaultOnlyOfficeService(properties, jwtProvider, documentVersionService);
    }
}
