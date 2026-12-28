# 03 · Visual Studio Code + Java 独立规范

> VS Code 本身只是编辑器，Java 能力来自 **Extension Pack for Java**（Red Hat 语言服务器 + 微软调试/测试/Maven 等扩展），AI 能力来自 GitHub Copilot 等扩展；而 **opencode 是独立的终端/桌面 Agent**（见 [`../02-opencode`](../02-opencode/README.md)），两者可同时使用、共享同一份 `AGENTS.md`。

---

## 0. 本机现状（2026-12-25 实测，配置已据此预填）

| 项 | 实测值 / 结论 |
|---|---|
| VS Code | `C:\Users\Administrator\AppData\Local\Programs\Microsoft VS Code\Code.exe`，`code` 命令行可用 |
| 已装扩展 | **仅** `davidanson.vscode-markdownlint`、`tomoki1207.pdf`；**Java / Spring / Copilot 扩展均尚未安装**（用第 3.1 节一键安装） |
| JDK | `JAVA_HOME` 与 PATH 均指向 **Amazon Corretto 21.0.12**：`C:\Program Files\Amazon Corretto\jdk21.0.12_9`；另有 `C:\Program Files\Java\jre1.8.0_251`（是 **JRE 不是 JDK**，无 `javac`，不能用于编译/语言服务器） |
| Maven | **PATH 中没有 `mvn`**（未发现独立 Maven）；`C:\Users\Administrator\.m2\` 下只有 `repository\` 与 `wrapper\`，**没有 `settings.xml`** |
| 因此 | ① `settings.json` 已把 JDK 路径预填为 Corretto 真实路径；② Maven 可执行路径与 `userSettings` 先注释，**推荐项目自带 `mvnw.cmd`**；③ 需要发 Nexus / 国内加速时，用 [`../30-模板与落地/maven-settings-template.xml`](../30-模板与落地/maven-settings-template.xml) 生成 `~/.m2/settings.xml` |

> 说明：当前自动化助手的命令会话可能注入了内置 PowerShell 7 与额外 PATH，但你从开始菜单/资源管理器日常打开的是**系统自带 Windows PowerShell 5.1**（`C:\WINDOWS\System32\WindowsPowerShell\v1.0\powershell.exe`），且系统未独立安装 PowerShell 7（`C:\Program Files\PowerShell\7\pwsh.exe` 不存在）。本库脚本与命令均按“系统自带 PowerShell 5.1 可直接运行”编写。

---

## 1. 本目录参考仓库（均为浅克隆，可离线查文档/源码）

| 本地目录 | 来源 | 作用 | 优先阅读的本地入口 |
|---|---|---|---|
| `vscode-java-pack` | microsoft/vscode-java-pack | **Java 扩展包清单与入门 walkthrough**，`package.json` 的 `extensionPack` 是权威扩展 ID 列表 | `package.json`（`extensionPack` 段）、`walkthrough/`、`docs/`、`README.md` |
| `vscode-java` | redhat-developer/vscode-java | **核心语言支持**（补全、重构、诊断、Maven/Gradle 导入、格式化、内置 Lombok 支持），含简体中文语言包 | `README.md`、`package.nls.zh-cn.json`、`document/`、`snippets/`、`CONTRIBUTING.md` |
| `vscode-java-debug` | microsoft/vscode-java-debug | Java 调试器（断点、条件断点、热替换、launch.json） | **`Configuration.md`（全部 launch/attach 参数，含 `${file}` 等变量）**、`Troubleshooting.md`、`Troubleshooting_encoding.md` |
| `vscode-maven` | microsoft/vscode-maven | Maven 支持（生命周期、多模块、原型、依赖管理） | `README.md`、`Troubleshooting.md`、`javaConfig.json` |
| `vscode-spring-boot-dashboard` | microsoft/vscode-spring-boot-dashboard | Spring Boot 应用面板（启动/停止/调试、Bean 与端点映射） | `README.md`、`package.nls.zh-cn.json` |

> Spring Boot Tools / Initializr 等扩展未单独克隆，可在扩展市场按第 3 节 ID 安装；需要源码时再到 GitHub 拉取。

---

## 2. 一次性环境准备（Windows）

1. **JDK 21 本机已就绪（Corretto 21.0.12）**，可跳过安装；若维护旧项目，再装 JDK 8/17 并在 `java.configuration.runtimes` 登记（注意现有 `jre1.8.0_251` 是 JRE，不能作为编译 JDK）。
2. VS Code 已安装；可选装简体中文语言包 `MS-CEINTL.vscode-language-pack-zh-hans`。
3. 安装 **Extension Pack for Java**（ID：`vscjava.vscode-java-pack`），它会自动装好下列核心扩展（也可直接用第 3.1 节一键命令）：

   | 扩展 ID | 名称 | 作用 |
   |---|---|---|
   | `redhat.java` | Language Support for Java by Red Hat | 语言服务器、补全、重构、诊断、格式化 |
   | `vscjava.vscode-java-debug` | Debugger for Java | 调试与 `launch.json` |
   | `vscjava.vscode-java-test` | Test Runner for Java | JUnit 4/5、TestNG 运行与调试 |
   | `vscjava.vscode-maven` | Maven for Java | Maven 项目与目标执行 |
   | `vscjava.vscode-gradle` | Gradle for Java | Gradle 导入与任务（用 Maven 可忽略） |
   | `vscjava.vscode-java-dependency` | Project Manager for Java | Java 项目/依赖/包视图 |

4. 用 VS Code **直接打开包含根 `pom.xml` 的目录**（多模块项目打开聚合父工程根目录），等待右下角 “Importing Maven projects” 完成；首次会下载依赖与索引，速度取决于 Maven 镜像/`settings.xml`（本机暂无，可先用模板里的阿里云镜像）。
5. `Ctrl+Shift+P` → `Java: Configure Java Runtime`，确认 Corretto 21 被识别为默认；工作区设置已在第 4 节预填。

---

## 3. 推荐扩展清单（团队可直接用 `../30-模板与落地/vscode/extensions.json`）

- **Java 全家桶**：`vscjava.vscode-java-pack`（见上表）。
- **Spring Boot**：`vmware.vscode-boot-dev-pack`（含 `vmware.vscode-spring-boot` 语言支持、`vscjava.vscode-spring-boot-dashboard`、`vscjava.vscode-spring-initializr`）。
- **质量卡口**：`shengchen.vscode-checkstyle`（Checkstyle）、`SonarSource.sonarlint-vscode`（SonarLint）、`EditorConfig.EditorConfig`、`redhat.vscode-xml`。
- **AI 协作**：`GitHub.copilot` + `GitHub.copilot-chat`（行内补全/对话/Agent）；跨文件自主执行的终端 Agent 用 opencode（见 [`../02-opencode/README.md`](../02-opencode/README.md)）。官方 opencode VS Code 扩展为 **`sst-dev.opencode`**（**可选**，不包含在第 3.1 节 Java 一键脚本内，需要时单独装）：

  ```powershell
  code --install-extension sst-dev.opencode   # 依赖本机 opencode CLI 与 VS Code ^1.94.0
  # Windows 快捷键：Ctrl+Esc 聚焦/打开 opencode 终端；Ctrl+Shift+Esc 新建会话；
  # Alt+Ctrl+K 把当前文件与选中行以 @相对路径#起-止（V2 语法，无 #L 前缀）插入终端
  ```

  扩展排障三前提：活动终端必须是扩展创建的 `opencode` 终端、文件在已打开 Workspace 内、快捷键无冲突。详见 [opencode 教程导读 §4.3](../02-opencode/learnopencode教程导读与版本适配.md) 与本地教程 [`08a-ide-vscode.md`](../02-opencode/learn-opencode/docs/5-advanced/08a-ide-vscode.md)。
- **不需要单独装 Lombok 扩展**：`redhat.java` 已内置 Lombok 注解处理（旧 `vscjava.vscode-lombok` 已不推荐）。
- 扩展 ID 以 `vscode-java-pack/package.json` 的 `extensionPack` 与 Marketplace 页面为准；团队统一时把 `extensions.json` 提交到 `.vscode/`。

### 3.1 一键安装（本机当前只有 2 个无关扩展，可直接跑）

下面命令从本库 `extensions.json` 的 `recommendations` 读取 ID 并逐个安装，**始终与文件清单保持一致**（在系统 PowerShell 5.1 或 VS Code 终端均可）：

```powershell
$ai  = "C:\Users\Administrator\Desktop\项目基础包建设\AI开发"
$ext = Get-Content "$ai\30-模板与落地\vscode\extensions.json" -Raw -Encoding UTF8 | ConvertFrom-Json
$ext.recommendations | ForEach-Object {
    Write-Host "==> 安装 $_" -ForegroundColor Cyan
    code --install-extension $_ --force
}
# 安装完用下面命令核对（应能看到 java-pack、copilot 等）：
code --list-extensions
```

> 这一步会联网下载并修改你的 VS Code 扩展，**是否执行由你决定**；也可以只在 VS Code 扩展面板搜索 `@recommended` 手动安装。助手不会未经确认代装。

---

## 4. 工作区配置落地（复制即用）

把 [`../30-模板与落地/vscode/`](../30-模板与落地/vscode/) 下的文件复制到**目标项目**的 `.vscode/` 目录（现已包含两个 formatter XML，共 5 个文件）：

```powershell
$src = "C:\Users\Administrator\Desktop\项目基础包建设\AI开发\30-模板与落地\vscode"
$dst = "<你的项目根>\.vscode"          # ← 改成真实项目根
New-Item -ItemType Directory -Force -Path $dst | Out-Null

