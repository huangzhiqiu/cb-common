# Spring Boot Starter 官方指引解读与 cb-common 落地对照

> 本文基于 Spring Boot **官方参考文档**（4.1.x，与项目基线 4.1.3 对齐）整理，回答三个问题：
> 1. 官方对「自定义 Starter / 自动配置」到底怎么规定；
> 2. 一个规范的 Starter 骨架长什么样；
> 3. 本项目 `cb-common` 现状与官方规范逐条对照，差距在哪里、建议怎么补。
>
> 原始官方文档归档见：`02-参考资料/02-spring-boot-starter/`（含来源链接、jar 实证、imports 范例）。

## 0. 文档信息

| 项 | 值 |
|---|---|
| 官方主指引 | Creating Your Own Auto-configuration（4.1） |
| 官方 URL | https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html |
| 配置元数据规范 | https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html |
| 项目基线 | Spring Boot 4.1.3 / Spring Framework 7 / JDK 21 / Jakarta EE 11 |
| 本文整理日期 | 2026-12-18 |
| 对照工程 | `cb-common-two-projects/cb-common`（dependencies / core / starter 三模块） |

> 术语约定：**自动配置（Auto-configuration）** 指一段能被 Spring Boot 自动拾取、按条件装配 Bean 的配置代码；**Starter** 指一个依赖聚合 artifact，本身通常是「空 jar」，负责把自动配置模块和典型依赖组合在一起。

---

## 1. 一图读懂：Starter 与自动配置是什么

### 1.1 三个容易混淆的概念

| 概念 | 本质 | 里面装什么 | 典型命名 |
|---|---|---|---|
| 普通 `@Configuration` | 用户项目里的配置类 | 由组件扫描或显式 `@Import` 加载 | 用户自定义 |
| 自动配置类 | 标注 `@AutoConfiguration` 的配置类 | 条件化装配 Bean；必须被 imports 文件登记才能被加载 | `XxxAutoConfiguration` |
| Starter | 依赖聚合 artifact（空 jar） | 自动配置模块 + 典型第三方依赖，方便使用者「一键引入」 | `acme-spring-boot-starter` |

### 1.2 启动期自动配置加载流程

```mermaid
flowchart TD
    A["宿主应用启动<br/>@SpringBootApplication"] --> B["读取所有 jar 的<br/>AutoConfiguration.imports 文件"]
    B --> C["候选自动配置类全限定名列表"]
    C --> D["autoconfigure-metadata.properties<br/>预过滤不匹配项"]
    D --> E["逐个评估 @Conditional 条件"]
    E --> F{"条件是否匹配?"}
    F -- "否" --> G["back off：不装配，静默跳过"]
    F -- "是" --> H["注册配置类 / 装配 @Bean"]
    H --> I{"用户已声明<br/>同类型 Bean?"}
    I -- "是" --> J["@ConditionalOnMissingBean<br/>回退，保留用户 Bean"]
    I -- "否" --> K["使用自动配置提供的默认 Bean"]
```

### 1.3 宿主应用与 Starter 的依赖 / 装配关系

```mermaid
flowchart LR
    subgraph APP["宿主 Spring Boot 应用"]
        U["用户配置<br/>@Bean / application.yml"]
    end
    subgraph ST["你的 Starter 制品"]
        SC["自动配置模块<br/>@AutoConfiguration + 条件"]
        PM["聚合依赖<br/>典型第三方库"]
    end
    U -->|classpath 引入| ST
    SC -->|条件匹配后装配| BEAN["对外提供的 Bean"]
    U -->|可覆盖| BEAN
    PM -->|optional / 传递| LIB["典型依赖"]
```

> 官方要点：自动配置类**只能**通过在 imports 文件中命名的方式被加载；应定义在独立包空间，**绝不能**成为组件扫描目标，自身也不要开启组件扫描，需要引入组件时用显式 `@Import`。

---

## 2. 官方指引核心要点（逐条解读）

### 2.1 自动配置类怎么写

- 标注 `@AutoConfiguration`（它本身被 `@Configuration` 元注解，所以就是标准配置类）。
- 叠加 `@Conditional` 系列注解约束生效时机；最常用 `@ConditionalOnClass`（类存在才生效）与 `@ConditionalOnMissingBean`（用户没自定义才生效）。
- 可选依赖相关的 Bean，拆到嵌套的 `@Configuration(proxyBeanMethods = false)` 能力类中隔离条件，避免类缺失时 JVM 加载方法直接失败。

官方最小骨架（Java）：

