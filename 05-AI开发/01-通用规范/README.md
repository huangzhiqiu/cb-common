# 01 · 通用开发规范（与具体 AI 工具无关）

> 这一层沉淀**语言规范、AI 协作规范、框架实践、Git 工程规范**，对 opencode / VS Code / IDEA 三个工具都成立。
> 工具各自的安装、插件、快捷键与专属配置在同级的 `../02-opencode`、`../03-VSCode`、`../04-IDEA`；可直接复制的模板在 `../30-模板与落地`。

```mermaid
flowchart TD
    A[通用规范层] --> B[Java 编码规范<br/>P3C / Google Style / 格式化]
    A --> C[AI 协作规范<br/>AGENTS.md / Instructions / Skills]
    A --> D[Spring 与框架实践<br/>PetClinic / Spring Build 风格]
    A --> E[Git 与工程规范<br/>Conventional Commits]
    B --> F[根 AGENTS.md 单一事实源]
    C --> F
    D --> F
    E --> F
    F --> G[opencode]
    F --> H[VS Code + Copilot]
    F --> I[IDEA + Junie / AI Assistant]
```

---

## 1. 本目录仓库清单（均为 `--depth 1` 浅克隆的官方/高星仓库）

| 分类 | 本地目录 | 来源仓库 | 是什么 / 优先看哪里 |
|---|---|---|---|
| Java 规范 | `Java编码规范/p3c` | alibaba/p3c | **阿里 Java 开发手册（黄山版）** 与 IDEA/Eclipse 插件、PMD 规则。先读根目录 `Java开发手册(黄山版).pdf`；在线版在 `p3c-gitbook/`；IDE 格式化在 `p3c-formatter/eclipse-codestyle.xml`；IDEA 插件源码在 `idea-plugin/` |
| Java 规范 | `Java编码规范/styleguide` | google/styleguide | Google 各语言风格指南合集。Java 正文看 `javaguide.md`（命名、格式、注释、异常、并发等） |
| Java 格式化 | `Java编码规范/google-java-format` | google/google-java-format | Google 官方 Java 格式化器，含 **IntelliJ 插件**与 CLI；适合让团队格式零争论（README 有 IDEA 插件安装说明） |
| AI 协作 | `AI协作规范/agents-md` | agentsmd/agents.md | **AGENTS.md 开放标准官网源码**。先读根 `AGENTS.md`、`Technical_Charter.pdf`，官网正文在 `pages/index.tsx` |
| AI 规则库 | `AI协作规范/awesome-copilot` | github/awesome-copilot | ⭐ **最实用的规则/技能宝库**。`instructions/` 有 180+ 现成规则，`skills/` 有 300+ 可复用技能，另有 `agents/ hooks/ workflows/ cookbook/`，根目录自带 `AGENTS.md` |
| AI 规则库 | `AI协作规范/awesome-cursorrules` | PatrickJS/awesome-cursorrules | Cursor `.mdc` 规则精选。Java 直接看 `rules/java-general-purpose-cursorrules-prompt-file.mdc`、`rules/java-springboot-jpa-cursorrules-prompt-file.mdc`（frontmatter + 正文，可改写进 AGENTS.md） |
| AI 规则库 | `AI协作规范/awesome-claude-code` | hesreallyhim/awesome-claude-code | Claude Code 生态精选（agents/skills/commands/hooks）。`templates/`、`resources/` 可借鉴；其组织方式对 opencode 同样适用 |
| Spring 实践 | `Spring与框架实践/spring-petclinic` | spring-projects/spring-petclinic | **Spring 官方标杆示例**：分层、JPA、缓存、校验、测试、Docker/K8s/DevContainer 一应俱全，是“标准 Spring Boot 项目长什么样”的参照物 |
| Spring 风格 | `Spring与框架实践/spring-cloud-build` | spring-cloud/spring-cloud-build | Spring 官方构建约定，内含**可直接导入 IDEA 的代码风格 XML**、Checkstyle 规则、Eclipse 格式化与 `.editorconfig` |
| Git 规范 | `Git与工程规范/conventionalcommits.org` | conventional-commits/conventionalcommits.org | 约定式提交规范官网源码，规范正文在 `content/`（中英文），定义 `type(scope): subject` 与 BREAKING CHANGE |

