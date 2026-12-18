# Starter-50 参考库清单与详解

> 50 个优秀 Spring Boot Starter / 相关组件的调研整理，服务于 `cb-common-starter`（JDK 21 + Spring Boot 4.1.3）的设计与最佳实践提炼。
>
> - **生成日期**：2026-12-13
> - **数据来源**：本地 50 个克隆仓库的 README（`02-参考资料/03-starter-50/<dir>/`）+ GitHub API 元数据（`starter50-github-meta.psv`）+ 人工分类清单（`starter50-list.psv`）
> - **本地位置**：`02-参考资料/03-starter-50/`（约 910MB，净源码 831MB / 6.3 万文件，**仅本地留存，已在根 `.gitignore` 忽略，不提交 GitHub**）
> - **本文档状态**：精炼整理产物，当前仅保存在本地 `01-文档/`，**未提交**；如需入库可单独提交本 Markdown（不含任何第三方源码）。

---

## 1. 一页速览（TL;DR）

### 1.1 分类分布

```mermaid
pie showData title Starter-50 分类分布（共 50 个）
"数据访问（MyBatis/Druid/分页/SQL监控/迁移）" : 7
"安全与文档（鉴权/API文档/微信/短信）" : 6
"通用 Starter 模板（日志链路/响应/脱敏/方法追踪）" : 6
"消息队列（RocketMQ/Kafka/AMQP/MQTT/Pulsar）" : 5
"分布式（限流/事务/容错/全家桶）" : 5
"工具集成（Hutool/EasyExcel/HTTP客户端/MapStruct）" : 5
"缓存与锁（Redisson/Lock4j/JetCache/Caffeine）" : 4
"任务调度与批处理（XXL-Job/PowerJob/ShedLock/Batch）" : 4
"日志/链路/响应/异常/防护等专题（各 1 个）" : 8
```

### 1.2 五个关键结论

1. **与 `cb-common-starter` 最相关的是「日志链路 + Web 增强 + 通用模板」这一组（id 1–8、44–49，共 20 个）**，它们是"如何做一个 Starter"的直接范本；其余 30 个是"业务能力型 Starter"（数据/缓存/MQ/调度/分布式/工具），主要看**自动配置组织、版本兼容矩阵、BOM 管理**。
2. **高星标杆**：WxJava 33.2k、EasyExcel 33.5k（已维护模式）、XXL-Job 30.7k、Spring Cloud Alibaba 29.1k、Druid 28.1k、Sentinel 23.1k、Redisson 24.4k、Sa-Token 19.1k、Hutool/Caffeine 约 18k、MyBatis-Plus 17.5k、JustAuth 17.6k、Spring Boot Admin 12.9k、Flyway 10.3k、Resilience4j 10.8k。
3. **选型风险（高星≠适合长期依赖）**：
   - **EasyExcel（id 40）已归档/进入维护模式**（`archived=true`，2024-10 后无功能更新，官方建议迁移社区替代）；
   - **Spring Pulsar（id 50）2026-11 公告迁移至 Apache 基金会**（`apache/pulsar-spring`），Spring 项目不再维护；
   - **Spring Cloud OpenFeign（id 42）已 feature-complete**，官方建议迁移 Spring HTTP Service Clients（`RestClient` / HTTP Interface）；
   - **Wingtips（id 3）、p6spy（id 14）最近提交停留在 2022 年**，只建议学架构、不建议直接引入。
4. **Spring Boot 4.1 / JDK 21 兼容已成为主流库的明确适配项**：MyBatis 官方 starter（master 支持 SB4.1/JDK17+）、PageHelper 4.1.1（升级 SB4.1.0、修复 kebab-case 绑定）、springdoc 3.x（对应 SB4）、retrofit-spring-boot-starter 4.x（SB3/4，注意 SB4 默认 Jackson 3）、TLog 2.0（同一坐标支持 SB2/3/4）、Druid（提供 SB2/3/4 starter）。这对基于 SB 4.1.3 的 `cb-common` 是重要的生态信号。
5. **共性最佳实践**：自动配置与 starter 分离、`@ConditionalOn*` 条件装配、`@ConfigurationProperties` 严格绑定、`META-INF/spring/...AutoConfiguration.imports` 注册、按 SB 大版本拆分坐标、BOM 统一锁版本、traceId 对齐 W3C/OTel、跨线程池用 `TaskDecorator` 透传、细粒度 starter 拆分（详见第 4 节）。

---

## 2. 一张总清单（50 个）

> 字段口径：Stars / License / 分支 / 最近推送来自 GitHub API（抓取于 2026-12-13）；`—` 表示该条元数据因未认证 API 限流（60 次/小时，共享出口 IP）未取到，**不代表不存在**。状态 emoji：🟢 2026 年仍活跃 ｜ 🟡 2024–2025 低活跃 ｜ 🔴 停更/归档/迁移/冻结。

