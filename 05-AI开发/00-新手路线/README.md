# AI 编程打怪升级路线（Java 后端 · opencode / VS Code / IDEA）

> 这是一条**从“会打开 AI 对话框”到“能把 AI 接入团队工程化流程”**的游戏化升级路线，配合本库 `01–06` 已沉淀的规范、模板、脚本和教程使用，不重复造轮子。
>
> - 建立日期：2026-12-26；最近整理：2026-12-29。工具行为变化快，版本类结论以 [`../31-AGENTS专题/术语表.md`](../31-AGENTS专题/术语表.md) 的核实表为准。
> - 配图是统一风格的**氛围插画**，用来建立阶段感；精确的操作步骤、命令和路径以正文链接的文档与你本机实测为准（插画不是软件截图，不代表真实界面）。

![AI 编程升级地图](images/00-map.png)

---

## 0. 开始前：这条路线为谁设计

**默认你具备**：基本 Java 语法、能在 IDE 里跑起一个类、知道 Maven/Git 是干什么的，但没有系统地把 AI 用于日常开发，或用了但感觉“时灵时不灵”。

- 如果你**连 JDK / IDE / Maven / Git 环境都还没装好**：没关系，[Lv1](#lv1-新手村--会对话能验证) 的“第 0 步”就是环境就绪检查，按链接的工具 README 装好即可。
- 如果你**已经是资深 Java、只是想补齐 AI 协作体系**：可以直接从 [Lv3](#lv3-组队--项目级上下文与小步闭环) 开始，把 Lv1–2 当自检清单。
- 如果你是**完全零基础、还没写过 Java**：建议先补 Java 语法与面向对象基础（本库 [`../01-通用规范/Java编码规范/`](../01-通用规范/Java编码规范/) 有风格与手册），AI 路线可以同步看，但 Boss 任务先从“读懂并修改几行代码”起步，不要直接上多模块工程。

> **先分清两条学习路线。**
>
> - **A. 用 AI 辅助写代码**：让 AI 更可靠地完成 Java 编码、测试、排错、重构、评审与提交，这是本路线的主线。
> - **B. 开发 AI 应用 / Agent 系统**：自己实现 RAG、Agent、MCP、评测和可观测平台；它是 Lv6 的可选延伸，不是新手第一课。
>
> 建议先把 A 路线走到 Lv3–Lv4，再按实际兴趣进入 B 路线。综合 AI 教程可看 [`../70-外部仓库参考/笔记/01-liyupi-ai-guide-知识库脉络.md`](../70-外部仓库参考/笔记/01-liyupi-ai-guide-知识库脉络.md)，但其中工具版本和模型动态时效性强，不能替代本库的 Java 工程规范。

> 本机参考（2026-12 实测，可能随升级变化）：JDK 为 Amazon Corretto 21.0.12；无全局 `mvn`，优先用项目自带 `mvnw.cmd`；opencode 为 scoop 安装的 V1 `1.19.3`；IDEA 为 Community 2025.2.6.3。以你机器实际 `java -version`、`opencode --version` 输出为准。

---

## 1. 一张图看懂六阶路线

```mermaid
flowchart LR
    L1["Lv1 新手村<br/>会对话 · 能验证"] --> L2["Lv2 学徒<br/>单点提效"]
    L2 --> L3["Lv3 组队<br/>项目级上下文 · 小步闭环"]
    L3 --> L4["Lv4 工匠<br/>多工具 · 命令与自动化"]
    L4 --> L5["Lv5 长老<br/>工程化 · 安全 · 团队推广"]
    L5 --> L6["Lv6 架构师<br/>多智能体 · 平台化"]
```

| 段位 | 一句话标志 | 通关 Boss | 预计投入（业余） |
|---|---|---|---|
| [Lv1 新手村](#lv1-新手村--会对话能验证) | 能把问题问清楚，并核对 AI 答案 | 独立完成一次“小修改 + 测试通过”，记录 AI 的一处错误 | 3–5 天 |
| [Lv2 学徒](#lv2-学徒--单点提效) | 用 AI 稳定完成解释、单测、排错、样板代码 | 为现有类补单测并发现一个真实边界问题 | 1–2 周 |
| [Lv3 组队](#lv3-组队--项目级上下文与小步闭环) | AI 懂你的项目，按 plan→小步→验证→提交工作 | 产出合格 `AGENTS.md`，全程小提交完成一个需求 | 1–2 周 |
| [Lv4 工匠](#lv4-工匠--多工具与工作流) | opencode/VS Code/IDEA 共用一套规则，会用命令/技能 | 三端规则同步且 `-Check` 通过，自定义一个命令或技能 | 1–2 周 |
| [Lv5 长老](#lv5-长老--工程化与团队) | 用脚本/CI/权限/评审把不确定性关进笼子 | 接入内容体检与副本漂移校验，写一页团队约定 | 1–2 周 |
| [Lv6 架构师](#lv6-架构师--自动化与平台化) | 把重复流程做成自动化/多智能体/平台能力 | 交付一个可复用命令、技能、脚本或最小多 Agent 流程 | 持续进阶 |

> 不必严格线性：Lv3 的 `AGENTS.md` 可以很早就建个简版，随 Lv4–5 逐步补全。**每一级的核心不是“学会某个工具按钮”，而是形成可验证的工作习惯。**

### 1.1 进阶专题什么时候解锁

不必按目录编号从头读。每个专题只在当前阶段遇到对应痛点时进入：

| 当前阶段 | 遇到的痛点 | 优先资料 | 不建议提前做的事 |
|---|---|---|---|
| Lv1–Lv2 | 不知道怎么问、怎么验证、怎么把 AI 结果变成测试 | [`../60-编程最佳实践/04-土豆姐提示词四阶路线.md`](../60-编程最佳实践/04-土豆姐提示词四阶路线.md)、[`../团队内部实践（仅本地留存）/Prompt模板合集.md`](../团队内部实践（仅本地留存）/Prompt模板合集.md) | 不要先安装一堆 Skill、MCP 或 Agent 框架 |
| Lv3 | 需求复杂、跨模块、计划容易跑偏 | [`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md)、[`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)、[`../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md`](../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md) | 不要给每个小修改都套 Spec Kit 或重型流程 |
| Lv3 选学 | 陌生大仓、调用链和影响面看不清 | [`../41-Graphify代码图谱/README.md`](../41-Graphify代码图谱/README.md)、[Java/Spring 实战](../41-Graphify代码图谱/03-Java-Spring多模块实战.md) | 不要把图谱结论当编译器事实，更不能据此直接删代码 |
| Lv4 | 同一流程反复输入、多工具规则漂移、想并行任务 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md)、[`../42-GitWorktree并行开发/README.md`](../42-GitWorktree并行开发/README.md)、[`../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md`](../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md) | 不要未审计就安装第三方 Skill/Hook；不要以为 worktree 隔离了密钥、端口和数据库 |
| Lv5 | 多仓、跨仓公共基座、CI/权限/团队推广 | [`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md)、[`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)、[`../31-AGENTS专题/scripts/check-agents.ps1`](../31-AGENTS专题/scripts/check-agents.ps1) | 不要把每个业务仓的专属命令复制到 HomeRepo 中枢 |
| Lv6 | 流程平台化、多 Agent、评估集、内部接入包 | [`../43-Skills技能体系/编写自定义Skill.md`](../43-Skills技能体系/编写自定义Skill.md)、[`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md)、[`../60-编程最佳实践/README.md`](../60-编程最佳实践/README.md) | 不要为了“多 Agent”而多 Agent；先确认有重复流程、可验证结果和人工审批点 |

---

## 2. 贯穿全程的核心心法

### 2.1 AI 协作闭环：把“聊完”变成“验证完”

```mermaid
flowchart TD
    A["1 明确任务与完成标准"] --> B["2 给足上下文：文件/报错/命令/约束"]
    B --> C["3 复杂改动先出方案（plan）"]
    C --> D["4 小步实现，限制改动范围"]
    D --> E["5 真实构建与测试验证"]
    E --> F{"通过？"}
    F -->|"否"| G["贴完整报错/失败用例，定位后再改"]
    G --> D
    F -->|"是"| H["6 人工 review diff，小步提交"]
    H --> I["7 复盘：是否沉淀为规则/脚本/测试"]
    I -. "下次自动携带" .-> B
```

AI 最危险的不是“答错”，而是**答错时语气依然自信**。所以“真实命令输出 + 人工看 diff”是这条路线所有关卡的共同底线。

### 2.2 每次任务先打包“上下文五件套”

模型不了解你的仓库，除非你告诉它。提问前先准备：

```mermaid
flowchart LR
    T["一个开发任务"] --> P["相关文件/模块路径"]
    T --> E["完整报错、堆栈、复现步骤"]
    T --> C["构建/测试命令与成功标志"]
    T --> R["编码约定与 AGENTS.md"]
    T --> D["完成标准与不能碰的禁区"]
```

### 2.3 按风险决定“放多少自主权”

```mermaid
flowchart TD
    Q{"任务风险与范围？"}
    Q -->|"解释/检索/样板/简单排错"| A["AI 辅助，人快速验证"]
    Q -->|"跨文件改动/新功能/重构"| B["先方案，再小步实现 + 测试 + review"]
    Q -->|"发布/数据库迁移/删数据/升级主版本/权限与密钥"| C["人主导，AI 只做方案、检查与清单，必须人工确认"]
```

### 2.4 三条不可妥协的铁律

1. **密钥、连接串、Token 不进对话提交物、不进 Git**；凭据放 `~/.m2/settings.xml`、环境变量或本地不入库文件。
2. **AI 生成的代码必须能构建、测试通过**；不允许通过删测试、弱化断言、`@Disabled` 来“变绿”。
3. **不擅自做高风险动作**：`git push --force`、`deploy`、升级 JDK/Spring Boot 大版本、批量删除、改已上线迁移，必须人工确认。

---

## 3. 六关详解

---

### Lv1 新手村 —— 会对话，能验证

![Lv1 新手村：第一次有效对话](images/01-first-chat.png)

**通关目标**：装好并确认工具可用；掌握“能得到可执行答案”的提问结构；养成核对而非照抄的习惯。预计 3–5 天。

#### 第 0 步：环境就绪检查

在 PowerShell 中确认（没有的项按对应 README 安装，不要求一次装全）：

```powershell
java -version          # 期望 21（本机参考 Corretto 21.0.12）
# 无全局 mvn 没关系，Maven 多模块工程优先用 .\mvnw.cmd -v
opencode --version     # 本机参考 1.19.3（V1）
git --version
```

- opencode 安装、V1/V2 差异与升级注意：[`../02-opencode/README.md`](../02-opencode/README.md)、[`../02-opencode/learnopencode教程导读与版本适配.md`](../02-opencode/learnopencode教程导读与版本适配.md)。
- VS Code + Java 扩展：[`../03-VSCode/README.md`](../03-VSCode/README.md)。
- IDEA + 插件/代码风格：[`../04-IDEA/README.md`](../04-IDEA/README.md)。

> 不建议在学习初期自行升级 opencode 大版本或 JDK/Spring Boot；先在当前稳定版本跑通，升级是 Lv5 的“有预案的变更”。

#### 打怪任务

1. 选一个你能运行的小工程（或新建最小练习工程），在 opencode / IDE 助手中打开它。
2. 让 AI 解释一个你本来就熟悉的类，核对它说的方法职责是否与代码一致——**故意找它有没有编造不存在的方法**。
3. 用“五要素”提一个真实小问题：
   - 目标：我要做什么、完成标准是什么；
   - 上下文：相关文件路径、技术栈版本；
   - 已尝试：我做过什么、结果如何；
   - 报错原文：完整堆栈/失败命令输出（不要只说“报错了”）；
   - 约束：不能改什么、用什么风格/依赖。
4. 让 AI 做一个**极小修改**（如加一个参数校验、修一个明确的小 bug），然后自己运行构建/测试，查看 diff。
5. 在笔记里记录：AI 哪一步是对的、哪一步需要你纠正。

#### Boss 战

独立完成一次“提问 → 修改 → 真实测试通过 → 看懂 diff”的闭环，并能指出 AI 给出的至少一处不准确或不适用的建议。

#### 常见坑

- 一句话需求（“帮我写个订单系统”）→ 得到无法落地的大段代码。**范围越小、上下文越具体，成功率越高。**
- 只看 AI 的文字“已完成”，不看终端输出和 diff。
- 在错误的工作目录启动 Agent，导致它找不到项目（排查见 [`../31-AGENTS专题/02-文件放哪-层级与加载机制.md`](../31-AGENTS专题/02-文件放哪-层级与加载机制.md) 第 7 节）。

#### 配套资料

- AGENTS 是什么（零基础）：[`../31-AGENTS专题/01-从零认识AGENTS.md.md`](../31-AGENTS专题/01-从零认识AGENTS.md.md)
- opencode 系统课导读：[`../02-opencode/learnopencode教程导读与版本适配.md`](../02-opencode/learnopencode教程导读与版本适配.md)

---

### Lv2 学徒 —— 单点提效

![Lv2 学徒：解释、测试与排错](images/02-debug-test.png)

**通关目标**：把 AI 用在最高频的单点任务上——解释代码、生成/补全单元测试、解读报错、生成样板与提交信息、给出重构建议，并始终用测试兜底。预计 1–2 周。

#### 打怪任务（每个都在真实代码上练）

1. **代码解释**：让 AI 画出某个复杂方法的执行步骤，或解释一段并发/事务代码的风险。
2. **单元测试**：选一个工具类/Service，要求 JUnit 5 + AssertJ + Mockito，覆盖正常、边界、异常分支；生成后**实际运行**。
   ```powershell
   .\mvnw.cmd test -Dtest=YourClassTest
   ```
3. **报错排查**：把完整失败堆栈、相关依赖版本贴给 AI，要求它先给“可能原因排序”，再给最小修复，而不是直接大改。
4. **样板与转换**：DTO/VO/Entity 转换、MapStruct、枚举、校验注解、正则等重复性代码让 AI 生成，但人工核对空值与边界。
5. **提交信息**：用 Conventional Commits 生成 `type(scope): 简述`，但内容必须与真实 diff 一致（可参考库内 `/commit` 命令：[`../30-模板与落地/opencode/command-commit.md`](../30-模板与落地/opencode/command-commit.md)）。
6. **重构建议**：限定“不改变外部行为、小步重构”，要求每步可编译可测试，拒绝一次性重写。

#### 高质量提示词套路

- “先解释根因和两种以上方案的取舍，再改代码。”
- “为这个方法补充边界测试；如果测试暴露出真实缺陷，先告诉我，不要擅自改业务逻辑。”
- “只修改 `XxxService`，不要动 Controller 和依赖版本。”
- “给出验证命令和成功标志；跑不了的测试要明确说明，不能声称通过。”

#### 实证验收：口头说“修好了”不算完成

外部调研（见 [`参考资料/外部精选与优化建议-2026-12.md`](参考资料/外部精选与优化建议-2026-12.md)）提到，AI 提升了代码生成速度，但审查、测试、返工和验证耗时可能同步增加。因此本关的证据不是“AI 说完成”，而是：

- 真实构建、测试命令和通过数量；
- 失败用例 → 修复 → 转绿的记录；
- 关键路径的日志、截图、录屏或性能基线；
- 对不确定调用关系的人工/IDE 复核。

如果同一类错误反复出现，优先判断能否转成测试、类型检查、Lint、ArchUnit 或 CI 规则；纯文字规则只保留自动化拦不住的判断、审批和业务边界。

#### Boss 战

为一个现有类补齐单元测试并真实运行，过程中发现至少一个边界问题（空值、并发、异常吞没、金额/时间处理等），形成“失败用例 → 修复 → 测试转绿”的完整记录。

#### 常见坑

- AI 生成的测试只覆盖 happy path，或用 `mock` 把被测逻辑本身架空。
- 为了让测试通过而删除断言/加 `@Disabled`——这是红线。
- 一次让 AI 改十几个文件，出错后无法定位。**小步 + 频繁验证。**
- 忽视代码规范：命名、分层、异常、日志占位符等，对照 [`../01-通用规范/`](../01-通用规范/README.md) 与阿里 Java 手册。

#### 配套资料

- 怎么写可验证的规则与提示：[`../31-AGENTS专题/03-怎么写好一份AGENTS.md.md`](../31-AGENTS专题/03-怎么写好一份AGENTS.md.md)
- Java 完整约定模板（异常/日志/事务/MyBatis/并发）：[`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)

---

### Lv3 组队 —— 项目级上下文与小步闭环

![Lv3 组队：项目规则蓝图与小步积木](images/03-project-rules.png)

**通关目标**：让 AI 理解“你的这个项目”，用 `AGENTS.md` 固化命令、模块边界与红线；养成 plan→小步→验证→评审→提交的节奏。预计 1–2 周，也是整条路线的**关键分水岭**。

#### 打怪任务

1. **建第一版 `AGENTS.md`**：复制极简骨架到练习仓库根，替换模块名与真实命令。
   - 骨架：[`../31-AGENTS专题/templates/AGENTS.minimal.java.md`](../31-AGENTS专题/templates/AGENTS.minimal.java.md)
   - 想直接看“填好的样子”：[`../31-AGENTS专题/examples/README.md`](../31-AGENTS专题/examples/README.md)（单模块 / Maven 多模块 / 嵌套子模块三套）。
2. **命令必须真实**：在终端逐条执行编译、`verify`、`-pl ... -am`、单测命令，删掉跑不通的内容。
3. **跑内容体检**（占位符、断链、缺章节）：

   ```powershell
   $ai  = "C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发"
   $app = "C:\path\to\your-practice-app"   # 改成练习工程根目录
   powershell -NoProfile -ExecutionPolicy Bypass `
     -File "$ai\31-AGENTS专题\scripts\check-agents.ps1" -ProjectRoot $app
   ```

   有 `ERROR` 先修；`WARN`（如待创建的文档路径）人工确认。
4. **写清模块地图与依赖方向**：例如 `web → service → dao → common/starter`，禁止反向依赖、web 直连 Mapper、依赖 `internal/impl`。
5. **plan → build**：复杂需求先让 Agent 出方案与影响面，确认后再改；一次只做一个可提交的小步骤。
6. **小步提交**：每个绿测步骤一个提交，使用 Conventional Commits；**精确 `git add <文件>`，不要 `git add -A` / `git commit -a`**，避免卷入无关改动。
7. **沉淀复用能力**：统一返回、全局异常、`traceId` 日志、WebSocket 封装等优先复用 `cb-common`，不要让 AI 重复造轮子；把这类要求写进 `AGENTS.md`。

#### 小步验证循环

```mermaid
flowchart LR
    A["改一个小点"] --> B["编译/格式化"]
    B --> C["跑受影响测试"]
    C --> D{"绿？"}
    D -->|"否"| E["看报错修正"] --> B
    D -->|"是"| F["review diff"]
    F --> G["精确 git add 并提交"]
```

#### Plan → 确认 → 新会话实现

复杂任务建议分成两个阶段：

1. **Plan 会话只读调研**：输出目标、非目标、影响文件、模块依赖、测试方案、风险、兼容/迁移/回滚方案；
2. **人工批准后，可新开实现会话**：把已确认计划作为上下文，按小步任务实现并逐项验证。

这样可避免规划阶段的大量探索日志污染实现上下文。计划有误时，实现会话应停止扩大范围并说明差异，而不是自行改方案。可直接使用 [`../团队内部实践（仅本地留存）/Prompt模板合集.md`](../团队内部实践（仅本地留存）/Prompt模板合集.md) 中的 Plan 与 Autopilot 模板。

若任务涉及陌生大仓或公共方法影响面，可在 Plan 阶段选学 Graphify：先建小模块图谱，再随机抽查 3 条边并回到源码确认。Spring 注入、AOP、MyBatis、WebSocket、反射和 SPI 等关系可能是 `INFERRED` 或 `AMBIGUOUS`，不能直接当作确定事实。

跨会话、多人协作的复杂需求还可评估 Spec Kit 的 `Specify → Plan → Tasks → Implement → Converge` 流程；但它是可选重型流程，不用于每个小 bugfix。

#### Boss 战

在练习仓（或真实项目的一个低风险需求上）交付：

- 一份体检无 `ERROR` 的 `AGENTS.md`；
- AI 能正确回答“构建/测试命令、模块依赖方向、禁区”；
- 一个完整小需求被拆成多个小提交，每个提交前测试通过，最终人工 review 无越界改动。

#### 常见坑

- 根文件写成 800 行大杂烩。根文件只放高频、跨模块内容，长专题拆到 `docs/ai/` 并用链接引用（经验值约 200 行内）。
- 把本机绝对路径、Nexus 凭据写进会提交的文件。
- 规则互相矛盾、多处复制；多工具副本漂移（Lv4 解决）。
- 让 AI 顺手“重构无关代码”，污染 diff、增加 review 难度。

#### 配套资料

- 系统学习专题入口：[`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md)（含 30 分钟上手路径）
- 30 秒速查与排障：[`../31-AGENTS专题/速查卡.md`](../31-AGENTS专题/速查卡.md)
- Java 多模块落地步骤：[`../31-AGENTS专题/05-Java多模块落地与持续演进.md`](../31-AGENTS专题/05-Java多模块落地与持续演进.md)

---

### Lv4 工匠 —— 多工具与工作流

![Lv4 工匠：多工具自动化枢纽](images/04-workflow.png)

**通关目标**：opencode、VS Code Copilot、IDEA（Junie/AI Assistant）共用同一份规则；会用同步脚本、自定义命令/技能与工具权限，把重复操作自动化。预计 1–2 周。

#### 打怪任务

1. **理解单一事实源**：只手写根 `AGENTS.md`，其他入口原生读取、`@import` 或由脚本生成。

   ```mermaid
   flowchart LR
       S["根 AGENTS.md<br/>唯一手写源"] -->|原生读取| O["opencode"]
       S -->|脚本生成| C["VS Code / Copilot"]
       S -->|生成或根回退| J["IDEA / Junie"]
       S -->|"@AGENTS.md 导入"| X["Claude Code 等"]
   ```

2. **生成多工具入口并校验漂移**：

   ```powershell
   $ai  = "C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发"
   $app = "C:\path\to\your-app"
   # 首次：需要 Cursor / 旧版 Junie 入口时加开关
   powershell -NoProfile -ExecutionPolicy Bypass `
     -File "$ai\30-模板与落地\sync-ai-rules.ps1" -ProjectRoot $app -IncludeCursor -JunieLegacy
   # CI / pre-commit 漂移校验
   powershell -NoProfile -ExecutionPolicy Bypass `
     -File "$ai\30-模板与落地\sync-ai-rules.ps1" -ProjectRoot $app -Check
   ```

3. **三端各做一次加载验证**：在 opencode、VS Code、IDEA 中分别询问构建命令/模块边界，确认引用的是同一套规则。
4. **配置一个自定义命令**：例如把 `/commit`、“生成变更说明”“发版前检查清单”做成 opencode command（参考 [`../30-模板与落地/opencode/`](../30-模板与落地/opencode/)）。
5. **按需使用模块化指令**：Copilot 的 `.github/instructions/*.instructions.md`（`applyTo` 按文件类型）、子模块嵌套 `AGENTS.md`（如 WebSocket 模块专属规则）。
6. **配置权限边界**：为危险命令设置确认/拒绝策略；理解 AGENTS 是“建议”，权限与 hook 才是“强制”。
7. **opencode 体检**：升级或配置异常时运行 [`opencode-doctor.ps1`](../30-模板与落地/opencode/opencode-doctor.ps1)，先用只读诊断，不盲目改库。

#### Boss 战

- 根 `AGENTS.md` + 生成入口齐全，`sync -Check` 退出码为 0；
- 至少一个自定义命令/技能在真实任务中被使用并节省了重复输入；
- 能说清“改规则只改根文件，然后重跑同步”的维护流程。

#### 常见坑

- 在 Copilot、Junie、Cursor、`CLAUDE.md` 里各改一份，规则很快不一致。
- 直接手改带 `AUTO-GENERATED` 标记的生成文件（下次同步被覆盖）。
- 把工具专属能力（`.mdc` frontmatter、`applyTo`、MCP、hook）硬塞进 AGENTS 正文——它们需要各自的配置格式。

#### 五类扩展先分工，不要一上来都装

| 能力 | 解决什么 | 本库入口 |
|---|---|---|
| AGENTS / 规则 | 每次都需要的项目背景、命令、边界和红线 | [`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md) |
| Skill / Command | 按需加载的重复流程、脚本、模板和检查清单 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| Hook / CI | 必须确定性执行的格式化、测试、漂移校验和危险命令拦截 | [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md) |
| Subagent | 独立上下文的探索、测试、评审或并行 worker | [`../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md`](../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md) |
| MCP | 连接数据库、工单、CI、监控等外部系统 | 按具体工具官方文档接入，遵守最小权限 |

并行处理多个独立任务时，可使用 Git Worktree 给每个 Agent 独立工作区；但 worktree 不隔离端口、数据库、Redis、密钥、全局 Git stash、共享 hook 和本地忽略配置。创建脚本见 [`../42-GitWorktree并行开发/scripts/New-AiWorktree.ps1`](../42-GitWorktree并行开发/scripts/New-AiWorktree.ps1)。

功能完成后，可启动一个**只读、未参与实现的 Subagent** 评审当前 diff。评审意见按 Blocker / Major / Minor / Question 分级；修复后必要时复审。AI Reviewer 是第一道筛子，不替代人工 Code Review、CI 和测试。

安装第三方 Skill 前必须审计来源、脚本、权限、许可证和网络行为；不要在含生产凭据的仓库直接运行来源不明的 `npx`、`uvx` 或安装脚本。

#### 配套资料

- 多工具原理与选型：[`../31-AGENTS专题/04-多工具适配与单一事实源.md`](../31-AGENTS专题/04-多工具适配与单一事实源.md)
- Windows 链接、脚本参数与端到端验证（操作权威）：[`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)
- opencode 系统教程：[`../02-opencode/learnopencode教程导读与版本适配.md`](../02-opencode/learnopencode教程导读与版本适配.md)

---

### Lv5 长老 —— 工程化、安全与团队推广

![Lv5 长老：质量门禁与团队协作](images/05-quality-gate.png)

**通关目标**：用脚本、CI、分支保护、权限和评审把 AI 的不确定性关进流程；形成团队可复制的规范与演进机制。预计 1–2 周。

#### 打怪任务

1. **把两道校验接入 CI 或 pre-commit**：
   - `check-agents.ps1`：检查 AGENTS 内容质量（断链、占位、缺章节），严格模式 `-Strict` 可让警告也失败；
   - `sync-ai-rules.ps1 -Check`：检查多工具副本是否与根源漂移。
2. **保护主干与发布**：分支保护、必需人工 review、CODEOWNERS；禁止 AI/个人直接 force push 与未经确认的 `deploy`。
3. **密钥与数据安全**：
   - 仓库历史与提交内容不含密钥；AI 对话中不粘贴生产凭据、敏感个人数据；
   - 了解所用工具的数据/隐私策略与企业版管控；Nexus 凭据只放 `~/.m2/settings.xml`。
4. **依赖与版本治理**：BOM 统一仲裁版本；JDK/Spring Boot 大版本升级先出迁移方案、回归矩阵与回滚预案，并同步复审 `AGENTS.md`（见 [`../31-AGENTS专题/术语表.md`](../31-AGENTS专题/术语表.md) 的复核触发条件）。
5. **度量但不迷信指标**：关注返工率、缺陷、评审发现的问题、任务周期等结果指标；“AI 生成代码行数/采纳率”只作参考，不能作为唯一 KPI。
6. **团队推广包**：用本库的 Java 完整模板、三工具方案、`examples/` 和同步脚本做一次 30 分钟分享；约定“改规则走 PR、改完重跑同步”。
7. **许可证合规**：第三方仓库（尤其 learn-opencode 为 CC BY-NC-SA 4.0）仅本地学习，不直接打包商用分发；复制代码/规则前核对 LICENSE。

#### Boss 战

在一个真实或模拟团队仓库中：

- 接入 `check-agents` 与 `sync -Check`（CI 或本地 hook 均可），故意制造一次漂移/断链，验证门禁会失败；
- 产出一页《团队 AI 编码约定》：用什么工具、规则源在哪、如何提交、哪些动作必须人工确认、密钥红线。

#### 常见坑

- 只靠 AGENTS 文字“禁止”危险操作，却没有权限/CI/分支保护兜底。
- 规则只增不减，根文件膨胀、模型注意力被稀释；按“错误复发两次以上才固化”的原则补充。
- 没有升级预案就让 AI 顺手升 Spring Boot/JDK，造成大面积不兼容。

#### 门禁失败演练与多仓中枢

接入 `check-agents.ps1` 与 `sync-ai-rules.ps1 -Check` 后，应故意制造一次断链、占位符或规则副本漂移，确认门禁确实失败；修复后再确认通过。没有被验证过的门禁，不能视为有效门禁。

如果你同时维护 3 个以上代码仓、存在跨仓公共基座改造或规则/技能复制，再引入 HomeRepo：

- 用 [`../40-HomeRepo家仓库模式/scripts/inventory-repos.ps1`](../40-HomeRepo家仓库模式/scripts/inventory-repos.ps1) 盘点仓库；
- HomeRepo 只放跨仓共享的规则、技能、术语、ADR 和仓库指针；
- 每个业务仓的构建命令、模块边界和专属约定仍留在该仓 `AGENTS.md`；
- 不要把 cb-common、聊天应用 等业务代码整体搬进中枢仓。

#### 配套资料

- Java 完整模板与发布红线：[`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md)
- 提交规范：[`../01-通用规范/Git与工程规范/`](../01-通用规范/Git与工程规范/)
- 落地与季度复审：[`../31-AGENTS专题/05-Java多模块落地与持续演进.md`](../31-AGENTS专题/05-Java多模块落地与持续演进.md)

---

### Lv6 架构师 —— 自动化、多智能体与平台化

![Lv6 架构师：多智能体与知识库星图](images/06-multi-agent.png)

**通关目标**：把反复出现的流程沉淀为命令、技能、脚本或最小多 Agent 协作；探索知识库/MCP/评估集与内部平台化，形成可复用资产。这是持续进阶方向，不设“通关终点”。

#### 可选进阶方向（按痛点选，不要为技术而技术）

> 高级方向的判断标准不是“技术是否新潮”，而是是否满足：流程每周重复、有明确输入输出和验收、失败可回滚、危险动作有人工审批。能变成脚本/测试/CI 的先变硬约束；需要模型判断的再做成 Skill；需要独立上下文或并行隔离的才考虑 Subagent/Worktree。

1. **流程自动化**：把“发版前检查、依赖升级清单、迁移脚本生成、CHANGELOG 整理、接口文档同步”做成 opencode command / skill / 独立脚本。
2. **多 Agent 分工**：例如“方案 Agent → 实现 Agent → 测试 Agent → 评审 Agent”，用明确的输入输出与检查点串联；先在低风险任务验证，保留人工审批。
3. **MCP 与外部系统**：按需接入数据库只读查询、工单、Wiki、CI、监控等能力；遵循最小权限，写操作必须可审计、可确认。
4. **团队知识库/RAG**：把架构决策、排障记录、内部 SDK 用法整理成可检索资料，而不是把长文档全塞进 AGENTS；AGENTS 只放入口与触发条件。
5. **评估集（Eval）**：收集典型任务与历史返工案例，形成“提示词/规则改动后的回归用例”，避免优化一条规则却让其他场景变差。
6. **平台化分发**：统一 BOM/脚手架/规则模板/同步脚本/CI 模板，让新 Java 项目一键获得合规的 AI 开发基座（与 `cb-common`、Nexus 发布体系协同）。

#### Boss 战（任选其一）

- 把一个每周重复 3 次以上的流程，沉淀为可复用的命令、技能或脚本，并在团队内有人实际使用；
- 或搭建一个带人工审批点的最小多 Agent 工作流，用评估集证明它在某类任务上稳定减少返工；
- 或为 `cb-common` 使用方提供“规则 + 模板 + 同步 + 体检”的一键接入包。

#### 参考宝库

- 大量 instructions / skills：[`../01-通用规范/AI协作规范/awesome-copilot/`](../01-通用规范/AI协作规范/awesome-copilot/)
- Agent/命令/hook 生态：[`../01-通用规范/AI协作规范/awesome-claude-code/`](../01-通用规范/AI协作规范/awesome-claude-code/)
- 规则集合：[`../01-通用规范/AI协作规范/awesome-cursorrules/`](../01-通用规范/AI协作规范/awesome-cursorrules/)
- opencode 主仓文档与自举配置：[`../02-opencode/opencode/`](../02-opencode/)
- 官方与权威来源索引：[`../31-AGENTS专题/参考资料/资料索引.md`](../31-AGENTS专题/参考资料/资料索引.md)

---

## 4. 8–12 周推荐节奏

> 按每周约 3–5 小时、且**尽量在真实工作任务中练**设计；纯看文档转化率很低，建议“30% 学 + 70% 用 + 10% 复盘”。

| 周次 | 重点 | 周末产出 |
|---|---|---|
| 第 1 周 | Lv1：环境、提问五要素、验证习惯 | 一次完整小修改记录（含 AI 错误） |
| 第 2–3 周 | Lv2：单测、排错、样板、提交信息 | 一个类的测试补齐 + 真实边界缺陷记录 |
| 第 4–5 周 | Lv3：AGENTS、模块地图、plan/build、小提交 | 练习仓 `AGENTS.md` 体检通过 + 多提交小需求 |
| 第 6–7 周 | Lv4：三工具同步、命令/技能、权限 | `sync -Check` 通过 + 一个自定义命令 |
| 第 8–9 周 | Lv5：CI/hook、密钥、版本与团队约定 | 门禁演示 + 一页团队约定 |
| 第 10–12 周 | Lv6（选做）：自动化/评估/平台化 | 一个被实际使用的复用资产 |

节奏可按工作忙闲拉长，但**每一级的 Boss 战不要跳过**——“做出来并验证过”和“看过了”是两种完全不同的掌握程度。

进阶专题不建议额外拉长周数，而是按真实痛点插入：Plan/Autopilot 与提示词实证放在第 4–5 周；Skill、Worktree、Subagent Review 放在第 6–7 周；门禁演练、Graphify、HomeRepo 放在第 8–9 周；自定义 Skill、评估集和团队推广放在第 10–12 周。

---

## 5. 六维能力自检矩阵

| 能力维度 | 入门（Lv1–2） | 熟练（Lv3–4） | 精通（Lv5–6） |
|---|---|---|---|
| 提问与验证 | 能给清报错与目标，会跑测试核对 | 能给完整上下文与完成标准，坚持看 diff/真实输出 | 能设计评估集，量化规则/流程改动效果 |
| 上下文与规则 | 知道 AGENTS.md 存在并能补充命令 | 能维护精简根文件、嵌套模块与按需文档 | 建立团队单一事实源、版本复核与分发机制 |
| 编码质量 | 生成代码能编译，测试不造假 | 分层/异常/日志/事务符合规范，小步重构 | 用静态检查、CI、测试矩阵与架构约束兜底 |
| 工具与自动化 | 会在一个 IDE/CLI 中对话 | 三工具共用规则，会用命令/技能/同步脚本 | 编排多 Agent、MCP 与内部平台，沉淀复用资产 |
| 工程化与协作 | 小步提交、不碰危险操作 | 用分支/评审/精确提交控制变更 | CI 漂移与内容门禁、权限、审计、团队推广 |
| 安全与合规 | 不贴密钥、不提交凭据 | 区分本地/团队配置，了解数据与许可证 | 建立密钥、数据外发、依赖与开源许可治理 |

可勾选版本见 [`打卡清单.md`](打卡清单.md)。

---

## 6. 卡住了怎么办

1. **“规则没生效 / AI 不读 AGENTS”**：先看 [`../31-AGENTS专题/速查卡.md`](../31-AGENTS专题/速查卡.md) 的症状表，再按 [`02 第 7 节`](../31-AGENTS专题/02-文件放哪-层级与加载机制.md) 从工作目录、文件名、专属文件遮挡、重启会话逐项排查。
2. **“多工具副本不一致”**：改根 `AGENTS.md` → 重跑 `sync-ai-rules.ps1` → `-Check`。
3. **“AI 反复犯同一类错”**：判断是缺规则、缺自动化检查，还是环境/权限问题；错误复发两次以上再固化为规则或测试（见 [`03 第 8 节`](../31-AGENTS专题/03-怎么写好一份AGENTS.md.md)）。
4. **“不知道下一步学什么”**：回到本文第 1 节段位表，以当前等级的 Boss 战为目标。

---

## 7. 资料地图（按用途）

| 我想…… | 直接去 |
|---|---|
| 30 分钟先跑起来 | [`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md) 的“路径 A” |
| 复制一份 Java AGENTS 模板 | [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md) |
| 看填好的样例 | [`../31-AGENTS专题/examples/README.md`](../31-AGENTS专题/examples/README.md) |
| 给 AGENTS 做体检 | [`../31-AGENTS专题/scripts/check-agents.ps1`](../31-AGENTS专题/scripts/check-agents.ps1) |
| 三工具同步与 CI 校验 | [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)、[`sync-ai-rules.ps1`](../30-模板与落地/sync-ai-rules.ps1) |
| 学 opencode 系统课 | [`../02-opencode/learnopencode教程导读与版本适配.md`](../02-opencode/learnopencode教程导读与版本适配.md) |
| 配置 VS Code / IDEA | [`../03-VSCode/README.md`](../03-VSCode/README.md)、[`../04-IDEA/README.md`](../04-IDEA/README.md) |
| 查官方来源与版本核实 | [`../31-AGENTS专题/参考资料/资料索引.md`](../31-AGENTS专题/参考资料/资料索引.md)、[`术语表.md`](../31-AGENTS专题/术语表.md) |
| 看 2026-12 外部资料与优化建议 | [`参考资料/外部精选与优化建议-2026-12.md`](参考资料/外部精选与优化建议-2026-12.md)（DORA、上下文工程、Spec Kit、Skills/Hooks/Subagents） |
| 看 GitHub 精选仓库（star/许可/克隆命令） | [`参考资料/GitHub精选仓库-2026-12.md`](参考资料/GitHub精选仓库-2026-12.md)（含已克隆去重、Java+OpenCode 专项、.gitignore 追加） |
| 需求对齐、实证验收与规则瘦身 | [`../60-编程最佳实践/04-土豆姐提示词四阶路线.md`](../60-编程最佳实践/04-土豆姐提示词四阶路线.md) |
| Plan、Autopilot、重构、Subagent Review 与 Prompt 模板 | [`../团队内部实践（仅本地留存）/README.md`](../团队内部实践（仅本地留存）/README.md) |
| 多仓中枢与仓库盘点 | [`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md) |
| 代码图谱、调用链与影响面 | [`../41-Graphify代码图谱/README.md`](../41-Graphify代码图谱/README.md) |
| Git Worktree 并行开发 | [`../42-GitWorktree并行开发/README.md`](../42-GitWorktree并行开发/README.md) |
| Agent、Skill、Command、MCP 与自定义技能 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| 外部 AI 开发知识库脉络 | [`../70-外部仓库参考/笔记/01-liyupi-ai-guide-知识库脉络.md`](../70-外部仓库参考/笔记/01-liyupi-ai-guide-知识库脉络.md) |

---

> **提交说明**：本路线与配图均为本地原创学习材料。我没有替你执行 Git 提交；外层仓库若要提交，建议仅精确添加本目录与相关文档（如 `git add "05-AI开发/00-新手路线"`），不要 `git add -A`，确认后再由你或我按小步提交处理。
