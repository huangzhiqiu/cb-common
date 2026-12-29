# B站视频笔记：五里墩茶社《试试 Matt Pocock 备受欢迎的 Home Repo 工作模式》

> 整理日期：2026-12-28。
> 视频：<https://www.bilibili.com/video/BV14RyRzFE5v/>（BV14RyRzFE5v）
> UP 主：**五里墩茶社**，发布于 2026-11-24，时长 **9 分 38 秒**（接口实测 578 秒，单 P）。
> 配套参考：AIHero 原文 <https://www.aihero.dev/the-home-repo-pattern>；同专题前一篇讲解笔记 [`视频笔记-B站-BV1BuWZ6REZ5-HomeRepo模式.md`](视频笔记-B站-BV1BuWZ6REZ5-HomeRepo模式.md)。
>
> **可信度说明**：本机匿名调用 B 站播放器接口未返回字幕（`subtitles: []`，需登录/wbi 签名），也未取得逐字稿。下文事实主要来自**视频标题、UP 主官方简介、UP 主置顶评论**，并结合 AIHero 原文、Antigravity 官方文档与本库既有资料交叉整理。标注「**本库补充**」的内容不是视频原话，是结合你当前 Java/cb-common/多仓场景的落地建议与外部资料；具体按钮路径、命令与时间轴请以原视频为准。
>
> **关于“Pi 的 monorepo”**：简介原文为“先借 Pi 的 monorepo 分享这个模式的适用范围”，但 UP 主未在简介中展开 Pi 的全称与具体论据，本笔记**不臆测其指代**。社区存在面向多仓的“虚拟 monorepo”扩展（如 [`pi-monofold`](https://www.npmjs.com/package/pi-monofold)，用 `.pi/monofold.yaml` 清单把多个物理独立仓库折叠成受守卫的虚拟工作区），它可作为“不物理合并也能给 Agent 统一视图”的一种实现参考，但是否就是视频所指需对照原片确认。

---

## 1. 一句话主线

这一期是**中文实操向**的 Home Repo 落地演示：

> 多个项目共用同一套开发规则、资料和工具时，不要在每个仓重复维护；一个需求横跨几个独立仓库时，Agent 也不应被困在单个业务仓里。做法是用**一个固定的会话入口（Home）**集中维护共享工作环境，再用**导航说明每个业务仓的职责**；视频先用“Pi 的 monorepo”划清适用边界，然后在 **Antigravity** 里把 Home 配起来，并用“视频工具仓维护能力、博客项目消费能力、再回到工具仓验证”的真实跨仓任务跑通。

它和上一篇（Matt Pocock 本人讲解）的侧重不同：

| 维度 | 上一篇 BV1BuWZ6REZ5（Matt 本人） | 本篇 BV14RyRzFE5v（中文实操） |
|---|---|---|
| 视角 | 模式提出者的个人工作流与演进 | 第三方 UP 的工具落地 + 一个具体跨仓任务 |
| 工具 | 通用 Agent/`settings.json`/自制 CLI | 明确在 **Google Antigravity** 中配置 |
| 重点增量 | 配置分发、私有 skills、wiki+CLI、自动 clone、迁移四步 | **适用边界（monorepo/虚拟工作区）、业务 Skill 的“发现”问题、能力提供方与消费方分工** |
| 可直接抄的产物 | 迁移 prompt、仓库盘点思路 | 跨仓任务的协作分工与“集中 vs 选择性引用”的决策 |

---

## 2. 它解决的两个具体痛点

UP 主在简介里把问题拆成了两句，非常适合作为验收标准：

1. **重复维护**：多个项目共用开发规则、资料、工具，改动要在 N 个仓同步，容易漂移。
2. **跨仓无全局视图**：一个需求涉及几个独立仓库时，Agent 从哪个仓开始、先改哪里、改完去哪验证，缺乏导航。

Home Repo 的回答是：**把“共享的东西”收敛到一个会话入口，把“各业务仓的职责与路径”写成导航；Agent 从 Home 启动，按需进入对应仓库，而不是在每个业务仓里各放一套副本。**

```mermaid
flowchart LR
    subgraph PAIN["两个痛点"]
        P1["规则/资料/工具在 N 个仓重复<br/>改一处漏一片"]
        P2["跨仓需求：Agent 只看得到当前仓<br/>不知道先去哪、改完去哪验"]
    end
    H["Home 固定会话入口<br/>共享规则 + 技能 + 文档 + 导航"] --> R1["业务仓 A"]
    H --> R2["业务仓 B"]
    H --> R3["业务仓 N"]
    P1 -. 收敛单一事实源 .-> H
    P2 -. 导航指针 + 跨仓工作流 .-> H
```

> **本库补充**：这与 [`../README.md`](../README.md) 和 [`../40-HomeRepo家仓库模式/README.md`](../README.md) 里“个人全局层 / 团队中枢层 / 业务仓层”的划分一致。需要团队一致、可评审、可版本化的内容进 Home；只属于某个业务域的内容留在业务仓，避免“为了统一而把所有东西都搬空”。

---

## 3. 适用边界：物理 monorepo、虚拟工作区与 Home Repo 不是三选一

视频提到“借 Pi 的 monorepo 看清适用范围”。结合 AIHero 原文、Matt 本人视频与当前多仓工具生态，可以把“统一视图”拆成三个层级，它们解决的问题不同，也可以叠加：

| 形态 | 物理结构 | 统一视图怎么来 | 适合 | 主要代价/边界 |
|---|---|---|---|---|
| **物理 monorepo** | 多个项目真的放进同一个 Git 仓 | 天然共享依赖、CI、跨仓重构 | 同生命周期、同发布节奏、权限可合并、需要强原子提交 | 公私仓/权限边界、历史迁移、构建规模、组织决策成本高（Matt 在 Vercel 做 Turborepo 的经验也说明他并不排斥 monorepo） |
| **虚拟 monorepo / 多根工作区** | 仓库仍物理分离，用 manifest 或多根 workspace 把它们挂到一个会话 | 工具层提供统一文件树、路由写入、访问守卫（如 `pi-monofold`、Antigravity 多根工作区） | 想保留独立仓与权限，又希望 Agent 看到一组关联仓 | 多根工作区可能把所有文件夹当成**同一个 AI 上下文**，产生上下文串扰；写入/读取边界需要额外守卫 |
| **Home Repo** | 一个独立中枢仓，业务仓保持独立 | 中枢里的 `AGENTS.md` 指针、共享 skills/配置/wiki，Agent 从 Home 启动后按需跳转 | 多仓、跨仓需求频繁，但无法/不适合合并的团队；20–30 仓可平铺，更多则分类 | 导航与指针需要维护；Agent 跳转、自动 clone、跨仓提交仍需明确授权与流程 |

```mermaid
flowchart TD
    GOAL["目标：让 Agent 有全局视图且不重复维护"]
    GOAL --> Q1{"能否/是否愿意物理合并成一个 Git 仓？"}
    Q1 -- "能，且同生命周期/权限一致" --> MONO["物理 monorepo<br/>（依赖、CI、原子提交最强）"]
    Q1 -- "不能或代价大" --> Q2{"是否需要把多个仓同时挂进同一工具会话？"}
    Q2 -- "需要强统一文件树/路由写入" --> VIRT["虚拟 monorepo / 多根工作区<br/>（manifest + 访问守卫；注意上下文串扰）"]
    Q2 -- "只需要导航 + 共享能力，按需进入" --> HOME["Home Repo<br/>（指针 + skills/配置/wiki/工具）"]
    VIRT -. 可与 Home 叠加 .-> HOME
    HOME -. 也可作为多根工作区的一个根 .-> VIRT
```

> **本库补充（多根工作区的上下文串扰）**：第三方实测文章指出，Antigravity 的多根工作区（`.antigravity-workspace`，继承自 VS Code 的 `.code-workspace`）会把**整个工作区作为单一 AI 上下文**，模型在编辑器里发起请求时，候选上下文是所有已添加文件夹的并集；相似代码库之间容易“串台”（bleed-through）。因此：
> - 不要为了“让 Agent 看全”而把几十个仓无差别挂进同一个多根工作区；
> - 跨仓任务更适合“Home 会话 + 按需进入目标仓”，或用**目录级规则/作用域**隔离上下文；
> - 多根工作区适合少量强相关仓（如 `cb-common` 与其 demo），不适合把整个桌面都挂进去。
>
> 该结论来自社区博客（非 Google 官方），具体行为以 Antigravity 当前版本为准；官方规则与 Skill 发现机制见下一节。

---

## 4. 在 Antigravity 里落地 Home：规则与 Skill 到底从哪加载

视频是在 Antigravity 中实操配置。由于没有逐字稿，下面按 **Antigravity 官方文档**整理可核验的加载规则，作为“在 Antigravity 里配 Home”的准确底座（具体 UI 入口以你安装的版本为准）。

### 4.1 规则（AGENTS.md / GEMINI.md / rules）是“累积合并”，不是替换

Antigravity 从两个作用域发现规则，并把找到的规则**累积合并**进提示词：

- **工作区作用域**：在启动 `agy`（或打开 App/IDE）的文件夹、以及向上直到仓库根的各级父目录中的：
  - `AGENTS.md`、`GEMINI.md`；
  - `.agents/rules/*.md`。
- **全局作用域**：`~/.gemini/AGENTS.md`、`~/.gemini/GEMINI.md`、`~/.gemini/config/AGENTS.md`、`~/.gemini/config/GEMINI.md`、`~/.gemini/config/rules/*.md`（Windows 上 `~` 即 `%USERPROFILE%`）。
- **插件规则**：已安装插件包内的 `~/.gemini/config/plugins/<plugin-folder>/rules/` 会自动激活。
- **远程仓库**：附加的 GitHub 仓库里的 `AGENTS.md` / `GEMINI.md`，以及持久远程 `~/.gemini` 目录，会在远程会话中自动加载。

含义：如果 Home 仓是你的**启动工作区/仓库根**，放在 Home 根的 `AGENTS.md` 与 `.agents/rules/` 会进入每次会话；但业务仓里的规则，只有当业务仓处于“启动目录到仓库根的父链上”、被附加为远程仓库，或通过多根工作区/插件等方式纳入时，才会被加载。**仅仅把业务仓放在磁盘上、或在 Home 的导航里写了路径，并不会自动把业务仓的规则注入当前会话。**

### 4.2 Skill 的发现路径

Antigravity 的 Skill 是基于目录的包，典型结构为 `SKILL.md`（必需）+ `scripts/`、`references/` 等可选目录。两个作用域：

| 作用域 | 路径 | 生效范围 |
|---|---|---|
| 工作区/项目 | `<project-root>/.agents/skills/<skill-name>/SKILL.md` | 仅当前项目/工作区 |
| 全局 | `~/.gemini/config/skills/<skill-name>/SKILL.md` | 所有 Antigravity 产品与项目 |
| 跨工具共享 | `~/.agents/skills/` | 面向跨 Agent 工具的全局技能（部分文档提及） |

> 此外，`rules/` 目录下的文件需要带合法 YAML frontmatter 的 `trigger`；而根目录的 `AGENTS.md`/`GEMINI.md` 不需要 frontmatter，且始终激活。

```mermaid
flowchart TD
    START["从 Home 仓启动 Antigravity / agy"]
    START --> W["工作区规则与技能<br/>Home/AGENTS.md、Home/.agents/rules、Home/.agents/skills"]
    START --> G["全局规则与技能<br/>~/.gemini/AGENTS.md、~/.gemini/config/rules、~/.gemini/config/skills、~/.agents/skills"]
    START --> P["插件规则/技能<br/>~/.gemini/config/plugins/..."]
    W --> MERGE["累积合并进当前会话"]
    G --> MERGE
    P --> MERGE
    MERGE --> NAV["Home 导航：按指针进入业务仓"]
    NAV --> NEED["需要业务仓专属规则/技能时"]
    NEED --> HOW["显式接入：<br/>① 从业务仓启动/父链覆盖 ② 附加为远程仓<br/>③ 多根工作区 ④ 软链/复制到 Home 或全局 ⑤ 插件/安装脚本"]
```

> **本库补充（Windows 与多工具一致性）**：
> - 你在 Windows 上，`~` 是 `C:\Users\Administrator`；用 PowerShell 写路径时优先正斜杠或双反斜杠，含中文的 `.ps1` 存为 UTF-8 with BOM（与 42 专题一致）。
> - 同一套技能若要在 Claude Code、Codex、Antigravity、OpenCode 等之间复用，常见做法是把“事实源”放在 Home（或 43 专题的 `skills/`），再用软链/同步脚本映射到各工具的发现目录（如 `.agents/skills`、`.claude/skills`、`~/.gemini/config/skills`）。**软链在 Windows 上通常需要开发者模式或管理员权限**；同步脚本要幂等、可回滚。
> - 各工具的具体目录与 frontmatter 字段可能变化，落地前以官方文档与本机 `--help`/版本为准；技能编写规范、`description` 触发词与安全审查见 [`../../43-Skills技能体系/README.md`](../../43-Skills技能体系/README.md)。

---

## 5. 跨仓实战：能力提供方仓 → 消费方仓 → 回源验证

UP 主在简介与置顶评论中描述的真实任务分工是：

- **视频工具仓库**：维护某一项可复用能力（技能/脚本/工具），是“能力提供方”；
- **博客项目**：在实际内容生产中**消费**这项能力，是“能力使用方”；
- 同一个 Home 会话先按导航找到项目、完成修改，再**回到视频工具仓验证**（测试、改动沉淀、提交），形成“能力在一处演进、在多个业务场景复用、结果回源校验”的闭环。

```mermaid
sequenceDiagram
    participant U as 用户
    participant H as Home 固定会话（Antigravity）
    participant V as 能力提供方仓（视频工具）
    participant B as 能力消费方仓（博客）
    U->>H: 用某项能力完成一个内容/工程任务
    H->>H: 读取 Home 导航与共享规则，确定涉及哪些仓
    H->>V: 按需进入提供方仓，确认能力契约/定位实现
    H->>B: 在消费方仓应用能力、产出结果
    B-->>H: 返回产物或报错
    H->>V: 回到提供方仓补测试/修缺陷/沉淀通用改动
    V-->>H: 验证通过（小步提交、按授权推送）
    H-->>U: 汇报跨仓改动、验证结果与待确认项
```

> **本库补充（映射到你的 Java 多仓）**：
> - “能力提供方”对应 `cb-common`/starter 这类公共基座，“消费方”对应 `messaging-app` 等业务工程；公共能力的改动要回源到 `cb-common` 验证并发版，而不是只在业务仓里打补丁。
> - 跨仓并行改动可用 git worktree 隔离，见 [`../../42-GitWorktree并行开发/README.md`](../../42-GitWorktree并行开发/README.md)。
> - 发版前自检可复用 43 专题里的 `cb-common-release-check` 技能样例（[`../../43-Skills技能体系/examples/cb-common-release-check/SKILL.md`](../../43-Skills技能体系/examples/cb-common-release-check/SKILL.md)）。
> - 跨仓任务建议先对齐需求与验收（`grill`/`to-spec` 类流程），再动代码，避免在“提供方改接口、消费方未同步”的情况下产生半成品。
> - 视频未展示具体命令与文件，以上是依据 UP 简介/评论的**流程还原**；需要逐字操作请对照原片。

---

## 6. 重点：能访问业务目录，不等于 Agent 会自动发现里面的 Skill

这是本篇最值得单独记住的一点，UP 主在置顶评论里明确提出：

> “能访问业务目录，并不意味着所有 Agent 都会自动发现里面的 Skills。”

### 6.1 根因：发现机制是“按注册路径/作用域扫描”，不是“按文件系统可达”

Agent 能 `read` 某个业务仓里的文件，只代表它**有能力打开**；但 Skill 是否会被自动加载/出现在可用列表，取决于该工具是否把该目录列入扫描范围（工作区 `.agents/skills`、全局、插件、附加仓库等），以及技能的 frontmatter/元数据是否合法、是否被启用。

换句话说，下面两件事是分开的：

1. **可达性（access）**：Agent 有权限读目录、执行脚本；
2. **可发现性（discovery）**：Agent 的启动作用域、插件/索引、技能注册机制能在会话开始时把它加载进来。

把一个 `SKILL.md` 放进业务仓的任意子目录，而当前 Home 会话的扫描根是 Home，那么它可能既不在自动加载列表，也不会在模型按需检索时被稳定命中——这是一种**静默失效**：文件明明在，Agent 却“不知道它存在”。

### 6.2 让业务仓 Skill 被发现的几种方式

| 方式 | 做法 | 优点 | 注意 |
|---|---|---|---|
| **从业务仓启动/父链覆盖** | 在业务仓（或其上级到仓库根）启动 Agent，使 `.agents/skills` 落入工作区作用域 | 原生、零额外同步 | 与“从 Home 固定入口启动”的理念冲突，适合只处理单仓时 |
| **附加为远程/关联仓库** | 把业务仓作为 attached/remote repo 接入，使其 `AGENTS.md` 与技能被加载 | 适合云/远程会话，无需本地路径 | 依赖工具支持与凭据；远程技能的安全审查更严格 |
| **多根工作区** | 用 `.antigravity-workspace`/多根工作区把 Home 与业务仓一起挂入 | 一个会话看到多个仓 | 上下文串扰、扫描范围变大；需用规则/作用域收敛 |
| **软链/复制/同步到 Home 或全局** | 把业务技能链接或同步到 Home 的 `.agents/skills`、`~/.gemini/config/skills` 等 | Home 会话可直接发现，单一入口 | Windows 软链权限；复制会漂移，优先软链/脚本化同步并可回滚 |
| **在 Home 指针中显式声明** | 在对应业务仓的导航条目里写明“该仓技能位置、如何加载、何时调用”，让模型按需读取 | 不移动文件、保留业务仓自包含 | 属于“按需读取”而非自动注册；依赖模型遵守导航，需写清触发条件 |
| **插件/技能管理器安装** | 用插件市场、`npx skills add` 等把技能安装到受支持目录 | 标准化、可版本化、可分发 | 第三方技能是可执行代码，安装前审查来源与权限（见 43 专题） |

### 6.3 开放问题：集中接入 Home，还是留在业务仓选择性引用？

UP 主把这个问题抛给了观众，本库给出一个可操作的**混合决策**：不要二选一，按“复用范围 + 稳定性 + 敏感性”分流。

```mermaid
flowchart TD
    Q1{"该 Skill 是否跨多个仓复用？"}
    Q1 -- "否，仅本业务域使用" --> B["留在业务仓<br/>.agents/skills 或仓库约定目录"]
    Q1 -- "是" --> Q2{"是否含业务机密/内网流程，或随某业务高频变化？"}
    Q2 -- "否，通用且稳定（发版、评审、提交、通用 Java 规范）" --> H["集中进 Home/共享技能源<br/>走 Git 评审与版本化"]
    Q2 -- "是，强业务绑定或敏感" --> B
    B --> B1["在 Home 该仓指针中显式声明技能路径与加载方式<br/>或用软链/插件按需接入；不要假设放着就被发现"]
    H --> H1["Home 的 AGENTS.md/技能索引登记触发词与适用范围<br/>用同步脚本分发到各 Agent 目录"]
```

| 维度 | 集中接入 Home（共享） | 留在业务仓 + 显式引用（选择性） |
|---|---|---|
| 复用范围 | 跨多仓、跨团队的通用能力 | 单一业务域/单一接口/特定数据修复 |
| 演进节奏 | 稳定、低频变更，统一评审 | 与业务代码同生命周期、随版本快速迭代 |
| 敏感程度 | 可公开、无内网凭据与专属流程 | 含内网地址、凭据引用、专属审批/发布流程 |
| 发现可靠性 | Home 会话默认扫描，开箱即用 | 需父链/附加仓库/软链/导航声明等额外动作，否则可能静默失效 |
| 漂移与重复 | 一处维护；但需清理各仓旧副本 | 单仓自包含、与代码一起版本化；多仓重复时仍会漂移 |
| 典型例子 | 提交规范、代码评审、发版自检、通用 Java/Spring Boot 约束、traceId 日志 | 某业务专属的状态机操作、特定第三方系统对接、领域术语与数据修复脚本 |

> **本库补充（落地清单）**：
> 1. 给每个 Skill 维护明确的 `name` 与 `description`（触发词），否则即使被扫描，模型也难以正确选择；见 [`../../43-Skills技能体系/mattpocock技能逐个说明.md`](../../43-Skills技能体系/mattpocock技能逐个说明.md) 与 [`../../43-Skills技能体系/编写自定义Skill.md`](../../43-Skills技能体系/编写自定义Skill.md)。
> 2. 在 Home 的仓库指针里增加“**本仓技能**”字段（路径、加载方式、适用/不适用场景），把“发现”从隐式假设变成显式导航。
> 3. 对留在业务仓的技能，用脚本/CI 校验其目录位置、frontmatter 与引用链接，避免“文件存在但未注册”。
> 4. 技能脚本不得硬编码 token；凭据走环境变量或本机 Maven `settings.xml`，含内网信息的技能按仓库权限隔离。
> 5. 集中接入不等于把所有业务技能都搬空：**通用能力集中、业务能力就近**，并保留业务仓内的显式引用，是更可持续的混合形态。

---

## 7. 视频抛出的开放问题与 UP 主的结论

UP 主在置顶评论中向观众提问：

> “你是把 Skills 集中接入 Home，还是留在业务仓库里选择性引用？欢迎留言分享使用的 Agent、配置方法和遇到的问题。”

其个人结论是：这并非颠覆性创新，但属于一份很有价值的开发经验，**值得选两个项目亲自跑一遍**（而不是只停留在收藏）。

> 本库认同“小步验证”：先选两个强相关、跨仓协作真实存在的项目（例如 `cb-common` 与其一个消费方 demo/`messaging-app`），只落地“Home 指针 + 1 个共享技能 + 1 个跨仓任务”，跑通后再谈规模化。

---

## 8. 与本库的映射总表

| 视频/评论要点 | 本库对应 | 状态/下一步 |
|---|---|---|
| 固定会话入口 + 共享环境 + 业务仓导航 | [`../README.md`](../README.md)、`templates/`、`examples/acme-home/`、`home-repo.yaml` | 已落地；可补“本仓技能路径/加载方式”字段 |
| 用 monorepo 划清适用边界 | [`../README.md`](../README.md)“什么时候不必用”、[`AIHero-HomeRepo精读与搭建Prompt.md`](AIHero-HomeRepo精读与搭建Prompt.md) | 已覆盖物理 monorepo；本笔记补“虚拟 monorepo/多根工作区”一档 |
| Antigravity 中配置 Home | 本笔记 §4（依据官方规则/Skill 文档） | 可在 `30-模板与落地/` 增加 Antigravity 专属配置说明与同步脚本 |
| 视频工具仓维护能力、博客消费、回源验证 | 本笔记 §5；`cb-common`（提供方）↔ `messaging-app`/demo（消费方） | 可沉淀一条“公共基座改动→消费方验证→回源发版”的标准跨仓流程 |
| 业务 Skill 不会因可访问而自动发现 | 本笔记 §6；[`../../43-Skills技能体系/README.md`](../../43-Skills技能体系/README.md)、[`编写自定义Skill.md`](../../43-Skills技能体系/编写自定义Skill.md) | 新增“发现机制 + 集中/就近决策”；可在 Home 指针 schema 增加技能字段 |
| 多仓并行/隔离 | [`../../42-GitWorktree并行开发/README.md`](../../42-GitWorktree并行开发/README.md) | 已落地；注意多根工作区上下文串扰 |
| 技能安装与第三方审计 | [`../../43-Skills技能体系/参考资料/资料来源.md`](../../43-Skills技能体系/参考资料/资料来源.md)、mattpocock 离线快照 | 已落地；`npx skills add` 官方源当前网络受限时可用离线快照审计 |
| 迁移/盘点/自动 clone | 上一篇视频笔记 §7–§8、AIHero 精读 prompt、`scripts/inventory-repos.ps1` | 已落地；自动 clone/提交/推送仍需显式授权 |

---

## 9. 边界与未覆盖项

- **无逐字稿**：本笔记基于标题、UP 简介、置顶评论、官方文档与同源文章整理；视频中具体的 Antigravity 点击路径、配置文件名、命令与时间轴，请以原视频为准。
- **“Pi 的 monorepo”指代未确认**：简介未展开，本笔记只给出通用三档模型与社区参考（`pi-monofold`），不把它当作视频原话。
- **Antigravity 行为以官方当前版本为准**：规则累积、Skill 目录、远程仓库加载等可能随版本变化；第三方关于“上下文串扰”的博客为社区经验，非官方承诺。
- 视频中的带货/模型 API 推广链接与本方法论无关，已忽略；不构成对任何第三方服务的推荐。
- 大型团队仍需权限分级、技能签名、CI 校验、审计与合规审查；个人/小团队的轻量 Home 不能直接替代企业级治理。

---

## 10. 来源

- B站视频（UP：五里墩茶社）：<https://www.bilibili.com/video/BV14RyRzFE5v/>
- 同源 AIHero 文章：<https://www.aihero.dev/the-home-repo-pattern>
- Antigravity 官方文档 · Rules：<https://antigravity.google/docs/rules/>
- Antigravity 官方文档 · Customization discovery（规则/Skill 路径）：<https://antigravity.google/docs/customization-discovery/>
- Antigravity 官方文档 · `/learn`（Skill 与 Rule 目录）：<https://antigravity.google/docs/commands/learn/>
- 社区参考（虚拟 monorepo 扩展 `pi-monofold`）：<https://www.npmjs.com/package/pi-monofold>
- 社区参考（多根工作区上下文隔离，第三方博客）：<https://antigravitylab.net/en/articles/editor/antigravity-multi-root-workspace-ai-context-separation>
- 本库相关文档：
  - 上一篇视频笔记：[`视频笔记-B站-BV1BuWZ6REZ5-HomeRepo模式.md`](视频笔记-B站-BV1BuWZ6REZ5-HomeRepo模式.md)
  - AIHero 官方原文：<https://www.aihero.dev/the-home-repo-pattern>（本库不转载原文/全文翻译）
  - AIHero 精读与搭建 Prompt：[`AIHero-HomeRepo精读与搭建Prompt.md`](AIHero-HomeRepo精读与搭建Prompt.md)
  - Skills 专题：[`../../43-Skills技能体系/README.md`](../../43-Skills技能体系/README.md)
  - Worktree 专题：[`../../42-GitWorktree并行开发/README.md`](../../42-GitWorktree并行开发/README.md)
