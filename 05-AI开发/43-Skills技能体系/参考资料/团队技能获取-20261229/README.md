# 团队截图公开技能获取归档（2026-12-29）

> 来源：`团队内部实践（仅本地留存）/05-团队Skills获取清单.md` 的 B 档“公开可获取”项。
> 用途：把本次能从公网核验并下载的技能**离线归档**，便于阅读、审计与后续安装；**不等于已安装，也不等于团队原始版本**。
> 下载方式：`git clone --depth 1`（含 `.git` 版本锚点）。克隆子目录已被根 `.gitignore` 的 `团队技能获取-20261229/*/` 忽略，本 README 是原创索引、可入库。
> 安全状态：**仅克隆与阅读，未执行任何脚本/hooks，未全局安装 CLI，未配置凭据。**

## 1. 归档总览

| 技能（截图名） | 状态 | 本地目录 | 版本锚点 | 技能入口 | 许可 / 依赖 |
|---|---|---|---|---|---|
| `graphify` | ✅ 已下载 | `Graphify-Labs-graphify/` | `1ecd1cd`（2026-12-29 浅克隆） | `skills/graphify/SKILL.md`（另有旧路径 `graphify/skill.md`） | 仓库许可以 `LICENSE` 为准；运行需 Graphify CLI/图谱产物，详见 `41-Graphify代码图谱` |
| `agent-browser` | ⚠️ 已下载第三方镜像，来源有变更 | `mitchdowd-skills/` | `d48f4e0` | `agent-browser/SKILL.md` | 镜像许可以该仓 `LICENSE` 为准（社区版）；运行需 `agent-browser` CLI（`npm i -g agent-browser`）并执行 `agent-browser install` 下载 Chrome；`allowed-tools` 限定 `agent-browser`/`npx agent-browser` |
| `html-to-markdown` | ✅ 已下载（多语言大仓） | `xberg-io-html-to-markdown/` | `b7b0b4f` | 标准技能在顶层 `skills/`：`html-to-markdown`、`html-to-markdown-converting-html`、`...-extracting-metadata`、`...-extracting-tables`、`...-fetching-and-converting-urls`、`...-using-the-mcp-server` | MIT（根 `LICENSE`）；CLI 为 Rust 二进制，也提供 npm/各语言绑定；正式使用建议 `npx skills add xberg-io/html-to-markdown` 或 npm 插件，无需构建整个多语言仓 |
| `karpathy-llm-wiki` | ✅ 已下载一个公开实现 | `AnalystTom-skillupgrade/` | `5e97b60` | `llm-wiki/SKILL.md`（v2.1.0） | MIT（frontmatter 标注，作者 Hermes Agent）；纯 Markdown 工作流，基于 Karpathy LLM Wiki 模式，无重运行时依赖 |
| `create-agents-md` | ❌ 未取到 | `create-agents-md/`（空，仅占位） | — | — | 上游 `github/awesome-copilot` 默认分支 `main` 仍在，但 `prompts/create-agentsmd.prompt.md` 经 GitHub API 与 raw 均返回 404/超时，疑似目录重组或改名；它原本是 **prompt 模板而非 SKILL.md 技能** |
| `grill-me` | ✅ 本机已有，未重复下载 | `../mattpocock-skills-main/skills/productivity/grill-me/` | mattpocock 快照 | `SKILL.md` | 见 mattpocock 说明 |
| `grilling` | ✅ 本机已有，未重复下载 | `../mattpocock-skills-main/skills/productivity/grilling/` | mattpocock 快照 | `SKILL.md` | 同上 |

> 目录体积：`Graphify-Labs-graphify` 约 48 MB / 1501 个文件；`xberg-io-html-to-markdown` 约 8420 个文件（含 Rust/多语言绑定、测试与构建文件）；`AnalystTom-skillupgrade` 与 `mitchdowd-skills` 很小。仅阅读技能本身时，优先看表中入口路径，不必通读整仓。

