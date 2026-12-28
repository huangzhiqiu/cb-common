# 43-Agent Skills 技能体系（SKILL.md / skills CLI / mattpocock）

> 建立于 2026-12-28。面向 **opencode / VS Code / IDEA × Java**，讲清楚 Agent Skill 是什么、怎么编写与安装、第三方技能（含 Matt Pocock 的 `mattpocock/skills`）如何安全落地。
>
> 配套文档：
> - 编写自己的技能：[`编写自定义Skill.md`](编写自定义Skill.md)
> - **mattpocock 全部 47 个技能逐个说明**（用途、触发方式、选型速查、Java 落地建议）：[`mattpocock技能逐个说明.md`](mattpocock技能逐个说明.md)
> - 资料来源与本次下载记录：[`参考资料/资料来源.md`](参考资料/资料来源.md)
> - 离线快照（第三方 npm 打包，非官方 git 源）：[`参考资料/mattpocock-skills-1.3.0/`](参考资料/mattpocock-skills-1.3.0/)
>
> 与本库的关系：项目级常驻规则看 [`31-AGENTS专题`](../31-AGENTS专题/README.md)；跨仓共享技能的中枢看 [`40-HomeRepo家仓库模式`](../40-HomeRepo家仓库模式/README.md)；多 Agent 并行隔离看 [`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)。

---

## 1. 一句话

**Skill（技能）是一个自包含的能力包**：通常是一个文件夹，核心是带 YAML frontmatter 的 `SKILL.md`，外加按需加载的参考文档、脚本、模板和资源。Agent 在任务匹配时自动加载它的指令与脚本，把“反复讲的一套流程/规范/工具用法”沉淀成可复用、可版本化、可分发给团队的资产。

它和 `AGENTS.md` 不是替代关系：

- `AGENTS.md` 是**常驻的项目规则与事实源**（每次会话都在上下文里）；
- Skill 是**按需触发的流程与工具包**（平时只加载名称和描述，命中时才读正文与资源）。

---

## 2. 三层渐进式披露（Progressive Disclosure）

Agent Skills 的核心设计是“用多少加载多少”，避免把所有细节塞进系统提示：

```mermaid
flowchart TD
    L1["第 1 层：name + description<br/>启动时常驻（用于匹配触发）"] -->|任务命中| L2["第 2 层：SKILL.md 正文<br/>触发后完整加载（建议 &lt; 500 行）"]
    L2 -->|需要细节时按引用读取| L3["第 3 层：references / scripts / assets / examples<br/>仅在具体步骤用到时加载或执行"]
```

- 第 1 层元数据（`name`、`description`）在会话启动时就进入系统提示，是 Agent 判断“该不该用这个技能”的依据。
- 第 2 层是 `SKILL.md` 的指令正文；接近/超过 500 行时应拆分到独立文件。
- 第 3 层是被正文引用的长文档、可执行脚本、模板、图片等，按需读取或运行。

典型目录：

```text
my-skill/
├── SKILL.md            # 必需：frontmatter + 指令
├── references/          # 按需加载的详细文档（如 BOM 升级顺序、API 说明）
│   └── bom-upgrade.md
├── scripts/            # 可执行脚本（不是被读入上下文，而是被运行）
│   └── check-enforcer.ps1
├── assets/             # 模板、配置、图片等静态资源
└── examples/           # 输入输出示例
```

---

## 3. Skill 与相邻概念的区别

| 概念 | 触发方式 | 内容形态 | 典型用途 |
|---|---|---|---|
| `AGENTS.md` / `CLAUDE.md` | 会话启动自动加载 | 项目规则、命令、架构事实 | 编码规范、构建/测试命令、模块边界 |
| **Skill** | 模型按 `description` 自动触发，或用户显式调用 | 自包含目录（指令+脚本+资源） | TDD 流程、代码评审、发布检查、领域建模、专用工具用法 |
| Slash Command（斜杠命令） | 用户显式输入 `/xxx` | 通常是单个提示模板 | `/commit`、`/review` 等固定操作 |
| Plugin（插件） | 安装/订阅后加载 | 打包分发机制，可含 skills、commands、hooks、agents | 把一整套能力作为可更新的包分发（如 Claude Code plugin） |
| MCP Server | 工具调用时连接 | 外部工具/数据服务（协议） | 数据库、浏览器、GitHub、文件系统等工具接入 |

> 一个 Skill 可以调用脚本（`scripts/`），但它本身不是 MCP 工具；MCP 解决“连接外部系统/提供新工具”，Skill 解决“告诉 Agent 在某类任务上按什么流程、用什么脚本和参考资料来做”。

---

## 4. `skills` CLI：发现、安装、更新技能

`npx skills` 对应开源项目 **vercel-labs/skills**（npm 包名 `skills`，本机实测 `1.12.2`，要求 Node ≥ 22.20；本机 Node v22.23.2 满足）。它是 Agent Skills 的包管理器，支持从 GitHub 仓库、URL、本地目录安装到各 Agent。

### 4.1 常用命令

```powershell
# 交互安装（会让你选技能与目标 Agent）
npx skills add mattpocock/skills

# 只列举仓库里有哪些技能，不安装
npx skills add mattpocock/skills --list

# 非交互：安装全部技能到指定 Agent（-y 跳过确认；-a '*' 表示所有检测到的 Agent）
npx skills add mattpocock/skills --all -y -a '*'

# 只装某几个技能
npx skills add mattpocock/skills --skill tdd --skill code-review -y

# 全局（用户级，跨项目）；不加 -g 时默认装到当前项目
npx skills add mattpocock/skills -g -a claude-code -y

# 搜索 / 已装列表 / 更新 / 移除 / 初始化脚手架
npx skills find typescript
npx skills list
npx skills update
npx skills remove <skill>
npx skills init my-skill
```

其他子命令：`install`（按 `skills-lock.json` 恢复）、`sync`（同步 npm 依赖里的技能）、`use`（不落地临时运行某个技能）、`check`（检查更新与本地改动）。

### 4.2 安装到哪里、做了什么

- 安装器会克隆源仓库、扫描其中的 `SKILL.md`，然后把**每个技能的整个文件夹**（含 `scripts/`、`references/`、`assets/`）复制到目标 Agent 的技能目录，例如：
  - Claude Code：`~/.claude/skills/<skill>/`
  - opencode：`~/.config/opencode/skills/<skill>/`（本机该目录已存在）
  - 通用 `.agents`：`~/.agents/skills/<skill>/`（本机该目录已存在）
- 项目级安装会在当前项目生成 `skills-lock.json` 等锁定信息；不同 Agent 的目录约定可能不同，以安装器实际输出为准。
- 因为是“复制成普通文件”，项目级技能可被你修改、随 Git 版本化；`npx skills update` 可拉取上游更新。Claude Code 插件方式则是托管只读、自动更新（见 §6）。

> 建议：**不要在文档参考库 `05-AI开发` 根目录直接做项目级安装**，否则会在这个非 Java 应用的文档仓里生成 lock 与 Agent 目录。需要全局可用用 `-g`，需要项目级请在真实 Java 工程根执行。

---

## 5. 第三方技能的安全边界

Skill 不只是 Markdown：它可以携带 `scripts/`、hooks、安装脚本，Agent 触发后可能执行其中命令，并可能请求额外工具权限。安装第三方技能前应：

1. **先看来源与版本**：优先官方仓库、固定到 commit/tag；避免只跟踪可变的 `main`。
2. **审计可执行内容**：检查 `scripts/`、`.husky/`、`sync-*.ps1/sh`、`postinstall` 等，确认没有外传密钥、下载执行未知程序、写系统目录等行为。
3. **最小化安装**：用 `--skill` 只装需要的；`-a` 指定真正使用的 Agent，不盲目 `'*'` 装到所有工具。
4. **权限最小化**：对 `allowed-tools`、网络访问、文件写权限保持审慎；技能运行时的审批/沙箱设置仍由 Agent 本身控制（参见 [`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md) 关于“worktree 不隔离权限”的说明）。
5. **密钥不入技能**：技能模板和脚本不得硬编码 token、`.env` 内容；技能不应读取并回传密钥。

