# acme-spring-boot-starter-parent

> Spring Boot 官方《Creating Your Own Auto-configuration / Starter》中 **acme 示例的可运行落地项目**：一个严格按官方「二分 Starter」规范搭建、可直接 `mvn test` / `mvn install` 的最小骨架，用来与真实工程 `cb-common` 逐文件对照学习。
>
> 配套解读文档：[Spring-Boot-Starter官方指引解读与cb-common落地对照.md](../../../01-文档/02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md)（见其 **§3 官方规范最小 Starter 骨架**，本项目即该章代码的落盘实现）。
> 上级资料索引：[../README-资料说明.md](../README-资料说明.md)。

- 坐标：`com.example:acme-spring-boot-starter-parent:1.0.0-SNAPSHOT`
- 基线：Spring Boot **4.1.3** / Spring Framework 7 / JDK **21** / Maven 3.9+
- 最近一次实测：2026-12-19，`mvn clean install` 全绿，自动配置模块 **5 个切片测试通过**，三个制品装入本地仓库。

---

## 1. 为什么是两个模块（官方二分法）

官方明确建议把「自动配置代码」和「Starter 聚合描述」分开：

| 模块 | artifactId | 打包 | 职责 | 是否有 Java 代码 |
|---|---|---|---|---|
| 自动配置模块 | `acme-spring-boot` | jar | `@AutoConfiguration`、`@ConfigurationProperties`、被集成能力、imports 登记、元数据处理器、切片测试 | 有 |
| Starter 模块 | `acme-spring-boot-starter` | jar（**空 jar**） | 只聚合依赖：核心 `spring-boot-starter` + `acme-spring-boot`，供业务方一键引入 | **无**（`No sources to compile`） |

> 命名遵循官方约定：自动配置模块用「库名 + `-spring-boot`」，Starter 模块用「库名 + `-spring-boot-starter`」。第三方项目不要使用 `spring-boot-starter-xxx` 这种 `spring-boot` 开头的保留命名。

### 1.1 模块与依赖关系

```mermaid
flowchart LR
    APP["业务应用（使用方）"] --> S["acme-spring-boot-starter<br/>空聚合 jar，无代码"]
    S --> CORE["spring-boot-starter<br/>官方核心 starter（强制）"]
    S --> AUTO["acme-spring-boot<br/>自动配置模块"]
    AUTO --> AC["AcmeAutoConfiguration"]
    AUTO --> PR["AcmeProperties"]
    AUTO --> SV["AcmeService（被集成能力）"]
    AC -. "条件装配 @Conditional" .-> SV
```

### 1.2 启动时的自动装配判定流程

```mermaid
flowchart TD
    A["应用启动"] --> B["读取 META-INF/spring/*.AutoConfiguration.imports"]
    B --> C{"acme.enabled ？<br/>缺省视为 true"}
    C -- "false" --> X["整个自动配置不生效"]
    C -- "true / 未配置" --> D{"classpath 是否存在 AcmeService"}
    D -- "否（FilteredClassLoader 模拟缺类）" --> Y["跳过嵌套配置，不抛 NoClassDefFoundError"]
    D -- "是" --> E{"容器中是否已有 AcmeService Bean"}
    E -- "是（用户自定义）" --> F["@ConditionalOnMissingBean 回退，使用用户 Bean"]
    E -- "否" --> G["注册默认 AcmeService"]
    G --> H["把 acme.* 宽松绑定到 AcmeProperties"]
```

---

## 2. 目录结构

```text
acme-spring-boot-starter-parent/
├── pom.xml                              # 父 POM：继承 spring-boot-starter-parent，聚合 2 模块，统一内部版本
├── README.md                            # 本文件
├── .gitignore
├── acme-spring-boot/                    # ① 自动配置模块
│   ├── pom.xml                          #   autoconfigure + 两个 optional 处理器 + test；compiler 注解处理器路径
│   └── src/
│       ├── main/java/com/acme/
│       │   ├── autoconfigure/
│       │   │   ├── AcmeAutoConfiguration.java   # @AutoConfiguration + 总开关 + 嵌套 @ConditionalOnClass
│       │   │   └── AcmeProperties.java          # @ConfigurationProperties("acme")，字段 Javadoc 生成元数据
│       │   └── service/
│       │       └── AcmeService.java             # 模拟被集成的第三方能力
│       ├── main/resources/META-INF/spring/
│       │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports  # 唯一注册入口（一行全限定名）
│       └── test/java/com/acme/autoconfigure/
│           └── AcmeAutoConfigurationTests.java  # ApplicationContextRunner 5 个切片用例
└── acme-spring-boot-starter/            # ② 空聚合 Starter 模块（无 src）
    └── pom.xml                          #   仅依赖 spring-boot-starter + acme-spring-boot
```

