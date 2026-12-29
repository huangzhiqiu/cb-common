# AGENTS.md 从零到落地 · 系统学习专题

> 面向「听说过 AGENTS.md、但不知道它是什么、放哪、怎么写、怎么让多个 AI 工具都用上」的 Java 后端开发者。
> 从**零概念**讲起，配 Mermaid 图、对照表、可复制模板、填好的样例、体检脚本与递进练习，最后落到本机 **opencode + VS Code + IDEA（Java 21 / Spring Boot 4 / Maven 多模块）**。
>
> **事实时效**：本专题核实于 2026-12-25。工具的指令文件行为变化很快，完整版本核实表与“何时该复核”见 [`术语表.md`](术语表.md)，来源链接见 [`参考资料/资料索引.md`](参考资料/资料索引.md)；与本机不一致时以官方文档和实测为准。

---

## 我该从哪开始？

**路径 A：30 分钟先跑起来（第一次接触 / 想马上有一份能用的）**

1. 看 [`速查卡.md`](速查卡.md) 的「30 秒决策树」和「最小 5 条」，先建立全局印象。
2. 复制 [`templates/AGENTS.minimal.java.md`](templates/AGENTS.minimal.java.md) 到练习仓库根，替换占位符、跑通构建命令。
3. 运行体检脚本：

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\check-agents.ps1 -AgentsFile .\AGENTS.md
   ```

   有 ERROR（断链/缺文件）先修；WARN（占位、待建路径）人工确认。
4. 在**一个工具**（推荐 opencode）里让它回答“构建命令、模块依赖方向”，确认加载。

> 想看“填好之后长什么样”，直接读 [`examples/`](examples/README.md)：单模块、Maven 聚合多模块根、嵌套子模块三套脱敏样例。

**路径 B：系统学 / 已落地但在排障或做多工具同步**

- 概念与边界：[01](01-从零认识AGENTS.md.md) → 放哪与加载：[02](02-文件放哪-层级与加载机制.md)。
- 怎么写、怎么裁剪：[03](03-怎么写好一份AGENTS.md.md)；多工具单一事实源：[04](04-多工具适配与单一事实源.md)。
- Java 多模块落地与演进：[05](05-Java多模块落地与持续演进.md)；不生效排查与练习：[06](06-常见问题与动手练习.md)。
- 概念辨析（`AGENTS.md` 文件 / 主 Agent / Subagent 的联系与区别、一次完整流转）：[07](07-AGENTS-Agent-Subagent关系.md)。
- 三篇深度展开（各自原理、Mermaid 图、最佳实践与自检清单）：[`概念详解/`](概念详解/README.md)：[01 AGENTS.md](概念详解/01-AGENTS.md概念原理与最佳实践.md)、[02 Agent 运行时](概念详解/02-Agent运行时原理与最佳实践.md)、[03 Subagent 编排](概念详解/03-Subagent编排隔离与最佳实践.md)。
- 排障先查 [`速查卡.md`](速查卡.md) 的「症状 → 原因 → 处理」表；多工具副本漂移用 `sync-ai-rules.ps1 -Check`（见 [04](04-多工具适配与单一事实源.md) 与 [05 方案](../30-模板与落地/三工具共享AGENTS.md方案.md)）。

---

## 30 秒结论

- `AGENTS.md` 是**纯 Markdown 约定文件**，放在仓库里告诉 AI：怎么构建/测试、遵守什么约定、哪里不能乱动。它是“给 AI 看的 README”，**没有 schema、必填字段或版本号**，不是协议。
- 通常放**仓库根**；monorepo 可在子模块嵌套，代理优先采用离当前改动文件最近的一份，当次聊天显式指令最高。
- 它是**上下文而非沙箱**：权限隔离、命令拦截要靠工具权限/hook、CI、代码审查兜底。
- 好文件是**活文档**：命令能跑、路径真实、少而精；过时或错误规则比没有更糟。
- 不必为每个工具维护副本：opencode、Codex、Junie、新版 Copilot/VS Code、新版 Claude Code 等原生识别；其余用 `@import`、脚本生成或本机链接消费同一份源。

---

## 系统学习路径（建议按顺序）

| 步骤 | 文档 | 学完你能回答 / 能做什么 | 预计耗时 |
|---|---|---|---|
| 1 | [01-从零认识 AGENTS.md](01-从零认识AGENTS.md.md) | 解决什么问题、和 README/CLAUDE.md/rules/MCP/Skill 的边界、为什么流行 | 20 分钟 |
| 2 | [02-文件放哪：层级与加载机制](02-文件放哪-层级与加载机制.md) | 全局/项目/嵌套如何叠加、冲突谁优先、聊天指令为何最高、加载时机差异 | 25 分钟 |
| 3 | [03-怎么写好一份 AGENTS.md](03-怎么写好一份AGENTS.md.md) | 写哪些章节、如何可验证、常见反模式、如何裁剪到约 200 行 | 30 分钟 |
| 4 | [04-多工具适配与单一事实源](04-多工具适配与单一事实源.md) | 各工具读什么、原生/导入/链接/脚本四种消费方式与选型 | 25 分钟 |
| 5 | [05-Java 多模块落地与持续演进](05-Java多模块落地与持续演进.md) | 结合 cb-common/聊天应用：生成、评审、提交、CI、嵌套拆分、季度复审 | 30 分钟 |
| 6 | [06-常见问题与动手练习](06-常见问题与动手练习.md) | “不生效”排查、递进练习、提交前自检 | 按需 |
| 7 | [07-AGENTS、Agent 与 Subagent 的关系](07-AGENTS-Agent-Subagent关系.md) | 分清规则文件、主 Agent、子代理三层，理解委派与上下文隔离、何时用哪个落点 | 15 分钟 |

**配套资产（不是正文，拿来即用）**

| 资产 | 作用 |
|---|---|
| [速查卡.md](速查卡.md) | 30 秒决策树、最小 5 条、多工具入口、症状排查、提交前 30 秒 |
| [术语表.md](术语表.md) | 指令文件/工程能力术语 + 2026-12 版本核实表与复核触发条件 |
| [examples/](examples/README.md) | 三套**已填好**的脱敏样例：单模块、聚合多模块根、嵌套子模块 |
| [scripts/check-agents.ps1](scripts/check-agents.ps1) | 体检：占位符、本地断链、疑似路径、缺构建/测试章节；`-Strict` 供 CI |
| [templates/AGENTS.minimal.java.md](templates/AGENTS.minimal.java.md) | 空白占位骨架（与 examples 的“填好样例”区分） |
| [参考资料/资料索引.md](参考资料/资料索引.md) | 官方来源、本机克隆、脚本与模板精确位置 |

> 已经有能跑的 `AGENTS.md`、只想解决“多工具同步/不生效/评审”，直接跳 [04](04-多工具适配与单一事实源.md)、[06](06-常见问题与动手练习.md) 和 [速查卡](速查卡.md)。

---

## 本专题目录

```text
31-AGENTS专题/
├── README.md                         # 你正在看的学习入口（双路径）
├── 速查卡.md                          # 30 秒决策/症状/提交前检查
├── 术语表.md                          # 术语 + 版本核实表
├── 01-从零认识AGENTS.md.md
├── 02-文件放哪-层级与加载机制.md
├── 03-怎么写好一份AGENTS.md.md
├── 04-多工具适配与单一事实源.md
├── 05-Java多模块落地与持续演进.md
├── 06-常见问题与动手练习.md
├── 07-AGENTS-Agent-Subagent关系.md     # 规则文件 / 主 Agent / Subagent 三层辨析
├── 概念详解/                          # 三篇原理+Mermaid+最佳实践（01 AGENTS/02 Agent/03 Subagent）
│   ├── README.md
│   ├── 01-AGENTS.md概念原理与最佳实践.md
│   ├── 02-Agent运行时原理与最佳实践.md
│   └── 03-Subagent编排隔离与最佳实践.md
├── examples/                          # 填好的脱敏样例（区别于 templates）
│   ├── README.md
│   ├── 01-single-module/AGENTS.md
│   ├── 02-maven-multimodule/AGENTS.md
│   └── 03-nested/
│       ├── AGENTS.md
│       └── acme-starter-websocket/AGENTS.md
├── scripts/
│   └── check-agents.ps1               # 内容体检（占位/断链/章节）
├── templates/
│   └── AGENTS.minimal.java.md         # 极简空白骨架
└── 参考资料/
    ├── 资料索引.md
    ├── Technical_Charter.pdf
    └── agents-md-LICENSE
