# Home Repo 模式图解

> 配合 [`README.md`](README.md) 阅读。这里用 8 张图把“为什么、从哪启动、Agent 怎么访问、跨仓怎么发版、仓多了怎么办”讲清楚。
> 图中组织名 `acme`、路径与仓库均为示例，替换成你自己的即可。

---

## 图 1：没有 Home Repo 时 vs 有 Home Repo 时

**上半部分**：每个仓各自复制规则/技能，Agent 被困在当前目录；**下半部分**：共享件只有一份，中枢用指针连接各仓。

```mermaid
flowchart TB
  subgraph BEFORE["没有 Home Repo：副本漂移 + 单仓视角"]
    direction TB
    U1["跨仓需求：公共基座升级 + 多个引用方适配"]
    A1["在 cb-common 启动的 Agent<br/>只看见 cb-common"]
    B1["在 messaging-app 启动的 Agent<br/>只看见 messaging-app"]
    C1["在 demo 启动的 Agent<br/>只看见 demo"]
    D1["同一份 Java/提交规则被复制 N 份<br/>某次更新只改了其中一份"]
    U1 --> A1
    U1 --> B1
    U1 --> C1
    A1 -.复制.-> D1
    B1 -.复制.-> D1
    C1 -.复制.-> D1
  end
```

```mermaid
flowchart TB
  subgraph AFTER["有 Home Repo：单一共享源 + 导航指针"]
    direction TB
    U2["从 ai-home 启动一个会话处理跨仓需求"]
    H["ai-home 中枢<br/>共享 skills / 规范 / 术语 ADR / 工具<br/>AGENTS.md 中的 Other Repos 指针"]
    R1["cb-common"]
    R2["messaging-app"]
    R3["demo / 其他仓"]
    U2 --> H
    H -->|"指针：路径 + remote + 提示"| R1
    H --> R2
    H --> R3
    R1 -. "进入后读该仓自己的 AGENTS.md" .-> R1
    R2 -.-> R2
  end
```

**要点**：Home 不搬运业务代码，只集中“跨仓共享的资产”和“去哪找各仓”的地图。

---

## 图 2：关键边界——从哪里启动，决定加载什么

这是最容易误解的一点：**Home 的 `AGENTS.md` 不会自动注入到每个子仓会话**。它只在“从 Home 目录启动”时作为主上下文；Agent 按指针进入子仓后，再读取该子仓的 `AGENTS.md`。若用软链/同步脚本把规则分发进子仓，那是另一条显式链路（见图 8）。

```mermaid
flowchart TB
  subgraph HOME_START["方式 A：从 Home 启动（跨仓任务推荐）"]
    direction TB
    HA["加载 Home AGENTS.md<br/>共享规范 + Other Repos 地图"]
    HP["Agent 判断涉及哪些仓"]
    HR["按需读取对应子仓 AGENTS.md / 代码"]
    HA --> HP --> HR
  end

  subgraph REPO_START["方式 B：直接在某个业务仓启动（单仓日常开发）"]
    direction TB
    RA["加载个人全局配置 + 该仓 AGENTS.md<br/>（Home 默认不自动生效）"]
    RR["专注当前仓的构建/测试/模块边界"]
    RA --> RR
  end

  SYNC["若希望子仓也持有统一规则：<br/>由 sync-ai-rules.ps1 生成或软链，而非靠 Home 魔法继承"]
  RA -.可选分发.-> SYNC
```

**要点**：跨仓规划走 Home；单仓写代码直接在该仓启动；要让规则在子仓自动生效，用 `05` 的同步方案。

---

## 图 3：四步落地与人工确认门

原文流程强调“先只读、计划获批后再改文件”。每个判断门都对应你可以叫停的位置。

```mermaid
flowchart LR
  S1["1 只读盘点<br/>inventory-repos.ps1"] --> G1{"路径 / remote /<br/>纳入范围确认？"}
  G1 -->|"有遗漏或错误"| S1
  G1 -->|"确认"| S2["2 材料分桶<br/>shared / duplicate /<br/>repo-specific / installed"]
  S2 --> G2{"重复副本中<br/>哪份最新？"}
  G2 --> S3["3 产出计划<br/>移动对照表 + Home AGENTS 草稿"]
  S3 --> G3{"人工批准计划"}
  G3 -->|"要求修改"| S3
  G3 -->|"批准"| S4["4 小步执行<br/>新分支复制/删除 + 校验 + 提交"]
  S4 --> G4{"push / 合并 / 发布<br/>始终由你决定"}
```

**要点**：删除子仓旧副本前先开新分支；Home 与各子仓分别小步提交；推送和合并不由 Agent 自动完成。

---

## 图 4：一次跨仓任务的访问时序

```mermaid
sequenceDiagram
  autonumber
  participant U as 你
  participant H as Home 中的 Agent
  participant FS as 磁盘 / Git
  participant R as 目标子仓上下文

  U->>H: 从 ai-home 启动：实现跨仓需求 X
  H->>H: 读 AGENTS.md 与 Other Repos 指针
  H->>FS: 检查指针中的本地路径是否存在
  alt 路径已存在
    FS-->>H: 返回本地路径与分支状态
  else 路径缺失
    H->>U: 请求确认后按 remote 执行 clone
    U-->>H: 确认
    H->>FS: clone 到指定位置
  end
  H->>R: 进入子仓前读取其 AGENTS.md
  R-->>H: 构建/测试命令、模块边界、安全红线
  H->>U: 输出跨仓计划：影响仓、分支、依赖顺序、验证方式
  U-->>H: 批准或要求调整
  H->>FS: 各仓独立分支小步修改并运行测试
  FS-->>H: 真实测试输出与 diff
  H->>U: 汇总分支、测试结果、待推送/发布项
```

