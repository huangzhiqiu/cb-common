# cb-common-parent-projects（parent 方式 common 包 · 版本基座）

> 目标：用一个**父 POM 形态的 common 包**（`cb-common-starter`）统一管住 Spring Boot 版本与常用 common 包版本，
> 业务工程只需要 `<parent>` 继承它，依赖一律不写版本号；升级 Spring Boot 或某个 common 包时**只改一处属性**。
>
> 本目录是独立支线，与 [`../cb-common-two-projects/`](../cb-common-two-projects/)（多模块 jar starter + BOM + core）并行存在，互不依赖。

## 1. 两个工程

| 工程 | 坐标 | 打包 | 角色 |
|---|---|---|---|
| [`cb-common-starter/`](cb-common-starter/) | `com.cb.parent:cb-common-starter:1.0.0-SNAPSHOT` | `pom` | **parent 版本基座**：只做版本管理（Spring Boot BOM + common 包版本 + 插件管理 + Enforcer 守门），不含任何 Java 代码 |
| [`cb-common-demo/`](cb-common-demo/) | `com.cb.parent:cb-common-demo:1.0.0-SNAPSHOT` | `jar` | **引用方 Demo**：`<parent>` 指向 `cb-common-starter`，所有依赖不写版本；提供 `/api/version` 接口与 4 个自动化测试验证版本对齐 |

```mermaid
flowchart TB
    subgraph DIR["cb-common-parent-projects（本目录）"]
        P["cb-common-starter 1.0.0-SNAPSHOT<br/>packaging=pom · 版本基座<br/>properties + dependencyManagement + pluginManagement + Enforcer"]
        D["cb-common-demo 1.0.0-SNAPSHOT<br/>packaging=jar · 引用方 Demo<br/>/api/version + 4 个测试"]
    end
    SB["spring-boot-dependencies:${spring-boot.version}<br/>（Spring Boot 官方 BOM，import）"]
    LIB["7 个常用 common 包<br/>guava / commons-lang3 / hutool-all / fastjson2<br/>commons-collections4 / commons-io / jsoup"]
    D -->|"&lt;parent&gt; 继承<br/>relativePath=../cb-common-starter/pom.xml"| P
    P -->|"import"| SB
    P -->|"直接声明（优先于 import）"| LIB
```

## 2. 目录结构

```text
cb-common-parent-projects/
├── README.md                          # 本文件（总览）
├── .gitignore
├── cb-common-starter/                 # 工程 ①：parent 版本基座
│   ├── pom.xml                        # 唯一配置文件（只有版本与构建管理）
│   ├── README.md
│   └── .gitignore
└── cb-common-demo/                    # 工程 ②：引用 parent 的 Demo
    ├── pom.xml                        # parent=cb-common-starter，依赖全部不写版本
    ├── README.md
    ├── .gitignore
    └── src/
        ├── main/
        │   ├── java/com/cb/parent/demo/
        │   │   ├── CbCommonDemoApplication.java
        │   │   └── version/
        │   │       ├── ArtifactVersionResolver.java   # 从锚点类所在 jar 解析真实版本
        │   │       ├── VersionReport.java             # 版本对照报告（record）
        │   │       ├── VersionReportService.java      # 声明版本 vs 解析版本
        │   │       └── VersionController.java         # GET /api/version
        │   └── resources/
        │       ├── application.yml
        │       └── version.properties                 # 构建期 @...@ 资源过滤，值来自父 POM
        └── test/
            └── java/com/cb/parent/demo/
                ├── CbCommonDemoApplicationTests.java  # 上下文启动
                └── version/
                    ├── VersionAlignmentTest.java      # 声明版本 == 运行时版本
                    ├── VersionEndpointTest.java       # 真实 HTTP 调用 /api/version
                    └── CommonLibrariesSmokeTest.java  # 7 个 common 包冒烟
```

## 3. 版本清单（唯一事实来源：`cb-common-starter/pom.xml` 的 `<properties>`）

| 类别 | 依赖 | 属性 | 版本 | 说明 |
|---|---|---|---|---|
| Spring Boot | `spring-boot-dependencies`（BOM import） | `spring-boot.version` | **4.1.4** | 4.1 线最新补丁；4.2 线最新为 4.2.1（可覆盖，见 §5） |
| common 包 | `org.apache.commons:commons-lang3` | `commons-lang3.version` | **3.22.0** | Spring Boot 4.1.4 BOM 托管 3.20.0，本基座显式覆盖 |
| common 包 | `com.google.guava:guava` | `guava.version` | 33.8.0-jre | Spring Boot BOM 未托管 |
| common 包 | `cn.hutool:hutool-all` | `hutool.version` | 5.8.48 | Spring Boot BOM 未托管 |
| common 包 | `com.alibaba.fastjson2:fastjson2` | `fastjson2.version` | 2.0.66 | Spring Boot BOM 未托管 |
| common 包 | `org.apache.commons:commons-collections4` | `commons-collections4.version` | 4.6.0 | Spring Boot BOM 未托管 |
| common 包 | `commons-io:commons-io` | `commons-io.version` | 2.22.0 | Spring Boot BOM 未托管 |
| common 包 | `org.jsoup:jsoup` | `jsoup.version` | 1.24.1 | Spring Boot BOM 未托管 |
| 基线 | JDK / 编码 | `java.version` | 21 / UTF-8 | Enforcer 要求 JDK ≥ 21、Maven ≥ 3.9 |
| 插件 | compiler / resources / surefire / enforcer | — | 3.15.0 / 3.3.1 / 3.5.6 / 3.5.0 | 另含 `spring-boot-maven-plugin:${spring-boot.version}`（带 `repackage` execution） |

