# VS Code 与 IDEA 的 Worktree 操作指南

> 面向本机 **VS Code（Copilot/Agents）+ IntelliJ IDEA（Community/Ultimate）**。
> 命令行原理与最佳实践见 [`README.md`](README.md)、[`AI并行开发最佳实践.md`](AI并行开发最佳实践.md)。
> 以下步骤依据 2026-12 检索的官方文档整理；VS Code 的“编辑器内 worktree 支持”、Agents 窗口部分能力在文档中标注为**实验性**，菜单名称可能随版本变化，以你本机实际界面为准。

---

## 1. 先选对并行方式（VS Code 官方矩阵）

| 你的情况 | 推荐界面 | 文件隔离 | 典型结果 |
|---|---|---|---|
| 你亲手改代码，同时让 Agent 处理同仓侧边任务 | 编辑器 + Chat | 双方都改文件时用 **New Worktree**；Agent 只读时可同目录 | 在源代码管理里评审后提交/开 PR |
| 同仓委派多个独立任务（如一个 bug、一个特性） | Agents 窗口，或 Chat 的 Sessions 列表 | **每个会话一个 New Worktree** | 分别开 PR，或合并到同一共享分支 |
| 跨多个不同仓库并行（如 API + 前端） | Agents 窗口 | 独立仓库；需要保持主 checkout 干净时再各自 New Worktree | 按仓库分别评审、发布 |
| 协调一个跨两仓的改动（API 契约 + Web 客户端） | Agents 窗口多文件夹会话 / 保存的工作区 | 多文件夹会话；必要时每仓独立 worktree | 逐仓看 diff、协调 PR |

> **关键认知**：分开的聊天会话**不会自动隔离文件**。两个对话若都使用同一个文件夹，仍可能互相覆盖。并发改同一份代码时，必须为每个任务创建独立 worktree（或独立仓库）。

---

## 2. VS Code：Agents 窗口 / Chat 中创建 Worktree

### 2.1 前置条件

- 已配置 VS Code 的 AI 功能（Copilot 等）；
- 仓库至少有一次提交，且有可运行的测试命令；
- 首次使用建议先完成过单个 Agent 任务；
- 编辑器内的 worktree 支持在官方文档中为实验性功能（可能需要 Insiders 或特定开关）；稳定路径是用 Git 命令行/IDE 建 worktree 后，用 VS Code 打开对应目录。

### 2.2 方式 A：Agents 窗口并行委派（推荐用于多个独立任务）

1. 先把基线改动提交，保证每个新 worktree 从“干净且通过测试”的提交开始。
2. 打开 **Agents 窗口**，选择 **New Session**。
3. 选择 **This Computer** 与你的仓库文件夹，然后选择 **New Worktree**，并指定基线分支（如 `main`）。
4. 输入范围清晰的任务 Prompt（写明允许修改的文件、测试命令、不要动的区域），按 `Alt+Enter` 在后台启动。
5. 在同一 composer 中再次确认 **New Worktree** 与同一基线分支已选，提交第二个任务。
6. 在 Sessions 列表监控，或把两个会话并排对比进度。

官方示例 Prompt（可按 Java/Maven 改写）：

```text
Fix the dueBefore date filter in src/filters.js so tasks due on the exact
dueBefore date are included (inclusive comparison). Add a regression test
in test/filters.test.js and run npm test. Keep changes scoped to filtering
and do not modify server routes.
```

Java 版可改为：指定具体模块/包（如 `cb-common-log`）、运行 `.\mvnw.cmd -pl <module> test`、禁止改父 POM/其他模块等。

### 2.3 方式 B：编辑器 + Chat 视图（你要同时亲手写代码）

1. 在 VS Code 打开仓库。
2. Chat 视图点 **New Chat（+）**，在发送第一条消息前选择 **New Worktree**，再提交任务。
3. 要并行第二个任务时，通过 **Folder Location** 回到原文件夹，再 **New Chat → New Worktree**。
4. 用 Chat 顶部/侧边的 **Sessions** 列表切换；选中某个会话会把编辑器的文件夹位置切到该 worktree，可直接看文件、跑测试、看源代码管理 diff。

