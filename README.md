# Java-Pro 企业后台管理系统

一个以**掌握 Java 主流 Web 技术**为目标的企业级学习项目:从模块化单体起步,预留向微服务演进的完整路径。

## 技术栈

| 领域 | 技术 | 版本 |
|---|---|---|
| 基础 | JDK | 17 |
| 框架 | Spring Boot | 3.3.x |
| 安全 | Spring Security + JWT(jjwt) | 6.x / 0.12 |
| ORM | MyBatis-Plus | 3.5.x |
| 数据库 | MySQL(逻辑删除/乐观锁/分页插件) | 8.0 |
| 数据库版本 | Flyway | Boot 管理 |
| 缓存 | Spring Data Redis + Redisson | 7.x / 3.34 |
| 接口文档 | SpringDoc OpenAPI(Swagger UI) | 2.6 |
| 参数校验 | Hibernate Validator(分组校验) | Boot 管理 |
| 部署 | Docker + Docker Compose | 多阶段构建 |

## 项目结构

```
java-pro/
├── docker/                    # Docker 编排:MySQL/Redis/应用镜像
│   ├── docker-compose.yml     # 一键启动全栈(app 可选)
│   ├── Dockerfile             # 应用多阶段构建镜像
│   └── mysql/init/            # 容器首次启动建库脚本
├── java-common/               # 零框架依赖:Result/错误码/异常/注解/常量
├── java-framework/            # 技术组件:Security+JWT/Redis/MyBatis-Plus/Web/AOP
├── java-module-system/        # 系统管理业务:认证/用户/角色/菜单/部门/字典/日志
└── java-server/               # 启动模块:主类 + 配置 + Flyway 迁移脚本
```

依赖方向单向不回环:`java-server → java-module-system → java-framework → java-common`。
后期拆微服务时 `java-module-system` 可直接升级为独立服务,common/framework 复用。

## 快速开始

### 方式一:本地开发(推荐日常使用)

```bash
# 1. 启动依赖(MySQL + Redis)
cd docker && docker compose up -d mysql redis && cd ..

# 2. 编译打包
mvn clean package -DskipTests

# 3. 运行(dev 配置默认连 localhost)
java -jar java-server/target/java-server-1.0.0.jar

# 4. 打开接口文档调试
open http://localhost:8080/swagger-ui.html
```

### 方式二:Docker 全栈一键部署

```bash
cd docker
docker compose up -d --build   # MySQL + Redis + 应用 全部容器化
```

## 种子账号

| 账号 | 密码 | 角色 | 说明 |
|---|---|---|---|
| admin | admin123 | 超级管理员 | 全部权限 |
| demo | 123456 | 只读用户 | 仅各模块查询权限,写操作会被 403 拦截 |

## 调试指引(Swagger)

1. 打开 `http://localhost:8080/swagger-ui.html`
2. 调用 `POST /auth/login`(用种子账号)拿到 `accessToken`
3. 点击右上角 **Authorize**,填入 accessToken(不带 Bearer 前缀)
4. 即可调试全部受保护接口

## 核心设计

### 1. 认证:双 token + Redis 会话管控(有状态 JWT)

纯 JWT 无法做到"登出/踢人即时失效",本项目的方案:

- JWT 载荷只放 `userId + 会话uuid + 类型`,不放权限明细
- 登录成功:身份+权限写入 Redis(`auth:token:{uuid}`),TTL = refreshToken 有效期(7 天)
- 每次请求:验签通过后必须命中 Redis 会话,否则 401
- accessToken(2h)过期后用 refreshToken(7d)调 `/auth/refresh` 无感续期
- **登出/踢人/封号/重置密码**:删除 Redis key 即时生效(通过 `auth:sessions:user:{userId}` 定位某用户全部会话)

### 2. RBAC:经典五表 + 按钮级权限

```
用户 ──< sys_user_role >── 角色 ──< sys_role_menu >── 菜单(M目录/C页面/F按钮)
```

- F 按钮节点的 `perms` 即接口权限标识(如 `system:user:add`)
- 接口用 `@PreAuthorize("hasAuthority('system:user:add')")` 声明权限
- 超管(admin 角色)在登录装载时直接持有全部权限标识,新增菜单无需重新授权
- 种子数据内置只读角色 demo 账号,可直接体验 403 拦截

### 3. Redis 使用场景

| 场景 | 实现 |
|---|---|
| 登录会话 | `StringRedisTemplate` + 手动 JSON 序列化 |
| 字典缓存 | `@Cacheable` 注解式(RedisCacheManager,TTL 30min,空值缓存防穿透) |
| 防重复提交 | `@RepeatSubmit` + Redisson 分布式锁(成功后锁住 interval 秒) |

### 4. 企业级规范

- 统一响应 `Result<T>` + 全局错误码 `ErrorCode` + `BusinessException`
- 全局异常处理:业务异常/参数校验/唯一键冲突/权限拒绝各自分类处理
- 审计字段自动填充(`MetaObjectHandler`:create_by/create_time/...)
- 操作日志:`@OperLog` 注解 + AOP,参数脱敏,异步线程池落库
- MyBatis-Plus 插件:分页 / 防全表更新删除 / 乐观锁 / 逻辑删除

## 验证过的功能清单

- [x] 登录(BCrypt 密码校验)、错误密码统一提示防账号枚举
- [x] 双 token 签发与 `/auth/refresh` 续期
- [x] 登出后旧 token 立即 401;强制下线后对方 token 立即 401
- [x] demo 只读账号写接口被 403 拦截(HTTP 403 + code 403)
- [x] 用户/角色/菜单/部门/字典/操作日志全套 CRUD + 分页 + 参数校验
- [x] RBAC 联动:给用户分配角色、给角色分配菜单,变更后踢下线重登录生效
- [x] Redisson 防重复提交(interval 秒内同请求拒绝)
- [x] 字典缓存写入 Redis,写操作后自动失效
- [x] 操作日志异步落库(含脱敏)
- [x] Docker Compose 全栈一键部署

## 演进路线

- **阶段二(单体增强)**:文件上传(MinIO)、登录图形验证码、定时任务、Actuator+Prometheus+Grafana 监控、Logback traceId 链路日志、单元测试(Testcontainers)
- **阶段三(微服务化)**:Spring Cloud Alibaba 拆分为 `java-gateway / java-auth / java-system` 三服务 + `java-api`(Feign 契约);Nacos 注册与配置中心、Gateway 统一鉴权、OpenFeign 服务调用、Sentinel 熔断限流、Seata 分布式事务、RabbitMQ 异步解耦、链路追踪(Zipkin/SkyWalking)

## 环境变量(生产部署)

| 变量 | 默认值 | 说明 |
|---|---|---|
| MYSQL_HOST / MYSQL_PORT / MYSQL_DB | localhost / 3306 / java_pro | 数据库连接 |
| MYSQL_USER / MYSQL_PASSWORD | root / root123 | 数据库账号 |
| REDIS_HOST / REDIS_PORT / REDIS_PASSWORD | localhost / 6379 / redis123 | Redis 连接 |
| JWT_SECRET | 内置开发密钥 | 生产必须覆盖,≥32 字符 |
| SPRING_PROFILES_ACTIVE | dev | prod 关闭 SQL 日志 |
