# 一套规则，三个工具共用：AGENTS.md 单一事实源方案

目标：在 **opencode + VS Code + IntelliJ IDEA** 之间不维护多份会漂移的规则文件。核心思路是——**仓库根目录只维护一份 `AGENTS.md` 作为唯一事实源（Single Source of Truth）**，各工具通过「原生读取 / import 引用 / 脚本同步副本 / 软链接」四种方式消费它。

> 为什么不能每个工具各写一份完整规则？跨编辑器调研显示：同时存在 `AGENTS.md` 与 `CLAUDE.md` 的高星仓库里，近四成 `CLAUDE.md` 是独立副本且没有 import，默认只会加载其中一份，规则很快不一致。**能引用就不要复制；必须复制时用脚本生成并校验。**

> **文档分工（避免双份维护）**：各工具「是否原生读 `AGENTS.md`、入口文件、版本前提」的现状矩阵，以 [31-AGENTS专题 · 04 多工具适配](../31-AGENTS专题/04-多工具适配与单一事实源.md) 为准；本文件是**本机落地与命令操作的权威**——含 Windows 硬链/软链、`sync-ai-rules.ps1` 参数、端到端验证、目录结构与本机路径。Java 条款全文以 [`AGENTS-java-springboot-template.md`](AGENTS-java-springboot-template.md) 为准。

---

## 1. 各工具到底读哪个文件（2026-12 核实，易变，以官方文档为准）

| 工具 / 代理 | 首选规则文件 | 是否原生读根 `AGENTS.md` | 其他机制 | 本机参考 |
|---|---|---|---|---|
| **opencode**（终端/桌面 Agent） | `AGENTS.md` | ✅ 原生。全局 `~/.config/opencode/AGENTS.md` + 从当前目录向上到项目根的各级 `AGENTS.md` 依次叠加 | 配置 `opencode.jsonc`（`instructions` 可追加外部 md、`agent/`、`command/`、`skills/`、`mcp`、`permission`） | `02-opencode/opencode/`，中文文档 `services/site/src/docs/content/zh/` |
| **VS Code + GitHub Copilot** | `.github/copilot-instructions.md`（传统稳定入口）；新版也识别 `AGENTS.md` | ✅ 新版 Copilot 可直接读 `AGENTS.md`；为兼容性建议同时保留 copilot-instructions | `.github/instructions/*.instructions.md`（带 `applyTo` frontmatter，按文件类型生效）；`.vscode/settings.json` | `03-VSCode/vscode-java-pack/`、`01-通用规范/AI协作规范/awesome-copilot/instructions/` |
| **VS Code + 其他 AI 扩展**（Cline/Roo/Continue/通义等） | 各自文件，如 `.clinerules`、`.continuerules` | ⚠️ 取决于扩展，多数不直接读 AGENTS.md | 用同步脚本生成对应文件，或在扩展设置里把 `AGENTS.md` 加为上下文 | 各扩展官方文档 |
| **IDEA + Junie**（JetBrains 自主 Agent） | `.junie/AGENTS.md`（推荐） | ✅ 读取顺序：① 设置中自定义 Guidelines 路径 → ② `.junie/AGENTS.md` → ③ 项目根 `AGENTS.md`；旧 `.junie/guidelines.md` 已弃用 | `.aiignore` 限制可访问文件；Settings \| Tools \| Junie | `04-IDEA/IntelliJ-IDEA-Tutorial/` |
| **IDEA + JetBrains AI Assistant** | 项目规则（Rules），可存 `AGENTS.md`/`CLAUDE.md` | ✅ Agent instructions 支持 `AGENTS.md`（Claude Agent 用 `CLAUDE.md`） | 规则触发类型：始终 / 手动 `@rule:` / 模型决策 / 按文件模式；Settings \| Tools \| AI Assistant | 见 JetBrains 官方「配置项目规则」 |
| **IDEA 内 GitHub Copilot 插件** | `.github/copilot-instructions.md` | ⚠️ JetBrains 版 Copilot 对 `AGENTS.md` 的支持以官方兼容表为准（文档曾标注不读取），**最稳妥是提供 copilot-instructions** | 与 VS Code 共用同一份 `.github/copilot-instructions.md` | — |
| **IDEA 内 Claude Agent** | `CLAUDE.md` | ❌ 默认读 `CLAUDE.md`；可在 `CLAUDE.md` 写 `@AGENTS.md` 导入 | import 语法，不产生副本 | — |
| Cursor（顺带兼容） | `.cursor/rules/*.mdc` | 新版也识别 `AGENTS.md` | `.mdc` 带 `description/globs/alwaysApply` frontmatter | `01-通用规范/AI协作规范/awesome-cursorrules/rules/` |

**结论（推荐落地形态）**