---

## 3. 构建、测试、安装

需要 JDK 21 与 Maven 3.9+（本机已验证环境：Corretto 21.0.12 + Maven 3.9.8）。

```powershell
# 在本目录（acme-spring-boot-starter-parent）下执行
mvn clean test        # 编译 + 跑 acme-spring-boot 的 5 个切片测试；starter 模块为空 jar
mvn clean install     # 三制品装入本地 ~/.m2 仓库，供业务工程引用
```

若本机 `mvn` 未加入 PATH，可使用完整路径（并可复用 cb-common 的阿里云镜像 settings）：

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"
& $mvn -s $settings clean install
```

### 3.1 实测结果（2026-12-19）

- Reactor：`parent SUCCESS` → `acme-spring-boot SUCCESS` → `acme-spring-boot-starter SUCCESS`，**BUILD SUCCESS**。
- 测试：`AcmeAutoConfigurationTests` **Tests run: 5, Failures: 0, Errors: 0**。
- 本地仓库：`~/.m2/repository/com/example/acme-spring-boot{,-starter,-starter-parent}/1.0.0-SNAPSHOT/` 下均有 jar/pom。
- `acme-spring-boot-starter-*.jar` 解包后**只有** `META-INF/MANIFEST.MF` 与 `META-INF/maven/.../pom.xml|pom.properties`，没有任何 `.class`，印证官方 “starter is really an empty jar”。
- `acme-spring-boot-*.jar` 内含：
  - `com/acme/autoconfigure/AcmeAutoConfiguration*.class`、`AcmeProperties.class`、`com/acme/service/AcmeService.class`；
  - `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`；
  - `META-INF/spring-configuration-metadata.json`（配置元数据）；
  - `META-INF/spring-autoconfigure-metadata.properties`（条件预过滤元数据）。

### 3.2 生成的配置元数据（IDE 补全依据）

`target/classes/META-INF/spring-configuration-metadata.json` 由 `spring-boot-configuration-processor` 自动生成：

```json
{
  "groups": [{ "name": "acme", "type": "com.acme.autoconfigure.AcmeProperties" }],
  "properties": [
    {
      "name": "acme.check-location",
      "type": "java.lang.Boolean",
      "description": "Whether to check the location of acme resources.",
      "defaultValue": true
    },
    {
      "name": "acme.login-timeout",
      "type": "java.time.Duration",
      "description": "Timeout for establishing a connection to the acme server.",
      "defaultValue": "3s"
    }
  ]
}
```

---

## 4. 切片测试覆盖了什么

测试不启动完整 Web 容器，只用 `ApplicationContextRunner` 精确控制自动配置与 classpath，速度快且隔离性好（官方推荐方式）。

| # | 用例 | 验证的官方机制 |
|---|---|---|
| 1 | `defaultServiceIsAutoConfigured` | 默认条件满足时注册唯一 `AcmeService` Bean |
| 2 | `serviceBacksOffWhenUserDefinesOwnBean` | `@ConditionalOnMissingBean`：用户自定义 Bean 优先，自动配置回退 |
| 3 | `propertyCanBeBound` | `acme.login-timeout=5s` 宽松绑定到 `Duration` 并传导给 Service |
| 4 | `backsOffWhenDisabled` | `acme.enabled=false` 总开关让整个自动配置不生效 |
| 5 | `serviceIsIgnoredIfLibraryIsNotPresent` | `FilteredClassLoader` 模拟缺类，`@ConditionalOnClass` 嵌套配置安全跳过 |

---

## 5. 业务项目如何引用

先 `mvn clean install` 到本地仓库（或 `mvn deploy` 到 Nexus），然后在业务工程 `pom.xml` 引入**聚合 starter**（不要直接引自动配置模块）：

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>acme-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

`application.yml` 可选配置（不配则使用默认值）：

```yaml
acme:
  enabled: true              # 总开关，缺省 true
  check-location: true       # 默认 true
  login-timeout: 5s          # Duration，支持 5s / 5000ms / 1m
