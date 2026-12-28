# 编写自定义 Skill（从 0 到可分发）

> 本篇解决：**什么时候该做成 Skill、一个合格的 `SKILL.md` 长什么样、怎么在 Java 项目里落地并被团队复用。**
> 概念与安装见 [`README.md`](README.md)；官方规范以 Anthropic 文档为准（见文末来源）。

---

## 1. 先判断：该不该做成 Skill

把一段内容沉淀成 Skill 前，先看它属于哪一类：

| 内容特征 | 推荐形态 | 原因 |
|---|---|---|
| 每次会话都必须遵守的硬规则（JDK21、禁 `git add -A`、模块边界） | `AGENTS.md` | 常驻上下文，不依赖触发 |
| 固定的一条命令/一句话模板（如 `/commit`） | Slash Command | 显式触发、逻辑简单 |
| **某类任务的完整流程**，含多步、脚本、判断分支、参考文档 | **Skill** | 按需加载、可带脚本与资源、可被模型自动匹配 |
| 需要连接外部系统/数据库/浏览器 | MCP Server | Skill 不提供新的工具通道 |
| 一整套可更新的能力包（多个 skill+command+hook） | Plugin | 分发与版本管理 |

一句话：**规则常驻 `AGENTS.md`，流程与工具封装成 Skill。** 一个 Skill 只做一类清晰的事；大而全的“万能技能”会因为 `description` 不精准而难以被触发，也难以维护。

---

## 2. 最小目录与 `SKILL.md`

```text
cb-common-release-check/
├── SKILL.md                 # 必需
├── scripts/
│   └── Check-ReleaseReadiness.ps1
└── references/
    └── release-checklist.md # 可选：详细发版步骤，正文引用
```

`SKILL.md` 由 **YAML frontmatter** 和 **Markdown 正文**组成：

```markdown
---
name: cb-common-release-check
description: 当需要发布、打包、上传 cb-common 到 Nexus，或在发版前做版本/环境/构建自检时使用。检查 JDK、Maven、pom 版本一致性、工作区改动，并可选运行 Enforcer 校验。
---

# cb-common 发版前自检

## 何时使用
- 用户说“发版 / 打包 / 上传 Nexus / release / 检查能不能发布”。
- 执行 `mvn deploy` 之前的前置检查。

## 步骤
1. 运行只读检查脚本（不会修改代码、不会 push、不会 deploy）：
   ```powershell
   pwsh -File scripts/Check-ReleaseReadiness.ps1 -ProjectDir <cb-common 根目录>
   ```
2. 若报告版本不一致或工作区有未提交改动，先与用户确认处理方式，不要自行提交或覆盖。
3. 需要真正验证构建时，再经用户明确同意执行：
   ```powershell
   .\mvnw.cmd -q -N validate
   ```
4. 全部通过后，按 [`release-checklist.md`](examples/cb-common-release-check/references/release-checklist.md) 执行发布。
```

### 2.1 frontmatter 字段

| 字段 | 必填 | 约束/说明 |
|---|---|---|
| `name` | 是 | 1–64 字符；小写字母、数字、连字符；不能以连字符开头/结尾、不能连续连字符；**建议与所在目录名完全一致**，不要用 `anthropic`/`claude` 等保留词。 |
| `description` | 是 | 建议 ≤1024 字符、非空。**必须同时写“做什么 + 什么时候用（触发场景/关键词）”**。这是模型决定是否加载该技能的唯一主要依据。 |
| `license` | 否 | 如 `MIT`、`Apache-2.0`。 |
| `compatibility` | 否 | 对运行环境的要求（如 Node、OS、特定工具版本）。 |
| `metadata` | 否 | 自定义键值（作者、版本、团队、标签等）。 |
| `allowed-tools` | 否 | 限定该技能可使用的工具（最小权限），如 `Bash`、`Read`、`Grep`。不同 Agent 支持程度不同，以目标工具文档为准。 |
| `model` | 否 | 指定建议使用的模型；非必要不写，避免锁定。 |

`description` 是最容易被忽略、却最影响命中率的字段。对比：

