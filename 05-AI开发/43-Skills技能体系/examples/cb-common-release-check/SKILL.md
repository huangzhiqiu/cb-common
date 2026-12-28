---
name: cb-common-release-check
description: 当需要发布、打包、上传 cb-common 到 Nexus，或在发版前做 JDK/Maven/pom 版本/工作区改动自检时使用。只做只读检查，不自动 deploy、commit 或 push。
---

# cb-common 发版前自检

## 何时使用

- 用户说“发版 / 打包 / 上传 Nexus / release / 检查能不能发布”。
- 在执行 `mvn deploy` 之前做环境、版本与工作区检查。

## 步骤

1. 运行只读检查脚本（不会修改代码、不会 push、不会 deploy）：

   ```powershell
   pwsh -File scripts/Check-ReleaseReadiness.ps1 -ProjectDir <cb-common 根目录>
   ```

2. 若报告版本不一致、工作区有未提交改动，先向用户说明并等待确认；**不得自行提交、覆盖或回滚**。
3. 需要真正验证构建时，经用户明确同意后运行：

   ```powershell
   .\mvnw.cmd -q -N validate
   ```

4. 检查全部通过后，按 [`references/release-checklist.md`](references/release-checklist.md) 执行发布；Nexus 401/403 等问题也在该文档排查。

## 禁止动作

- 不得自动执行 `mvn deploy`、`git commit`、`git push`、`git add -A`。
- 不得在技能或脚本中写入 Nexus 密码、token；凭据使用 Maven `settings.xml` 或环境变量。
- 版本号变更属于不可逆发布操作，必须由用户明确确认。
