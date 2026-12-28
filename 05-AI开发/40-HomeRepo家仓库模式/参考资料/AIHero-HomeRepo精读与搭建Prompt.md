# AI Hero《The Home Repo Pattern》精读与可复制搭建 Prompt

> 来源：Matt Pocock，**The Home Repo Pattern**，AI Hero，页面标注更新于 2026-11-12（约 7 分钟阅读）：<https://www.aihero.dev/the-home-repo-pattern>
> 抓取整理日期：2026-12-28。本文是**精读 + 本机适配**，不是原文逐字翻译；版权归原作者与 AI Hero 所有，仅作个人学习，引用请以原文为准。
> 定位：[`../README.md`](../README.md) 已系统覆盖 Home Repo 的概念、四步落地、四桶、渐进披露与 Windows 适配；本文只补**原文有、但本库尚未显式沉淀的增量**，并给出可直接粘贴给 Agent 的搭建 Prompt。原理部分不再重复。

---

## 1. 一句话与三个收益

原文对 Home Repo 的定义：**一个存放你的 skills、`AGENTS.md` 和共享文档的仓库，里面用指针指向你的其他仓库；Agent 在这个中枢里运行，需要时自行打开或 clone 对应子仓。**

它解决的核心矛盾是：一个特性横跨多个仓时，从单个仓启动的 Agent 只能看到当前仓，每个仓各自复制一套 skills 和 Agent 配置，且缺少跨仓全局视图。

原文给出的三个收益：

1. **一个地方放 steering files（引导文件）与工具**；
2. **一个地方运行所有 Agent**（统一会话入口）；
3. **在单个 session 里对多个仓做扫描式改动（sweeping changes）**。

> 与本库的对应：收益 1、2 由 [`../README.md`](../README.md) §2/§4 的四层边界与路线 A/B 覆盖；收益 3 对应 [`../README.md`](../README.md) §7“跨仓任务怎么跑”，并可结合 [`../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md`](../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md) 的先 Plan 后执行。

---

## 2. 最容易被忽略的“人机协作契约”

原文的搭建 Prompt 真正有价值的不是步骤清单（步骤本库已有），而是它对 **Agent 行为边界**的硬性约定。这些约定和你在团队分享里沉淀的“先对齐再自治、改动前 review”是同一套思想。

```mermaid
flowchart TD
    A["在仓库父目录启动会话"] --> B["只读：查文件系统 / git / gh<br/>宽搜索用 subagent"]
    B --> C{"还有未决决策？"}
    C -->|"是"| D["分轮提问：编号 + 推荐答案<br/>问题写成『是即可接受』<br/>依赖前一答案的问题排队"]
    D --> C
    C -->|"否"| E["输出移动表 + AGENTS.md 草稿"]
    E --> F{"用户批准 Step 3 计划？"}
    F -->|"未批准"| G["继续只读，不改动任何文件"]
    G --> E
    F -->|"已批准"| H["Step 4 执行：建仓/复制/子仓新分支删副本/提交"]
    H --> I["逐行报告结果、各仓分支、跳过项与原因"]
```

四条契约（原文措辞的中文整理）：

1. **事实自己查，只把“决策”带给人。** 文件系统、Git、`gh` 等事实由 Agent 自行获取；大范围搜索交给子代理，不要把能查到的东西抛给用户。
2. **决策分轮、编号、带推荐项。** 每个问题编号，并给出推荐答案；提问句式让用户回一个“是”就能接受。依赖某个尚未回答的问题，就排到后面的轮次，不提前假设。
3. **批准计划前全程只读。** 在 Step 3 的计划被明确批准之前，不创建、不移动、不删除任何文件。
4. **密钥留在原处。** 不读取 `.env` 及其他密钥文件；带凭据的 remote URL 不写进中枢。

执行阶段还要求**逐行回报**：移动表每一行的处理结果、在每个子仓创建的分支、以及任何被跳过的内容和原因。这与 [`../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md`](../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md) 的“改动可追溯、评审有清单”一致。

> 本机落地：只读盘点可直接用 [`../scripts/inventory-repos.ps1`](../scripts/inventory-repos.ps1)（不修改仓库、默认剪枝嵌套克隆）；只读体检可参考 [`../../30-模板与落地/opencode/opencode-doctor.ps1`](../../30-模板与落地/opencode/opencode-doctor.ps1)。脚本输出仍是“事实”，是否迁移/删除由人批准。

---

## 3. 可直接粘贴的四步搭建 Prompt（中文改写版）

> 用法：在**存放各业务仓的父目录**（或你指定的开发根目录）新开一个 Agent 会话，粘贴下面内容。它把原文的 Step 1–4 与本库的 Windows/JDK 21、PowerShell 5.1 现实结合。**首次运行请停在 Step 3，不要让它直接删副本或推送。**

