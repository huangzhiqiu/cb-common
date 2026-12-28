# learnopencode 中文实战课 · 导读与 V1/V2 版本适配

> 归档日期：2026-12-25　|　归档提交：`703ee1b`（main，2026-12-25 12:53，内容已对齐 OpenCode **v2.6.7** 源码）
> 本地克隆：[`learn-opencode/`](learn-opencode/)（806 个文件 / 约 62 MB，含中英文 534 篇 Markdown）
> 在线教程：<https://learnopencode.com/>　|　源仓库：<https://github.com/vbgate/learn-opencode>（约 1.8k Star，社区第三方教程，**非 opencode 官方出品**，但每页附官方源码文件与行号，可追溯）

---

## 0. 一句话结论

这套教程**系统、新、中文友好、源码可追溯**，值得作为 opencode 的主学习材料；但它的主线是 **OpenCode V2（截至 v2.6.7）**，而你本机 scoop 安装的是 **V1.19.3**。因此：

- **工作流、AGENTS 规则、Prompt 方法、TUI 基本操作**（约占教程一半以上）现在就能用，命令/快捷键以你本机 TUI 与 `opencode <cmd> --help` 实际输出为准；
- **V2 原生配置字段、`/goal`、`/automation`、新版桌面端、MCP 连接池、新插件契约**等是 V2 能力，V1.19.3 上没有或行为不同，不要照抄到当前配置；
- 本库默认模板仍是**实测通过的 V1 写法** [`../30-模板与落地/opencode/opencode.jsonc`](../30-模板与落地/opencode/opencode.jsonc)，V2 原生模板 [`../30-模板与落地/opencode/opencode.v2.jsonc`](../30-模板与落地/opencode/opencode.v2.jsonc) 已按本教程 `appendix/config-ref`（v2.6.7）重新核对；
- 新增只读体检脚本 [`../30-模板与落地/opencode/opencode-doctor.ps1`](../30-模板与落地/opencode/opencode-doctor.ps1)，升级前后都可跑（不修改、不升级、默认不联网）。

> ⚖️ **许可证与合规（重要）**：该仓库内容采用 **CC BY-NC-SA 4.0**（署名-非商业性使用-相同方式共享），不是 MIT。克隆目录已由外层 `.gitignore` 第 88 行忽略、**不会随你的外层 Git 仓库提交/分发**。本导读只做**个人学习索引与自己的话转述**，不大段复制原文；若你要引用原文、二次发布或用于商业/付费内容，必须遵循 CC BY-NC-SA（署名 + 同协议共享 + 非商业）。教程页脚也明确禁止未经授权用于付费课程/专栏/出版物。

---

## 1. 它的结构（5 阶段 + 附录 + 更新日志，中英双语）

权威导航来自克隆内 [`docs/.vitepress/config.mts`](learn-opencode/docs/.vitepress/config.mts)（侧边栏即完整目录）。中文正文在 `learn-opencode/docs/<阶段>/`，英文镜像在 `learn-opencode/docs/en/`，`docs/changelog/` 有 221 篇版本日志（含 v1.19、v2.2–v2.6 专题）。

| 阶段 | 目录 | 内容 | 对 Java 后端的相关度 |
|---|---|---|---|
| 一、快速起步 | [`1-start/`](learn-opencode/docs/1-start/index.md) | 安装/排障、网络、连接模型（国产模型齐全）、自动更新 | ★★★（模型连接、Windows/scoop 排障） |
| 二、日常使用 | [`2-daily/`](learn-opencode/docs/2-daily/index.md) | 界面、基础工具、会话、快捷键、全局规则、环境变量、Git、桌面端 | ★★★（全局规则、会话、Git） |
| 三、高效工作流 | [`3-workflow/`](learn-opencode/docs/3-workflow/index.md) | Plan/Build、Agent、`/init`、`/goal`、`/automation` | ★★★★（核心方法论） |
| 四、场景实战 | [`4-scenarios/`](learn-opencode/docs/4-scenarios/index.md) | 程序员 B1–B6、内容创作、效率办公 | ★★★★★（B 线直接对口） |
| 五、深度定制 | [`5-advanced/`](learn-opencode/docs/5-advanced/index.md) | 配置、Agent、Skill、命令、权限、MCP、IDE、插件、压缩、调试、CLI 自动化 | ★★★★（模板/集成依据） |
| 附录速查 | [`appendix/`](learn-opencode/docs/appendix/index.md) | 迁移、配置、CLI、命令、快捷键、排障、Prompt、Provider | ★★★★★（查阅频率最高） |

---

## 2. 本机 V1.19.3 × 教程 V2.6.7 适用性矩阵