> Spring Boot BOM 已托管的 Jackson、JUnit、Lombok、Caffeine、Commons Codec 等依赖不在本基座重复声明，跟随 `spring-boot.version` 一起升级。

## 4. 快速开始

环境：JDK 21（已验证 Amazon Corretto 21.0.12）、Maven 3.9.8；`settings.xml` 指向阿里云公共镜像。

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"
$dir = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-parent-projects"

# 1) 安装 parent 版本基座（发布到本地仓库；Demo 通过 relativePath 也可直接构建，但 install 后其他工程才能按坐标继承）
& $mvn -s $settings -f "$dir\cb-common-starter\pom.xml" clean install

# 2) 构建并测试 Demo（4 个测试：上下文 / 版本对齐 / HTTP 接口 / common 包冒烟）
& $mvn -s $settings -f "$dir\cb-common-demo\pom.xml" clean test

# 3) 打出可执行 jar 并运行，浏览器访问 http://localhost:8080/api/version
& $mvn -s $settings -f "$dir\cb-common-demo\pom.xml" clean package
java -jar "$dir\cb-common-demo\target\cb-common-demo-1.0.0-SNAPSHOT.jar"
```

## 5. 升级操作手册（本目录的核心用途）

### 5.1 升级 Spring Boot（主线）

只改 `cb-common-starter/pom.xml` 一行：

```xml
<spring-boot.version>4.1.4</spring-boot.version>  <!-- 例如改为 4.2.1 -->
```

重新 `mvn install` 发布基座新版本，业务工程把 `<parent><version>` 指向新基座版本即可整体升级。
所有跟随 BOM 的依赖与 `spring-boot-maven-plugin` 一并升级；7 个显式声明的 common 包版本保持不变。

### 5.2 升级某个 common 包

只改对应的属性，例如 `<hutool.version>5.8.48</hutool.version>` → 新版本，然后重新 `mvn install`。
无需触碰 `dependencyManagement` 条目，也无需发 Demo 或业务工程。

### 5.3 子工程 / CI 临时覆盖（不改文件）

```powershell
# 覆盖 Spring Boot 小版本（Enforcer 白名单允许 4.1.x / 4.2.x）
& $mvn -s $settings -f "$dir\cb-common-demo\pom.xml" clean test "-Dspring-boot.version=4.2.1"

