# 项目结构规划

## 现状盘点

- 当前仓库尚未初始化代码与构建脚手架，目录为空，仅新增 `docs`、`docker` 空文件夹用于文档与部署资产。
- 目标是构建基于 Spring Boot 3 的 Java 多模块工程，同时满足 OnlyOffice Document Server 9.1 集成、对外复用依赖、Docker 部署等需求。

## 推荐整体结构

```
document_server/
├─ pom.xml
├─ docker/
│  └─ docker-compose.yml
├─ docs/
│  ├─ architecture.md
│  └─ onlyoffice-guide.md
├─ onlyoffice-integration-starter/          # Spring Boot 3 starter
├─ onlyoffice-integration-starter-sb2/      # Spring Boot 2 starter
├─ demo-application/                        # Boot 3 业务示例
├─ onlyoffice-demo/                         # Boot 3 轻量示例
└─ onlyoffice-demo-sb2/                     # Boot 2 示例
```

### 模块说明

1. **onlyoffice-integration-starter**
   - 提供 `OnlyOfficeProperties`（`@ConfigurationProperties`）绑定 JWT、服务端点、回调路径等配置。
   - `OnlyOfficeAutoConfiguration` 根据配置自动装配 `OnlyOfficeService` 等 Bean。
   - `OnlyOfficeService`、`CallbackHandler` 等接口定义业务调用点；通过 `@ConditionalOnMissingBean` 允许第三方覆写。
   - DTO (`EditConfigRequest`, `EditConfigResponse`, `CallbackPayload` 等) 统一放置在 `com.example.onlyoffice.dto` 包，借助 Lombok 注解生成方法，杜绝手写 getter/setter。
   - 可进一步抽象 SPI（如 `JwtTokenProvider`、`StorageService`），增强扩展性。

   - 内置版本控制服务（`DocumentVersionService` + `DocumentVersionInfo`），默认以内存实现，可由第三方自定义 Bean 接管，支撑历史版本查询/回滚。

2. **demo-application / onlyoffice-demo**
   - Spring Boot 3 主应用与轻量演示入口，依赖 Boot3 starter。
   - 包含 REST Controller（如 `/documents/{id}/edit-config`、`/documents/{id}/versions`、`/demo/config`）演示编辑配置、版本查询等能力。
   - `application.yml` 示范一键配置 (`onlyoffice.server-url`, `jwt.secret` 等)。

3. **onlyoffice-integration-starter-sb2 / onlyoffice-demo-sb2**
   - 面向 Spring Boot 2.7.x 的兼容模块，保持相同 DTO/接口，区别在自动配置注册方式（`spring.factories`）。
   - Demo 模块暴露 `/demo-sb2/config` 以协助遗留项目快速验证，与主线示例互不影响。

### 依赖关系

- 父工程 `pom.xml` 管理统一依赖版本（Spring Boot、Lombok、Jackson、Feign/RestTemplate 等）。
- 子模块 `onlyoffice-integration-starter` 无需依赖 `demo-application`，保持可重用。
- `demo-application` 依赖 starter，并可新增测试/示例逻辑。

## 后续任务影响

- **任务 2**：可直接在 `docker/docker-compose.yml` 中实现，不依赖代码结构。
- **任务 3**：基于本文规划创建 starter 模块，确保自动配置与 DTO 组织方式一致。
- **任务 4**：在 demo 应用中复用 starter，遵循上述包结构，并示例版本查询 API。
- **任务 5**：将文档放置在 `docs/onlyoffice-guide.md`，串联部署与使用流程，并对 Boot 2/Boot 3 方案进行说明。

此结构保证：集成逻辑可封装成独立依赖方便第三方引入，同时 demo 应用验证整体能力；Boot 2/3 双版本模块方便不同技术栈快速选型。
