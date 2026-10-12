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
| 对象存储 | MinIO(Java SDK) | 8.5 |
| 监控 | Actuator + Micrometer + Prometheus + Grafana | Boot 管理 |
| 测试 | JUnit5 + Mockito + Testcontainers | Boot 管理 |
| 部署 | Docker + Docker Compose | 多阶段构建 |

## 项目结构

```
java-pro/
├── docker/                    # Docker 编排:MySQL/Redis/MinIO/Prometheus/Grafana/应用
│   ├── docker-compose.yml     # 一键启动全栈(app 可选)
│   ├── Dockerfile             # 应用多阶段构建镜像
│   ├── prometheus/prometheus.yml       # 抓取应用指标配置
│   └── grafana/               # 数据源 + JVM 仪表盘预置(开箱即用)
├── java-common/               # 零框架依赖:Result/错误码/异常/注解/常量
├── java-framework/            # 技术组件:Security+JWT/验证码/Redis/MyBatis-Plus/Web/AOP/MinIO/traceId
├── java-module-system/        # 系统管理业务:认证/用户/角色/菜单/部门/字典/日志/文件
└── java-server/               # 启动模块:主类 + 配置 + Flyway 迁移脚本 + 集成测试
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
docker compose up -d --build   # MySQL + Redis + MinIO + Prometheus + Grafana + 应用
```

启动完成后:

| 服务 | 地址 | 说明 |
|---|---|---|
| 应用/Swagger | http://localhost:8080/swagger-ui.html | admin/admin123 |
| MinIO 控制台 | http://localhost:9001 | javapro / javapro123456 |
| Prometheus | http://localhost:9090 | 已配置抓取应用指标 |
| Grafana | http://localhost:3000 | 已预置数据源与 JVM 仪表盘(Java-Admin 目录) |

> 国内网络镜像拉取失败时,可从备用源拉取后重打标签,例如:
> `docker pull docker.1ms.run/grafana/grafana && docker tag docker.1ms.run/grafana/grafana grafana/grafana`

### 运行测试

```bash
mvn test          # 单元测试(JWT/验证码/用户服务 Mockito)
# Testcontainers 集成测试在检测不到可用 Docker 时自动跳过(disabledWithoutDocker)
# 注意:本机若配置了 http_proxy,可能导致 Testcontainers 探测 Docker 失败,可临时 unset 代理变量后重试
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

### 5. 阶段二新增能力

| 能力 | 实现 |
|---|---|
| 图形验证码 | 纯 AWT 生成(无三方依赖),Redis 存储 2 分钟一次性,`security.captcha.enabled` 可关 |
| 链路日志 | `TraceIdFilter` 生成/透传 traceId 到 MDC 与响应头,异步线程经 `MdcTaskDecorator` 传递,日志文件按 10MB×7 滚动 |
| 文件管理 | MinIO 对象存储:上传(白名单+大小校验)→ 元数据落库 → 预签名 URL 限时下载 |
| 监控 | Micrometer 暴露 `/actuator/prometheus`,自定义登录计数器 `auth_login_total`,Grafana 预置 JVM 仪表盘 |
| 测试 | JUnit5 单测(JWT/验证码/Mockito)+ Testcontainers 集成测试(真实 MySQL/Redis 跑通登录全链路) |

> MinIO 预签名 URL 说明:S3 V4 签名与 Host 绑定,容器内数据操作与浏览器下载地址不同,
> 因此区分 `minio.endpoint`(内部)与 `minio.presign-endpoint`(外部)两个地址。

## 验证过的功能清单

- [x] 登录(BCrypt 密码校验)、错误密码统一提示防账号枚举
- [x] 图形验证码:错误/缺失/过期均拒绝,一次性消费,`CAPTCHA_ENABLED=false` 可关
- [x] 双 token 签发与 `/auth/refresh` 续期
- [x] 登出后旧 token 立即 401;强制下线后对方 token 立即 401
- [x] demo 只读账号写接口被 403 拦截(HTTP 403 + code 403)
- [x] 用户/角色/菜单/部门/字典/操作日志/文件全套 CRUD + 分页 + 参数校验
- [x] RBAC 联动:给用户分配角色、给角色分配菜单,变更后踢下线重登录生效
- [x] Redisson 防重复提交(interval 秒内同请求拒绝)
- [x] 字典缓存写入 Redis,写操作后自动失效
- [x] 操作日志异步落库(含脱敏),异步线程日志携带同一 traceId
- [x] MinIO:上传 → 元数据 → 预签名 URL 下载内容一致
- [x] Prometheus 抓取 `/actuator/prometheus` 正常(up=1),`auth_login_total` 指标可查
- [x] Docker Compose 全栈一键部署(6 个服务)

## 演进路线

- **阶段三(微服务化)**:Spring Cloud Alibaba 拆分为 `java-gateway / java-auth / java-system` 三服务 + `java-api`(Feign 契约);Nacos 注册与配置中心、Gateway 统一鉴权、OpenFeign 服务调用、Sentinel 熔断限流、Seata 分布式事务、RabbitMQ 异步解耦、链路追踪(Zipkin/SkyWalking)

## 环境变量(生产部署)

| 变量 | 默认值 | 说明 |
|---|---|---|
| MYSQL_HOST / MYSQL_PORT / MYSQL_DB | localhost / 3306 / java_pro | 数据库连接 |
| MYSQL_USER / MYSQL_PASSWORD | root / root123 | 数据库账号 |
| REDIS_HOST / REDIS_PORT / REDIS_PASSWORD | localhost / 6379 / redis123 | Redis 连接 |
| CAPTCHA_ENABLED | true | 登录图形验证码开关 |
| MINIO_ENABLED | true | 文件服务开关 |
| MINIO_ENDPOINT / MINIO_PRESIGN_ENDPOINT | http://localhost:9000 / 同左 | MinIO 内部地址 / 预签名签名地址 |
| MINIO_ACCESS_KEY / MINIO_SECRET_KEY / MINIO_BUCKET | javapro / javapro123456 / javapro | MinIO 凭证与桶 |
| JWT_SECRET | 内置开发密钥 | 生产必须覆盖,≥32 字符 |
| SPRING_PROFILES_ACTIVE | dev | prod 关闭 SQL 日志 |
