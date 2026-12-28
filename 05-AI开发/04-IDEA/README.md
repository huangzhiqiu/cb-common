# 04 · IntelliJ IDEA + Java 独立规范

> IDEA 是 Java 主力 IDE。本目录提供系统中文教程仓库；代码风格 XML、P3C 规约插件源码、Spring Checkstyle 规则等放在 `../01-通用规范`（避免重复存储）。AI 部分覆盖 **Junie、JetBrains AI Assistant、IDEA 内 Copilot/Claude Agent**，以及在 IDEA 内置终端运行 **opencode** 的协作方式。

---

## 0. 本机环境现状与版本适配（2026-12-25 实测）

| IDE / 配置 | 实测值 | 说明 |
|---|---|---|
| **IntelliJ IDEA Community** | `D:\Program Files\JetBrains\ideaIC-2025.2.6.3.win\bin\idea64.exe`，配置根 `%APPDATA%\JetBrains\IdeaIC2025.2` | **当前主力**，版本 2025.2.6.3 |
| Community 已装插件 | `github-copilot-intellij`、`OpenCode_UI`、`lombok`、`Mermaid`（在 `IdeaIC2025.2\plugins`） | 已有 Copilot 与 opencode 的 IDE 内入口；**未装 Junie** |
| IntelliJ IDEA Ultimate | `D:\Program Files\JetBrains\IntelliJ IDEA 2023.3.6\bin\idea64.exe` | 2023.3.6；未见对应 Roaming 配置目录，可能未完成首启 |
| 残留配置 | `%APPDATA%\JetBrains\IntelliJIdea2025.1`（`plugins` 为空，对应程序已不在） | 确认无用后可自行删除，本参考库不会替你清理 |

**Community 版注意**：不含 Ultimate 的 Spring 专属支持（Spring 运行配置、`application.yml` 自动提示、Spring 工具窗口、Bean 导航等）。替代方案：用普通 **Application** 运行配置选 `@SpringBootApplication` 主类；构建/运行交给 Maven 工具窗口或 `.\mvnw.cmd spring-boot:run`；Spring 配置补全可用 VS Code + Spring Boot 扩展包。Lombok 插件已装，仍需确认 `Compiler → Annotation Processors → Enable annotation processing` 已勾选。

**Junie（JetBrains 自主 Agent）现状**：

- 本机**尚未安装** Junie。其插件 ID 为 `org.jetbrains.junie`；按 JetBrains 官方安装文档，**IntelliJ IDEA Community 要求 2025.1 或更高版本**，本机 Community 2025.2.6.3 **满足条件**，可在 `Settings → Plugins → Marketplace` 搜 **Junie** 安装（市场会自动匹配兼容 252 build 的版本）。参考：<https://www.jetbrains.com/help/junie/install-junie.html>
- 规则文件正从旧 `.junie/guidelines.md` 演进到 `.junie/AGENTS.md` 与根 `AGENTS.md`（查找顺序见第 5.1 节）。本库 `sync-ai-rules.ps1` 默认生成 `.junie/AGENTS.md`；若你安装的 Junie 版本只识别旧位置，运行脚本时加 `-JunieLegacy` 即会额外生成 `.junie/guidelines.md`（该文件一旦生成，之后不带开关也会被自动同步与 `-Check` 校验）。
- 趋势：JetBrains 正把 Junie 能力并入新的 Agent 工具窗口 **Air**，旧 Junie 插件在更新的 IDE 上有明确的停用时间表（Junie Legacy 在 2026.2/2026.3 之后的特定日期停止工作，Junie Lite 免费）。是否现在深度投入请结合 IDE 升级计划判断：<https://plugins.jetbrains.com/plugin/26104-junie-the-ai-coding-agent-by-jetbrains>
- 已装的 **OpenCode_UI** 可在 IDE 内对接本机 opencode；注意本机 opencode 是 **V1 1.19.3**（见 [`../02-opencode/README.md`](../02-opencode/README.md) 第 0 节），若日后升级到 V2，需确认该插件的兼容性。
- **ACP 官方接入（OpenCode_UI 不满足时的备选）**：JetBrains 系 IDE 支持通过 ACP（Agent Client Protocol）注册 `opencode acp`——在 `Settings → Tools → AI Assistant → Agents` 一类入口添加，或按 JetBrains 官方文档维护 `acp.json`；注册项形如 `{"OpenCode": {"command": "<opencode 绝对路径>", "args": ["acp"]}}`。**`command` 必须是绝对路径**（JetBrains GUI 进程通常不继承终端完整 PATH），本机可用 `C:\Users\Administrator\scoop\shims\opencode.exe`（或 `scoop\apps\opencode\current\opencode.exe`）。教程按 opencode v2.5.1+ 描述该协议（私有 stdio 服务、`--login` 等）；本机 V1.19.3 实测 `opencode acp --help` 已存在（exit 0），但 V1/V2 参数与行为可能不同，配置前先在终端运行 `opencode acp --help` 对照。详见 [opencode 教程导读 §4.4](../02-opencode/learnopencode教程导读与版本适配.md)、本地教程 [`08b-acp.md`](../02-opencode/learn-opencode/docs/5-advanced/08b-acp.md) 与 JetBrains 官方文档 <https://www.jetbrains.com/help/ai-assistant/acp.html>。
- 最稳妥的 IDEA↔opencode 协作仍是 `Alt+F12` 打开 IDEA 内置终端直接运行 `opencode`，三者共享项目根 `AGENTS.md`（见 [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)）。