| # | 分类 | 参考库（本地目录） | GitHub 坐标 | Stars | License | 默认分支 | 最近推送 | 状态 |
|---:|---|---|---|---:|---|---|---|---|
| 1 | 日志可观测 | zalando-logbook | `zalando/logbook` | 2071 | MIT | main | 2026-12-11 | 🟢 |
| 2 | 链路追踪 | dromara-TLog | `dromara/TLog` | 611 | MIT | master | 2026-10-29 | 🟢 |
| 3 | 链路上下文 | Nike-wingtips | `Nike-Inc/wingtips` | 332 | Apache-2.0 | main | 2022-11-29 | 🔴 停更 |
| 4 | 统一响应 | graceful-response | `feiniaojin/graceful-response` | 1262 | MIT | main | 2025-03-28 | 🟡 |
| 5 | 可观测实战 | blueswen-observability | `blueswen/spring-boot-observability` | 369 | NONE | main | 2026-01-26 | 🟢 |
| 6 | 监控运维 | spring-boot-admin | `codecentric/spring-boot-admin` | 12854 | Apache-2.0 | main | 2026-12-13 | 🟢 |
| 7 | 异常告警 | exception-notify | `GuangYiDing/exception-notify` | 56 | NONE | main | 2025-12-26 | 🟡 |
| 8 | 接口防护 | guardian | `BigGG-Guardian/guardian` | 179 | Apache-2.0 | master | 2026-04-16 | 🟢 |
| 9 | 数据访问 | mybatis-spring-boot-starter | `mybatis/spring-boot-starter` | 4246 | Apache-2.0 | master | 2026-12-12 | 🟢 |
| 10 | 数据访问 | mybatis-plus | `baomidou/mybatis-plus` | 17488 | Apache-2.0 | 3.0 | 2026-12-11 | 🟢 |
| 11 | 数据访问 | druid | `alibaba/druid` | 28126 | Apache-2.0 | master | 2026-08-01 | 🟢 |
| 12 | 数据访问 | dynamic-datasource | `baomidou/dynamic-datasource` | 5190 | Apache-2.0 | main | 2026-11-11 | 🟢 |
| 13 | 数据访问 | pagehelper-spring-boot | `pagehelper-org/pagehelper-spring-boot` | —（限流待补） | — | — | — | 🟢（README 显示 4.1.1/2026-07） |
| 14 | 数据访问 | p6spy | `p6spy/p6spy` | 2234 | Apache-2.0 | master | 2022-02-21 | 🔴 停更 |
| 15 | 数据访问 | flyway | `flyway/flyway` | 10250 | Apache-2.0 | main | 2026-12-10 | 🟢 |
| 16 | 缓存锁 | redisson | `redisson/redisson` | 24444 | Apache-2.0 | master | 2026-12-11 | 🟢 |
| 17 | 缓存锁 | lock4j | `baomidou/lock4j` | 406 | Apache-2.0 | master | 2025-09-10 | 🟡 |
| 18 | 缓存锁 | jetcache | `alibaba/jetcache` | 5610 | Apache-2.0 | master | 2026-10-24 | 🟢 |
| 19 | 缓存锁 | caffeine | `ben-manes/caffeine` | 17965 | Apache-2.0 | master | 2026-12-12 | 🟢 |
| 20 | 安全文档 | sa-token | `dromara/Sa-Token` | 19135 | Apache-2.0 | dev | 2026-12-10 | 🟢 |
| 21 | 安全文档 | knife4j | `xiaoymin/knife4j` | 4592 | Apache-2.0 | dev | 2026-12-13 | 🟢 |
| 22 | 安全文档 | springdoc-openapi | `springdoc/springdoc-openapi` | 3757 | Apache-2.0 | main | 2026-12-12 | 🟢 |
| 23 | 安全文档 | JustAuth | `justauth/JustAuth` | 17550 | MIT | master | 2026-04-16 | 🟢 |
| 24 | 安全文档 | WxJava | `binarywang/WxJava` | 33239 | Apache-2.0 | develop | 2026-12-11 | 🟢 |
| 25 | 安全文档 | sms4j | `dromara/sms4j` | 1309 | Apache-2.0 | master | 2026-11-28 | 🟢 |
| 26 | 消息队列 | rocketmq-spring | `apache/rocketmq-spring` | 2276 | Apache-2.0 | master | 2026-07-24 | 🟢 |
| 27 | 消息队列 | spring-kafka | `spring-projects/spring-kafka` | 2527 | Apache-2.0 | main | 2026-12-11 | 🟢 |
| 28 | 消息队列 | spring-amqp | `spring-projects/spring-amqp` | 863 | Apache-2.0 | main | 2026-12-12 | 🟢 |
| 29 | 消息队列 | mica-mqtt | `dromara/mica-mqtt` | 498 | Apache-2.0 | master | 2026-12-09 | 🟢 |
| 30 | 任务调度 | xxl-job | `xuxueli/xxl-job` | 30710 | **GPL-3.0** | master | 2026-10-09 | 🟢（许可证注意） |
| 31 | 任务调度 | PowerJob | `PowerJob/PowerJob` | 7820 | Apache-2.0 | master | 2026-12-02 | 🟢 |
| 32 | 任务调度 | ShedLock | `lukas-krecan/ShedLock` | 4239 | Apache-2.0 | master | 2026-12-12 | 🟢 |
| 33 | 任务调度 | spring-batch | `spring-projects/spring-batch` | 2979 | Apache-2.0 | main | 2026-12-11 | 🟢 |
| 34 | 分布式 | Sentinel | `alibaba/Sentinel` | 23145 | Apache-2.0 | 1.8 | 2026-05-27 | 🟢 |
| 35 | 分布式 | seata | `apache/incubator-seata` | —（限流待补） | — | — | — | 🟢（Apache 孵化） |
| 36 | 分布式 | resilience4j | `resilience4j/resilience4j` | 10822 | Apache-2.0 | master | 2026-12-04 | 🟢 |
| 37 | 分布式 | bucket4j | `bucket4j/bucket4j` | 2828 | Apache-2.0 | master | 2026-11-29 | 🟢 |
| 38 | 分布式 | spring-cloud-alibaba | `alibaba/spring-cloud-alibaba` | 29149 | Apache-2.0 | 2025.1.x | 2026-12-02 | 🟢 |
| 39 | 工具集成 | hutool | `chinabugotech/hutool` | —（限流待补） | — | — | — | 🟢（已迁组织） |
| 40 | 工具集成 | easyexcel | `alibaba/easyexcel` | 33496 | Apache-2.0 | master | 2024-10-29 | 🔴 维护模式/归档 |
| 41 | 工具集成 | retrofit-spring-boot-starter | `lianjiatech/retrofit-spring-boot-starter` | 1913 | Apache-2.0 | master | 2026-09-14 | 🟢 |
| 42 | 工具集成 | spring-cloud-openfeign | `spring-cloud/spring-cloud-openfeign` | —（限流待补） | — | — | — | 🧊 feature-complete |
| 43 | 工具集成 | mapstruct | `mapstruct/mapstruct` | 7697 | NOASSERTION（实际 Apache-2.0） | main | 2026-11-02 | 🟢 |
| 44 | 通用模板 | luminion-starter（Velo） | `luminion/spring-boot-starter` | 11 | Apache-2.0 | master | 2026-11-11 | 🟢 |
| 45 | 通用模板 | ChildrenGreens-web-starter | `ChildrenGreens/web-spring-boot-starter` | 12 | Apache-2.0 | main | 2026-01-22 | 🟢 |
| 46 | 通用模板 | lzhpo-logging-tracer | `lzhpo/logging-tracer` | 38 | Apache-2.0 | master | 2024-11-29 | 🟡 |
| 47 | 通用模板 | Redick01-log-helper | `Redick01/log-helper` | 42 | Apache-2.0 | master | 2026-09-10 | 🟢 |
| 48 | 通用模板 | methodTraceLog | `wb04307201/methodTraceLog` | 49 | Apache-2.0 | master | 2026-08-30 | 🟢 |
| 49 | 通用模板 | easy-desensitize | `zhengyuelaii/easy-desensitize-spring-boot-starter` | 1 | Apache-2.0 | main | 2026-02-26 | 🟢（小众，仅参考结构） |
| 50 | 消息队列 | spring-pulsar | `spring-projects/spring-pulsar` | —（未抓取） | — | — | — | 🔀 已迁 Apache |

> **元数据缺失说明**：id 13/35/39/42 抓取时使用了**迁移前的旧仓库路径**（`pagehelper/pagehelper-spring-boot`、`seata/seata`、`dromara/hutool`、`spring-projects/spring-cloud-openfeign`），GitHub 返回 301/404 记为 NA；上表已改用 `starter50-list.psv` 中修正后的正确坐标。id 50 在抓取中断时未覆盖。带 GitHub Token 后可重跑 `fetch-github-meta.ps1` 补全（未认证限额 60 次/小时）。

---

## 3. 逐库详解（按 id 顺序）

> 每个库统一给出：**定位**、**Starter / 自动配置要点**、**对 `cb-common-starter` 的借鉴**。坐标、版本、配置项均来自本地 README；个别具体自动配置类名以各仓库源码为准。

### 3.1 [1] zalando-logbook · 日志可观测

- **定位**：企业级 HTTP 请求/响应完整日志库，同时覆盖服务端（Servlet）与客户端（HttpClient 4/5、OkHttp、JAX-RS、Netty、Ktor、JDK HttpServer）。
- **Starter 要点**：`logbook-spring-boot-starter`；核心抽象为可插拔的 `Strategy`（写入策略）、`AttributeExtractor`（属性提取）、请求/响应 `Phases`；支持 JSON 格式化、Body 过滤器脱敏、请求/响应体大小截断、与 SLF4J/Logback 集成。
- **借鉴 cb-common**：HTTP 切面可参考其「请求/响应分阶段记录 + 可插拔 Filter/Strategy + 敏感字段脱敏 + 体大小限制」的分层设计，把"完整 HTTP 流量日志"做成独立可配置模块，而非硬编码在一个切面里。

### 3.2 [2] dromara-TLog · 链路追踪

