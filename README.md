# 瑞吉外卖

瑞吉外卖系统的后端示例项目，当前包含员工登录与密码修改、登录失败锁定、顾客短信验证码登录/自动注册，以及用于本地演示的静态页面。

## 技术栈

- Java 17
- Spring Boot 4
- MyBatis-Plus
- MySQL
- Maven

## 环境要求

- JDK 17 或更高版本
- Maven 3.6 或更高版本
- MySQL

应用默认连接本机的 `reggie` 数据库，数据库用户名默认为 `root`，密码默认为空。可通过环境变量覆盖连接配置：

| 环境变量 | 默认值 |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/reggie?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | 空 |

项目当前未包含数据库建表脚本；启动前请准备好与瑞吉外卖项目匹配的数据库及 `employee`、`user` 等表结构。

## 运行

在项目根目录执行：

```shell
mvn spring-boot:run
```

应用默认运行在 `http://localhost:8080`。本地演示页面：

- `http://localhost:8080/login-demo.html`
- `http://localhost:8080/verify.html`

验证码目前用于本地演示，会在应用日志中输出；项目没有集成真实短信服务。不要将演示配置直接用于生产环境。

## 主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `POST` | `/employee/login` | 员工登录 |
| `POST` | `/employee/updatePassword` | 修改员工密码 |
| `POST` | `/employee/logout` | 员工退出 |
| `POST` | `/user/sendMsg` | 获取顾客登录验证码 |
| `POST` | `/user/login` | 顾客验证码登录；新手机号会自动注册 |

## 测试

```shell
mvn test
```

测试使用应用配置的 MySQL 数据源，运行前需要准备数据库和对应表结构。