```java
@AutoConfiguration
public final class MyAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(SomeService.class)
    static class SomeServiceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        SomeService someService() {
            return new SomeService();
        }
    }
}
```

### 2.2 如何被定位：imports 登记文件（4.x 关键）

Spring Boot 检查发布 jar 内是否存在：

```
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

每行一个配置类全限定名：

```
com.mycorp.libx.autoconfigure.LibXAutoConfiguration
com.mycorp.libx.autoconfigure.LibXWebAutoConfiguration
```

- `#` 开头写注释；嵌套类用 `$` 分隔外部类，如 `com.example.Outer$NestedAutoConfiguration`。
- **版本差异（易踩坑）：**

| 版本 | 自动配置注册位置 | 说明 |
|---|---|---|
| 2.x | `META-INF/spring.factories`，键 `org.springframework.boot.autoconfigure.EnableAutoConfiguration` | 旧机制 |
| 2.7 起 / 3.x / 4.x | `META-INF/spring/...AutoConfiguration.imports`，一行一个类名 | 现行机制 |
| 4.1 实证 | `spring.factories` 仅保留 initializer/listener/filter/failure analyzer 等 SPI，**不再**承载自动配置 | 本地解包 4.1.3 jar 核对 |

> 本项目基线 4.1.3，**只写 imports 文件**，不要再用 `spring.factories` 注册自动配置。

### 2.3 排序与废弃替换

**排序**：在 `@AutoConfiguration` 上用 `before / beforeName / after / afterName`，或用 `@AutoConfigureBefore` / `@AutoConfigureAfter`；彼此无直接认知时用 `@AutoConfigureOrder`。

> 注意：排序只影响 Bean **定义**的注册顺序，不影响 Bean 实际创建顺序（创建顺序由依赖关系与 `@DependsOn` 决定）。

**废弃替换**：变更包名或替换旧类时，新增

```
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.replacements
```

内容为 `旧类名=新类名`，并把 imports 文件改为**只**引用新类：

```
com.mycorp.libx.autoconfigure.LibXAutoConfiguration=com.mycorp.libx.autoconfigure.core.LibXAutoConfiguration
```

### 2.4 六类条件注解

| 类别 | 注解 | 触发条件 | 典型用途 |
|---|---|---|---|
| Class | `@ConditionalOnClass` / `@ConditionalOnMissingClass` | 类存在 / 不存在 | 可选框架依赖（Servlet、AOP、WebSocket） |
| Bean | `@ConditionalOnBean` / `@ConditionalOnMissingBean` | Bean 存在 / 不存在 | 允许用户覆盖默认实现 |
| Property | `@ConditionalOnProperty` / `@ConditionalOnBooleanProperty` | Environment 属性匹配 | 功能开关（`havingValue`、`matchIfMissing`） |
| Resource | `@ConditionalOnResource` | 特定资源存在 | 按文件/类资源决定 |
| Web | `@ConditionalOnWebApplication` / `@ConditionalOnNotWebApplication` / `@ConditionalOnWarDeployment` / `@ConditionalOnNotWarDeployment` | Web 类型 / WAR 部署 | 区分 Servlet、Reactive、传统 WAR |
| SpEL | `@ConditionalOnExpression` | SpEL 表达式结果 | 复杂组合判断（慎用） |

**官方强调的注意事项：**

- Bean 条件基于「目前已处理到的 Bean 定义」求值，顺序敏感；建议在自动配置类上只放 `@ConditionalOnBean` / `@ConditionalOnMissingBean`（自动配置保证在用户 Bean 定义之后加载）。
- `@Bean` 方法返回类型要写具体类而非接口，Bean 条件只能依赖方法签名可见的类型信息。
- `@ConditionalOnExpression` 中引用 Bean 会导致其过早初始化，绕过配置属性绑定等后处理，状态可能不完整。

**条件选用决策流程：**

```mermaid
flowchart TD
    S["要决定某能力是否装配"] --> Q1{"依赖某第三方类/库?"}
    Q1 -- "是" --> C1["@ConditionalOnClass / @ConditionalOnMissingClass"]
    Q1 -- "否" --> Q2{"取决于用户是否自定义了 Bean?"}
    Q2 -- "是" --> C2["@ConditionalOnMissingBean（方法或类级）"]
    Q2 -- "否" --> Q3{"取决于配置开关?"}
    Q3 -- "是" --> C3["@ConditionalOnProperty（+ matchIfMissing）"]
    Q3 -- "否" --> Q4{"是否仅 Web / WAR 环境?"}
    Q4 -- "是" --> C4["@ConditionalOnWebApplication 等"]
    Q4 -- "否" --> Q5{"复杂组合判断?"}
    Q5 -- "是" --> C5["@ConditionalOnExpression（慎用）"]
    Q5 -- "否" --> C0["不加条件，直接装配"]
```

