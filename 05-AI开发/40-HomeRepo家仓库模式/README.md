# 08-HomeRepo 家仓库模式（Home Repo Pattern）入门

> 一句话：**用一个专门的 Git 仓库作为“启动与导航中枢”**，把跨仓库共用的 skills、规则文档、术语/ADR 和工具集中在一处，再用一份“其他仓库指针”告诉 Agent 每个业务仓在哪、从哪 clone、改动前先读什么。Agent 从这个中枢启动，而不是困在单个业务仓里。
>
> 来源：Matt Pocock《The Home Repo Pattern》（AI Hero，2026-11 更新）。本文结合你本机的 JDK 21 / Spring Boot 4.1、opencode + VS Code + IDEA、多模块与公共基座场景改写，并与本库 `05`/`06`/`07` 已落地的内容做了分工，**不重复造权威源**。

---

## 1. 它解决什么问题

当你同时维护多个 Git 仓（例如 `cb-common` 公共基座、聊天应用 即时通讯、各业务 demo/项目）时，会遇到三类麻烦：

1. **配置与技能副本漂移**：同一份 Java 规范、测试要求、提交约定、skill，在每个仓里各复制一份；某次更新只改了其中一个副本，其余逐渐过期。
2. **跨仓需求缺少全局视图**：一个需求要同时改基座、业务仓、前端/接口约定，但从单个仓启动的 Agent 只看得到当前目录，容易漏改、重复造轮子。
3. **一次会话难以批量协同**：想在一个会话里规划并执行“跨多个仓的一组小步改动”，却要反复切换目录、重新交代背景。

Home Repo 的做法是：

- 一个**中枢仓**存放共享的 steering files（AGENTS 等）、skills、共享文档与工具；
- 中枢的 `AGENTS.md` 维护一份 **Other Repos 导航指针**；
- Agent 从中枢启动，需要时按指针就地访问或按需 clone 子仓。

```mermaid
flowchart LR
    H["🏠 Home Repo（中枢）<br/>skills / 共享规范 / 术语ADR / 工具<br/>AGENTS.md 含 Other Repos 指针"]
    H -->|"指针：路径 + remote + 提示"| A["cb-common 公共基座仓"]
    H --> B["聊天应用 业务仓"]
    H --> C["acme / demo 仓"]
    H --> D["其他子仓 …"]
    A -. "改动前先读该仓 AGENTS.md" .-> A
    B -. "专属构建/测试命令留在仓内" .-> B
```

> 注意：图里的箭头是“导航/访问”，**不是把业务代码搬进中枢**。每个子仓保留自己的代码、Git 历史、remote、issue 与专属配置。

---

## 2. 先分清四层：Home Repo 不是又一份规则副本

你已经有“全局配置 → 项目 AGENTS → 多工具同步”的体系。Home Repo 是在**多仓/团队共享**这一层补上的“导航与分发中枢”，不要把它和前几层混为一谈。

| 层级 | 典型位置（本机） | 管什么 | 本库对应 |
|---|---|---|---|
| ① 个人全局层 | `%USERPROFILE%\.config\opencode\AGENTS.md`、`~/.claude/skills`、`~/.agents/skills` | 你个人跨所有项目的默认偏好、通用技能 | `06` 术语表/加载机制；`02-opencode` |
| ② 项目级层 | 每个业务仓根的 `AGENTS.md`（及嵌套 `AGENTS.md`） | 该仓的构建/测试命令、模块边界、专属约定、差异下沉 | `05` Java 模板、`06` 写法与 examples、`check-agents.ps1` |
| ③ 团队/多仓中枢层（Home Repo） | 一个独立（或被指定为中枢的）Git 仓 | 跨仓共享 skills、通用规范、术语/ADR、工具，以及**其他仓库导航** | 本目录 `08`（起步阶段以索引/指针为主） |
| ④ 代码与历史层 | 各业务仓自身 | 源码、分支、提交、remote、issue、CI | 不动；Home 只通过指针访问 |