> 版本事实来自 2026-12-25 本机实测：`opencode --version` = `1.19.3`，唯一命令来源 `C:\Users\Administrator\scoop\shims\opencode.exe`（`Get-Command opencode -All` 仅一个）；`acp/service/plugin/mcp/session/models/debug/upgrade` 的 `--help` 均返回 exit 0（命令存在，但 V1 与 V2 的参数/内部行为可能不同，以本机 `--help` 为准）。

| 主题 | 教程主线（V2.6.x） | 你本机 V1.19.3 | 现在该怎么做 |
|---|---|---|---|
| 终端 TUI、`@文件`、`!命令`、`/init`、`/undo` | 有 | 有（细节/快捷键以本机为准） | 直接学，通用 |
| Plan / Build 主 Agent、`@explore` | 有 | 有（`Tab` 切换；agent 实现形态 V1/V2 略异） | 直接用，见 §4 |
| `AGENTS.md` / `instructions` / 全局规则 | 有，机制更完整 | 有（V1 已支持 AGENTS + instructions + 全局合并） | 用本库 AGENTS 模板 + sync 脚本 |
| 配置文件键名 | 复数原生：`permissions[]`、`agents{}`、`mcp.servers`、`compaction.keep/buffer`、`commands{}`、`plugins{}` | **只认 V1 单数键**：`permission`、`agent`、`mcp.<name>`、`compaction.preserve_recent_tokens/reserved`；读 V2 原生字段会 invalid | 当前用 V1 模板；升 V2 后换 V2 模板 |
| `/goal` 目标驱动 + 独立 Reviewer、后台并发 Subagent | V2.2.1/V2.3.0+ | 无同等能力 | 升 V2 后再学 [`04-goal-mode.md`](learn-opencode/docs/3-workflow/04-goal-mode.md) |
| `/automation` 定时/Cron/MCP 事件 | V2.4.0+ | 无 | 同上 [`05-automations.md`](learn-opencode/docs/3-workflow/05-automations.md) |
| 桌面端 Desktop（Rust+Rune、内置浏览器、持久终端） | V2.6.0+ | V1 桌面端为旧形态 | 想用新桌面端需升 V2，先看系统要求 |
| MCP 远程连接池 `pool`、断线自愈、30 天工具缓存 | V2.4.5/V2.5.0+ | V1 MCP 可用但无这些新默认行为 | 当前按需配本地 MCP；进阶看 [`07a`](learn-opencode/docs/5-advanced/07a-mcp-basics.md)/[`07b`](learn-opencode/docs/5-advanced/07b-mcp-advanced.md) |
| 插件契约 | 新 `{id,effect}` / `{id,setup}`、`@opencode/ai` 入口拆分、TUI 插件需 OpenTUI≥0.8 | V1 插件 API（你全局 `package.json` 还是 `@opencode-ai/plugin:1.18.18`） | **升 V2 最大风险点**，旧插件/IDEA 外围集成需验证 |
| `opencode acp`（JetBrains/Zed/Neovim 接入） | 教程按 V2.5.1 架构（`--login`、私有随机端口 standalone、移除 `--cwd/--port`） | **本机 `opencode acp --help` 已存在（exit 0）**，但参数/行为以 V1 帮助为准 | 可先 `opencode acp --help` 查看；IDEA 优先用已装的 OpenCode_UI，见 §6 |
| 上下文压缩后台预生成 `compaction.background` | V2.3.1+ 默认 true（可能多耗 token） | V1 无此键 | V1 模板不写；V2 模板已加注释说明 |
| GitHub Copilot 凭据 | V2.4.0 起用 `COPILOT_GITHUB_TOKEN` 或 `/connect` OAuth，不再读通用 `GITHUB_TOKEN` | 以 V1 实际登录方式为准 | 若升 V2 且用 Copilot，注意换变量 |
| CLAUDE.md 回退 | V2.3.1 明确恢复/增强（无 AGENTS.md 时读 CLAUDE.md，可环境变量关闭） | V1 行为以本机/官方文档为准 | 本库 sync 同时生成 AGENTS.md 与 CLAUDE.md，双保险 |

---

## 3. 推荐学习路线（结合你：Java 后端 + opencode/VS Code/IDEA + 当前 V1）

### 3.1 现在（V1.19.3）就能照着做

