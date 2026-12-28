# 02 · opencode 独立规范（终端 / 桌面 AI 编码 Agent）

> opencode 是开源（MIT）、模型无关的 AI 编码 Agent：能读改文件、执行 shell、跑测试并自我验证，提供终端 TUI、桌面端与 SDK。仓库已由 `sst/opencode` 迁至 `anomalyco/opencode`（旧地址自动跳转）。它与 VS Code/IDEA 不冲突：opencode 负责“自主多步执行”，IDE 负责编码/调试/重构，三者共享同一份 `AGENTS.md`。

> ## ⚠️ 先看版本：你本机是 OpenCode **V1（1.19.3）**，而主仓 HEAD 与新收录教程都已面向 **V2**
>
> 2026-12-25 用 `opencode --version` 与 `opencode debug config` 实测确认：
>
> - 本机 scoop 安装的 **opencode 1.19.3 自报为 OpenCode V1**（`debug config` 顶层是 V1 的单数键 `agent / mode / plugin / command`）；`Get-Command opencode -All` 显示 PATH 中**仅有 scoop shim 一个来源**。
> - 克隆的主仓最新中文文档讲的是下一代 **OpenCode 2（V2）**，字段有破坏性变化（如复数 `permissions[]`、`agents{}`、`mcp.servers{}`、`compaction.keep`）。
> - **V2 原生字段会让 V1 直接校验失败**：`Error: Configuration is invalid ... V2 permissions are not supported by OpenCode V1. Use V1 "permission" rules or run opencode2.`（本库 V2 模板已在本机复现该“版本保护”报错，属预期）。
> - 但 **V2 向后兼容读取 V1 配置**（启动时在内存规范化，不改源文件）。因此本库默认模板采用 **V1 兼容写法**，在你当前 1.19.3 立即可用、将来到 V2 也能读；另存一份 V2 原生模板备用（已按教程 v2.6.7 `config-ref` 核对）。
> - 权威迁移对照见本地 [`opencode/services/site/src/docs/content/zh/migrate-v1.mdx`](opencode/services/site/src/docs/content/zh/migrate-v1.mdx)。
> - 📚 **系统中文实战教程已整仓收录**：[`learn-opencode/`](learn-opencode/)（在线 <https://learnopencode.com/>，对齐 v2.6.7，CC BY-NC-SA 4.0）。**先读这份 [`learnopencode教程导读与版本适配.md`](learnopencode教程导读与版本适配.md)**：含章节地图、V1/V2 适用矩阵、scoop 升级三通道、VS Code/IDEA 集成与学习路线。
> - 🩺 升级前后可跑只读体检脚本 [`../30-模板与落地/opencode/opencode-doctor.ps1`](../30-模板与落地/opencode/opencode-doctor.ps1)（系统 PowerShell 5.1 实测通过；默认不联网、不修改、不升级，`-Deep` 才跑带超时的 list/status 自检）。
> - 🖼️ 本地直接打开教程 md 出现裂图，多为 VitePress 根绝对路径 `/images/`（实际文件在 `docs/public/images`）所致，并非缺图。运行 [`fix-learnopencode-image-paths.ps1`](fix-learnopencode-image-paths.ps1) 可改成相对路径（已对当前克隆执行：175 篇 / 366 处；支持 dry-run 与 `-Revert`，详见[导读 §7.1](learnopencode教程导读与版本适配.md)）。注意 `plan-build-demo.gif` 与 6 个 `writer-*-demo.gif` 线上本就 404，属于上游未发布的演示动图。

---

## 0. 本机现状与版本选择（2026-12-25 实测，非通用教程）

