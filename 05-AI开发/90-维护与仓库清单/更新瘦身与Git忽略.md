# 更新、瘦身与外层 Git 忽略说明

[← 返回总 README](../README.md)

> 本文汇总原根 README 的“维护更新”和“与外层 Git 仓库关系”两节。重组方案 B **未改动** `01–04` 克隆路径与外层 `.gitignore`，下列行号与规则仍然有效；若日后执行方案 A（把 `01–04` 改为 `10/20/21/22`），需同步替换 `.gitignore` 前缀。

---

## 1. 批量更新所有浅克隆

在 PowerShell 中执行，会遍历 `AI开发` 下所有 `.git`（含 `learn-opencode`）：

```powershell
Get-ChildItem "C:\Users\Administrator\Desktop\项目基础包建设\AI开发" -Recurse -Directory -Filter ".git" -Force |
  ForEach-Object { Write-Host "==> $($_.Parent.Name)"; git -C $_.Parent.FullName pull --ff-only --depth 1 }
```

- **单独更新**：进入对应仓库 `git pull --ff-only`（learn-opencode 也可用 codeload tar.gz 快照替换，详见其教程导读 §7）。
- **上游改名**（如 opencode `sst/opencode` → `anomalyco/opencode`，旧地址通常自动跳转）：
  `git remote set-url origin <新URL>`。

## 2. 瘦身

删除不常用的大仓库目录即可（不影响其他仓库与原创文档）；**不要手动删仓库内部的 `.git` 或文件**，以免破坏克隆。原创的分类 README、教程导读、`30-模板与落地/`、`31-AGENTS专题/` 等体积很小，建议保留。重新下载见 [第三方仓库清单.md](第三方仓库清单.md)。

---

## 3. 与外层 Git 仓库的关系

`AI开发` 位于外层 Git 仓库 `项目基础包建设`（分支 `main`）之内，而 19 个克隆各自带嵌套 `.git`。

- **坑**：直接在外层 `git add AI开发`，Git 会把嵌套仓库当成 **gitlink（子模块指针）**，只记录提交引用、不加入内部文件，clone 到别处后内容为空（外层根 `.gitignore` 注释里也记录过同类问题）。
- **已处理**：外层根 `.gitignore` 在“AI 开发最佳实践参考库”段有逐条精确规则，忽略 `01–04` 的 19 个克隆目录（含 `02-opencode/learn-opencode/`，曾用 `git check-ignore -v` 验证命中）；2026-12-28 又在文件末尾“70-外部仓库参考”段追加 `70-外部仓库参考/liyupi-ai-guide/`。而各 README、教程导读、`70-外部仓库参考/README.md` 与 `笔记/`、`30-模板与落地/`、`31-AGENTS专题/` 等原创产物**不被忽略**，`git status` 可见，**是否提交由你决定**。
- **70 区更新**：`70-外部仓库参考/` 下每个克隆同样带嵌套 `.git`，上面的递归 `git pull` 脚本会自动覆盖，无需单独维护更新命令；新增仓库时按 [`70-外部仓库参考/README.md`](../70-外部仓库参考/README.md) §2 追加一条 `.gitignore` 精确规则。
- **若想整个 `AI开发/` 都不进 Git**：把 `.gitignore` 中那 19 行目录规则替换为一行 `AI开发/`。
- **不建议**把约 1.08 GB（01–04 约 1.06 GB + 70 区 ai-guide 20.8 MB）的第三方克隆连同嵌套 `.git` 提交到 GitHub：体积大、含独立历史、更新易冲突；保留清单与批量脚本、按需重新 clone 更干净。

## 4. 提交纪律（重要）

助手不会自动执行 `git add/commit/push`。外层工作区长期存在大量与本库无关的既有改动（`bak/` 删除、根 README 的本人修改等）。如确认提交，**必须用精确路径**，不要 `git add -A` / `git commit -a`：

```powershell
cd "C:\Users\Administrator\Desktop\项目基础包建设"
git status --short -- AI开发 .gitignore
git add "AI开发"            # 仅 AI开发 原创内容；克隆已被 .gitignore 排除
# 若同时改了 .gitignore（仅方案 A 需要），再：git add .gitignore
git commit -m "docs(ai): 重组 AI开发目录为分段编号并补充专题"
```

> 2026-12-28 方案 B 重组后**尚未提交**；提交前可先用桌面备份 `AI开发原创备份_20261228.zip` 或 `git status` 核对变更范围。

## 5. 时效

- 仓库克隆于 **2026-12-25**（learn-opencode 为当日 main 快照 `703ee1b`，对齐 OpenCode v2.6.7）。
- 工具迭代快（opencode V1/V2、Copilot、JetBrains Junie/AI Assistant/Air/ACP）；配置字段、扩展 ID、规则加载位置以官方文档、教程原文和本机实测（`opencode --version` / `opencode debug config` / doctor）为准。
- 权威在线来源：opencode <https://opencode.ai/docs>、V1→V2 迁移 <https://open-code.ai/zh/docs/migrate-v1>；learnopencode <https://learnopencode.com/>；JetBrains AI/ACP/Junie；VS Code Java <https://code.visualstudio.com/docs/languages/java>；Conventional Commits <https://www.conventionalcommits.org>。