1. **模型与网络（先解决“能用”）**
   - 总览：[`1-start/04-connect.md`](learn-opencode/docs/1-start/04-connect.md)；国内模型选型与费用：[`04k-model-comparison.md`](learn-opencode/docs/1-start/04k-model-comparison.md)。
   - 你在广州、做企业开发，可优先看国产直连：智谱 GLM [`04c-zhipu.md`](learn-opencode/docs/1-start/04c-zhipu.md)、DeepSeek [`04b-deepseek.md`](learn-opencode/docs/1-start/04b-deepseek.md)、通义 [`04i-alibaba.md`](learn-opencode/docs/1-start/04i-alibaba.md)、MiniMax [`04d-minimax.md`](learn-opencode/docs/1-start/04d-minimax.md)；本地模型看 Ollama [`04g-ollama.md`](learn-opencode/docs/1-start/04g-ollama.md)；Copilot 看 [`04j-github-copilot.md`](learn-opencode/docs/1-start/04j-github-copilot.md)。
   - 安装/网络故障：[`02b-install-troubleshoot.md`](learn-opencode/docs/1-start/02b-install-troubleshoot.md)、[`03-network.md`](learn-opencode/docs/1-start/03-network.md)。
2. **日常基本功**：[`2-daily/01c-basic-tools.md`](learn-opencode/docs/2-daily/01c-basic-tools.md)（内置工具）、[`02-sessions.md`](learn-opencode/docs/2-daily/02-sessions.md)（会话/撤销）、[`03-shortcuts.md`](learn-opencode/docs/2-daily/03-shortcuts.md)、[`04-global-rules.md`](learn-opencode/docs/2-daily/04-global-rules.md)（全局规则与优先级）、[`06-git-basics.md`](learn-opencode/docs/2-daily/06-git-basics.md)。
3. **核心工作流（重点）**：[`3-workflow/01-plan-build.md`](learn-opencode/docs/3-workflow/01-plan-build.md) → [`02-agents.md`](learn-opencode/docs/3-workflow/02-agents.md) → [`03-init.md`](learn-opencode/docs/3-workflow/03-init.md)（`/init` 生成 AGENTS.md）。
4. **程序员 B 线（最对口）**：
   - B1 开发日常（Plan 理解 → Build 实现 → 验证）：[`4-scenarios/coder-daily.md`](learn-opencode/docs/4-scenarios/coder-daily.md)；
   - B2 重构与测试：[`coder-refactor.md`](learn-opencode/docs/4-scenarios/coder-refactor.md)；
   - B3 文档与 Git：[`coder-docs-git.md`](learn-opencode/docs/4-scenarios/coder-docs-git.md)；
   - B4 CI/CD：[`coder-cicd.md`](learn-opencode/docs/4-scenarios/coder-cicd.md)；
   - B5 专属 Agent：[`coder-agents.md`](learn-opencode/docs/4-scenarios/coder-agents.md)；
   - B6 内网/离线部署：[`coder-intranet.md`](learn-opencode/docs/4-scenarios/coder-intranet.md)（企业内网/Nexus 场景可参考）。
5. **定制与安全**：[`5-advanced/04-commands.md`](learn-opencode/docs/5-advanced/04-commands.md)（斜杠命令，对照本库 `/commit`）、[`05-permissions.md`](learn-opencode/docs/5-advanced/05-permissions.md) 与 [`02c-agent-permissions.md`](learn-opencode/docs/5-advanced/02c-agent-permissions.md)（权限/Agent 安全）、[`22-debugging.md`](learn-opencode/docs/5-advanced/22-debugging.md)（诊断）、[`24-cli-automation.md`](learn-opencode/docs/5-advanced/24-cli-automation.md)（`opencode run` 非交互/脚本化）。
6. **案头速查**：[`appendix/cli.md`](learn-opencode/docs/appendix/cli.md)（CLI）、[`appendix/commands.md`](learn-opencode/docs/appendix/commands.md)（斜杠命令）、[`appendix/keybinds.md`](learn-opencode/docs/appendix/keybinds.md)（快捷键）、[`appendix/troubleshoot.md`](learn-opencode/docs/appendix/troubleshoot.md)（排障）、[`appendix/prompts.md`](learn-opencode/docs/appendix/prompts.md) 与 [`prompt-guidelines.md`](learn-opencode/docs/appendix/prompt-guidelines.md)（Prompt 库与原则）。

### 3.2 决定升级 V2 后再学

