# 高校选课系统 · WEB 应用开发实验一

学生使用实验账号登录，通过浏览器查看仍有名额的课程。系统遵循实验指南的接口契约 v1.1。

## 运行环境

| 项目 | 版本或实现 |
| --- | --- |
| Java | JDK 17，编译目标 Java 17 |
| Maven | 3.9.x |
| Web 容器 | Apache Tomcat 10.1.62，Jakarta Servlet 6.0 |
| 数据库 | PostgreSQL 17.11，独立进程 |
| 数据库驱动 | `org.postgresql:postgresql:42.7.10` |
| 前端 | HTML、CSS、JavaScript 和浏览器原生 Fetch API |

## 初始化和部署

1. 启动 PostgreSQL 服务，按 [数据库配置说明](db/README.md) 建库、导入统一实验数据、创建只读账号并测试连接。
2. 在项目根目录执行以下命令。确认 Maven 输出显示使用 JDK 17。

   ```text
   java -version
   mvn -v
   mvn clean package
   ```

3. 将 `target/course-system.war` 复制到 Tomcat 的 `webapps/` 目录。如果已有同名应用，先停止 Tomcat，再替换旧 WAR 并清理该应用的旧解包目录 `webapps/course-system/`。
4. 在启动 Tomcat 的终端设置 `COURSE_DB_URL`、`COURSE_DB_USER`、`COURSE_DB_PASSWORD`。IDE 部署时，在 Tomcat 的运行配置中设置同名环境变量。配置变更后重启 Tomcat。

   Windows PowerShell 示例，先将占位密码替换为实验数据库账号密码。

   ```powershell
   $env:COURSE_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/course_system'
   $env:COURSE_DB_USER = 'course_reader'
   $env:COURSE_DB_PASSWORD = '替换为数据库密码'
   & 'C:\path\to\apache-tomcat-10.1.62\bin\catalina.bat' run
   ```

   macOS 或 Linux 示例。

   ```sh
   export COURSE_DB_URL='jdbc:postgresql://127.0.0.1:5432/course_system'
   export COURSE_DB_USER='course_reader'
   export COURSE_DB_PASSWORD='替换为数据库密码'
   "$CATALINA_HOME/bin/catalina.sh" run
   ```

