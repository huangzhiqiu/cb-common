<!--
  Home Repo 中枢 AGENTS.md 模板（复制到中枢仓根目录后替换占位）。
  用法：
  1. 把本文件另存为中枢根的 AGENTS.md（若你的 harness 只加载 CLAUDE.md，
     则在 CLAUDE.md 写一行：@AGENTS.md）。
  2. 仅替换 <...> 占位与 Other Repos 列表；路径必须是本机真实存在的绝对路径。
  3. 若使用 home-repo-cli，Other Repos 两个标记之间的内容会由工具生成，
     手工修改会在 sync 时被覆盖；不使用该 CLI 时可自由编辑。
  4. 本文件只放“跨仓通用 + 导航”，不要复制各业务仓专属构建命令/模块细节。
-->

# AGENTS.md — <中枢仓名称，例如 ai-home>

## 这个仓库是什么

这里是我的 **Home Repo（启动与导航中枢）**：集中存放跨仓库共用的 skills、
共享规范、术语/ADR 与工具脚本，并通过下方指针导航到各个业务仓。

- 我通常从**本目录**启动 Agent，而不是从某个单一业务仓启动。
- 进入某个业务仓工作时，以该仓自己的 `AGENTS.md`、构建脚本和 CI 配置为准；
  本文件只负责找到它、提示先读什么，不替代项目级规则。
- 本中枢的共享条款权威来源：<填写，例如 ../30-模板与落地/AGENTS-java-springboot-template.md 或独立 shared/ 目录>。

## 工作原则

- 跨仓任务先输出**影响仓库清单、分支与依赖顺序、验证命令**，经我确认后再改代码。
- 每个业务仓的改动放在独立 feature 分支；不做与任务无关的重构，不扩大改动范围。
- 修改后必须运行该仓对应的构建/测试，并在结果中给出真实命令与输出摘要。
- 不读取、不输出 `.env`、密钥、token、凭据文件；remote URL 中如含凭据先脱敏。
- 涉及删除文件、强制推送、修改公共 API/数据库结构、升级公共基座版本时，先停下确认。
- 计划与实际不一致时，先说明原因和影响，不要自行扩大范围。

## 共享资料入口

- 通用 Java/Spring 条款：<路径或链接>
- 术语表：<shared/glossary.md 或 31-AGENTS专题/术语表.md>
- 架构决策（ADR）：<shared/adr/>
- 盘点/同步/体检脚本：<tools/ 或 ../30-模板与落地/>
- 学习路线：<../00-新手路线/README.md>

## Other Repos

<!-- home-repo:other-repos:start -->
<!-- 每行一个仓；格式：<名称>（一句话说明）: <本机绝对路径>。若缺失，从 <remote> clone。需要时加 hint。 -->

- <cb-common>（公共基座 starter/BOM，JDK 21 + Spring Boot 4.1）:
  <C:/Users/you/path/to/cb-common>。若缺失：`git clone https://github.com/<owner>/cb-common.git`。
  改动前先读该仓 `AGENTS.md` 与 `docs/`；版本升级遵循 BOM/Enforcer 方案。

- <messaging-app>（即时通讯业务，WebSocket/状态机/多模块）:
  <C:/Users/you/path/to/messaging-app>。若缺失：`git clone <remote>`。
  改动前先读该仓 `AGENTS.md`，注意多模块边界与 WebSocket 链路日志。

- <demo-or-acme>（starter 引用方示例/demo）:
  <C:/Users/you/path/to/demo>。若缺失：`git clone <remote>`。

<!-- 仓数量较多（约 >20）时，不要继续堆在本文件：按业务域拆到 docs/areas/*.md，
     并在下面只保留域索引。示例见 templates/repos-area.example.md。 -->
<!-- home-repo:other-repos:end -->

## 跨仓任务约定

- 先判断任务落在哪些仓，再给每个仓的分支名、改动点、验证方式与合并顺序。
- 公共基座（如 cb-common）版本变更后，需列出所有引用方的升级/回归清单。
- 每个仓独立小步提交；提交信息遵循该仓约定（可参考通用 Conventional Commits）。
- 完成后汇总：各仓分支、测试结果、未解决项、需要我人工确认或推送的操作。