- **必读**：[`appendix/migration.md`](learn-opencode/docs/appendix/migration.md)（v1→v2.6.6 迁移、升级通道、破坏性变更、3 分钟自检；在线版 <https://learnopencode.com/appendix/migration>）与 [`appendix/config-ref.md`](learn-opencode/docs/appendix/config-ref.md)（v2.6.7 全字段）。
- 新能力：[`3-workflow/04-goal-mode.md`](learn-opencode/docs/3-workflow/04-goal-mode.md)、[`05-automations.md`](learn-opencode/docs/3-workflow/05-automations.md)、[`2-daily/07-desktop-app.md`](learn-opencode/docs/2-daily/07-desktop-app.md)、[`5-advanced/07b-mcp-advanced.md`](learn-opencode/docs/5-advanced/07b-mcp-advanced.md)、[`5-advanced/12a-plugins-basics.md`](learn-opencode/docs/5-advanced/12a-plugins-basics.md)、[`5-advanced/20-compaction.md`](learn-opencode/docs/5-advanced/20-compaction.md)、[`5-advanced/25-git-worktree.md`](learn-opencode/docs/5-advanced/25-git-worktree.md)。
- 版本日志：[`changelog/v2.6.md`](learn-opencode/docs/changelog/v2.6.md)、[`changelog/v2.5.md`](learn-opencode/docs/changelog/v2.5.md)、[`changelog/v1.19.md`](learn-opencode/docs/changelog/v1.19.md)。

```mermaid
flowchart TD
  A["当前：scoop opencode 1.19.3（V1，已实测可用）"] --> B{"是否需要 V2 独有能力？<br/>/goal · /automation · 新桌面端 · MCP 池 · 新插件"}
  B -- "否（推荐现阶段）" --> C["留守 V1：用 V1 模板 + AGENTS + /commit<br/>scoop update opencode 取 1.x 补丁"]
  B -- "是" --> D["先备份配置与 opencode.db（约315MB）<br/>跑 opencode-doctor.ps1 留底"]
  D --> E{"选择升级通道（scoop 不支持 --major 自动迁移）"}
  E -- "先看社区源是否已有 v2" --> F["scoop update opencode<br/>opencode --version 核对 2.x"]
  E -- "Windows 较干净/可回滚" --> G["npm：卸载旧 opencode-ai 后<br/>npm i -g @opencode/cli（注意 PATH 与 scoop 二选一）"]
  E -- "官方脚本（Git Bash，无自动回滚）" --> H["curl -fsSL https://opencode.ai/v2/install | bash<br/>装到 ~/.opencode/bin，排查 PATH 优先级"]
  F --> I["升级后跑 3 分钟自检 + 换 V2 模板"]
  G --> I
  H --> I
  C --> J["IDEA 用 OpenCode_UI/内置终端；VS Code 装 sst-dev.opencode"]
  I --> J
```

---

## 4. 对本库已有产物的核对与补强（研读结论）

### 4.1 AGENTS.md 加载与 `/init`（补强我们的共享方案）

来自 [`3-workflow/03-init.md`](learn-opencode/docs/3-workflow/03-init.md) 与 [`2-daily/04-global-rules.md`](learn-opencode/docs/2-daily/04-global-rules.md)，与我们的 [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md) 方向一致，补充几个可操作事实：

- **规则位置与合并**：项目根 `AGENTS.md`（兼容 `CLAUDE.md`）、全局 `~/.config/opencode/AGENTS.md`（兼容 `~/.claude/CLAUDE.md`）、`$OPENCODE_CONFIG_DIR/AGENTS.md`；项目内从当前目录**逐级向上到 worktree 根**查找，全局规则与项目规则**合并生效、互不覆盖**。
- **`/init` 不是空白生成**：会扫描目录/构建测试/lint 命令与代码风格；发现 `.cursor/rules/`、`.cursorrules`、`.github/copilot-instructions.md` 会尝试整合；`AGENTS.md` 已存在时是**改进而非覆盖**，产物约 150 行（仍需人工审核，不能盲信）。
- **`instructions` 数组**支持相对路径、glob（如 `packages/*/AGENTS.md`）、绝对路径、`~/` 与 `http(s)://` URL（远程 5 秒超时）；与根 AGENTS.md 合并。Monorepo 可用 glob 统一挂子模块规则。
- **懒加载外部细则**：opencode 不会自动解析 AGENTS.md 里的 `@docs/x.md`，但可在 AGENTS.md 中明确指示“遇到引用时用 Read 按需加载、必要时递归”，以保持根文件精简——这与我们把 Java 细则拆到专题文档的做法一致。
- 落地建议：Java 项目先用本库 [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md) 人工填实（比 `/init` 通用生成更贴合 cb-common/BOM/traceId 约定），再用 `/init` 做**增量补充**而非覆盖。

### 4.2 Plan → Build 人机协作闭环（印证我们的工作流）

[`coder-daily.md`](learn-opencode/docs/4-scenarios/coder-daily.md) 给出的标准节奏与本库 02 分册 §5.1 一致，可直接采纳其操作约定：