| 项 | 实测值 / 结论 |
|---|---|
| 命令来源 | `C:\Users\Administrator\scoop\shims\opencode.exe` → `scoop\apps\opencode\current\opencode.exe`（单文件约 172.6 MB）；`Get-Command opencode -All` 仅此一个来源 |
| 已装版本 | `opencode --version` = **1.19.3**；`scoop\apps\opencode\` 下还并存 `1.18.18`，`current` 指向 1.19.3 |
| `opencode2` 命令 | **不存在**；当前只有 `opencode` 一个命令（V1/V2 默认不并存） |
| 子命令可用性 | 本机 V1.19.3 的 `acp / service / plugin / mcp / session / models / debug / upgrade` 之 `--help` 均 exit 0（命令存在；但 V1 与 V2 的参数/内部行为可能不同，以本机 `opencode <cmd> --help` 为准） |
| 全局配置目录 | `C:\Users\Administrator\.config\opencode\`：`opencode.jsonc`（基本为空，仅 `$schema`）、`package.json` 依赖 `@opencode-ai/plugin: 1.18.18`、另有 `node_modules\ skill\ memory\` |
| 数据目录 | `C:\Users\Administrator\.local\share\opencode\opencode.db`（实测 **308.5 MiB / 约 316 MB**，含 `-wal/-shm`，说明你已实际使用，**升级/卸载前先备份，勿删**）；日志在同目录 `log\` |
| 其他路径 | `opencode debug paths`：data `~\.local\share\opencode`、config `~\.config\opencode`、cache/bin `~\.cache\opencode`、state `~\.local\state\opencode`、tmp `%TEMP%\opencode` |
| 配置校验命令 | **`opencode debug config`**：在含 `opencode.json(c)` 的目录运行，`exit 0` 才是有效配置；排障第一命令（doctor 脚本会自动执行并解读报错） |

**两条路线，按需选择（不要在未备份时贸然 `--major`）：**

1. **留守 V1 1.19.3（当前推荐）**：稳定、与已装的 `@opencode-ai/plugin` 及 IDEA 的 OpenCode_UI 插件兼容；直接使用本库默认的 V1 模板 [`../30-模板与落地/opencode/opencode.jsonc`](../30-模板与落地/opencode/opencode.jsonc)（已在英文/中文路径与模板目录多次 `debug config` 实测 `exit 0`）。小版本更新用 `scoop update opencode`。
2. **升级到 OpenCode 2（V2）**：官方大版本命令为 `opencode upgrade --major`（帮助原文：“upgrade to OpenCode 2 and remove OpenCode 1”）。**但要特别注意 scoop 通道**：据 learnopencode 迁移指南（对齐 v2.6.6），`--major` 的自动迁移/回滚覆盖 npm/pnpm/bun/yarn/Homebrew，而 **scoop / choco 被标注为“❌ 需手动”**；且 scoop 的 `extras/opencode` 是**社区维护源、版本可能落后官方 V2**。因此本机不要指望 `-m scoop` 一键跨大版本，三条手动通道（先 `scoop update opencode` 看源是否已有 2.x / npm 安装 `@opencode/cli` / 官方 v2 脚本）、PATH 冲突排查、备份与升级后 3 分钟自检，**完整步骤见 [教程导读 §5](learnopencode教程导读与版本适配.md)**。其他通用注意：
   - V1/V2 **共用 `opencode` 命令且默认不并存**，V2 会移除 V1 二进制；
   - **插件 API 有破坏性变更**（V2 插件服务端导出契约、`@opencode/ai` 入口拆分等），V1 插件需迁移（见 `migrate-v1.mdx` 插件章节与教程 [`5-advanced/12a-plugins-basics.md`](learn-opencode/docs/5-advanced/12a-plugins-basics.md)），IDEA OpenCode_UI 等外围集成的兼容性需自行确认；
   - 升级前备份 `~\.config\opencode\`（配置/技能/记忆）与 `~\.local\share\opencode\opencode.db`（会话/凭据数据，约 309 MiB）；可直接跑 doctor 生成带时间戳的备份命令；
   - 升级后可继续沿用 V1 格式配置（V2 兼容读取），或换用本库 [`../30-模板与落地/opencode/opencode.v2.jsonc`](../30-模板与落地/opencode/opencode.v2.jsonc) 的 V2 原生写法，再用 `opencode debug config` 验证。

---

## 1. 本目录参考仓库

| 本地目录 | 来源 | 内容与优先入口 |
|---|---|---|
| `opencode/` | [anomalyco/opencode](https://github.com/anomalyco/opencode) | 主仓（浅克隆，约 427 MB，含源码与**完整中英文档**）。普通使用者**不必读源码**，重点看：① `README.zh.md`；② `AGENTS.md`（大型真实项目指令范例）；③ `.opencode/`（官方自举配置：`opencode.jsonc`、`command/`、`agent/`、`skills/`、`tool/`、`plugins/`、`themes/`，主仓保留 V1 时代的单数目录名，V2 仍扫描）；④ 本地中文文档 `opencode/services/site/src/docs/content/zh/` |
| `awesome-opencode/` | [awesome-opencode/awesome-opencode](https://github.com/awesome-opencode/awesome-opencode) | 社区插件/Agent/技能/主题精选。看 `README.md`、`data/*.yaml`（agent/plugin/project/resource 等 schema 与实例）、`templates/README.template.md`、`docs/schema-design.md` |
| `learn-opencode/` | [vbgate/learn-opencode](https://github.com/vbgate/learn-opencode) | 《OpenCode 中文实战课》社区教程整仓浅克隆（**CC BY-NC-SA 4.0**，约 62 MB，中英 534 篇 md，HEAD `703ee1b`，对齐 v2.6.7，2026-12-25 归档）。**不要在 534 篇里盲翻，先读** [`learnopencode教程导读与版本适配.md`](learnopencode教程导读与版本适配.md)；原文在 `learn-opencode/docs/`。该目录已被外层 `.gitignore` 第 88 行忽略、不随外层仓库分发 |

### 1.1 本地中文文档地图（`opencode/services/site/src/docs/content/zh/`）

- 入门：`index.mdx`、`cli/index.mdx`、`cli/tui.mdx`、`cli/commands.mdx`（斜杠命令）、`cli/keybinds.mdx`（快捷键）、`cli/config.mdx`、`cli/providers.mdx`、`cli/plugins.mdx`
- 核心配置：`config.mdx`（配置位置/优先级/全部字段）、`instructions.mdx`（AGENTS.md 加载与 `instructions`）、`agents.mdx`、`commands.mdx`、`skills.mdx`、`permissions.mdx`、`policies.mdx`、`mcp-servers.mdx`、`models.mdx`、`providers.mdx`、`formatters.mdx`、`tools.mdx`、`references.mdx`、`snapshots.mdx`、`compaction.mdx`、`troubleshooting.mdx`、**`migrate-v1.mdx`（V1→V2 字段对照，版本问题先读它）**

### 1.2 系统中文教程 learnopencode（社区，对齐 V2.6.7）

整仓克隆在 `learn-opencode/`，但**先读导读** [`learnopencode教程导读与版本适配.md`](learnopencode教程导读与版本适配.md)，它把 534 篇原文压缩成可执行索引：

- **5 阶段 + 附录章节地图**（起步 / 日常 / 工作流 / 程序员 B1–B6 实战 / 进阶定制 / 附录速查），每条都是克隆内可点击的相对链接 + 在线 URL；
- **V1.19.3 × V2.6.7 适用矩阵**：哪些现在就能用（TUI、`@` 引用、AGENTS、Plan/Build、会话、Git），哪些是 V2 专属（`/goal`、`/automation`、新桌面端、MCP 连接池、新插件契约等）；
- 对本库的增量补强：AGENTS 加载顺序与 `/init` 整合、Plan→Build 闭环与 `!命令`/`/undo`、VS Code 官方扩展 `sst-dev.opencode`（`@文件#行号` 语法）、JetBrains 走 ACP（`opencode acp`，GUI 需绝对路径）；
- **Scoop 升级专题**：社区源可能滞后、scoop/choco 不支持 `--major` 自动迁移、三条手动升级通道、备份命令与升级后 3 分钟自检。

> ⚖️ 该教程为 **CC BY-NC-SA 4.0**（署名-非商业-相同方式共享），与主仓/awesome 的 MIT/Apache 不同；导读是自己的话转述与索引，未大段复制原文，第三方克隆目录不提交 Git。

---

## 2. 安装与认证（Windows / PowerShell）

**本机已通过 scoop 装好 V1 1.19.3，通常无需重装。** 以下供换机/重装参考：

```powershell
# 方式一（本机现状）：scoop 安装/更新 V1 稳定线
scoop bucket add extras          # 首次需要；extras/opencode 为社区维护源，版本可能滞后
scoop install opencode           # 若尚未安装（或 scoop install extras/opencode）
scoop update  opencode           # V1 小版本更新（不会跨大版本到 V2）
opencode --version               # 装后务必核对实际版本（社区源可能仍是 1.x）

# 方式二：官网安装脚本 / 桌面版 / 各包管理器 —— 以官网当前指引为准：
#   https://opencode.ai/download 与主仓 README.zh.md
# 不建议在同一台机器混用 scoop / npm / curl 多种安装方式，以免多个 opencode.exe 与 shim 指向不一致；
# 若已混用，用 Get-Command opencode -All 理清 PATH 优先级（doctor 脚本第 1 节也会检查）。
```

> 主仓 HEAD 文档中的 V2（OpenCode 2）通过 `opencode upgrade --major` 或官网 V2 安装途径获取；**scoop/choco 不支持 `--major` 自动迁移**，npm 包名由 V1 的 `opencode-ai` 变为 V2 的 `@opencode/cli`，官方 V2 脚本为 `curl -fsSL https://opencode.ai/v2/install | bash`（Git Bash 内执行）。完整决策与备份/自检见 [教程导读 §5](learnopencode教程导读与版本适配.md)。跨大版本前先看 `migrate-v1.mdx` 并备份数据。

认证与模型：

- 在项目根目录运行 `opencode`，首次按 TUI 提示登录，或用 `opencode auth login` 配置提供商 API Key；进入 TUI 后用 `/models` 选择模型（支持 Anthropic/OpenAI/Google/OpenRouter 及国内智谱/DeepSeek/通义/MiniMax 与本地 Ollama 等众多提供商；opencode 本身不是模型，模型费用由提供商收取）。国内直连配置可直接看本地教程 [`learn-opencode/docs/1-start/04-connect.md`](learn-opencode/docs/1-start/04-connect.md) 与 `04b`–`04k` 各提供商篇目。
- 也可用 `opencode auth list` 查看已配置凭据。
- 密钥/会话保存在本地数据目录的 `opencode.db`（本机 `~\.local\share\opencode\opencode.db` 已存在；V1 近期版本与 V2 均使用该库，旧版 `auth.json` 已逐步弃用）。

---

## 3. 核心概念与常用操作

- **主 Agent 与模式**：TUI 中用 `Tab`（或 `Shift+Tab`）在 `build`（默认可读写文件、执行命令的全功能 Agent）与 `plan`（只读规划，改文件/执行前会询问，适合先分析陌生代码库）之间切换；不同版本里 plan 可能以“模式（mode）”或独立 agent 实现，以你 TUI 实际显示为准。另有 `general`/`explore` 等子代理处理复杂搜索/多步任务，可在消息中用 `@general`、`@explore` 调用；`<leader>a`（默认 `Ctrl+X` 后按 `a`）打开 Agent 列表。
- **@ 引用**：输入中用 `@` 引用文件、目录或子代理，把精确上下文喂给模型（如 `@src/main/java/.../OrderService.java`）；`` !mvn -q test `` 可把 shell 命令输出直接注入对话。
- **斜杠命令**：输入 `/` 打开命令列表（如 `/init` 扫描仓库并生成/增量改进 `AGENTS.md`，会整合 `.cursor/rules/`、`.cursorrules`、`.github/copilot-instructions.md`）；完整命令与键位以 TUI 内 `/help`、本地 `zh/cli/commands.mdx`、`zh/cli/keybinds.mdx` 与教程 [`appendix/commands.md`](learn-opencode/docs/appendix/commands.md)、[`appendix/keybinds.md`](learn-opencode/docs/appendix/keybinds.md) 为准。
- **会话与撤销**：支持会话、快照（`snapshot`/`snapshots`，可撤销/还原文件改动，文件回滚依赖 Git）、上下文自动压缩（`compaction`）；`/undo`、`/redo` 回滚会话与文件补丁。
- **权限**：危险操作可配置为 `ask/allow/deny`，避免 Agent 擅自推送、强推、删改生成目录。V1 用按工具分组的 `permission` 对象，V2 用有序 `permissions[]` 数组（**后匹配覆盖先匹配**）。

---

## 4. 规则与配置（重点）

### 4.1 AGENTS.md 如何被加载（已核对官方 `instructions.mdx`、`migrate-v1.mdx` 与教程 `03-init.md`）

加载顺序（合并而非互相覆盖）：

1. Agent/提供商系统提示词；
2. 工具引导、MCP/reference/skill 引导；
3. **全局与项目的 `AGENTS.md`**，再到 `opencode.jsonc` 的 `instructions` 数组；
4. 内置日期/环境上下文、会话内指令。

文件发现规则：

- 全局：`%USERPROFILE%\.config\opencode\AGENTS.md`（即 `~/.config/opencode/AGENTS.md`），放个人通用偏好（JDK 21、中文、PowerShell、提交风格）；另有 `~/.claude/CLAUDE.md` 回退。
- 项目：从当前工作目录**逐级向上**到 worktree/项目根查找规则，命中的项目规则生效，全局规则与其**合并**；子目录可放模块级规则（Monorepo 还可用 `instructions: ["packages/*/AGENTS.md"]` 统一挂载）。
- **CLAUDE.md 回退**：某目录没有 `AGENTS.md` 时才读该目录 `CLAUDE.md`；全局没有 `AGENTS.md` 时回退读 `~/.claude/CLAUDE.md`；`AGENTS.md` 优先（V2.3.1 明确恢复/增强该回退，可用环境变量关闭；V1 各小版本以本机实测为准——本库 sync 同时生成两份，双保险）。
- `instructions` 数组可额外挂文件/glob/`~/` 路径/绝对路径/HTTP(S) URL（远程 5 秒超时），在 AGENTS.md 之后加载（不存在的本地路径会被跳过，不会导致启动失败）：

  ```jsonc
  { "$schema": "https://opencode.ai/config.json",
    "instructions": ["docs/ai/architecture.md", "packages/*/AGENTS.md"] }
  ```

