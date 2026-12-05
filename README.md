# vehicle-violation-management — 车辆违章信息管理系统

> 这是我 **2019 年 12 月《交通信息技术应用》课程设计**《车辆违章信息管理系统设计》的重写版。
> 面向超限超载治理：登记车辆信息和违章记录，按车牌查询，统计罚款，导入导出 Excel，按角色分配菜单权限，记录操作日志。

> **开发状态**：2.0 是按课程设计说明书重写的版本，已用 Temurin JDK 21 + Maven 3.9 编译、启动并通过自动化测试
> （验证码登录、全部菜单页面渲染、各列表接口、车辆新增与操作日志）。默认连 MySQL 的配置尚未实测，浏览器里的交互也还没有逐项点过。

## 功能

| 模块 | 说明 |
|---|---|
| 登录 | 账号 + 密码 + 图形验证码；登录后弹出欢迎通知（时间与系统同步）；admin 仍在用初始密码时登录页有提示 |
| 首页 | 车辆数、超限超载数、违章数、待处理数、本月罚款；近 6 个月违章数量；最新违章 |
| 车辆基本信息 | 增删改查、分页、按车牌和驾驶员搜索、Excel 导入 / 导出 / 模板下载；自动计算超限率和是否超限 |
| 车辆违章管理 | 增删改查、按车牌 / 状态 / 日期段查询、登记处理结果、Excel 导入 / 导出 |
| 角色管理 | 新增角色、给角色勾选可见菜单，保存后立即生效 |
| 管理员 | 账号的增删改、分配角色、启用 / 停用、重置密码 |
| 系统日志 | 记录每次新增 / 修改 / 删除 / 导入 / 登记操作的操作人、IP、参数、耗时、成败 |
| 系统设置 | 修改本人密码、查看系统信息 |

权限模型：账号 → 角色 → 菜单。`super_admin` 角色拥有全部菜单；其它角色以「角色管理 → 分配权限」里勾选的为准，接口用 `@RequireMenu("菜单标识")` 校验，没有权限返回 403。

## 技术栈

- Java 17、Spring Boot 3.3、Spring MVC、MyBatis 3、PageHelper
- Thymeleaf + Layui 2.9（Layui 文件放在 `static/layui`，不依赖外网 CDN）
- MySQL 8（生产）/ H2 内存数据库（默认，零安装）
- Apache POI（Excel）、BCrypt（密码哈希）、Spring AOP（操作日志）

## 运行

需要 JDK 17 或更高版本和 Maven。

```bash
mvn spring-boot:run
# 打包
mvn clean package && java -jar target/vehicle-violation-management-2.0.0.jar
# 测试
mvn test
```

打开 http://localhost:8080 。首次启动会自动建表并写入初始数据：

| 账号 | 密码 | 角色 |
|---|---|---|
| `admin` | `admin123` | 超级管理员 |
| `clerk` | `123456` | 信息录入员（只有首页、车辆基本信息、车辆违章管理） |

默认用内存数据库，重启后数据清空，并写入 5 条车辆、5 条违章作为示例。

### 连接 MySQL

先建一个空库（`CREATE DATABASE vms DEFAULT CHARACTER SET utf8mb4;`），再用 `mysql` 配置启动，表会在首次启动时自动创建：

```bash
export VMS_DB_USER=vms VMS_DB_PASSWORD='你的密码'
export VMS_DB_URL='jdbc:mysql://localhost:3306/vms?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
java -jar target/vehicle-violation-management-2.0.0.jar --spring.profiles.active=mysql
```

数据库密码只从环境变量读取，不写进仓库。

## 目录

```
src/main/java/xhu/luy/vms/
  VmsApplication.java
  common/        Result / PageResult / BusinessException / 全局异常处理 / Excel 工具
  config/        拦截器注册、密码编码器、首次启动的初始数据
  security/      登录用户、@RequireMenu、登录拦截器
  business/      车辆、违章：entity / mapper / service
  system/        角色、菜单、账号、操作日志：entity / mapper / service / log(切面)
  web/           PageController（页面）、web/api/*Controller（REST 接口）
src/main/resources/
  schema.sql             建表语句（MySQL 与 H2 通用）
  mapper/*.xml           MyBatis 的 SQL
  templates/             Thymeleaf 页面
  static/                vms.js、vms.css、Layui
```

## 与课程设计说明书的对应

说明书里的功能都已实现，下面是有意改动的地方：

| 说明书 | 现在 | 原因 |
|---|---|---|
| Java 8、Spring Boot 2.x | Java 17、Spring Boot 3.3 | 旧版本已停止维护 |
| 字段 `adress_detain`、`fine_by_TM`、`carlicense` | `detain_address`、`fine_by_tm`、`plate_no` | 修正拼写，统一小写下划线 |
| 密码明文存库 | BCrypt 哈希 | 安全 |
| 数据库密码写在配置里提交到仓库 | 只从环境变量读取 | 原仓库因此泄露过密码 |
| Layui 前端模板（在线 CDN） | Layui 放在项目内 | 内网、手机热点下也能打开 |
| 百度 AI 车牌识别（结论里提到，未实现） | 未实现 | 需要付费接口 |

说明书里的模块树和前端菜单结构两张图是 EMF 格式，重写时没能打开，菜单是按正文 4.2–4.5 节的文字描述还原的。

## 没有做的

- 百度 AI 车牌识别接口
- 公告、数据库备份页面（需求分析里提到，说明书第 4 章没有实现）
- 操作日志不能在页面里清理

## 许可证

未选择开源许可证。
