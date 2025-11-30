# demo-application 模块说明

## 模块定位

`demo-application` 是基于 Spring Boot 3 的业务示例，展示如何在真实项目中对接 `onlyoffice-integration-starter`：

- 暴露 `/documents/config` 接口生成 OnlyOffice 编辑配置；
- 提供 `/documents/callback` 接口接收 Document Server 回调并触发版本记录；
- 通过 `/documents/{documentKey}/versions` 返回历史版本列表，演示版本控制功能；
- 新增 `/files` 模块展示上传、删除、生成编辑配置与版本查询的基本文件管理流程；
- 增加 `/documents/active-users` 接口可实时查看当前在线编辑用户，用于负载均衡监控，底层依赖 Redis 以支持跨节点统计。

## 代码结构

- `controller/DocumentController`：REST 控制器，对外提供三个接口；
- `controller/FileController`：提供文件上传/删除/下载、OnlyOffice 配置生成以及版本列表查询；
- `service/DocumentFacade`：封装业务 DTO 与 starter DTO 的转换逻辑，并在回调时刷新在线用户统计；
- `service/DocumentUsageService`：抽象在线用户统计接口，提供 HashMap/Redis/数据库三种实现，可通过配置切换；
- `service/FileService`、`repository/InMemoryFileRepository`：基于临时目录与内存 Map 管理文件元数据；
- `dto/`：定义 `DocumentConfigRequest/Response`、`CallbackRequest`、`DocumentVersionResponse`、`CompareRequest` 等业务侧数据结构；
- `resources/application.yml`：示例配置 `onlyoffice` 属性、服务端口等。

## 交互流程

1. 前端请求 `/documents/config`，传入文档与用户信息，或通过 `/files/{documentKey}/config` 为上传文件生成配置；
2. `DocumentFacade` 组装 `EditConfigRequest`，调用 starter 的 `OnlyOfficeService#createEditorConfig`；
3. 将配置与 `token` 返回前端，前端据此初始化 OnlyOffice 编辑器；
4. Document Server 编辑完成后回调 `/documents/callback`，`DocumentFacade` 调用 `processCallback` 校验并记录版本；
5. 通过 `/documents/{documentKey}/versions` 或 `/files/{documentKey}/versions` 可查看历史版本信息；
6. 通过 `/documents/{documentKey}/compare` 可生成 OnlyOffice Compare 配置，并返回 diff 列表与批注明细，便于对比任意两个版本；
7. 通过 `/documents/active-users` 可获取全局在线编辑人数与文档维度的用户列表，依赖 Redis 可跨实例聚合，便于做服务调度。

## 运行前置

- 默认使用本地 HashMap 统计在线用户，无额外依赖；
- 若需跨节点/持久化统计，可在 `application.yml` 中设置：

```yaml
onlyoffice:
  usage:
    mode: redis   # 可选：local（默认）/redis/database

spring:
  data:
    redis:
      host: localhost
      port: 6379
```

- 当 `mode=redis` 时需提供可连通的 Redis；`mode=database` 时需配置数据源（示例项目默认启用嵌入式 H2，可替换为 MySQL/PostgreSQL 并开启 `spring.jpa.hibernate.ddl-auto=update`）。

## 日志规范与 Trace Id

- 通过 `TraceIdFilter` 自动识别/生成 `X-Trace-Id`，并写入日志 MDC，可在任意服务链路中传递；
- 日志输出统一包含 `[traceId]` 标识，格式在 `logback-spring.xml` 中定义；
- 控制器和核心业务层需使用 `Slf4j`（`LoggerFactory`）输出结构化日志，避免使用 `System.out`；
- 线上环境可通过反向代理/网关传入 `X-Trace-Id`，便于跨系统排查；未传入时系统会自动生成 UUID 并回写响应头；
- 建议在调用外部系统、处理回调、执行关键流程时使用 `info`，在调试数据时使用 `debug`，错误场景使用 `error` 并附带异常堆栈。

## 如何使用

- 在根目录执行 `mvn -pl demo-application spring-boot:run` 或 IDE 直接启动 `DemoApplication`；
- 根据 `application.yml` 调整 `onlyoffice` 配置，使其与 docker-compose 中的 Document Server 保持一致；
- 配合前端或 Postman 即可测试整个编辑、回调、版本查询流程。

> 该 README 作为模块级注释，帮助理解控制器、服务、DTO 的职责划分及调用顺序，可按需扩展更多业务接口。
