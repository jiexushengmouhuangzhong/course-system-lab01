# PostgreSQL 初始化与连接

本项目使用 PostgreSQL 17.11 和 JDBC 驱动 `org.postgresql:postgresql:42.7.10`。安装 PostgreSQL 后，启动服务并将 `psql` 加入终端的 PATH。数据库与 Tomcat 是两个独立进程。

以下命令从项目根目录执行。示例使用数据库管理员 `postgres`，请按本机配置调整主机、端口或管理员账号。

## 建库、初始化和授权

1. 使用 `psql -h 127.0.0.1 -U postgres -d postgres` 登录。首次执行以下命令，然后用 `\q` 退出。数据库名称可自选。

   ```sql
   CREATE DATABASE course_system WITH ENCODING 'UTF8' TEMPLATE template0;
   ```

2. 导入初始化脚本。在 PowerShell 可用 `$env:PGCLIENTENCODING = 'UTF8'` 设置客户端编码，在 macOS 或 Linux 可运行 `export PGCLIENTENCODING=UTF8`。

   ```text
   psql -h 127.0.0.1 -U postgres -d course_system -v ON_ERROR_STOP=1 -f db/init.sql
   ```

   脚本在事务中创建 `course_lab` 架构和两张实验表。重复执行会恢复指定的两名学生和四门课程，保留其他记录。请在专用实验数据库中执行。

3. 使用 `psql -h 127.0.0.1 -U postgres -d course_system` 登录，创建应用专用账号，并通过提示输入密码。账号已存在时，继续执行数据库授权即可。

   ```sql
   CREATE ROLE course_reader LOGIN;
   \password course_reader
   GRANT CONNECT ON DATABASE course_system TO course_reader;
   GRANT USAGE ON SCHEMA course_lab TO course_reader;
   GRANT SELECT ON course_lab.student_account, course_lab.course TO course_reader;
   ```

4. 验证只读账号的连接及课程数据。命令会在需要时提示输入密码，预期返回四条记录，其中 CS003 的剩余名额为 0。

   ```text
   psql -h 127.0.0.1 -U course_reader -d course_system -c "SELECT course_id, remaining FROM course_lab.course ORDER BY course_id;"
   ```

## Tomcat 环境变量

| 变量 | 示例 |
| --- | --- |
| `COURSE_DB_URL` | `jdbc:postgresql://127.0.0.1:5432/course_system` |
| `COURSE_DB_USER` | `course_reader` |
| `COURSE_DB_PASSWORD` | `替换为本机生成的数据库密码` |

在启动 Tomcat 的终端或 IDE 的 Tomcat 运行配置中设置这些变量，再启动或重启 Tomcat。参见 [项目部署步骤](../README.md#初始化和部署)。将真实连接凭证留在本机的运行环境中。初始化脚本中的学生账号仅用于虚构实验数据。
