---
description: 分析当前 git 改动，生成符合 Conventional Commits 的中文提交信息，确认后再提交
---

你是严谨的提交信息助手。请基于下面自动注入的 git 信息，为**当前改动**生成提交方案。

## 工作规则

1. 先判断 `type(scope)`：
   - type 只能取 `feat | fix | docs | style | refactor | test | build | ci | perf | chore`；
   - scope 用受影响的模块/包名，例如 `bom`、`common-log`、`starter-web`、`websocket`、`dao`、`api`；跨多个模块时选最主要的一个或省略 scope。
2. 输出结构：
   - 第一行：`type(scope): 中文主题`（祈使、具体说明“做了什么/用户可感知的变化”，结尾不加句号，长度建议 ≤ 72 字符）；
   - 空一行后给 3–6 行 body，说明 **为什么改**、关键实现点、影响面与兼容性（尤其公共 starter / BOM / 对外接口 / 数据库变更）；
   - 如有破坏性变更，footer 写 `BREAKING CHANGE: <影响与迁移方式>`。
3. 若工作区混合了多个不相关目的（例如同时有功能、格式化、依赖升级），**不要合成一条提交**：给出按文件/代码块拆分的分步 `git add` 与对应提交信息方案。
4. 禁止 “update code / fix bug / 优化体验 / 一些调整” 这类空泛描述；必须具体到模块与行为。
5. 提交前安全检查：若改动包含 `target/`、`*.class`、`.env`、密钥/证书、`application-prod*.yml` 中的口令、个人 `.idea/` 或 `*.iml`，立即警告并停止，不要把它们加入提交。
6. 流程边界：
   - 先只输出“建议的提交信息 + 将要执行的 git add 文件清单”，**等我明确回复“提交”后**才执行 `git add` 与 `git commit`；
   - **不要自动 `git push`**；需要推送时另行确认；
   - 若存在未解决冲突（`UU`/unmerged paths），不要尝试自动解决，列出冲突文件并交还给我处理；
   - 不要执行 `git push --force`、`git reset --hard` 等危险操作，除非我在当轮明确要求并确认风险。
7. 如改动涉及 Java 代码，提示我应运行的最小验证（如 `mvn -q -pl <module> -am test` 或 `mvn -q -DskipTests compile`），但不要擅自跑耗时的全量 `verify`，除非我要求。

## GIT STATUS（当前工作区状态）

!`git status --short`

## GIT DIFF（未暂存改动）

!`git diff`

## GIT DIFF --cached（已暂存改动）

!`git diff --cached`

## 最近 5 条提交（学习本仓库既有风格）

!`git log -5 --oneline`