**要点**：clone、发布、推送、改公共 API/数据库都属于需要确认的动作；Agent 负责只读核查、计划与可验证的小步实现。

---

## 图 5：指针的两种物理布局

```mermaid
flowchart TB
  subgraph L1["方式一：就地引用（推荐起步，零迁移）"]
    direction LR
    H1["ai-home/AGENTS.md<br/>写各仓绝对路径"]
    D1["C:/dev/acme/cb-common"]
    D2["C:/dev/acme/messaging-app"]
    D3["C:/dev/acme/demo"]
    H1 -.指针.-> D1
    H1 -.指针.-> D2
    H1 -.指针.-> D3
  end

  subgraph L2["方式二：clone 进 Home/repos 并 gitignore（沙箱/CI 友好）"]
    direction LR
    H2["ai-home/"]
    AG["AGENTS.md"]
    IG[".gitignore：repos/*"]
    RP["repos/<br/>cb-common/ messaging-app/ demo/"]
    H2 --- AG
    H2 --- IG
    H2 --- RP
  end
```

| 布局 | 优点 | 代价 | 适合 |
|---|---|---|---|
| 就地引用 | 不移动工程、IDE 路径与 remote 不变、立刻可用 | 路径依赖本机目录结构 | 个人起步、现有 IDE 多工程 |
| `repos/` 内克隆 | 单一工作区边界、易做沙箱/CI、可统一 `fetch` | 额外磁盘、重复克隆、需重新打开 IDE 工程 | 自动化、隔离环境、团队统一布局 |

---

## 图 6：公共基座变更的跨仓依赖顺序

以 `cb-common`（BOM/starter）升级影响引用方为例。**顺序错了会出现“引用方拉不到新版本/未回归就合并”的问题。**

```mermaid
flowchart LR
  A["1 cb-common 新分支<br/>改 starter/BOM/Enforcer"] --> T1["2 本仓验证<br/>mvnw test / 构建 / 版本守卫"]
  T1 --> P["3 版本制品<br/>本地 install 或发布 Nexus<br/>（发布需凭据与确认）"]
  P --> B["4 引用方升级版本<br/>messaging-app / demo 适配 API 变化"]
  B --> T2["5 引用方测试与接口回归"]
  T2 --> PR["6 各仓独立提交/PR<br/>人工评审、合并与推送"]
```

**要点**：Home 负责在计划阶段排出这个顺序和影响清单；真正的版本号、Nexus 凭据、发布与合并仍按你既有发布流程人工把关。

---

## 图 7：仓库数量增长后的渐进披露

不要把几百个路径塞进每次都加载的 `AGENTS.md`。

```mermaid
flowchart LR
  N1["1 个仓<br/>项目 AGENTS 即可"] --> N2["2 到约 20 个仓<br/>Home 单文件 Other Repos"]
  N2 --> N3["超过约 20 个仓<br/>按业务域拆 docs/areas/*.md<br/>主文件只留域索引"]
  N3 --> N4["数千仓 / 多团队<br/>skills 市场或独立分发平台"]
```

域拆分示例见 [`templates/repos-area.example.md`](templates/repos-area.example.md) 与样例 [`examples/acme-home/docs/areas/`](examples/acme-home/docs/areas/)。

---

## 图 8：Home 与现有同步/体检脚本的关系

Home 不替代你已经建好的 `05`/`06` 工具链，而是它们的“上层容器与导航”。

```mermaid
flowchart LR
  SRC["权威内容<br/>05 Java/Spring 模板<br/>Home shared 跨仓增量"]
  SYNC["sync-ai-rules.ps1<br/>生成 Copilot/Junie/Claude 等文件"]
  O["opencode"]
  C["VS Code + Copilot"]
  J["IDEA + Junie"]
  CL["CLAUDE.md 指针"]
  CHK["check-agents.ps1<br/>sync -Check（本地/CI 门禁）"]

  SRC --> SYNC
  SYNC --> O
  SYNC --> C
  SYNC --> J
  SYNC --> CL
  CHK -. "发现占位/断链/副本漂移" .-> SRC
```

**要点**：Java 完整条款仍以 `05` 模板为权威；Home 的 `shared/` 只放“跨仓组织级增量”（术语、ADR、发版流程、系统地图），避免复制全文形成两个会漂移的源。

---

## 一张图记住全部

```mermaid
flowchart TB
  START["想解决多仓规则漂移与跨仓协作"] --> Q1{"有几个真实代码仓？"}
  Q1 -->|"0-1 个"| ONLY["先写好该仓 AGENTS.md + 跑 sync/check<br/>暂不需要 Home"]
  Q1 -->|"2 个以上且有联动"| MIN["最小 Home：只建 Other Repos 指针<br/>不迁移文件"]
  MIN --> USE["从 Home 启动一次只读跨仓规划"]
  USE --> Q2{"共享副本是否已造成漂移？"}
  Q2 -->|"否"| KEEP["保持现状，指针持续维护"]
  Q2 -->|"是"| MOVE["按四步法分桶并在新分支迁移<br/>shared/skills/ADR"]
  MOVE --> SCALE{"仓是否超过约 20？"}
  SCALE -->|"否"| SINGLE["单 AGENTS 指针文件"]
  SCALE -->|"是"| AREA["按业务域渐进披露 + 可选 CLI/脚本"]
```
