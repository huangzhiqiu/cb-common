# AI 并行开发的 Worktree 最佳实践

> 本篇回答：**让多个 AI Agent 并行干活时，worktree 该怎么用、哪些坑必须提前防、完成后怎么安全合并。**
> 命令入门见 [`README.md`](README.md)，IDE 操作见 [`IDE操作指南-VSCode与IDEA.md`](IDE操作指南-VSCode与IDEA.md)。
> 内容综合 VS Code 官方并行 Agent 指南、JetBrains 官方文档，以及多篇 2026 年针对 AI Agent 的 worktree 实测文章（来源见[资料来源](参考资料/资料来源.md)）。

---

## 1. 一条核心原则

> **一个任务、一个 Agent、一个新分支、一个 worktree。**

```text
one task  →  one agent  →  one branch (agent/<task>)  →  one worktree (../<repo>-<task>)
```

- 每个并行任务有**明确的文件/模块边界**和独立分支，Agent 在自己的目录里编辑、构建、提交，不会看到或覆盖其他 Agent 的半成品。
- 分支名建议统一前缀，例如 `agent/<task-slug>`、`feat/<task>`、`fix/<task>`，便于列表识别、批量清理和评审。
- 不要让两个 Agent 共用一个 worktree，也不要让 Agent 在 worktree 里自行切到别人的分支——这正是 worktree 要避免的碰撞。

> 注意：worktree 解决的是**文件与暂存区碰撞**，不保证 Agent 写的代码正确。独立 worktree 只是把“互相踩”变成“各自提交、统一评审”，AI 产出仍需按 PR 标准审查（参见 [`../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md`](../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md)）。

---

## 2. 完整生命周期

```mermaid
flowchart TD
    A["1. 基线干净且最新<br/>fetch + switch main + pull"] --> B["2. 建 worktree/分支<br/>git worktree add ../repo-task -b agent/task origin/main"]
    B --> C["3. 准备被忽略环境<br/>复制 .env/本地配置 · 装依赖 · 独立端口/库"]
    C --> D["4. 可选 lock<br/>防止被 prune/误删"]
    D --> E["5. 给 Agent 清晰 Prompt<br/>文件范围/测试命令/禁切分支"]
    E --> F["6. Agent 自治执行 + WIP 小提交"]
    F --> G["7. 人工/子代理评审 diff，跑测试"]
    G --> H{"是否通过?"}
    H -->|"否"| E
    H -->|"是"| I["8. rebase 最新 main，合并队列逐个合入"]
    I --> J["9. 合并后全量测试/集成验证"]
    J --> K["10. 保存忽略文件 → remove worktree → 删分支"]
```

每一步的具体命令：

```powershell
# 1) 基线
git fetch origin
git switch main
git pull --ff-only

# 2) 新建（也可用 scripts\New-AiWorktree.ps1）
git worktree add ..\app-auth -b agent/auth origin/main

# 3) 环境（按需）
Copy-Item .\.env ..\app-auth\.env
# 用独立端口：在 .env / application-local.yml 中改 server.port、数据库 schema

# 4) 锁定（Agent 运行期间）
git worktree lock --reason "agent auth running" ..\app-auth

# 5) 把会话工作目录切到 ..\app-auth，再下发 Prompt

# 7) 评审：在该 worktree 跑测试、看 diff（VS Code 切到该文件夹或 IDEA 打开该项目）

# 8) 合并前同步主干
cd ..\app-auth
git fetch origin
git rebase origin/main
# 解决冲突后继续；冲突在本 worktree 内解决，不要在主目录里替 Agent 改

# 9) 合并（在主工作区，逐个进行）
cd ..\app
git merge --no-ff agent/auth      # 或走 PR/MR 流程

# 10) 清理
git worktree unlock ..\app-auth
# 先备份仍需保留的 .env/本地配置（remove 不会保护被忽略文件）
git worktree remove ..\app-auth
git branch -d agent/auth
```

---

## 3. 任务拆分：按“文件/模块边界”，而不是按“听起来不同的特性名”

两篇实践文章都强调：**两个任务是否真的独立，取决于它们会不会改同一批文件、共享同一套契约。**