**代码风格文件已自包含**：除第 1 节列出的 spring-cloud-build 原始路径外，可直接导入的副本放在 [`../30-模板与落地/idea/`](../30-模板与落地/idea/README.md)（含 `Intellij_Spring_Boot_Java_Conventions.xml`、`IntelliJ_Project_Defaults.xml` 与图文导入步骤），无需再翻参考库深层目录。

---

## 1. 本目录与关联参考仓库

| 内容 | 本地路径 | 说明 |
|---|---|---|
| IDEA 中文系统教程 | `IntelliJ-IDEA-Tutorial/`（judasn/IntelliJ-IDEA-Tutorial，高星经典教程） | 安装、界面、Maven、快捷键、调试、重构、模板、插件、VM 参数、缓存、VCS、数据库、远程调试等专题 Markdown |
| IDEA 代码风格 XML（Spring） | `../01-通用规范/Spring与框架实践/spring-cloud-build/spring-cloud-build-tools/src/main/resources/intellij/Intellij_Spring_Boot_Java_Conventions.xml` | 可直接 `Import Scheme` 导入；同目录还有 `Intellij_Project_Defaults.xml` |
| Eclipse 格式化 XML（VS Code 用，IDEA 也可借插件） | `../01-通用规范/Spring与框架实践/spring-cloud-build/spring-cloud-dependencies-parent/eclipse-code-formatter.xml` | Spring 官方 Eclipse 格式 |
| 阿里 P3C 插件与规则 | `../01-通用规范/Java编码规范/p3c/idea-plugin/`、`p3c/p3c-pmd/`、`p3c/Java开发手册(黄山版).pdf` | IDEA 插件「Alibaba Java Coding Guidelines」源码与规约 |
| Google 格式化 | `../01-通用规范/Java编码规范/google-java-format/` | 含 IntelliJ 插件，可替代手工代码风格配置 |

### 1.1 `IntelliJ-IDEA-Tutorial` 推荐阅读顺序（文件名即仓库内 md）

