# 企业级后台管理系统(java-pro)架构方案

## 一、总体路线:三阶段演进

| 阶段 | 目标 | 形态 |
|---|---|---|
| **阶段一(本次实施)** | 模块化单体:登录 + RBAC + Redis + Docker 全部跑通 | Spring Boot 3 多模块单体 |
| **阶段二(蓝图)** | 企业级深化:操作日志、文件上传、监控、链路日志 | 单体增强 |
| **阶段三(蓝图)** | 微服务化:Nacos/Gateway/OpenFeign/Sentinel/Seata/MQ/链路追踪 | Spring Cloud Alibaba |

先单体后拆分的好处:登录、RBAC、缓存这些核心能力先在简单架构里吃透,拆微服务时按模块平移,能同时掌握两种架构的取舍。

## 二、阶段一技术栈(已确认选型)

| 领域 | 技术 | 说明 |
|---|---|---|
| 基础 | JDK 17 + Spring Boot 3.3.x | Jakarta 命名空间 |
| ORM | MyBatis-Plus 3.5.x (spring-boot3-starter) | 国内主流,SQL 可控 |
| 数据库 | MySQL 8.0 + Flyway | Flyway 管理表结构版本演进 |
| 缓存 | Spring Data Redis + Redisson | 会话、缓存、分布式锁 |
| 认证 | Spring Security 6 + jjwt 0.12.x | 双 token + Redis 会话管控 |
| 文档 | SpringDoc OpenAPI (Swagger UI) | 唯一调试入口(纯后端方案) |
| 校验/工具 | Hibernate Validator + Lombok | |
| 部署 | Docker + Docker Compose | MySQL/Redis/应用一键起 |

## 三、Maven 多模块结构

```
java-pro/
├── pom.xml                    # 父POM:统一依赖版本、编译配置
├── docker/
│   ├── docker-compose.yml     # mysql8 + redis7 + app(带healthcheck)
│   ├── mysql/init/            # 建库脚本(表结构交给Flyway)
│   └── Dockerfile             # 应用镜像:多阶段构建(maven构建→JRE运行)
├── java-common/               # 零框架依赖:Result、异常体系、错误码、工具类、注解
├── java-framework/            # 技术组件封装:security/redis/mybatis/web/log 四个包
├── java-module-system/        # 系统管理业务:用户/角色/菜单/部门/字典/日志
└── java-server/               # 启动模块:AdminApplication + application.yml(dev/prod)
```

依赖方向:server → module-system → framework → common,单向不回环。后期拆微服务时 `java-module-system` 直接升级为独立服务,common/framework 复用。

## 四、RBAC 数据库设计(经典五表 + 企业扩展)

**核心五表**:
- `sys_user`:用户(dept_id 归属部门,BCrypt 密码,逻辑删除)
- `sys_role`:角色(role_key 如 admin/common)
- `sys_menu`:菜单权限树(menu_type: M目录/C页面/F按钮;perms 权限标识如 `system:user:list`)
- `sys_user_role` / `sys_role_menu`:关联表(联合主键)

**企业扩展表**:
- `sys_dept`:部门(树形,parent_id)
- `sys_dict_type` / `sys_dict_data`:字典(状态、性别等枚举统一管理)
- `sys_oper_log`:操作日志(AOP 异步落库)

所有表统一审计字段:create_by/create_time/update_by/update_time/del_flag,由 MyBatis-Plus MetaObjectHandler 自动填充。Flyway `V1__init.sql` 建全部表并写入种子数据(admin 账号、超管角色、基础菜单权限)。

## 五、认证与权限设计(Spring Security + JWT)

**登录流程**:`POST /auth/login` → AuthenticationManager + BCrypt 校验 → 签发双 token:
- accessToken(2h,JWT 载荷只放 userId + 会话 uuid,不放权限)
- refreshToken(7d,用于无感续期 `POST /auth/refresh`)

**会话管控(有状态 JWT)**:Redis 存 `auth:token:{uuid}` = 用户信息 + 权限集合,TTL 与 token 同步。JwtAuthenticationFilter 解析 token → 读 Redis 构建SecurityContext → Redis 不存在即 401(被踢/已登出)。由此实现纯 JWT 做不到的:**登出即时生效、管理员踢人、封号即时生效、同账号多端互踢/共存**。

**接口鉴权**:`@PreAuthorize("hasAuthority('system:user:list')")` 按钮级校验;超级管理员恒放行(自定义 SpEL 或权限全集)。自定义 EntryPoint/AccessDeniedHandler 统一返回 401/403 JSON。

## 六、Redis 应用设计

1. 会话管理(上述)
2. 字典/配置缓存:`@Cacheable` + RedisCacheManager,TTL 加随机值防雪崩,空值缓存防穿透
3. Redisson 分布式锁:防重复提交示例(提交前锁 userId+URI)
4. 图形验证码(阶段二可选)

## 七、MyBatis-Plus 企业配置

分页插件、防全表更新删除插件(BlockAttack)、乐观锁(@Version)、逻辑删除、自动填充、dev 环境打印 SQL。

## 八、统一规范

- `Result<T>{code,msg,data}` + 错误码枚举 + `BusinessException` + 全局异常处理器
- `PageResult<T>` 分页封装、`@Validated` 分组校验(Create/Edit)
- SpringDoc:Bearer 全局鉴权配置,登录后点 Authorize 即可调试全部接口

## 九、实施步骤

1. 父 POM + 4 模块骨架 + .gitignore + git init + README
2. docker-compose 起 MySQL/Redis(healthcheck、数据卷、init 脚本)
3. Flyway V1 建表 + 种子数据
4. java-common:Result/错误码/异常/工具类
5. framework:MyBatis-Plus、Redis/Redisson、Web 基础配置
6. Security + JWT 认证全链路(登录/刷新/登出/过滤器/异常处理)
7. 系统管理接口:用户/角色/菜单/部门/字典 CRUD(分页+校验)
8. RBAC 联动:给用户分配角色、给角色分配菜单、菜单树接口、接口鉴权生效
9. AOP 操作日志(@OperLog 注解式)
10. 缓存体系 + Redisson 防重复提交示例
11. SpringDoc 文档 + 全流程联调
12. 应用 Dockerfile + compose 整合,`docker compose up -d` 一键全起

**验证方式**:`mvn clean package` 通过 → compose 起依赖 → 应用启动 Flyway 自动建表 → Swagger 登录拿 token → Authorize 后访问各接口 → 用无权限账号验证 RBAC 拦截(403)→ 登出后旧 token 访问返回 401。

## 十、阶段三微服务蓝图(预留演进)

拆分为 `java-gateway`(统一鉴权全局过滤器+透传用户头)、`java-auth`、`java-system` 三个服务 + `java-api`(Feign 契约);技术组件:Nacos(注册+配置中心)、OpenFeign + LoadBalancer(服务调用)、Sentinel(熔断限流)、Seata AT(分布式事务)、RabbitMQ(操作日志异步解耦)、Micrometer Tracing + Zipkin(链路追踪);全容器化部署。

---

**本次实施范围 = 阶段一全部(步骤 1~12)**,模块结构为二三阶段预留了平移路径。需要的执行权限:运行 Maven 构建、Docker/Compose 命令、curl 接口验证、git 初始化。