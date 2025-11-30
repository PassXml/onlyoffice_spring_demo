# onlyoffice-demo 模块说明

## 模块定位

`onlyoffice-demo` 是一个极简 Spring Boot 3 示例应用，直接依赖 `onlyoffice-integration-starter` 并提供单个 `/demo/config` 接口，便于验证 starter 是否能够正确生成 OnlyOffice 编辑配置。该模块适合：

- 第三方快速体验 starter 能力；
- 编写集成测试或演示脚本；
- 作为最小应用模板，迁移到自身项目时参考。

## 主要组件

- `OnlyofficeDemoApplication`：应用入口，扫描 `com.example.onlyoffice` 包以启用 starter 的自动装配。
- `controller/DemoController`：构建 `EditConfigRequest`、调用 `OnlyOfficeService`，并直接返回配置 Map。
- `resources/application.yml`：配置服务器端口（8095）以及 `onlyoffice` 基本参数。

## 使用方式

1. 启动 Document Server（参考 `docker/README.md`）。
2. 在根目录执行 `mvn -pl onlyoffice-demo spring-boot:run`。
3. 浏览器或 Postman 访问 `http://localhost:8095/demo/config`，即可获得一份可用于前端初始化的配置 JSON。

> 该 README 用于说明模块结构与调用流程，便于后续维护或团队成员了解示例用途。