---

## 2. Java 编码规范怎么用（P3C + Google + Spring 三套如何取舍）

三套不是互斥，建议这样组合：

1. **强制底线用阿里 P3C**：中文、覆盖编程规约/异常日志/单元测试/安全/MySQL/工程结构，IDEA 装「Alibaba Java Coding Guidelines」插件实时扫描；CI 用 `p3c-pmd` 或其 PMD/Checkstyle 规则卡口。
2. **格式与排版用一套自动格式化器统一**，避免人工争论：
   - 方案 A（推荐与 Spring 栈一致）：IDEA 导入 `Spring与框架实践/spring-cloud-build/spring-cloud-build-tools/src/main/resources/intellij/Intellij_Spring_Boot_Java_Conventions.xml`，VS Code/Eclipse 用同目录 `spring-cloud-dependencies-parent/eclipse-code-formatter.xml`。
   - 方案 B（Google 风格）：IDEA 插件市场装 **google-java-format** 插件（仓库 `Java编码规范/google-java-format`），或用 `styleguide/javaguide.md` 作为人工标准。
   - 方案 C（阿里 Eclipse 格式）：`Java编码规范/p3c/p3c-formatter/eclipse-codestyle.xml`，VS Code Java 的 `java.format.settings.url` 指向它。
   - 注意：Google 已把旧的 `intellij-java-google-style.xml` 从 `google/styleguide` 最新分支移除（改为 google-java-format 插件分发），所以本库没有该 XML，属正常现象。
3. **架构与写法对照 `spring-petclinic`**：Controller/Service/Repository 分层、DTO/Entity 分离、测试切片、缓存与校验的标准写法都能在里面找到对应代码，比读抽象规范更直观。
4. 落地到 `cb-common` 与业务工程时，把团队特有的红线（BOM 版本仲裁、starter 不写业务、traceId 透传、WebSocket 会话、Nexus 发布、向后兼容）写进项目根 `AGENTS.md`（模板见 `../30-模板与落地/AGENTS-java-springboot-template.md`），通用规范只作为引用，不要整份复制。

### 2.1 推荐的 Java 质量工具链（在父 POM 按需引入，本库只存规范不存工具源码）

- 格式化：Spotless（可绑定 google-java-format / Eclipse formatter）。
- 静态检查：Checkstyle、PMD（含 P3C 规则集）、SpotBugs + FindSecBugs。
- 依赖与漏洞：OWASP dependency-check、Maven Enforcer（锁定 JDK/Maven 版本与依赖收敛）。
- 测试：JUnit 5、AssertJ、Mockito、Spring Boot Test、Testcontainers、JaCoCo。
- 这些工具的版本由 `cb-common-bom` / 父 POM 统一管理，业务模块只声明插件与规则路径。

---

## 3. AI 协作规范（本层的核心）

### 3.1 AGENTS.md 是什么

`AGENTS.md` 是放在仓库根（也可在子目录）的 Markdown 指令文件，AI 编码代理每次会话自动加载，用来记录**代码本身读不出来的信息**：精确的构建/测试命令、模块边界、必须遵守的约定、不能碰的禁区、完成定义（DoD）。它是跨工具的开放格式，opencode、Junie、Codex 等原生支持；VS Code Copilot、IDEA 各代理通过原生识别或派生文件消费（详见 `../30-模板与落地/三工具共享AGENTS.md方案.md`）。

写好它的要点（来自官方与 2500+ 仓库经验）：