```

---

## 与库内已有产物的关系（不重复造轮子）

本专题是**教学与索引层**；下列是可直接使用的**执行层**，专题引用而非复制全文：

| 已有产物 | 作用 | 位置 |
|---|---|---|
| Java/Spring Boot 完整模板 | JDK21 + Spring Boot 4 + Maven 多模块的完整条款（构建/分层/异常/日志/事务/AI 守则） | [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md) |
| 三工具共享方案 | 工具矩阵、`@import`/硬链/同步脚本、全局分工、落地 6 步（**命令与本机路径权威**） | [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md) |
| 同步脚本 | 从根 `AGENTS.md` 生成 Copilot/Junie/Cursor/CLAUDE 入口，`-Check` 校验**副本漂移** | [`../30-模板与落地/sync-ai-rules.ps1`](../30-模板与落地/sync-ai-rules.ps1) |
| opencode 配置与体检 | V1/V2 配置模板、`opencode-doctor.ps1`、`/init` 与规则加载 | [`../02-opencode/`](../02-opencode/README.md) |
| 官方网站源码 | agents.md 官网 + 技术章程 PDF（本地克隆） | [`../01-通用规范/AI协作规范/agents-md/`](../01-通用规范/AI协作规范/agents-md/) |
| 可复用规则/技能 | awesome-copilot 的 `create-agentsmd` 等技能与 instructions 示例 | [`../01-通用规范/AI协作规范/awesome-copilot/`](../01-通用规范/AI协作规范/awesome-copilot/) |

> **两个脚本分工**：`check-agents.ps1` 检查**单个 AGENTS.md 的内容质量**（占位、断链、缺章节）；`sync-ai-rules.ps1 -Check` 检查**多工具生成副本是否与根源漂移**。两者互补，不互相替代。

---

## 学习方式建议

1. **边读边练**：每个概念都在 [06 的练习](06-常见问题与动手练习.md) 里有对应操作。
2. **先小后全**：先写 1 页能跑的构建/测试命令，再补架构边界；不要一上来抄 300 行模板。
3. **让 AI 生成、人工评审**：`/init` 能出初稿，但必须逐条核对命令、删除幻觉与过时规则。
4. **提交 Git + CI 校验**：`AGENTS.md` 是团队资产，和代码一起 review；内容体检与副本漂移校验都接入提交前/CI。

---

## 权威来源

- 官方站点：<https://agents.md/>；官方仓库：<https://github.com/agentsmd/agents.md>；治理：Agentic AI Foundation（<https://aaif.io/>）。
- GitHub 官方经验文：[How to write a great AGENTS.md](https://github.blog/ai-and-ml/github-copilot/how-to-write-a-great-agents-md-lessons-from-over-2500-repositories/)。
- 完整索引（各工具官方文档、本机克隆、许可证、版本核实）见 [参考资料/资料索引.md](参考资料/资料索引.md) 与 [`术语表.md`](术语表.md)。