- 理解/方案阶段用 **Plan**：`@explore` 梳理结构、`@路径` 聚焦文件、要求给 2–3 个方案与取舍；
- 实现阶段切 **Build**：复杂需求拆成小步，**每步给出“本步目标 / 可运行代码 / 验证方法 / 下一步”，确认后再继续**；
- 修 Bug 先在 Plan 下按“可能性排序 + 每条的验证步骤”定位根因，再回 Build 最小修复；
- TUI 语法：`@path` 带文件、`` !command `` 把命令输出注入对话（如 `` !mvn -q -pl module test ``）、`/undo`·`/redo` 回滚会话与文件补丁（**文件恢复依赖 Git 仓库与快照**；V2 设 `"snapshots": false` 后只移动会话边界、不恢复文件）；
- 主 Agent 用 `Tab` / `Shift+Tab` 切换，`<leader>a`（默认 `Ctrl+X` 后按 `a`）打开 Agent 列表，方向键在父子会话间导航（完整键位以 [`appendix/keybinds.md`](learn-opencode/docs/appendix/keybinds.md) 与本机为准）。

### 4.3 VS Code 集成（补充到 03 分册的 opencode 侧）

来自 [`5-advanced/08a-ide-vscode.md`](learn-opencode/docs/5-advanced/08a-ide-vscode.md)（基于扩展 2.6.4 / opencode v2.6.7；扩展依赖本机 `opencode` CLI 与 VS Code `^1.94.0`）：

- 官方扩展 ID：**`sst-dev.opencode`**（市场搜 “opencode”，发布者 `sst-dev`；仓库虽迁 anomalyco，扩展 ID 暂未变）。命令行安装：`code --install-extension sst-dev.opencode`。
- Windows 快捷键：`Ctrl+Esc` 打开/聚焦 opencode 终端、`Ctrl+Shift+Esc` 新建会话、`Alt+Ctrl+K` 把当前文件与选中行以 `@相对路径#起-止` 插入终端（V2 行号语法用 `#10-20`，**不再是旧的 `#L10`**；不自动回车）。
- `/editor` 长提示词走 `$VISUAL`→`$EDITOR`；Windows PowerShell 可设 `$env:EDITOR = "code --wait"`（GUI 编辑器必须带 `--wait`，否则立即返回空内容）。
- 排障三前提：当前终端必须是扩展创建的名为 `opencode` 的终端、文件在已打开的 Workspace 内、快捷键未冲突。
- 这与本库 [`../03-VSCode/README.md`](../03-VSCode/README.md) 的 Java 扩展包互补：Java 扩展负责语言/调试，`sst-dev.opencode` 负责把选区送给终端 Agent。

### 4.4 JetBrains / IDEA 集成（ACP 与 OpenCode_UI，分版本看）

来自 [`5-advanced/08b-acp.md`](learn-opencode/docs/5-advanced/08b-acp.md) 与本机实测：

- 开放协议 **ACP（Agent Client Protocol）** 可把 opencode 接入 JetBrains IDE、Zed、Neovim。JetBrains 侧在 IDE 的 ACP/AI Agent 注册配置（`Settings → Tools → AI Assistant → Agents` 一类入口，或按 JetBrains 官方文档维护 `acp.json`）中注册一个 agent server：`command` 填 **opencode 可执行文件的绝对路径**、`args` 填 `["acp"]`。**JetBrains GUI 进程通常不加载终端 PATH，务必用绝对路径**（你机器可用 `C:\Users\Administrator\scoop\shims\opencode.exe`，更稳妥可指向 `C:\Users\Administrator\scoop\apps\opencode\current\opencode.exe`）。JetBrains 官方 ACP 文档：<https://www.jetbrains.com/help/ai-assistant/acp.html>。
- 教程描述的 `opencode acp` 内部架构对应 **v2.5.1+**（`--login`、stdio nd-JSON、内部拉起随机端口私有 standalone、移除旧的 `--cwd/--port/--server` 参数）；**本机 V1.19.3 实测 `opencode acp --help` 也存在（exit 0）**，但参数与行为可能与 V2 不同，配置前先在终端运行 `opencode acp --help` 对照，不要照抄 V2 参数。
- 你 IDEA Community 2025.2 已装 **OpenCode_UI** 插件，它可能已封装终端/ACP 对接，建议**优先用插件自身设置**；ACP 手动注册作为插件不满足时的备选。IDEA 内用 opencode 最简单的方式仍是 `Alt+F12` 打开内置终端直接跑 `opencode`。详见 [`../04-IDEA/README.md`](../04-IDEA/README.md) 第 0 节。

### 4.5 配置字段核对结论（V2 模板已据此修订）

