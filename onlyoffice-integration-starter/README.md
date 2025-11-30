# onlyoffice-integration-starter 模块说明

## 模块定位

该模块封装与 OnlyOffice Document Server 交互的核心能力，提供 Spring Boot 3 自动配置、DTO、JWT 加密、版本控制等组件，可作为独立依赖对外发布，第三方业务系统只需引入依赖并配置 `onlyoffice.*` 属性即可立即使用。

## 目录结构

- `properties/`：`OnlyOfficeProperties`，将 `onlyoffice` 前缀的配置转换为强类型对象。
- `dto/`：面向业务的请求/响应结构（`DocumentInfo`、`EditConfigRequest` 等），使用 Lombok 自动生成方法。
- `jwt/`：`OnlyOfficeJwtProvider` 及默认实现，负责签发与校验 JWT。
- `service/`：`OnlyOfficeService` 接口与默认实现，包含编辑配置构建、回调处理、版本查询等能力。
- `version/`：版本控制相关 DTO 及默认的内存实现，可替换为数据库/对象存储实现。
- `config/`：`OnlyOfficeAutoConfiguration`，基于 Spring Boot 3 的 `AutoConfiguration.imports` 自动装配。

## 关键特性

1. **一键配置**：通过 `@ConfigurationProperties` 与自动装配，将核心 Bean（JWT、服务、版本存储）自动注入。
2. **DTO 规范**：所有请求/响应结构统一位于 `dto` 包，字段注释完备，符合“使用 Lombok 不手写 getter/setter”的要求。
3. **版本控制**：回调状态为 2/6 时自动持久化 `DocumentVersionInfo`，并提供 `listVersions` 用于追溯。
4. **扩展性**：`OnlyOfficeService`、`OnlyOfficeJwtProvider`、`DocumentVersionService` 等均可通过自定义 Bean 覆写，满足差异化需求。

## 接入步骤（简述）

1. 引入依赖：`onlyoffice-integration-starter`。
2. 在 `application.yml` 配置 `onlyoffice.server-url`、`onlyoffice.jwt-secret`、`onlyoffice.callback-url` 等字段。
3. 注入 `OnlyOfficeService`，调用 `createEditorConfig` 生成配置；在回调接口中调用 `processCallback` 并根据需要查询 `listVersions`。

> 详细使用方式请参见根目录 `docs/onlyoffice-guide.md` 与 demo 模块。通过该模块的注释与 README，可快速了解包结构与扩展点。
