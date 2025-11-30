# onlyoffice-integration-starter-sb2 模块说明

## 模块目的

- 为 **Spring Boot 2.7.x** 项目提供与 Boot3 版本完全等价的 OnlyOffice 集成能力。
- 保留相同的 DTO、Service、版本控制接口，便于在不同技术栈之间平滑切换。
- 使用 `spring.factories` 注册自动配置，兼容 Boot2 的自动装配机制。

## 目录结构

- `properties/`：`OnlyOfficeProperties`，负责解析 `onlyoffice.*` 配置。
- `dto/`：各种请求/响应结构体，字段使用 Lombok 注释并附中文文档。
- `jwt/`：`OnlyOfficeJwtProvider` 及默认 HMAC-SHA256 实现。
- `service/`：`OnlyOfficeService` 接口与 `DefaultOnlyOfficeService` 默认实现，封装编辑配置、回调、版本查询。
- `version/`：版本控制数据结构与 `InMemoryDocumentVersionService` 示例实现。
- `config/`：`OnlyOfficeAutoConfiguration`，根据是否配置 `onlyoffice.server-url` 来创建核心 Bean。
- `resources/META-INF/spring.factories`：注册自动配置入口。

## 主要特性

1. **一致的 API**：与 Boot3 starter 保持完全一致，第三方只需替换依赖坐标即可。
2. **版本管理**：自动跟踪 Document Server 回调状态（2/6），并通过 `DocumentVersionService` 抽象出持久化行为。
3. **扩展性**：支持自定义 JWT、版本存储、核心 Service，实现对接不同安全策略或存储方案。

## 使用建议

1. 引入依赖 `onlyoffice-integration-starter-sb2`；
2. 在 `application.yml` 中配置 `onlyoffice` 相关字段；
3. 注入 `OnlyOfficeService`，调用 `createEditorConfig` 与 `processCallback`；
4. 如需持久化版本信息，可扩展 `DocumentVersionService` 并注册为 Bean。

> 该 README 作为模块级注释，帮助使用者快速了解 Boot2 版本的自动配置方式及目录结构。如需更多细节，可参考根目录 `docs/onlyoffice-guide.md`。