以 [`appendix/config-ref.md`](learn-opencode/docs/appendix/config-ref.md)（v2.6.7）为准，核对本库 [`../30-模板与落地/opencode/opencode.v2.jsonc`](../30-模板与落地/opencode/opencode.v2.jsonc)：

- 顶层 `default_agent` 默认就是 `"build"`；`model` 支持 `"provider/model"` 或 `"provider/model#variant"`，**未配置提供商时不要写死模型**（已改为注释 + 国产模型提示）。
- `permissions` 为**有序数组、后匹配覆盖先匹配**；`action` 可取 `read/edit/shell/subagent/glob/grep/webfetch/websearch/skill/...`；shell 的 `resource` 匹配命令文本，文件路径支持 `~`/`$HOME`。
- `agents.<name>` 支持 `mode: "primary"|"subagent"|"all"`、`system`（替代 `prompt`）、`permissions[]`、`steps`、`color`、`disabled`（替代 `disable`）。
- `compaction`：`auto`、`background`（V2.3.1+ 默认 true，后台预压缩即使没用到也耗 token，预算敏感可关）、`buffer`（百分比字符串如 `"20%"` 或 token 数，兼容旧 `reserved`）、`keep.tokens`（兼容旧 `preserve_recent_tokens`）；旧 `prune/tail_turns` 已移除（保留会被安全跳过）。
- `mcp`：V2 用 `mcp.servers` 包裹；`enabled` 反转为 `disabled`；超时为 `mcp.timeout.{startup,catalog,execution}`；`pool` 远程默认 true、本地默认 false（V2.5.0+）。
- `references` 类型是 `Record<string, string | Git | Local>`，**最简单稳妥用字符串路径值**（已把对象写法改为字符串）。
- 其他可用顶层开关：`snapshots`（默认 true，关系 `/undo` 文件恢复）、`automations`（默认 true，设 false 关闭 `/automation`）、`update`（`"disable"|"notify"|"auto"`，替代旧 `autoupdate`）、`instructions`、`skills`（V2 为字符串数组）、`watcher`、`formatter`（false 关闭内置格式化）、`tool_output`（默认 2000 行 / 51200 字节）。
- 已失效/被忽略的 V1 顶层字段：`logLevel`（改用环境变量 `OPENCODE_LOG_LEVEL`）、`server`（改用 `opencode serve`/`service`）、`subagent_depth`（移到 `experimental.subagent_depth`）、`layout`、顶层 `theme/keybinds/tui`（迁到全局 `~/.config/opencode/cli.json`）等——我们的 V1/V2 模板均未使用这些字段。

---

## 5. Scoop 升级专题：你这台机器要特别注意（对上一版建议的修正）

上一版本库曾写“可用 `opencode upgrade --major -m scoop` 升级”。经本教程迁移指南与备用安装页核对，**该说法对 scoop 不准确，特此修正**：

1. **更新通道从 v1.19.2 起隔离**：普通 `opencode upgrade` 只在 1.x 通道打补丁，不会静默升到 2.x；`opencode upgrade 2.6.6` 这类显式版本号会被拦截，要求用 `--major`。
2. **scoop / choco 不支持 `--major` 自动迁移**（迁移指南“升级命令与通道”的安装方式矩阵明确标注 ❌ 需手动）；`--major` 的自动卸载/回滚主要覆盖 npm/pnpm/bun/yarn/Homebrew。
3. **scoop 的 `extras/opencode` 是社区维护源，版本可能落后官方 V2**（见 [`02a-install-alternatives.md`](learn-opencode/docs/1-start/02a-install-alternatives.md) “Scoop（第三方社区维护）”）。你当前的 scoop 布局（`scoop\apps\opencode\1.18.18`、`1.19.3` 与 `current` 软链、shim）与该文档描述一致。

### 5.1 建议的升级决策（我不会替你执行破坏性升级）

- **现阶段建议继续留守 V1.19.3**：本库 V1 模板、`/commit` 命令、sync 脚本、IDEA OpenCode_UI 与全局 `@opencode-ai/plugin@1.18.18` 都按 V1 验证；V2 的插件 API 破坏性变更与 IDE 外围兼容性需要单独验证。
- 若你确实要升 V2，按下面顺序，**先备份再动手**：

```powershell
# 0) 跑只读体检并把输出存档（版本/路径/配置校验/数据体积）
powershell -NoProfile -ExecutionPolicy Bypass -File `
  "C:\Users\Administrator\Desktop\项目基础包建设\AI开发\30-模板与落地\opencode\opencode-doctor.ps1"

