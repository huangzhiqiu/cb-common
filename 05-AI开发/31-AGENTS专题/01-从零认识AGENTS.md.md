# 01 · 从零认识 AGENTS.md

> 本篇解决三个最基础的问题：**它是什么、为什么会出现、它和你已经听过的那些文件/机制有什么区别。** 读完你能向同事用一句话讲清它，并判断自己该不该用。

---

## 1. 一个类比：给 AI 新同事的「入职手册」

假设团队来了一位**能力很强、但完全不了解你们项目**的新同事。你不会让他直接上手改代码，而是会给他一份入职材料：

- 项目是做什么的、模块怎么分、代码放哪；
- 用什么命令编译、跑测试、打包；
- 命名、分层、异常、日志、提交信息的约定；
- 哪些目录/文件是生成的不能手改、哪些操作要先问；
- 出了问题怎么验证、怎么交付。

`AGENTS.md` 就是这份手册的**机器可读版本**。AI 编码代理在开始任务前会把它读进上下文，从而不必每次靠你在对话里重复交代。

官方站点的原话是：

> “Think of AGENTS.md as a **README for agents**.”
> （把 AGENTS.md 想象成给代理看的 README。）

`README.md` 面向**人**：项目介绍、快速开始、贡献指南。`AGENTS.md` 面向**代理**：构建/测试命令、编码约定、验证步骤、禁区等“容易让 README 变臃肿、但 AI 又必须知道”的操作性细节。两者互补，而不是互相替代。

---

## 2. 它的本质：一个开放的「文件名约定」，不是一套规范

这是最容易被误解的一点。

- **没有 schema、没有必填字段、没有版本号、没有一致性测试。** 官方 FAQ 明确：“No. AGENTS.md is just standard Markdown. Use any headings you like.”（它就是普通 Markdown，标题随意，代理直接解析文本。）
- 它不是某种协议（不像 MCP 定义工具调用的传输与能力协商），也不是一个需要安装的软件。它的全部“规范”就是：**在约定的位置放一个叫 `AGENTS.md` 的 Markdown 文件，工具们同意去那里找。**
- 官方仓库归 **Agentic AI Foundation（Linux Foundation 旗下）** 治理，定位是“an open format for guiding coding agents”。它的价值在于**文件名和位置的收敛**——工具越多，越需要一个大家都认识的默认入口。

> 注意区分：网上还有一个叫 `agentsstandard.com` 的站点，提出了 `~/.agents/AGENTS.md`、`.agents/AGENTS.md`、PRD/`llms.txt` 等一整套**分层加载标准**。那是**第三方自行定义的扩展约定，不是 agents.md 官方规范**。你可以借鉴其分层思路，但不要把它当成所有工具都会遵守的强制标准；具体加载路径以你所用工具的官方文档为准。

---

## 3. 为什么 2025–2026 年突然普及

在 `AGENTS.md` 出现之前，每个 AI 工具都有自己的规则文件：

| 工具 | 传统规则入口 |
|---|---|
| Claude Code | `CLAUDE.md` |
| GitHub Copilot | `.github/copilot-instructions.md`、`.github/instructions/*.instructions.md` |
| Cursor | `.cursor/rules/*.mdc`、`.cursorrules` |
| Continue / Cline / Roo 等 | 各自的 `.continuerules`、`.clinerules` 等 |
| Gemini CLI | `GEMINI.md` |
| Codex / OpenAI 系 | `AGENTS.md`（较早采用） |
| JetBrains Junie | `.junie/AGENTS.md`、`.junie/guidelines.md` |

当一个团队同时使用两个以上工具时，就会出现“**同一套约定，维护 N 份几乎相同的文件**”的问题，且副本会快速漂移：改了一处，忘了另一处，AI 在不同工具里表现不一致。

`AGENTS.md` 的思路是：**收敛出一个中立的、不绑定厂商的文件名作为单一事实源**，再由各工具原生读取或通过导入/脚本生成各自的入口。截至 2026 年底，官方称已有超过 6 万个开源项目使用，Codex、Junie、Zed、opencode、Jules、GitHub Copilot、Cursor、Gemini CLI、Aider、Windsurf 等众多工具在其支持列表中。

```mermaid
flowchart LR
    subgraph H["面向人"]
        R["README.md<br/>项目介绍 / 快速开始"]
        D["docs/ 设计与架构文档"]
    end
    subgraph A["面向 AI 代理（自动进入上下文）"]
        G["AGENTS.md<br/>构建/测试/约定/禁区/验证"]
        N["嵌套 AGENTS.md<br/>子模块专属规则"]
        X["工具专属入口<br/>CLAUDE.md / copilot-instructions / .cursorrules"]
    end
    R -. 补充，不重复 .-> G
    D -. 路径引用，按需加载 .-> G
    G --> N
    G -. 导入或生成 .-> X
```

图：人读的文档与 AI 读的指令分层。`AGENTS.md` 不必把所有设计文档搬进来，更适合用路径引用（“详见 `docs/architecture.md`”），让代理按需读取，避免上下文被无关内容占满。

---

## 4. 它和这些东西到底是什么关系

初学者最容易把几个概念混为一谈。下面这张表按“**解决什么层面的问题**”区分。