# 覆盖任意 common 包版本
& $mvn -s $settings -f "$dir\cb-common-demo\pom.xml" dependency:tree "-Dincludes=org.apache.commons:commons-lang3" "-Dcommons-lang3.version=3.20.0"
```

### 5.4 升级后的守门

- **构建期**：Enforcer 校验 JDK ≥ 21、Maven ≥ 3.9、`spring-boot.version` 必须匹配 `^4\.(1|2)\.\d+...$`；不在白名单直接 `BUILD FAILURE` 并输出中文提示。应急跳过：`-Denforcer.skip=true`（不推荐）。
- **验证期**：`VersionAlignmentTest` 与 `VersionEndpointTest` 会把父 POM 声明的每个版本与运行时实际解析到的版本逐一比对，不一致即失败。

## 6. 实测记录（2026-12-20，本机 Corretto 21.0.12.1 + Maven 3.9.8）

| 验证项 | 命令 | 结果 |
|---|---|---|
| 基座安装 | `mvn -f cb-common-starter/pom.xml clean install` | ✅ BUILD SUCCESS；3 条 Enforcer 规则全部 passed |
| Demo 测试（默认 4.1.4） | `mvn -f cb-common-demo/pom.xml clean test` | ✅ Tests run: 4, Failures: 0, Errors: 0 |
| Demo 打包并运行 | `mvn clean package` + `java -jar ... --server.port=18080` | ✅ `HTTP 200`，`/api/version` 中 `declared` 与 `resolved` 完全一致（见下） |
| Spring Boot 覆盖升级 | `mvn -f cb-common-demo/pom.xml clean test -Dspring-boot.version=4.2.1` | ✅ Tests run: 4, Failures: 0（4.2.1 的依赖全部重新解析成功） |
| Enforcer 白名单放行 | `mvn validate -Dspring-boot.version=4.2.0` | ✅ BUILD SUCCESS，Rule 0/1/2 passed |
| Enforcer 白名单拦截 | `mvn validate -Dspring-boot.version=3.5.16` | ✅ BUILD FAILURE：`Rule 2 RequireProperty failed ... 仅允许 Spring Boot 4.1.x / 4.2.x，当前 spring-boot.version=3.5.16` |
| common 包属性覆盖 | `mvn dependency:tree -Dcommons-lang3.version=3.20.0` | ✅ 解析为 `commons-lang3:jar:3.20.0`（默认 3.22.0） |

`/api/version` 实测响应（默认基线）：

```json
{
  "springBoot": "4.1.4",
  "javaVersion": "21.0.12.1",
  "declared": {
    "spring-boot": "4.1.4",
    "guava": "33.8.0-jre",
    "commons-lang3": "3.22.0",
    "hutool-all": "5.8.48",
    "fastjson2": "2.0.66",
    "commons-collections4": "4.6.0",
    "commons-io": "2.22.0",
    "jsoup": "1.24.1"
  },
  "resolved": {
    "spring-boot": "4.1.4",
    "guava": "33.8.0-jre",
    "commons-lang3": "3.22.0",
    "hutool-all": "5.8.48",
    "fastjson2": "2.0.66",
    "commons-collections4": "4.6.0",
    "commons-io": "2.22.0",
    "jsoup": "1.24.1"
  }
}
```

## 7. 坐标与依赖边界（必读）

- **为什么 groupId 是 `com.cb.parent` 而不是 `com.cb`**：已有项目占用了 `com.cb:cb-common-starter`（jar）与 `com.cb:cb-common-starter-parent:1.0.0-SNAPSHOT`（多模块父工程）。若新 parent 继续用 `com.cb:cb-common-starter`，安装到本地仓库 / Nexus 时会与已有 jar 制品**同坐标冲突**；因此单独使用 `com.cb.parent` 分组，artifactId 保持 `cb-common-starter`。
- **Demo 如何找到父 POM**：`<relativePath>../cb-common-starter/pom.xml</relativePath>`，fresh clone 后无需先 install 即可构建；当基座发布到仓库后可改为 `<relativePath/>` 纯走仓库坐标。
- **依赖边界**：`cb-common-starter` 没有任何 `<dependencies>`（只做版本管理），不会把任何库强塞给宿主；具体引入哪些依赖由业务工程自己决定，版本由父 POM 兜底。

## 8. 踩坑记录

1. **`dependencyManagement` 覆盖 BOM**：本 POM 直接声明的条目（如 `commons-lang3:3.22.0`）优先于 import 的 `spring-boot-dependencies`（实测即使写在 import 之后也生效）。因此覆盖 Boot 托管版本不需要额外技巧，直接写条目即可。
2. **`getResourceAsStream("META-INF/maven/.../pom.properties")` 会命中 shaded 副本**：Surefire 3.5.6 会把 `surefire-shared-utils` 放到测试 classpath 最前，其内部 shaded 了 commons-lang3 3.20.0 的 `pom.properties`，导致版本读取误判为 3.20.0。`ArtifactVersionResolver` 已改为优先读**锚点类自身 CodeSource 所在 jar** 内的 `pom.properties` / jar 文件名，生产可执行 jar（`jar:nested:`）同样适用。
3. **资源过滤占位符**：本基座不继承 `spring-boot-starter-parent`，需在 `pluginManagement` 显式配置 `maven-resources-plugin` 的 `@...@` 分隔符与 `propertiesEncoding=UTF-8`；Demo 只有在 `<resources><resource><filtering>true</filtering>` 后 `version.properties` 才会被替换。
4. **不继承 `spring-boot-starter-parent` 的取舍**：`spring-boot-starter-parent` 里的插件配置拿不到，需在 `pluginManagement` 补齐 compiler（`-parameters`）、resources、surefire、`spring-boot-maven-plugin`（`repackage` execution）；换来的是 `spring-boot.version` 可被子工程属性或 `-D` 覆盖，CI 多版本矩阵更友好。

## 9. 与仓库内其他目录的关系

| 目录 | 形态 | 与本目录区别 |
|---|---|---|
| `cb-common-two-projects/` | 多模块 jar starter + BOM + core（依赖坐标引入） | 走「jar 依赖 + import BOM」路线；本目录走「`<parent>` 继承 + 只做版本管理」路线 |
| `02-参考资料/05-spring-boot-upgrade/` | 参考资料里的教学示例（`com.example.upgrade:*`） | 本目录是真实落地的 `com.cb.parent:*` 工程，并增加了 common 包版本管理；示例中的 Enforcer 白名单与插件管理思路被沿用 |
| `02-参考资料/06-spring-boot-version-refs/` | 12 个第三方参考仓库 | 仅作对照，不参与构建 |

## 10. 文档索引

- 父 POM 详细说明：[cb-common-starter/README.md](cb-common-starter/README.md)
- Demo 详细说明：[cb-common-demo/README.md](cb-common-demo/README.md)