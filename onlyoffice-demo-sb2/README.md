# onlyoffice-demo-sb2 模块说明

## 模块定位

`onlyoffice-demo-sb2` 是面向 Spring Boot 2.7.x 的示例应用，用于验证 `onlyoffice-integration-starter-sb2` 的使用方式。应用提供 `/demo-sb2/config` 接口，返回一份可直接被前端使用的 OnlyOffice 配置。

## 代码组成

- `OnlyofficeDemoSb2Application`：应用入口，扫描 `com.example.onlyoffice.sb2` 包以启用 starter。
- `controller/DemoSb2Controller`：创建 `EditConfigRequest`，调用 `OnlyOfficeService#createEditorConfig` 并返回配置 Map。
- `resources/application.yml`：端口与 `onlyoffice` 示例配置。

## 启动步骤

1. 保证 Document Server 已运行（参考 docker 部署指南）。
2. 在仓库根目录执行 `mvn -pl onlyoffice-demo-sb2 spring-boot:run`。
3. 访问 `http://localhost:8096/demo-sb2/config`，即可验证 starter 是否工作正常。

> 借助该 README，团队成员可以快速了解 Boot2 示例的用途、目录结构及运行方式，便于排查问题或扩展更多调试接口。