- AGENTS.md 内可用 `@docs/xxx.md` 约定“按需用 Read 懒加载”（opencode 不会自动解析该引用，靠提示词指示模型读取），以保持根文件精简。
- 会话中编辑上层 `AGENTS.md`，下一次模型请求前会检测并注入更新；**嵌套（子目录）AGENTS.md 的编辑通常需要新开会话**才重新加载。
- `/init` 生成的 AGENTS.md 约 150 行、会扫描构建/测试/lint 并整合既有 Cursor/Copilot 规则；**AGENTS.md 已存在时是改进而非覆盖**。Java 项目建议先用本库人工填实的模板，再让 `/init` 做增量补充。

### 4.2 配置文件位置与优先级（V1/V2 相同，已核对 `migrate-v1.mdx` 与教程 `config-ref.md`）

| 层级 | Windows 路径 | 用途 |
|---|---|---|
| 系统/管理员 | `%ProgramData%\opencode\opencode.json(c)` | 整机策略，优先级最高（V2 可配 `policies` 强制） |
| 用户全局 | `%USERPROFILE%\.config\opencode\opencode.json(c)` | 对所有项目生效（本机该文件目前基本为空）；TUI 界面/键位 V2 在同目录 `cli.json` |
| 项目根 | `<repo>\opencode.json(c)` | 团队共享，提交 Git |
| 项目 opencode 目录 | `<repo>\.opencode\opencode.json(c)` | 同上；整棵树只用一种形式避免混淆 |

