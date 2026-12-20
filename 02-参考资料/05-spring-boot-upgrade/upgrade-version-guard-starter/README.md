# upgrade-version-guard-starter（Spring Boot 版本升级守卫 starter）

> 专门面向「Spring Boot 版本升级」的运行时兜底 starter：应用启动时读取**实际运行**的 Spring Boot 版本，低于兼容矩阵最低基线就 fail-fast（由 FailureAnalyzer 输出中文指引），未验证版本只告警。
>
> 它本身**不升级、不修改** Spring Boot 版本（做不到，见 [方案对比文档](../../../01-文档/01-cb-common项目方案/cb-common-SpringBoot升级专用Starter方案对比.md) §1）；真正的版本基线由父 POM [upgrade-spring-boot-parent](../upgrade-spring-boot-parent/README.md) 在构建期锁定。配套方案：[版本基座实施方案](../../../01-文档/01-cb-common项目方案/cb-common-SpringBoot版本基座实施方案.md) §4。上级资料索引：[../README-资料说明.md](../README-资料说明.md)。

- 坐标：`com.example.upgrade:upgrade-version-guard-starter:1.0.0-SNAPSHOT`
- 父 POM：`com.example.upgrade:upgrade-spring-boot-parent:4.1.3`（SB BOM 基线 / 插件 / Enforcer 均由基座提供）
- 基线：Spring Boot **4.1.3** / Spring Framework 7.0.11 / JDK **21** / Maven 3.9+
- 最近一次实测：2026-12-19，`mvn clean install` 全绿，**7 个单元测试通过**，jar 装入本地仓库。

---

## 1. 守卫在启动时做了什么

```mermaid
flowchart TD
    A["应用启动：UpgradeSpringBootVersionGuard.initialize<br/>（ApplicationContextInitializer SPI）"] --> B{"upgrade.guard.enabled<br/>缺省 true？"}
    B -->|"false"| Z["跳过守卫（应急开关）"]
    B -->|"true"| C["读取运行时版本 SpringBootVersion.getVersion()"]
    C --> D{"版本可解析？"}
    D -->|"null / 空白"| W1["log.warn 无法识别版本，放行"]
    D -->|"是"| E{"actual 不低于 min-spring-boot（4.1.0）？"}
    E -->|"否（低于基线）"| X["抛 UpgradeSpringBootVersionIncompatibleException<br/>FailureAnalyzer 输出中文描述 + 行动建议"]
    E -->|"是"| F{"actual 的主.次版本在 tested-spring-boot 列表内？"}
    F -->|"否"| W2["log.warn 未在已验证矩阵内，继续启动"]
    F -->|"是"| OK["正常放行"]
```

### 1.1 与 acme starter 的关键区别

| 对比项 | acme-spring-boot（自动配置模块） | 本守卫 starter |
|---|---|---|
| 装配机制 | `@AutoConfiguration` + `AutoConfiguration.imports` | **没有自动配置类**；靠 `spring.factories` 登记 `ApplicationContextInitializer` 与 `FailureAnalyzer` |
| 职责 | 装配业务能力 Bean（AcmeService） | 只在上下文初始化阶段做版本判定，不注册业务 Bean |
| 配置绑定 | `@ConfigurationProperties("acme")` | 手工读取 `META-INF/upgrade/compatibility.properties` 兼容矩阵 |
| 失败表现 | 条件不满足则回退 | 低于基线直接抛异常，阻断启动 |

> 依据：Spring Boot 4.1 已不再用 `spring.factories` 注册自动配置；但 initializer / listener / failure analyzer 等 SPI 仍保留在 `spring.factories`（见资料说明 §4）。

---

## 2. 文件清单

