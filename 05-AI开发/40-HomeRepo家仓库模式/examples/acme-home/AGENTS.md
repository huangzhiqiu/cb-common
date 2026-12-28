# AGENTS.md — acme-home（示例）

> 这是 Home Repo 根文件的“填好样例”。`acme`、路径、remote、版本均为虚构占位。
> 复制后用 inventory-repos.ps1 的真实盘点结果替换；`home-repo:other-repos` 两个标记之间若使用 CLI 会被自动生成，不用 CLI 时可自由编辑。

## 这个仓库是什么

`acme-home` 是团队的 **Home Repo（启动与导航中枢）**：集中维护跨仓共享的术语、架构决策、
发版流程与技能，并通过下面的指针导航到各个业务仓。日常跨仓需求从本目录启动 Agent；
进入具体业务仓后，以该仓自己的 `AGENTS.md`、构建脚本和 CI 为项目级权威。

## 工作原则

- 跨仓任务先输出“影响仓库 + 分支 + 依赖顺序 + 验证命令”的计划，确认后再改代码。
- 每个仓在独立 feature 分支小步提交；不做无关重构，不扩大改动范围。
- 修改后运行该仓真实的构建/测试，并汇报命令与结果；未验证不得声称完成。
- 不读取或输出 `.env`、密钥、token、凭据；remote URL 含凭据时先脱敏。
- 以下操作必须停下确认：强制推送、删除文件/分支、改公共 API 或数据库结构、
  发布制品到 Nexus、升级公共基座版本并合并到引用方主干。
- 计划与实际不符时先说明原因，不自行扩大范围。

## 共享资料

- Java/Spring 完整编码条款：以组织权威模板为准（本机参考库 `30-模板与落地/AGENTS-java-springboot-template.md`；独立成仓后改为随仓 `shared/java-spring-template.md` 或内部文档链接）。
- 本组织跨仓增量约定：[`shared/java-conventions.md`](shared/java-conventions.md)
- 统一术语：[`shared/glossary.md`](shared/glossary.md)
- 架构决策：[`shared/adr/`](shared/adr/)
- 跨仓发版技能：[`skills/cross-repo-release/SKILL.md`](skills/cross-repo-release/SKILL.md)

## Other Repos

<!-- home-repo:other-repos:start -->

- **cb-common**（Java 公共基座：BOM、starter、版本守卫；JDK 21 + Spring Boot 4.1）:
  `C:/dev/acme/cb-common`。缺失时 `git clone git@github.com:acme/cb-common.git`。
  改动前先读该仓 `AGENTS.md` 与 `docs/`；发版遵循 [`cross-repo-release`](skills/cross-repo-release/SKILL.md)。

- **messaging-app**（即时通讯服务：WebSocket、状态机、多模块、多 Market 适配）:
  `C:/dev/acme/messaging-app`。缺失时 `git clone git@github.com:acme/messaging-app.git`。
  改动前先读该仓 `AGENTS.md`，注意模块边界、traceId 日志与 WebSocket 链路。

- **order-service**（订单业务服务，cb-common 引用方）:
  `C:/dev/acme/order-service`。缺失时 `git clone git@github.com:acme/order-service.git`。
  升级 cb-common 版本后必须跑该仓回归。

- **web-storefront**（前端商城）:
  `C:/dev/acme/web-storefront`。缺失时 `git clone git@github.com:acme/web-storefront.git`。
  涉及接口字段变更时与 order-service 联动确认空值/错误码约定。

- **acme-demo**（starter 引用示例与自动化测试工程）:
  `C:/dev/acme/acme-demo`。缺失时 `git clone git@github.com:acme/acme-demo.git`。

> 仓数量增多后，把指针按业务域拆到 `docs/areas/`，本处只保留域索引：
>
> - 平台与公共基座：[`docs/areas/platform.md`](docs/areas/platform.md)
> - 交易与计费：[`docs/areas/billing.md`](docs/areas/billing.md)

<!-- home-repo:other-repos:end -->

## 跨仓任务约定

1. 先列出受影响仓库与依赖方向（典型：`cb-common` → 制品版本 → `messaging-app`/`order-service`/`acme-demo`）。
2. 每个仓使用独立分支（建议 `feature/<需求>-<仓>`）；需要并行时使用 git worktree。
3. 公共基座变更先在本仓完成测试与版本守卫，再按发版技能生成版本与升级清单。
4. 引用方逐仓升级、测试、提交；最后汇总各仓分支、测试输出、待人工合并/发布项。
5. 不自动 push、不自动合并、不自动上传 Nexus；这些动作由我确认后执行。
