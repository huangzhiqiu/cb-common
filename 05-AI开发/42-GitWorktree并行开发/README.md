# 42-Git Worktree 并行开发（AI Agent 隔离工作区）

> 建立于 2026-12-28。面向 **Java / Maven 多模块 + opencode / VS Code / IDEA** 场景，讲清楚 `git worktree` 是什么、怎么用，以及**多个 AI Agent 并行改同一个仓时的最佳实践**。
>
> 配套文档：
> - 方法论与踩坑清单：[`AI并行开发最佳实践.md`](AI并行开发最佳实践.md)
> - VS Code / IDEA 图形操作：[`IDE操作指南-VSCode与IDEA.md`](IDE操作指南-VSCode与IDEA.md)
> - 一键新建脚本（PowerShell 5.1+）：[`scripts/New-AiWorktree.ps1`](scripts/New-AiWorktree.ps1)
> - 资料来源与摘录：[`参考资料/资料来源.md`](参考资料/资料来源.md)

---

## 1. 一句话

`git worktree` 让**同一个 Git 仓库在磁盘上有多个工作目录，每个目录检出不同分支、拥有独立的工作区文件、暂存区（index）和 `HEAD`，但共享同一套对象库（objects）、引用（refs）和大部分配置**。

当你让多个 AI Agent 同时在一个仓库里干活时，给每个 Agent 一个独立 worktree，它们就不会在同一个目录里互相覆盖未保存的修改、争抢同一个暂存区或互相切分支。

> 它不是“再 clone 一份”：clone 会复制整套 `.git` 历史、远程和分支；worktree 只多一个工作目录，提交在各 worktree 之间即时可见，不需要先 push/fetch。

---

## 2. 心智模型：共享一个 `.git`，各自一个工作区

```mermaid
flowchart TD
    subgraph REPO["同一个仓库（共享 .git）"]
        direction TB
        OBJ["objects / refs / tags<br/>branches · stash · hooks · config"]
        MAIN["主工作区 main checkout<br/>目录：./app<br/>HEAD=main · index 独立"]
        WT1["链接工作区 agent/a<br/>目录：../app-agent-a<br/>HEAD=agent/a · index 独立"]
        WT2["链接工作区 agent/b<br/>目录：../app-agent-b<br/>HEAD=agent/b · index 独立"]
        OBJ --- MAIN
        OBJ --- WT1
        OBJ --- WT2
    end
    A1["Agent A 会话"] --> WT1
    A2["Agent B 会话"] --> WT2
    HUMAN["你自己的 IDE / 终端"] --> MAIN
```

关键点（官方文档与 Windows 实测一致）：

