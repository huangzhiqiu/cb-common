# AI 开发最佳实践参考库（opencode · VS Code · IntelliJ IDEA × Java）

> 建立于 2026-12-25　|　最近重组：**2026-12-28（分段编号方案 B；目录更名为 `05-AI开发`）**　|　位置：`C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发`
> 内容：**20 个 GitHub 优质仓库的本地浅克隆（约 1.08 GB，不入库）**——`01–04` 工具/规范类 19 个、`70-外部仓库参考` 通用学习/指南类 1 个——+ 分类中文索引 + 一套已在本机实测、可直接复制落地的模板/配置/脚本，以及 AGENTS、Home Repo、Graphify、团队实践、Prompt Engineering 书单等专题。
> 目标：围绕 **Java（JDK 21 / Spring Boot 4.1 / Maven 多模块 / cb-common 公共基座）**，把通用规范与 opencode、VS Code、IDEA 工具规范沉淀为可复用资产，并通过一份 `AGENTS.md` 让多个 AI 工具共享同一套规则。
>
> 📖 **第一次读，或想把全部专题串起来：先看 [`全库知识地图与阅读路径.md`](全库知识地图与阅读路径.md)**（五层知识地图、五条阅读路径、端到端 AI 研发闭环、场景路由与脚本速查）。

---

## 0. 30 秒快速开始

> 命令按系统自带的 **Windows PowerShell 5.1** 验证；装了 PowerShell 7 可把 `powershell -NoProfile -ExecutionPolicy Bypass -File` 换成 `pwsh -File`。

```powershell
$ai  = "C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发"
$app = "C:\path\to\your-java-app"   # ← 改成你的 Java 项目根目录

# 1) 复制 AGENTS.md 模板到项目根，按文件内注释替换占位符（模块名/命令/BOM/Nexus）
Copy-Item "$ai\30-模板与落地\AGENTS-java-springboot-template.md" "$app\AGENTS.md"

# 2) 以 AGENTS.md 为唯一事实源，生成 Copilot / Junie(含旧版位置) / Cursor 入口与 CLAUDE.md
powershell -NoProfile -ExecutionPolicy Bypass -File "$ai\30-模板与落地\sync-ai-rules.ps1" `
  -ProjectRoot $app -IncludeCursor -JunieLegacy

# 3) 复制 opencode 配置与 /commit 命令（本机 1.19.3 = V1，用默认 V1 模板；升 V2 前先看教程导读第 5 节）
Copy-Item "$ai\30-模板与落地\opencode\opencode.jsonc" "$app\opencode.jsonc"
New-Item -ItemType Directory -Force "$app\.opencode\command" | Out-Null
Copy-Item "$ai\30-模板与落地\opencode\command-commit.md" "$app\.opencode\command\commit.md"

# 4) 用 VS Code 时复制 Java 调试/扩展/设置与 formatter（已有 settings.json 请先手动合并，勿盲目覆盖）
New-Item -ItemType Directory -Force "$app\.vscode" | Out-Null
Copy-Item "$ai\30-模板与落地\vscode\extensions.json",`
          "$ai\30-模板与落地\vscode\launch.json",`
          "$ai\30-模板与落地\vscode\settings.json",`
          "$ai\30-模板与落地\vscode\eclipse-java-formatter.xml",`
          "$ai\30-模板与落地\vscode\eclipse-java-formatter-spring.xml" "$app\.vscode\"