- **定位**：轻量分布式日志标签追踪，宣称 10 分钟接入，自动给日志打标签完成微服务链路串联。
- **Starter 要点**：支持 log4j/log4j2/logback 三套日志框架，支持 Dubbo/Dubbox/Spring Cloud；**2.0 同一 starter 坐标兼容 Spring Boot 2/3/4**（产物面向 Java 8，构建需 JDK 17+）；2.0 改为日志配置方式，移除 javaagent 与 `AspectLogEnhance.enhance()`；MDC + 自定义 pattern + 可插拔 traceId 生成器；自动适配 javax/jakarta Servlet，处理 Callable 与 ASYNC/ERROR 重分发；Spring 托管线程池上下文传播（组合现有 `TaskDecorator`，另提供 `TLogExecutors.wrap`）；自动埋点 RestTemplate 等客户端。
- **借鉴 cb-common**：① 跨线程池透传的 `TaskDecorator` 组合模式（正是 cb-common 待补项）；② 同一坐标多 SB 版本兼容的发布策略；③ MDC 标签 + traceId 生成器可插拔；④ Servlet 异步 dispatch 的 trace 不丢失处理。

### 3.3 [3] Nike-wingtips · 链路上下文

- **定位**：基于 Google Dapper 论文的分布式追踪**上下文核心库**（Java 7+），偏"上下文与传播"而非完整 APM。
- **Starter 要点**：模块拆分清晰——`wingtips-core`（核心上下文）、`wingtips-java8`（异步/MDC 线程切换 helper）、`wingtips-servlet-api`（Servlet Filter，支持 async）、`wingtips-zipkin2`（上报 Zipkin）、`wingtips-spring`（旧 Spring/HTTP 客户端）、`wingtips-spring-webflux`。
- **借鉴 cb-common**：**core（纯上下文）/ servlet 适配 / 上报 / spring 集成的模块边界**，与 cb-common 的 `cb-common-core` + `cb-common-starter` 分层高度一致，可作为包结构范本；但项目 2022 年起停更，只学架构、不引入依赖。

### 3.4 [4] graceful-response · 统一响应

- **定位**：Spring Boot 响应处理方案：统一返回值封装、全局异常处理、错误码填充、异常消息国际化。
- **Starter 要点**：统一返回值（含 `void`）；自定义响应体适配不同项目格式；参数校验异常错误码映射；断言增强（填充错误码与信息）；异常别名（注解/配置为外部异常指定错误码）；**例外请求放行**（按路径/返回值/注解/配置多方式，避免与第三方框架冲突）；适配 Swagger/springdoc/Actuator/FastJson；可指定异常 HTTP 状态码；错误码枚举。
- **借鉴 cb-common**：若后续做统一响应/全局异常模块，重点参考「例外放行机制（避免与 springdoc/actuator 等冲突）」「异常别名 + 错误码枚举」「校验异常错误码映射」「国际化」；该能力与日志切面解耦，适合作为独立 starter 模块。

### 3.5 [5] blueswen/spring-boot-observability · 可观测实战

- **定位**：Spring Boot 可观测性三支柱实战 Demo（Traces=Tempo+OpenTelemetry、Metrics=Prometheus+Actuator+Micrometer、Logs=Loki+Logback），Grafana 串联。
- **Starter 要点**：OpenTelemetry Java Agent 埋点；Micrometer 指标 + Exemplar；Logback pattern 注入 MDC traceId 实现日志↔链路关联；Grafana 看板支持 Metrics→Traces→Logs 跳转。
- **借鉴 cb-common**：traceId 设计应对齐 Micrometer Tracing / OpenTelemetry（W3C traceparent、统一 MDC key），为将来接 Tempo/Jaeger 留口；日志 pattern 输出 `traceId/spanId` 是三支柱关联的关键。

### 3.6 [6] codecentric/spring-boot-admin · 监控运维

- **定位**：基于 Spring Boot Actuator 的应用监控管理 Web UI，含 server 与 client 两类 starter。
- **Starter 要点**：健康/指标/日志/线程/环境/配置可视化；在线查看日志并动态调整日志级别；多应用聚合；可接入安全体系；坐标 `spring-boot-admin-starter-server` / `spring-boot-admin-starter-client`。
- **借鉴 cb-common**：学习其 **server/client 拆分**与 Actuator 端点暴露 + 安全控制；基础包不建议内嵌 Admin（独立部署更合理），但 cb-common 若提供运维端点可参考其鉴权与端点组织。

### 3.7 [7] exception-notify · 异常告警

- **定位**：捕获未处理异常并推送钉钉/飞书/企业微信，自动分析堆栈定位源码行、通过 Git Blame 找责任人、关联 TraceID。
- **Starter 要点**：`@AfterThrowing` AOP 捕获；堆栈解析定位文件/行号；GitHub/GitLab/Gitee API Blame；AI 分析链接；关联链路 TraceID；腾讯云 CLS；**异常去重**；零侵入 + 自定义模板/规则；坐标 `com.nolimit35.springkit:exception-notify`。
- **借鉴 cb-common**：可在"异常日志"之上扩展可选的"异常告警"模块（去重、堆栈定位、traceId 关联、多渠道 webhook）；但渠道与责任人属运维/业务配置，应默认关闭、按需启用。

### 3.8 [8] guardian · 接口防护

- **定位**：一个 Starter 集合覆盖 API 防护全场景：防重提交、限流、幂等、参数 Trim、慢接口检测、链路追踪、IP 黑白名单、防重放、接口开关、参数签名。
- **Starter 要点**：**按能力拆成 10 个独立 starter**——`guardian-repeat-submit-*`、`guardian-rate-limit-*`、`guardian-idempotent-*`、`guardian-auto-trim-*`、`guardian-slow-api-*`、`guardian-trace-*`、`guardian-ip-filter-*`、`guardian-anti-replay-*`、`guardian-api-switch-*`、`guardian-sign-*`；注解 + YAML 双配置；限流支持滑动窗口 + 令牌桶；幂等用 Token + 结果缓存；慢接口 TopN + Actuator 端点；trace 支持跨线程/MQ；IP 支持精确/通配/CIDR；防重放用 Timestamp + Nonce。
- **借鉴 cb-common**：这是「一个基础包演进为多个细粒度 starter」的最佳范本——每个能力独立 starter、独立自动配置、按需引入。cb-common 第一步保持简单（单 starter），但包结构应按 `log/trace/web/protect` 预留拆分口。

### 3.9 [9] mybatis-spring-boot-starter · 数据访问（官方）

- **定位**：MyBatis 官方 Spring Boot 集成。
- **Starter 要点**：严格版本矩阵——master = MyBatis 3.5 / mybatis-spring 4.1 / JDK17+ / **SB 4.1**；4.0.x 对应 SB4.0；3.0.x 对应 SB3.2–3.5；2.3.x 对应 SB2.7/JDK8。模块含 `mybatis-spring-boot-autoconfigure`、`mybatis-spring-boot-starter`、`mybatis-spring-boot-test-autoconfigure`（测试自动配置）。
- **借鉴 cb-common**：**autoconfigure + starter + test-autoconfigure 的模块拆分**与权威的 SB 版本兼容矩阵，是 cb-common 多模块发布与测试切片的参照。

### 3.10 [10] mybatis-plus · 数据访问增强

- **定位**：MyBatis 增强工具集，简化开发。
- **Starter 要点**：启动自动配置、开箱 CRUD、条件构造器、Lambda API、代码生成、自动分页、SQL 注入防御、ActiveRecord、可插拔；按 SB 大版本提供 `mybatis-plus-spring-boot3-starter` 等坐标。
- **借鉴 cb-common**：按 SB 大版本分坐标的策略；自动配置 + 配置属性 + 拦截器注册是典型范式；若 cb-common 未来集成 MP，可在 BOM 锁定其与 SB4 兼容的版本。

### 3.11 [11] druid · 连接池 + SQL 监控