# 首次初始化：显式列出 5 个文件。若目标 .vscode 已有同名 settings.json，请勿直接覆盖，先手动合并！
Copy-Item "$src\extensions.json",
          "$src\launch.json",
          "$src\settings.json",
          "$src\eclipse-java-formatter.xml",
          "$src\eclipse-java-formatter-spring.xml" $dst -Force
```

- `settings.json`（已按本机实测重写）：
  - **JDK**：`java.jdt.ls.java.home` 与 `java.configuration.runtimes` 已预填 `C:/Program Files/Amazon Corretto/jdk21.0.12_9`；换机或团队共享时，建议把机器相关绝对路径放到“用户设置”（`Ctrl+Shift+P` → `Preferences: Open User Settings (JSON)`），工作区文件只留可提交的通用项。
  - **Maven**：因本机无全局 `mvn`，`maven.executable.path` 与 `java.configuration.maven.userSettings` 暂为注释；优先用项目 `mvnw.cmd`（扩展会自动识别 wrapper）。装好独立 Maven 或创建 `~/.m2/settings.xml` 后再取消注释。
  - **编码/换行**：`files.encoding=utf8`、`files.eol=auto`（跟随 `.gitattributes`/现有文件，避免在 Windows 强制 CRLF 造成整文件换行 diff）。
  - **保存动作**：`[java]` 内统一 `editor.formatOnSave` + `source.organizeImports: explicit`，去除了旧的重复键 `java.saveActions.organizeImports`。
  - **格式化**：默认指向随目录复制的 `.vscode/eclipse-java-formatter.xml`（阿里 P3C，profile `P3C-CodeStyle`），见 4.1。
  - **测试/构建/排除**：JUnit5 测试 VM 参数与 `SPRING_PROFILES_ACTIVE=local`、自动构建、空分析、`target/build` 搜索与监听排除。
  - **终端**：不再覆盖 `terminal.integrated.profiles.windows`（VS Code 在 Windows 会自动选用系统 PowerShell 5.1；若日后安装 PowerShell 7 会自动优先），也不依赖 PowerShell 扩展。
  - 已移除/不写随版本变化的不确定键（如未安装扩展对应的 `spring-boot.ls.*`、`boot-java.validation.*`、`github.copilot.chat.localeOverride`），避免“未知配置设置”告警。
- `launch.json`：包含 Spring Boot 启动、运行当前文件主类（`"mainClass": "${file}"`，vscode-java-debug 官方支持，F5 可运行当前打开的含 `main` 的文件）、远程 Attach 5005 三个模板；把 `projectName`（启动模块 artifactId）等改成真实值。
- `extensions.json`：打开项目时推荐安装的扩展。

### 4.1 代码格式化（VS Code 只认 Eclipse 格式 XML；文件已自包含）

`java.format.settings.url` 只接受 **Eclipse 代码格式化 XML**（**不识别 IDEA 的 IntelliJ XML**，IDEA 风格文件在 [`../30-模板与落地/idea/`](../30-模板与落地/idea/README.md)）。本库已把两个 XML 复制到 `30-模板与落地/vscode/`，随第 4 节命令一起进入项目 `.vscode/`，**离线可用、无需再引用参考库深层路径**：

| 项目内文件 | 来源（参考库原件，供更新核对） | `<profile name>` |
|---|---|---|
| `.vscode/eclipse-java-formatter.xml` | `../01-通用规范/Java编码规范/p3c/p3c-formatter/eclipse-codestyle.xml` | **`P3C-CodeStyle`**（默认） |
| `.vscode/eclipse-java-formatter-spring.xml` | `../01-通用规范/Spring与框架实践/spring-cloud-build/spring-cloud-dependencies-parent/eclipse-code-formatter.xml` | **`Spring Boot Java Conventions`** |

切换到 Spring 风格：把 `settings.json` 中

```jsonc
"java.format.settings.url": ".vscode/eclipse-java-formatter-spring.xml",
"java.format.settings.profile": "Spring Boot Java Conventions",
```

改掉即可（`profile` 必须与 XML 内 `<profile name="...">` **完全一致**，否则不生效；不确定时可临时删掉 `profile` 行）。更彻底的团队方案是在 Maven 用 **Spotless** 绑定同一套格式，让 CI 与 IDE 一致。

### 4.2 Maven 与 `settings.xml`（本机当前缺失）

- 推荐每个 Java 项目自带 **Maven Wrapper**：在有 Maven 的机器执行 `mvn wrapper:wrapper -Dmaven=3.9.9` 生成 `mvnw` / `mvnw.cmd` 并提交，之后统一用 `.\mvnw.cmd clean verify`，不依赖每个人的全局 `mvn`。
- 需要国内镜像或发布 cb-common 到 Nexus 时：复制 [`../30-模板与落地/maven-settings-template.xml`](../30-模板与落地/maven-settings-template.xml) 为 `C:\Users\Administrator\.m2\settings.xml`。模板默认启用阿里云代理 central（开箱即用），Nexus 仓库与 server 凭据为占位，**填好真实地址后再激活 `nexus` profile**；密码建议用 `mvn --encrypt-password` 加密。该文件含凭据，切勿提交 Git。

### 4.3 调试与测试

- 调试：行号左侧设断点，`F5` 或在 `main` 方法上方点 `Debug`；支持条件断点、日志断点、表达式求值、热替换（Hot Code Replace）。完整参数（`vmArgs`、`env`、`sourcePaths`、`modulePaths` 等）见 `vscode-java-debug/Configuration.md`。
- 测试：打开测试类，用 `@Test` 旁的 `Run | Debug` CodeLens，或左侧“测试”面板批量运行；失败可直接跳转断言。
- Spring Boot：用左侧 **Spring Boot Dashboard** 一键启动/调试，查看 Bean、请求映射与依赖；也可用 `launch.json` 主类方式。
- 远程调试：远端应用加 `-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005`，本地用 `Java: 远程 Attach 5005`。

---

## 5. AI 协作：VS Code 里的规则从哪来

- **GitHub Copilot（新版）** 会识别仓库根 `AGENTS.md`；最稳妥的兼容做法是同时提供 `.github/copilot-instructions.md`（可用 [`../30-模板与落地/sync-ai-rules.ps1`](../30-模板与落地/sync-ai-rules.ps1) 从 `AGENTS.md` 自动生成）。
- 按文件类型细分的规则放 `.github/instructions/*.instructions.md`（带 `applyTo` frontmatter），现成范例见 [`../01-通用规范/AI协作规范/awesome-copilot/instructions/`](../01-通用规范/AI协作规范/awesome-copilot/)，例如 `springboot.instructions.md`、`java-junit5-assertions.instructions.md`。
- Copilot 擅长**行内补全、单测生成、解释选中代码、小范围修改**；跨多文件、需要自主跑命令/测试/迭代的任务，交给终端里的 **opencode**（同一套 AGENTS.md，见 [`../02-opencode/README.md`](../02-opencode/README.md)）。
- 其他 AI 扩展（Cline/Roo/Continue/通义灵码等）各自有规则文件，可用同步脚本派生，或在其设置中把 `AGENTS.md` 加为上下文。

---

## 6. 常见问题（先查本地排障文档）

| 现象 | 处理方向 / 本地文档 |
|---|---|
| `mvn` 不是内部或外部命令（本机现状） | 优先用项目 `.\mvnw.cmd`；或安装独立 Maven 并把 `bin` 加入 PATH，再取消 `maven.executable.path` 注释；VS Code Maven 扩展也可使用其 bundled/指定 Maven |
| 一直 “Importing Maven projects”、依赖飘红 | 先用模板配置阿里云镜像 `~/.m2/settings.xml`；`Ctrl+Shift+P` → `Java: Clean Java Language Server Workspace` 后重启；查 `vscode-maven/Troubleshooting.md` |
| JDK 版本不对 / 编译级别错误 | 核对 `java.jdt.ls.java.home` 与 `java.configuration.runtimes`（本机应为 Corretto `jdk21.0.12_9`，不要指向 JRE 8）、项目 `pom.xml` 的 `maven.compiler.release=21` |
| 中文乱码、控制台编码 | 设 `files.encoding=utf8`、`-Dfile.encoding=UTF-8`；查 `vscode-java-debug/Troubleshooting_encoding.md` |
| 格式化不生效 / 与团队不一致 | 确认用的是随附 Eclipse XML 且 `profile` 名完全匹配（`P3C-CodeStyle` / `Spring Boot Java Conventions`）；保存动作与 `[java] editor.formatOnSave` 已开；推荐 Spotless 统一 |
| 调试找不到主类或 classpath 错误 | `launch.json` 的 `projectName` 用启动模块 artifactId；先成功 `mvn compile`（或 `.\mvnw.cmd compile`）；查 `vscode-java-debug/Troubleshooting.md` |
| Lombok 注解不生效 | 确认 `redhat.java` 为较新版本（内置 Lombok），并执行 `Java: Clean Java Language Server Workspace`；不要重复装旧 Lombok 扩展 |
| Spring Boot Dashboard 看不到应用 | 确认项目是 Spring Boot 且已被识别；安装 `vscjava.vscode-spring-boot-dashboard` 与 Spring Boot Tools（`vmware.vscode-boot-dev-pack`） |

---

## 7. 官方与本地文档入口

- 官方 Java 文档：<https://code.visualstudio.com/docs/languages/java>
- 官方调试文档：<https://code.visualstudio.com/docs/java/java-debugging>
- 扩展包市场页：<https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack>
- 本地：`vscode-java-debug/Configuration.md`（调试参数大全）、`vscode-java-pack/walkthrough/`（官方新手引导）、各仓库 `README.md` 与 `CHANGELOG.md`。
- 下一步阅读：[`../02-opencode/README.md`](../02-opencode/README.md)（终端 AI Agent）、[`../04-IDEA/README.md`](../04-IDEA/README.md)（IDEA 规范）、[`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md)、[`../30-模板与落地/本机环境体检与优化记录.md`](../30-模板与落地/本机环境体检与优化记录.md)。
