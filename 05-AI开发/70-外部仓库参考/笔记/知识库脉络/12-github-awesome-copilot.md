# 12 · github/awesome-copilot 脉络（复用 01 区，不重复克隆）

> 仓库：<https://github.com/github/awesome-copilot>
> **本机位置（复用）**：[`../../../01-通用规范/AI协作规范/awesome-copilot/`](../../../01-通用规范/AI协作规范/awesome-copilot/)（90 第三方清单编号 5，2026-12-25 克隆，约 265 MB）
> 许可：MIT（GitHub API）｜形态：GitHub 官方社区的 instructions、agents、**skills**、prompts 与配置合集。
> 关联：[`43-Skills技能体系`](../../../43-Skills技能体系/README.md)、[`31-AGENTS专题`](../../../31-AGENTS专题/README.md)、[`50/05-团队Skills获取清单`](../../../团队内部实践（仅本地留存）/05-团队Skills获取清单.md)

## 一句话定位

目前最直接的“可复用指令/技能/代理模板库”之一，也是本库 AGENTS、Skills 体系的外部来源；2026-12-29 检索时 `prompts/create-agentsmd.prompt.md` 的旧路径经 API/raw 均 404，说明目录已重组，需在仓内重新搜索。

## 真实结构（以 01 区克隆实际为准）

- 90 清单记录：约 **197 个 instructions、487 个 skills**（统计口径随版本变化）。
- 典型目录：`instructions/`、`skills/`、`agents/`、`prompts/`（或重组后的等价目录）、`plugins/` 等；含 Java/Spring Boot 迁移、测试、安全等主题。
- 具体文件名与分类请在本地目录用资源管理器/Glob 核对，本脉络不臆造清单。

## 推荐用法

1. 按需求检索：Java/Spring、测试、代码评审、安全、提交规范、Agent 编排等关键词。
2. 只借鉴**结构与规则**，不直接整包启用；安装/复制前按 [`43/README.md`](../../../43-Skills技能体系/README.md) §5 审计 `scripts`、hooks、网络与密钥权限。
3. 与本库自有 AGENTS/技能去重：通用规则收敛到 `31`/`30`，可执行硬约束放 CI/测试，技能只承载流程。
4. 若要找 `create-agents-md`：在仓内搜索文件名 `create-agents` 或 `agentsmd`，或使用 `npx skills find create-agents`；找到后作为 prompt 参考，而非同名 Skill。

## 与本库映射

| 内容 | 落点 |
|---|---|
| instructions / AGENTS 规则 | [`31-AGENTS专题`](../../../31-AGENTS专题/README.md)、[`30-模板与落地`](../../../30-模板与落地/) |
| skills 目录与脚本 | [`43-Skills`](../../../43-Skills技能体系/README.md)、`43/参考资料`（mattpocock、pstack、graphify 等） |
| agents / 子代理 | [`50/04-Subagent评审`](../../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md) |
| 团队技能获取 | [`50/05-Skills获取清单`](../../../团队内部实践（仅本地留存）/05-团队Skills获取清单.md) |

## 注意

- 01 区克隆已被根 `.gitignore` 忽略，不随外层提交；更新用 `git -C <目录> pull --ff-only`。
- 社区内容质量与许可需逐个确认；MIT 代码可参考，但 instructions 文案可能有额外条款。
- 不把外部技能的内网地址、密钥、客户数据复制进本库。

## 待精读

- [ ] 重新定位 `create-agentsmd` 并登记新路径；与本库 `31` 模板做差异比较。
- [ ] 从 skills 中筛出与 Java 后端/测试/评审相关的 5–10 个，按 43 流程审计后决定是否引入。