- 优先让并行任务落在**互不重叠的目录/模块**：例如一个改 `order` 域的过滤逻辑，另一个新增 `export` 导出 helper 与路由。
- 如果两个任务都需要新的共享 DTO、API 响应结构、公共工具、BOM/版本升级或同一个数据库迁移，**先把共享改动做掉、合入主干并让所有 worktree 基于同一基线**，再并行拆分。否则多个 Agent 会各自发明一套契约，合并时冲突且语义不一致。
- Prompt 里显式写出“**允许改哪些文件/模块、不要动哪些区域**”。VS Code 官方建议：一旦 Agent 越界改了范围外文件，应停止并给出聚焦纠正，而不是放任两个会话继续碰撞。
- 对 Java 多模块，按 **Maven 模块/包**划界更有效：例如 `cb-common-log`、`cb-common-bom`、某个 `cb-xxx-starter` 各自独立任务；公共基座（BOM、Enforcer、版本守卫）的改动应串行或先合，避免多分支同时改父 POM。

> 反例：两个任务名字不同（“优化订单接口”“优化支付接口”），但都要改同一个 `CommonResponse`、全局异常处理或父 POM，这种“伪并行”应改为串行或先抽公共契约。

---

## 4. 隔离的边界：哪些共享、哪些不共享

这是 worktree 最容易被低估的部分。

### 4.1 仍然共享的 Git 状态（一个 Agent 能影响另一个）

| 共享项 | 风险 | 建议 |
|---|---|---|
| `stash`（储藏） | 一个 worktree 的 stash 对所有 worktree 可见；Agent 可能 pop 到别人的储藏 | 不用 stash 保存半成品；在 Agent 分支做 **WIP 提交** |
| `hooks`（`.git/hooks`） | 同一个 pre-commit/pre-push 门禁在每个 worktree 并发执行；写死绝对路径/固定端口/共享缓存会互相干扰 | hook 用相对路径、按 worktree 隔离临时目录与端口 |
| `config`（默认） | 普通 `git config` 写共享 `.git/config`，改 user.name/代理等会影响全部 | 需要独立身份时开启 per-worktree 配置：`git config extensions.worktreeConfig true`，再用 `git config --worktree ...` |
| 分支与标签 | 同一分支只能被一个 worktree 检出；分支删除受 worktree 占用保护 | 每个任务独立分支；不强行 `--force` 复用已检出分支 |
| 对象库/远程 | 提交、远程引用共享 | 这是优点（无需 push 即可在主区看到提交），但不要把未验证的提交当已发布 |

### 4.2 不被 worktree 隔离的“运行时资源”

worktree 只隔离磁盘上的工作文件，**不隔离**：

- 本地端口（HTTP、actuator、调试端口、数据库端口）；
- 数据库实例、schema、数据、Redis、MQ consumer group、外部测试服务；
- 本机环境变量、`~/.m2`、全局 npm/pnpm 缓存、Docker 容器与卷；
- Agent 对本机文件、网络和外部服务的权限（这属于审批/沙箱范畴，不是 worktree 能解决的）。

因此并行跑多个 Spring Boot 实例时，要给每个 worktree 独立端口与独立数据库/schema（或独立容器），集成测试避免同时绑定同一端口。VS Code 官方把这一条列为“保持并行会话不跑偏”的关键：**分开的 worktree 和仓库仍然共享本地端口、数据库和外部服务**。

### 4.3 新 worktree 里“不存在”的东西

新 worktree 是已提交文件的干净检出：

- 没有 `.env`、`application-local.yml`、证书、密钥；
- 没有 `target/`、`node_modules/`、虚拟环境、构建产物；
- 没有未跟踪的本地文件。

创建后应显式复制/生成所需本地配置并安装依赖。**不要把密钥内容打印到对话或提交记录**；复制文件用 `Copy-Item`，并确认 `.gitignore` 已覆盖这些文件。

---

## 5. 给 Agent 的行为约束（建议写进任务 Prompt / AGENTS.md）

可直接裁剪的约束片段：

```text
你在独立 Git worktree 中工作，当前分支为 agent/<task>。请遵守：
1. 只在当前目录和当前分支工作，不要执行 git checkout/switch、不要创建或删除 worktree、不要修改共享 .git/config。
2. 只修改本任务范围内的文件（允许清单：……；禁止改动：……）。若发现需要改动范围外的共享契约，先停下并说明，不要自行扩散。
3. 每完成一个可验证的小步骤就提交（WIP 提交可接受），提交信息遵循仓库约定；不要执行 push、合并、删除分支或强制推送。
4. 提交前运行本模块的构建/测试命令（例如 .\mvnw.cmd -q -DskipTests compile 与相关测试），并在结束时报告：改动文件、测试结果、剩余风险。
5. 不要读取或输出 .env、密钥文件内容；需要的配置通过已有本地文件读取，不要新建带密钥的提交。
6. 若需要固定端口或独立数据库，使用约定的端口/库名，不要占用其他 Agent 的资源。
```