优先级从低到高：全局 → 项目根（由远及近的目录）→ `.opencode` 目录配置 → 系统配置；环境变量/内联与受管策略另算。完整字段以本地 `zh/config.mdx`、教程 [`appendix/config-ref.md`](learn-opencode/docs/appendix/config-ref.md)（v2.6.7 全字段）与 `opencode debug config` 的实际校验为准（在线 `$schema` 可能已随 V2 更新，编辑器提示仅供参考，**能不能跑以本机二进制校验为准**）。

### 4.3 V1 与 V2 常用字段对照（默认模板用 V1，已在 1.19.3 实测通过）

| 主题 | V1（1.x，本机） | V2（OpenCode 2） |
|---|---|---|
| 权限 | 顶层单数 `"permission": { "edit":"allow", "bash": { "git push *":"ask" } }`（按工具分组） | 复数有序数组 `"permissions": [ {"action":"shell","resource":"git push *","effect":"ask"} ]`；动作 `bash→shell`、`task→subagent`、`write/patch→edit`；**后匹配覆盖先匹配** |
| 子代理 | 单数 `"agent": { "<name>": { "prompt":"...", "mode":"subagent", "permission":{...} } }` | 复数 `"agents": { "<name>": { "system":"...", "mode":"subagent", "permissions":[...], "steps/color/disabled" } }`；`prompt→system`、`disable→disabled`、`temperature` 等迁入 `request.body`、`variant` 用 `#` 拼到 model |
| MCP | `"mcp": { "<name>": { "type":"local", "command":[...], "enabled":true } }`（server 直接挂 `mcp` 下） | `"mcp": { "servers": { "<name>": { ..., "disabled":false, "pool":true, "timeout":{"startup","catalog","execution"} } } }`；`enabled→disabled`；远程 `pool` 默认 true、本地默认 false（v2.5.0+） |
| 压缩 | `"compaction": { "auto":true, "preserve_recent_tokens":8000, "reserved":20000 }` | `"compaction": { "auto":true, "background":true, "buffer":"15%", "keep": { "tokens":15000 } }`；旧 `reserved→buffer`、`preserve_recent_tokens→keep.tokens`；`prune/tail_turns` 已移除 |
| 技能 | `"skills": { "paths":[...], "urls":[...] }` | `"skills": ["./dir", "https://..."]` 有序字符串数组 |
| 命令/代理映射 | 单数 `command{}`、`agent{}` | 复数 `commands{}`、`agents{}`；`subtask→subagent` |
| 引用 | 单数 `reference{}`；**V1 也已支持复数 `references{}`**（简单值为路径字符串） | `references` 为 `Record<string, string \| Git \| Local>`，字符串路径最稳妥 |
| 更新/快照 | `autoupdate`、`snapshot` | `update: "disable"\|"notify"\|"auto"`、`snapshots`（布尔） |
| 不变字段 | `shell`、`model`、`default_agent`（默认 `build`）、`instructions`、`watcher`、`formatter`、`tool_output`、`references`、`mcp`/`compaction`（可识别混用） | 同左 |

