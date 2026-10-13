# Java-Pro 企业后台管理系统

一个以**掌握 Java 主流 Web 技术**为目标的企业级学习项目:从模块化单体起步,已完成向微服务的演进,**单体与微服务双架构并存可切换**。

## 三阶段演进(全部完成)

| 阶段 | 形态 | 核心内容 |
|---|---|---|
| 一 | 模块化单体 | Spring Boot 3 多模块、Security+JWT、RBAC、MyBatis-Plus、Redis、Docker |
| 二 | 单体增强 | 验证码、MinIO 文件、Prometheus+Grafana、traceId 链路日志、测试体系 |
| 三 | **微服务化** | Nacos 注册发现、Gateway 统一鉴权、OpenFeign、Sentinel 限流、Zipkin 链路追踪 |

## 微服务架构(阶段三)

```
                        ┌─────────────┐
   外部请求 ──► 8080 ──► │  java-gateway │  统一入口:JWT 粗鉴权 + 用户信息透传 + 路由(lb://)
                        └──────┬──────┘
                     ┌─────────┴──────────┐
                     ▼                    ▼
              ┌────────────┐       ┌────────────┐
              │  java-auth │◄─Feign│ java-system │──► MySQL / MinIO
              │  9201 认证  │──────►│ 9202 业务   │
              └─────┬──────┘ 内部令牌└─────┬──────┘
                    └────────► Redis(共享会话/验证码)◄─────┘

  基础设施:Nacos 注册中心(8858) · Sentinel 控制台(8828) · Zipkin(9412)
          Prometheus(9090) · Grafana(3000)
```

