# OnlyOffice 集成与使用指南

## 1. 启用 docker-compose 文档服务

1. 进入 `docker/` 目录，根据需要在 `.env` 中设置 `ONLYOFFICE_JWT_SECRET`。
2. 将自定义字体放入 `docker/fonts/`，模板放入 `docker/templates/`，可选地编辑 `docker/config/local.json` 以满足特殊配置。
3. 执行 `docker compose up -d`，完成 Document Server 9.1 启动。
4. 访问 `http://localhost:8080/` 验证服务可用。

## 2. 引入 onlyoffice-integration-starter

在第三方 Spring Boot 3 项目中：

```xml
<dependency>
    <groupId>com.example.document</groupId>
    <artifactId>onlyoffice-integration-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

Spring Boot 2.7.x 项目可替换为：

```xml
<dependency>
    <groupId>com.example.document</groupId>
    <artifactId>onlyoffice-integration-starter-sb2</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

> 两个 starter API 保持一致，只是自动配置方式不同（Boot3 使用 `AutoConfiguration.imports`，Boot2 使用 `spring.factories`）。Demo 模块分别为 `onlyoffice-demo` 与 `onlyoffice-demo-sb2`。

## 3. 配置参数

在 `application.yml` 中新增：

```yaml
onlyoffice:
  server-url: http://localhost:8080/
  callback-url: https://your-domain.com/documents/callback
  jwt-secret: your-strong-secret
  file-base-url: https://your-domain.com/files/
```

- `server-url`：Document Server 地址
- `callback-url`：OnlyOffice 回调至业务系统的 API
- `jwt-secret`：需与 docker-compose 中的 `ONLYOFFICE_JWT_SECRET` 保持一致
- `file-base-url`：用于拼装文档访问地址，可结合对象存储

## 4. 业务接入流程

1. **构造请求 DTO**：组装 `DocumentInfo`、`UserInfo` 等信息。
2. **调用接口**：注入 `OnlyOfficeService`，调用 `createEditorConfig` 获得配置与 `token`。
3. **前端渲染**：将配置对象与 `token` 下发到前端，初始化 OnlyOffice 前端 SDK。
4. **处理回调**：在 `/documents/callback` 中接收 `CallbackPayload`，调用 `processCallback` 执行 JWT 校验与版本登记。状态码为 2/6（Save/ForceSave）时会自动记录下载地址。

示例（参考 `demo-application`）：

```java
@RestController
@RequiredArgsConstructor
class DocumentApi {
    private final OnlyOfficeService onlyOfficeService;

    @PostMapping("/documents/config")
    DocumentConfigResponse config(@RequestBody DocumentConfigRequest req) {
        EditConfigResponse response = onlyOfficeService.createEditorConfig(req.toSdkRequest());
        return new DocumentConfigResponse(response.getConfig(), response.getToken());
    }
}
```

## 5. 版本控制与扩展

- **内置版本服务**：starter 默认提供 `DocumentVersionService` 的内存实现，自动在保存成功时追加 `DocumentVersionInfo`。第三方可实现该接口接入数据库/对象存储。
- **查询历史版本**：通过 `OnlyOfficeService#listVersions(documentKey)` 获取历史记录，并结合业务接口返回给前端或管理后台。

- **自定义 JWT**：声明 `OnlyOfficeJwtProvider` Bean 即可替换默认实现。
- **覆盖默认 Service**：自定义实现 `OnlyOfficeService` 并标注 `@Primary`，即可扩展业务逻辑（如双写日志、额外权限控制）。
- **接入存储**：可在 `metadata` 或 `overrides` 中传递对象存储配置，后续在回调中读取并处理。
- **使用 Demo 模块**：仓库新增 `onlyoffice-demo` 子模块，直接引用 starter，提供 `/demo/config` 示例接口，可作为第三方快速验证的脚手架。

## 6. 常见问题

| 问题 | 解决方案 |
| ---- | -------- |
| 回调 403 | 确认 `jwt-secret` 前后一致，或禁用 `onlyoffice.jwt-enabled=false`（不推荐线下以外场景） |
| 模板未生效 | 检查 `docker/templates/` 中文件名是否与默认模板一致，并在替换后重启容器 |
| 字体缺失 | 将字体文件放置在 `docker/fonts/` 并重新启动容器，或执行 `docker compose restart` |

通过以上步骤，即可完成 Document Server 与 Spring Boot 的一键集成，并将集成能力封装为独立依赖对外输出。
