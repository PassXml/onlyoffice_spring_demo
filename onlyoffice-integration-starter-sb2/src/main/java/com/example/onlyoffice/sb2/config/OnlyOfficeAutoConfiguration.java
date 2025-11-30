package com.example.onlyoffice.sb2.config;

import com.example.onlyoffice.sb2.jwt.DefaultOnlyOfficeJwtProvider;
import com.example.onlyoffice.sb2.jwt.OnlyOfficeJwtProvider;
import com.example.onlyoffice.sb2.properties.OnlyOfficeProperties;
import com.example.onlyoffice.sb2.service.DefaultOnlyOfficeService;
import com.example.onlyoffice.sb2.service.OnlyOfficeService;
import com.example.onlyoffice.sb2.version.DocumentVersionService;
import com.example.onlyoffice.sb2.version.InMemoryDocumentVersionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot 2 自动配置入口，作用等同于 Boot3 版本的 AutoConfiguration。
 */
@Configuration
@ConditionalOnClass(OnlyOfficeService.class)
@EnableConfigurationProperties(OnlyOfficeProperties.class)
public class OnlyOfficeAutoConfiguration {

    /** 注册默认 JWT Provider。 */
    @Bean
    @ConditionalOnMissingBean
    public OnlyOfficeJwtProvider onlyOfficeJwtProvider(ObjectMapper objectMapper, OnlyOfficeProperties properties) {
        return new DefaultOnlyOfficeJwtProvider(objectMapper, properties.getJwtSecret());
    }

    /** 注册内存版本存储。 */
    @Bean
    @ConditionalOnMissingBean
    public DocumentVersionService documentVersionService() {
        return new InMemoryDocumentVersionService();
    }

    /** 注册核心 Service，条件与 Boot3 版本保持一致。 */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "onlyoffice", name = "server-url")
    public OnlyOfficeService onlyOfficeService(OnlyOfficeProperties properties,
                                               OnlyOfficeJwtProvider jwtProvider,
                                               DocumentVersionService documentVersionService) {
        return new DefaultOnlyOfficeService(properties, jwtProvider, documentVersionService);
    }
}