# 1) 必备份（会话/凭据数据库约 315MB，含 -wal/-shm；配置/技能/记忆目录）
$ts = Get-Date -Format yyyyMMdd-HHmmss
Copy-Item "$env:USERPROFILE\.local\share\opencode\opencode.db*" `
          "$env:USERPROFILE\.local\share\opencode\opencode.db.bak-$ts" -Force
Compress-Archive -Path "$env:USERPROFILE\.config\opencode\*" `
                 -DestinationPath "$env:USERPROFILE\.config\opencode-config-$ts.zip" -Force

# 2) 理清命令来源（当前实测只有 scoop shim 一个；若新增 npm/脚本安装，务必复查 PATH 顺序）
Get-Command opencode -All | Select-Object Source
```

然后**三选一**（不要混用多种安装方式，避免多个 `opencode.exe` 与 PATH 优先级混乱）：

| 通道 | 做法 | 优点 / 注意 |
|---|---|---|
| A. 先看 scoop 源是否已提供 V2 | `scoop update opencode` 后 `opencode --version` 核对是否 `2.x`；若仍是 1.x 说明 extras 尚未更新 | 最省事、保留 scoop 多版本目录；但社区源可能滞后，且**不要**指望 `--major` 自动迁移 |
| B. npm 全局（你已有 node v24 / npm 11，Windows 较干净、支持失败自动回滚） | 若存在旧 npm 包先 `npm uninstall -g opencode-ai`；再 `npm install -g @opencode/cli`；并处理 scoop 版（`scoop uninstall opencode` 或调整 PATH 顺序），保证 `Get-Command opencode` 指向 npm 新版 | 迁移指南推荐的包名切换：`opencode-ai` → `@opencode/cli`；注意与 scoop shim 二选一 |
| C. 官方 V2 脚本（Git Bash 内执行） | `curl -fsSL https://opencode.ai/v2/install \| bash`，装到 `~/.opencode/bin/opencode` | 原地覆盖、**无自动回滚**；Windows 需 Git Bash/WSL，装后排查与 scoop shim 的 PATH 先后 |

> 升级后若 `opencode --version` 仍显示 1.x，多半是旧路径在 PATH 中更靠前：用 `Get-Command opencode -All` 找全部二进制，按 [`02b-install-troubleshoot.md`](learn-opencode/docs/1-start/02b-install-troubleshoot.md) “看到的还是旧版 1.x”一节卸载/调整顺序。

### 5.2 升级后 3 分钟自检（来自迁移指南，V2 命令）

```powershell
opencode --version          # 期望 2.x
opencode service status     # V2 统一后台服务（异常可 opencode service start）
opencode debug config       # 规范化后的生效配置；被跳过的旧键不会出现
opencode debug paths log    # 日志目录，搜 configuration normalization diagnostic
opencode models             # 模型/Provider
opencode plugin list        # 旧 V1 插件需升级到 V2 兼容版或移除
opencode mcp list           # MCP 连接
opencode session list       # 历史会话是否保留
```

- 数据继承：V2 首次启动会在同一 `opencode.db` 上用事务自动迁移表结构，历史会话/项目保留；`auth.json` 凭据会导入（Copilot 的 `GITHUB_TOKEN` 例外，见 §2）。
- 配置继承：V2 内置规范化器把 V1 键映射为 V2 结构（映射表见 [`config-ref.md`“v2 原生顶层键名与 v1 自动兼容速查”](learn-opencode/docs/appendix/config-ref.md)），**但 V1 二进制读不了 V2 原生字段**——这就是本库保留两套模板的原因。
- 升级后把项目里的 `opencode.jsonc` 换成本库 V2 模板 [`../30-模板与落地/opencode/opencode.v2.jsonc`](../30-模板与落地/opencode/opencode.v2.jsonc)，再用 `opencode debug config` 验证。

---

## 6. 与三工具参考库的衔接

