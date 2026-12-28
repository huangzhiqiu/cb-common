# 05 · Java 多模块落地与持续演进（结合 cb-common / 聊天应用）

> 本篇把前面的概念落到你正在做的工程：**JDK 21、Spring Boot 4.1.x、Maven 多模块、cb-common 公共基座、Nexus 独立发布、WebSocket 即时通讯**。目标是产出一份能被 opencode / Copilot / IDEA 共同使用、可 CI 校验、随版本演进的 `AGENTS.md`。
>
> 完整的大而全模板（分层、异常、日志、事务、MyBatis、并发、Spring Boot 4 迁移等）在 [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)，本篇只讲**落地动作、与你现状相关的特殊约束和演进机制**，避免重复粘贴。

---

## 1. 先想清楚：你的 AGENTS.md 要解决的高频返工

结合你近期的工作，代理最容易做错、也最值得固化的点：

1. **版本与依赖**：在业务模块重复声明应由 BOM 仲裁的版本；擅自升级 Spring Boot/JDK；混淆 Spring Boot 3 的 `javax.*` 与 4 的 `jakarta.*`、Jackson 2 与 3 的包名。
2. **模块边界**：业务代码塞进 common/starter；web 层直接调 Mapper；反向依赖；跨模块依赖 `impl/internal` 而非对外 `api`。
3. **构建验证**：只跑 `package -DskipTests` 就声称通过；模块名、`-pl/-am` 用法错误；没跑受影响模块测试。
4. **公共能力重复造轮子**：重新写统一返回、全局异常、traceId 日志切面、WebSocket 封装，而不是复用 cb-common。
5. **发布与兼容**：修改已发布 starter 的公开 API、改动已上线的 Flyway/Liquibase 迁移、Nexus 版本与发布流程不清。
6. **异步链路可观测性**：跨线程、WebSocket 推送时 traceId 丢失；异常只打 `getMessage()`。
7. **AI 工作方式**：未给方案就大改、顺手重构无关代码、编造不存在的命令/配置/测试结果。

AGENTS.md 不需要把这 7 类全部写成超长条款；**先挑最常发生、且能被命令/检查验证的 3–5 条**，其余逐步补。

---

## 2. 落地流程（建议在一个练习分支或练习仓先跑通）

```mermaid
flowchart TD
    A["1. 确认环境与命令<br/>JDK21 / mvnw / 能编译"] --> B["2. 生成或手写最小 AGENTS.md<br/>构建+测试+模块地图+红线"]
    B --> C["3. 逐条真实执行命令并修正"]
    C --> D["4. 补架构边界/验证/交付格式"]
    D --> E["5. sync 生成多工具入口<br/>并在各工具验证加载"]
    E --> F["6. 提交 + CI/pre-commit 加 -Check"]
    F --> G["7. 迭代：错误复发才加规则；大版本复审"]
    G --> C
```

### 步骤 1：确认命令真实可用

在仓库根（有 `pom.xml` 或聚合 POM 的目录）执行并记录结果：

```powershell
# JDK 与 Maven
java -version
./mvnw -v            # 有 wrapper 时；没有则用 mvn -v

# 快速编译 / 全量验证（按你实际的模块与测试情况）
./mvnw -q -DskipTests clean compile
./mvnw clean verify
```

把**真实的模块名、wrapper 存在与否、是否有集成测试/Testcontainers**写进 AGENTS。若没有 `mvnw`，就统一写 `mvn`；不要在文档里保留不存在的脚本。

### 步骤 2：最小骨架起步

第一次只写“构建测试 + 模块地图 + 几条红线”，用 [`templates/AGENTS.minimal.java.md`](templates/AGENTS.minimal.java.md) 复制。也可以在 opencode 里运行 `/init` 生成初稿，但必须按 [03 第 7 节](03-怎么写好一份AGENTS.md.md) 人工核对。

一个适合 cb-common 体系的模块地图写法（示例，按你实际 artifactId 调整）：

