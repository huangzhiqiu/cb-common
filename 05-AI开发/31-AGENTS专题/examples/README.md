# examples：填好的 AGENTS.md 样例

> 与 [`../templates/AGENTS.minimal.java.md`](../templates/AGENTS.minimal.java.md) 的区别：
> - **templates** 是带 `<占位符>` 和大量注释的**空白骨架**，复制后逐处替换；
> - **examples** 是已经填好、可直接阅读的**脱敏真实形态**，演示不同工程结构下“写完应该长这样”。
>
> 样例中的公司、域名、Nexus 地址、模块名均为示意（如 `acme`、`order-service`、`cb-common`），不包含任何真实凭据或内部地址。

## 三个场景怎么选

| 样例 | 适用工程 | 重点演示 |
|---|---|---|
| [`01-single-module/AGENTS.md`](01-single-module/AGENTS.md) | 单个 Spring Boot 服务/工具工程 | 最小可用闭环：真实命令、分层、测试、Git、交付报告 |
| [`02-maven-multimodule/AGENTS.md`](02-maven-multimodule/AGENTS.md) | 聚合 POM + BOM + 多个模块（如 cb-common 基座、业务工程） | 模块地图、依赖方向、按模块构建、BOM 版本仲裁、发布红线 |
| [`03-nested/`](03-nested/AGENTS.md) | 多模块且某个模块有大量专属约定（如 WebSocket/DAO） | 根文件精简、嵌套 `AGENTS.md` 就近生效、子文件只写差异并声明以根为准 |

## 使用方法

1. 先读对应样例，对照自己工程的模块名、命令、包名替换。
2. 想从零填写：复制 [`../templates/AGENTS.minimal.java.md`](../templates/AGENTS.minimal.java.md)。
3. 想要完整条款（异常、日志/traceId、事务、MyBatis、并发、Spring Boot 4 迁移）：用 [`../../30-模板与落地/AGENTS-java-springboot-template.md`](../../30-模板与落地/AGENTS-java-springboot-template.md)。
4. 填完跑 [`../scripts/check-agents.ps1`](../scripts/check-agents.ps1) 做占位符/链接/路径体检；多工具入口用 [`../../30-模板与落地/sync-ai-rules.ps1`](../../30-模板与落地/sync-ai-rules.ps1) 同步。

> 这些样例是“教学快照”，不是可直接构建的工程（没有 `pom.xml`）。其中命令、模块名用于说明写法；落地时必须在真实仓库验证。