### 2.5 配置键与命名空间

- 用**自己拥有的**独立前缀（如 `acme`）；**不要**占用 `spring`、`server`、`management` 等 Spring Boot 命名空间，避免未来被官方改动破坏。
- 每个属性写字段 Javadoc，供配置元数据生成 description。
- 描述写作规范（官方内部规则）：

| 类型 / 场景 | 规则 |
|---|---|
| 开头 | 不要以 "The" / "A" 开头 |
| 布尔 | 以 "Whether" 或 "Enable" 开头 |
| 集合 | 以 "Comma-separated list" 开头 |
| 时间 | 用 `Duration` 而非 `long`；默认单位非毫秒时需说明 |
| 默认值 | 除非必须运行期确定，否则不要在描述里写默认值 |

- record 类用类级 Javadoc `@param` 描述组件；Javadoc 只写纯文本。

### 2.6 模块拆分模型

官方典型是**二分**：自动配置模块 + 依赖聚合 starter；也允许合并为单模块。

```mermaid
flowchart LR
    subgraph TWO["官方二分模型（推荐：有可选特性 / 多种主张）"]
        A1["acme-spring-boot<br/>自动配置代码 + API"]
        A2["acme-spring-boot-starter<br/>空聚合 jar：引 acme-spring-boot + 典型依赖"]
        A2 --> A1
    end
```

```mermaid
flowchart LR
    subgraph ONE["合并单模块模型（简单、无可选特性）"]
        B1["acme-spring-boot-starter<br/>自动配置 + 依赖聚合，合二为一"]
    end
```

- 有多种风格 / 可选特性：拆开更清晰，别人可只依赖自动配置模块、自行打造不同主张的 starter。
- 自动配置简单、无可选特性：合并成一个 starter 完全可行。
- 测试专用替代实现（如内存版替换外部依赖）可单独做测试作用域 starter。

### 2.7 命名规则

| 模块类型 | 官方命名示例 | 规则 |
|---|---|---|
| 自动配置模块（二分） | `acme-spring-boot` | 不要以 `spring-boot` 开头 |
| Starter 聚合模块 | `acme-spring-boot-starter` | 同上 |
| 合并单模块 | `acme-spring-boot-starter` | 按 starter 命名 |
| 测试作用域 starter | `acme-spring-boot-starter-test` | 后缀 `-starter-test` |

> 即使使用不同的 Maven `groupId`，也不要用 `spring-boot` 开头——避免与未来官方提供的支持冲突。

### 2.8 测试自动配置

官方推荐用 `ApplicationContextRunner` 构造边界清晰的上下文，覆盖「用户配置 / 条件 / 环境属性」的组合。

```mermaid
flowchart TD
    T["ApplicationContextRunner 测试体系"] --> R["ApplicationContextRunner<br/>普通上下文"]
    T --> W["WebApplicationContextRunner<br/>Servlet Web 上下文"]
    T --> RX["ReactiveWebApplicationContextRunner<br/>Reactive 上下文"]
    T --> F["FilteredClassLoader<br/>模拟类缺失 / 类路径覆盖"]
    R --> M1["withConfiguration(AutoConfigurations.of(...))"]
    R --> M2["withUserConfiguration(...) 用户自定义 Bean"]
    R --> M3["withPropertyValues(...) 环境属性"]
    R --> M4["ConditionEvaluationReportLoggingListener<br/>打印条件求值报告"]
```

典型断言：默认装配 / 用户 Bean 覆盖后回退 / 缺类时禁用 / 属性可绑定。

> 限制：`ApplicationContextRunner` 在原生镜像（native image）测试中不工作。

### 2.9 两个注解处理器分工

| 处理器 | 产物 | 作用 |
|---|---|---|
| `spring-boot-configuration-processor` | `META-INF/spring-configuration-metadata.json` | 从 `@ConfigurationProperties` 生成配置键元数据，IDE 补全 / 文档 / 校验 |
| `spring-boot-autoconfigure-processor` | `META-INF/spring-autoconfigure-metadata.properties` | 收集条件，启动期主动过滤不匹配的自动配置，缩短启动时间 |

