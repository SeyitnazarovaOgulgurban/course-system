# 高校选课系统

学生通过学号和密码登录，并查看仍有名额的课程。课程数据来自独立 MySQL 服务，每次查看或刷新都会重新查询数据库。

## 从四个压缩包还原工程

下载四个文件，分别解压到**同一个空文件夹**中，使 `pom.xml` 直接位于该文件夹根目录。接口契约为 v1.1，源码分组采用课堂补充说明。

| 压缩包 | 解压后的内容 | 职责 |
| --- | --- | --- |
| `view.zip` | `webapp/` | 登录页、课程页、CSS、浏览器 JavaScript 和本地静态资源 |
| `dao.zip` | `dao/`、`db/` | 自编 JDBC 查询与对象映射、数据库初始化脚本和连接说明 |
| `controller.zip` | `controller/` | Servlet、HTTP 参数、Session、状态码及 JSON 序列化 |
| `service.zip` | `service/`、`model/`、根目录的 `pom.xml` 和 `README.md` | 账号验证、剩余名额筛选、三个公共 record 和构建入口 |

如果四个 ZIP 都在当前目录，可以在 Windows PowerShell 中执行以下命令。请选择一个新的目标目录。

```powershell
$project = Join-Path $PWD 'course-system'
New-Item -ItemType Directory -Path $project -ErrorAction Stop | Out-Null
foreach ($zip in 'view.zip','dao.zip','controller.zip','service.zip') {
    Expand-Archive -LiteralPath (Join-Path $PWD $zip) -DestinationPath $project -ErrorAction Stop
}
Set-Location $project
```

直接解压后的目录可以执行 `mvn clean package`。根目录中存在 `webapp/index.html` 时，Maven 自动启用四包布局。所有 Java 类仍按 `edu.course.*` 的包名编译。

## 环境与构建

使用 JDK 17、Maven 3.9.x、Apache Tomcat 10.1.62、外部 MySQL Community Server 8.4。Servlet API 为 Jakarta Servlet 6.0，数据库驱动为 MySQL Connector/J 8.4.0。首次构建时 Maven 需要能下载已声明的依赖与插件。

```powershell
java -version
mvn -v
mvn clean package
```

检查 Maven 输出中的 Java 版本为 17。构建产物为 `target/course-system.war`，其中包含数据库驱动。Tomcat 提供 Servlet API。

## 在 Windows 启动

1. 启动独立的 MySQL 服务。按 `db/README.md` 运行 `db/init.sql`，建立只读实验账号并测试连接。
2. 在同一个 PowerShell 窗口设置环境变量。将 Tomcat 路径改成自己的实际目录，输入数据库账号的实际密码。

```powershell
$env:CATALINA_HOME = 'C:\tools\apache-tomcat-10.1.62'
$env:COURSE_DB_URL = 'jdbc:mysql://127.0.0.1:3306/course_system?characterEncoding=UTF-8&connectionTimeZone=UTC'
$env:COURSE_DB_USER = 'course_app'
$dbSecret = Read-Host 'Database password' -AsSecureString
$env:COURSE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $dbSecret).Password
```

3. 在 Tomcat 停止时部署 WAR，或使用 Tomcat 的正常重新部署流程。在刚设置环境变量的同一个窗口执行以下命令。

```powershell
Copy-Item '.\target\course-system.war' "$env:CATALINA_HOME\webapps\course-system.war" -Force
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

4. 浏览器打开 [学生登录页](http://localhost:8080/course-system/index.html)。在 IDEA 中也可以打开 `pom.xml`，选择 JDK 17，在 Tomcat 运行配置中设置上述三个变量，并把应用上下文设为 `/course-system`。修改环境变量后重启 Tomcat。

## 演示账号和 API

| 学号 | 教学密码 | 姓名 |
| --- | --- | --- |
| 20260001 | demo123 | 张三 |
| 20260002 | demo456 | 李四 |

- `POST ./api/login` 接收 URL 编码表单。请求体内各传一个 `studentId` 和 `password`。成功返回 200 和学生的学号、姓名。参数格式错误返回 400，凭据错误返回 401。
- `GET ./api/courses` 使用 Tomcat 的 `JSESSIONID` Cookie。成功返回 200 和课程数组，会话无效返回 401。数据库故障返回 500。响应均为 UTF-8 JSON，并设置 `Cache-Control: no-store`。
- DAO 读取按编号排列的全部课程。Service 仅保留 `remaining > 0`。统一数据在页面上显示 CS001、CS002、CS004。全部满员时返回空数组并显示“暂无可选课程”。
- 每次成功登录都会建立新会话，空闲超时为 1800 秒。登录请求失败后原会话失效。

## 按指南整理为 GitHub 项目的标准目录

如需提交指南中的标准 Maven 源码树，可在解压后的工程根目录运行以下 PowerShell 命令。两个布局使用相同的代码和同一个 POM。

```powershell
$javaRoot = 'src\main\java\edu\course'
New-Item -ItemType Directory -Force $javaRoot | Out-Null
foreach ($layer in 'controller','service','dao','model') {
    Move-Item -LiteralPath $layer -Destination $javaRoot
}
Move-Item -LiteralPath 'webapp' -Destination 'src\main\webapp'
mvn clean package
```

`db/`、`pom.xml`、本说明保留在根目录。按课程平台要求提交时，把原来的四个 ZIP 也放到仓库根目录，与 `pom.xml` 同级。真实数据库密码、Tomcat、JDK、IDE 缓存及 `target/` 不应上传。

## 验收复测

使用专用实验库。打开浏览器开发者工具的 Network 面板，查看状态码、`code` 和 `data`。

| 项目 | 操作和预期 |
| --- | --- |
| T01–T05 | 两个账号分别登录。错密码和未知学号均为 401 / INVALID_CREDENTIALS。缺少、空白、重复参数为 400 / INVALID_PARAMETER。 |
| T06–T11 | 无 Cookie 访问课程为 401 / UNAUTHORIZED。登录后课程顺序和数值正确，刷新仍能访问。清 Cookie 后提示登录。成功登录后再次错登，旧会话也不能再查询课程。 |
| T12–T13 | 独立检查 DAO 的 4 条记录、Service 的 3 条记录及 Student 的两个字段。从四个 ZIP 的空目录完成 Maven 构建、初始化数据库并部署。 |
| T14 | 已登录时，通过数据库将 CS003 的 remaining 改为 1，刷新后出现 CS003。恢复为 0 后刷新，该课程消失。 |
| T15 | 暂停专用 MySQL，分别测试已认证的课程请求和正确凭据的登录请求，均应返回 500 / INTERNAL_ERROR。恢复服务后重新登录和查询。 |

所有课程的 remaining 临时设为 0 时，已登录用户应收到 200 和空数组。实验后重新执行 `db/init.sql` 恢复统一数据。

## 本版实测结果

在 Linux 上使用 JDK 17、Maven 3.9.9、Tomcat 10.1.62 和独立的 MySQL 8.4.0 完成了 T01 至 T15。四个 ZIP 在空目录中解压后直接构建成功，初始化脚本在新建数据库中连续执行两次均成功。使用只读数据库账号部署后，两个账号均能登录，查询结果与统一数据一致。

通过实际修改 CS003 的名额、停止并重新启动 MySQL，验证了列表更新、HTTP 500 和恢复后的正常响应。Chromium 中另行验证了错误登录、刷新、清除 Cookie、390 像素宽的课程卡片、空状态和数据库恢复后的重试按钮。

上述验收范围内未发现已知功能问题。Windows 的部署命令见上文，实测记录来自 Linux 环境。