```
your-project/
├── AGENTS.md                         # ★ 唯一事实源，手写、提交 Git（用 05 里的模板）
├── CLAUDE.md                         # 只放一行：@AGENTS.md（引用，不复制正文）
├── .github/
│   ├── copilot-instructions.md       # 由脚本从 AGENTS.md 生成（Copilot 稳定入口）
│   └── instructions/                 # 可选：按语言/模块拆分的 *.instructions.md
├── .junie/
│   └── AGENTS.md                     # 由脚本生成（Junie 推荐位置；也可直接依赖根 AGENTS.md 回退）
├── .cursor/rules/00-agents.mdc       # 可选：脚本生成（团队有人用 Cursor 时）
├── .opencode/
│   ├── opencode.jsonc                # opencode 项目配置（见同目录 opencode 示例）
│   ├── agents/  commands/  skills/   # opencode 专属能力（可选）
└── .vscode/                          # VS Code Java 与调试配置（见同目录 vscode 示例）
```

---

## 2. 三种同步手段，按优先级选择

### 手段 A：原生读取 / import（首选，零副本、不漂移）

- **opencode**：直接用根 `AGENTS.md`，无需任何额外文件。全局个人偏好放 `C:\Users\<你>\.config\opencode\AGENTS.md`，项目规则放仓库根；opencode 会把全局与项目规则叠加。
- **Claude Code / IDEA Claude Agent**：新建 `CLAUDE.md`，内容只有一行导入：

  ```markdown
  @AGENTS.md
  ```

  注意：必须是 `@AGENTS.md` 这种 import 语法；只写一句“参见 AGENTS.md”不会真正加载内容。

- **Junie**：可以什么都不做——根目录 `AGENTS.md` 是 `.junie/AGENTS.md` 缺失时的回退位置。若团队规范要求显式位置，再用脚本生成 `.junie/AGENTS.md`。

### 手段 B：文件系统链接（开发机实时同步，适合个人）

同盘文件可用**硬链接**（不需要管理员权限，编辑任一份都改同一份数据；仅支持同一磁盘卷）：

```powershell
# 在项目根目录执行（PowerShell 7）
New-Item -ItemType HardLink -Path ".github\copilot-instructions.md" -Target "..\AGENTS.md" -Force
New-Item -ItemType HardLink -Path ".junie\AGENTS.md" -Target "..\AGENTS.md" -Force
```

跨盘 / 跨目录 / 团队统一时用**符号链接**（需管理员权限，或在「设置 → 系统 → 开发者选项」开启开发者模式）：

```powershell
New-Item -ItemType SymbolicLink -Path ".github\copilot-instructions.md" -Target "..\AGENTS.md" -Force
```

> 注意：Windows 上的链接提交到 Git 后，同事 clone 到非 Windows 或未开权限的机器可能变成普通文本/失效；**团队协作优先用手段 C 的脚本生成**，链接只用于自己本机。

### 手段 C：同步脚本生成副本 + 一致性校验（团队 / CI 推荐）

本目录已提供可直接运行的 **`sync-ai-rules.ps1`**（兼容系统自带 Windows PowerShell 5.1 与 PowerShell 7+，脚本本身为 UTF-8 BOM、生成文件统一 UTF-8 无 BOM）：以根 `AGENTS.md` 为源，生成 `.github/copilot-instructions.md`、`.junie/AGENTS.md`，可选生成 `.cursor/rules/00-agents.mdc` 与旧版 `.junie/guidelines.md`，并自动创建仅含 `@AGENTS.md` 的 `CLAUDE.md`；`-Check` 模式供 CI / pre-commit 校验是否漂移（有漂移时退出码 1）。

```powershell
# 0) 推荐用系统自带 powershell.exe 以 -File 方式运行（无需安装 pwsh 7）；
#    若已装 PowerShell 7，可把下面的 powershell -NoProfile -ExecutionPolicy Bypass -File 换成 pwsh -File。
$sync = "C:\Users\Administrator\Desktop\项目基础包建设\AI开发\30-模板与落地\sync-ai-rules.ps1"

# 1) 首次生成/更新：-IncludeCursor 创建 Cursor 规则；-JunieLegacy 额外生成旧版 .junie/guidelines.md
powershell -NoProfile -ExecutionPolicy Bypass -File $sync -ProjectRoot . -IncludeCursor -JunieLegacy

# 2) 日常重新同步（可不带开关）：
#    .cursor/rules/00-agents.mdc 与 .junie/guidelines.md 只要“文件已存在”，
#    就会被自动纳入同步，无需每次重复 -IncludeCursor/-JunieLegacy。
powershell -NoProfile -ExecutionPolicy Bypass -File $sync -ProjectRoot .

# 3) CI 或 pre-commit 校验：存在缺失/漂移则以退出码 1 结束。
#    已生成的 cursor / guidelines 副本即使这里不带开关也会被自动校验；
#    只有“从未创建过”的可选副本才需要对应开关（CI 一般直接用裸 -Check 即可校验已纳入的文件）。
powershell -NoProfile -ExecutionPolicy Bypass -File $sync -ProjectRoot . -Check
```