- **定位**：阿里高性能数据库连接池 + SQL 解析器 + 防火墙 + 监控统计一体化。
- **Starter 要点**：提供 SB2/3/4 对应 starter；`DruidDataSource`（预热/PSCache/KeepAlive）、`WallFilter`（SQL 防火墙）、`StatFilter`（SQL 统计 + Web 监控页）、可插拔 Filter-Chain、`HighAvailableDataSource` 多数据源。
- **借鉴 cb-common**：Filter-Chain 可插拔架构（日志/加密/统计）与监控端点思路可迁移到日志切面；Druid starter 与 SB4 的适配版本需在 BOM 显式锁定。

### 3.12 [12] dynamic-datasource · 多数据源路由

- **定位**：单注解实现多数据源路由（读写分离、一主多从、多库、动态路由）。
- **Starter 要点**：YAML 声明数据源，类/方法标注 `@DS("slave")`，调用时解析连接、返回时恢复、跨 Service 层正确嵌套；支持分布式/本地事务。
- **借鉴 cb-common**：AOP + 上下文栈（ThreadLocal）实现注解路由与调用后恢复的模式；若基础包涉及多数据源可参考。

### 3.13 [13] pagehelper-spring-boot · 分页插件

- **定位**：PageHelper 分页插件的 Spring Boot 集成（README 显示 4.1.1，2026-07-09）。
- **Starter 要点**：坐标 `com.github.pagehelper:pagehelper-spring-boot-starter`；4.1.1 升级 `spring-boot-dependencies` 到 4.1.0、**修复 kebab-case 配置项失效问题**、新增 `PageHelperStandardProperties` 正确绑定属性；4.0.0 起支持 JDK21+/SB4。
- **借鉴 cb-common**：**`@ConfigurationProperties` 的 relaxed binding / kebab-case 绑定坑**是配置类必须验证的点（cb-common 应补全 `cb.common.log.controller.*` 嵌套属性类，避免 IDE 无元数据）。

### 3.14 [14] p6spy · SQL 拦截日志

- **定位**：无侵入 JDBC SQL 拦截与日志框架（P6Log 记录所有 JDBC 事务）。
- **Starter 要点**：通过代理数据源/驱动透明拦截，无需改业务代码；项目 2022 年起停更。
- **借鉴 cb-common**：SQL 日志与 HTTP/Service 日志属不同层面；其"代理 DataSource 透明拦截"可用于慢 SQL，但建议用 datasource-proxy 或 MyBatis 拦截器替代。

### 3.15 [15] flyway · 数据库版本迁移

- **定位**：数据库 schema 版本化迁移，支持 50+ 数据库。
- **Starter 要点**：SB 自动配置；核心 `flyway-core` + 按数据库拆分的可选依赖（如 `flyway-mysql`）；迁移脚本版本化管理。
- **借鉴 cb-common**：「核心 + 按数据库可选驱动」的依赖拆分模式；与日志无直接关系，属数据层基础能力。

### 3.16 [16] redisson · Redis 客户端 + 分布式数据结构

- **定位**：Redis/Valkey 客户端与实时数据平台，提供分布式集合、对象、可靠队列、锁。
- **Starter 要点**：`redisson-spring-boot-starter` 与 Spring Data Redis 集成；支持 Redis 3+、Valkey 7.2.5+、Dragonfly；单机/哨兵/集群/代理/多集群模式；线程安全。
- **借鉴 cb-common**：若做分布式锁/缓存可基于 Redisson，BOM 需锁定与 SB4 兼容的 `redisson-spring-data` 版本。

### 3.17 [17] lock4j · 注解式分布式锁

- **定位**：简单、可扩展、支持多种后端的高性能分布式锁。
- **Starter 要点**：`@Lock4j` 注解；支持 Redisson / RedisTemplate / ZooKeeper，可混用、可扩展；按实现拆 starter：`lock4j-redisson-spring-boot-starter`、`lock4j-redis-template-spring-boot-starter`、`lock4j-zookeeper-spring-boot-starter`。
- **借鉴 cb-common**：**同一注解 + 多后端实现 + 按实现拆 starter + 启动时按 classpath 选择**的 SPI 设计，与 guardian 细粒度拆分同构。

### 3.18 [18] jetcache · 多级缓存抽象

- **定位**：统一缓存抽象，注解能力强于 Spring Cache（原生 TTL、二级缓存、分布式自动刷新）。
- **Starter 要点**：实现 Redis / Tair / Caffeine / LinkedHashMap；`@Cached`/`@CacheUpdate`/`@CacheInvalidate`；key 转换器支持 fastjson2/jackson/jackson3，值序列化支持 java/kryo/kryo5；2.8+ 需 JDK17、SB3+。
- **借鉴 cb-common**：本地 Caffeine + 远程 Redis 的多级缓存、序列化器可插拔、分布式刷新与锁，是缓存类可选能力的参考。

### 3.19 [19] caffeine · 高性能本地缓存

- **定位**：近最优的内存缓存库（Guava 风格 API）。
- **Starter 要点**：容量/时间驱逐、异步加载与刷新、弱/软引用、驱逐通知、访问统计；通过 `spring-boot-starter-cache` + Caffeine 集成 Spring Cache。
- **借鉴 cb-common**：本地缓存/字典缓存的标准实现；注意其测试资源含 50MB 的 `.xz` trace 文件，是 starter-50 体积偏大的原因之一，也印证"克隆源码不入库"的必要性。

### 3.20 [20] sa-token · 轻量权限认证

- **定位**：一站式 Java 权限认证框架（登录、权限、SSO、OAuth2、微服务鉴权）。
- **Starter 要点**：`sa-token-spring-boot3-starter`（及 SB4 适配）；`StpUtil.login(id)` 静态门面 API；为 SB2/3/4、Solon、JFinal 提供集成包。
- **借鉴 cb-common**：按 SB 大版本分坐标；静态门面 + 自动配置的组合；鉴权属业务安全，cb-common 不内置，可在 BOM 推荐兼容版本。

### 3.21 [21] knife4j · API 文档增强

- **定位**：Swagger/OpenAPI 增强 UI 与解决方案（前身 swagger-bootstrap-ui）。
- **Starter 要点**：`knife4j-openapi3-jakarta-spring-boot-starter`；前后端分离、微服务文档聚合；独立 `knife4j-insight` 中间件。
- **借鉴 cb-common**：与 springdoc 配合统一接口文档；BOM 需锁定与 SB4 兼容的 knife4j/springdoc 版本。

### 3.22 [22] springdoc-openapi · OpenAPI 3 自动文档

- **定位**：运行时扫描 Controller/配置/校验注解，生成 OpenAPI 3 JSON/YAML 与 Swagger UI/Scalar。
- **Starter 要点**：`springdoc-openapi-starter-webmvc-ui` 3.2.0 对应 SB4；版本矩阵 4.x→3.x、3.x→2.x、2.x/1.x→1.8.0（停止开源支持）；"一个依赖零配置"。
- **借鉴 cb-common**：**零配置 starter 的体验标杆**与严格 SB 版本对应；可在 BOM 管理版本，并提供可选的文档自动配置（统一分组、Bearer 鉴权、traceId 请求头）。

### 3.23 [23] JustAuth · 第三方 OAuth 登录

- **定位**：第三方授权登录工具类库（以纯库为主，非 starter 形态）。
- **Starter 要点**：集成数十家国内外平台；自定义 State 缓存（可对接分布式缓存）、自定义 OAuth 平台、自定义 Http 实现、自定义 Scope。
- **借鉴 cb-common**：纯工具库 + 可选 starter 的形态；State 缓存抽象可对接 Redis；与基础包关联较弱，属业务集成。