- **每个 worktree 私有的**：工作区文件、`index`（暂存区）、`HEAD`，以及少量内部引用（`refs/bisect`、`refs/worktree`、`refs/rewritten`）。
- **仍然共享的**：提交对象、分支、标签、`stash`、`.git/hooks`、默认 `git config`、远程地址。
- 因此 worktree **隔离的是“文件与暂存区”，不是全部运行时和 Git 状态**。`stash`、hook、端口、数据库、Docker 卷、本机权限都可能跨 worktree 互相影响——详见[最佳实践 §4](AI并行开发最佳实践.md#4-隔离的边界哪些共享哪些不共享)。

> 目录里的 `.git` 在链接工作区中通常是一个**文本文件**（内容指向主仓库的 `.git/worktrees/<name>`），而不是一个完整文件夹。IDEA 文档专门用图说明了这一点。

---

## 3. 和常见方案的区别

| 方案 | 隔离粒度 | 历史/远程 | 适合场景 | 主要代价 |
|---|---|---|---|---|
| 同一个目录多会话 | 无（共享文件、index、HEAD） | 同一份 | 只读提问、同一改动的连续讨论 | 两个 Agent 互相覆盖、串提交、被切分支 |
| 切换分支 / `stash` | 单工作区、串行 | 同一份 | 单人临时切分支 | 频繁 stash/pop、切分支后大量文件重建索引 |
| `git clone` 多份 | 完整副本 | 各自一套 `.git`、remote、分支 | 物理隔离、独立远程、CI 沙箱 | 占空间；分支/提交需 push/fetch 才能同步；依赖重复安装 |
| **`git worktree`** | 多个工作目录，共享 `.git` | 同一套 | **多 Agent / 多任务并行、紧急修复、并行评审** | 需管理分支与清理；忽略文件/运行时不自动隔离 |
| 容器 / 虚拟机 | 文件 + 进程 + 端口 + 数据库 | 可挂载/拷贝 | 强隔离、不可信代码、CI | 重、环境搭建成本高 |

> 对“多个独立任务、同一仓库、希望共享提交历史且节省磁盘”的 AI 并行开发，worktree 是性价比最高的中间方案。VS Code 官方《Work on tasks in parallel with agents》的选择矩阵也把“同仓多个独立任务”的文件隔离策略定为 **每个会话一个 New Worktree**。

---

## 4. 什么时候用，什么时候不用

### 推荐用

- 一个 Agent 修 bug、另一个 Agent 做特性，两者会改**不同文件**、可独立测试。
- 你自己在主工作区继续写代码，同时让 Agent 在旁侧目录跑一个耗时任务或重构。
- 并行审查多个 PR / 分支，不想打断当前工作区和本地数据库状态。
- 紧急热修：在独立 worktree 里处理，主工作区的半成品保持不动。
- 让 Agent 对某个历史提交做**只读复现/分析**（用 detached HEAD，不占用分支）。
- 长测试、复杂构建在一个目录跑，另一个目录继续开发。

### 不建议 / 先别用

- 任务是**只读分析、回答问题**：在当前目录即可，不必为它建 worktree（VS Code 矩阵：只读任务用同一文件夹）。
- 两个任务**强依赖同一共享契约**（都要改同一个 DTO、API 响应结构、公共模块）：先把共享改动落地并提交，让所有 worktree 从同一基线出发；否则合并时会大面积冲突。
- 跨仓强耦合的一次改动（API 与前端同时改）：优先用**多文件夹会话 / 保存的工作区**让 Agent 同时看到多个仓，或先合契约；每个仓内部仍可各自开 worktree。参见 [`40-HomeRepo家仓库模式`](../40-HomeRepo家仓库模式/README.md)。
- 需要进程、端口、数据库、权限级强隔离：worktree 不够，需要容器/沙箱或独立数据库实例。

---

## 5. 30 秒上手（PowerShell）

> 以下命令在 Windows PowerShell 5.1 / 7 均可运行；Git 建议 2.43+（报错文案更清晰），worktree 基础能力自 Git 2.5（2015）就有。

```powershell
# 0) 进入主仓库（建议先拉取最新基线）
cd C:\path\to\your-java-app
git fetch origin
git switch main            # 或你的集成分支
git pull --ff-only

# 1) 为 Agent A 建一个 worktree：同级目录 ..\your-java-app-agent-a，分支 agent/a
git worktree add ..\your-java-app-agent-a -b agent/a origin/main

# 2) 准备“被忽略的本地文件”（新 worktree 只有已提交文件，.env/target/node_modules 都没有）
Copy-Item .\.env ..\your-java-app-agent-a\.env   # 若有；只复制，不打印内容
# Java/Maven 依赖会在首次构建时下载；也可提前：
#   .\mvnw.cmd -q -DskipTests compile

# 3) 在新目录里启动 Agent，并把会话工作目录指向它
cd ..\your-java-app-agent-a

# 4) 查看所有 worktree
git worktree list

# 5) 任务完成、评审合并后，清理
git worktree remove ..\your-java-app-agent-a   # 有未提交/已跟踪改动时 Git 会拒绝
git branch -d agent/a                           # 分支已合并后删除
```

不想记参数时，用本库脚本（只做“建目录 + 建分支 + 可选复制 `.env` + 可选 lock”，**不自动安装依赖、不删除任何东西**）：

```powershell
# 在主仓库根目录执行
powershell -NoProfile -ExecutionPolicy Bypass `
  -File "C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发\42-GitWorktree并行开发\scripts\New-AiWorktree.ps1" `
  -Name auth -BaseBranch main -EnvFile .env -Lock
```

脚本会打印创建出的目录、分支和后续 Maven/Agent 步骤。

> 详细的“创建 → 准备环境 → 隔离运行 → 评审 → 合并 → 清理”闭环见[最佳实践 §2](AI并行开发最佳实践.md#2-完整生命周期)。

---

## 6. 常用命令速查

| 目的 | 命令 | 说明 |
|---|---|---|
| 新建 worktree 并建分支 | `git worktree add <path> -b <branch> [<start-point>]` | `<start-point>` 可写 `origin/main` |
| 基于已有分支建 worktree | `git worktree add <path> <branch>` | 该分支不能已被别的 worktree 检出 |
| 只读分析某提交（不占分支） | `git worktree add --detach <path> <commit>` | detached HEAD；适合排障/复现 |
| 列出所有 worktree | `git worktree list` | 含路径、提交、分支；`prunable` 表示目录已被手动删除 |
| 删除 worktree | `git worktree remove <path>` | 有**已跟踪文件改动或未跟踪文件**时拒绝 |
| 强制删除（谨慎） | `git worktree remove --force <path>` | 会丢弃未提交内容；**注意忽略文件不会被保护** |
| 清理失效元数据 | `git worktree prune -v` | 手动删目录后，清理 `.git/worktrees` 记录 |
| 锁定（防 prune/remove） | `git worktree lock --reason "agent running" <path>` | 移动盘/Agent 仍在跑时使用 |
| 解锁 | `git worktree unlock <path>` |  |
| 移动 worktree | `git worktree move <old> <new>` | 比直接挪目录安全 |
| 修复移动后的链接 | `git worktree repair` | 主仓库或 worktree 路径变化后 |
| 删除已合并分支 | `git branch -d <branch>` | 未合并时 `-d` 会拒绝；`-D` 强删需确认 |

> 命令行等价操作与 IDE 按钮位置见 [`IDE操作指南-VSCode与IDEA.md`](IDE操作指南-VSCode与IDEA.md)。

---

## 7. Windows 与 Java/Maven 多模块注意

1. **worktree 放在主仓库同级，不要嵌套在仓库目录内。**
   嵌套目录会被父仓当成未跟踪目录，测试运行器、lint、文件监视器可能把同一份代码扫两遍。IDEA 官方也明确：不建议在当前项目目录内创建 worktree，否则可能被识别成多根项目、破坏工作树集成。

2. **新 worktree 没有 `target/`、`~/.m2` 之外的构建产物，也没有 `.env`。**
   - `target/` 是被忽略的构建输出，首次编译会重建；Maven 本地仓库 `~/.m2` 是用户级共享，通常不用复制。
   - `.env`、本地 `application-local.yml`、证书、密钥等被忽略文件需**显式复制**；复制时不要把密钥打印到日志或提交。
   - 若用目录联接（`mklink /J`）复用 `node_modules` 之类，删除时先删联接本身（`rmdir <link>`），**不要**对含联接的目录直接 `rd /s` / `Remove-Item -Recurse`，避免递归进入目标。

3. **端口、数据库、中间件不隔离。**
   多个 Spring Boot 实例并行时，HTTP 端口、actuator 端口、数据库 schema/数据、Redis key、Kafka consumer group 都可能冲突。每个 worktree 用独立 `server.port`、独立数据库/schema 或独立 Docker 容器；集成测试不要同时绑定同一端口。

4. **不要让 Agent 在 worktree 里 `git switch` / `git checkout` 到别的分支。**
   一个分支同一时刻只能被一个 worktree 检出；Agent 自行切分支会破坏隔离。应在任务 Prompt 中明确“只在当前分支工作，不要切换分支、不要删除 worktree”。

5. **`stash` 是全局共享的。**
   一个 worktree 里 `git stash`，其他 worktree 也能看到并可能误 pop。需要保存半成品时，优先在**当前 Agent 分支做 WIP 提交**（或使用临时分支），不要依赖 stash。

6. **pre-commit / 自定义 hook 会在每个 worktree 并发执行。**
   共享 `.git/hooks` 意味着同一个 lint/测试门禁对所有 Agent 生效；如果 hook 里写死了主目录绝对路径、固定端口或共享缓存目录，并发时可能互相干扰，应改成相对路径/按 worktree 隔离的临时目录。

7. **IDEA 多模块与 `.idea/workspace.xml`。**
   若把 `.idea/workspace.xml` 提交进 Git，其中的唯一 `ProjectId` 会在多个 worktree 间重复，导致 IDEA 把它们误认为同一个项目。确保 `.idea/workspace.xml` 被 `.gitignore` 忽略（IDEA 官方故障排除建议）。

8. **清理前先救回“被忽略的本地文件”。**
   `git worktree remove` 只对“已跟踪文件改动 / 未跟踪文件”报错；**被 `.gitignore` 忽略的 `.env`、本地配置、`target` 等会被直接删除且不提示**。删除前先复制出需要保留的本地配置。

---

## 8. 与本库其他专题的关系

```mermaid
flowchart LR
    H["40 HomeRepo<br/>跨仓导航/中枢"] -->|每个业务仓内部<br/>可再开多个 worktree| W["42 Git Worktree<br/>同仓多任务隔离"]
    W -->|独立分支提交/评审| T["30 模板与落地<br/>AGENTS 规则/sync 脚本"]
    W -->|Plan 对齐后并行| P["50 团队 AI 实践<br/>Plan/Autopilot/Subagent Review"]
    W -->|Java 多模块构建/端口| J["30 Java 模板<br/>Maven/测试/提交规范"]
    W -->|大仓结构影响面| G["41 Graphify<br/>改动调用链核验"]
```

- **跨仓 vs 同仓并行**：HomeRepo（[`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md)）解决“一个中枢导航多个仓库”；worktree 解决“**同一个仓库**里多个任务/Agent 的工作区隔离”。跨仓的一次特性变更，通常是“每个相关仓各自一个分支/worktree”，并先合跨仓契约。
- **AI 工作流**：先 Plan 对齐目标与文件边界，再让 Agent 在独立 worktree 自治执行；完成后用独立子代理做代码评审（[`../团队内部实践（仅本地留存）/README.md`](../团队内部实践（仅本地留存）/README.md)）。
- **规则落地**：worktree 里同样加载项目根 `AGENTS.md`（[`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md)）；建议在 AGENTS 中写明“禁止切换分支/删除 worktree、端口与数据库隔离、提交前跑测试”等约束。
- **IDE**：VS Code 的 Agents 窗口 / Chat 会话可直接选 New Worktree；IDEA 有 Worktrees 工具窗口。详见 [`IDE操作指南-VSCode与IDEA.md`](IDE操作指南-VSCode与IDEA.md)。

---

## 9. 参考资料

- Git 官方中文文档：[`git-worktree`](https://git-scm.com/docs/git-worktree/zh_HANS-CN)
- VS Code 官方：[Work on tasks in parallel with agents](https://code.visualstudio.com/docs/agents/guides/parallel-agent-tasks)（2026-12-15）
- JetBrains IDEA 官方：[使用 Git 工作树](https://www.jetbrains.com/zh-cn/help/idea/use-git-worktrees.html)（2026-11-03）
- 实测陷阱（Git for Windows 2.54/2.56）：[Git worktree for parallel AI coding agents: setup and traps](https://tools.belchamber.us/articles/repositories-vcs/git-worktree-parallel-ai-agents/)
- 更多来源与摘录见 [`参考资料/资料来源.md`](参考资料/资料来源.md)。

> 时效说明：以上为 2026-12-28 检索整理；VS Code 的“编辑器内 worktree 支持”、Agents 窗口部分能力在官方文档中仍标注为实验性，实际以你的 VS Code 版本和官方最新说明为准。