> **终端坑（官方明确提示）**：切换会话只会改变编辑器的文件夹位置，**已打开的集成终端仍停留在原来的工作目录**。运行构建/测试前先看终端提示符的路径，或新开一个终端。

### 2.4 评审、合并与清理

- **逐个评审**：在 Agents 窗口打开 **Changes**，选择 Branch 变更集；或在编辑器切到对应 worktree 看源代码管理。确认没有越界文件、测试断言有效。
- **在各 worktree 终端跑测试**，通过后再提交到该 worktree 分支。
- 独立任务：分别发布/开 PR。
- 确属同一变更要合到一个分支：在主工作区用 **Merge Changes**，或终端执行：

  ```powershell
  git merge --no-ff agent/<session-branch>
  ```

  合并后在合并分支上**重跑完整测试**；隔离 worktree 里通过，不代表合并后通过。冲突在主工作区解决，不要丢弃任一方需求，然后再合下一个分支。
- **清理已完成会话的 worktree**：定期执行命令面板 **Chat: Open Worktree Cleanup** 回收磁盘空间（分支仍保留）。也可用命令行 `git worktree remove` / `git worktree prune`。

### 2.5 跨仓库任务

- 跨多个独立仓库并行：用 **Agents 窗口**，每个仓库一个会话；Chat 视图只显示当前编辑器工作区的会话，跨仓需要切换窗口或用多文件夹工作区。
- 会话可按工作区分组（Filter Sessions → Grouping → Workspace）、按事项建 Group，或用 Inbox 模式只看待审批/待回答/待评审的会话。
- 若前端依赖后端新字段/接口，**不要在两个孤立会话里盲改**：先合 API 契约，或用多文件夹会话让 Agent 同时看到两个仓。

> 官方文档页（含界面截图）：<https://code.visualstudio.com/docs/agents/guides/parallel-agent-tasks>；worktree 细节见 <https://code.visualstudio.com/docs/agents/run/worktrees>。

---

## 3. IntelliJ IDEA：Worktrees 工具窗口

> 依据 JetBrains 官方《使用 Git 工作树》（2026-11-03 更新）。IDEA 把 **AI 驱动开发：在独立工作树中运行 AI Agent，防止覆盖本地未保存更改**列为首要用例之一。

### 3.1 打开 Worktrees 工具窗口

- `Alt+0` 打开 **Git** 工具窗口，若有多个 worktree 会出现 **Worktrees** 选项卡；
- 或主菜单 **Git → 工作树（Worktrees）**；
- 也可在 Git 日志中右键某个分支 → **打开工作树 / 从 `<分支>` 新建工作树**。

### 3.2 新建工作树

1. 在 Worktrees 选项卡点 **新建工作树（New Worktree）**，或菜单 `Git → New Worktree`。
2. 在对话框中设置：
   - **从分支（From branch）**：选择基线分支。
   - **新建分支（New branch）**：勾选并命名；**不能把同一分支同时检出到两个 worktree**。若源分支已被当前主工作区检出，IDEA 会提示创建新分支。
   - **项目名称 / 位置（Location）**：默认放在当前项目父目录下；建议与主仓库**同级**，不要嵌套在当前项目目录内。
   - **Copy local project setup（Beta）**：可复制 `.worktreeinclude` 列出的忽略文件（如 `.env`），或运行 setup 脚本（Beta）。
3. 点 **Create and Open Worktree**，IDEA 会把新 worktree 作为**独立项目窗口**打开。

> 远程分支作为源时，IDEA 会创建同名本地分支；若要新名字，勾选 New branch。

### 3.3 切换、删除、修剪、锁定