生成的副本顶部带 `AUTO-GENERATED` 标记，**不要手改**；要改规则就改根 `AGENTS.md` 后重跑脚本。建议在 `.git/hooks/pre-commit` 或 CI 中加一步 `-Check`，从机制上杜绝漂移。脚本已在 **PowerShell 5.1 + 含中文的临时目录**端到端验证：首次生成、干净校验 exit 0、制造漂移后自动同步 Cursor/Junie 副本、裸 `-Check` 正确以 exit 1 报出全部漂移。

---

## 3. 全局规则 vs 项目规则怎么分工

| 层级 | 位置（Windows） | 放什么 | 是否提交 Git |
|---|---|---|---|
| 个人全局（opencode） | `%USERPROFILE%\.config\opencode\AGENTS.md` | 你的通用偏好：JDK 21、中文沟通、提交格式、喜欢先给计划、Windows/PowerShell 环境等 | 否（个人） |
| 项目共享 | `<repo>/AGENTS.md` | 项目技术栈、模块地图、精确构建/测试命令、架构边界、禁区、发布流程 | ✅ 提交，团队共享 |
| 工具专属生成 | `.github/`、`.junie/`、`.cursor/`、`CLAUDE.md` | 由单一源派生的入口/副本 | ✅ 提交（保证同事与 CI 开箱即用） |
| 本地私有覆盖 | `AGENTS.override.md`、`.opencode/` 本地配置、`.vscode/settings.json` 中个人项 | 本机 JDK 路径、个人模型 Key、本地端口 | 否，加入 `.gitignore` |

opencode 配置文件的层级（优先级从低到高）：全局 `~/.config/opencode/opencode.json(c)` → 项目根 `opencode.json(c)` → 项目 `.opencode/opencode.json(c)` → 环境变量/内联 → 受管策略。Windows 系统级策略在 `%ProgramData%\opencode\`。密钥在 v2 中存于 `%USERPROFILE%\.local\share\opencode\opencode.db`，不要再依赖旧的 `auth.json`。

---

## 4. 落地步骤（建议顺序）

1. 把 `AGENTS-java-springboot-template.md` 复制到目标 Java 项目根目录，改名 `AGENTS.md`，替换占位符、跑通其中的构建/测试命令（**命令必须真实可执行**，AI 才会照做）。
2. 在项目根运行 `sync-ai-rules.ps1`，生成 Copilot / Junie / Cursor 入口；手动创建只含 `@AGENTS.md` 的 `CLAUDE.md`（如需要）。
3. opencode：在项目根放一份 `opencode.jsonc`（参考本目录 `opencode/opencode.jsonc` 与主仓 `.opencode/opencode.jsonc`），终端执行 `opencode`，用 `/init` 可让它扫描仓库再补全 `AGENTS.md`（生成后务必人工校对）。
4. VS Code：安装 Extension Pack for Java，复制本目录 `vscode/` 下的 `settings.json`、`launch.json`、`extensions.json` 到项目 `.vscode/`；确认 Copilot 已启用并能在对话中引用 `AGENTS.md` 或自动加载 `.github/copilot-instructions.md`。
5. IDEA：安装/启用 Junie 或 AI Assistant；确认其 Guidelines 指向 `.junie/AGENTS.md` 或根 `AGENTS.md`；按 `04-IDEA/README.md` 导入代码风格 XML 与必备插件。
6. 团队约定：把上述文件提交；在 CI 加 `sync-ai-rules.ps1 -Check`；每季度或技术栈升级（如 Spring Boot 小版本）时复审一次 `AGENTS.md`，删掉过时规则。

---

## 5. 参考来源（本地仓库 + 官方文档）

- 本地：`01-通用规范/AI协作规范/agents-md/`（AGENTS.md 标准官网源码，含 `AGENTS.md` 与 `Technical_Charter.pdf`）
- 本地：`01-通用规范/AI协作规范/awesome-copilot/`（`instructions/` 与 `skills/` 下大量可复用规则，含 `create-agentsmd`、`copilot-instructions-blueprint-generator` 技能）
- opencode 规则与指令：<https://opencode.ai/docs/rules/> 、<https://open-code.ai/en/docs/instructions>
- opencode v1→v2 配置路径与迁移：<https://open-code.ai/zh/docs/migrate-v1>
- JetBrains AI Assistant 支持的 Agent 与指令文件：<https://www.jetbrains.com/help/ai-assistant/agents.html>
- Junie Guidelines（`.junie/AGENTS.md` 查找顺序）：<https://www.jetbrains.com/help/junie/customize-guidelines.html> 、<https://www.jetbrains.com/zh-cn/help/ai-assistant/2026.1/junie-agent.html>
- JetBrains AI Assistant 项目规则类型：<https://www.jetbrains.com.cn/help/ai-assistant/configure-project-rules.html>
- GitHub 官方：如何写好 AGENTS.md（2500+ 仓库经验）：<https://github.blog/ai-and-ml/github-copilot/how-to-write-a-great-agents-md-lessons-from-over-2500-repositories/>
- 跨编辑器共享 AI 规则的实践与踩坑：<https://dev.to/izgorodin/share-ai-rules-across-editors-5agm>