# 5) 可选：对项目跑 opencode 只读体检（不修改、不升级、默认不联网）
powershell -NoProfile -ExecutionPolicy Bypass -File "$ai\30-模板与落地\opencode\opencode-doctor.ps1" -ProjectRoot $app
```

可选后续：VS Code 一键装扩展见 [`03-VSCode/README.md`](03-VSCode/README.md)；Maven `settings.xml` 用 [`30-模板与落地/maven-settings-template.xml`](30-模板与落地/maven-settings-template.xml)；IDEA 风格导入见 [`30-模板与落地/idea/README.md`](30-模板与落地/idea/README.md)。完整共享原理见 [`30-模板与落地/三工具共享AGENTS.md方案.md`](30-模板与落地/三工具共享AGENTS.md方案.md)，本机探测与待办见 [`30-模板与落地/本机环境体检与优化记录.md`](30-模板与落地/本机环境体检与优化记录.md)。

### 本机环境基线（2026-12-25 实测）

| 工具 | 实测版本/现状 | 本库适配 |
|---|---|---|
| JDK | Amazon Corretto **21.0.12**；另有 JRE 8u251 | VS Code `settings.json` 预填真实路径 |
| Maven | 无全局 `mvn`、无 `~/.m2/settings.xml` | 推荐 `mvnw.cmd`；提供 Nexus/阿里云模板 |
| VS Code | 仅 markdownlint、PDF；Java/Spring/Copilot/opencode 扩展未装 | 提供 `extensions.json` 与一键命令（不代装） |
| IDEA | **Community 2025.2.6.3** + Ultimate 2023.3.6；Junie 未装 | 风格 XML、插件清单、Junie/ACP/OpenCode_UI 说明 |
| opencode | scoop **1.19.3 = V1**；`opencode.db` 约 309 MiB | V1/V2 模板 + doctor 体检 + 教程导读 |
| PowerShell | 系统自带 **5.1**（助手会话的 7.6.4 不代表日常环境） | 脚本 UTF-8 BOM、兼容 5.1，统一 `powershell -File` |

---

## 1. 从哪读起（按场景导航）

| 我想… | 直接入口 |
|---|---|
| 零基础系统成长、按关卡打卡 | [`00-新手路线/README.md`](00-新手路线/README.md)（Lv1–Lv6、[打卡清单](00-新手路线/打卡清单.md)、7 张插画） |
| 从零系统学 AGENTS.md | [`31-AGENTS专题/README.md`](31-AGENTS专题/README.md)（6 篇正文 + [速查卡](31-AGENTS专题/速查卡.md) + [样例](31-AGENTS专题/examples/README.md) + [体检脚本](31-AGENTS专题/scripts/check-agents.ps1)） |
| 让 AI 直接按我的 Java 规范干活 | [`30-模板与落地/AGENTS-java-springboot-template.md`](30-模板与落地/AGENTS-java-springboot-template.md) → 复制为项目 `AGENTS.md` → 跑 `sync-ai-rules.ps1` |
| 主力用 opencode | [`02-opencode/README.md`](02-opencode/README.md) 与 [learnopencode 教程导读](02-opencode/learnopencode教程导读与版本适配.md) |
| 主力用 VS Code | [`03-VSCode/README.md`](03-VSCode/README.md)（配置在 `30-模板与落地/vscode/`） |
| 主力用 IDEA | [`04-IDEA/README.md`](04-IDEA/README.md) 与 [`30-模板与落地/idea/README.md`](30-模板与落地/idea/README.md) |
| 多个代码仓统一导航 / 跨仓共享 | [`40-HomeRepo家仓库模式/README.md`](40-HomeRepo家仓库模式/README.md)（盘点脚本 + 中枢模板） |
| 让 AI 看懂中大型 Java 仓调用链 | [`41-Graphify代码图谱/README.md`](41-Graphify代码图谱/README.md)（CLI/skill/MCP + Spring 盲区说明） |
| 多个 AI 并行改同一个仓、隔离工作区 | [`42-GitWorktree并行开发/README.md`](42-GitWorktree并行开发/README.md)（一任务一 worktree、AI 最佳实践、VS Code/IDEA 操作、PowerShell 建仓脚本） |
| 把重复流程封装成可自动触发的技能 | [`43-Skills技能体系/README.md`](43-Skills技能体系/README.md)（SKILL.md 规范、skills CLI、mattpocock 技能集、Java 发版自检样例） |
| 落地 Plan/Autopilot、重构、子代理评审 | 团队内部实践资料仅本地留存、不随公开仓库分发；公开能力见 [`42`](42-GitWorktree并行开发/README.md)、[`43`](43-Skills技能体系/README.md) |
| 看外部视频/文章的最佳实践总结 | [`60-编程最佳实践/README.md`](60-编程最佳实践/README.md)（外部内容持续提炼、统一模板与索引） |
| 学 Prompt Engineering、找书与阅读顺序 | [`44-PromptEngineering书单/README.md`](44-PromptEngineering书单/README.md)（8 本提示工程 + 2 本延伸，逐本导读、选书决策、3 条阅读路径） |
| 按章节精读本地 AI 开发电子书 | [`80-AI开发书籍/README.md`](80-AI开发书籍/README.md)（6 本电子书去重后逐章总结 + 68 张内嵌 Mermaid，电子书原件仅本地留存） |
| 找综合 AI 学习路线/教程/资源整仓 | [`70-外部仓库参考/README.md`](70-外部仓库参考/README.md)（独立克隆索引，持续追加；首仓 liyupi/ai-guide） |
| 深挖通用规范原文 | [`01-通用规范/README.md`](01-通用规范/README.md) |
| 查 19 个克隆坐标、更新/瘦身/Git 忽略 | [`90-维护与仓库清单/第三方仓库清单.md`](90-维护与仓库清单/第三方仓库清单.md)、[更新瘦身与Git忽略.md](90-维护与仓库清单/更新瘦身与Git忽略.md) |

```mermaid
flowchart LR
  R["19 个 GitHub 克隆<br/>规范 · 工具 · 教程 · 范例"] -->|查阅、摘录规则| T["30-模板与落地<br/>AGENTS 模板 / 配置 / 脚本 / doctor"]
  L["02-opencode/learn-opencode<br/>中文实战教程 v2.6.7（离线）"] -->|章节地图与版本适配| T
  T -->|复制并裁剪| A["项目根 AGENTS.md<br/>唯一事实源（提交 Git）"]
  A -->|原生自动加载| O["opencode V1/V2"]
  A -->|sync 生成 / import| V["VS Code + Copilot + sst-dev.opencode"]
  A -->|.junie/AGENTS.md 或根文件| I["IDEA + Junie / Copilot / OpenCode_UI / ACP"]
  A -->|@AGENTS.md| C["Claude Code 等"]