5. 打开 [学生登录页](http://localhost:8080/course-system/index.html)。若 Tomcat 使用其他端口，请在浏览器地址中相应替换。

## 实验账号

| 学号 | 姓名 | 实验登录密码 |
| --- | --- | --- |
| `20260001` | 张三 | `demo123` |
| `20260002` | 李四 | `demo456` |

## API

路径以 `/course-system` 为应用上下文。响应为 UTF-8 JSON，包含 `code`、`message`、`data`，并设置 `Cache-Control: no-store`。

| 请求 | 成功响应 | 错误响应 |
| --- | --- | --- |
| `POST /api/login`，表单字段 `studentId`、`password` | 200 `SUCCESS`，返回学号和姓名，建立 1800 秒不活动超时的 Session | 400 `INVALID_PARAMETER`，401 `INVALID_CREDENTIALS`，500 `INTERNAL_ERROR` |
| `GET /api/courses`，浏览器自动携带 `JSESSIONID` | 200 `SUCCESS`，按课程编号返回剩余名额大于零的课程 | 401 `UNAUTHORIZED`，500 `INTERNAL_ERROR` |

## 分层职责

| 层 | 源码位置 | 职责 |
| --- | --- | --- |
| View | `src/main/webapp/` | 接收表单输入，调用 API，渲染课程、空状态和错误提示。 |
| Controller | `src/main/java/edu/course/controller/` | 处理 HTTP 参数、Cookie 会话、状态码和 JSON。 |
| Service | `src/main/java/edu/course/service/` | 精确校验账号密码，筛选剩余名额大于零的课程。 |
| DAO | `src/main/java/edu/course/dao/` | 执行 JDBC 参数化查询、映射记录和释放资源。 |

公共 `model/` 包包含指南给出的三个 record。

## 四个分层源码 ZIP

按实验指南第 12.2 节，各 ZIP 包仅包含对应层的源码，解压后各有一个顶层目录。

| 压缩包 | 项目中的源码目录 | 解压后唯一顶层目录 |
| --- | --- | --- |
| `view.zip` | `src/main/webapp/` | `webapp/` |
| `controller.zip` | `src/main/java/edu/course/controller/` | `controller/` |
| `service.zip` | `src/main/java/edu/course/service/` | `service/` |
| `dao.zip` | `src/main/java/edu/course/dao/` | `dao/` |

这四个提交包位于仓库根目录。公共 `model/`、`pom.xml` 和 `db/` 保存在完整项目的相应位置。

### 用根目录四个提交包复现

下载根目录的四个 ZIP，并下载 `common.zip`。公共包提供三个 Model 类、`pom.xml`、数据库初始化脚本和运行说明。把五个 ZIP 放在同一目录。 [下载 common.zip](https://github.com/jiexushengmouhuangzhong/course-system-lab01/blob/main/reproducible/support/common.zip)

在 Windows PowerShell 中，从下载目录执行以下命令。公共包先建立 Maven 目录结构，再把四层源码解压到相应位置。

```powershell
$project = (New-Item -ItemType Directory -Path '.\course-system-restored').FullName
Expand-Archive -LiteralPath 'common.zip' -DestinationPath $project
Expand-Archive -LiteralPath 'view.zip' -DestinationPath (Join-Path $project 'src/main')
foreach ($archive in 'controller.zip', 'service.zip', 'dao.zip') {
    Expand-Archive -LiteralPath $archive -DestinationPath (Join-Path $project 'src/main/java/edu/course')
}
Set-Location -LiteralPath $project
mvn clean package
```

macOS 或 Linux 上可以将 `common.zip` 解压到空目录，将 `view.zip` 解压到该目录的 `src/main/`，将其他三个提交包解压到 `src/main/java/edu/course/`。构建后按上面的步骤配置 PostgreSQL 并部署 WAR。

## 从复现包构建

从仓库的 `reproducible/` 目录下载四个同名 ZIP，并解压到同一个空目录。包内保留 Maven 工程的相对路径。其中 `dao.zip` 带有公共 Model、Maven 配置、数据库初始化脚本和运行说明。解压后，目标目录的根目录会有 `pom.xml`，各层源码会合并到 `src/`。 [复现包下载目录](https://github.com/jiexushengmouhuangzhong/course-system-lab01/tree/main/reproducible)

在 Windows PowerShell 中，切到刚下载的四个复现包所在目录后执行。

```powershell
$project = New-Item -ItemType Directory -Path '.\course-system-restored'
foreach ($archive in 'view.zip', 'controller.zip', 'service.zip', 'dao.zip') {
    Expand-Archive -LiteralPath $archive -DestinationPath $project.FullName
}
Set-Location -LiteralPath $project.FullName
mvn clean package
```

macOS 或 Linux 上可以用 `unzip -d <同一个空目录>` 分别解压四个包，再进入该目录执行 `mvn clean package`。WAR 生成后，根据上面的步骤初始化 PostgreSQL 并部署到 Tomcat。

## 验收记录

使用 JDK 17.0.21.1、Maven 3.9.9、Tomcat 10.1.62、PostgreSQL 17.11 和 Microsoft Edge 通过了指南中的 T01–T15。

| 用例 | 验证结果 |
| --- | --- |
| T01–T05 | 两个实验账号均可登录，错误凭证返回 401，缺失、空白和重复参数返回 400。 |
| T06–T11 | 未登录时返回 401。登录后返回 CS001、CS002、CS004。刷新保留会话，清除 Cookie 后提示重新登录。再次错误登录会使旧会话失效。 |
| T12–T13 | DAO 返回四门课，Service 返回三门可选课程。已从四个提交包和公共包还原工程，也已从四个复现包还原工程。使用 JDK 17 构建并部署 WAR。 |
| T14 | 将 CS003 的剩余名额设为 1 后立即出现在 API 中，恢复为 0 后从结果消失。 |
| T15 | 停止测试数据库后，已认证课程查询和登录均返回 500 `INTERNAL_ERROR`。数据库重启后复测成功，统一数据已恢复。 |
| 补充 | 已验证无可选课程页面、JSON 字符串转义、窄屏表格滚动和两套 ZIP 与源码逐文件一致。 |

会话失效通过清除 Cookie 验证，1800 秒闲置上限通过检查 Servlet 配置确认。上述验收用例未发现已知问题。

运行截图见 [学生登录](https://github.com/jiexushengmouhuangzhong/course-system-lab01/blob/main/screenshots/login.png) 和 [可选课程](https://github.com/jiexushengmouhuangzhong/course-system-lab01/blob/main/screenshots/courses.png)。