### 3.24 [24] WxJava · 微信生态 SDK

- **定位**：覆盖公众号/小程序/支付/企业微信/开放平台/视频号/小店的微信服务端 SDK。
- **Starter 要点**：官方 Spring Boot Starters（单账号与多账号 `-multi-spring-boot-starter`）+ Solon Plugin；`wx-java-bom` 统一版本；存储适配 Memory/Jedis/RedisTemplate/Redisson；HTTP 适配 HttpClient4/5、OkHttp、Jodd；JDK8+。
- **借鉴 cb-common**：**多账号 starter 与 BOM 统一版本管理**的组织方式；存储/HTTP 可插拔适配，是 cb-common BOM 管理第三方版本的范例。

### 3.25 [25] sms4j · 多厂商短信聚合

- **定位**：统一各家短信厂商标准，换厂商只改 YAML。
- **Starter 要点**：支持阿里/腾讯/华为/京东/容联/网易/天翼/七牛等；`sms4j-spring-boot-starter`；厂商插件化、配置驱动。
- **借鉴 cb-common**：「统一抽象 + 多厂商插件 + 配置切换」与 lock4j/guardian 多实现同构；若做通知/短信可参考其厂商 SPI 与配置模型。

### 3.26 [26] rocketmq-spring · RocketMQ 集成

- **定位**：RocketMQ 与 Spring Boot 快速集成。
- **Starter 要点**：同步/异步/单向/顺序/批量/事务/延时消息；并发/顺序消费；tag/sql92 过滤；消息轨迹、鉴权、request-reply；`rocketmq-spring-boot-starter`；JDK8+/SB2+。
- **借鉴 cb-common**：`@RocketMQMessageListener` 注解驱动消费 + 自动配置；消息轨迹与 traceId 透传是 cb-common 的 MQ 扩展点。

### 3.27 [27] spring-kafka · Kafka 官方集成

- **定位**：Spring for Apache Kafka（官方）。
- **Starter 要点**：`spring-kafka` + `spring-kafka-test`；`@KafkaListener`、KafkaTemplate、错误处理、事务、重试；**Micrometer Observation 自动埋点**（生产/消费 trace 与指标）。
- **借鉴 cb-common**：MQ 链路透传应对齐 Micrometer Observation / 消息头注入；测试支持模块值得参考。

### 3.28 [28] spring-amqp · RabbitMQ 集成

- **定位**：Spring AMQP（AMQP 0.9.1 / RabbitMQ）。
- **Starter 要点**：`RabbitTemplate`、`@RabbitListener`、重试、事务、消息转换器、Micrometer Observation。
- **借鉴 cb-common**：与 Kafka 同理，可提供统一的消息头 traceId 注入/提取（`MessagePostProcessor` / 拦截器）。

### 3.29 [29] mica-mqtt · MQTT 物联网组件

- **定位**：低延迟高性能 MQTT 客户端 + 服务端（物联网/IM/推送）。
- **Starter 要点**：核心仅约 500KB；支持 MQTT v3.1/3.1.1/5.0、WebSocket 子协议、HTTP API、共享订阅、遗嘱/保留消息、集群转发。
- **借鉴 cb-common**：轻量核心 + 可选 server 的模块划分；与基础包关联较弱（IoT 场景）。

### 3.30 [30] xxl-job · 分布式任务调度平台

- **定位**：开箱即用的分布式任务调度平台（调度中心 + 执行器）。
- **Starter 要点**：调度中心/执行器双 HA、自动注册、弹性扩缩容；Cron/固定间隔/延时/API/人工/父子触发；阻塞策略与过期补偿；执行器 `xxl-job-core` + `xxl-job-spring-boot-starter`。
- **借鉴 cb-common**：**许可证为 GPL-3.0，引入需评估传染性，建议仅参考不直接依赖**；执行器心跳注册、任务日志与 traceId 关联可借鉴。

### 3.31 [31] PowerJob · 分布式计算与调度

- **定位**：分布式任务调度与计算框架（含 MapReduce）。
- **Starter 要点**：友好 UI；Cron/固定速率/固定延迟/OpenAPI；单机/广播/Map/MapReduce 四种执行模式；DAG 工作流；Java/Shell/Python 处理器；容错重试；`powerjob-worker-spring-boot-starter`。
- **借鉴 cb-common**：worker starter 自动配置与多执行模式；Apache-2.0 许可更友好。

### 3.32 [32] ShedLock · 定时任务互斥锁

- **定位**：保证定时任务同一时刻最多执行一次的**锁**（明确不是调度器）。
- **Starter 要点**：`@SchedulerLock`；外部存储支持 JDBC/Mongo/Redis/Hazelcast/ZooKeeper/DynamoDB；基于时间的锁，假设节点时钟同步；冲突时其他节点直接跳过而非等待。
- **借鉴 cb-common**：「只做锁、不做调度」的单一职责与多 LockProvider 抽象；定时任务防重可参考（与 lock4j 思路一致）。

### 3.33 [33] spring-batch · 批处理框架

- **定位**：轻量全面的企业级批处理框架（2026-11 发布 6.1.0 GA）。
- **Starter 要点**：Job/Step/ItemReader/Processor/Writer、元数据仓库、分片、分区、重试；Spring Boot 自动配置。
- **借鉴 cb-common**：批处理场景的自动配置范式；与日志基础能力关联较弱。

### 3.34 [34] Sentinel · 流量控制与熔断降级

- **定位**：面向微服务的流量控制、熔断降级、系统自适应保护。
- **Starter 要点**：实时监控（单机/500 节点集群）；适配 Spring Cloud/gRPC/Dubbo/Quarkus；`sentinel-spring-webmvc-adapter`、`spring-cloud-starter-alibaba-sentinel`；规则动态推送。
- **借鉴 cb-common**：资源埋点 + 注解 + 控制台 + 动态规则；通常通过 Spring Cloud Alibaba 集成而非自研。

### 3.35 [35] seata · 分布式事务

- **定位**：高性能、易用的微服务分布式事务方案（AT/TCC/SAGA/XA）。
- **Starter 要点**：TC/TM/RM 三角色；`seata-spring-boot-starter`；Apache 孵化中（坐标已由 `seata/seata` 迁移到 `apache/incubator-seata`）。
- **借鉴 cb-common**：重型中间件，基础包不内置；其 starter 自动配置与 AT 模式数据源代理可作架构参考。

### 3.36 [36] resilience4j · 轻量容错库

- **定位**：为函数式编程设计的轻量容错库（CircuitBreaker/RateLimiter/Retry/Bulkhead/TimeLimiter）。
- **Starter 要点**：高阶函数装饰器可叠加；`resilience4j-spring-boot3`（适配 SB3/4）；注解 + 配置；与 Micrometer/Actuator 集成。
- **借鉴 cb-common**：装饰器模式组合容错能力；比已停更的 Hystrix 更现代，接口容错可参考。

### 3.37 [37] bucket4j · 令牌桶限流

- **定位**：基于令牌桶算法的 Java 限流库。
- **Starter 要点**：`bucket4j_jdk17-core`；API 极简（capacity + refill）；支持本地与分布式（Redis/Hazelcast/Ignite 等）。
- **借鉴 cb-common**：可作为限流底层（配合 Redis 做分布式），与 guardian 限流对照。

### 3.38 [38] spring-cloud-alibaba · 阿里微服务全家桶