```text
和我一起搭建一个 Home Repo：一个 Git 仓，集中存放我的共享 skills、
AGENTS.md 和共享文档，并通过指针指向我的其他仓库。我会从这个中枢启动 Agent。

## 工作方式

- 所有事实（文件系统、git、gh、远程信息）你自己查证；大范围搜索用子代理。
  只把需要我拍板的“决策”带给我，不要把能自己查到的信息抛给我。
- 决策分轮提出：每个问题编号，给出你的推荐答案，并把问题写成我回“是”即可接受；
  依赖某个尚未确定答案的问题，先排队，等前一轮确定后再问。
- 在我明确批准 Step 3 的计划之前，你只能读取，不得创建、移动、删除或提交任何文件。
- 密钥留在原处：不要读取 .env、密钥文件、含 token 的 remote URL；
  发现历史 remote 带凭据时，只报告位置，不把凭据写进任何新文件。
- 你运行在 Windows + PowerShell 环境；含中文的 .ps1 必须是 UTF-8 BOM，
  路径在 Markdown 中优先用正斜杠或双反斜杠。

## Step 1：盘点仓库（只读）

扫描我指定的开发根目录下的所有 Git 仓，跳过 node_modules、target、
.gradle、第三方克隆等依赖/嵌套目录。每个仓记录：本地路径、remote、
可见性（公开/私有）、最近一次提交日期、当前分支与是否有未提交改动（可选）。

优先复用只读脚本（若存在）：
powershell -NoProfile -ExecutionPolicy Bypass -File
  "<本库>/40-HomeRepo家仓库模式/scripts/inventory-repos.ps1"
  -Roots "<开发根目录>" -OutMarkdown "<本库>/40-HomeRepo家仓库模式/参考资料/仓库盘点.md"

第一轮必须向我确认：
1. Home Repo 要指向哪些仓（你推荐近期有提交、仍在维护的仓）；
2. 中枢放在哪里：新建一个与业务仓平级的私有仓，还是复用现有仓（推荐新建私有仓）；
3. 仅个人使用，还是团队共享；
4. 会话启动时实际加载哪个引导文件：AGENTS.md、CLAUDE.md，还是两者都要
   （以本机 opencode/VS Code/IDEA 的真实加载行为为准，不确定就实测）。

完成标准：每个发现的仓都被标记为“纳入/不纳入”，上述四个问题都有答案。

## Step 2：盘点共享材料（只读分桶）

跨“被选中的仓”和用户级技能目录（~/.claude/skills、~/.agents/skills、
opencode 配置目录等），列出：
- 每个 skill（含 SKILL.md 的文件夹）；
- 每个 AGENTS.md / CLAUDE.md；
- 每个面向 Agent 编写的文档：编码规范、术语表、ADR、共享流程。

每项恰好归入一个桶：
- shared：跨多个仓通用；
- duplicate：同一内容在多处重复，diff 后标注最新/最完整版本；
- repo-specific：只关于某个仓的代码、命令、领域；
- installed：来自已发布技能市场或插件，保持已安装。

完成标准：每个材料只落在一个桶，重复项的“最新版本”有判断依据。

## Step 3：给出计划，等我批准（本步不执行）

输出一张“现在位置 → 目标位置”的移动/保留表：
- shared 与 duplicate：迁入中枢，只保留一份最新版；
- repo-specific：留在原仓；
- installed：保持已安装。

同时给出中枢 AGENTS.md 草稿：开头一段简短说明，然后是 Other Repos 区，
每个仓一行指针，格式：
<名称>（它是什么）: <本地路径>。若缺失，从 <remote> clone。
需要额外提示时加一句，例如“改动前先读它的 AGENTS.md”“它使用 JDK 21 / Spring Boot 4.1”。
当仓数量超过约 20 个时，改为按业务域拆分文件，主 AGENTS.md 只放域级索引，
并在指针文件里链接各域（参考 templates/repos-area.example.md）。

把需要我确认的路径、remote、提示、移动表和 AGENTS.md 草稿一次性呈现。
在我明确回复“批准/执行”之前，不要进入 Step 4。

## Step 4：经批准后执行（小步、可回退）

1. 创建中枢仓与 AGENTS.md；若所用工具实际加载 CLAUDE.md，
   则在 CLAUDE.md 写一行指向 AGENTS.md（如 @AGENTS.md），不维护两份正文。
2. 复制共享项，保持每个 skill 文件夹整体完整（SKILL.md 与其 references、脚本一起搬）。
3. 对每个需要移除重复副本的子仓，先新建本地分支，确认迁移完整且测试/编译通过后，
   再删除已迁走的副本；仓专属内容不动。
4. 中枢单独提交；是否 push、何时 push 由我决定。子仓分支的合并与推送也由我控制。
5. 逐行报告：移动表每一行的结果、在每个子仓创建的分支、被跳过的项及原因。

完成标准：移动表每一行都有明确结果；所有改动可通过分支与提交回退。
```