```mermaid
flowchart TB
    G["① 个人全局：~/.config/opencode/AGENTS.md 等<br/>我的默认偏好"]
    H["③ Home Repo 中枢：共享 skills/规范/ADR + Other Repos 指针<br/>可 Git 版本化、可团队共享"]
    P1["② 业务仓 A 的 AGENTS.md（专属命令/边界）"]
    P2["② 业务仓 B 的 AGENTS.md"]
    P3["② 业务仓 C 的 AGENTS.md"]
    G --> H
    H -. "导航到具体仓，进入后以该仓 AGENTS 为项目权威" .-> P1
    H -.-> P2
    H -.-> P3
```

三条边界原则：

1. **进入某个业务仓后，该仓的 `AGENTS.md` 仍是项目级权威**；Home 指针只负责“找到它、提示先读它”，不替代它。
2. **通用 Java/Spring 条款不要在 Home 里再手抄一份**。当前权威仍是 [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)，写法/层级/加载机制以 [`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md) 为准。Home 起步阶段只做**导航、索引和未来的分发容器**，避免出现两个互相漂移的事实源。
3. **全局文件是“个人默认”，Home Repo 是“可版本化、可共享给团队的工程资产”**。前者适合本机私有习惯；后者适合团队一致的 skills、规范与跨仓流程。

---

## 3. 什么时候值得用，什么时候不必

**值得开始（满足任意两条即可）：**

- 同时维护 **3 个及以上**真实代码仓，且存在跨仓改动（如公共基座升级影响多个引用方）；
- 同一套规范/skills 已经在多个仓里复制，更新时频繁漏改；
- 经常需要“从一个会话看清多个仓的状态、批量执行小步改动”；
- 想把个人经验沉淀成可 Git 跟踪、可共享给同事的中枢。

**暂时不必：**

- 只有一个主仓，或各仓彼此完全独立、几乎不跨仓协作；
- 你只是在整理参考资料（那继续用 `AI开发` 文档库即可，不必强行“运行一个 home”）；
- 团队尚未统一规范，过早做复杂分发只会增加维护负担。

> 最小价值版本不需要移动任何文件：**先建一份 Other Repos 指针，从中枢启动一次 Agent**，就能获得“全局地图 + 跨仓入口”的大部分收益。

---

## 4. Home Repo 的推荐目录结构

```text
ai-home/                         # 中枢仓（名字自取，如 ai-home / agent-home）
├── AGENTS.md                    # 中枢说明 + Other Repos 指针（核心文件）
├── README.md                    # 给人看的使用说明
├── skills/                      # 跨仓通用技能：每个技能一个文件夹，内含 SKILL.md
│   ├── java-spring-review/
│   │   └── SKILL.md
│   └── commit-convention/
│       └── SKILL.md
├── shared/                      # 跨仓共享文档（单一事实源的候选位置）
│   ├── java-spring/             # 通用 Java/Spring 条款、版本矩阵等
│   ├── glossary.md              # 术语表
│   └── adr/                     # 架构决策记录
├── docs/
│   └── areas/                   # 仓数量多了以后，按业务域拆分的指针文件（渐进披露）
├── tools/                       # 盘点/同步/体检等脚本（inventory、sync、check 等）
├── repos/                       # 【可选】把业务仓 clone 到这里并 gitignore；默认不使用
└── .gitignore
```

你现在的 [`../`](../README.md) `AI开发/` 库已经具备 `shared`（01 通用规范、05 模板）、`skills` 雏形（05 的 command/技能、06 脚本）、`docs`（各专题）、`tools`（`.ps1`）的大部分内容。因此有两条现实路线：

- **路线 A（推荐先做，零迁移）**：不新建仓，把 `AI开发` 当作“文档与模板中枢”的内容基础，在其中新增本目录 `08` 与一份**仓库导航**（指针指向真实业务仓）。它当前是外层 `项目基础包建设` 仓的子目录、没有独立 remote；是否独立成仓/推 GitHub 以后再定。
- **路线 B（更贴近原文）**：新建一个独立私有仓（如 `ai-home`），与各业务仓平级；把稳定共享件迁移进去，`AI开发` 作为教程/参考资料库保留或作为子目录。迁移需用 Git 保留历史并更新链接，属于独立小步任务，**需你明确确认后再做**。

---

## 5. 四步落地法（原文流程的本机适配）

> 原则：**先只读盘点和分桶，计划经你确认后再执行；移动已有文件、删副本、推送都不擅自做。**

### Step 1：盘点所有仓库（只读）

运行本目录的只读脚本，扫描开发根目录下的 Git 仓，输出路径、remote、分支、最近提交：

```powershell
# 扫描桌面下的代码仓（深度默认 4，遇 .git 即剪枝，不进入嵌套克隆）
powershell -NoProfile -ExecutionPolicy Bypass -File `
  "C:\Users\Administrator\Desktop\项目基础包建设\AI开发\40-HomeRepo家仓库模式\scripts\inventory-repos.ps1" `
  -Roots "C:\Users\Administrator\Desktop" `
  -OutMarkdown "C:\Users\Administrator\Desktop\项目基础包建设\AI开发\40-HomeRepo家仓库模式\参考资料\仓库盘点.md"
```

- 想同时看工作区是否脏，加 `-IncludeDirty`（会对每个仓执行 `git status`，稍慢）。
- 想盘点某个父目录下的独立克隆（例如 `AI开发/01-通用规范/AI协作规范`），直接把该目录作为 `-Roots`；默认剪枝逻辑会把“外层仓内部的第三方克隆”视为嵌套而不重复列出。

**完成标准**：每个发现的仓都被标记为“纳入指针 / 不纳入”，并确认中枢放哪、是否个人或团队共享、Agent 启动时加载哪个文件（`AGENTS.md` 还是 `CLAUDE.md`）。

### Step 2：把共享材料分四桶

对每个仓和用户级技能目录（如 `~/.claude/skills`、`~/.agents/skills`、opencode 配置目录）里的 `skills/*/SKILL.md`、`AGENTS.md`、`CLAUDE.md`、规范/术语/ADR 分类：

| 桶 | 含义 | 处置 |
|---|---|---|
| `shared` | 跨多个仓通用（Java 条款、提交规范、术语、通用 skill） | 迁入中枢，只保留一份最新版 |
| `duplicate` | 同一内容在多处重复 | diff 后保留最新/最完整版本，其余待迁移后删除 |
| `repo-specific` | 只属于某个仓（构建命令、模块边界、该仓专属约定） | **留在原仓**，中枢只指针 |
| `installed` | 来自已安装的公开 skill 市场/插件 | 保持已安装，不手工搬运 |

**完成标准**：每份材料恰好落入一个桶，重复项的“最新版本”有明确判断依据。

### Step 3：确认迁移计划与指针（先不执行）

生成一张“现在位置 → 目标位置”的移动表，以及中枢 `AGENTS.md` 草稿。指针每行一个仓：

```text
<名称>（一句话说明）: <本机绝对路径>。若缺失，从 <remote> clone。
需要时加提示，例如：改动前先读它的 AGENTS.md；它使用 JDK 21 / Spring Boot 4.1。
```

可直接复制 [`templates/AGENTS.home.template.md`](templates/AGENTS.home.template.md)。

**完成标准**：你批准移动表和指针内容（路径、remote、提示均已核实）。

### Step 4：执行（小步、可回退）

1. 建中枢仓与 `AGENTS.md`；若所用工具只加载 `CLAUDE.md`，在其中写一行 `@AGENTS.md` 指针（详见 [`../31-AGENTS专题/04-多工具适配与单一事实源.md`](../31-AGENTS专题/04-多工具适配与单一事实源.md)）。
2. 复制共享件，**保持每个 skill 文件夹整体完整**（`SKILL.md` 与其 `references/`、脚本等一起搬）。
3. 在每个子仓**新建本地分支**后，再移除已迁移走的副本；仓专属内容不动。
4. 中枢单独提交；**是否 push、何时 push 由你决定**。每个子仓的分支是否合并/推送也由你控制。
5. 验证：从中枢启动 Agent，让它只做“读取指针并说明访问计划”，不实际改代码；跑通一次跨仓只读分析。

---

## 6. 指针的两种放置方式

### 方式一：就地引用（推荐起步）

子仓保持在原位置，指针写绝对路径。优点是不移动现有工程、不改变 IDE 打开方式与 Git remote：

```text
cb-common（公共基座 starter/BOM，JDK21 + Spring Boot 4.1）:
C:/Users/Administrator/Desktop/.../cb-common
若缺失：git clone https://github.com/huangzhiqiu/cb-common.git
改动前先读该仓 AGENTS.md 与 docs/。
```

> 上面的 `...` 是占位，**务必用脚本盘点出的真实路径替换**；不要凭记忆填写不存在的目录。

### 方式二：clone 进中枢的 `repos/` 并 gitignore

适合希望 Agent 被限制在单一工作区边界、或需要沙箱/CI 自动拉取全部子仓的场景：

```text
ai-home/
├── AGENTS.md
├── repos/            # 已加入 .gitignore，不提交子仓代码
│   ├── cb-common/
│   └── messaging-app/
```

- 优点：所有代码在同一根目录下，Agent 的文件访问边界更简单，可自动 `git pull`。
- 代价：占用额外磁盘、需要处理子仓 remote/分支与重复克隆；你现有 IDE 工程路径可能变化。**起步不建议立即采用。**

### 仓数量变大：渐进披露

约 20 个仓以内，一个指针文件足够。超过后不要把几百个路径塞进每次都会加载的 `AGENTS.md`，改为按业务域拆文件，主文件只放域索引：

```markdown
## Other Repos

- 计费/支付/税务：见 [repos/billing.md](docs/areas/billing.md)
- 商城与移动端：见 [repos/storefront.md](docs/areas/storefront.md)
- 内部工具：见 [repos/internal.md](docs/areas/internal.md)
```

示例见 [`templates/repos-area.example.md`](templates/repos-area.example.md)。

---

## 7. 跨仓任务怎么跑

1. **从中枢启动会话**，先让 Agent 依据指针判断本次需求涉及哪几个仓、各自影响范围。
2. 要求它先出**跨仓实施计划**（每个仓改什么、分支名、依赖顺序、验证命令），确认后再动代码。
3. 每个仓使用独立 feature 分支；需要并行时用 git worktree（同一仓的多个工作目录），避免互相污染。多 Agent 并行的完整规范、Windows 陷阱与 VS Code/IDEA 操作见 [`../42-GitWorktree并行开发/README.md`](../42-GitWorktree并行开发/README.md)。
4. 每步小提交、跑该仓测试；公共基座版本变更要明确引用方升级顺序（这与你既有的 BOM/Enforcer/版本守卫方案一致）。
5. 跨仓改动完成后，在中枢或统一的变更记录里汇总各仓分支、测试结果与待合并项。

这与 [`../00-新手路线/README.md`](../00-新手路线/README.md) 的 Lv4（自动化工作流）/Lv5（工程化门禁）/Lv6（多智能体）对应：Home Repo 是“多仓协作”的组织层，门禁与子代理仍由各仓 CI、`check-agents.ps1`、`sync-ai-rules.ps1` 等承载。

> 中枢仓 `skills/` 目录里的技能如何编写、用 `npx skills` 安装、如何审计第三方技能，见 [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md)；Matt Pocock 技能集的离线快照与下载记录在该专题的 `参考资料/`。

---

## 8. 与现有 `AI开发` 库、Git 外层仓的衔接

- **当前 `AI开发` 是外层 `项目基础包建设` 仓的子目录**，第三方克隆已被 `.gitignore` 逐目录忽略（见外层 `.gitignore` 第 70–94 行），原创文档/脚本未被忽略。Home Repo 起步可以只在 `AI开发/08` 内做“导航与说明”，不改变这些约定。
- 若将来要把 `05` 模板/脚本、`06` 专题等迁到独立 `ai-home`：
  1. 先在新仓初始化并验证可访问；
  2. 用 `git mv`（同仓移动）或 `git subtree split`（拆出子目录保留历史）迁移；
  3. 批量更新 Markdown 相对链接、脚本内路径与 `.gitignore`；
  4. 小步提交、验证链接与脚本，再决定是否删除旧位置。
  这属于独立重构，**本次不执行**。
- 若要团队共享，中枢需要独立 remote（如 GitHub 私有仓）；推送、可见性、密钥扫描由你确认后操作。
- 全局 opencode 配置 `%USERPROFILE%\.config\opencode\AGENTS.md` 可写“个人默认 + 指向中枢”，但它不替代业务仓 `AGENTS.md`，也不承担跨仓指针的维护；opencode 对全局/项目文件的加载行为以 [`../31-AGENTS专题/术语表.md`](../31-AGENTS专题/术语表.md) 与官方文档实测为准。

---

## 9. Windows 与工具现实（重要）

- 官方开源 CLI [`@dkimura/home-repo-cli`](https://www.npmjs.com/package/@dkimura/home-repo-cli)（2026-12 核实为 0.5.0，MIT）提供 `home-repo init/add/sync/doctor`、`home-repo.yaml` 清单、托管块生成、skills 软链同步等能力，但其文档明确：**仅支持 macOS/Linux（含 WSL），不支持原生 Windows，且需要 Node.js ≥ 24**。
  - 你当前是 Windows 原生 PowerShell 7 + 日常 PowerShell 5.1，**不必为了这个模式强装 CLI**；用 `git`、本目录只读脚本和手工维护指针即可。
  - 若确实想用 CLI，可在 WSL 中运行，或等其官方支持 Windows；不要在未验证前把它的 `symlink` 行为当成 Windows 原生支持。
- Windows 路径在 Markdown 里建议用正斜杠（`C:/...`）或双反斜杠（`C:\\...`），避免转义问题。
- 含中文的 PowerShell 5.1 脚本需保存为 **UTF-8 with BOM**；本目录脚本已按此处理。
- **密钥安全**：不要让 Agent 读取 `.env`、密钥文件或把含 token 的 remote URL 写进中枢；历史 remote 若带凭据，先脱敏。中枢若推送到远端，先确认无敏感信息。
- 第三方 skill/hook 是可执行代码，安装前审查来源与权限（见 [`GitHub精选仓库-2026-12.md`](../00-新手路线/参考资料/GitHub精选仓库-2026-12.md) 的安全提醒）。

---

## 10. 30 分钟最小起步（零迁移、可回退）

- [ ] 1. 确定中枢位置：先用现有 `AI开发` 库（路线 A），或新建独立 `ai-home` 仓（路线 B）。
- [ ] 2. 运行 `inventory-repos.ps1`，得到真实仓库路径/remote/分支/提交。
- [ ] 3. 复制 `templates/AGENTS.home.template.md` 为中枢 `AGENTS.md`，只填 **3–5 个最常用仓**的指针与“先读 AGENTS”提示。
- [ ] 4. 从该目录启动一次 Agent，让它只做只读规划：列出它理解的仓库关系、跨仓影响与缺失路径，**不修改任何业务仓**。
- [ ] 5. 确认无误后，再决定是否进入 Step 2 的共享件分桶与迁移；迁移时每个子仓开新分支。
- [ ] 6. 把本次实际使用中遇到的问题补进本文“FAQ/坑”。

---

## 11. 常见问题

**Q：Home Repo 和 monorepo、git submodule 是什么关系？**
A：能合并成一个 monorepo 时，monorepo 更简单；公私仓混合、团队不接受 monorepo 时，用 Home Repo 做轻量导航。5–10 个仓也可以用 submodule 管理，但普通指针不要求子模块，且不会带来子模块更新的复杂度。

**Q：为什么不直接用 `~/.claude/skills` 或全局 AGENTS？**
A：用户级目录是“个人过渡方案”，不随 Git 版本化、团队无法共享、也难以在 CI/沙箱复现。Home Repo 是一个可提交、可评审、可共享的工程资产；全局文件仍可保留个人默认，二者不冲突。

**Q：AGENTS.md 还是 CLAUDE.md？**
A：写在你所用 harness 启动时实际加载的文件里。Claude Code 原生读 `CLAUDE.md` 时，可在其中写一行 `@AGENTS.md` 作为指针；opencode/VS Code/Copilot/Junie 等的加载差异见 `06` 与 `05` 的同步方案。

**Q：大概能管多少仓？**
A：原文经验是约 20 个以内单文件指针足够；更多时按业务域渐进披露；到数千仓且 skills 消费者极多时，再考虑 skills 市场/独立分发平台。

**Q：团队能用同一个 Home Repo 吗？**
A：可以，且这正是它的主要价值之一：大家共享同一套指针、规范与 skills。各成员本地路径不同时，指针可使用相对约定（如统一的 `~/repos/...`）或由各自的本地配置覆盖；不要把某个人的绝对路径当成团队唯一事实。

**Q：会不会和 `sync-ai-rules.ps1` 冲突？**
A：不会，职责不同。`sync-ai-rules.ps1` 解决“**同一个项目的 AGENTS 如何生成/同步给多种工具**”；Home Repo 解决“**多个项目/仓库之间如何导航、共享与跨仓协同**”。Home 里的共享条款若要分发到各业务仓，未来可由 sync 机制消费，但当前先以 `05` 模板为权威，不重复生成。

---

## 12. 参考来源

- Matt Pocock, *The Home Repo Pattern*, AI Hero（2026-11-12 更新）：<https://www.aihero.dev/the-home-repo-pattern>
  - 本库精读 + 可直接粘贴的四步搭建 Prompt（决策轮、批准前只读、逐行报告、400 仓阈值、跨仓 issue、CI 沙箱等原文增量）：[`参考资料/AIHero-HomeRepo精读与搭建Prompt.md`](参考资料/AIHero-HomeRepo精读与搭建Prompt.md)
  - 原文离线存档（英文，抓取转 Markdown，已优化重复目录/分组格式）：[`参考资料/AIHero官方原文链接`](参考资料/AIHero官方原文链接)
  - 中文翻译（学习用非官方译文，配置/命令保持英文原样）：[`参考资料/AIHero官方原文链接`](参考资料/AIHero官方原文链接)
- B站视频笔记（Matt Pocock 讲解，UP：ChHsich，8分54秒；含 `settings.json` 分发、私有 skills 目录、wiki+自制 CLI、Discord→修 bug 跨仓演示、monorepo 取舍、自动 clone 与迁移四步，并标注本库补充）：[`参考资料/视频笔记-B站-BV1BuWZ6REZ5-HomeRepo模式.md`](参考资料/视频笔记-B站-BV1BuWZ6REZ5-HomeRepo模式.md)
  - 原视频：<https://www.bilibili.com/video/BV1BuWZ6REZ5/> ｜ YouTube：<https://www.youtube.com/watch?v=hWe-j78vNpc>
- B站视频笔记（中文实操向，UP：五里墩茶社，9分38秒；含物理 monorepo／虚拟工作区／HomeRepo 三档适用边界、Antigravity 规则与 Skill 发现路径、“能力提供方仓→消费方仓→回源验证”跨仓实战，以及“能访问业务目录≠自动发现业务 Skill”的集中 vs 选择性引用决策，并标注本库补充与官方来源）：[`参考资料/视频笔记-B站-BV14RyRzFE5v-Antigravity实操与Skill发现.md`](参考资料/视频笔记-B站-BV14RyRzFE5v-Antigravity实操与Skill发现.md)
  - 原视频：<https://www.bilibili.com/video/BV14RyRzFE5v/>
- 中文解读（CSDN）：<https://blog.csdn.net/2301_80956187/article/details/170780639>
- `@dkimura/home-repo-cli`（0.5.0，MIT；仅 macOS/Linux/WSL，Node≥24）：<https://www.npmjs.com/package/@dkimura/home-repo-cli> ｜ <https://github.com/dkimura/home-repo-cli>
- Rulesync“独立输入根/多源合并”（集中规则源的另一种工程实现）：<https://github.com/dyoshikawa/rulesync>
- 本库衔接文档：
  - [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)
  - [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)
  - [`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md)
  - [`../00-新手路线/README.md`](../00-新手路线/README.md)
  - [`GitHub精选仓库-2026-12.md`](../00-新手路线/参考资料/GitHub精选仓库-2026-12.md)

---

## 13. 图解与完整样例

- **8 张 Mermaid 图解**（演进对比、启动边界、四步流程、跨仓时序、两种布局、基座发版依赖、规模演进、工具链关系）：[`图解HomeRepo.md`](图解HomeRepo.md)
- **可复制的脱敏样例仓 `examples/acme-home/`**（填好的 AGENTS、域索引、术语表、ADR、跨仓发版 skill、`.gitignore`、可选 CLI 清单）与逐文件导读：[`examples/README.md`](examples/README.md)