- ❌ 差：`description: 发版相关工具。`（没说何时用、能做什么）
- ✅ 好：`description: 当需要发布、打包、上传 cb-common 到 Nexus，或发版前检查 JDK/Maven/pom 版本/工作区改动时使用；输出只读自检报告，不自动 deploy 或 push。`

### 2.2 正文写作原则

1. **先给触发后的最小动作**，再给背景；模型执行时优先看前面的步骤。
2. 用**编号步骤 + 可复制命令**，命令注明工作目录、参数、预期输出。
3. 明确**禁止动作与确认点**：例如“不得自动 `git add -A`、不得 `mvn deploy`、不得 push，需用户明确同意”。
4. 给**失败处理**：常见报错对应的下一步（版本不一致、Enforcer 失败、Nexus 401/403）。
5. 控制长度：正文建议 **< 500 行**；更长的细节拆到 `references/`，在正文用相对链接引用，按需加载。
6. 脚本放 `scripts/`，不要把大段脚本内联在正文；脚本应**只读、可重复执行、失败有非零退出码和清晰提示**。
7. 不写密钥、不硬编码 Nexus 密码；凭据走环境变量或本机 Maven `settings.xml`。

---

## 3. 渐进披露的拆分示例

一个“发版技能”如果把 Nexus 配置、BOM 升级顺序、回滚方案、CHANGELOG 模板全塞正文，会很长。建议：

```text
cb-common-release-check/
├── SKILL.md                         # 只保留：触发条件 + 自检步骤 + 何时去读哪个文件
├── scripts/
│   └── Check-ReleaseReadiness.ps1   # 环境与版本只读检查
└── references/
    ├── nexus-deploy.md              # 发布配置、settings.xml、401/403 排查
    ├── bom-upgrade-order.md         # parent/BOM/starter 升级顺序
    └── rollback.md                  # 回滚与版本废弃策略
```

正文里写：“若 Nexus 返回 401/403，读取 `references/nexus-deploy.md` 后再处理。”——模型只在真的遇到该问题时加载对应文档。

---

## 4. 可运行示例：cb-common 发版前只读自检

> 完整文件已落地在 [`examples/cb-common-release-check/`](examples/cb-common-release-check/)。下面是核心脚本（PowerShell 5.1 兼容、UTF-8 BOM、**不修改文件、不提交、不发布**）。

```powershell
# scripts/Check-ReleaseReadiness.ps1
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$ProjectDir,

    [switch]$RunValidate
)

$ErrorActionPreference = 'Stop'
function Write-Ok($m)   { Write-Host "[OK]  $m" -ForegroundColor Green }
function Write-Warn($m) { Write-Host "[WARN] $m" -ForegroundColor Yellow }
function Write-Bad($m)  { Write-Host "[FAIL] $m" -ForegroundColor Red }

if (-not (Test-Path -LiteralPath $ProjectDir)) {
    Write-Bad "项目目录不存在：$ProjectDir"
    exit 2
}

# 1) JDK / Maven
$java = (& java -version 2>&1 | Select-Object -First 1)
if ($LASTEXITCODE -eq 0) { Write-Ok "Java：$java" } else { Write-Bad "未找到 java 或 JDK 异常"; exit 1 }

$mvn = (& mvn -v 2>&1 | Select-Object -First 1)
if ($LASTEXITCODE -eq 0) { Write-Ok "Maven：$mvn" } else { Write-Bad "未找到 mvn"; exit 1 }

# 2) 根 pom 版本（兼容 ${revision} 与字面版本）
$pom = Join-Path $ProjectDir 'pom.xml'
if (Test-Path -LiteralPath $pom) {
    [xml]$xml = Get-Content -LiteralPath $pom -Raw
    $version = $xml.project.version
    if (-not $version) { $version = $xml.project.properties.revision }
    if ($version) { Write-Ok "根 pom 版本：$version" } else { Write-Warn "未能从根 pom 解析版本（可能使用 CI 注入）" }
} else {
    Write-Warn "未找到 pom.xml：$pom"
}

# 3) Git 工作区状态（只提示，不自动提交）
if (Test-Path -LiteralPath (Join-Path $ProjectDir '.git')) {
    $dirty = git -C $ProjectDir status --porcelain
    if ($dirty) {
        Write-Warn "工作区有未提交改动（$((($dirty | Measure-Object).Count)) 个）；发版前请确认。"
    } else {
        Write-Ok "工作区干净。"
    }
} else {
    Write-Warn "不是 Git 仓库，跳过工作区检查。"
}

# 4) 可选：Maven validate（需要用户明确同意后再加 -RunValidate）
if ($RunValidate) {
    Write-Host "运行 mvn -q -N validate ..." -ForegroundColor Cyan
    Push-Location $ProjectDir
    try {
        & mvn -q -N validate
        if ($LASTEXITCODE -ne 0) { Write-Bad "validate 失败"; exit 1 }
        Write-Ok "validate 通过。"
    } finally { Pop-Location }
}

Write-Host "`n自检完成。以上为只读检查；deploy / push / commit 需用户明确确认。" -ForegroundColor Cyan
exit 0
```

使用：

```powershell
# 只做快速只读检查
pwsh -File .\scripts\Check-ReleaseReadiness.ps1 -ProjectDir D:\path\to\cb-common