---

## 6. Matt Pocock 的 `mattpocock/skills`

这是 Matt Pocock 公开的“真实工程”技能集（标语 *Skills For Real Engineers*），面向 Claude Code、Codex 等通用 Agent，强调小而可组合、可改造、不绑定特定模型。

### 6.1 两种安装哲学（官方 README）

- **Claude Code 插件（托管、只读、自动更新）**：

  ```bash
  claude plugins install mattpocock-skills
  # 或在会话内：/plugin install mattpocock-skills
  ```

- **复制可编辑文件到项目（skills.sh / `npx skills`，可自行修改、手动更新）**：

  ```bash
  npx skills@latest add mattpocock/skills
  ```

  官方建议交互安装时**确保选中 `setup-matt-pocock-skills`**。安装后在每个仓库运行一次 `/setup-matt-pocock-skills`，配置 issue 跟踪器（GitHub/Linear/本地文件）、triage 标签、文档保存位置。

> 两种方式**不要同时装**：插件与可编辑副本会让每个技能出现两份。

### 6.2 技能分类（官方 README 的 Reference 节选）

技能按“谁能调用”分为 **User-invoked（用户显式 `/命令` 触发，负责编排）** 与 **Model-invoked（模型可自动触发，承载可复用纪律）**；用户技能可以调用模型技能，但不能互相调用。

**工程类（Engineering）**

