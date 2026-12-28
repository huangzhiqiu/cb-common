# 样例导读：`acme-home` 怎么参考

这是一个**脱敏、可复制**的 Home Repo 完整样例。组织名 `acme`、路径 `C:/dev/acme/...`、远端 `git@github.com:acme/...` 全部是占位，不对应你的真实仓库；套用前用 [`../../40-HomeRepo家仓库模式/scripts/inventory-repos.ps1`](../scripts/inventory-repos.ps1) 的盘点结果替换。

> 本导读在 `AI开发` 参考库内，不会随样例仓被复制走；`acme-home/` 内部的相对链接在你整体复制该目录后仍然有效。

---

## 1. 样例目录与每个文件的作用

```text
acme-home/
├── AGENTS.md                         # ★核心：中枢说明 + Other Repos 指针 + 跨仓规则
├── CLAUDE.md                         # 仅一行 @AGENTS.md（Claude Code 加载适配，可选）
├── README.md                         # 给人看的仓库首页
├── .gitignore                        # 忽略 repos/ 子仓、密钥与本地覆盖
├── home-repo.yaml                    # 可选 CLI 清单（home-repo-cli；原生 Windows 不支持，仅参考）
├── shared/                           # 跨仓“组织级增量”文档（不重复 05 的 Java 全文）
│   ├── java-conventions.md           #   与权威 Java 模板的关系 + 本组织额外约定
│   ├── glossary.md                   #   跨仓统一术语
│   └── adr/
│       └── 0001-use-home-repo.md     #   架构决策记录：为什么用 Home 而不是立刻 monorepo
├── docs/areas/                       # 仓多了以后按业务域拆分的指针（渐进披露）
│   ├── platform.md                   #   公共基座/认证/CI 域
│   └── billing.md                    #   计费/支付域
├── skills/
│   └── cross-repo-release/SKILL.md   # 一个可复用技能：公共基座跨仓发版检查清单
└── repos/
    └── README.md                     # 可选：方式二的子仓克隆目录（默认 gitignore）
```

| 文件 | 你要改成什么 | 不建议做的事 |
|---|---|---|
| `AGENTS.md` 的 Other Repos | 真实仓名、一句话职责、**实测绝对路径**、clone URL、“先读 AGENTS”提示 | 不要把每个仓的构建细节全文抄进来；那些留在各仓 `AGENTS.md` |
| `shared/java-conventions.md` | 只写**跨仓增量/例外**，并指向权威 Java 模板 | 不要复制整份 `05` 模板形成第二份会漂移的源 |
| `shared/glossary.md` | 你们真实的模块/术语/缩写（如 业务域、traceId、Market） | 不要写一次性需求细节 |
| `adr/0001-*.md` | 记录“为什么选 Home、放弃了什么、何时重评” | 不要把 ADR 写成会议流水账 |
| `docs/areas/*.md` | 仓超过约 20 个或按业务域分工时再拆 | 只有 3–5 个仓时不必提前拆 |
| `skills/cross-repo-release/` | 改成你真实的版本号、Nexus、回归与发布步骤 | 不要在 skill 里放凭据/token |
| `home-repo.yaml` | 仅当你在 WSL/macOS/Linux 用该 CLI 时维护 | Windows 原生不要强装；手工维护 AGENTS 即可 |
| `.gitignore` | 按是否采用 `repos/` 内克隆调整 | 不要提交子仓代码、`.env`、本地路径覆盖 |

---

## 2. 三种使用方式

### 方式 A：只看，不复制（推荐第一次）

对照 [`acme-home/AGENTS.md`](acme-home/AGENTS.md) 的结构，在你现有 `AI开发` 库或笔记里草拟自己的指针；先不迁移任何文件。配合 [`../图解HomeRepo.md`](../图解HomeRepo.md) 的图 3、图 4 理解执行顺序。

### 方式 B：复制成一个新的本地中枢目录

```powershell
$src = 'C:\Users\Administrator\Desktop\项目基础包建设\AI开发\40-HomeRepo家仓库模式\examples\acme-home'
$dst = 'C:\Users\Administrator\Desktop\ai-home'   # 改成你想要的位置
Copy-Item -LiteralPath $src -Destination $dst -Recurse
```

然后：

1. 运行盘点脚本，得到真实仓库路径与 remote；
2. 全局替换 `AGENTS.md`、`docs/areas/*.md`、`home-repo.yaml` 中的 `<...>` 与 `C:/dev/acme`；
3. 删除用不到的示例域文件或 skill；
4. 在该目录启动 Agent，让它**只读**核对路径并说明跨仓计划，不修改业务仓。

是否 `git init`、是否推送到私有远端由你决定（参考主文档第 8、9 节）；样例**没有**替你初始化 Git 或提交。

### 方式 C：作为未来独立 `ai-home` 仓的内容基础

当你确认要把 `05`/`06` 的稳定共享件迁出时，再按主文档第 8 节用 `git subtree split` 或新仓 + 保留历史的方式迁移，并批量修正链接。这是独立重构，需要你明确确认后再做。

---

## 3. 套用检查清单

- [ ] 盘点脚本已跑出真实清单，纳入/排除的仓都有结论。
- [ ] `AGENTS.md` 每个指针的路径存在、remote 正确、提示语符合该仓实际（JDK/Spring Boot/模块边界）。
- [ ] 个人路径与团队路径分开：团队共享版用相对约定（如统一 `~/repos`），本机绝对路径用本地覆盖或不提交。
- [ ] `shared/` 只放跨仓增量，Java 完整条款仍指向 `05` 权威模板或未来随仓携带的副本。
- [ ] 不含 `.env`、密钥、带 token 的 remote URL。
- [ ] 已约定：子仓改动走新分支；发布、推送、合并、Nexus 上传需人工确认。
- [ ] 从 Home 启动做过一次只读跨仓规划演练。

---

## 4. 与本库其他部分的对应

- 规则“怎么写、放哪、多工具怎么加载”：[`../../31-AGENTS专题/README.md`](../../31-AGENTS专题/README.md)
- Java/Spring 完整模板与三工具同步脚本：[`../../30-模板与落地/AGENTS-java-springboot-template.md`](../../30-模板与落地/AGENTS-java-springboot-template.md)、[`../../30-模板与落地/三工具共享AGENTS.md方案.md`](../../30-模板与落地/三工具共享AGENTS.md方案.md)
- 打怪升级中的工作流/门禁阶段：[`../../00-新手路线/README.md`](../../00-新手路线/README.md)
- Home 模式完整文字说明与 Windows 限制：[`../README.md`](../README.md)