| 文件 | 作用 |
|---|---|
| `com/example/upgrade/guard/UpgradeSpringBootVersionGuard.java` | `ApplicationContextInitializer`：读取版本 → 判定 → 抛异常或告警；包可见构造器注入版本供应函数 |
| `com/example/upgrade/guard/UpgradeSpringBootVersionIncompatibleException.java` | 专用异常，携带实际版本、最低版本 |
| `com/example/upgrade/guard/UpgradeSpringBootVersionFailureAnalyzer.java` | `AbstractFailureAnalyzer`：把异常翻译为可读的中文 `FailureAnalysis` |
| `com/example/upgrade/guard/SemVer.java` | 轻量版本比较：数字段比较、忽略后缀、`sameMinor` 同版本线判定 |
| `resources/META-INF/upgrade/compatibility.properties` | 兼容矩阵数据（守卫随包读取） |
| `resources/META-INF/spring.factories` | SPI 登记 Guard 与 FailureAnalyzer（⚠️ 只放这两类 key，不放 `EnableAutoConfiguration`） |
| `src/test/java/.../UpgradeSpringBootVersionGuardTests.java` | 7 个单测（见 §4） |

### 2.1 兼容矩阵 `compatibility.properties`

```properties
upgrade.compatibility.min-spring-boot=4.1.0
upgrade.compatibility.tested-spring-boot=4.1.3,4.2.0
```

> 矩阵与方案文档 §1.3 手工保持同步；读取失败只告警并回退内置默认值，守卫自身不成为新的故障点。

### 2.2 SPI 登记 `spring.factories`

```properties
org.springframework.context.ApplicationContextInitializer=\
com.example.upgrade.guard.UpgradeSpringBootVersionGuard

org.springframework.boot.diagnostics.FailureAnalyzer=\
com.example.upgrade.guard.UpgradeSpringBootVersionFailureAnalyzer
```

---

## 3. 配置项

| 配置键 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| `upgrade.guard.enabled` | boolean | `true` | 守卫总开关；应急设为 `false` 关闭（不推荐长期使用） |

---

## 4. 单元测试覆盖

测试不依赖真实 jar manifest 版本：通过包可见构造器注入版本供应函数，用 `MockEnvironment` 模拟配置项。

| # | 输入 | 期望 |
|---|---|---|
| 1 | 版本 `4.1.3`（tested） | 不抛异常，正常通过 |
| 2 | 版本 `4.2.0`（tested） | 不抛异常，正常通过 |
| 3 | 版本 `4.3.0`（≥ 4.1.0，未验证） | 不抛异常（仅 WARN 日志） |
| 4 | 版本 `3.5.16`（低于 4.1.0） | 抛专用异常，含 actual=3.5.16 / minimum=4.1.0 |
| 5 | 版本 `3.5.16` + `upgrade.guard.enabled=false` | 不抛异常（开关生效） |
| 6 | 版本供应返回 `null` / 空白 | 不抛异常（仅 WARN） |
| 7 | 直接调用 FailureAnalyzer | `description` 含实际/最低版本，`action` 含升级路径与应急关闭建议 |

---

## 5. 业务项目如何引用

先在基座父 POM 工程 `mvn clean install`，再在本 starter 工程 `mvn clean install`（或 `mvn deploy` 到 Nexus），然后业务工程依赖：

```xml
<parent>
    <groupId>com.example.upgrade</groupId>
    <artifactId>upgrade-spring-boot-parent</artifactId>
    <version>4.1.3</version>
    <relativePath/>
</parent>

<dependencies>
    <dependency>
        <groupId>com.example.upgrade</groupId>
        <artifactId>upgrade-version-guard-starter</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </dependency>
</dependencies>
```

独立消费工程的完整可运行示例见 [upgrade-version-guard-demo](../upgrade-version-guard-demo/README.md)。

---

## 6. 参考出处

- Spring Boot 4.1 Reference — Developing Auto-configuration（SPI / 自动配置注册边界）：<https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>
- 本仓库：[cb-common-SpringBoot版本基座实施方案.md](../../../01-文档/01-cb-common项目方案/cb-common-SpringBoot版本基座实施方案.md) §4