```markdown
## 模块地图与依赖方向

- `<cb-common-bom>`：只做依赖与插件版本仲裁，不放业务代码。
- `<cb-common-starter-*>`：自动配置、切面、过滤器、工具类；不写业务逻辑、不依赖具体业务模块。
- `<xxx-web>`：Controller/DTO/VO/参数校验/全局异常适配；不直接访问 Mapper。
- `<xxx-service>`：业务编排与事务边界；可调用 Mapper 与外部客户端。
- `<xxx-dao>`：Mapper/Repository/DO；不反向依赖 web。
- `<xxx-websocket>`：连接、会话、编解码、推送；复用统一 traceId 与日志切面。

依赖方向只能是：web → service → dao → common（或各 starter 的 api 包）。
跨模块只允许依赖对方对外暴露的 `api`/接口包，不依赖 `internal`/`impl`。
```

### 步骤 3：把“验证闭环”写成可执行要求

```markdown
## 交付前验证

- 至少跑通受影响模块及其依赖：
  `./mvnw -pl <module> -am clean verify`
- 单个测试方法：
  `./mvnw -pl <module> test -Dtest=<XxxTest>#<method>`
- 若改动公共 starter，必须回归依赖它的业务工程（或在 CI 矩阵中验证）。
- 交付报告必须包含：改动文件、核心思路、实际执行的命令与结果
  （看到 BUILD SUCCESS 与测试统计）、未验证项与残留风险、建议 review 重点。
- 集成测试依赖 Docker/中间件而本机不可用时，明确写“未运行集成测试”，不得谎称通过。
```

### 步骤 4：补 cb-common 特有的发布与兼容红线

这些是公共基座最容易出事故的地方，建议单独成节（或拆到 `docs/ai/release-nexus.md` 后在根文件链接）：

```markdown
## 公共基座与发布红线

- 业务工程通过 `<cb-common-bom>`/父 POM 管理版本；不要在业务模块重复声明
  已被 BOM 仲裁的依赖版本；确需覆盖时在父 POM dependencyManagement 统一处理并说明原因。
- 已发布到 Nexus 的 starter，其公开类、方法、配置键、自动配置行为必须向后兼容；
  破坏性变更走新版本号、CHANGELOG 与升级指南，不能静默改签名。
- 发布前确认：版本号、GAV、Nexus 仓库地址与凭据（凭据只放 ~/.m2/settings.xml，不入库）、
  生成的源码/JavaDoc/Source 包是否齐全；发布动作本身需人工确认，AI 不得擅自执行 deploy。
- 已上线的 Flyway/Liquibase 迁移脚本不可修改，只能新增迁移。
- 升级 Spring Boot/JDK 大版本属于高风险变更，先给迁移方案与影响面，确认后再执行；
  参考本地 awesome-copilot 的 spring-boot-4-migration 技能与官方升级指南。
```

> “AI 不得擅自 deploy / 升级主版本 / force push”这类动作，除了写在 AGENTS，还应通过 opencode 权限配置、CI 保护分支和 Nexus 权限做硬约束（见 [04 第 3 节](04-多工具适配与单一事实源.md)）。

### 步骤 5：同步多工具并验证

在仓库根运行 [`sync-ai-rules.ps1`](../30-模板与落地/sync-ai-rules.ps1)（命令见 [04](04-多工具适配与单一事实源.md)），生成 Copilot/Junie/Cursor/CLAUDE 入口。然后在每个工具里做一次最小验证：

- **opencode**：在项目根启动，问“构建命令是什么、模块依赖方向”，确认引用根 AGENTS。
- **VS Code Copilot**：确认 `.github/copilot-instructions.md`（或原生 AGENTS）被加载；可在对话中让它指出当前模块的测试命令。
- **IDEA/Junie**：确认 Guidelines 指向 `.junie/AGENTS.md` 或根 AGENTS；AI Assistant 能识别项目规则。
- **Claude Code（如使用）**：若存在 `CLAUDE.md`，确认其 `@AGENTS.md` 导入生效；新版也可在 `/config` 开启 `claude-md-and-agents-md`。

### 步骤 6：提交并加漂移校验

把根 `AGENTS.md`、生成的入口文件、`docs/ai/` 一起提交（注意 `.gitignore` 不要忽略它们；本地 `application-local.yml`、密钥、`target/`、`.idea` 个人配置除外）。

在 CI 或 pre-commit 加：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File `
  "C:\...\AI开发\30-模板与落地\sync-ai-rules.ps1" -ProjectRoot . -Check
