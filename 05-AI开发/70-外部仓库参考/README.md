# 70-外部仓库参考（通用学习 / 指南 / 待评估整仓收藏）

> 建立于 2026-12-28。
> 定位：**不按具体工具拆分、偏“学习路线 / 教程合集 / 资源导航 / 待系统评估”的第三方整仓克隆**，每个仓库一个独立子目录，统一登记、统一更新、统一忽略外层 Git。
>
> 与其他目录的边界：
> - `01–04` 是**按工具/规范分类**的工作克隆（Java 规范、opencode、VS Code、IDEA）；`70` 收**通用 AI 学习与资源类**仓库（如综合知识库、教程站、资源清单）。两者都是浅克隆，区别只在组织方式。
> - [`60-编程最佳实践`](../60-编程最佳实践/README.md) 是对**单篇视频/文章/演讲**的提炼笔记；`70` 保留**原始整仓**。若把某个仓库系统读透并产出总结，笔记放本目录 [`笔记/`](笔记/) 或按 `60` 流程编号，原始克隆不替代提炼。
> - 克隆坐标、批量更新、瘦身、Git 忽略的总规则见 [`90-维护与仓库清单/`](../90-维护与仓库清单/)（其中 [`第三方仓库清单.md`](../90-维护与仓库清单/第三方仓库清单.md) 登记全部外部克隆）。

---

## 1. 登记总表

