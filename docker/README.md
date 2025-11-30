# OnlyOffice Document Server 9.1 部署指南

## 前置条件

- 已安装 Docker 及 Docker Compose v2+
- 服务器可访问公网以拉取镜像
- 已准备好对外暴露的域名或内网地址

## 快速开始

1. **创建 `.env`（可选）**  
   在 `docker/` 目录下新增 `.env`，用于覆盖 JWT 密钥等敏感参数：

   ```
   ONLYOFFICE_JWT_SECRET=请替换为长度足够的随机字符串
   ```

2. **启动 Document Server**

   ```bash
   cd docker
   docker compose up -d
   ```

   - 默认将容器 80 端口映射到宿主 8080；如需 HTTPS，可在反向代理层（Nginx/Traefik）处理证书并转发至 80，或在容器中配置证书并开放 8443。
   - 数据、日志、字体等目录通过命名卷持久化：`document_data`、`document_log`、`document_lib`、`document_fonts`。

3. **验证服务**

   浏览器访问 `http://<宿主IP>:8080/`，若看到 OnlyOffice Document Server 欢迎页即表示启动成功。

## 常用操作

- **查看日志**

  ```bash
  docker compose logs -f documentserver
  ```

- **停止服务**

  ```bash
  docker compose down
  ```

- **清理数据卷**（慎用）

  ```bash
  docker compose down -v
  ```

## 配置说明

| 变量                      | 默认值/示例                    | 说明                                           |
| ------------------------- | ------------------------------ | ---------------------------------------------- |
| `ONLYOFFICE_JWT_SECRET`   | `change_me`                    | 供 Spring Boot 服务与 Document Server 交互的 JWT 密钥，务必设置为复杂值 |
| `JWT_HEADER`              | `Authorization`                | Document Server 回调/请求使用的 JWT Header 名  |
| `JWT_IN_BODY`             | `true`                         | 允许在请求体中携带 JWT，便于回调               |
| `USE_UNAUTHORIZED_STORAGE`| `true`                         | 允许使用未授权存储（开发/内网环境方便测试）    |
| `TZ`                      | `Asia/Shanghai`               | 容器时区                                      |
| `DS_CUSTOM_FONTS`         | `/usr/share/fonts/truetype/custom` | 指示容器中自定义字体所在目录，已通过挂载 `./fonts` 提供 |
| `DS_DEFAULT_LANGUAGE`     | `zh-CN`                        | 影响初始文档语言，可按需修改                   |

## 与 Spring Boot 应用集成

在应用的配置文件中将 `onlyoffice.server-url` 指向 `http://documentserver:80/`（容器内网络）或 `http://<宿主IP>:8080/`（外部），并确保 starter 模块使用的 JWT secret 与此处保持一致。后续将于 `docs/onlyoffice-guide.md` 中提供一键集成说明。

## 自定义扩展

### 1. 添加字体

- 将 `.ttf` / `.otf` 等字体文件放入 `docker/fonts/`，容器会通过卷挂载到 `/usr/share/fonts/truetype/custom`。
- 更新字体后执行 `docker compose restart documentserver` 使 Document Server 重新索引字体。

### 2. 替换默认 Word 模板

- Document Server 使用 `/var/www/onlyoffice/documentserver/server/FileConverter/bin/empty/` 中的 `new.docx`、`new.xlsx`、`new.pptx` 等文件作为新建文档模板。
- 将自定义模板（文件名保持与原始文件一致）复制到 `docker/templates/`，Compose 会将该目录覆盖到容器内对应路径。
- 重新启动容器后，所有新建文档会使用新的默认模板。

### 3. 自定义配置

- `./config/local.json` 会被挂载到 `/etc/onlyoffice/documentserver/local.json`，可在其中开启/关闭功能（如 `services.CoAuthoring.autoAssembly`）、调整转换限制等。
- 修改配置后重启服务生效，建议在变更前备份原配置。