> 与 Lombok 共用时：需保证 **Lombok 处理器先于** `configuration-processor` 运行（Maven 用 compiler 插件 `annotationProcessors` 排序；Gradle 在 `annotationProcessor` 配置中排序）。处理器支持 Lombok `@Data/@Value/@Getter/@Setter`。

---

## 3. 官方规范的最小 Starter 骨架（可直接套用）

### 3.1 目录结构（二分模型）

```
acme-spring-boot-starter-parent/
├── acme-spring-boot/                      # 自动配置模块
│   ├── src/main/java/com/acme/autoconfigure/
│   │   ├── AcmeAutoConfiguration.java
│   │   ├── AcmeProperties.java
│   │   └── service/AcmeService.java
│   ├── src/main/resources/META-INF/spring/
│   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│   └── pom.xml
└── acme-spring-boot-starter/              # 聚合空 jar
    └── pom.xml
```

### 3.2 自动配置模块 POM 要点

```xml
<dependencies>
    <!-- 配置键元数据处理器，optional 不传递 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-configuration-processor</artifactId>
        <optional>true</optional>
    </dependency>
    <!-- 条件预过滤元数据处理器，optional 不传递 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-autoconfigure-processor</artifactId>
        <optional>true</optional>
    </dependency>

    <!-- 被自动配置的第三方库：标记 optional，缺失时 Spring Boot 回退 -->
    <dependency>
        <groupId>org.example</groupId>
        <artifactId>acme-library</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

### 3.3 配置属性类

```java
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("acme")
public class AcmeProperties {

    /** Whether to check the location of acme resources. */
    private boolean checkLocation = true;

    /** Timeout for establishing a connection to the acme server. */
    private Duration loginTimeout = Duration.ofSeconds(3);

    // getters/setters（或 Lombok @Getter/@Setter）
}
```

### 3.4 自动配置类

```java
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AutoConfiguration
@EnableConfigurationProperties(AcmeProperties.class)
@ConditionalOnProperty(prefix = "acme", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class AcmeAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.example.acme.AcmeService")
    static class AcmeServiceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        AcmeService acmeService(AcmeProperties properties) {
            return new AcmeService(properties);
        }
    }
}
```

### 3.5 imports 登记文件

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`：

```
com.acme.autoconfigure.AcmeAutoConfiguration
```

### 3.6 条件装配测试模板

```java
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class AcmeAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AcmeAutoConfiguration.class));

    @Test
    void defaultServiceIsAutoConfigured() {
        runner.run(context -> assertThat(context).hasSingleBean(AcmeService.class));
    }

    @Test
    void serviceBacksOffWhenUserDefinesOwnBean() {
        runner.withUserConfiguration(UserConfiguration.class).run(context ->
                assertThat(context).getBean("myService").isSameAs(context.getBean(AcmeService.class)));
    }

    @Test
    void propertyCanBeBound() {
        runner.withPropertyValues("acme.login-timeout=5s").run(context ->
                assertThat(context.getBean(AcmeProperties.class).getLoginTimeout().getSeconds()).isEqualTo(5));
    }
}
```

---

## 4. 与本项目 cb-common 现状对照

### 4.1 工程现状概览

```mermaid
flowchart TD
    PARENT["cb-common-starter-parent:1.0.0-SNAPSHOT<br/>继承 spring-boot-starter-parent:4.1.3 / JDK 21"]
    BOM["cb-common-dependencies<br/>独立 BOM：import spring-boot-dependencies，统一第三方版本"]
    CORE["cb-common-core<br/>纯 Java 链路内核：TraceContextManager / TraceConfig / TraceIdGenerator 等，无 Spring 容器依赖"]
    STAR["cb-common-starter<br/>自动装配：日志 / traceId，HTTP / Service / WebSocket 切面"]
    PARENT --> BOM
    PARENT --> CORE
    PARENT --> STAR
    STAR --> CORE
    STAR --> PROC["两个元数据处理器 optional"]
    STAR --> OPT["slf4j / autoconfigure / aspectjweaver / spring-web / servlet-api / websocket / messaging 全部 optional"]
```

| 制品 | 坐标 / 角色 | 关键事实 |
|---|---|---|
| 父工程 | `com.cb:cb-common-starter-parent:1.0.0-SNAPSHOT`（pom） | 继承 SB 4.1.3，统一版本、插件、Nexus 发布 |
| BOM | `cb-common-dependencies` | import SB BOM，锁定第三方版本 |
| 内核 | `cb-common-core` | 纯 Java，无 Spring 依赖，7 个单元测试 |
| 装配 | `com.cb:cb-common-starter` | `@AutoConfiguration` + 条件装配；properties 前缀 `cb.common.log`；imports 已登记 |