**关键设计**:
- **网关粗鉴权 + 服务细鉴权**:网关校验 JWT 与 Redis 会话并透传 X-User-Id 等头;按钮级权限仍由 system 服务的 @PreAuthorize 完成
- **认证服务无数据库**:用户/角色/权限经 Feign 调 system 的 /inner/** 接口获取,内部接口用共享密钥 X-Inner-Token 双重防护(网关不路由 + 服务校验)
- **一份认证业务两种装配**:module-auth 的 AuthService 在单体中用 DB 版 UserDetailsService,在微服务中用 Feign 版 —— 面向接口解耦的直接收益
- **调用方降级**:Feign fallbackFactory,系统服务不可用时返回友好错误而非雪崩
- **链路追踪**:Micrometer Tracing(Brave)+ Zipkin,网关→认证→系统的跨服务 trace 可在 Zipkin 查看;日志含 traceId,响应头 X-Trace-Id 返回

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
| 注册中心 | Nacos(服务发现) | 2.x / SCA 2023.0.3.2 |
| 网关 | Spring Cloud Gateway(WebFlux) | 2023.0.3 |
| 服务调用 | OpenFeign + LoadBalancer | 2023.0.3 |
| 限流熔断 | Sentinel(控制台 + @SentinelResource) | 1.8 |
| 链路追踪 | Micrometer Tracing(Brave)+ Zipkin | Boot 管理 |
| 部署 | Docker + Docker Compose(9 容器) | 多阶段构建 |

## 项目结构

```
java-pro/
├── docker/                    # Docker 编排:MySQL/Redis/MinIO/Nacos/Sentinel/Zipkin/三服务/Prometheus/Grafana
│   ├── docker-compose.yml     # 微服务全栈一键启动
│   ├── Dockerfile             # 通用多阶段构建(--build-arg MODULE=<模块>)
│   ├── prometheus/            # 抓取三服务指标配置
│   └── grafana/               # 数据源 + JVM 仪表盘预置
├── java-common/               # 零框架依赖:Result/错误码/异常/注解/常量
├── java-framework/            # 技术组件:Security+JWT/验证码/Redis/MyBatis-Plus/Web/AOP/MinIO/traceId
├── java-api/                  # 服务间契约:Feign 客户端 + DTO + 降级工厂
├── java-module-auth/          # 认证业务内核(单体与微服务共用)
├── java-module-system/        # 系统管理业务内核(单体与微服务共用)
├── java-server/               # 单体启动模块(8080,含集成测试)
├── java-gateway/              # 网关服务(8080):路由+统一鉴权+透传
├── java-auth/                 # 认证服务(9201):Feign 装配用户信息,无数据库
└── java-system/               # 系统服务(9202):业务+内部接口+Sentinel+Flyway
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

### 方式二:Docker 微服务全栈一键部署

```bash
cd docker
docker compose up -d --build   # MySQL/Redis/MinIO/Nacos/Sentinel/Zipkin + gateway/auth/system + Prometheus/Grafana
```

启动完成后:

| 服务 | 地址 | 说明 |
|---|---|---|
| 网关(统一入口/Swagger) | http://localhost:8080/swagger-ui.html | 经网关访问全部接口 |
| 认证服务直连 | http://localhost:9201/swagger-ui.html | 排查认证问题时使用 |
| 系统服务直连 | http://localhost:9202/swagger-ui.html | 排查业务问题时使用 |
| Nacos 控制台 | http://localhost:8858/nacos | 查看三个服务的注册状态 |
| Sentinel 控制台 | http://localhost:8828 | sentinel/sentinel,动态调整流控规则 |
| Zipkin | http://localhost:9412 | 查看跨服务调用链路 |
| MinIO 控制台 | http://localhost:9001 | javapro / javapro123456 |
| Prometheus | http://localhost:9090 | 抓取三服务指标 |
| Grafana | http://localhost:3000 | 预置 JVM 仪表盘(实例维度区分三服务) |

### 方式三:运行单体(与微服务架构对照学习)

```bash
mvn clean package -DskipTests
java -jar java-server/target/java-server-1.0.0.jar --server.port=18080 --CAPTCHA_ENABLED=false
```

单体与微服务共用同一套业务内核(module-auth / module-system),对照两种架构的
装配差异(UserDetailsService 的 DB 实现与 Feign 实现)是最有价值的阅读路径之一。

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

**阶段一(单体核心)**
- [x] 登录(BCrypt)、双 token 续期、登出/踢人即时失效、demo 只读账号 403 拦截
- [x] 用户/角色/菜单/部门/字典 CRUD + RBAC 联动分配
- [x] Redisson 防重复提交、字典缓存、操作日志异步落库(脱敏)

**阶段二(单体增强)**
- [x] 图形验证码(一次性、可开关)、MinIO 上传/预签名下载、traceId 日志与文件滚动
- [x] Prometheus 抓取 + Grafana 仪表盘、单测 + Testcontainers 集成测试

**阶段三(微服务)**
- [x] Nacos 服务发现:gateway/auth/system 三服务注册
- [x] 网关统一入口:路由(lb://)+ JWT/Redis 会话校验 + 用户信息头透传;无 token 401
- [x] Feign 服务调用:登录时 auth→system 拉取用户权限;降级工厂就绪
- [x] 内部接口双重防护:网关不路由 /inner/** + X-Inner-Token 校验(直访 403)
- [x] Sentinel 限流:demo-qps 资源 QPS=1,连击第二次返回 429
- [x] Zipkin 跨服务链路:gateway→auth/system 的 trace 可查,日志含分布式 traceId
- [x] 微服务三实例全部纳入 Prometheus 抓取(up)
- [x] 拆分后单体回归:java-server 独立运行正常(同一套业务内核)

## 后续可扩展(已预留路径)

- **Seata 分布式事务**:跨服务写操作(如 auth 注册用户 + system 初始化角色)时引入,需部署 seata-server 与 undo_log 表
- **消息队列解耦**:操作日志改走 MQ 异步消费、缓存变更广播
- **Nacos 配置中心**:把 jwt secret / inner token 等共享配置迁移到 Nacos 统一下发(当前为 optional import 预留)
- **网关聚合文档**:SpringDoc Gateway 聚合三服务 Swagger

## 环境变量(生产部署)

| 变量 | 默认值 | 说明 |
|---|---|---|
| MYSQL_HOST / MYSQL_PORT / MYSQL_DB | localhost / 3306 / java_pro | 数据库连接(system 服务) |
| MYSQL_USER / MYSQL_PASSWORD | root / root123 | 数据库账号 |
| REDIS_HOST / REDIS_PORT / REDIS_PASSWORD | localhost / 6379 / redis123 | Redis 连接(网关/认证/系统共用) |
| NACOS_ADDR | localhost:8848 | 注册中心地址 |
| SENTINEL_DASHBOARD | localhost:8828 | Sentinel 控制台地址 |
| ZIPKIN_ENDPOINT | http://localhost:9411/api/v2/spans | 链路上报地址 |
| INNER_TOKEN | inner-dev-secret-2026 | 服务间内部接口共享密钥(auth 与 system 必须一致) |
| CAPTCHA_ENABLED | true | 登录图形验证码开关 |
| MINIO_ENABLED | true | 文件服务开关 |
| MINIO_ENDPOINT / MINIO_PRESIGN_ENDPOINT | http://localhost:9000 / 同左 | MinIO 内部地址 / 预签名签名地址 |
| MINIO_ACCESS_KEY / MINIO_SECRET_KEY / MINIO_BUCKET | javapro / javapro123456 / javapro | MinIO 凭证与桶 |
| JWT_SECRET | 内置开发密钥 | 生产必须覆盖,≥32 字符(网关与两服务必须一致) |
| SPRING_PROFILES_ACTIVE | dev | prod 关闭 SQL 日志 |
