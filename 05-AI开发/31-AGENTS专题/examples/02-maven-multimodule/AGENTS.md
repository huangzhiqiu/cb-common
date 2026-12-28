# AGENTS.md — acme-platform 聚合工程

> 多模块 Maven 工程的根规则：只放**跨模块共享**的稳定约定、模块地图与构建入口。各模块专属差异写在对应模块的 `AGENTS.md`。

## 1. 技术栈与版本

- JDK 21、Spring Boot 4.1.x、Spring Framework 7、Maven 3.9+（仓库提供 `mvnw`）。
- 依赖版本统一由 `acme-bom`（或 Spring Boot BOM）仲裁；业务模块不要重复写已被管理的版本号。
- 包名 `jakarta.*`；Jackson 3 为 `tools.jackson.*`。

## 2. 模块地图与依赖方向

```text
acme-bom/                    只做依赖与插件版本仲裁，无业务代码
acme-common/                 通用工具、常量、异常、返回体（不依赖业务模块）
acme-starter-web/            统一返回、全局异常、traceId 日志切面、Web 配置
acme-starter-websocket/      WebSocket 连接/会话/编解码/推送（见本模块 AGENTS.md）
acme-order-api/              订单对外接口、DTO、枚举（只含契约）
acme-order-service/          订单业务实现
acme-order-dao/              Mapper/Repository/DO
acme-order-web/              Controller/请求响应模型
```

依赖方向只能是：

```text
web → service → dao → common / starter
```

- 禁止反向依赖、web 直接调用 Mapper、common/starter 依赖任何业务模块。
- 跨模块只依赖对方的 `api`/对外接口包，不依赖 `internal`/`impl`。
- 新增模块必须同步更新根 POM `<modules>`、依赖管理与本文件地图。

## 3. 构建与验证（在聚合根执行）

```powershell
./mvnw -q -DskipTests clean compile
./mvnw clean verify

# 只构建订单服务及其上游依赖
./mvnw -pl acme-order-web -am clean verify

# 单个测试
./mvnw -pl acme-order-service test -Dtest=OrderServiceTest
```

- 改动公共 starter 后，必须用 `-am` 连带构建依赖它的业务模块，或在 CI 矩阵验证。
- 集成测试依赖 Testcontainers；环境缺失时明确声明未运行。

## 4. 公共基座与发布红线

- `acme-starter-*` 已发布到内部 Nexus；公开类、方法、配置键、自动装配行为必须向后兼容。
- 破坏性变更需要新版本号、CHANGELOG 与升级指南；发布动作需人工确认，AI 不得擅自 `deploy`。
- Nexus 凭据只放在 `~/.m2/settings.xml`（不入库）；发布仓库地址以根 POM/CI 配置为准。
- 已上线的 Flyway/Liquibase 迁移不可修改，只能新增。

## 5. 通用编码与 Git

- 分层、异常、日志、事务、MyBatis、并发、测试与提交规范，遵循团队《Java 开发手册》与完整模板：
  [`../../../30-模板与落地/AGENTS-java-springboot-template.md`](../../../30-模板与落地/AGENTS-java-springboot-template.md)。
- 提交：`type(scope): 简述`，小步提交；不提交 `target/`、`*.iml`、本地配置与密钥。
- 大版本升级（JDK/Spring Boot）、对外接口变更、新增依赖前，先给方案与影响面，确认后执行。

## 6. 子模块规则

- `acme-starter-websocket` 模块的 `AGENTS.md` 等子目录文件只补充该模块专属约束；未提及的通用规则以本根文件为准。
- 详细架构与专题文档放在 `docs/ai/`，根文件仅保留索引，避免根文件过长。