> 与本库模板的关系：Step 3 的指针草稿直接用 [`../templates/AGENTS.home.template.md`](../templates/AGENTS.home.template.md)；业务域拆分用 [`../templates/repos-area.example.md`](../templates/repos-area.example.md)；示例结构见 [`../examples/README.md`](../examples/README.md) 与 `examples/acme-home/`。

---

## 4. 原文 FAQ 中本库未显式展开的增量

下表“本库现状”依据 2026-12-28 对 [`../README.md`](../README.md) 的核对；已覆盖的只标注位置，不重复展开。

| 原文结论 | 本库现状 / 增量建议 |
|---|---|
| **编码规范是第一个值得共享的文档**：一套通用规范可跨项目复用。 | 本库以 Java/Spring 模板为权威（[`../../30-模板与落地/AGENTS-java-springboot-template.md`](../../30-模板与落地/AGENTS-java-springboot-template.md)），但没有把“规范优先于 skill 分发”作为明确排序。可在中枢首次落地时**先迁编码/测试/提交规范，再迁 skill**。 |
| **理想终态是团队都用同一套、且随项目版本化的 skills；用户目录只是过渡。** | README §2/§11 已讲“个人全局 vs 可版本化共享”，可补一句终态判断：`~/.claude/skills`、`~/.agents/skills` 适合个人临时，团队一致的技能应进 Home Repo 或独立技能仓。 |
| 指针可标注“可能过期”：如 `git pull to view latest, likely out of date`。 | 本库指针只含路径/clone/先读提示。建议对长期不活跃或由远程更新的仓加 **`git pull` 提醒**，并由盘点脚本的“最近提交日期”辅助判断新鲜度。 |
| **跨仓 issue 可统一查看，并按归属分流到对应仓。** | README §7 讲了跨仓实施计划，但未提 issue 工作流。可在中枢会话中让 Agent 汇总多仓 issue，再把每条放到它真正归属的仓；Issue 仍留在各仓（保留历史与 tracker）。 |
| 规模阈值更细：**约 20 个**仓用单文件指针；**约 400 个**时每仓一条指针已是过多决策负担，改用按业务域的渐进披露；**数千个**仓且 skills 消费者极多时，考虑 skills marketplace。 | README §6/§11 写了 20 与“数千/marketplace”，**缺 400 这一中间档**。建议在渐进披露章节补：20–400 用“域文件 + 每域若干指针”，400 以上评估分层索引/清单生成与 marketplace。 |
| **worktree：每个仓只 clone 一次，每个特性在该 clone 内开一个 worktree，多个 Agent 可并行同一仓。** | README §7 提到 worktree，可补“**单 clone + 多 worktree**”的精确模型，避免为每个特性重复 clone。 |
| **CI/软件工厂：把 Home Repo 放进沙箱，按需 clone 子仓；执行工厂的代码在 Home 或它指向的某个仓。** | 本库侧重本地 Windows 与人工执行，未覆盖 CI 沙箱。若以后做自动化流水线，Home 可作为“仓清单 + 拉取脚本 + 执行入口”，子仓在 CI 中按需 shallow clone。 |
| **不需要专门 CLI**：AGENTS 指针 + 现有工具即可起步；Home 也是放置连接外部服务的 CLI 与环境变量的好位置（密钥仍需安全保管）。 | README §9 已说明第三方 CLI 不支持原生 Windows；可补“**CLI 是后期可选增强，不是前提**”，避免为了模式强装工具。 |
| 指针两种落地：就地引用；或把仓 clone 进 Home 并 `.gitignore`。 | 已覆盖（README §6 方式一/二，`examples/acme-home/.gitignore`）。 |
| 5–10 个仓可用 submodule；普通指针不引入子模块复杂度；能 monorepo 就 monorepo，公私混合或团队不接受 mono 时用 Home。 | 已覆盖（README §11）。 |

---

## 5. 原文要素 ↔ 本库资产映射