为什么禁止 `git switch`：Git 会拒绝把已在别处检出的分支切到当前 worktree；但 Agent 可能尝试 `git checkout` 旧分支、`detached HEAD` 后忘记提交，导致改动随 worktree 删除而丢失。明确禁止可避免这类问题。

> 相关的 Plan 模式、Autopilot 边界与子代理评审见 [`../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md`](../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md) 与 [`../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md`](../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md)。

---

## 6. 评审、测试与合并：并行产出不等于可以同时合入

1. **每个 worktree 独立评审。** 看完整 diff、确认没有越界文件、测试确实断言了预期行为；AI 的提交信息不能替代代码审查。
2. **在各 worktree 内跑测试。** 隔离环境下通过，不代表合并后通过；多个分支同时改了公共模块、锁文件、父 POM 时，合并结果可能失败。
3. **合并前 rebase 到最新主干。** 若主干已有新提交，先 `git fetch origin && git rebase origin/main`，冲突在该 worktree 内解决并重新测试。
4. **用合并队列逐个合入，而不是并行 merge。** 推荐顺序：rebase → 测试 → 快进/`--no-ff` 合并一个分支 → 跑主干全量测试 → 再合下一个。冲突在主工作区或对应 worktree 解决，不要丢弃任一方需求。
5. **依赖锁文件冲突要重新生成，不要手工改锁。** Java 侧对应 `pom.xml` 依赖版本冲突时，用 Maven 重新解析（必要时结合 BOM/Enforcer）；前端锁文件（`package-lock.json`/`pnpm-lock.yaml`）以主干为基础重新执行包管理器安装命令生成，而不是手改 hash。
6. **合并后做一次集成验证。** 独立 worktree 的测试通过，不能保证多个分支合并后的组合可用；尤其跨模块 API、公共枚举、数据库迁移、消息契约，要在合并后的主干跑全量测试或集成测试。
7. **能走 PR/MR 就走 PR/MR。** 独立 bugfix/特性分别开 PR，便于 CI、评审、回滚；只有当两个任务确实属于同一个变更时，才合并到同一集成分支（VS Code 官方同样建议：独立任务优先分别开 PR，同一变更才合并到一个分支）。

---

## 7. 清理与数据安全

- **删除前先备份被忽略文件。** `git worktree remove` 只对“已跟踪文件的修改/未跟踪文件”报错；`.env`、本地配置、`target/` 等忽略文件会被一并删除且**没有二次确认**。需要保留时先复制出来。
- **Agent 仍在运行或目录在移动盘上时先 `lock`。** lock 可阻止 `remove` 和 `prune`；结束后 `unlock`。
- **手动删目录后用 `prune`。** 若直接在资源管理器删除 worktree 文件夹，`git worktree list` 会显示 `prunable`；`git worktree prune -v` 清理元数据，分支仍保留，确认合并后再 `git branch -d`。
- **Windows 目录联接（junction）的删除顺序。** 若用 `mklink /J` 把 `node_modules` 等链到共享缓存，删除 worktree 时先对联接本身执行 `rmdir <link>`（只删链接、不删目标），再删 worktree 目录；不要在联接还在时对整个目录递归删除。
- **分支删除要先移除 worktree。** 被某个 worktree 检出的分支无法删除（即使 `git branch -D`）；先 `remove`，再删分支。
- **误删恢复。** 若提交还在分支/对象库中，可通过 reflog、`git fsck` 等找回；但被忽略的本地 `.env` 不在 Git 中，删除后无法通过 Git 恢复，所以备份是唯一可靠手段。

---

## 8. 跨仓、团队与 CI