- **定位**：一站式分布式应用开发方案（Nacos/Sentinel/Seata/RocketMQ 等）。
- **Starter 要点**：`spring-cloud-starter-alibaba-*` 按组件拆分；版本与 Spring Cloud / Spring Boot 严格对应（2025.1.x 对应 SB4 / Cloud 2025.1）。
- **借鉴 cb-common**：**BOM 统一管理 + 按组件拆分 starter + 严格版本对齐**的大型生态范例；cb-common BOM 可参考其「SB → Cloud → Alibaba」版本对齐策略。

### 3.39 [39] hutool · Java 工具集

- **定位**：功能丰富易用的 Java 工具库（字符串/集合/日期/文件/IO/加密/JDBC/JSON/HTTP 等），模块化。
- **Starter 要点**：`hutool-core`/`hutool-aop`/`hutool-cache` 等模块；`hutool-spring-boot-starter`；组织已由 `dromara` 迁移到 `chinabugotech`。
- **借鉴 cb-common**：工具库 + 可选 starter 的形态；BOM 可锁定版本，但基础包应避免过度依赖大而全工具库，保持核心轻量。

### 3.40 [40] easyexcel · 低内存 Excel（⚠️ 维护模式）

- **定位**：重写 POI 07 版解析的低内存 Excel 读写工具（3M Excel 内存从约 100M 降到几 M；16M 内存 23 秒读 75M/46 万行）。
- **Starter 要点**：`easyexcel` 4.0.3；**官方公告进入维护模式，不再新增功能，建议评估迁移到社区替代（如 fastexcel）**；GitHub `archived=true`。
- **借鉴 cb-common**：**选型风险警示——高星项目也可能停止演进**，BOM 不应把它作为长期强依赖；其 SAX 流式解析思想可参考。

### 3.41 [41] retrofit-spring-boot-starter · 声明式 HTTP 客户端

- **定位**：Retrofit 与 Spring Boot 深度整合，`@RetrofitClient` 把 HTTP API 声明为 Java 接口。
- **Starter 要点**：SB3/4 用 4.x（**SB4 默认 Jackson 3，而该组件默认 Converter 仍是 Jackson 2，建议显式配置 `retrofit.global-converter-factories=...Jackson3ConverterFactory`**）；SB1/2 用 2.x；支持拦截器、熔断、重试、日志、多 baseUrl。
- **借鉴 cb-common**：**SB4 + Jackson 3 兼容坑**是升级必须验证的生态点；其扫描 `@RetrofitClient` 注册 Bean 的自动配置可参考。

### 3.42 [42] spring-cloud-openfeign · 声明式 REST 客户端（🧊 冻结）

- **定位**：Feign 动态代理 JAX-RS/Spring MVC 注解接口的声明式 REST 客户端。
- **Starter 要点**：`spring-cloud-starter-openfeign`；**Spring Cloud 2022.0 起 feature-complete，仅修 bug，官方建议迁移 Spring HTTP Service Clients（`RestClient` / HTTP Interface）**。
- **借鉴 cb-common**：技术选型趋势——SB4 原生主推 `RestClient`/HTTP Interface，cb-common 的出站链路透传应优先基于 `RestClient`/`WebClient` 拦截器，Feign 透传作为兼容。

### 3.43 [43] mapstruct · 编译期 Bean 映射

- **定位**：注解处理器在编译期生成类型安全、高性能的 Bean 映射代码（无反射），支持 record 与复杂层级。
- **Starter 要点**：`mapstruct` + `mapstruct-processor`（与 Lombok 同用时需 `lombok-mapstruct-binding`）；与 Spring/注解处理器无缝集成。
- **借鉴 cb-common**：编译期生成 vs 运行时反射的取舍；若做 DTO/Entity 转换可推荐 MapStruct，并在 BOM 管理版本与注解处理器顺序。

### 3.44 [44] luminion/spring-boot-starter（Velo）· 通用 Starter 模板

- **定位**：低侵入 Spring Boot 自动配置扩展集合（统一 `velo.*` 配置模型），覆盖并发控制、缓存、Jackson、Redis、MyBatis-Plus、Excel、日志、XSS、Web MVC。
- **Starter 要点**：
  - **`velo.opinionated=true/false` 双模式**：默认开箱即用（偏全局增强），`false` 为无侵入模式（关闭易影响全局行为的默认项，但 `@Idempotent`/`@RateLimit`/`@Lock`/`@InvokeLog` 等显式注解仍可用）；
  - `@Idempotent`/`@RateLimit`/`@Lock` 三类并发控制；按 classpath 依赖与 Bean 条件自动选择 Redis/Redisson/Guava/Caffeine/JDK 实现；
  - 复用 Spring Cache 配置并补充分缓存 TTL、单冒号键格式、TTL 抖动；Jackson 日期/大整数/枚举增强；MyBatis-Plus 分页/乐观锁/防全表更新拦截器；RedisTemplate 序列化统一；Excel converter；注解日志 + Controller 请求日志 + XSS 清洗 + Web MVC 日期绑定；
  - **可选启动横幅**，展示各能力开关与实际后端状态。
- **借鉴 cb-common**：① **`opinionated` 开关模式**——基础包默认行为可一键关闭，避免"引入即改全局"的争议；② 启动横幅打印各能力开关/实际后端，便于排查自动配置是否生效；③ 按依赖/Bean 条件选择实现的范式；④ 统一前缀 + 复用官方配置。

### 3.45 [45] ChildrenGreens/web-spring-boot-starter · 最贴近 cb-common 的 Web 模板

- **定位**：面向 Spring Boot 3.5.x 的 opinionated Web 层 starter，分为 context 共享构件 + 自动配置 + 可消费 starter。
- **Starter 要点**：`web-spring-boot-context` 提供 `ApiResponse` 模型（**已内嵌 `traceId`**）、全局异常处理、trace 传播 helper、请求日志 Filter；`web-spring-boot-starter` 负责自动配置；一个依赖统一 API 行为。
- **借鉴 cb-common**：**与 cb-common 形态最接近的范本**——context（纯模型/工具）与 starter（自动配置）分离；`ApiResponse` 带 traceId、请求日志 Filter、全局异常、trace 传播 helper 正是 cb-common 要做的，可直接对照其模块划分与包结构。

### 3.46 [46] lzhpo/logging-tracer · 多客户端链路透传

- **定位**：分布式链路追踪插件，覆盖 Feign/HttpClient/OkHttp/RestTemplate/WebClient/Reactor-Netty/Gateway/Dubbo，支持自定义链路日志风格。
- **Starter 要点**：日志格式 `[当前服务, 上游服务, traceId, 层级span]`，层级用 `0`/`0.1`/`0.1.1` 表示调用深度；基于 B3 头（`X-B3-TraceId/SpanId/Parent-SpanName`）；`logging-tracer-spring-boot-starter`。
- **借鉴 cb-common**：调用层级路径在日志中的可视化很有特色（`0.1.1` 表示经过几层），可作为 traceId 日志格式增强；其多客户端埋点清单是 cb-common 后续透传的 checklist。

### 3.47 [47] Redick01/log-helper · 与 cb-common 重合度最高的实战范本

- **定位**：基于 Spring AOP + logstash-logback-encoder 的日志链路追踪工具，JSON 日志 + SkyWalking traceId + 多框架透传 + 异步 + 脱敏；README 称已在 200+ 服务 / 300+ 实例使用。
- **Starter 要点**：JSON 格式日志；统一切面打印入参/出参/耗时；MDC 打印 traceId 与业务描述；支持 bean/集合/`HttpServletRequest` 参数；JDK 与 Spring 线程池异步透传；Alibaba/Apache Dubbo、Spring Cloud OpenFeign、HttpClient/OkHttp/RestTemplate 透传；MQ 链路方案；敏感字段脱敏；可复用 SkyWalking traceId。
- **借鉴 cb-common**：**与 cb-common 需求重合度最高**（AOP 切面 + MDC + 异步/Feign/Dubbo/MQ 透传 + 脱敏 + JSON），其切面与线程池装饰器实现值得重点精读；"可复用 APM traceId"说明 traceId 生成器应可替换/可对接 SkyWalking/OTel。

