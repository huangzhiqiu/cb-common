# 02 · microsoft/generative-ai-for-beginners 脉络

> 仓库：<https://github.com/microsoft/generative-ai-for-beginners>
> 本地：[`../../microsoft-generative-ai-for-beginners/`](../../microsoft-generative-ai-for-beginners/)
> 版本：`899f0de`（2026-12-29 浅克隆）｜体积约 1274 MB（含多语言翻译与图片）｜许可 MIT
> 形态：微软 **21 课生成式 AI 入门**，每课含 README、代码、图片与多语言；实测约 2414 个 md、1568 个 ipynb（含全部语言版本，非英文单语量）。

## 一句话定位

系统、免费、结构完整的生成式 AI 应用开发课，适合建立“概念—Prompt—应用—安全—生命周期—RAG”的完整框架；但偏通用与 Azure 生态，Java 后端需自行替换为现有栈。

## 真实结构（顶层课程单元）

`00-course-setup`、`01-introduction-to-genai`、`02-exploring-and-comparing-different-llms`、`03-using-generative-ai-responsibly`、`04-prompt-engineering-fundamentals`、`05-advanced-prompts`、`06-text-generation-apps`、`07-building-chat-applications`、`08-building-search-applications`、`09-building-image-applications`、`10-building-low-code-ai-applications`、`11-integrating-with-function-calling`、`12-designing-ux-for-ai-applications`、`13-securing-ai-applications`、`14-the-generative-ai-application-lifecycle`、`15-rag-and-vector-databases`，后续单元见仓库目录（共 21 课）。

## Java 后端推荐路径

1. 概念与选型：`01`、`02`、`03`（负责任使用）。
2. Prompt 工程：`04`、`05`，与本库 [`60-编程最佳实践`](../../../60-编程最佳实践/README.md) 的提示词四阶路线对照。
3. 应用形态：`06` 文本生成、`07` 聊天应用、`08` 搜索/RAG 基础、`11` 函数调用（对应工具调用与 MCP 思路）。
4. 工程化：`13` 安全（密钥、注入、数据边界）、`14` 应用生命周期（评测、监控、发布）、`15` RAG 与向量库。
5. 图像/低代码/UX（`09`、`10`、`12`）按兴趣选读，非后端主线。

## 与本库映射

| 课程主题 | 本库落点 |
|---|---|
| Prompt、对话、上下文 | [`31-AGENTS专题`](../../../31-AGENTS专题/README.md)、[`60-编程最佳实践`](../../../60-编程最佳实践/README.md)、[`43-Skills`](../../../43-Skills技能体系/README.md) |
| 函数调用 / 工具 / MCP | [`30-模板与落地`](../../../30-模板与落地/)、[`41-Graphify`](../../../41-Graphify代码图谱/README.md)；MCP 细节以官方文档为准 |
| RAG / 向量检索 | `07-datawhale-llm-universe`、[`41-Graphify`](../../../41-Graphify代码图谱/README.md)；生产检索链路仍走 cb-common 的日志/trace/测试约束 |
| 安全与生命周期 | [`团队内部实践（仅本地留存）`](../../../团队内部实践（仅本地留存）/README.md)、[`50/05-Skills获取清单`](../../../团队内部实践（仅本地留存）/05-团队Skills获取清单.md) 的审计与合规要求 |

## 注意

- 多语言目录导致文件数虚高；只读英文可进入各课 `README.md` 与 `code/`。
- 代码示例多为 Python/Azure，**不作为 Java 实现直接复制**；引用模型与 Azure 服务版本需标注采集日期。
- 未执行其中脚本；运行 notebook 需自备模型 Key 与依赖。

## 待精读

- [ ] `04`/`05` Prompt 与高级技巧，提炼可执行规则到 60 或 31。
- [ ] `13` 安全 + `14` 生命周期，与团队 AI 实践的权限/评审/回滚流程对齐。