- opencode 分册（版本判断/字段对照/AGENTS 加载/命令目录/排障）：[`README.md`](README.md)。
- 可落地文件：V1 模板 [`opencode.jsonc`](../30-模板与落地/opencode/opencode.jsonc)、V2 模板 [`opencode.v2.jsonc`](../30-模板与落地/opencode/opencode.v2.jsonc)、`/commit` 命令 [`command-commit.md`](../30-模板与落地/opencode/command-commit.md)、只读体检 [`opencode-doctor.ps1`](../30-模板与落地/opencode/opencode-doctor.ps1)。
- 三工具一份规则：[`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md) 与同步脚本 `sync-ai-rules.ps1`。
- VS Code 侧：[`../03-VSCode/README.md`](../03-VSCode/README.md)（Java 扩展 + `sst-dev.opencode`）。
- IDEA 侧：[`../04-IDEA/README.md`](../04-IDEA/README.md)（OpenCode_UI、ACP、Junie、代码风格）。
- 总入口与全部仓库清单：[`../README.md`](../README.md)。

---

## 7. 如何更新这份本地教程

克隆目录是 `git clone --depth 1` 的工作区（含 `.git`，远程 `https://github.com/vbgate/learn-opencode.git`）。网络好时在该目录执行：

```powershell
git -C "C:\Users\Administrator\Desktop\项目基础包建设\AI开发\02-opencode\learn-opencode" pull --ff-only --depth 1
```

若 git 协议在你的网络下卡住（本次归档时就遇到一次长连接停滞，后自行恢复），可改用官方源码快照：下载 `https://codeload.github.com/vbgate/learn-opencode/tar.gz/refs/heads/main` 解压替换（不含 `.git`，内容同为 main 最新）。更新后本导读中的提交号、版本结论与链接可能需要复核；以教程原文和你本机 `opencode --version` / `debug config` 实测为最终依据。

### 7.1 本地打开 Markdown 图片裂图？跑离线路径修复脚本（已对当前克隆执行）

教程是 VitePress 站点，源码里图片统一写成站点根绝对路径 `/images/...`（构建时 `docs/public/images` 映射到站点根 `/images`）。直接在 GitHub 网页或本地 Markdown 预览打开 `docs/<阶段>/xx.md` 时，`/images` 会被解析到仓库根的 `images/`（实际在 `docs/public/images`），于是显示裂图——**这不是图片没下载**。

- 已对当前克隆执行修复：脚本 [`fix-learnopencode-image-paths.ps1`](fix-learnopencode-image-paths.ps1)（与本导读同在 `02-opencode/`）把 175 篇 md 的 366 处 `/images/` 按文件深度改写为相对路径：中文 `docs/<阶段>/` → `../public/images/`，英文 `docs/en/<阶段>/` → `../../public/images/`；被改的 md 以 UTF-8 无 BOM 写回，脚本幂等、可重复执行。
- 只改 md 内图片引用（`src`/`data-zoom-src`/Markdown 链接），不改正文文字、不动 `http(s)` 外链，也不动 `_redirects` 等非 md 文件。

```powershell
# 干跑：只统计将修改的文件数/处数，不写盘
powershell -NoProfile -ExecutionPolicy Bypass -File .\fix-learnopencode-image-paths.ps1

# 确认后写盘（写后会自动校验每个相对图片路径是否存在）
powershell -NoProfile -ExecutionPolicy Bypass -File .\fix-learnopencode-image-paths.ps1 -Apply

# 还原 docs 下全部 md 改动（需 -Force；会一并丢弃你对教程 md 的手动修改）
powershell -NoProfile -ExecutionPolicy Bypass -File .\fix-learnopencode-image-paths.ps1 -Revert -Force
```

`git pull` 更新教程后，若上游新增/改动 md 导致再次裂图，重新 `-Apply` 一次即可；若想先回到上游原样，可 `git -C <克隆根> checkout -- docs` 后再重跑。

> **上游确实未发布的 7 个演示 GIF（不是路径问题，也无法从网站补）**：`3-workflow/plan-build-demo.gif` 与 `4-scenarios/writer-{novel,script,webnovel,wechat,workflow,xiaohongshu}-demo.gif`。2026-12-25 实测线上对应 URL 均为 **HTTP 404**，即作者未提交/已移除，克隆与官网都没有；脚本末尾校验会把它们列为“仍缺失”，可忽略。课程笔记的 `.webp`（每课的 `*-notes.mini.webp` 缩略图与 `*-notes.webp` 大图）共 187 个去重引用文件本地齐全，字节数与线上 `Content-Length` 一致。需要这些 GIF 只能向上游作者索取或等其补传。

---

## 8. 主要来源

- 教程首页与课程地图：<https://learnopencode.com/>
- v1→v2 迁移指南（截至 v2.6.6）：<https://learnopencode.com/appendix/migration>
- 配置全解（v2.6.7 字段）：<https://learnopencode.com/appendix/config-ref>
- 项目初始化 / AGENTS：<https://learnopencode.com/3-workflow/03-init>
- 程序员 B1 日常：<https://learnopencode.com/4-scenarios/coder-daily>
- VS Code 扩展：<https://learnopencode.com/5-advanced/08a-ide-vscode>
- ACP 与 JetBrains：<https://learnopencode.com/5-advanced/08b-acp>、<https://www.jetbrains.com/help/ai-assistant/acp.html>
- 备用安装（含 Scoop 社区源说明）：<https://learnopencode.com/1-start/02a-install-alternatives>
- 许可证 CC BY-NC-SA 4.0：<https://creativecommons.org/licenses/by-nc-sa/4.0/deed.zh-hans>