- **跨仓特性**：每个相关仓库各自开 worktree/分支；先合 API 契约/公共基座等共享改动，再让各仓 Agent 基于新基线并行。需要 Agent 同时看多个仓时，用 VS Code 多文件夹会话/保存的工作区，或 HomeRepo 中枢（[`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md)），而不是把多个仓塞进同一个 worktree。
- **团队统一**：把“一个任务一个 worktree、分支命名、端口/库隔离、禁止 Agent 切分支、合并队列”写进团队 `AGENTS.md` 或 CONTRIBUTING；worktree 脚本可放进仓库的 `scripts/` 或公共基座。
- **CI / 软件工厂**：CI 沙箱里通常是一次性 checkout，不必保留 worktree；若要在同一 Runner 上并行多个任务，可用独立 worktree 或独立容器，并确保端口、数据库、缓存目录隔离。worktree 适合本地多 Agent 交互，不等于完整沙箱安全边界。
- **权限**：worktree 不限制 Agent 的文件访问范围、网络和密钥；并发会话应分别配置审批级别与沙箱（VS Code 官方也明确提示审查 approvals 与 agent sandboxing）。

---

## 9. 一页 Checklist（可复制到任务模板）

```text
开工前：
[ ] 基线已 fetch 并更新到最新 main（或约定集成分支）
[ ] 任务边界清晰：允许改的模块/文件、禁止改的共享契约已写明
[ ] 共享改动（DTO/公共模块/迁移/BOM）已先合入，所有 worktree 同基线
[ ] 已创建独立 worktree 与 agent/<task> 分支
[ ] 已复制 .env/本地配置（不打印密钥）、完成依赖安装
[ ] 已分配独立端口、数据库/schema/缓存/消费者组
[ ] Agent 已被告知：禁止切分支/删 worktree/改共享配置/强推/合并

进行中：
[ ] Agent 按小步提交（WIP 可接受），提交信息符合规范
[ ] 没有依赖全局 stash；需要暂存时用分支 WIP 提交
[ ] hook/构建/测试使用相对路径与隔离端口，无并发冲突

完成后：
[ ] 已在该 worktree 跑通相关测试并查看完整 diff
[ ] 已做独立评审（含越界文件、密钥、范围外改动）
[ ] 已 rebase 最新主干并解决冲突、重新测试
[ ] 按合并队列逐个合入，合并后跑主干全量验证
[ ] 已备份需保留的忽略文件（.env/本地配置）
[ ] unlock → git worktree remove → 合并后删除分支
[ ] 手动删目录时执行 git worktree prune -v
```

---

## 10. 常见报错与处理

| 现象 / 报错 | 原因 | 处理 |
|---|---|---|
| `fatal: 'agent/a' is already used by worktree at ...`（旧版：`is already checked out at`） | 同一分支已被另一个 worktree 检出 | 给新任务建**新分支**；只读副本用 `git worktree add --detach` |
| `fatal: ... contains modified or untracked files, use --force to delete it` | worktree 有已跟踪改动或未跟踪文件 | 先提交/备份；确认丢弃才 `--force`。注意 `.gitignore` 文件不在此保护内 |
| `git worktree list` 中出现 `prunable` | 目录被手动删除，元数据残留 | `git worktree prune -v`；分支仍在 |
| `cannot delete branch ... used by worktree` | 分支仍被 worktree 占用 | 先 `git worktree remove`，再 `git branch -d` |
| 新 worktree 里变量缺失、连不上数据库 | `.env`/本地配置/依赖未复制，或端口/库冲突 | 复制配置、安装依赖、分配独立端口与 schema |
| Agent 报告切分支失败 / 提交“消失” | Agent 在 worktree 内 `switch` 到别的分支，或在 detached HEAD 提交 | 禁止切分支；WIP 提交到当前任务分支；detached 提交尽快转成分支 |
| 多个 Agent 提交串在一起、stash 互相出现 | 共用同一目录或共享 stash | 一任务一 worktree；用 WIP 提交替代 stash |
| 合并时 `pom.xml`/锁文件大面积冲突 | 多分支改了同一依赖/公共模块 | 先合共享契约；rebase 后用 Maven/包管理器重新解析生成锁文件，不手改 |
| IDEA 把多个 worktree 当成同一个项目 | `.idea/workspace.xml` 的 `ProjectId` 被提交并重复 | 关闭项目、删除各 worktree 的 `workspace.xml`（或删 `ProjectId` 行），并把它加入 `.gitignore` |
| Windows 删 worktree 后残留一个仅含 junction 的空文件夹 | 目录联接未先删除，`remove` 未清干净 | 先 `rmdir <junction>` 删链接，再删空目录；勿对链接目录递归删除 |

---

## 11. 参考

- VS Code 官方并行 Agent 工作流（选择矩阵、评审、合并、共享运行时、清理）：<https://code.visualstudio.com/docs/agents/guides/parallel-agent-tasks>
- JetBrains IDEA 官方 worktree 文档（AI 场景、`.git` 文件、嵌套目录、`workspace.xml` 坑）：<https://www.jetbrains.com/zh-cn/help/idea/use-git-worktrees.html>
- Git 官方文档：<https://git-scm.com/docs/git-worktree/zh_HANS-CN>
- 实测：[Git worktree for parallel AI coding agents: setup and traps](https://tools.belchamber.us/articles/repositories-vcs/git-worktree-parallel-ai-agents/)
- 任务拆分/合并队列/锁文件：[Parallel Coding Agents With Git Worktrees](https://www.promptise.com/guides/view/parallel-coding-agents-git-worktrees)
- 更多条目见 [`参考资料/资料来源.md`](参考资料/资料来源.md)。