1. 安装与首次启动：`windows-install.md`、`install-summarize.md`、`first-run-wizard.md`、`about-this-tutorial.md`
2. 界面与工程结构：`interface-introduce.md`、`project-composition-introduce.md`、`settings-introduce-1.md` ~ `settings-introduce-4.md`、`settings-recommend-introduce.md`
3. Maven：`maven-project-introduce.md`、`maven-java-web-project-introduce.md`、`maven-skill-introduce.md`
4. 效率：`keymap-win-mac.md`、`keymap-introduce.md`、`hotkey-alt-enter-introduce.md`、`live-templates-introduce.md`、`postfix-completion-introduce.md`、`file-templates-introduce.md`、`refactor-introduce.md`
5. 调试/运行：`debug-introduce.md`、`remote-debugging.md`、`make-introduce.md`、`vm-settings.md`
6. 插件与进阶：`plugins-settings.md`、`plugins-develop.md`、`database-introduce.md`、`vcs-introduce.md`、`IntelliJ-IDEA-cache.md`、`theme-settings.md`、`jrebel-setup.md`
7. 总目录：`README.md`、`TOC.md`、`SUMMARY.md`

> 该教程最后更新于 2025 年，IDEA 新版本 UI 文案/位置可能略有变化，但核心概念、快捷键与配置路径基本稳定；差异以 JetBrains 官方文档与你本机版本为准。

---

## 2. 必备 / 推荐插件（`Ctrl+Alt+S` → Plugins → Marketplace）

| 插件 | 用途 | 必要性 |
|---|---|---|
| **Alibaba Java Coding Guidelines** | 阿里 P3C 规约实时扫描（Block/Critical/Major），对应本地 `p3c/idea-plugin` | 强烈推荐 |
| **CheckStyle-IDEA** | 加载 Checkstyle 规则实时检查，可直接用 Spring 的 `checkstyle.xml` | 推荐 |
| **SonarLint** | 代码异味、Bug、安全漏洞实时检测，可连 SonarQube/SonarCloud | 推荐 |
| **Maven Helper** | 依赖树可视化、冲突排除、快速运行 Maven Goal | 强烈推荐 |
| **Lombok** | 较新 IDEA 已内置；确认已启用并开启注解处理 | 必备（用 Lombok 时） |
| **MyBatisX**（或 Free MyBatis Tool） | Mapper 接口与 XML 跳转、代码生成（MyBatis 技术栈） | 按需 |
| **PMDPlugin / SpotBugs** | 额外静态缺陷检查（CI 通常也会跑） | 可选 |
| **.ignore** | `.gitignore` 高亮与生成 | 可选 |
| **Rainbow Brackets / Key Promoter X** | 括号配色 / 快捷键提示学习 | 可选 |
| **JetBrains AI Assistant + Junie** | JetBrains 官方 AI 助手与自主 Agent（见第 5 节） | 按需 |
| **GitHub Copilot** | 行内补全与对话（IDEA 版） | 按需 |

> 内网/离线环境：在可联网机器从 JetBrains Marketplace 下载插件 zip，再用 Plugins → ⚙ → `Install Plugin from Disk...` 安装；注意插件与 IDEA 版本（build 号）兼容。

---

## 3. 必做配置（Windows 键位，设置入口 `Ctrl+Alt+S`）

### 3.1 JDK 21 与 Maven

1. `Ctrl+Alt+Shift+S` 打开 Project Structure：
   - **SDKs** 添加 JDK 21 安装目录；**Project** 的 SDK 选 21、Language level 选 `21`。
   - Modules 各模块 Language level 一般选 “Use Project default”。
2. `Ctrl+Alt+S` → Build, Execution, Deployment → Build Tools → **Maven**：
   - Maven home path：可用 Bundled（或指定与团队一致的 Maven 3.9+）；
   - User settings file：勾选 Override 指向 `C:\Users\<你>\.m2\settings.xml`（内含 Nexus 镜像、server 凭据）；
   - Local repository 确认是预期的本地仓库目录；
   - **Maven → Runner**：JRE 选 21，VM Options 可设 `-Dfile.encoding=UTF-8 -Xmx1024m`；
   - **Maven → Importing（或 Build Tools 相关页）**：Importer JDK 选 21。
3. 根 POM 统一 `maven.compiler.release=21`（或 `java.version=21`），避免 IDE 与命令行版本不一致。

### 3.2 编码 UTF-8

Editor → File Encodings：Global Encoding、Project Encoding、Default encoding for properties files 均设 `UTF-8`，勾选 **Transparent native-to-ascii conversion**（properties 中文）。

