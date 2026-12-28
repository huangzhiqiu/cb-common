# 09 · Graphify 代码知识图谱入门

> **版本时效**：本文基于 2026-12-28 的公开资料与 GitHub API 核实。Graphify 仍处于 `v0.9.x` 高速迭代期（核实到最新 release `v0.9.136`，默认分支 `v8`，几乎每天发版），**具体命令参数、支持平台与配置字段请以本机 `graphify --help` 和[官方文档](https://docs.graphify.com/)为准**。
>
> **一句话**：Graphify 把一个文件夹里的**代码、文档、SQL、配置等**在本地解析成一张「节点 + 带证据的边」的知识图谱，让你和 AI 助手沿真实的调用、导入、继承关系取上下文，而不是每次全仓 grep 再整文件重读。

---

## 目录

1. [它解决什么问题](#1-它解决什么问题)
2. [它不是什么（边界先讲清）](#2-它不是什么边界先讲清)
3. [核心概念与工作流程](#3-核心概念与工作流程)
4. [三种使用方式](#4-三种使用方式)
5. [30 分钟从零试用（需你确认后再安装）](#5-30-分钟从零试用需你确认后再安装)
6. [和本知识库其他部分的关系](#6-和本知识库其他部分的关系)
7. [安全、成本与使用红线](#7-安全成本与使用红线)
8. [本目录导航](#8-本目录导航)
9. [版本与数据核实](#9-版本与数据核实)

---

## 1. 它解决什么问题

在 Java 多模块工程（如 cb-common、聊天应用）里，下面这些问题靠 `grep` 和逐个文件阅读很费劲：

- 「认证请求从 Controller 进来后，最终在哪里写数据库？」——要翻十几个文件。
- 「我要改 `cb-common` 里这个公共方法，会波及哪些模块、哪些调用方？」——影响面靠人脑记。
- 「这个 WebSocket 消息类型被哪些 Handler 处理？traceId 切面覆盖了哪些入口？」——调用链分散。
- 「这段 SQL / 这份 ADR 文档描述的是哪段代码？」——代码与文档之间没有显式链接。
- AI 助手为回答上述问题反复读文件，上下文被大量无关代码填满，成本高且容易漏。

Graphify 的做法是：**先把代码解析一次成图并持久化，之后让助手在图上做有限深度的遍历，只取回与问题相关的节点、边和 `文件:行号`，再按需打开少量源码确认。**

```mermaid
flowchart LR
    A["你的代码/文档/SQL/配置"] --> B["detect 盘点文件<br/>遵守 .gitignore / .graphifyignore"]
    B --> C["extract 抽取"]
    C --> C1["代码：tree-sitter 本地 AST<br/>确定性、无需 API Key"]
    C --> C2["文档/图片/视频：可选 LLM 语义抽取<br/>可用本地 Ollama 或跳过"]
    C1 --> D["resolve 跨文件绑定<br/>调用/导入/继承"]
    C2 --> D
    D --> E["Leiden 社区聚类 + 枢纽分析"]
    E --> F["graphify-out/<br/>graph.json / 报告 / HTML"]
    F --> G["CLI 查询"]
    F --> H["Agent Skill /graphify"]
    F --> I["MCP 工具"]
```

> **关于「省 token」的宣传要冷静**：官方和第三方都有「减少大量 token」的说法，但基准多为特定语料、特定问题下的自测。对很小的代码库，Graphify 的主要价值是**结构清晰**而不是省 token；对中大型、陌生、跨模块的代码库，地图式检索才明显划算。建议在自己的仓库上用同一组问题对比，而不是直接采信百分比。详见 [04-原理对比与风险.md](./04-原理对比与风险.md)。

---

## 2. 它不是什么（边界先讲清）

这几条比「它能做什么」更重要，避免用错地方：

1. **它不是 AGENTS.md 那样的「规则与规范源」。**
   它回答「代码现在是怎么连的」，不规定「代码应该怎么写」。Java/Spring 规范、团队约定仍以 [30-模板与落地](../30-模板与落地/AGENTS-java-springboot-template.md) 和 [31-AGENTS专题](../31-AGENTS专题/README.md) 为单一事实源。

2. **它不是 IDE 级 Java 编译器 / 语义分析。**
   开源版代码解析基于 [tree-sitter](https://tree-sitter.github.io/) 语法解析，能可靠读出显式的导入、类/方法定义、直接调用、继承实现；但**不做完整的 Java 类型推导与 Spring 容器装配**。对依赖注入接口多实现、AOP 代理、事件监听、MyBatis 动态 SQL、反射、注解处理器生成代码、WebSocket 运行时路由等，可能标成 `INFERRED`/`AMBIGUOUS`、缺边甚至误连。详见 [03-Java-Spring多模块实战.md](./03-Java-Spring多模块实战.md)。

3. **它不是向量 RAG。**
   开源版**不使用 embedding、不依赖向量数据库**，而是沿真实的调用/导入边做图遍历（BFS/DFS）。它不擅长「用意思相近但符号完全不同的词模糊匹配大段文本」，这正是向量检索的强项。二者是互补而非替代。

4. **它不是每次都必须跑的常驻服务。**
   对单次、目标明确的查询（「这个方法定义在哪」），IDE 跳转或 `grep` 往往更快。官方内置 skill 自己也说明：普通规模代码库里的单一查找，直接搜索即可；**当你预期会对同一代码库提出很多结构性问题、代码库较大或陌生、需要跨文档关联、或关注社区/环/枢纽时，再建图才划算。**

5. **开源 CLI 与托管云版是两个产品。**
   - 开源 `graphifyy`：本地运行、Apache-2.0、无需账号，代码 AST 不出本机。
   - 托管 [graphify.com](https://graphify.com/)：连接 GitHub/GitLab 后在云端建图，提供 Wiki、Memory、PR Review、托管 MCP，免费版有仓库数量上限。**企业私有代码上云需先过合规评估。**
   - 另有一个同名 npm 包 `graphify-opencode`，它是**托管版的插件**（需要 Graphify 账号），不是本地开源 CLI，安装时不要混淆。

6. **不要拿报告直接删代码。**
   `GRAPH_REPORT.md` 可能列出「疑似未使用的方法」，但 Spring/反射/动态调用的入口静态图未必看得到。官方 FAQ 明确建议：把这类发现当作**待核实的调查线索**，先确认动态与外部调用方，再以最小改动 + 测试验证。

---

## 3. 核心概念与工作流程

| 概念 | 含义 |
|---|---|
| **节点 Node** | 文件、类、方法、函数、模块，或从文档/图片中抽出的概念；带 `source_file`、`source_location`（行号）等溯源信息。 |
| **边 Edge** | 节点之间的关系，如调用、导入、继承、实现、文档引用；每条边带关系类型与证据标签。 |
| **EXTRACTED** | 直接从源码/AST 读到的事实（如显式 import、直接方法调用），可信度最高（skill 快照中置信度为 `1.0`）。 |
| **INFERRED** | 由跨文件解析器或模型推断的关系（如把调用匹配到某个定义、把文档关联到代码），带置信度分数，需抽查。 |
| **AMBIGUOUS** | 存在多个可能目标或模型也不确定的边（置信度最低），**宁可不唯一绑定也不猜一个确定答案**。 |
| **社区 Community** | 用 Leiden 算法把连接紧密的节点聚成的簇，常对应一个业务模块/子系统；可用于发现模块边界与意外耦合。 |
| **God Node（枢纽节点）** | 连接数极高的符号，通常是核心抽象、工具类或热点；改动它影响面大。 |
| **`graphify-out/`** | 默认产物目录：`graph.json`（图数据）、`GRAPH_REPORT.md`（人话报告）、`graph.html`（交互图）、`manifest.json`（增量哈希）、`cache/`（AST 缓存）等。 |

一次典型的「Agent 查图」时序：

```mermaid
sequenceDiagram
    participant U as 你
    participant A as AI 助手(opencode/IDEA 等)
    participant G as Graphify(CLI/MCP)
    participant S as 源码文件
    U->>A: “改 X 会影响哪些调用链？”
    A->>G: query_graph / graphify query（带 token 预算）
    G->>G: 从匹配节点做 BFS/DFS 遍历
    G-->>A: 相关子图 + 每条边的证据标签与 file:line
    A->>S: 仅打开命中的少量源码核实
    A-->>U: 带文件行号的结论；AMBIGUOUS 处明确标注不确定
```

---

## 4. 三种使用方式

| 方式 | 你要做什么 | 适合场景 |
|---|---|---|
| **Agent Skill** | `graphify install --platform <助手>` 安装技能，在助手里输入 `/graphify .` | Claude Code、Codex、Cursor、Gemini、opencode 等；让助手自动建图、查图、增量更新。 |
| **命令行 CLI** | `graphify extract`、`query`、`path`、`explain`、`update` 等 | 终端、脚本、CI、不想让模型参与代码解析时；最稳定可控的入门方式。 |
| **MCP Server** | 安装 `graphifyy[mcp]`，运行 `graphify-mcp`，在任意 MCP 客户端配置 | 助手不支持 skill、或多个助手/成员共享同一张图；IDEA/VS Code 等通过 MCP 接入。 |

> 三条路径读写的是同一份 `graphify-out/graph.json`，互不冲突。详细安装与各工具配置见 [01-安装与工具接入.md](./01-安装与工具接入.md)，完整命令见 [02-命令与产物手册.md](./02-命令与产物手册.md)。

---

## 5. 30 分钟从零试用（需你确认后再安装）

> 我**没有**在你机器上安装任何包、也没有对业务仓库生成图谱。下面是可直接执行的方案；安装软件、在真实仓库写入 `graphify-out/`、安装 git hook 都属于有副作用操作，建议你确认目标仓库后我们再一步步执行。

### 5.1 本机环境（2026-12-28 只读探测）

| 依赖 | 本机情况 | 官方要求 |
|---|---|---|
| Python | `py -3` 为 **3.12.10**；PATH 中 `python` 为 3.13.16 | **3.11.5 – 3.14**，满足 |
| pip | 26.2.1（对应 Python 3.12） | 可用 |
| uv | 未安装 | 推荐但非必需，可自动管理 Python 与隔离环境 |
| pipx | 未安装 | 可选 |
| graphify / graphify-mcp | 未安装 | — |

### 5.2 推荐安装路径（二选一，均未执行）

**方案 A：用 uv（官方首选，环境隔离干净）**

```powershell
# 1) 安装 uv（联网执行官方脚本；也可用 scoop install uv）
powershell -ExecutionPolicy ByPass -c "irm https://astral.sh/uv/install.ps1 | iex"

# 2) 重开终端后安装 graphify（PyPI 包名是双 y 的 graphifyy，命令名仍是 graphify）
uv tool install graphifyy

# 3) 验证
graphify --version
```

**方案 B：不装 uv，用已有 Python 3.12（建议用虚拟环境或 `--user`，避免污染全局）**

```powershell
py -3.12 -m venv "$env:USERPROFILE\.venvs\graphify"
& "$env:USERPROFILE\.venvs\graphify\Scripts\Activate.ps1"
python -m pip install -U pip
pip install graphifyy
graphify --version
```

> 网络慢时可临时使用镜像：pip 追加 `-i https://pypi.tuna.tsinghua.edu.cn/simple`；uv 可设置 `$env:UV_DEFAULT_INDEX="https://pypi.tuna.tsinghua.edu.cn/simple"`。是否使用镜像由你决定。

### 5.3 第一次建图：务必选一个「小而独立」的 Java 模块

**不要直接在 `C:\Users\Administrator\Desktop\项目基础包建设` 外层根目录建图**——那里包含大量第三方克隆、文档和无关文件，图会又大又杂，还可能扫到你不打算分析的代码。建议：

- 首选一个较小的 Maven 模块（或 `cb-common` 中某个 starter 子模块）；
- 或先拿任意一个几百个文件以内的小仓体验。

```powershell
cd <你的小模块绝对路径>

# 只做代码 AST 解析，不调用任何模型、不耗语义 token
graphify extract . --code-only

# 生成 GRAPH_REPORT.md 与 graph.html（--no-label 表示不用模型给社区起名）
graphify cluster-only . --no-label

# 看连接最多的 10 个符号（god nodes）
graphify god-nodes --top 10

# 尝试查询（关键词尽量用真实类名/方法名/文件名，而不是整句自然语言）
graphify query "XxxService"
graphify path "Controller" "Mapper" --undirected

# 浏览器打开交互图
start graphify-out\graph.html
```

验收时**随机抽查 3 条边**，回到源码确认是否正确；再故意找一个 Spring 接口注入的位置，观察它是否被标为 `INFERRED`/`AMBIGUOUS`，建立对能力边界的直觉。

### 5.4 接入 opencode（可选）

本机 opencode 为 V1.19.3。两种接入思路，详见 [01-安装与工具接入.md](./01-安装与工具接入.md)：

- **Skill 方式**：`graphify install --platform opencode`，重启 opencode 后使用 `/graphify .`（若该版本不识别技能格式，改用 MCP）。
- **MCP 方式（更通用）**：安装 `graphifyy[mcp]`，用 `graphify-mcp <graph.json 绝对路径>` 作为本地 MCP server 接入；不依赖各助手的 skill 目录差异。

---

## 6. 和本知识库其他部分的关系

```mermaid
flowchart TB
    subgraph 规则层["规则与事实源（写什么）"]
        A["05 Java/AGENTS 模板"]
        B["06 AGENTS 专题 / 单一事实源"]
    end
    subgraph 导航层["多仓导航（代码在哪）"]
        C["08 Home Repo 家仓库"]
    end
    subgraph 地图层["代码结构地图（代码怎么连）—— 本目录 09"]
        D["Graphify 本地图谱 / MCP"]
    end
    subgraph 工具层["具体工具"]
        E["02 opencode"]
        F["03 VS Code"]
        G["04 IDEA"]
    end
    A --> B
    B --> E & F & G
    C -->|"导航到各仓"| D
    D -->|"以 skill/MCP 提供结构上下文"| E & F & G
    B -.->|"Graphify 自动写入的 AGENTS/CLAUDE 段需纳入同步管理"| D
```

- **与 [31-AGENTS专题](../31-AGENTS专题/04-多工具适配与单一事实源.md)**：Graphify 是「上下文检索工具」，不是新的规范源。`graphify install` / `graphify opencode install --project` / `graphify claude install` 可能自动向 `AGENTS.md`、`CLAUDE.md` 写入段落；这与你在 [05-三工具共享AGENTS.md方案](../30-模板与落地/三工具共享AGENTS.md方案.md) 中的单一事实源和同步脚本可能冲突。**建议优先用 MCP 接入；若启用自动写入，应把生成段纳入同步管理或定期 `uninstall`，不要让多份自动改写的规则漂移。**

- **与 [40-HomeRepo家仓库模式](../40-HomeRepo家仓库模式/README.md)**：Home Repo 解决「多个仓库在哪、各自负责什么、跨仓共享规范」；Graphify 解决「单个大仓内部怎么连」。可以在 Home 的业务域文档（`docs/areas/*.md`）里为每个主要仓库补一行「图谱位置与更新命令」，但**开源 Graphify 单张图对应一个本地文件夹，不会自动跨仓库连边**；跨服务的 Feign/HTTP/MQ 关系更多要靠文档与语义抽取补充。

- **与 [00-新手路线](../00-新手路线/README.md)**：Graphify 属于「上下文工程 / 质量门禁」阶段的**可选增强装备**，不是新手第一课。先把 AGENTS、小步提交、测试与调试闭环做好，再在你确实感到「agent 反复翻代码、跨模块影响说不清」时引入。

- **与 [02-opencode](../02-opencode/README.md)**：opencode 是 Graphify skill/MCP 的承载工具之一；具体配置与版本注意事项放在 [01](./01-安装与工具接入.md)。

---

## 7. 安全、成本与使用红线

1. **代码隐私**：开源版代码解析在本地用 tree-sitter 完成，官方称无遥测、无需账号。但**文档/图片/视频的语义抽取**会经过你配置的模型后端——若配置的是云端 API，这些非代码内容会发送给对应供应商；敏感资料请用 `--code-only` 或本地 Ollama（`graphifyy[ollama]`）。
2. **产物含源码信息**：`graphify-out/graph.json` 可能包含源码文本片段、符号名与绝对路径。企业私有代码默认**不要提交到公开仓库**；建议先整体加入 `.gitignore`，仅在明确要与团队共享时，再评估提交脱敏后的 `graph.json` / `GRAPH_REPORT.md`。
3. **Git hook 副作用**：`graphify hook install` 会在 `post-commit`、`post-checkout`、`post-merge`、`post-rewrite` 等生命周期自动重建图谱并注册 merge driver。在你不拥有完全控制权的外层大仓或团队仓库中谨慎启用；可用 `graphify hook status` 查看、`graphify uninstall` 移除。
4. **token 成本**：纯代码 AST 解析不调用模型；对大量文档、论文、图片做深度语义抽取可能消耗较多 token（skill 会统计到 `graphify-out/cost.json`）。大语料先按子目录拆分，或先 `--code-only`。
5. **结论必须回源**：`INFERRED`/`AMBIGUOUS` 边、报告中的「未使用代码」「意外连接」都是线索而非定论；改代码前回到 `file:line`、用 IDE 调用层级和 `mvnw test` 验证。
6. **供应链**：Graphify 迭代极快、依赖第三方包，且 skill 会写入 agent 配置目录。建议固定版本安装（如 `graphifyy==0.9.136`）、先在测试仓验证、查看 release notes 后再升级，不要在核心工作环境盲目追新。

---

## 8. 本目录导航

| 文件 | 内容 |
|---|---|
| [README.md](./README.md) | 本页：定位、概念、快速试用、与现有体系关系 |
| [01-安装与工具接入.md](./01-安装与工具接入.md) | Windows 安装、uv/pipx/pip、opencode/VS Code/IDEA/MCP/托管版接入、升级卸载 |
| [02-命令与产物手册.md](./02-命令与产物手册.md) | CLI 与 `/graphify` 命令、`graphify-out` 产物、MCP 工具、增量与 hook、退出码 |
| [03-Java-Spring多模块实战.md](./03-Java-Spring多模块实战.md) | 针对 Maven 多模块 / Spring / MyBatis / WebSocket 的建图策略、查询配方与能力边界 |
| [04-原理对比与风险.md](./04-原理对比与风险.md) | 图 vs RAG/LSP/Sourcegraph、token 宣称核查、同名项目消歧、风险与选型 |
| [参考资料.md](./参考资料.md) | 官方文档、仓库、第三方评测、本机核实数据与复核命令 |

---

## 9. 版本与数据核实

- GitHub 仓库：<https://github.com/Graphify-Labs/graphify>（早期路径 `safishamsi/graphify`，默认分支 `v8`）。
- 2026-12-28 通过 GitHub API 核实：约 **165,642 stars / 16,032 forks / 2,093 open issues**，创建于 2026-04-03，最近推送 2026-12-27，许可证 **Apache-2.0**，最新 release `v0.9.136`（2026-12-27）。
- PyPI 包：<https://pypi.org/project/graphifyy/>（**双 y**；安装命令 `graphifyy`，可执行命令为 `graphify` 与 `graphify-mcp`）。
- 官网与托管版：<https://graphify.com/>；文档：<https://docs.graphify.com/>。

> star 与下载量增长极快且官网同时承担云产品转化，数字请视为「截至核实日的热度参考」，不代表对本机/本团队适用性的结论。