| # | 仓库 | 本地目录 | 来源 | 分类 | 克隆快照 | 体积 | 许可 | 用途 / 重点入口 | 关联专题 | 提炼状态 |
|---|---|---|---|---|---|---:|---|---|---|---|
| 01 | [liyupi/ai-guide](https://github.com/liyupi/ai-guide) | [`liyupi-ai-guide/`](liyupi-ai-guide/) | GitHub | AI 综合知识库 / Vibe Coding 教程 | 2026-12-28，`99ad381`（2026-12-18） | 20.8 MB | 文档与配图 **CC BY-NC-SA 4.0**；源码 `.vuepress`/`package.json` **MIT** | 零基础到实战的 AI 编程体系；重点 `Vibe Coding 零基础教程/30 经验技巧`、`40 编程学习`、`10 编程工具`，根目录 `AI 编程学习资源.md` | [00 新手路线](../00-新手路线/README.md)、[43 Skills](../43-Skills技能体系/README.md)、[60 最佳实践](../60-编程最佳实践/README.md)、[30 模板](../30-模板与落地/AGENTS-java-springboot-template.md) | 已建[知识库脉络](笔记/01-liyupi-ai-guide-知识库脉络.md)；逐篇精读未完成 |
| 02 | [microsoft/generative-ai-for-beginners](https://github.com/microsoft/generative-ai-for-beginners) | [`microsoft-generative-ai-for-beginners/`](microsoft-generative-ai-for-beginners/) | GitHub | 生成式 AI 系统课（21 课） | 2026-12-29，`899f0de` | 1273.7 MB | MIT | Prompt 基础/进阶、文本/聊天/搜索/RAG/函数调用；课程含较多图片与示例 | [00 新手路线](../00-新手路线/README.md)、[30 模板](../30-模板与落地/)、[60 最佳实践](../60-编程最佳实践/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md)，未逐篇提炼 |
| 03 | [microsoft/ai-agents-for-beginners](https://github.com/microsoft/ai-agents-for-beginners) | [`microsoft-ai-agents-for-beginners/`](microsoft-ai-agents-for-beginners/) | GitHub | AI Agent 系统课（10+ 课） | 2026-12-29，`f0de570` | 921.6 MB | MIT | 工具调用、Agentic RAG、规划、多 Agent、元认知、可信与生产化 | [43 Skills](../43-Skills技能体系/README.md)、[50 团队实践](../团队内部实践（仅本地留存）/README.md)、[31 AGENTS](../31-AGENTS专题/README.md)、[41 Graphify](../41-Graphify代码图谱/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md)，优先精读 |
| 04 | [mlabonne/llm-course](https://github.com/mlabonne/llm-course) | [`mlabonne-llm-course/`](mlabonne-llm-course/) | GitHub | LLM 学习路线 + Colab | 2026-12-29，`7abd96e` | 1.6 MB | Apache-2.0 | 数学/基础/应用完整路线，体小，适合作路线索引 | [00 新手路线](../00-新手路线/README.md)、[60 最佳实践](../60-编程最佳实践/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md) |
| 05 | [datawhalechina/llm-cookbook](https://github.com/datawhalechina/llm-cookbook) | [`datawhalechina-llm-cookbook/`](datawhalechina-llm-cookbook/) | GitHub | 吴恩达大模型课中文翻译/实战 | 2026-12-29，`3c336be` | 395.2 MB | **CC BY-NC-SA 4.0**（README 声明，无独立 LICENSE 文件） | 面向开发者的 Prompt/LLM 应用 notebook；Windows 长路径需 `core.longpaths=true` | [00 新手路线](../00-新手路线/README.md)、[30 模板](../30-模板与落地/) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md) |
| 06 | [datawhalechina/self-llm](https://github.com/datawhalechina/self-llm) | [`datawhalechina-self-llm/`](datawhalechina-self-llm/) | GitHub | 开源模型部署/微调（中文） | 2026-12-29，`4da223b` | 470.4 MB | Apache-2.0 | 本地部署、全参/LoRA、多硬件（昇腾/沐曦/MLX） | [00 新手路线](../00-新手路线/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md)，按需深入 |
| 07 | [datawhalechina/llm-universe](https://github.com/datawhalechina/llm-universe) | [`datawhalechina-llm-universe/`](datawhalechina-llm-universe/) | GitHub | 大模型应用/RAG/知识库（中文） | 2026-12-29，`a1d24dd` | 231.7 MB | **许可待核**（根目录/README 未检出标准协议，使用前查作者声明） | Prompt、知识库、RAG、Agent 项目实战（`docs/`、`notebook/`） | [30 模板](../30-模板与落地/)、[31 AGENTS](../31-AGENTS专题/README.md)、[41 Graphify](../41-Graphify代码图谱/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md)，优先精读 |
| 08 | [huggingface/agents-course](https://github.com/huggingface/agents-course) | [`huggingface-agents-course/`](huggingface-agents-course/) | GitHub | HF 官方 Agent 课程 | 2026-12-29，`59956ca` | 4.0 MB | Apache-2.0 | 分单元 Agent 工程练习与 quiz，轻量 | [43 Skills](../43-Skills技能体系/README.md)、[50 团队实践](../团队内部实践（仅本地留存）/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md) |
| 09 | [anthropics/claude-cookbooks](https://github.com/anthropics/claude-cookbooks) | [`anthropics-claude-cookbooks/`](anthropics-claude-cookbooks/) | GitHub | Anthropic 官方 Cookbook（原 anthropic-cookbook 迁移） | 2026-12-29，`6456e20` | 403.1 MB | MIT | `coding`、`claude_agent_sdk`、`evals`、成本/时延优化、托管 Agent、微调等 | [31 AGENTS](../31-AGENTS专题/README.md)、[43 Skills](../43-Skills技能体系/README.md)、[50 团队实践](../团队内部实践（仅本地留存）/README.md)、[60 最佳实践](../60-编程最佳实践/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md)，优先精读 |
| 10 | [openai/openai-cookbook](https://github.com/openai/openai-cookbook) | [`openai-openai-cookbook/`](openai-openai-cookbook/) | GitHub | OpenAI 官方 API 示例 | 2026-12-29，`789c726` | 807.9 MB | MIT | RAG、函数调用、批处理、评测、`examples/` 与 `articles/` | [30 模板](../30-模板与落地/)、[41 Graphify](../41-Graphify代码图谱/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md)，优先精读 |
| 11 | [dair-ai/Prompt-Engineering-Guide](https://github.com/dair-ai/Prompt-Engineering-Guide) | [`dair-ai-prompt-engineering-guide/`](dair-ai-prompt-engineering-guide/) | GitHub | 提示词工程指南/论文/notebook | 2026-12-29，`5767372` | 147.0 MB | MIT | 提示词方法、工程化与资源（`guides/`、`notebooks/`） | [60 最佳实践](../60-编程最佳实践/README.md)、[43 Skills](../43-Skills技能体系/README.md)、[30 模板](../30-模板与落地/) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md) |
| 12 | [github/awesome-copilot](https://github.com/github/awesome-copilot) | **复用 [`01-通用规范/AI协作规范/awesome-copilot/`](../01-通用规范/AI协作规范/awesome-copilot/)**（90 清单编号 5，约 265 MB） | GitHub | 社区 instructions/agents/skills 合集 | 2026-12-25 克隆（见 90 清单） | 约 265 MB | MIT | 197 instructions、487 skills；`create-agentsmd` 原 prompts 路径已变动，需在仓内重搜 | [31 AGENTS](../31-AGENTS专题/README.md)、[43 Skills](../43-Skills技能体系/README.md)、[50 团队实践](../团队内部实践（仅本地留存）/README.md) | 未重复下载；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md) |
| 13 | [e2b-dev/awesome-ai-agents](https://github.com/e2b-dev/awesome-ai-agents) | [`e2b-dev-awesome-ai-agents/`](e2b-dev-awesome-ai-agents/) | GitHub | 自治 Agent 项目/产品导航 | 2026-12-29，`9b68490` | 6.7 MB | `LICENSE.md`（GitHub 标 NOASSERTION，列表混合许可，单项目需分别核） | Agent 生态资源清单，适合选型导航而非教程 | [43 Skills](../43-Skills技能体系/README.md)、[50 团队实践](../团队内部实践（仅本地留存）/README.md) | 已克隆；[批量知识地图](笔记/02-AI-Guide精选12仓知识地图.md) |

> 后续每加入一个仓库，在表末追加一行，并在 §3 增加一个详情小节；编号只增不改。

---

### 知识库脉络索引（每个外部仓库一份）

**逐仓单篇目录**：[`笔记/知识库脉络/`](笔记/知识库脉络/)，每个克隆仓库一篇 `NN-<目录名>.md`，并由该目录的 [`README.md`](笔记/知识库脉络/README.md) 作为**总索引**（含优先级、阅读顺序、新增仓库固定动作）。01 因先于该目录建立，深度篇仍保留在 [`笔记/`](笔记/) 根目录。

脉络只做**知识地图、阅读路径与本库映射**，不复制受许可约束的原文。

| 编号 | 仓库 | 脉络文件 | 覆盖范围 | 状态 |
|---|---|---|---|---|
| 01 | [liyupi/ai-guide](https://github.com/liyupi/ai-guide) | [01-liyupi-ai-guide-知识库脉络.md](笔记/01-liyupi-ai-guide-知识库脉络.md) | 733 篇的三大板块地图、零基础 / Java 后端两条阅读路径、精选篇目、与 30/31/43/50/60 的映射、更新与多仓库扩展约定 | 地图已建（2026-12-29）；逐篇精读待办见脉络 §8 |
| 02 | AI Guide 精选 12 仓横向地图（02–13） | [02-AI-Guide精选12仓知识地图.md](笔记/02-AI-Guide精选12仓知识地图.md) | 批量克隆 11 仓（awesome-copilot 复用 01 区）的分类导航、体积/commit/许可、阅读路径、代理与长路径排障 | 横向地图已建（2026-12-29）；逐仓单篇已拆 |

**02–13 逐仓单篇**（均在 [`笔记/知识库脉络/`](笔记/知识库脉络/)）：

| 编号 | 单篇 | 编号 | 单篇 |
|---|---|---|---|
| 02 | [microsoft-generative-ai-for-beginners](笔记/知识库脉络/02-microsoft-generative-ai-for-beginners.md) | 08 | [huggingface-agents-course](笔记/知识库脉络/08-huggingface-agents-course.md) |
| 03 | [microsoft-ai-agents-for-beginners](笔记/知识库脉络/03-microsoft-ai-agents-for-beginners.md) | 09 | [anthropics-claude-cookbooks](笔记/知识库脉络/09-anthropics-claude-cookbooks.md) |
| 04 | [mlabonne-llm-course](笔记/知识库脉络/04-mlabonne-llm-course.md) | 10 | [openai-openai-cookbook](笔记/知识库脉络/10-openai-openai-cookbook.md) |
| 05 | [datawhalechina-llm-cookbook](笔记/知识库脉络/05-datawhalechina-llm-cookbook.md) | 11 | [dair-prompt-engineering-guide](笔记/知识库脉络/11-dair-prompt-engineering-guide.md) |
| 06 | [datawhalechina-self-llm](笔记/知识库脉络/06-datawhalechina-self-llm.md) | 12 | [github-awesome-copilot（复用 01 区）](笔记/知识库脉络/12-github-awesome-copilot.md) |
| 07 | [datawhalechina-llm-universe](笔记/知识库脉络/07-datawhalechina-llm-universe.md) | 13 | [e2b-awesome-ai-agents](笔记/知识库脉络/13-e2b-awesome-ai-agents.md) |

> 新增仓库时：克隆登记后在上方总表与 `笔记/知识库脉络/README.md` 追加一行，并在 `笔记/知识库脉络/` 建 `NN-<目录名>.md`（沿用六段模板）；同一来源含多个独立子仓时，用 `02a/02b` 编号或在一份脉络内分章。

---

## 2. 新增一个仓库的标准动作

在 PowerShell 中（`$ai` 为 `05-AI开发` 根）：

```powershell
$ai = "C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发"
$dir = "$ai\70-外部仓库参考"
$ownerRepo = "liyupi-ai-guide"   # 目录名统一用 <owner>-<repo>，小写、用连字符
git clone --depth 1 "https://github.com/<owner>/<repo>.git" "$dir\$ownerRepo"
```

> 本机直连 `github.com:443` 可能被重置，可临时走本地代理（不改全局配置）：`git -c http.proxy=http://127.0.0.1:7897 -c https.proxy=http://127.0.0.1:7897 clone --depth 1 ...`；若 checkout 报 Windows 长路径错误，再加 `-c core.longpaths=true`。批量克隆与清单见 [`clone-ai-guides.ps1`](clone-ai-guides.ps1)、[`ai-guides-list.psv`](ai-guides-list.psv)，日志在 `clone-logs/`。

然后：

1. **登记信息**：`git -C "<目录>" log -1 --format="%h %ci"` 取 commit 与日期；实测体积；读根 `LICENSE` / `LICENSE-CODE` 确认许可；在本表加行、§3 加详情。
2. **外层 Git 忽略**：在项目根 `.gitignore` 的 `70-外部仓库参考` 段追加**精确目录行**（与现有 19 个克隆一致），例如：
   ```gitignore
   05-AI开发/70-外部仓库参考/liyupi-ai-guide/
   ```
   只忽略克隆目录；本 README、`笔记/` 等原创产物**不被忽略**。可用 `git check-ignore -v <路径>` 验证命中。
3. **更新与瘦身**：批量更新沿用 `90` 的递归 `git pull --ff-only`（会自动覆盖本目录）；磁盘紧张可删除暂不用的克隆，需要时按本节命令重新浅克隆。
4. **许可红线**：教程/文档类常为 CC BY-NC-SA 或更严格协议，**仅个人学习、不随外层仓分发、不用于商业/付费内容**；源码许可（如 MIT/Apache）与文档许可分开时，分别记录。
5. **提炼沉淀（可选）**：把可迁移到 Java 后端 / AI 辅助编程的结论写成笔记，放 [`笔记/`](笔记/) 或按 [`60`](../60-编程最佳实践/README.md) 编号；可执行资产回链 30/31/40/42/43，不在克隆目录里直接改。

---

## 3. 仓库详情

### 01 · liyupi/ai-guide（鱼皮的 AI 知识库）

- **在线阅读**：<https://ai.codefather.cn>；仓库：<https://github.com/liyupi/ai-guide>
- **形态**：VuePress 文档站（`.vuepress/` 为站点源码），含中文正文、配图与多语言翻译；内容更新频繁（克隆当日最新提交为 2026-12-18，新增 9 篇文章并更新多个模型动态）。
- **主要板块**：
  - `Vibe Coding 零基础教程/`：`10 编程工具`（模型、零代码/智能体平台、代码编辑器、CLI、IDE 插件）、`20 项目实战`、`30 经验技巧`（对话工程、上下文管理、幻觉处理、代码质量保障）、`40 编程学习`（学习路线、资源大全、MCP、面试刷题）、`50 产品变现`、`70 AI 编程概念大全`。
  - `AI/`：DeepSeek 使用与技术解析、AI 项目教程、行业资讯、应用场景、资源汇总。
  - 根目录 `AI 编程学习资源.md`：资源总清单；`AI编程学习路线` 可作为 [00 新手路线](../00-新手路线/README.md) 的外部补充。
- **与本库的结合点（待提炼）**：
  - “经验技巧 / 代码质量 / 幻觉处理”与 [60 编程最佳实践](../60-编程最佳实践/README.md)、[43 Skills](../43-Skills技能体系/README.md) 的验证、纠错、上下文工程主题相互印证；若做系统总结，建议按 60 模板单独成篇并标注“二手教程、作者个人观点”。
  - “编程工具 / MCP / Spring AI”部分与 [30 模板](../30-模板与落地/AGENTS-java-springboot-template.md)、Java 后端技术栈相关，但其中工具版本与模型动态时效性强，引用时注明采集日期。
- **许可**：**文档与配图 CC BY-NC-SA 4.0**（署名-非商业-相同方式共享，商业授权需联系作者）；`.vuepress` 源码与 `package.json` 为 **MIT**。详见克隆内 `LICENSE`、`LICENSE-CODE`。
- **维护**：浅克隆于 2026-12-28，`99ad381`；更新用 `git -C liyupi-ai-guide pull --ff-only`。

---

## 4. 待办 / 候选

- [x] 已建整仓知识库脉络：[`笔记/01-liyupi-ai-guide-知识库脉络.md`](笔记/01-liyupi-ai-guide-知识库脉络.md)（2026-12-29）。
- [ ] 逐篇精读 `Vibe Coding 零基础教程/30 经验技巧`、`10 编程工具/工具实战` 的 Skills 类文章与 `40 编程学习`，把可执行结论产出 60 编号笔记或回链 43/50/31；具体候选见脉络 §8。
- [ ] 后续新仓库按 §2 加入；若同一来源有多个独立子仓（如教程、源码、示例），可在本目录下再建 `<owner>-<repo>` 并列目录，不做嵌套聚合工程。
- [ ] 当本目录克隆数 ≥ 5 或体积明显增大时，在 `90/第三方仓库清单.md` 增加“70 区”汇总，并评估是否拆分 `教程类/资源清单类/待评估` 子目录。