### 3.3 代码风格（导入 Spring/Google/阿里之一，团队统一）

1. `Ctrl+Alt+S` → Editor → Code Style → **Java**。
2. 点齿轮 ⚙ → **Import Scheme** → **IntelliJ IDEA code style XML**，选择：
   `../01-通用规范/Spring与框架实践/spring-cloud-build/spring-cloud-build-tools/src/main/resources/intellij/Intellij_Spring_Boot_Java_Conventions.xml`
   （该方案内置 import 分组：`java` → `javax/jakarta` → 第三方 → `org.springframework` → 本项目，静态导入置后；并把通配符 import 阈值设为 99，即基本不用 `import xxx.*`。）
3. 也可改用 **google-java-format 插件**（市场安装后在 Code Style 启用，格式由插件统一，团队零争论），或参考 `styleguide/javaguide.md` 手工调整。
4. 确认：Tabs and Indents 用 4 空格、缩进/续行符合团队约定；Hard wrap at 建议 120。
5. 导入方案可在 Scheme 下拉 **Copy to Project**，把代码风格存到项目 `.idea/codeStyles/` 并提交，团队共享（注意 `.idea` 中只提交 `codeStyles`、`inspectionProfiles` 等共享部分，个人 `workspace.xml` 不提交）。

### 3.4 保存动作（避免整文件格式化污染 diff）

Tools → **Actions on Save**：

- 勾选 **Reformat code**，范围选 **Changed lines**（只格式化改动行）；
- 勾选 **Optimize imports**；
- 谨慎勾选 Rearrange code（可能产生大范围重排），团队一致后再开。

### 3.5 注解处理（Lombok / MapStruct 必开）

Build, Execution, Deployment → Compiler → **Annotation Processors** → 勾选 **Enable annotation processing**（选 Obtain processors from project classpath）。否则 Lombok 生成的 getter/setter、MapStruct 实现类会报红。

### 3.6 编译与运行

- Compiler → Java Compiler：Project bytecode version 设 21；确认各模块 Target bytecode 一致。
- 用 Spring Boot DevTools 时可在 Advanced Settings 允许 `Build project automatically`；调试时可用 HotSwap 替换方法体。
- 运行/调试配置：右上角 Run/Debug Configurations 新建 **Spring Boot** 或 **Application**，选主类与模块 classpath、Active profiles（如 `local`）、VM 参数；远程调试新建 **Remote JVM Debug**（默认 5005，与 VS Code 的 attach 一致）。

### 3.7 性能与缓存

- 编辑 `idea64.exe.vmoptions`（Help → Edit Custom VM Options），按物理内存调整 `-Xms/-Xmx`（例如 16G 内存可 `-Xmx2048m`~`4096m`，不要盲目给过大），参考教程 `vm-settings.md`。
- 频繁索引/报红异常：File → **Invalidate Caches...** → Invalidate and Restart（教程 `IntelliJ-IDEA-cache.md`）。
- 把 `target/`、`build/`、`node_modules/` 等标记为 Excluded（Maven 项目通常自动排除），降低索引负担。

---

## 4. Windows 常用快捷键（Keymap 选 Windows，以本机 Keymap 为准）