| 机制 | 本质 | 放什么 | 与 AGENTS.md 的关系 |
|---|---|---|---|
| `README.md` | 给人的项目说明 | 是什么、怎么跑、怎么参与 | 互补；AGENTS 放更操作化、易变的细节 |
| `AGENTS.md` | 给代理的**项目指令/上下文** | 命令、约定、边界、验证方式 | 本专题主角；纯文本、随会话加载 |
| `CLAUDE.md` / `copilot-instructions.md` / `.cursorrules` | 各工具的**专属指令文件** | 同上，但是特定工具的入口 | 可由 AGENTS.md 导入或生成，避免重复维护 |
| `.github/instructions/*.instructions.md` | Copilot 的**按文件路径生效**的模块化指令（带 `applyTo`） | 只对 `src/test/**` 等特定文件类型生效的规则 | 比根 AGENTS 更细的“分文件作用域”，可作为补充 |
| **Skill / 技能**（如 opencode skill、Copilot agent skills） | 可复用的**流程包/操作手册**，常含脚本与模板，按需加载 | “如何发布一个 starter”“如何做 Spring Boot 迁移”这类多步流程 | AGENTS 里写“何时用哪个 skill”，skill 放具体步骤；AGENTS 不应塞超长流程 |
| **MCP** | 工具/数据的**连接协议**，让 AI 能调用外部系统（数据库、Jira、文件系统等） | 连接配置、工具能力 | 解决“**能操作什么系统**”；AGENTS 解决“**按什么规则做**”，二者正交 |
| **权限 / 沙箱 / Hook / 分支保护 / CI** | 真正的**强制约束与拦截** | 允许/拒绝的命令、文件写权限、pre-commit、流水线 | AGENTS 是“建议”，这些才是“硬边界”。敏感操作不能只靠提示词禁止 |
| **CI / 测试** | 自动化验证 | 构建、单测、扫描、发布门禁 | AGENTS 里写明**如何本地复现 CI**；但 AGENTS 本身不会被 CI 执行（除非额外写校验脚本） |

一句话记忆：

> **AGENTS.md 告诉 AI“该怎么做”；MCP 给 AI“能连什么”；Skill 教 AI“某类任务的标准流程”；权限和 CI 保证 AI“越界会被拦住”。**

---

## 5. 一个最小例子：它长什么样

```markdown
# AGENTS.md

## 构建与测试

- 编译：`./mvnw -q -DskipTests clean compile`
- 全量验证：`./mvnw clean verify`
- 只跑某个测试类：`./mvnw -pl <module> test -Dtest=XxxTest`

## 代码约定

- JDK 21、Spring Boot 4.x；包名用 `jakarta.*`。
- Controller 只做参数校验与协议适配，不直接访问 Mapper。
- 禁止 `import xxx.*`、禁止在 Controller 吞异常。

## 边界

- `target/generated-sources/` 是生成代码，不要手改。
- 未经确认不要升级 Spring Boot/JDK 主版本，不要 push --force。

## 交付前

- 至少跑通受影响模块的 `verify`，并在回复中给出真实测试结果。
```

注意它的特点：**每条都具体、可执行、可核对**。“代码要优雅、要有良好注释”这类正确的废话，对代理几乎没有约束力，反而占用上下文。怎么写得更好，见 [03](03-怎么写好一份AGENTS.md.md)。

---

## 6. 五个最常见的误解

1. **“写了 AGENTS.md，AI 就一定会照做。”**
   不一定。它是上下文提示，模型可能在长任务、强用户指令或上下文被截断时偏离。关键操作要靠权限、hook、测试和人工 review 兜底。

2. **“AGENTS.md 会自动执行里面的测试命令。”**
   官方 FAQ 说“如果你列出命令，代理会尝试执行相关检查并在失败时修复”。这是**代理的自主行为**，不是一个独立运行的构建系统；它仍可能因为环境缺失而失败或跳过，所以你要核对真实输出。

3. **“一个项目只能有一个 AGENTS.md。”**
   不是。大型 monorepo 可以在子目录放嵌套文件，形成就近的层级规则（见 [02](02-文件放哪-层级与加载机制.md)）。

4. **“全局规则和项目规则会互相覆盖，只能二选一。”**
   多数工具是**叠加**：个人全局偏好 + 项目共享规则 + 子目录规则，冲突时就近优先（具体以工具为准）。详见 [02](02-文件放哪-层级与加载机制.md)。

5. **“AGENTS.md 是某种官方标准，所有工具行为完全一致。”**
   它是开放约定而非强制规范，各工具的发现路径、合并方式、是否支持嵌套和导入都有差异。例如 Claude Code 到 2026 年才在“没有 CLAUDE.md”时默认直接加载 AGENTS.md。工具差异见 [04](04-多工具适配与单一事实源.md)。

---

## 7. 你现在可以做的第一步

在一个**练习仓库**（不要先在生产大仓直接改）根目录新建 `AGENTS.md`，只写三段：

1. 真实可跑的构建/测试命令；
2. 3–5 条你最常纠正 AI 的约定；
3. 1–2 条“不要做”的边界。

然后用 opencode 或 Copilot 让它做一个小改动，观察它是否执行了你的命令、遵守了约定。把无效的条目删掉、把新发现的高频错误补进去——这就是 `AGENTS.md` 的迭代方式。

> 想直接拿一份 Java 骨架起步，见 [templates/AGENTS.minimal.java.md](templates/AGENTS.minimal.java.md)；想要覆盖分层、异常、日志、事务、Git 的完整版本，见 [05](05-Java多模块落地与持续演进.md) 引用的既有模板。

---

下一篇：[02 · 文件放哪：层级与加载机制](02-文件放哪-层级与加载机制.md)。