### 3.48 [48] methodTraceLog · 方法调用树追踪 + 运维端点

- **定位**：非侵入 AOP 方法调用树追踪 + 告警 + 独立 MCP Server。
- **Starter 要点**：坐标 `io.github.wb04307201:methodTraceLog-spring-boot-starter`；AOP 全调用链 `traceid/spanid/pspanid`、采样、`@AspectLog` 覆盖显示名；Micrometer Timer 每方法指标 + 父子 `MethodTraceInfo` 树，Actuator 端点 `/actuator/methodtrace`；日志文件查看/过滤/下载 + WebSocket 实时 tail（防路径穿越）；CFR 反编译端点；OTel OTLP 导出；**W3C `traceparent` 自动注入/提取（HTTP 入站 + RestClient 出站）**；Cookie 登录 + `X-Api-Key`；MCP Server（15 个工具）。
- **借鉴 cb-common**：① 支持标准 W3C `traceparent`（而非仅自定义 `X-Trace-Id`），便于与 OTel/网关互通；② 采样率、span 父子树、Actuator 端点；③ 调试/运维端点必须加鉴权并防路径穿越的安全意识；④ 面向 AI 的 MCP Server 是可选新趋势。

### 3.49 [49] easy-desensitize · 注解驱动响应脱敏

- **定位**：基于注解的响应数据脱敏组件（底层 `easy-desensitize-core`），支持泛型/集合/嵌套对象。
- **Starter 要点**：`@MaskingField` 定义规则；内置多种脱敏处理器且可扩展；运行时动态配置；自动配置零配置；反射元数据缓存避免重复分析；类型安全泛型解析；坐标 `io.github.zhengyuelaii`。
- **借鉴 cb-common**：日志/响应脱敏可参考「注解 + 内置策略 + 可扩展 SPI + 元数据缓存」设计；但该库 stars 仅 1，**不建议直接依赖**，可借鉴其注解模型与处理器 SPI 自研轻量脱敏。

### 3.50 [50] spring-pulsar · Pulsar 集成（🔀 已迁 Apache）

- **定位**：Spring for Apache Pulsar，提供 Spring 友好 API（设计借鉴 Spring Kafka）。
- **Starter 要点**：**2026-11-10 公告项目迁移至 Apache 基金会 `apache/pulsar-spring`，Spring 项目不再维护**；提供 Pulsar 模板、`@PulsarListener`、Observation 等。
- **借鉴 cb-common**：选型注意项目迁移/停更风险；消息链路透传同样参考 Micrometer Observation。

---

## 4. 横向最佳实践提炼（对 cb-common-starter 的直接启示）

### 4.1 Starter 自动配置装配流程

```mermaid
flowchart TD
    A["引入 cb-common-starter 依赖"] --> B["Spring Boot 读取<br/>META-INF/spring/<br/>org.springframework.boot.autoconfigure.AutoConfiguration.imports"]
    B --> C["加载 CbCommonLogAutoConfiguration<br/>@AutoConfiguration + @EnableConfigurationProperties"]
    C --> D{"@ConditionalOnClass<br/>@ConditionalOnWebApplication<br/>@ConditionalOnProperty(enabled)"}
    D -->|条件满足| E["注册 Properties 绑定<br/>cb.common.log.*"]
    E --> F["注册核心组件<br/>TraceContext / MDC / 生成器"]
    F --> G["注册 Web 层<br/>TraceFilter / 日志 Filter / 拦截器"]
    F --> H["注册 AOP 切面<br/>Controller / Service / WebSocket"]
    G --> I["注册 Actuator 端点 / 健康指标（可选）"]
    H --> I
    D -->|不满足| J["跳过装配，不影响应用"]
```

### 4.2 结构与发布

- **autoconfigure 与 starter 分离**：官方/成熟库普遍把「自动配置」与「依赖聚合 starter」拆开（mybatis、springdoc、spring-boot-admin、WxJava）。cb-common 已拆 `cb-common-core`（纯 trace 内核）+ `cb-common-starter`（切面 + 自动配置），方向正确；后续可把自动配置类进一步独立为 `cb-common-log-autoconfigure`，但第一步保持简单。
- **注册方式**：SB3+ 必须使用 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（cb-common 已用）；旧的 `spring.factories` 自动配置注册在 SB4 已移除支持。
- **配置属性绑定**：`@ConfigurationProperties(prefix = "cb.common.log")` + `@EnableConfigurationProperties`；注意 kebab-case 与字段名的 relaxed binding（PageHelper 踩坑）；**补齐 `Controller` 嵌套属性类**以消除 `cb.common.log.controller.enabled` 的 IDE 元数据缺口；通过 `spring-boot-configuration-processor` 自动生成 `spring-configuration-metadata.json`。
- **条件装配四件套**：`@ConditionalOnClass`（classpath 有类才生效）、`@ConditionalOnProperty`（开关，配 `matchIfMissing`）、`@ConditionalOnBean`（容器有 Bean）、`@ConditionalOnWebApplication`（区分 Servlet/Reactive）。参考 luminion 按依赖/Bean 选实现、guardian 按能力拆 starter。
- **版本兼容矩阵**：明确支持的 SB/JDK 版本（mybatis、springdoc、retrofit 均有清晰矩阵）。cb-common 基于 SB 4.1.3 / JDK 21，需重点验证 **Jackson 3（SB4 默认）** 与老库 Jackson 2 的兼容（retrofit 案例）。
- **BOM 统一锁版本**：`cb-common-dependencies` 已建，应把不在 `spring-boot-dependencies` 中的第三方（Hutool、FastJSON2、MyBatis-Plus、Redisson、Knife4j、springdoc 等）显式锁定；参考 spring-cloud-alibaba 的「SB → Cloud → Alibaba」对齐与 WxJava BOM。
- **发布到 Nexus**：父 pom + BOM + core + starter 多模块 `mvn deploy`，消费方通过坐标从 Nexus/本地仓库解析（demo 已验证）。

### 4.3 日志切面与 TraceId（cb-common 核心）

- **分层埋点**：HTTP 入口用 Filter/Interceptor（参考 logbook、ChildrenGreens、guardian-trace）；Service 层用 AOP `@Around`（参考 Redick01、methodTraceLog、luminion `@InvokeLog`）；WebSocket 用通道拦截/装饰器（cb-common 已做）。
- **TraceId 标准对齐**：优先支持 W3C `traceparent`（methodTraceLog、OTel）与 B3 头（lzhpo），同时兼容自定义 `X-Trace-Id`（cb-common 当前）；统一 MDC key（`traceId`/`spanId`），日志 pattern 输出（参考 blueswen、TLog）。
- **全链路透传 checklist**：
  - 跨线程池：`TaskDecorator` 组合（TLog、Redick01），**不要只靠 `InheritableThreadLocal`**（线程池复用会失效）；
  - HTTP 出站：`ClientHttpRequestInterceptor` / `RestClient` / `WebClient` Filter（methodTraceLog、lzhpo、Redick01）；
  - Feign：`RequestInterceptor`（注意 OpenFeign 已冻结，优先 RestClient HTTP Interface）；
  - MQ：消息头注入/提取（Kafka/AMQP/RocketMQ 均支持 Observation）；
  - Dubbo：Filter（TLog、Redick01）。