- **写可执行命令，不写描述**：`./mvnw -pl xxx test -Dtest=...` 比“请运行测试”有效。
- **一行一个目录/包的架构地图**：说明“这里放什么、不能做什么”，而不是大段散文。
- **约定配一个真实范例文件指针**：“错误码用法见 `common/exception/BizException.java`”，不要复制代码（副本会腐烂）。
- **显式写“禁区/陷阱”**：需要 Docker 的测试、生成代码目录、不能改的迁移脚本、必须拆两个 PR 的变更等。
- **保持精简（建议 ≤ 200 行）**：细节拆到 `docs/ai/*.md` 或 skills，根文件做索引。
- **写清验证与交付格式**：跑了什么命令、看到什么结果、哪些没验证。

### 3.2 awesome-copilot 里和你技术栈高度匹配的现成文件（本地路径）

规则（`AI协作规范/awesome-copilot/instructions/`，本质是带 frontmatter 的 Markdown，可改写进 AGENTS.md 或作为 Copilot instructions）：

- `springboot.instructions.md`、`springboot-4-migration.instructions.md`（Boot 3→4 迁移指针，指向同名 skill）
- `java-upgrade.instructions.md`、`java-junit5-assertions.instructions.md`
- `intellij-java-kotlin.instructions.md`（IDEA 内 Java/Kotlin 规则）
- `java-mcp-server.instructions.md`、`copilot-sdk-java.instructions.md`（若你要开发 MCP/AI 应用）
- `code-review-generic.instructions.md`、`security-and-owasp.instructions.md`
- `context-engineering.instructions.md`、`spec-driven-workflow-v1.instructions.md`、`task-implementation.instructions.md`
- `devops-core-principles.instructions.md`、`github-actions-ci-cd-best-practices.instructions.md`
- `oop-design-patterns.instructions.md`、`object-calisthenics.instructions.md`、`self-explanatory-code-commenting.instructions.md`

技能（`AI协作规范/awesome-copilot/skills/`，每个目录一个 `SKILL.md`，是可复用的分步工作流；opencode 也有自己的 `.opencode/skills/` 机制，思路通用）：

- Java/Spring 主线：`java-development/`、`java-springboot/`、`spring-boot-testing/`、`spring-security/`、`spring-observability/`、`java-hibernate-jpa/`、`java-testcontainers/`、`java-junit/`、`java-debugging/`、`java-diagnostics/`、`java-refactoring-extract-method/`、`java-refactoring-remove-parameter/`、`java-add-graalvm-native-image-support/`
- 升级迁移：`java-upgrade/`、`spring-boot-4-migration/`、`javax-to-jakarta-migration/`
- 工程流程：`create-agentsmd/`、`copilot-instructions-blueprint-generator/`、`generate-custom-instructions-from-codebase/`、`conventional-commit/`、`conventional-branch/`、`git-commit/`、`repo-standardizer/`、`editorconfig/`、`architecture-blueprint-generator/`、`create-architectural-decision-record/`、`spec-driven-*`、`test-gap-audit/`、`security-review/`、`codeql/`
- 脚手架：`create-spring-boot-java-project/`、`openapi-to-application-java-spring-boot/`

> 用法：不要整库照搬。挑 3–5 个当前最痛的主题（例如 `spring-boot-testing`、`conventional-commit`、`create-agentsmd`），读其 `SKILL.md`，把流程浓缩进项目 `AGENTS.md` 或复制到 opencode 的 `.opencode/skills/`。

### 3.3 Cursor / Claude 规则如何“为我所用”

- `awesome-cursorrules/rules/java-springboot-jpa-*.mdc` 展示了“AI 人设 + 技术栈 + 分层约束 + 实体/Repository 规则”的写法；其版本偏 Java 17 / Boot 3，**引用时按 JDK 21 + Boot 4.1、Jakarta、Jackson 3 修正**。
- `awesome-claude-code/templates/` 里有 agents/commands 模板，可对照改写成 opencode 的 `.opencode/agents/*.md`、`.opencode/commands/*.md`（opencode 主仓 `.opencode/` 本身就是真实范例，见 `../02-opencode/README.md`）。

---