| 功能 | 快捷键 |
|---|---|
| 设置 / 项目结构 | `Ctrl+Alt+S` / `Ctrl+Alt+Shift+S` |
| 全局搜索（双击）/ 查找文件 / 最近文件 | `Double Shift` / `Ctrl+Shift+N` / `Ctrl+E` |
| 全局文本查找 / 替换 | `Ctrl+Shift+F` / `Ctrl+Shift+R` |
| 快速修复 / 意图操作（最重要） | `Alt+Enter` |
| 格式化 / 优化导入 | `Ctrl+Alt+L` / `Ctrl+Alt+O` |
| 运行 / 调试当前上下文 | `Ctrl+Shift+F10`；`Shift+F10` 运行、`Shift+F9` 调试 |
| 调试：步过 / 步入 / 强制步入 / 跳出 / 恢复 | `F8` / `F7` / `Alt+Shift+F7` / `Shift+F8` / `F9` |
| 切换断点 / 查看断点 | `Ctrl+F8` / `Ctrl+Shift+F8` |
| 计算表达式（调试中）/ 监视 | `Alt+F8` / 调试器 Watches |
| 跳转声明 / 实现 / 父类 / 类型声明 | `Ctrl+B` 或 `Ctrl+点击` / `Ctrl+Alt+B` / `Ctrl+U` / `Ctrl+Shift+B` |
| 查找用法 / 方法调用层次 | `Alt+F7` / `Ctrl+Alt+H` |
| 当前文件结构 / 类结构 | `Ctrl+F12` / `Ctrl+H` |
| 生成代码（getter/setter/构造/测试等） | `Alt+Insert` |
| 包裹 try-catch / 循环等 | `Ctrl+Alt+T` |
| 提取方法 / 变量 / 参数 / 字段 | `Ctrl+Alt+M` / `Ctrl+Alt+V` / `Ctrl+Alt+P` / `Ctrl+Alt+F` |
| 重命名 / 改签名 / 内联 | `Shift+F6` / `Ctrl+F6` / `Ctrl+Alt+N` |
| 扩展/收缩选择 | `Ctrl+W` / `Ctrl+Shift+W` |
| 最近编辑位置 / 后退前进 | `Ctrl+Shift+Backspace`；`Ctrl+Alt+←/→` |
| 内置终端 | `Alt+F12` |
| 提交 / 更新项目（VCS） | `Ctrl+K` / `Ctrl+T` |

---

## 5. IDEA 里的 AI 协作与 AGENTS.md（2026-12 核实，易变以官方为准）

### 5.1 JetBrains Junie（自主 Agent）

- **Guidelines 查找顺序**：① Settings → Tools → Junie → Project Settings 中自定义的 Guidelines 路径；② 项目根 `.junie/AGENTS.md`（推荐标准位置）；③ 项目根 `AGENTS.md`（`.junie` 缺失时回退）。旧版 `.junie/guidelines.md` 与 `.junie/guidelines/` 已弃用但仍可能被兼容读取。
- 可在 Junie 面板让它 **Generate project-specific guidelines** 生成初稿，再人工校对；用 `.aiignore` 禁止它访问敏感目录/文件。
- 支持 MCP（Settings → Tools → AI Assistant → MCP 配置后，在 Agents 设置里允许传递给 Junie）。

### 5.2 JetBrains AI Assistant

- 项目规则（Project Rules）在 Settings → Tools → AI Assistant 相关页面管理，规则触发类型：
  - **始终**：每次对话自动应用；
  - **手动**：用 `@rule:` / `#rule:` 显式调用或添加附件；
  - **按模型决策**：模型判断相关时应用（需写清适用条件）；
  - **按文件模式**：引用文件匹配 glob（如 `**/*Controller.java`）时应用；
  - **关闭**：停用。
- Agent 指令可存于 `AGENTS.md`（Claude Agent 用 `CLAUDE.md`），便于 Git 版本化与团队复用；AI Assistant 还提供 Skills、MCP、子代理等能力。

### 5.3 IDEA 内的第三方 Agent

- **GitHub Copilot（JetBrains 插件）**：最稳的项目指令入口是 `.github/copilot-instructions.md`（JetBrains 版对根 `AGENTS.md` 的识别以 JetBrains/Copilot 官方兼容表为准）。该文件可用 `../30-模板与落地/sync-ai-rules.ps1` 从根 `AGENTS.md` 自动生成。
- **Claude Agent**：默认读 `CLAUDE.md`；在 `CLAUDE.md` 中写一行 `@AGENTS.md` 即可复用单一事实源（不要只写“参见 AGENTS.md”，import 才会真正加载）。
- **opencode**：最稳妥是在 IDEA 内置终端（`Alt+F12`）运行 `opencode`，它与终端使用同一份根 `AGENTS.md`、`opencode.jsonc` 和 `.opencode/` 配置；适合跨模块多步任务，IDE 内 Junie/Copilot 适合即时补全与重构。

