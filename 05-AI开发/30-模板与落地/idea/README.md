# IDEA 代码风格（Formatter）导入说明

本目录放 **IntelliJ IDEA 专用**的代码风格文件，与 `../vscode/` 下的 Eclipse XML **不通用**，请勿混导。

## 一、文件清单与来源

| 文件 | 来源 | Scheme / Profile 名称 | 用途 |
| --- | --- | --- | --- |
| `Intellij_Spring_Boot_Java_Conventions.xml` | `spring-cloud/spring-cloud-build` 官方仓库 `spring-cloud-build-tools/src/main/resources/intellij/` | `Spring Boot Java Conventions` | Spring 官方 Java/IDEA 代码风格（推荐团队统一） |
| `IntelliJ_Project_Defaults.xml` | 同上目录 | `Project Defaults` | 该仓库附带的 IDEA 工程默认项（辅助，可选导入） |

> 阿里 P3C 没有独立的 IDEA formatter XML，它在 IDEA 里以 **Alibaba Java Coding Guidelines（p3c-idea）插件**形式做实时扫描；格式化仍建议用上面的 Spring/Google/Eclipse 风格。P3C 规则与插件源码在参考库 `01-通用规范/Java编码规范/p3c/`。

## 二、在 IDEA 2025.2（本机 Community）中导入

1. `File → Settings...`（快捷键 `Ctrl+Alt+S`）→ `Editor → Code Style`。
2. 点 Scheme 右侧的齿轮 `⚙` → `Import Scheme` → **`IntelliJ IDEA code style XML`**。
3. 选择本目录的 `Intellij_Spring_Boot_Java_Conventions.xml`，确认导入；可将 Scheme 重命名为 `Spring Boot Java Conventions`。
4. 在 `Code Style` 页面的 Scheme 下拉中选中它，`Apply / OK`。
5. （可选）再用同样方式导入 `IntelliJ_Project_Defaults.xml`。
6. 建议开启：`Settings → Editor → General → Auto Import` 中勾选优化导入相关项；`Code Style → Java → Imports` 里把 `Class count to use import with '*'` 调大（如 99），避免 `import xxx.*`。

也可以直接把 XML 复制到 IDEA 配置目录的 `codestyles/` 下后重启：

```powershell
# 本机 Community 2025.2 配置根（%APPDATA%\JetBrains\IdeaIC2025.2）
$dst = "$env:APPDATA\JetBrains\IdeaIC2025.2\codestyles"
New-Item -ItemType Directory -Force $dst | Out-Null
Copy-Item ".\Intellij_Spring_Boot_Java_Conventions.xml" $dst -Force
```

## 三、安装阿里 P3C 实时检查插件

- `File → Settings → Plugins → Marketplace` 搜索 **Alibaba Java Coding Guidelines**（插件 ID `com.alibaba.p3c.smartfox`）安装后重启。
- 或使用参考库内源码/离线包：`01-通用规范/Java编码规范/p3c/idea-plugin/`（自行构建后 `Install Plugin from Disk...`）。
- 扫描入口：右键项目/模块 → `P3C`（或工具栏按钮），结果按 Blocker/Critical/Major 分级。

## 四、本机 IDE 现状（2026-12-25 探测，供对照）

| IDE | 版本 / 路径 | 版本性质 | 已装相关插件 |
| --- | --- | --- | --- |
| IntelliJ IDEA Community | `D:\Program Files\JetBrains\ideaIC-2025.2.6.3.win`（配置 `%APPDATA%\JetBrains\IdeaIC2025.2`） | **Community 2025.2.6.3（当前主力）** | GitHub Copilot、OpenCode_UI、Lombok、Mermaid |
| IntelliJ IDEA Ultimate | `D:\Program Files\JetBrains\IntelliJ IDEA 2023.3.6` | Ultimate 2023.3.6（未见其 Roaming 配置目录，可能未完成首启） | — |
| 残留配置 | `%APPDATA%\JetBrains\IntelliJIdea2025.1`（插件目录为空，对应程序已不在） | 可在确认无用后自行清理，本参考库不会替你删除 | — |

### Community 版的注意点

- Community **不含 Ultimate 的 Spring 专属支持**（Spring Run Configuration、application.yml 自动提示、Spring 工具窗口、Bean 导航等）。替代方案：
  - 运行用普通 **Application** 运行配置，主类选 `@SpringBootApplication` 启动类；
  - 构建/测试交给 Maven 工具窗口或 `.\mvnw.cmd spring-boot:run`；
  - `application*.yml` 补全可用 VS Code + Spring Boot 扩展包，或在 IDEA 里装第三方 Spring 辅助插件（能力弱于 Ultimate）。
- Lombok 插件已装；确认 `Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing` 已勾选。

### Junie（JetBrains AI 编码 Agent）

- Junie 插件 ID `org.jetbrains.junie`，**IntelliJ IDEA Community 要求 2025.1+**；本机 Community 2025.2.6.3 满足安装条件，但**当前尚未安装**（插件目录只有 Copilot / OpenCode_UI / Lombok / Mermaid）。
- 安装：`Settings → Plugins → Marketplace` 搜 **Junie**；或从 JetBrains Marketplace 页面安装到本机 IDE。
- 规则文件演进：旧版读 `.junie/guidelines.md`；新版转向 `.junie/AGENTS.md` 与根 `AGENTS.md`。本库 `sync-ai-rules.ps1` 默认生成 `.junie/AGENTS.md`；若你安装的 Junie 版本只识别旧位置，加 `-JunieLegacy` 重跑脚本即可额外生成 `.junie/guidelines.md`。
- 趋势提示：JetBrains 正把 Junie 能力并入新的 Agent 工具窗口 **Air**，旧 Junie 插件在更新的 IDE 上有明确的停用时间表；是否现在投入使用请结合自身 IDE 升级计划决定（详见上级目录《本机环境体检与优化记录.md》的引用链接）。

## 五、与 AI 规则的关系

代码风格 XML 管“格式化长什么样”；AI 规则（根 `AGENTS.md` 及 `.junie/AGENTS.md`、`.github/copilot-instructions.md`）管“AI 按什么规范写代码”。两者互补：

- 格式化：IDEA Code Style Scheme（本目录）+ P3C 插件检查；
- AI 规则：由 `../sync-ai-rules.ps1` 从唯一事实源 `../AGENTS-java-springboot-template.md` 同步到各工具入口。