## 4. Spring 与框架实践

- **spring-petclinic**：建议重点看 `pom.xml`（依赖与插件组织）、`src/main/java/.../`（分层与命名）、`src/test/java/`（`@WebMvcTest`、`@DataJpaTest` 等切片测试）、`docker-compose.yml`、`k8s/`、`.devcontainer/`。它是理解“Spring 官方推荐项目结构”的最快样本，也可作为让 AI 生成代码时的参照仓库（opencode 的 `references` 可把它挂为辅助上下文）。
- **spring-cloud-build**：除 IDEA/Eclipse 风格文件外，`spring-cloud-build-tools/src/main/resources/checkstyle.xml` 与 `checkstyle-suppressions.xml` 是成熟的 Checkstyle 规则样例；根目录 `.editorconfig`、`.springformat` 可直接复制到自己的工程统一基础格式。

---

## 5. Git 与提交规范（Conventional Commits 摘要）

完整规范见 `Git与工程规范/conventionalcommits.org/content/`（含中文）。要点：

```
<type>(<scope>): <subject>

<body>

<footer>
```

- `type`：`feat`（新功能）、`fix`（缺陷修复）、`docs`（文档）、`style`（格式，不改逻辑）、`refactor`（重构）、`test`（测试）、`build`（构建/依赖）、`ci`（CI 配置）、`perf`（性能）、`chore`（杂务）。
- `scope`：模块/包名，如 `websocket`、`common-log`、`bom`。
- `subject`：祈使句、简明描述“做了什么”，结尾不加句号；中文描述可。
- 破坏性变更：footer 写 `BREAKING CHANGE: <影响与迁移方式>`，或在 type/scope 后加 `!`，如 `feat(api)!: 统一返回体结构`。
- 示例：`fix(websocket): 修复断线重连后 MDC traceId 丢失`、`feat(starter-log): 增加 WebSocket 入站消息日志切面`。
- 分支命名建议：`feat/<模块>-<简述>`、`fix/<简述>`、`refactor/...`，与提交信息呼应。

---

## 6. 推荐落地组合（针对你的 Java + cb-common 场景）

1. 复制 `../30-模板与落地/AGENTS-java-springboot-template.md` 到目标工程根 `AGENTS.md`，替换模块名、命令、Nexus/BOM 信息。
2. IDEA 导入 Spring 代码风格 XML + 安装 P3C/Checkstyle/SonarLint 插件（见 `../04-IDEA/README.md`）；VS Code 复制 `../30-模板与落地/vscode/` 配置（见 `../03-VSCode/README.md`）。
3. 用 `../30-模板与落地/sync-ai-rules.ps1` 把 `AGENTS.md` 同步成 Copilot/Junie/Cursor 入口，做到三工具一份规则。
4. 把 `awesome-copilot/skills/` 中与当前迭代相关的 2–3 个技能读透并本地化；让 opencode 以 plan 模式先出方案、小步修改、跑测试再提交。
5. CI 增加：`mvn verify`、P3C/Checkstyle/SpotBugs、依赖漏洞扫描、`sync-ai-rules.ps1 -Check`，形成“AI 生成 → 自动卡口 → 人工 review”的闭环。

---

## 7. 如何更新这些参考仓库

这些都是浅克隆（`--depth 1`，不含完整历史，体积小）。更新单个仓库：

```powershell
cd "<本目录下某个仓库路径>"
git pull --ff-only
```

批量更新（在 `AI开发` 根目录执行，会遍历所有克隆仓库）：

```powershell
Get-ChildItem "C:\Users\Administrator\Desktop\项目基础包建设\AI开发" -Recurse -Directory -Filter ".git" -Force |
  ForEach-Object { git -C $_.Parent.FullName pull --ff-only --depth 1 }
```

若某个仓库上游地址变更（例如 opencode 已由 `sst/opencode` 迁至 `anomalyco/opencode`，旧地址会自动跳转），`git remote set-url origin <新地址>` 即可。