> 本库两个模板：
> - [`../30-模板与落地/opencode/opencode.jsonc`](../30-模板与落地/opencode/opencode.jsonc)：**V1 兼容（默认，本机可用）**。含 V1 权限规则、只读 `java-reviewer` 子代理、`watcher.ignore`、V1 `compaction`、`tool_output`，以及注释形式的 `shell/mcp/references` 示例。
> - [`../30-模板与落地/opencode/opencode.v2.jsonc`](../30-模板与落地/opencode/opencode.v2.jsonc)：V2 原生写法（复数 `permissions/agents`、`mcp.servers`、`compaction.background/buffer/keep`、`pool/disabled` 注释），**仅在升级到 OpenCode 2 后使用**；在 V1 下会校验失败（已实测报版本保护错误，这是预期，不是文件损坏）。模板默认**不写死 `model`**（避免无提供商/模型 ID 过时导致报错），用 `opencode models` 查真实 ID 后再填。

### 4.4 项目级 `.opencode/` 目录（团队可提交）

```text
.opencode/
├── opencode.jsonc          # 项目配置（也可放根 opencode.jsonc，二选一）
├── command/                # 斜杠命令：V1 用单数目录（V2 同时扫描 command/ 与 commands/，最稳）
│   └── commit.md           # 自定义 /commit（模板：../30-模板与落地/opencode/command-commit.md）
├── agent/                  # 自定义 Agent（<name>.md，frontmatter + 系统提示词；V2 也扫 agents/、mode(s)/）
├── skills/                 # 技能目录，每个技能一个文件夹含 SKILL.md（V2 也扫单数 skill/）
├── tool/                   # 自定义工具（TypeScript，如主仓 tool/github-pr-search.ts）
├── plugin/  plugins/  themes/
└── tui.json                # V1 TUI 界面配置（V2 改为全局 ~/.config/opencode/cli.json 并自动迁移）
```