- 用户触发：`ask-matt`（技能路由）、`grill-with-docs`（追问对齐并沉淀 `CONTEXT.md`/ADR）、`triage`（issue 状态机分流）、`improve-codebase-architecture`（架构深化机会扫描）、`setup-matt-pocock-skills`（每仓初始化）、`to-spec`（对话转 spec）、`to-tickets`（拆成带阻塞边的工单）、`implement`（按 spec/tickets 驱动 TDD 并以 code-review 收尾）、`wayfinder`（超大工作的共享决策地图）。
- 模型触发：`prototype`、`precision-prototype`、`diagnosing-bugs`、`research`、`tdd`（红绿重构、垂直切片）、`domain-modeling`（术语表/领域模型/ADR）、`codebase-design`（深模块设计）、`code-review`（Standards + Spec 双轴、并行子代理）、`resolving-merge-conflicts`、`commit-and-push`。

**效率类（Productivity）**

- 用户触发：`grill-me`、`handoff`（会话交接压缩）、`teach`（跨会话教学）、`writing-great-skills`（编写技能的方法论）。
- 模型触发：`grilling`（追问循环的可复用内核）。

> 快照实际包含 **47 个技能目录**（含 README 参考章节之外的历史/附加技能，如 `qa`、`request-refactor-plan`、`setup-pre-commit`、`git-guardrails-claude-code`、`obsidian-vault`、`writing-*` 等）。完整清单与每个技能的 `SKILL.md` 见解压目录 [`参考资料/mattpocock-skills-1.3.0/mattpocock-skills/`](参考资料/mattpocock-skills-1.3.0/)。

### 6.3 与本库 Java 工作流的结合点

- `grill-with-docs` / `domain-modeling`：在大需求前对齐，并把领域术语沉淀到 `CONTEXT.md`/`GLOSSARY.md`/ADR，和本库 `40-HomeRepo` 的共享术语、`31-AGENTS` 规则互补。
- `tdd`、`code-review`：对应本库 `团队内部实践（仅本地留存）` 的 TDD 反馈环与 Subagent 评审；Java 侧把测试命令替换为 `.\mvnw.cmd -pl <module> test`。
- `implement` + `wayfinder`：适合跨多模块/多仓的大改造；配合 `42-GitWorktree` 一任务一 worktree、`40-HomeRepo` 跨仓指针。
- `commit-and-push`、`resolving-merge-conflicts`：注意本库外层 Git 有大量无关脏改动，**不应让技能自动 `push` 或 `git add -A`**；需在 AGENTS.md/技能约束中限定只提交当前模块。

---

## 7. 本机实际下载情况（2026-12-28）

- Node/npm 满足：Node `v22.23.2`、npm `10.9.8`；`skills` CLI `1.12.2`。
- 执行 `npx skills@latest add mattpocock/skills --list` 时，克隆 GitHub 失败：

  ```text
  [SKILLS_GIT_CLONE_FAILED] Failed to clone https://github.com/mattpocock/skills.git
  error: RPC failed; curl 56 Recv failure: Connection was reset
  ```

  本机未配置 git/HTTP 代理，GitHub 直连超时；失败发生在克隆阶段，**没有写入技能文件或 `skills-lock.json`**（已核对外层项目根无残留）。

- 作为离线兜底，从**可达的 npm 源**下载了第三方打包：`mattpocock-skills@1.3.0`（379 个文件，约 787 KB，已解压）。
  - ⚠️ 该包 npm maintainer 为 `aanhnguyen`（非 Matt Pocock 本人），是**第三方镜像打包**，内容与官方 README 描述一致但未经官方签名/校验；仅用于离线阅读与审计，**不要在未审查前执行其中脚本或作为正式安装**。
  - 官方源仍是 `https://github.com/mattpocock/skills`；网络恢复或配置代理后，用 §4/§6 的命令安装。

---

## 8. 团队共享与版本化

- 团队技能建议放进 HomeRepo 的 `skills/` 或独立技能仓，随 Git 版本化、走 PR 评审；项目级技能放各仓 `.agents/skills/`、`.opencode/skills/` 等对应目录（具体以工具为准），并在 `AGENTS.md` 中说明触发方式与权限边界。
- 技能与规则的分工：**必须每次生效的硬约束（Java 版本、测试命令、提交规范、禁止 `git add -A`）放 `AGENTS.md`；可按需调用的流程、脚本、模板放 Skill。**
- 编写规范、frontmatter 校验与 Java 示例见 [`编写自定义Skill.md`](编写自定义Skill.md)。

---

## 9. 参考

- Anthropic：[Agent Skills 概览](https://platform.claude.com/docs/en/agents-and-tools/agent-skills/overview)、[Skill authoring best practices](https://docs.anthropic.com/en/docs/agents-and-tools/agent-skills/best-practices)、[工程博客](https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills)
- `skills` CLI：<https://www.npmjs.com/package/skills>、<https://github.com/vercel-labs/skills>
- Matt Pocock：<https://github.com/mattpocock/skills>、[skills.sh 页面](https://skills.sh/mattpocock/skills)
- 完整来源、下载校验和与记录见 [`参考资料/资料来源.md`](参考资料/资料来源.md)。