### 4.2 逐条符合性对照

| # | 官方规范 | cb-common 现状 | 判定 | 说明 / 建议 |
|---|---|---|---|---|
| 1 | 自动配置类标注 `@AutoConfiguration` | `CbCommonLogAutoConfiguration` 已标注 | ✅ 符合 | — |
| 2 | imports 文件登记自动配置类 | `META-INF/spring/...AutoConfiguration.imports` 已登记 `CbCommonLogAutoConfiguration` | ✅ 符合 | 4.1 机制正确 |
| 3 | 独立包空间、不被组件扫描、不开启扫描 | 位于 `com.cb.common.log.autoconfigure` | ✅ 符合 | 宿主扫描 `com.cb` 时需注意不要扫到自动配置包（建议宿主扫描根不含 `autoconfigure` 子包） |
| 4 | `@ConditionalOnClass` 保护可选依赖 | Servlet / AOP / WebSocket 三个嵌套配置类分别 `@ConditionalOnClass(name=...)` | ✅ 符合 | 用 `name` 字符串规避 optional 类不在编译期 classpath，稳妥 |
| 5 | `@ConditionalOnMissingBean` 允许覆盖 | TraceConfig / TraceContextManager / WS 拦截器均使用 | ✅ 符合 | — |
| 6 | `@ConditionalOnProperty` 开关 | 总开关 + trace/http/controller/service/websocket 分开关，`matchIfMissing=true` | ✅ 符合 | — |
| 7 | 嵌套 `@Configuration(proxyBeanMethods=false)` 隔离能力 | Servlet / AOP / WebSocket 三个静态嵌套类 | ✅ 符合 | 与官方 Class Conditions 隔离示例一致 |
| 8 | 独立配置命名空间，不占用 `spring/server/management` | 前缀 `cb.common.log` | ✅ 符合 | — |
| 9 | 可选框架依赖标记 `optional` | 容器/AOP/WS/servlet 依赖全部 optional | ✅ 符合 | 缺失时回退，不会强制传递版本 |
| 10 | 两个元数据处理器 | configuration-processor + autoconfigure-processor 均已引入 optional | ✅ 符合 | — |
| 11 | 配置属性字段 Javadoc 生成 description | 类/嵌套类有注释；`headerName`/`mdcKey`/`spanIdKey`/`maxLength` 等部分字段缺字段级 Javadoc | ⚠️ 待补 | 补齐后 `spring-configuration-metadata.json` 的 description 才完整，IDE 提示更友好 |
| 12 | Lombok 处理器先于 configuration-processor | 已用 `@Getter/@Setter`；POM 未在 `annotationProcessorPaths` 显式排序 | ⚠️ 需核对 | 建议显式声明处理器顺序，避免不同编译器版本下元数据生成缺失 |
| 13 | 官方推荐 `ApplicationContextRunner` 测试 | 现有为直接单元测试（Filter / Decorator） | ⚠️ 可补 | 建议补：默认装配、用户 Bean 覆盖回退、缺类禁用、属性绑定四类用例 |
| 14 | Starter 直接/间接引用核心 `spring-boot-starter` | 仅 optional 依赖 `spring-boot-autoconfigure`，未引核心 starter | ⚠️ 视场景 | 若使用者本身已是 SB 应用可接受；若要作为「被全新空项目直接依赖」的通用 starter，建议传递核心 starter |
| 15 | 模块拆分模型 | 官方二分（autoconfigure + starter）；本项目三分（core 纯 Java 内核 + starter 装配 + dependencies BOM） | 🟢 合理变体 | core 剥离容器无关内核、BOM 统一第三方版本，思路清晰；与官方模型不冲突，只是把「内核」进一步独立 |
| 16 | 命名不以 `spring-boot` 开头 | `cb-common-*` | ✅ 符合 | — |

### 4.3 建议优化项（按优先级）

**P1 — 补齐配置属性 Javadoc**

为 `CbCommonLogProperties` 每个字段补纯文本 Javadoc，遵循官方描述规范（布尔以 Whether/Enable 开头，时间用 Duration 并说明单位）。示例：

```java
/** Header 中携带 traceId 的请求头名称。 */
private String headerName = "X-Trace-Id";

/** MDC 中存放 traceId 的 key。 */
private String mdcKey = "traceId";
```