# 额外跑 validate（仍不 deploy）
pwsh -File .\scripts\Check-ReleaseReadiness.ps1 -ProjectDir D:\path\to\cb-common -RunValidate
```

> 说明：脚本刻意**不执行 `mvn deploy`、`git commit/push`**。发布动作涉及 Nexus 凭据与版本不可逆，应在 `SKILL.md` 中要求 Agent 二次确认；这也符合本库“精确路径、小步提交、不擅自 `git add -A`”的约定。

---

## 5. 本地测试与分发

### 5.1 本地安装/验证

- 用 `npx skills add <本地目录或 git 源>` 安装到目标 Agent；或直接把技能目录放到对应 Agent 的 skills 目录：
  - Claude Code：`~/.claude/skills/<name>/`
  - opencode：`~/.config/opencode/skills/<name>/`
  - 通用：`~/.agents/skills/<name>/`
- 验证触发：在对话里用包含 `description` 关键词的话（如“帮我发版 cb-common”），看 Agent 是否自动加载；也可显式调用（若该 Agent 支持 `/<name>`）。
- 用 `npx skills list`（或对应工具的技能列表）确认名称、描述、目录正确。

### 5.2 团队共享

1. 源仓库建议放在 HomeRepo 的 `skills/` 或独立技能仓，目录名即 `name`，走 PR 评审。
2. 项目级使用时，把技能复制/软链到各仓的 Agent 技能目录，并在 `AGENTS.md` 写一句“发版流程见 `cb-common-release-check` 技能”。
3. 版本化：技能本身打 tag；`skills-lock.json` 锁定来源与 commit；升级前在一个 `42-GitWorktree` 隔离分支验证。
4. 共享术语/领域模型仍放 `CONTEXT.md`/`GLOSSARY.md`（见 `40-HomeRepo` 与 mattpocock 的 `domain-modeling` 思路），不要把领域词典塞进每个技能。

---

## 6. 提交前评审清单

- [ ] `name` 合法且与目录名一致，无保留词。
- [ ] `description` 同时说明“做什么 + 何时用”，含用户常用关键词。
- [ ] 正文步骤可直接复制运行，命令含工作目录与预期结果。
- [ ] 危险动作（deploy/push/删除/覆盖/`git add -A`）有明确确认要求。
- [ ] 无密钥、无硬编码凭据；脚本在 PowerShell 5.1（或目标 shell）可跑，文件编码正确。
- [ ] 长文档已拆到 `references/`，正文 < 500 行，相对链接有效。
- [ ] 已在至少一个真实任务上验证触发与输出，并记录失败案例。
- [ ] 团队共享版本有 tag/lock，变更有 changelog。

---

## 7. 参考

- Anthropic：[Agent Skills overview](https://platform.claude.com/docs/en/agents-and-tools/agent-skills/overview)
- Anthropic：[Authoring best practices](https://docs.anthropic.com/en/docs/agents-and-tools/agent-skills/best-practices)
- Anthropic Engineering：[Equipping agents for the real world with Agent Skills](https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills)
- `skills` CLI：<https://www.npmjs.com/package/skills>
- 本库：[`README.md`](README.md)、[`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md)、[`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md)、[`../42-GitWorktree并行开发/README.md`](../42-GitWorktree并行开发/README.md)
