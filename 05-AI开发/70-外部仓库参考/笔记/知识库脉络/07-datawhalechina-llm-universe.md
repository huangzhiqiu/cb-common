# 07 · datawhalechina/llm-universe 脉络

> 仓库：<https://github.com/datawhalechina/llm-universe>
> 本地：[`../../datawhalechina-llm-universe/`](../../datawhalechina-llm-universe/)
> 版本：`a1d24dd`（2026-12-29）｜约 232 MB｜**许可待核**（根目录与 README 未检出标准 LICENSE；DataWhale 多数教程为 CC BY-NC-SA，引用前需在仓库主页/作者声明确认）
> 形态：《动手学大模型应用开发》，面向小白开发者的 LLM 应用/RAG/知识库/开源应用解读；实测约 27 md、15 ipynb，另有 `docs/`、`notebook/`、`data_base/`、`figures/`。

## 一句话定位

中文、贴近“知识库问答 + RAG + Agent”的应用开发教程，结构比微软课更轻，适合快速理解一条可运行的 RAG 链路并作为需求原型。

## 真实结构

- 第一部分 **LLM 开发入门**：API 调用、Prompt、环境与基础应用。
- 第二部分 **进阶 RAG 技巧**（README 标注“正在创作”，内容可能不全）。
- 第三部分 **开源 LLM 应用解读**：对代表性开源应用的源码/架构拆解。
- `notebook/` 可运行示例；`data_base/` 为知识库数据；`docs/` 为文档站。

## Java 后端推荐路径

1. 跑通“文档切分—向量化—检索—拼装上下文—生成引用”的最小闭环，理解每一步的输入输出与失败模式。
2. 对照 [`41-Graphify`](../../../41-Graphify代码图谱/README.md)：向量检索解决“语义相似”，代码图谱解决“结构与调用关系”，二者互补而非替代。
3. 工程化时把示例中的硬编码 Key、内存存储、同步调用替换为：配置化密钥、持久化向量库、异步/超时/重试、日志与 traceId、评测集与回归。
4. Agent/工具部分与 [`03-ai-agents`](./03-microsoft-ai-agents-for-beginners.md)、[`09-claude-cookbooks`](./09-anthropics-claude-cookbooks.md) 对照。

## 与本库映射

| 主题 | 落点 |
|---|---|
| RAG/知识库/引用与幻觉 | [`60-最佳实践`](../../../60-编程最佳实践/README.md)、[`41-Graphify`](../../../41-Graphify代码图谱/README.md) |
| 提示词与上下文 | [`31-AGENTS`](../../../31-AGENTS专题/README.md)、[`05-llm-cookbook`](./05-datawhalechina-llm-cookbook.md) |
| 可运行工程约束 | [`30-模板与落地`](../../../30-模板与落地/)、cb-common 日志/测试/BOM |
| 开源应用架构拆解 | [`70/liyuPi 脉络`](../01-liyupi-ai-guide-知识库脉络.md) 与 [`43-Skills`](../../../43-Skills技能体系/README.md) |

## 注意

- 许可未在本地文件确认，**不要直接复制大段内容或商用**；先查在线仓库协议。
- 第二部分可能仍在更新；版本与 API 变化以在线最新内容为准。
- 未运行 notebook；`.env` 等本地配置不要提交。

## 待精读

- [ ] 提炼“企业知识库问答”的非功能需求（权限、引用溯源、更新与删除、评测、成本），作为 Java 侧设计输入。