| 原文要素 | 本库落点 | 状态 |
|---|---|---|
| 中枢 `AGENTS.md` + Other Repos 指针 | [`../templates/AGENTS.home.template.md`](../templates/AGENTS.home.template.md)、[`../examples/acme-home/AGENTS.md`](../examples/acme-home/AGENTS.md) | 已覆盖 |
| 按业务域渐进披露 | [`../templates/repos-area.example.md`](../templates/repos-area.example.md)、`examples/acme-home/docs/areas/` | 已覆盖；**示例有断链待补**（见 §7） |
| 只读盘点 | [`../scripts/inventory-repos.ps1`](../scripts/inventory-repos.ps1)（路径/remote/分支/提交，可选 dirty） | 已覆盖 |
| 四步流程、四桶、新分支删副本、push 由人决定 | [`../README.md`](../README.md) §5、§8 | 已覆盖 |
| 决策轮 / 只读闸门 / 逐行报告 | 本文 §2、§3 | **本次增量** |
| 400 仓阈值、跨仓 issue、CI 沙箱、pull 过期提示、worktree 单 clone | 本文 §4 | **本次增量** |
| 跨仓改动的 Plan 与自治边界 | [`../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md`](../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md) | 联动 |
| 跨仓改动后的独立评审 | [`../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md`](../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md) | 联动 |
| 大仓影响面/调用链分析 | [`../../41-Graphify代码图谱/README.md`](../../41-Graphify代码图谱/README.md) | 联动（Graphify 是单仓结构地图，不替代跨仓指针） |
| 单一事实源与多工具同步 | [`../../31-AGENTS专题/README.md`](../../31-AGENTS专题/README.md)、[`../../30-模板与落地/三工具共享AGENTS.md方案.md`](../../30-模板与落地/三工具共享AGENTS.md方案.md) | 权威分工 |

---

## 6. 与团队实践的闭环

原文的“批准前只读 + 分轮决策 + 批准后执行 + 逐行回报”，和 团队 分享里的几条是同一个闭环：

1. **先 Plan 对齐目标**：跨仓任务先用计划模式产出移动表/改动计划，避免 Agent 在多个仓里自主扩散改动（见 [Plan 与 Autopilot](../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md)）。
2. **小步重构、测试护航**：迁移共享件时保持 skill 文件夹完整、子仓开新分支、每步可编译测试（见 [重构提升可维护性](../../团队内部实践（仅本地留存）/03-重构提升复用性与可维护性.md)）。
3. **独立子代理评审**：迁移完成后用干净上下文的只读 reviewer 检查“是否误删仓专属文件、指针 remote/路径是否正确、是否有密钥泄漏”（见 [Subagent 评审](../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md)）。
4. **用图谱核验影响面**：对 Java/Spring 多模块仓，可在改动后用 Graphify 确认调用边与模块依赖，但注意 AOP/动态 SQL/反射等静态盲区（见 [`../../41-Graphify代码图谱/03-Java-Spring多模块实战.md`](../../41-Graphify代码图谱/03-Java-Spring多模块实战.md)）。

---

## 7. 待办与已知问题（本次不擅自扩大改动）

- **渐进披露示例的 3 个历史断链**：[`../README.md`](../README.md) §6 与示例导读引用了 `docs/areas/billing.md`、`storefront.md`、`internal.md`。当前 `examples/acme-home/docs/areas/` 只有 `billing.md`、`platform.md`，且 README 中 `billing` 的相对路径少了 `examples/acme-home/` 前缀。可按原文的“按业务域一个文件”结构：修正 billing 路径，并补齐 `storefront.md`、`internal.md`（或把链接改为“待建”纯文本）。**是否补示例页请确认。**
- **外层目录改名后的绝对路径**：2026-12-28 发现库根已由 `项目基础包建设/AI开发` 变为 `项目基础包建设/05-AI开发`。库内相对链接不受影响，但 README、脚本注释、盘点命令里写死的 `C:\...\AI开发\...` 绝对路径可能失效；外层 `.gitignore` 的 `AI开发/...` 忽略前缀也可能需要同步为 `05-AI开发/...`，否则第三方克隆可能不再被忽略。建议另起一个小步任务统一修正，并在改 `.gitignore` 前用 `git check-ignore -v` 与 `git status` 验证。
- 原文的完整英文 Prompt 与 FAQ 以官方页面为准；若文章后续更新（页面标注 Updated Nov 12, 2026），重新抓取并核对阈值数字与 CLI 表述。

---

## 8. 来源

- Matt Pocock, *The Home Repo Pattern*, AI Hero：<https://www.aihero.dev/the-home-repo-pattern>
- 原文离线存档（英文，抓取转 Markdown）：[`AIHero官方原文链接`](AIHero官方原文链接)
- 中文翻译（学习用非官方译文，配置/命令保持英文原样）：[`AIHero官方原文链接`](AIHero官方原文链接)
- 本库入口：[`../README.md`](../README.md) ｜ [图解 HomeRepo](../图解HomeRepo.md) ｜ [样例导读](../examples/README.md)
- 相关专题：[AGENTS 系统学习](../../31-AGENTS专题/README.md) ｜ [Graphify](../../41-Graphify代码图谱/README.md) ｜ [团队 AI 实践](../../团队内部实践（仅本地留存）/README.md)