- **切换**：Worktrees 列表双击目标；或通过窗口头的项目微件 / `File → Recent Projects`。
- **删除**：选中 worktree → 删除。删除前确认改动已提交；主工作树和当前打开的工作树不能删。
- **修剪（Prune）**：若你手动删除了 worktree 目录，列表会标记“可修剪（prunable）”，点 **修剪** 清理 Git 内部记录并释放关联分支。
- **锁定（Lock）**：外部 `git worktree lock` 锁定后，IDEA 列表会显示锁定状态，防止移动/删除/修剪；解锁用 `git worktree unlock`。

### 3.4 两个 IDEA 特有坑

1. **不要嵌套创建 worktree。**
   官方明确：不建议在当前项目目录内创建（如 `Projects/mainProject/linkedWorktree`），IDEA 可能把它误判为多根项目，破坏 worktree 集成。放在同级目录（如 `Projects/app` 与 `Projects/app-agent-a`）。

2. **`.idea/workspace.xml` 被提交会导致多个 worktree 被识别为同一个项目。**
   该文件含唯一 `ProjectId`，复制到新 worktree 后会重复，IDEA 可能混淆。
   修复：
   - 关闭项目；
   - 删除各 worktree 里的 `.idea/workspace.xml`（或只删其中的 `ProjectId` 行）；
   - 重新打开生成新 ID；
   - 确保 `.idea/workspace.xml` 已在 `.gitignore`（本机建议同时忽略 `.idea/` 下的个人工作区文件，保留共享的代码风格/检查配置，具体取舍见 [`../30-模板与落地/idea/README.md`](../30-模板与落地/idea/README.md)）。

### 3.5 IDEA 与 AI 助手

- 在新 worktree 项目窗口中启动 Junie/Copilot 等 Agent，会话工作目录天然隔离；Agent 的提交、diff 评审走 IDEA 原生 Git 界面。
- 若使用命令行 Agent（opencode 等），在该 worktree 目录打开终端或用 IDEA 终端即可；注意终端路径与端口配置（见[最佳实践 §4](AI并行开发最佳实践.md#4-隔离的边界哪些共享哪些不共享)）。
- IDEA 文档说明：**目前支持包含单个 Git 仓库的项目使用 worktree**；多模块/多仓库项目中，每个 Git 根的 worktree 需分别管理。

> 官方文档（含截图）：<https://www.jetbrains.com/zh-cn/help/idea/use-git-worktrees.html>。

---

## 4. 图形操作与命令行等价对照

| 操作 | VS Code | IDEA | 命令行（PowerShell） |
|---|---|---|---|
| 新建（新分支） | Agents/Chat → New Worktree | Git → New Worktree → 勾选 New branch | `git worktree add ../app-x -b agent/x origin/main` |
| 基于已有分支 | New Worktree 选分支（需未被检出） | From branch 选择 | `git worktree add ../app-x <branch>` |
| 只读/历史分析 | 用命令行 detached | 用命令行 detached | `git worktree add --detach ../app-repro <commit>` |
| 查看列表 | 工作区/会话列表 | Worktrees 工具窗口 | `git worktree list` |
| 删除 | Worktree Cleanup / 源代码管理 | Worktrees → 删除 | `git worktree remove ../app-x` |
| 清理失效记录 | Worktree Cleanup | 修剪（Prune） | `git worktree prune -v` |
| 锁定/解锁 | 一般用命令行 | 列表锁定状态（外部 lock） | `git worktree lock/unlock --reason ...` |
| 移动 | — | — | `git worktree move <old> <new>` |
| 修复路径 | — | — | `git worktree repair` |

---

## 5. 截图与时效说明

- 本页未内嵌官方截图（原始图片为带时效签名的 CDN 链接，离线存档易失效）；需要看图时直接打开上述官方链接：
  - VS Code 并行 Agent 指南（含 Agents 窗口、跨仓会话截图）；
  - JetBrains 中文文档（含新建 Worktree 对话框、`.git` 文本文件、Worktrees 列表、`workspace.xml` 故障说明截图）。
- VS Code 的编辑器内 worktree、Agents 窗口部分功能在 2026-12 文档中仍为实验性；IDEA 各版本菜单措辞（如“工作树/工作区”）可能不同，但底层都是同一套 `git worktree`。
