# 业务域索引：平台与公共基座（示例）

> 当主 `AGENTS.md` 的指针过长时，按域拆分。本文件列出“平台/基座/工具链”相关仓库。

- **cb-common**（BOM、starter、Enforcer、版本守卫、通用日志/响应）:
  `C:/dev/acme/cb-common`。缺失：`git clone git@github.com:acme/cb-common.git`。
  改动前读该仓 `AGENTS.md`；发版按 `skills/cross-repo-release/SKILL.md`。

- **auth-center**（统一认证与令牌）:
  `C:/dev/acme/auth-center`。缺失：`git clone <remote>`。
  涉及鉴权/令牌字段变更时，联动所有接入服务评估。

- **ci-templates**（流水线与质量门禁模板）:
  `C:/dev/acme/ci-templates`。缺失：`git clone <remote>`。
  `check-agents`、`sync -Check` 等门禁的 CI 片段在此维护。

- **acme-demo**（基座引用示例与自动化测试）:
  `C:/dev/acme/acme-demo`。缺失：`git clone git@github.com:acme/acme-demo.git`。
  基座发版前必须通过单模块与多模块两套 demo。