- **命令文件**：建议放到 **`.opencode/command/<name>.md`（单数，V1/V2 都能识别）**；V2 推荐 `.opencode/commands/<name>.md`（复数）。YAML 头在 V1/V2 都支持 `description / agent / model`；V2 的后台委派字段由 `subtask` 更名为 `subagent`。正文是提示词模板，`$ARGUMENTS` 为整串参数、`$1/$2` 为位置参数；可用 `` !`git diff` `` 在加载时注入命令输出（主仓 `.opencode/command/commit.md` 即真实范例）。本库 `command-commit.md` 只用了通用的 `description` 头与 `` !`git ...` `` 注入，**V1/V2 兼容**，复制为 `.opencode/command/commit.md` 后在 TUI 输入 `/commit` 即可。
- **官方自举范例**：主仓 `.opencode/` 下有 `command/`（commit、learn、issues、rmslop、spellcheck、translate、ai-deps）、`skills/`、`agent/translator.md`、`tool/github-pr-search.ts`，是学习目录组织的最佳样本。
- **社区生态**：`awesome-opencode/data/` 有大量 `*.yaml` 实例（agent、plugin、project、resource、theme 等），可照抄结构；教程 [`5-advanced/04-commands.md`](learn-opencode/docs/5-advanced/04-commands.md) 与 [`03a-skills-basics.md`](learn-opencode/docs/5-advanced/03a-skills-basics.md) 有 V2 写法。

---

## 5. Java / Spring Boot 项目落地步骤（按本机 V1）

