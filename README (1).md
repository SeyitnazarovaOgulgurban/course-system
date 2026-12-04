# 数据库安装、初始化与验证

使用独立运行的 MySQL Community Server 8.4（InnoDB），应用通过 `com.mysql:mysql-connector-j:8.4.0` 和标准 JDBC 连接。数据编码为 utf8mb4。

## 初始化实验库

1. 在自己的电脑上安装并启动 MySQL Server 8.4，确认服务器监听的地址和端口。Windows 可在“服务”中启动安装程序创建的 MySQL 服务。下面以本机 TCP 3306 为例。
2. 用具有建库和建表权限的本机账号打开 MySQL 命令行。使用 PowerShell 时可以执行下列命令。

```powershell
mysql --default-character-set=utf8mb4 -u root -p
```

3. 在 **mysql 命令行**执行初始化脚本。把示例替换为实际的绝对路径，使用正斜杠。

```sql
SOURCE C:/web-lab/course-system/db/init.sql
```

脚本创建专用数据库 `course_system`、两张表 `lab_student_accounts` 和 `lab_courses`，写入两名学生与四门课程。重复执行会恢复这里定义的账号与课程数值，保留其他记录。验收请使用仅含统一数据的专用实验库。Web 应用启动及查询时均不会重新初始化数据库。

## 只读运行账号

首次配置时由数据库管理员创建运行账号。执行前把占位符换成本机自选密码。已有专用账号时只需确认其有 SELECT 权限。以下授权仅适用于本机 TCP 连接。

```sql
CREATE USER 'course_app'@'127.0.0.1' IDENTIFIED BY '<YOUR_LOCAL_PASSWORD>';
GRANT SELECT ON course_system.* TO 'course_app'@'127.0.0.1';
```

在新的终端验证实际 TCP 连接。

```powershell
mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u course_app -p --default-character-set=utf8mb4 course_system
```

```sql
SELECT student_id, student_name FROM lab_student_accounts ORDER BY student_id;
SELECT course_id, credits, capacity, remaining FROM lab_courses ORDER BY course_id;
```

初始课程数据应为 CS001（3, 40, 15）、CS002（4, 50, 8）、CS003（3, 40, 0）、CS004（4, 60, 20）。

## Tomcat 进程环境变量

| 变量 | 示例 |
| --- | --- |
| `COURSE_DB_URL` | `jdbc:mysql://127.0.0.1:3306/course_system?characterEncoding=UTF-8&connectionTimeZone=UTC` |
| `COURSE_DB_USER` | `course_app` |
| `COURSE_DB_PASSWORD` | `<YOUR_LOCAL_PASSWORD>` |

在启动 Tomcat 的终端或 IDEA 的 Tomcat 运行配置中设置变量，重启该进程。Windows PowerShell 的完整命令见根目录 README。Web 应用仅查询数据库，修改测试数据时请使用具有写权限的实验管理员账号。

## T14 的数据变化

```sql
USE course_system;
UPDATE lab_courses SET remaining = 1 WHERE course_id = 'CS003';
```

在仍然登录的课程页刷新列表，应立即看到 CS003。完成后恢复实验数据，再次刷新列表。

```sql
UPDATE lab_courses SET remaining = 0 WHERE course_id = 'CS003';
```

测试空列表时可以在专用实验库执行 `UPDATE lab_courses SET remaining = 0;`。完成后重新执行初始化脚本。