**P1 — 显式声明注解处理器顺序（Lombok 先跑）**

在 compiler 插件 `annotationProcessorPaths` 中按顺序列出 Lombok 与 `configuration-processor`，确保元数据处理器能看到 Lombok 生成的访问器。

**P2 — 补自动配置条件测试**

用 `ApplicationContextRunner` 覆盖：
- 默认装配出 `TraceContextManager` 等 Bean；
- 用户自定义同类型 Bean 时自动配置回退；
- `FilteredClassLoader` 模拟 servlet/aspectj/websocket 缺失时对应能力不装配；
- `withPropertyValues` 绑定 `cb.common.log.trace.header-name` 等属性。

**P2 — 评估核心 starter 传递策略**

明确本包定位：宿主已是 SB 应用 → 现状可接受；要做独立可分发 starter → 考虑传递 `spring-boot-starter`。

**P3 — 手动元数据与校验**

- 集合默认值、废弃提示等自动探测不到的，用 `additional-spring-configuration-metadata.json` 补充；
- 在 IDE 中打开 `application.yml`，输入 `cb.common.log.` 检查补全与 description 是否完整。

---

## 5. 落地检查清单（Checklist）

开发 / 发布一个自定义 Starter 前逐项核对：

- [ ] 自动配置类标注 `@AutoConfiguration`，位于独立 `autoconfigure` 包，不被组件扫描
- [ ] `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 已登记，一行一个全限定类名
- [ ] 未使用 `spring.factories` 注册自动配置（4.1 机制）
- [ ] 可选依赖类用 `@ConditionalOnClass`（必要时 `name` 字符串）保护，能力拆到嵌套 `@Configuration`
- [ ] 默认实现加 `@ConditionalOnMissingBean`，允许用户覆盖
- [ ] 功能开关用 `@ConditionalOnProperty`，明确 `havingValue` 与 `matchIfMissing`
- [ ] 配置前缀为自有命名空间，未占用 `spring` / `server` / `management`
- [ ] 每个配置字段有纯文本 Javadoc，遵循官方描述规范
- [ ] 第三方库依赖标记 `optional`，缺失时回退而非启动失败
- [ ] 引入 `spring-boot-configuration-processor` 与 `spring-boot-autoconfigure-processor`（optional）
- [ ] Lombok 处理器先于 configuration-processor 运行
- [ ] 模块命名不以 `spring-boot` 开头；测试 starter 用 `-starter-test` 后缀
- [ ] 用 `ApplicationContextRunner` 覆盖默认装配 / 覆盖回退 / 缺类禁用 / 属性绑定
- [ ] 打包后解包 jar，确认 imports 与两个元数据文件存在、未混入 provided/optional 编译期依赖
- [ ] 在 IDE 中校验配置键补全与 description 完整

---

## 6. 常见误区 / FAQ

**Q1：自动配置类能不能直接放在被 `@ComponentScan` 扫到的包里？**
不建议。官方要求自动配置只通过 imports 文件加载，定义在独立包空间，避免被组件扫描重复加载或干扰用户扫描。

**Q2：为什么 `@ConditionalOnClass(SomeService.class)` 放在 `@Bean` 方法上，缺类时会报错？**
方法返回类型在条件求值前就被 JVM 加载；缺类会导致方法引用解析失败。官方做法是用独立嵌套 `@Configuration` 类隔离条件。

**Q3：starter 为什么说是「空 jar」？**
starter 模块唯一职责是聚合依赖（把自动配置模块和典型库组合好），一般不写装配代码；装配代码在 autoconfigure 模块。合并单模块时才把两者放一起。

**Q4：`spring.factories` 在 4.1 里是不是完全没用了？**
不是。它仍承载 initializer、listener、import filter、failure analyzer 等 SPI；只是**自动配置注册**改走 imports 文件。

**Q5：配置元数据为什么在 IDE 里没有提示？**
常见原因：未引入 configuration-processor；Lombok 处理器顺序导致访问器未被识别；字段缺 Javadoc 只影响 description 不影响键名；集合默认值探测不到，需手动元数据补充。

---

## 7. 参考链接

- 官方主指引（4.1）：https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html
- 配置元数据处理器规范：https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html
- 元数据格式：https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/format.html
- 手动元数据提示：https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/manual-hints.html
- 官方自动配置源码（v4.1.3）：https://github.com/spring-projects/spring-boot/tree/v4.1.3/core/spring-boot-autoconfigure
- 本地归档：`02-参考资料/02-spring-boot-starter/`