> 完整的“一套规则三工具共用”目录形态、软链/硬链接与同步脚本，见 `../30-模板与落地/三工具共享AGENTS.md方案.md`。

---

## 6. 推荐工作流（IDEA + AI + 质量卡口）

1. 打开项目后先等 Maven 导入与索引完成，确认 Project SDK=21、注解处理已开、代码风格 Scheme 已导入。
2. 根目录放好 `AGENTS.md`（模板在 `../30-模板与落地/`），运行同步脚本生成 `.junie/AGENTS.md`、`.github/copilot-instructions.md`。
3. 日常编码：IDEA 内用 `Alt+Enter`、重构快捷键、Live/Postfix Templates 保证手感；P3C + CheckStyle + SonarLint 实时提示。
4. 局部生成/解释/测试用 Junie 或 Copilot；跨模块改造、跑 Maven 验证、Git 提交信息用内置终端的 opencode（plan → 小步 → 测试 → review → `/commit`）。
5. 提交前：`Ctrl+Alt+L`（仅变更行）+ `Ctrl+Alt+O`，跑受影响模块测试与 `mvn verify`，确认 P3C/Checkstyle 无新增阻断项。
6. 代码评审：可用 `../30-模板与落地/opencode/opencode.jsonc` 中的只读 `java-reviewer` 子代理思路，或让 Junie/AI Assistant 按 `awesome-copilot/instructions/code-review-generic.instructions.md` 审查。

---

## 7. 常见问题

| 现象 | 处理 |
|---|---|
| Lombok / MapStruct 报红、找不到生成方法 | 开启 Annotation Processing；确认依赖与 IDEA 插件；`Build → Rebuild Project`；必要时 Invalidate Caches |
| Maven 依赖飘红 / 冲突 | Maven Helper 分析依赖树与冲突；核对 `settings.xml` 的 Nexus 镜像与凭据；`mvn -U clean install` 强制更新快照 |
| 命令行能编译、IDEA 报错（或反之） | 统一 Project/Maven Runner/Importer 的 JDK 为 21；统一 `maven.compiler.release`；重新 Reload All Maven Projects |
| 代码风格与同事不一致 / diff 巨大 | 导入同一 XML 或统一 google-java-format/Spotless；Actions on Save 只格式化变更行；共享 `.idea/codeStyles` |
| IDEA 卡顿、索引慢 | 排除 `target/build`；合理调整 `vmoptions` 堆；升级 IDEA；Invalidate Caches；关闭不用的插件 |
| 控制台/文件中文乱码 | File Encodings 全 UTF-8；Maven Runner VM 加 `-Dfile.encoding=UTF-8`；必要时在 `vmoptions` 加 `-Dfile.encoding=UTF-8` |
| Junie/Copilot 没读到项目规则 | 按第 5 节确认文件位置与设置；Junie 检查 Guidelines 路径与 `.junie/AGENTS.md`；Copilot 用 `.github/copilot-instructions.md`；改完新开会话 |
| 插件装不上 / 不兼容 | 确认 IDEA 版本与插件 build 兼容；离线用 Install Plugin from Disk；公司网络配置代理 |

---

## 8. 官方文档

- IntelliJ IDEA 代码风格 Scheme：<https://www.jetbrains.com/help/idea/configuring-code-style.html>
- JetBrains AI Assistant 支持的 Agent 与指令文件：<https://www.jetbrains.com/help/ai-assistant/agents.html>
- Junie Guidelines（AGENTS.md 查找顺序）：<https://www.jetbrains.com/help/junie/customize-guidelines.html>
- JetBrains AI Assistant 项目规则：<https://www.jetbrains.com.cn/help/ai-assistant/configure-project-rules.html>
- 下一步：`../02-opencode/README.md`、`../03-VSCode/README.md`、`../30-模板与落地/三工具共享AGENTS.md方案.md`。