- **日志内容与安全**：入参/出参/耗时/异常堆栈；敏感字段脱敏（logbook Body 过滤、easy-desensitize 注解、Redick01 脱敏）；体大小截断（cb-common 已有 `max-length`）；**异常日志末尾务必补 `, ex` 打印完整堆栈**（cb-common 已知缺口）。
- **采样与慢调用**：采样率（methodTraceLog）、慢接口 TopN（guardian）、`slow-threshold-ms`（cb-common 已有）。
- **异步 Servlet**：处理 ASYNC/ERROR 重分发，避免异步请求 trace 丢失（TLog 经验）。

### 4.4 统一响应 / 异常 / 告警（后续可选模块）

- 统一响应体内嵌 `traceId`（ChildrenGreens `ApiResponse` 已带），便于前端与日志关联。
- 全局异常 + 错误码枚举 + 校验异常映射 + 异常别名 + **例外放行**（graceful-response），避免与 springdoc/actuator 等第三方 starter 冲突。
- 异常告警作为可选模块：`@AfterThrowing` 捕获 + 堆栈定位 + traceId + 去重 + 多渠道 webhook（exception-notify），默认关闭。

### 4.5 模块拆分与"简单优先"的平衡

- **第一步保持简单**：cb-common 当前单 starter（含 http/service/websocket 切面）已满足核心诉求，不必过早拆成 10 个模块。
- **但包结构要为拆分留口**：按能力分包 `log` / `trace` / `web` / `response` / `protect`，未来可平滑拆出 `cb-common-log`、`cb-common-web`、`cb-common-protect`（参考 guardian、lock4j 的细粒度 starter）。
- **`opinionated` 开关**：参考 luminion，提供"默认开箱即用 / 无侵入模式"的全局语义，降低接入方顾虑。

### 4.6 选型风险与生态趋势

- **引入前必查**：最近提交时间、`archived` 状态、许可证（meta.psv 的 `pushedAt`/`archived`/`license` 字段即为此设计）。
- **许可证**：XXL-Job 为 GPL-3.0（传染性，谨慎）；多数为 Apache-2.0/MIT；MapStruct 标 NOASSERTION（实际 Apache-2.0）。
- **高星 ≠ 适合**：1–50 stars 的小众库（luminion/ChildrenGreens/easy-desensitize/Redick01 等）结构可参考，但不建议直接作为生产依赖；优先官方、活跃、许可证友好的库。
- **可观测标准方向**：Micrometer Observation + OpenTelemetry + W3C `traceparent` 是 SB3/4 生态主流，cb-common 的 trace 设计应对齐标准，避免自造封闭协议。

### 4.7 参考库 → cb-common 模块映射

```mermaid
flowchart LR
    subgraph REF["50 强参考库（按能力簇）"]
        A["日志/链路/可观测<br/>logbook·TLog·wingtips·<br/>Redick01·methodTraceLog·lzhpo·blueswen"]
        B["Web 增强<br/>graceful-response·guardian·<br/>ChildrenGreens·easy-desensitize·exception-notify"]
        C["生态能力<br/>数据访问·缓存锁·MQ·调度·<br/>分布式·工具·文档鉴权"]
    end
    subgraph CB["cb-common-starter（当前 + 演进）"]
        D["cb-common-core<br/>trace 上下文 / MDC / 生成器"]
        E["cb-common-starter<br/>HTTP·Service·WebSocket 切面 + 自动配置"]
        F["cb-common-dependencies<br/>BOM 版本锁定"]
        G["未来可选模块<br/>response / protect / alert / mq-trace"]
    end
    A --> D
    A --> E
    B --> E
    B --> G
    C --> F
    C --> G
```

---

## 5. 优先精读清单（Top 10，按与当前需求相关度排序）

| 优先级 | 库（id） | 重点看什么 |
|---:|---|---|
| 1 | Redick01/log-helper（47） | AOP 切面 + MDC + 异步/Feign/Dubbo/MQ 透传 + 脱敏，与 cb-common 重合度最高 |
| 2 | ChildrenGreens/web-spring-boot-starter（45） | 与 cb-common 形态最接近：context + starter 分离、`ApiResponse` 带 traceId、请求日志 Filter、全局异常 |
| 3 | guardian（8） | 细粒度 starter 拆分、trace/慢接口/防护的自动配置组织、注解 + YAML 双配置 |
| 4 | dromara/TLog（2） | 跨线程池 `TaskDecorator`、多日志框架、SB2/3/4 同坐标兼容、异步 dispatch |
| 5 | methodTraceLog（48） | W3C `traceparent`、采样、span 父子树、Actuator 端点、运维端点安全 |
| 6 | zalando/logbook（1） | HTTP 完整日志的 Filter/Strategy/脱敏/截断分层设计 |
| 7 | luminion/Velo（44） | `opinionated` 开关、条件装配、启动横幅、按依赖选实现 |
| 8 | graceful-response（4） | 统一响应/全局异常/错误码/例外放行机制（若做响应模块） |
| 9 | lzhpo/logging-tracer（46） | 多客户端埋点 checklist、层级 span 日志格式 |
| 10 | easy-desensitize（49） | 注解脱敏模型与处理器 SPI（参考设计，不建议直接依赖） |

> 其余 40 个作为业务能力 / 生态 / 版本兼容参考，按需查阅第 3 节对应小节即可。

---

## 6. 数据来源、复现与本地策略

### 6.1 原始数据

- 人工分类清单：`02-参考资料/03-starter-50/starter50-list.psv`（50 行，列：`id|category|repo|dir|desc`）。
- GitHub 元数据：`02-参考资料/03-starter-50/starter50-github-meta.psv`（覆盖 id 1–49；45 条有效，id 13/35/39/42 为 NA；id 50 未抓取）。
- 下载结果台账：`02-参考资料/03-starter-50/clone-results.csv`（早期分片下载记录，仅前 25 条且含失败重试，**不完整、未入库**）。
- 50 个本地克隆：`02-参考资料/03-starter-50/<dir>/`（每个目录含 `.cloned-ok` 成功标记；24 个为 `git clone` 带 `.git`，26 个为 zip 解压）。

### 6.2 复现方式

```bash
# 按清单坐标浅克隆（示例）
git clone --depth 1 https://github.com/Redick01/log-helper.git
# 或下载 zip
curl -L -o repo.zip https://github.com/<owner>/<repo>/archive/refs/heads/<branch>.zip
```

- 补全 GitHub 元数据：配置 GitHub Token 后重跑 agent 工作区脚本 `fetch-github-meta.ps1`（未认证限额 60 次/小时，共享出口 IP 已触发限流，整点重置）。

### 6.3 本地留存与不入库策略（2026-12-13 确定）

- 整个 `02-参考资料/03-starter-50/`（约 910MB / 6.3 万文件，含 24 个嵌套 `.git` 与 2 个 >50MB 测试资源）已在**根 `.gitignore`** 增加 `02-参考资料/03-starter-50/` 规则，**仅保留在本地、不提交 GitHub**，防止误 `git add -A` 把第三方源码与大文件推入仓库历史。
- 更早的 21 个参考库源码在 `02-参考资料/01-github参考/`（72.6MB / 3975 文件，已在初始提交 `53def6f` 入库）。
- 本文档 `01-文档/03-参考库调研/starter-50-参考库清单与详解.md` 是精炼后的研究产物（仅 Markdown，无第三方源码），当前**仅本地未提交**；若希望纳入 GitHub 仓库，可单独提交本文件（与"starter-50 原始克隆只在本地"不冲突）。

---

*本文档由 AI 基于本地克隆 README 与 GitHub 元数据整理，Stars/推送时间等为抓取时点数据，具体配置项与自动配置类名以各仓库官方文档与源码为准。*