## 2. 与团队版本的差异（务必注意）

1. **`agent-browser` 不是已确认的团队源。** SkillMD 聚合页标注的原始仓库 `stars-end/agent-skills` 本次访问已 404；当前下载的是 `mitchdowd/skills` 镜像。另有 Sentry 组织认证的 `getsentry/junior`（Apache-2.0，内含 `agent-browser`）可作为更权威的对照。截图里的团队版本是否同源、是否改过 `allowed-tools`/安装脚本，仍需向分享者确认。
2. **`karpathy-llm-wiki` 是模式的第三方实现，不是团队同名封装。** 公开实现众多（`AnalystTom/skillupgrade`、`Ar9av/obsidian-wiki`、`llm-wiki-compiler` 等），团队可能在其上加了内部目录规范或与本库知识库/`knowledge-poster` 对接。
3. **`create-agents-md` 没有取得技能文件。** 即使重新找到，公开版也是生成 `AGENTS.md` 的 prompt；本库已有 [`31-AGENTS专题`](../../31-AGENTS专题/README.md) 与 `30` 相关模板可直接使用，不依赖该文件。
4. 以下分类**不在本次下载范围**，因为公网无确定同名源或依赖内网：
   - 🔒 内部/自定义 6 个：`internal-skill-flow-investigation`、`internal-skill-jvm-tuning`、`common-devops-sonarqube`、`common-devops-sonatypeiq`、`jira-confluence-tools`、`service-log`；
   - ❓ 待确认 10 个：`code-comments-and-logging`、`http-exchange`、`java-test-pyramid`、`merge-risk`、`mongodb-tuning`、`production-issue-fix`、`redis-tuning`、`show-me`、`spring-integration-tests`、`spring-web-container-tuning`。
   - 完整判断与索取话术见 [`../../团队内部实践（仅本地留存）/05-团队Skills获取清单.md`](../../团队内部实践（仅本地留存）/05-团队Skills获取清单.md)。

## 3. 安装与审计建议

- **先审计再安装**：检查 `SKILL.md` 的 `allowed-tools`、`scripts/`、`hooks`、`postinstall`、网络请求、文件读写范围与是否读取密钥；`agent-browser` 会驱动真实 Chrome，`html-to-markdown` 仓含大量构建脚本，只应使用官方 skills/插件入口，不要在文档库根执行其构建脚本。
- **安装位置**：
  - 全局/用户级：复制技能目录到 `~/.agents/skills` 或 `~/.config/opencode/skills`（按目标 Agent）；
  - 项目级：在**真实 Java 工程根**用 `npx skills add <owner>/<repo> --skill <name>`，不要在 `05-AI开发` 文档库根做项目级安装。
- **隔离试用**：先在独立测试仓库或独立 Agent profile 试装，确认命令、权限与网络行为后再推广。
- 安装后在 `43` 的逐个说明文档中记录：实际安装版本、CLI 版本、权限、启用的 Agent、回滚方式。

## 4. 后续可做

1. 网络恢复后重新定位 `create-agentsmd`（在 `github/awesome-copilot` 仓库内搜索 `create-agentsmd`，或用 `npx skills find create-agents`），并把文件放入 `create-agents-md/`；该目录已被忽略，第三方原文不入库。
2. 向分享者索取团队原始技能包（尤其 `agent-browser`、`karpathy-llm-wiki` 与 C/D 档），拿到后在本分组新建 `team-<name>/` 或 `43/参考资料/团队技能/` 并逐技能写说明。
3. 若确认 `show-me` 即 pstack 的 `show-me-your-work`，直接复用 `pstack-skills-main` 快照，无需另下载。
4. 本次改动（`.gitignore`、`资料来源.md`、`50/05` 清单、本 README）均**未提交 git**；需要提交时按既有习惯先核对 `git status` 与 `git diff`，再经确认分组 commit。