1. 把 [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md) 复制为目标项目根 `AGENTS.md`，替换模块、命令、BOM/Nexus 信息，并**实际跑一遍其中命令确保可执行**。
2. 复制 **V1 默认模板**：`Copy-Item "..\30-模板与落地\opencode\opencode.jsonc" "<项目根>\opencode.jsonc"`；先不写死 `model`（模板中已注释），登录后用 `/models` 选择，或取消注释改成你的 `提供商/模型ID`。需要把本参考库作为外部上下文时，再启用文件末尾的 `references` 段（V1 模板中为注释示例，路径已按本机绝对路径给出）。
3. 新建 **`.opencode\command\`**（单数）目录，把 `command-commit.md` 复制为 `.opencode\command\commit.md`（V2 用户也可改用复数 `commands\`）。
4. 在项目根运行 `opencode`：先用 **plan** 让它复述模块结构、用 `@explore`/`@路径` 定位相关代码与现有测试，确认方案后再切回 build 分步执行。
5. 让 opencode 严格按 AGENTS.md 的 Maven 命令验证（单模块 `-pl <m> -am test`，提交前 `clean verify`），并要求它报告执行过的命令与真实结果；可用 `` !mvn -q -pl <m> -am test `` 把测试输出直接带入对话。
6. 用 [`../30-模板与落地/sync-ai-rules.ps1`](../30-模板与落地/sync-ai-rules.ps1) 同步 Copilot/Junie/Cursor 入口，实现三工具一份规则（见 [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)）。
7. （可选）在项目根或任意目录跑 [`opencode-doctor.ps1`](../30-模板与落地/opencode/opencode-doctor.ps1) 做体检：`powershell -NoProfile -ExecutionPolicy Bypass -File <脚本路径> -ProjectRoot <项目根>`。

### 5.1 推荐的人机协作闭环（源自官方 “How to code with AI” 与教程程序员 B1）

1. **一次只选一个可观察、可验收的任务**（明确输入、行为、验收命令），大任务先拆小。
2. Plan 阶段让 Agent 先定位相关函数与现有测试，说明当前行为如何被测试覆盖；复杂问题给 2–3 个方案与取舍。
3. 修 Bug 时先按“可能性排序 + 每条验证步骤”定位根因，先加一个**因正确原因失败**的复现测试，再做最小实现让它通过。
4. 只做满足任务的最小改动，运行针对性检查 + 项目要求的完整校验；**没执行/被跳过的测试不算通过**。
5. 人工 review diff：是否误删错误处理、是否引入未要求的依赖、是否有隐藏 fallback、测试是否只是重复实现。
6. 确认无误后按 Conventional Commits 小步提交（可用 `/commit`）；失败的检查与集成限制要在交接说明中保留可见。

---

## 6. 与 VS Code / IDEA 的分工

- **opencode（终端/桌面）**：跨多文件重构、跑构建测试、Git 操作、按计划自主推进多步任务、批量生成与迁移（如 Boot 升级辅助）。
- **VS Code**：轻量编辑、行内 Copilot 补全、调试、测试面板、Spring Dashboard（见 [`../03-VSCode/README.md`](../03-VSCode/README.md)）。官方 opencode 扩展 ID 为 **`sst-dev.opencode`**（`code --install-extension sst-dev.opencode`，依赖本机 CLI；`Ctrl+Esc` 聚焦终端、`Alt+Ctrl+K` 插入 `@文件#行号` 引用），详见[教程 08a](learn-opencode/docs/5-advanced/08a-ide-vscode.md)。
- **IDEA**：主力 Java 重构/调试/数据库/企业框架支持，内置终端（`Alt+F12`）可直接运行 `opencode`；IDE 内 AI 用 Junie/Copilot/OpenCode_UI，规则共享见 [`../04-IDEA/README.md`](../04-IDEA/README.md)。JetBrains 系 IDE 还可通过 **ACP** 注册 `opencode acp`（`Settings → Tools → AI Assistant → Agents` 或 `acp.json`，`command` 必须填 opencode **绝对路径**；教程按 v2.5.1+ 描述，本机 V1.19.3 实测 `acp --help` 已存在，参数以本机帮助为准），详见[教程 08b](learn-opencode/docs/5-advanced/08b-acp.md) 与[导读 §4.4](learnopencode教程导读与版本适配.md)。
- 三者规则统一到根 `AGENTS.md`，避免在不同工具里维护互相矛盾的版本。

---

## 7. 常见问题