```

业务方覆盖默认 Bean（自动配置会自动回退）：

```java
@Configuration
public class MyAcmeConfig {
    @Bean
    public AcmeService acmeService(AcmeProperties props) {
        return new AcmeService(props); // 换成业务定制实现
    }
}
```

---

## 6. 与真实工程 cb-common 的文件级映射

acme 是「最小教学标本」，`cb-common` 是同一套规范的工程化落地（多模块、AOP/WebSocket/链路追踪、BOM、Nexus 发布）。对应关系详见解读文档 **§3.10**，简表：

| 官方 / acme 骨架 | cb-common 对应物 |
|---|---|
| `acme-spring-boot-starter-parent`（父 POM） | `cb-common-starter-parent`（聚合 `cb-common-dependencies` / `cb-common-core` / `cb-common-starter`） |
| `acme-spring-boot`（自动配置模块） | `cb-common-starter`（`com.cb.common.log.autoconfigure.CbCommonLogAutoConfiguration`） |
| `AcmeProperties`（前缀 `acme`） | `CbCommonLogProperties`（前缀 `cb.common.log`，20 个配置键，含 `controller` 等嵌套组） |
| `AcmeService`（被集成能力） | `cb-common-core` 中的 TraceContextManager / 脱敏 / 格式化等核心类 |
| `AutoConfiguration.imports` | `cb-common-starter/src/main/resources/META-INF/spring/...AutoConfiguration.imports` |
| `AcmeAutoConfigurationTests`（5 用例） | `CbCommonLogAutoConfigurationTests`（7 用例，含 Web/Servlet/WebSocket 缺类回退） |
| 空聚合 `acme-spring-boot-starter` | `cb-common-starter` 同时承担聚合 + 自动配置（cb-common 为减少模块数做的合并取舍，见文档 §2/§4） |

> 说明：cb-common 当前把「自动配置」与「starter 聚合」合并在同一个 `cb-common-starter` 模块中（官方也允许单模块 starter）；acme 则严格演示官方推荐的**双模块**形态，便于看清两者边界。

---

## 7. 从这个最小骨架继续演进

1. **接入真实第三方库**：把 `AcmeService` 替换为外部坐标（如 `org.example:acme-library`），在 `acme-spring-boot/pom.xml` 中以 `optional=true` 引入，并在嵌套配置上用 `@ConditionalOnClass` 保护。
2. **使用 Lombok**：在 `acme-spring-boot` 增加 `lombok`（`optional`），并在 `annotationProcessorPaths` 中把 **lombok 路径放在两个 spring-boot 处理器之前**（顺序错误会导致元数据缺字段，见官方元数据规范与 cb-common 的 POM）。
3. **发布 Nexus**：在父 POM 增加 `distributionManagement`（snapshot/release 仓库地址）与 `~/.m2/settings.xml` 的 server 凭据，执行 `mvn clean deploy`；与 cb-common 共用同一套 Nexus 仓库与凭据即可。
4. **配置键元数据补充**：对跨模块类型、废弃键，新增 `additional-spring-configuration-metadata.json` 手工补充。
5. **生产级能力**：参考 cb-common 增加 BOM（`cb-common-dependencies`）统一版本、`@ConditionalOnWebApplication` 区分 Servlet/Reactive、AOP 切面与 WebSocket 拦截器、traceId 链路等。

---

## 8. 参考出处

- 官方主指引（4.1）：<https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>
  - Starter 命名 / 配置键 / autoconfigure 模块 / starter 模块 / 测试（`ApplicationContextRunner`、`FilteredClassLoader`）等锚点见解读文档 **§3.0 出处索引表**。
- 配置元数据处理器规范：<https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html>
- 上级目录归档：[../README-资料说明.md](../README-资料说明.md)
