# 外部仓库知识库脉络 · 总索引

> 这是 `70-外部仓库参考` 下**每个仓库一篇脉络 + 一个总索引**的入口。
> 生成日期：2026-12-29（采集版本、体积、许可均为当日实测，变更以各仓库官方信息为准）。
> 单篇只做“定位—结构—Java 后端路径—本库映射—待精读”，不复制上游大段原文。

## 怎么用这个目录

1. **先看总表**：按“建议优先级”和“一句话定位”判断要不要深读。
2. **再进单篇**：每篇给出真实目录、与本库专题的映射、待精读清单。
3. **需要横向路线**：看 [`../02-AI-Guide精选12仓知识地图.md`](../02-AI-Guide精选12仓知识地图.md)（学习路线、三类路径、排障与拆篇约定）。
4. **早期 01 深度篇**仍在 `笔记/` 根目录：[`../01-liyupi-ai-guide-知识库脉络.md`](../01-liyupi-ai-guide-知识库脉络.md)。

> 编号 01–13 与 `70/README.md` 总表、`ai-guides-list.psv` 保持一致。02–13 的单篇都在本目录；01 因先于本目录建立，文件保留在上一级。

## 总表

| 编号 | 仓库 | 一句话定位 | 单篇脉络 | 本地目录 | 许可 | 建议优先级 |
|---|---|---|---|---|---|---|
| 01 | [liyupi/ai-guide](https://github.com/liyupi/ai-guide) | 中文 AI 学习资源大而全导航，已做深度分类 | [01 深度脉络](../01-liyupi-ai-guide-知识库脉络.md) | `../../liyupi-ai-guide/` | CC BY-NC-SA | P0 入口 |
| 02 | [microsoft/generative-ai-for-beginners](https://github.com/microsoft/generative-ai-for-beginners) | 微软 21 课生成式 AI 系统入门（多语言、含 RAG/Agent） | [02 脉络](./02-microsoft-generative-ai-for-beginners.md) | `../../microsoft-generative-ai-for-beginners/` | MIT | P1 体系 |
| 03 | [microsoft/ai-agents-for-beginners](https://github.com/microsoft/ai-agents-for-beginners) | 微软 15 单元 Agent 专项课（工具、RAG、规划、多智能体、协议、记忆） | [03 脉络](./03-microsoft-ai-agents-for-beginners.md) | `../../microsoft-ai-agents-for-beginners/` | MIT | **P0 Agent 主线** |
| 04 | [mlabonne/llm-course](https://github.com/mlabonne/llm-course) | 免费 LLM 课程路线索引，课程在外部 notebook | [04 脉络](./04-mlabonne-llm-course.md) | `../../mlabonne-llm-course/` | Apache-2.0 | P2 路线 |
| 05 | [datawhalechina/llm-cookbook](https://github.com/datawhalechina/llm-cookbook) | 中文大模型开发 cookbook（Prompt/LangChain/RAG/Agent 跟做） | [05 脉络](./05-datawhalechina-llm-cookbook.md) | `../../datawhalechina-llm-cookbook/` | **CC BY-NC-SA 4.0** | P1 跟做 |
| 06 | [datawhalechina/self-llm](https://github.com/datawhalechina/self-llm) | 开源模型本地/国产硬件部署与微调指南 | [06 脉络](./06-datawhalechina-self-llm.md) | `../../datawhalechina-self-llm/` | Apache-2.0 | P2 私有化/微调 |
| 07 | [datawhalechina/llm-universe](https://github.com/datawhalechina/llm-universe) | 中文 RAG 知识库问答入门与开源应用解读 | [07 脉络](./07-datawhalechina-llm-universe.md) | `../../datawhalechina-llm-universe/` | **待核**（无标准 LICENSE） | **P0 RAG** |
| 08 | [huggingface/agents-course](https://github.com/huggingface/agents-course) | HF 官方轻量 Agent 课程 + 测验 | [08 脉络](./08-huggingface-agents-course.md) | `../../huggingface-agents-course/` | Apache-2.0 | P1 概念查漏 |
| 09 | [anthropics/claude-cookbooks](https://github.com/anthropics/claude-cookbooks) | 官方 Claude 编程、Agent SDK、评测、成本与可观测配方 | [09 脉络](./09-anthropics-claude-cookbooks.md) | `../../anthropics-claude-cookbooks/` | MIT | **P0 工程落地** |
| 10 | [openai/openai-cookbook](https://github.com/openai/openai-cookbook) | OpenAI 官方 RAG/函数调用/结构化输出/评测示例与 AGENTS 样本 | [10 脉络](./10-openai-openai-cookbook.md) | `../../openai-openai-cookbook/` | MIT | **P0 工程落地** |
| 11 | [dair-ai/Prompt-Engineering-Guide](https://github.com/dair-ai/Prompt-Engineering-Guide) | 提示词工程系统方法、讲义与论文 | [11 脉络](./11-dair-prompt-engineering-guide.md) | `../../dair-ai-prompt-engineering-guide/` | MIT | P1 理论依据 |
| 12 | [github/awesome-copilot](https://github.com/github/awesome-copilot) | 官方 instructions/agents/skills/prompts 合集；**复用 01 区，不重复克隆** | [12 脉络](./12-github-awesome-copilot.md) | [`../../../01-通用规范/AI协作规范/awesome-copilot/`](../../../01-通用规范/AI协作规范/awesome-copilot/) | MIT | **P0 模板/技能来源** |
| 13 | [e2b-dev/awesome-ai-agents](https://github.com/e2b-dev/awesome-ai-agents) | 自治 Agent 项目与产品导航清单（选型黄页） | [13 脉络](./13-e2b-awesome-ai-agents.md) | `../../e2b-dev-awesome-ai-agents/` | 列表 NOASSERTION，**逐项核** | P2 选型 |

## 按 Java 后端落地的建议阅读顺序

1. **先建立工程判断**：09 Claude Cookbooks、10 OpenAI Cookbook、12 awesome-copilot → 看官方如何做工具调用、评测、成本、可观测、AGENTS/Skills。
2. **补 Agent/RAG 主线**：03 AI Agents 课、07 llm-universe、05 llm-cookbook → 把概念转成“检索—上下文—工具—引用—评测”的后端需求。
3. **补基础与理论**：02 生成式 AI 课、11 Prompt 指南、08 HF Agents 课。
4. **按需深入**：06 私有化/微调、04 通用路线、13 选型扫描、01 中文资源总导航。

## 与本库专题的主要关系

- **AGENTS / 上下文 / 提示词**：[`../../../31-AGENTS专题/README.md`](../../../31-AGENTS专题/README.md)、[`../../../60-编程最佳实践/README.md`](../../../60-编程最佳实践/README.md)、[`../../../团队内部实践（仅本地留存）/README.md`](../../../团队内部实践（仅本地留存）/README.md)
- **Skills / 外部技能审计**：[`../../../43-Skills技能体系/README.md`](../../../43-Skills技能体系/README.md)、[`../../../43-Skills技能体系/Agent与Skill的关系.md`](../../../43-Skills技能体系/Agent与Skill的关系.md)
- **RAG / 代码图谱 / 工程模板**：[`../../../41-Graphify代码图谱/README.md`](../../../41-Graphify代码图谱/README.md)、[`../../../30-模板与落地/`](../../../30-模板与落地/)
- **维护登记**：[`../../README.md`](../../README.md)、[`../../../90-维护与仓库清单/第三方仓库清单.md`](../../../90-维护与仓库清单/第三方仓库清单.md)

## 新增外部仓库时的固定动作

1. 在 `70/README.md` 总表、`ai-guides-list.psv`、`90-第三方仓库清单.md` 登记。
2. 克隆到 `70-外部仓库参考/<目录名>/`，并把目录加入根 `.gitignore`。
3. 在本目录新建 `NN-<仓库名>.md`，使用与 02–13 相同的六段结构。
4. 在本 README 总表追加一行；若形成横向路线，再更新 `../02-AI-Guide精选12仓知识地图.md`。
5. 许可、体积、commit、克隆日期写进元信息；不确定的许可标“待核”，不臆造。
6. 提交前按 Git 规范分组，等待确认后再 commit/push（克隆目录不入库）。

## 待办与风险

- [ ] 07 `llm-universe` 许可证待在线核实；13 列表内各项目许可需逐项确认。
- [ ] 12 `awesome-copilot` 的 `create-agentsmd` 旧路径已失效，需在本地仓重新搜索并回填。
- [ ] 05 为 CC BY-NC-SA，仅个人学习，不公开分发原文；06 等 Apache-2.0 也需保留版权与许可声明。
- [ ] 所有 notebook/脚本未实际运行；模型 Key、内网地址、客户数据禁止入库。
