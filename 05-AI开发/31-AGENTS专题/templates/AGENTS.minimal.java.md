# AGENTS.md（Java 极简骨架 · 复制后替换占位符）

> 用法：复制下方“复制线”之间的全部内容到项目根目录，命名为 `AGENTS.md`，替换 `<...>` 占位符；用不到的整节直接删除。
> 这是**最小起步版**（约 100 行），只保留每次任务都需要的高频信息。完整的 Spring Boot 4 / Maven 多模块 / cb-common 规则见
> [`../../30-模板与落地/AGENTS-java-springboot-template.md`](../../30-模板与落地/AGENTS-java-springboot-template.md)。
> 原则：命令必须能跑、路径必须真实、错误或过时的规则不如不写。

---

## ===== 复制线以下内容，另存为项目根 AGENTS.md =====

# AGENTS.md

本文件是 AI 编码代理在本仓库工作时的项目约定。开始任务前先通读；若与当前代码或可执行命令冲突，以代码和真实执行结果为准，并在交付时指出冲突。

## 1. 项目概述

- 名称：`<project-name>`，一句话说明业务定位与主要调用方。
- 技术栈：**JDK 21、Spring Boot 4.x、Maven 多模块、JUnit 5 + AssertJ + Mockito**；持久层 `<MyBatis-Plus/JPA>`，数据库 `<MySQL/PostgreSQL>`，缓存 `<Redis>`，含 HTTP 与 WebSocket。
- 公共能力：通过 `<cb-common-bom>` 统一管理版本，starter 由内部 Nexus 发布；不要在业务模块重复声明 BOM 已仲裁的版本。

## 2. 模块地图与依赖方向

- `<xxx-bom>`：只做依赖/插件版本仲裁，不放业务代码。
- `<xxx-common>/<xxx-starter-*>`：可复用自动配置、切面、工具类；不写业务逻辑、不依赖业务模块。
- `<xxx-web>`：Controller、DTO/VO、参数校验、全局异常；只做协议适配，不直接访问 Mapper。
- `<xxx-service>`：业务编排与事务边界。
- `<xxx-dao>`：Mapper/Repository、DO；不反向依赖 web。
- `<xxx-websocket>`：连接、会话、消息编解码与推送，复用统一 traceId。

依赖方向只能是：`web → service → dao → common`；禁止反向依赖、web 直连 Mapper、common 依赖业务模块。跨模块只依赖对外暴露的 `api`/接口包。

## 3. 构建、测试与运行（在仓库根执行）

> 有 Maven Wrapper 用 `./mvnw`（Windows 为 `mvnw.cmd`），没有则用 `mvn`。

- 快速编译：`./mvnw -q -DskipTests clean compile`
- 全量验证：`./mvnw clean verify`
- 单模块及依赖：`./mvnw -pl <module-name> -am clean verify`
- 单个测试类：`./mvnw -pl <module-name> test -Dtest=<XxxTest>`
- 单个测试方法：`./mvnw -pl <module-name> test -Dtest=<XxxTest>#<methodName>`
- 本地运行：`./mvnw -pl <boot-module> spring-boot:run`

成功以 `BUILD SUCCESS` 和真实测试统计为准；集成测试需要 Docker/中间件而本机缺失时，必须明确“未运行集成测试”，不得谎称通过。

## 4. 必须遵守的关键约定

- 包名使用 `jakarta.*`（Spring Boot 4 / Jakarta EE 11）；Jackson 3 包名为 `tools.jackson.*`。
- Controller 只做参数校验、调用 Service、组装统一返回体；业务异常抛自定义 `BizException`，由全局 `@RestControllerAdvice` 处理，不在 Controller 吞异常。
- 事务加在 Service 的 public 方法：`@Transactional(rollbackFor = Exception.class)`；避免同类自调用导致代理失效；事务内不做远程调用/长耗时操作。
- MyBatis 参数用 `#{}`；动态表名/排序字段必须白名单校验，禁止拼接用户输入。
- 日志用 SLF4J 占位符，异常对象作为最后一个参数；禁止打印密码、Token、证件/手机号全量等敏感信息；链路日志携带 MDC `traceId`，异步与 WebSocket 推送需透传。
- 时间用 `java.time`，金额用 `BigDecimal`；线程池显式命名并设置有界队列与拒绝策略。
- 测试用 JUnit 5 + AssertJ + Mockito；不得为变绿删除/跳过测试或弱化断言；Bug 修复先写能复现的失败测试。

## 5. 提交与边界

- 提交信息遵循 Conventional Commits：`type(scope): 中文简述`，如 `fix(websocket): 修复断线重连后 traceId 丢失`。
- 小步提交，不把格式化、依赖升级、业务改动混在一个提交；不提交 `target/`、`*.iml`、本地配置、密钥与日志。
- `target/generated-sources` 等生成代码不要手改；已发布的 Flyway/Liquibase 迁移不可修改，只能新增。
- 已发布 starter 的公开 API、对外 HTTP/MQ/序列化结构须向后兼容；破坏性变更走新版本与升级指南。
- 未经确认，不升级 JDK/Spring Boot 主版本、不新增依赖/插件、不执行 `git push --force` 或发布到 Nexus。

## 6. AI 工作方式与交付

1. 先给 3–6 条计划与影响面；涉及多模块、表结构、公共 starter、依赖大版本或对外接口时，等确认后再改。
2. 做最小改动，优先复用 cb-common 已有能力，不擅自重构无关代码。
3. 改动后运行最相关的构建/测试命令并核对真实输出。
4. 交付报告：修改文件、核心思路、执行的命令与结果、未验证项/残留风险、建议人工 review 重点。
5. 需求不清、缺环境/凭据或连续两次失败时，停止盲试并说明卡点，不编造 API、配置或测试结果。

## 7. 按需深入（路径按实际裁剪）

- 分层/异常/日志/事务/并发的完整说明：`docs/ai/`（或完整 Java 模板）。
- 代码格式：IDEA 导入 Spring/Google 风格 XML；保存时只格式化变更行。
- 多工具同步：运行 `sync-ai-rules.ps1` 生成 Copilot/Junie/Cursor/CLAUDE 入口。
- 个人全局偏好（语言、本机 JDK 路径）放在用户级配置，不写入本文件。

<!--
Claude Code 若保留 CLAUDE.md，可只写一行：@AGENTS.md
Copilot 入口由 sync-ai-rules.ps1 生成 .github/copilot-instructions.md；也可在新版直接使用本文件。
-->

## ===== 复制线以上内容结束 =====
