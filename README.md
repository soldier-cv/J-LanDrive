# J-LanDrive

免客户端的轻量级局域网文件共享 Web 工具，在手机、平板或电脑浏览器中直接浏览主机磁盘、高速下载与上传大文件。

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Java](https://img.shields.io/badge/Java-21%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)
[![CI](https://github.com/soldier-cv/J-LanDrive/actions/workflows/ci.yml/badge.svg)](https://github.com/soldier-cv/J-LanDrive/actions/workflows/ci.yml)

![J-LanDrive 目录浏览与快速上传界面](docs/screenshots/desktop-files.png)

<details>
<summary>查看更多截图：根磁盘视图与写保护提示</summary>

![J-LanDrive 磁盘根视图](docs/screenshots/desktop-drives.png)

</details>

> 以上截图渲染自本项目真实前端页面（`src/main/resources/static/index.html`），展示路径与文件列表为演示数据。
>
> **获取方式**：本项目目前尚未发布预编译 Release 安装包，请按下方「快速开始」使用 Java 21 + Maven 在本地构建运行（也可使用仓库自带脚本打包为 Windows 免安装程序）。

---

## 核心特性

- **免装客户端，打开浏览器即用**：局域网内任意手机、平板、电脑访问主机 IP 与端口即可互传文件。
- **单文件直链与多选 ZIP 打包**：支持单文件直链下载与多选/文件夹打包为 ZIP 下载，采用两阶段预准备机制，兼容 IDM 等多线程下载器。
- **大文件上传与防覆盖**：默认支持最大 10 GB 单文件上传，拖拽即可传到当前目录；重名文件自动追加序号（如 `file(1).txt`），避免静默覆盖。
- **快捷入口与根视图保护**：左侧内置桌面、文档、下载等快捷入口；磁盘根目录（`/`）启用写保护，防止误传到非法路径。
- **纯内网零外链**：Vue 3 与 Element Plus 等前端静态资源全部本地内联托管，无外网 CDN 依赖，无数据库依赖。

---

## 是什么

J-LanDrive 是一款基于 Spring Boot 3 与 Vue 3 的轻量级单体 Web 应用，适合家庭、办公室或实验室局域网内临时共享主机磁盘文件、手机导出大视频或跨系统快传资料。

**明确不做什么**：
- **不做公网网盘**：无用户体系、无登录鉴权、无权限隔离，不适合暴露在公网环境。
- **不引入外部依赖**：无需安装 MySQL、Redis 或 Nginx，单进程直接读写本机文件系统。

---

## 快速开始

### 前置条件

- **Java 21+**（JDK 21）
- **Maven 3.x**（若已拥有编译好的 `.jar` 文件，运行阶段只需 Java 21+）

### 3 步启动

```bash
# 1. 克隆仓库
git clone https://github.com/soldier-cv/J-LanDrive.git
cd J-LanDrive

# 2. 编译打包
mvn clean package -DskipTests

# 3. 启动 Web 服务（默认监听 8000 端口）
java -jar target/j-landrive-*.jar
```

### 验证启动成功

终端出现 Spring Boot 启动完成日志后，在本机浏览器打开 `http://localhost:8000`，或在同局域网其他设备打开：

```text
http://<本机局域网IP>:8000
```

能看到磁盘列表与左侧快捷入口即表示运行成功。

---

## 部署

### 1. 后台常驻运行（Linux / macOS）

```bash
nohup java -Xms256m -Xmx1024m -jar target/j-landrive-*.jar > landrive.log 2>&1 &
```

### 2. Docker 运行（Linux / NAS）

先在宿主机完成构建（或在构建机编译好 JAR 后复制到当前目录），再将 JAR 文件与需要共享的宿主目录一并挂载进容器：

```bash
# 1. 编译并将产物复制为固定文件名
mvn clean package -DskipTests
cp target/j-landrive-*.jar ./j-landrive.jar

# 2. 启动容器（将 /data/shared 替换为你要共享的宿主机目录）
docker run -d \
  --name j-landrive \
  -p 8000:8000 \
  -v "$(pwd)/j-landrive.jar:/app/j-landrive.jar:ro" \
  -v /data/shared:/shared \
  eclipse-temurin:21-jre-alpine \
  java -jar /app/j-landrive.jar
```

> 若不挂载 JAR 文件路径 `/app/j-landrive.jar`，容器会因找不到文件而无法启动。

### 3. Windows 独立程序打包（免装 Java）

仓库提供两套 Windows 离线打包脚本：

- **独立运行目录（jpackage）**：
  ```powershell
  .\package.ps1
  ```
  生成带内置 JRE 的独立目录（位于 `dist/J-LanDrive`），复制到其他 Windows 电脑即可双击运行。

- **原生单文件可执行程序（GraalVM Native Image）**：
  ```powershell
  .\package-native.ps1
  ```
  通过 GraalVM AOT 编译为启动更快的独立 `.exe` 文件（需本机预装 GraalVM 21 及 Native Image 环境）。

---

## 配置

开箱即用，无需 `.env` 文件。默认配置位于 [`src/main/resources/application.properties`](src/main/resources/application.properties)，均可通过命令行参数或环境变量覆盖：

| 配置键（properties） | 环境变量 | 必填 | 默认值 | 说明 |
| :--- | :--- | :---: | :--- | :--- |
| `server.port` | `SERVER_PORT` | 否 | `8000` | Web 服务监听端口 |
| `spring.servlet.multipart.max-file-size` | `SPRING_SERVLET_MULTIPART_MAX_FILE_SIZE` | 否 | `10GB` | 单个上传文件体积上限 |
| `spring.servlet.multipart.max-request-size` | `SPRING_SERVLET_MULTIPART_MAX_REQUEST_SIZE` | 否 | `10GB` | 单次上传请求总体积上限 |

临时修改端口示例：

```bash
java -jar target/j-landrive-*.jar --server.port=9000
# 或使用环境变量
SERVER_PORT=9000 java -jar target/j-landrive-*.jar
```

---

## 已知限制

- **无鉴权设计，严禁直接暴露到公网**：本工具不内置任何登录密码或权限控制，网络内所有能访问监听端口的设备均可浏览、下载主机文件并向目录上传文件。**请仅在可信的家庭/办公局域网或 VPN（如 WireGuard / Tailscale）内使用。**
- **根目录禁止直接上传**：在根磁盘视图（`/`）下上传按钮处于禁用状态，需先进入具体磁盘或文件夹后再上传。
- **批量打包 ZIP 临时缓存**：多选打包通过 `/api/download/zip/prepare` 生成临时令牌，ZIP 缓存有效期 5 分钟，以兼容 IDM 等并发下载器的探测请求。
- **端口冲突排查**：若提示 `Port 8000 is already in use`，可按上方配置更换 `--server.port`，或结束占用 8000 端口的进程。

---

## 文档与开发

- **技术栈**：Java 21 / Spring Boot 3.5 / Hutool / Vue 3 / Element Plus（静态资源全本地托管）
- [`CHANGELOG.md`](CHANGELOG.md)：版本变更记录
- [`AGENTS.md`](AGENTS.md)：仓库工程规范与构建说明
- [`pom.xml`](pom.xml)：Maven 依赖与构建配置

---

## 许可与致谢

本项目采用 [MIT License](LICENSE) 开源。