```

---

## 2. 目录地图

编号按“分段”预留扩展，所有目录保持一级平铺（不设中间分组层，避免相对链接层级变化）：

```text
05-AI开发/
├── 00-新手路线/             小白六阶路线、打卡清单、阶段插画、调研资料
├── 01-通用规范/             Java 编码 / AI 协作 / Spring / Git（含 10 个克隆）
├── 02-opencode/            opencode 规范、教程导读（含 3 个克隆）
├── 03-VSCode/              VS Code + Java 规范（含 5 个克隆）
├── 04-IDEA/                IDEA 规范（含 1 个克隆）
├── 30-模板与落地/           ★可复制 AGENTS 模板、同步/体检脚本、Maven 与 IDE 配置
├── 31-AGENTS专题/          AGENTS.md 系统教程、术语速查、样例、体检脚本
├── 40-HomeRepo家仓库模式/   多仓导航中枢、盘点脚本、Home 模板与脱敏样例
├── 41-Graphify代码图谱/     本地代码知识图谱：安装/命令/Java 实战/原理风险
├── 42-GitWorktree并行开发/   多 Agent 并行工作区隔离、AI 最佳实践、IDE 操作、建仓脚本
├── 43-Skills技能体系/       Agent Skill 编写/安装/安全、skills CLI、mattpocock 技能集快照与 Java 样例
├── 44-PromptEngineering书单/ Prompt Engineering 书籍逐本导读、选书决策、阅读路径（纯原创笔记，无克隆）
├── 60-编程最佳实践/        外部视频/文章/演讲的结构化总结（编号索引 + 模板，持续追加）
├── 70-外部仓库参考/        通用学习/指南/资源类整仓克隆（独立索引 + 笔记，持续追加；首仓 liyupi-ai-guide）
├── 80-AI开发书籍/         电子书逐本逐章精读笔记（62 章 + 内嵌 Mermaid 图，电子书原件不入库）
└── 90-维护与仓库清单/       20 仓清单、更新瘦身、Git 忽略说明、重组方案归档
```

| 号段 | 用途 |
|---|---|
| `00` | 入门路线与打卡 |
| `10–19` | 与工具无关的通用规范（当前 `01` 为历史编号，方案 A 时再迁入 `10`） |
| `20–29` | 各 AI 工具 / IDE 规范（当前 `02–04`，方案 A 时迁入 `20/21/22`） |
| `30–39` | 可落地模板、脚本、规则体系（`30`、`31`） |
| `40–49` | 进阶方法与代码智能专题（`40` HomeRepo、`41` Graphify、`42` Git Worktree、`43` Agent Skills、`44` Prompt Engineering 书单，后续续号） |
| `50–59` | 内部团队分享、复盘、Prompt 库（`50`，后续按日期续号） |
| `60–69` | 外部编程/AI 最佳实践总结（视频、文章、演讲、开源解读），按篇编号 |
| `70–79` | 通用学习/指南/资源类第三方整仓克隆收藏（`70`，独立索引；区别于 `01–04` 的工具/规范克隆） |
| `80–89` | 本地电子书逐本逐章精读笔记（`80`，每章独立 + 内嵌 Mermaid；电子书原件不入库） |
| `90` | 仓库清单、维护、Git 说明、方案归档 |

> **单一事实源约定**：Java 完整条款以 `30` 主模板为准；AGENTS 概念与加载机制以 `31` 为准；多仓边界以 `40` 为准；Graphify 仅作代码结构地图（`41`）；同仓多 Agent 并行隔离与 worktree 操作以 `42` 为准；Agent Skill 的编写、安装、第三方技能安全与 skills CLI 以 `43` 为准；团队分享解读与 Prompt 聚合属于团队内部实践（仅本地留存），不另立公开权威条款；外部视频/文章的提炼与索引在 `60`，其可执行资产仍回链 30/31/40/42/43，不重复立规；**Prompt Engineering 书籍的选书、导读与阅读顺序以 `44` 为准**（只做书目信息与原创摘要，不复制书籍内容）；**本地电子书逐章精读笔记以 `80` 为准**（原创摘要 + 内嵌 Mermaid，电子书原件仅本地留存不入库）；通用学习/指南/资源类**原始整仓克隆**收藏在 `70`（只做索引、更新与许可登记，系统提炼走 `60` 或 `70/笔记`），全部克隆坐标、批量更新与忽略以 `90` 为准。

---

## 3. 时效、许可与维护

- 克隆与本机探测均为 **2026-12-25** 快照；配置字段、扩展 ID、规则加载位置若与最新版不一致，以官方文档和本机实测为准。
- 第三方仓库许可见各自 `LICENSE`；`02-opencode/learn-opencode/` 为 **CC BY-NC-SA 4.0**，仅个人学习、不随外层仓分发。本库原创文档/模板/脚本可按团队需要修改使用。
- 更新克隆、瘦身、外层 Git 忽略与精确提交纪律见 [`90-维护与仓库清单/更新瘦身与Git忽略.md`](90-维护与仓库清单/更新瘦身与Git忽略.md)；19 个仓库坐标见 [`90-维护与仓库清单/第三方仓库清单.md`](90-维护与仓库清单/第三方仓库清单.md)。
- 2026-12-28 分段重组的映射、校验结果与后续方案 A（克隆区改 `10/20/21/22`）见 [`90-维护与仓库清单/重组方案-2026-12-28.md`](90-维护与仓库清单/重组方案-2026-12-28.md)。