| 现象 | 处理 |
|---|---|
| **`Configuration is invalid ... V2 permissions are not supported by OpenCode V1`（本机已复现并确认是版本保护）** | 你在用 V1 二进制读 V2 原生配置。改用本库 V1 模板 `opencode.jsonc`（单数 `permission/agent`），或升级到 V2 后再用 `opencode.v2.jsonc`；用 `opencode debug config` 或 doctor 脚本定位具体出错字段 |
| 如何确认配置是否有效 | 在项目目录运行 `opencode debug config`，看退出码与报错中的字段路径；或跑 `opencode-doctor.ps1 -ProjectRoot <项目>`；不要只靠编辑器 `$schema` 标红判断 |
| 登录/模型报错、网络访问提供商失败 | 检查代理与 API Key；看 `zh/providers.mdx`、`zh/troubleshooting.mdx`、教程 [`appendix/troubleshoot.md`](learn-opencode/docs/appendix/troubleshoot.md) 与 [`1-start/03-network.md`](learn-opencode/docs/1-start/03-network.md)；公司网络注意 HTTPS 代理环境变量 |
| Windows 命令执行异常 | 一般无需显式设 `shell`（opencode 会自动探测）。如需固定，可在 V1 模板设置 `"shell"` 为本机真实路径，例如系统自带 `C:/WINDOWS/System32/WindowsPowerShell/v1.0/powershell.exe`，或 Git Bash `D:/Program Files/Git/bin/bash.exe`（按实际安装目录）。本机**没有独立安装 PowerShell 7**，不要照抄网上的 `C:/Program Files/PowerShell/7/pwsh.exe` |
| 改了 AGENTS.md 没生效 | 上层文件下一次请求自动检测；子目录嵌套规则或配置结构变更建议新开会话；确认没有被更近的 AGENTS.md/CLAUDE.md 覆盖 |
| 配置不生效/字段报错 | 先确认 `opencode --version` 是 V1 还是 V2，再对照第 4.3 节、`migrate-v1.mdx` 与教程 `config-ref.md`；V1 用单数 `permission/agent/mcp`，V2 才用复数原生字段 |
| 升级后 `opencode --version` 还是 1.x | 多为旧路径在 PATH 更靠前：`Get-Command opencode -All` 找全部二进制，卸载多余安装或调整 PATH 顺序；scoop 版与 npm/官方脚本版不要混用。见[导读 §5.1](learnopencode教程导读与版本适配.md) |
| 想离线/私有化 | 可接本地 Ollama 等模型提供商（教程 [`04g-ollama.md`](learn-opencode/docs/1-start/04g-ollama.md)、[`coder-intranet.md`](learn-opencode/docs/4-scenarios/coder-intranet.md)）；但 Agent 仍需访问你指定的模型端点，代码是否出本机取决于所选模型 |
| 升级 | V1 小版本：`scoop update opencode`；跨 V2 大版本：先备份 `~\.config\opencode` 与 `opencode.db`（约 309 MiB），**scoop 通道不支持 `--major` 自动迁移、extras 源可能滞后**，按[导读 §5](learnopencode教程导读与版本适配.md) 三选一手动升级并跑自检；插件需迁移。参考库本身用 `git pull` 更新（见 `../01-通用规范/README.md` 维护章节） |

---

## 8. 官方与教程链接

- 官网与文档：<https://opencode.ai/docs>（中文：<https://opencode.ai/zh/docs> 或本地 `zh/index.mdx`）
- V1→V2 迁移：<https://open-code.ai/zh/docs/migrate-v1>（本地 `zh/migrate-v1.mdx`）
- 主仓：<https://github.com/anomalyco/opencode>（旧 `sst/opencode` 自动跳转）
- 社区精选：<https://github.com/awesome-opencode/awesome-opencode>
- 规则与指令：<https://opencode.ai/docs/rules/>、<https://open-code.ai/en/docs/instructions>
- 可审查的 AI 编码工作流：<https://open-code.ai/en/guides/code-with-ai>
- 📚 中文系统教程（社区，已本地归档，CC BY-NC-SA 4.0）：<https://learnopencode.com/> ｜ [本地导读](learnopencode教程导读与版本适配.md) ｜ [GitHub vbgate/learn-opencode](https://github.com/vbgate/learn-opencode) ｜ [在线迁移指南](https://learnopencode.com/appendix/migration) ｜ [在线配置参考](https://learnopencode.com/appendix/config-ref)
- IDE 集成：VS Code 扩展 `sst-dev.opencode`（[教程 08a](learn-opencode/docs/5-advanced/08a-ide-vscode.md)）；JetBrains ACP（[教程 08b](learn-opencode/docs/5-advanced/08b-acp.md)、<https://www.jetbrains.com/help/ai-assistant/acp.html>）