```

`-Check` 发现副本缺失或与源不一致时以非零退出码结束，从而在流水线/提交前暴露“改了 AGENTS 没同步”。

---

## 3. 什么时候拆嵌套 AGENTS 或专题文档

不要一开始就拆。满足以下信号再拆：

- 某个模块（如 `cb-common-starter-websocket`）有大量**只对它成立**的约定（会话模型、心跳、线程池、消息编解码），根文件因此明显变长；
- 代理在无关模块里被这些规则干扰；
- 同一模块有独立的构建命令、测试方式或发布流程。

做法：

1. 在该模块目录放 `AGENTS.md`，开头声明“只补充本模块差异，通用规则以根为准”。
2. 跨模块的长篇专题（日志 traceId、Nexus 发布、Spring Boot 4 迁移）放 `docs/ai/*.md`，根文件只保留链接与触发条件。
3. 根文件维持“高频 + 索引”，建议约 200 行以内；具体阈值可按团队上下文预算调整。

```text
cb-common/
├── AGENTS.md                         # 共享：命令/分层/BOM/发布红线/AI 守则
├── docs/ai/
│   ├── logging-traceid.md
│   ├── release-nexus.md
│   └── spring-boot4-migration.md
├── cb-common-starter-web/AGENTS.md
└── cb-common-starter-websocket/AGENTS.md
```

---

## 4. 随版本演进：把“升级”变成一次 AGENTS 复审

你正在推进 Spring Boot 升级与 cb-common 独立发布，建议把 AGENTS 的更新和版本节点绑定：

| 触发事件 | 必须复核/更新的内容 |
|---|---|
| JDK / Spring Boot 大版本升级 | 包名（javax→jakarta）、Jackson 3、配置键、废弃 API、测试与插件兼容性、迁移步骤 |
| 新增/删除模块或改 artifactId | 模块地图、构建命令、`-pl` 示例、BOM 与发布模块列表 |
| 引入新中间件（MQ/缓存/数据库） | 连接与测试方式、事务/幂等/一致性边界、本地环境要求 |
| Nexus 发布流程变化 | 发布命令、版本规则、凭据位置、CI 矩阵、回滚方式 |
| 代理反复犯同一错误 | 补一条具体规则或加自动化检查（测试/Checkstyle/CI），而不是只加口号 |
| 季度常规复审 | 删除失效命令/路径/过时版本，合并重复条款，确认多工具副本已同步 |

复审时用“**这条规则现在还能被执行或验证吗？**”作为删除标准：命令跑不通、路径已迁移、版本已废弃的条目，应立即修正或删除。

---

## 5. 首次提交前的最终自检

- [ ] 根 `AGENTS.md` 中的构建/测试命令在本机真实跑通过，且写明了成功标志。
- [ ] 模块名、artifactId、包名、wrapper、profile 与当前代码一致。
- [ ] 至少包含：技术栈版本、模块依赖方向、测试与交付要求、安全/密钥边界、生成代码与迁移不可改。
- [ ] 没有提交任何密钥、本地连接串、`target/`、个人 IDE 配置。
- [ ] 已运行 `sync-ai-rules.ps1` 生成各工具入口，且 `-Check` 通过。
- [ ] 在 opencode / Copilot / IDEA 中各做了一次加载验证。
- [ ] 根文件没有大段复制的官方文档；长内容已拆到 `docs/ai/` 或 Skill 并加链接。
- [ ] 已让团队成员知道：改规则改根文件，改完重跑同步脚本。

> 直接可用的完整 Java 模板：[`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)；极简骨架：[`templates/AGENTS.minimal.java.md`](templates/AGENTS.minimal.java.md)。

---

下一篇：[06 · 常见问题与动手练习](06-常见问题与动手练习.md)。
