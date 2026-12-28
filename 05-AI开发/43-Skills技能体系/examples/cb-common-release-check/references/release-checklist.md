# cb-common 发布检查清单（详细版）

> 本文件在 `SKILL.md` 要求“按清单发布”或排查发布错误时才加载。仅为流程参考；任何 deploy、tag、push 都需用户明确确认。

## 发布前

- [ ] 版本号已按语义化版本更新（`revision` / `<version>`），且与 changelog 一致。
- [ ] 父 POM、BOM、各 starter 模块版本一致；依赖的 Spring Boot 版本已在 BOM 中管理。
- [ ] 全量测试通过：`.\mvnw.cmd verify`（或指定模块 `-pl ...`）。
- [ ] Enforcer 规则（依赖收敛、禁止的版本/类）通过。
- [ ] 工作区无遗漏改动；外层无关仓库改动不纳入本次提交（禁止 `git add -A`）。
- [ ] 已在独立 worktree 或分支完成验证（见 `42-GitWorktree并行开发`）。

## 发布

- [ ] Maven `settings.xml` 中 Nexus 的 `server` 凭据与 `distributionManagement` 的 `id` 匹配。
- [ ] 先发布快照/候选版本验证依赖解析，再发正式版本。
- [ ] 发布命令由用户明确确认后执行，例如：

  ```powershell
  .\mvnw.cmd clean deploy -DskipTests=false
  ```

- [ ] 发布后在 Nexus 确认构件、sources/javadoc（如启用）与 POM 完整。

## 发布后

- [ ] 用一个真实引用方 demo 升级到新版本，验证依赖解析、自动配置与日志链路。
- [ ] 打 tag（如 `v1.0.0`）并推送；提交信息遵循仓库约定。
- [ ] 更新 changelog 与根 README 版本说明。
- [ ] 若出现回归，按回滚方案处理：升级版本而非覆盖已发布构件（Nexus 正式版本通常不可覆盖）。

## 常见错误

| 现象 | 可能原因 | 处理方向 |
|---|---|---|
| `401 Unauthorized` | 凭据缺失/错误，或 `server id` 不匹配 | 核对 `settings.xml` 与 `distributionManagement.id`，勿把密码写入仓库 |
| `403 Forbidden` | 账号无部署权限或仓库策略禁止重复发布 | 联系 Nexus 管理员；新版本号重新发布 |
| 依赖解析失败 | BOM 未管理版本、网络/镜像问题 | 检查 BOM 导入顺序、`mvn dependency:tree`、镜像配置 |
| Enforcer 失败 | 版本冲突或禁止依赖 | 按规则收敛/排除，不要直接跳过校验 |
