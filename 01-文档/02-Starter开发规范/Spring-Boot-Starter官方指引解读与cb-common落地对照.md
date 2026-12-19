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
| 本文整理日期 | 2026-12-18（2026-12-19 更新：§3 补全官方骨架出处与完整实现代码；§4.2 不符合项已完成工程改造并回归） |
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

> 本章把官方文档里分散在各小节的最小示例，汇总成一套**文件齐全、可直接对照**的 `acme` 二分骨架（父 POM + 自动配置模块 + 空聚合 starter + 切片测试）。每个文件 / 片段都在标题下用「📖 官方出处」标注其在 Spring Boot 4.1 官方参考文档中的准确章节与锚点，链接可点击核对原文。
>
> 官方主指引（本章所有锚点的共同前缀，下文简称 **[官方页]**）：
> <https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>

> ✅ **本章骨架已落盘为可直接构建的 Maven 项目**：[`02-参考资料/02-spring-boot-starter/acme-spring-boot-starter-parent/`](../../02-参考资料/02-spring-boot-starter/acme-spring-boot-starter-parent/README.md)（仓库根相对路径 `02-参考资料/02-spring-boot-starter/acme-spring-boot-starter-parent/`，含中文 README）。基线 Spring Boot 4.1.3 / JDK 21，`mvn clean install` 实测通过：自动配置模块 5 个切片测试全绿，starter 为空 jar，三个制品已装入本地仓库。下文代码与该项目一致；唯一差异见 §3.8 说明（落盘版移除了无法解析的示意第三方坐标，并在父 POM 用 `dependencyManagement` 统一内部版本）。

### 3.0 骨架出处索引（先看这张表，再看代码）

| 骨架组成 | 官方章节（4.1） | 锚点链接 |
|---|---|---|
| 自动配置类本质（`@AutoConfiguration`） | Understanding Auto-configured Beans | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.understanding-auto-configured-beans) |
| **最小自动配置类骨架**（嵌套 `@Configuration` + `@ConditionalOnClass`） | Condition Annotations → Class Conditions | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.condition-annotations.class-conditions) |
| `@ConditionalOnMissingBean` 覆盖回退骨架 | Condition Annotations → Bean Conditions | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.condition-annotations.bean-conditions) |
| **imports 登记文件**位置与写法 | Locating Auto-configuration Candidates | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.locating-auto-configuration-candidates) |
| 旧自动配置类废弃 / 替换文件 | Deprecating and Replacing Auto-configuration Classes | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.locating-auto-configuration-candidates.deprecating) |
| 配置属性类与字段 Javadoc 规范 | Creating Your Own Starter → Configuration keys | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.configuration-keys) |
| 二分模块模型（autoconfigure + starter） | Creating Your Own Starter | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter) |
| 模块 / starter 命名规则 | Creating Your Own Starter → Naming | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.naming) |
| 自动配置模块依赖 optional + 处理器路径 | The “autoconfigure” Module | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.autoconfigure-module) |
| **starter 是空 jar 且必须引用核心 `spring-boot-starter`** | Starter Module | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.starter-module) |
| `ApplicationContextRunner` 切片测试 | Testing your Auto-configuration | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.testing) |
| `FilteredClassLoader` 模拟缺类 | Testing → Overriding the Classpath | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.testing.overriding-classpath) |
| Web 上下文测试 Runner | Testing → Simulating a Web Context | [跳转](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.testing.simulating-a-web-context) |
| 配置元数据注解处理器（独立规范页） | Configuration Metadata Annotation Processor | [跳转](https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html) |

### 3.1 完整目录结构（官方推荐的二分模型，补齐父 POM 与测试）

> 📖 **官方出处**：[Creating Your Own Starter](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter) 明确典型自定义 starter 由 `acme-spring-boot`（自动配置代码 + API）与 `acme-spring-boot-starter`（依赖聚合）两个模块组成；并说明「这种拆分绝非必需，简单且无可选特性时合并为单模块也完全可以」。命名见 [Naming](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.naming)：不要以 `spring-boot` 开头，合并模块直接叫 `acme-spring-boot-starter`。

```text
acme-spring-boot-starter-parent/          # ⓪ 父 POM（packaging=pom，继承 spring-boot-starter-parent）
├── pom.xml
├── acme-spring-boot/                     # ① 自动配置模块：代码 + API + Properties + 测试
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/acme/
│       │   ├── autoconfigure/AcmeAutoConfiguration.java
│       │   ├── autoconfigure/AcmeProperties.java
│       │   └── service/AcmeService.java
│       ├── main/resources/META-INF/spring/
│       │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│       └── test/java/com/acme/autoconfigure/AcmeAutoConfigurationTests.java
└── acme-spring-boot-starter/             # ② Starter 聚合模块：官方定义的“空 jar”，只有 pom.xml
    └── pom.xml
```

> 与本项目的对应关系：`acme-spring-boot` ≈ `cb-common-starter`（装配代码）+ `cb-common-core`（被进一步独立出的纯 Java 内核）；`acme-spring-boot-starter` 的「依赖聚合」职责在 cb-common 中目前合并进了 `cb-common-starter` 单模块（即官方允许的合并模型），`cb-common-dependencies` 则是额外抽出的 BOM。完整映射见 §3.10。

### 3.2 父 POM（统一基线，对应 cb-common-starter-parent）

> 📖 **官方出处**：父 POM 继承 `spring-boot-starter-parent` 是官方文档示例工程与 [Starter Module](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.starter-module) 依赖管理的通用前提；版本由 Spring Boot BOM 统一托管，自定义 starter 自身不要写死 Spring 版本。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.3</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>acme-spring-boot-starter-parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <modules>
        <module>acme-spring-boot</module>
        <module>acme-spring-boot-starter</module>
    </modules>

    <properties>
        <java.version>21</java.version>
    </properties>
</project>
```

### 3.3 自动配置模块 `acme-spring-boot` 的 POM（含官方处理器路径）

> 📖 **官方出处**：[The “autoconfigure” Module](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.autoconfigure-module) 原文要求：①「把对被自动配置库的依赖标记为 optional，缺失时 Spring Boot 回退」；②「用编译器插件（3.12.0+）把 `spring-boot-autoconfigure-processor` 加入 `annotationProcessorPaths`」以生成 `spring-autoconfigure-metadata.properties`。配置元数据处理器另见[独立规范页](https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html)。

下面是 `acme-spring-boot/pom.xml` 的完整内容（可直接复制；版本全部由父 POM 继承的 Spring Boot BOM 管理）：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.example</groupId>
        <artifactId>acme-spring-boot-starter-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>acme-spring-boot</artifactId>
    <name>acme-spring-boot</name>
    <description>acme 自动配置模块：装配代码 + Properties + 被集成库的适配</description>

    <dependencies>
        <!-- 自动配置注解 / 条件注解所在，自动配置模块的编译与运行必需 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-autoconfigure</artifactId>
        </dependency>

        <!-- 被自动配置的技术库：真实项目中通常是外部 jar（示意坐标 org.example:acme-library）。
             按官方要求标记 optional：缺失时 @ConditionalOnClass 让对应能力回退，不强制传递。
             本骨架把 AcmeService 直接放在本模块内以便零外部依赖编译，故此处仅作示范注释：
        <dependency>
            <groupId>org.example</groupId>
            <artifactId>acme-library</artifactId>
            <optional>true</optional>
        </dependency>
        -->

        <!-- 配置键元数据处理器：生成 spring-configuration-metadata.json，optional 不传递 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-configuration-processor</artifactId>
            <optional>true</optional>
        </dependency>
        <!-- 条件预过滤元数据处理器：生成 spring-autoconfigure-metadata.properties，optional 不传递 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-autoconfigure-processor</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- 切片测试仅测试期需要 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- 官方要求 compiler 插件 3.12.0+；annotationProcessorPaths 内不写版本，由 SB BOM 管理。
                 若同时使用 Lombok，需把 lombok 放在最前（cb-common 即采用 lombok -> 两个 processor 的顺序）。 -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.springframework.boot</groupId>
                            <artifactId>spring-boot-configuration-processor</artifactId>
                        </path>
                        <path>
                            <groupId>org.springframework.boot</groupId>
                            <artifactId>spring-boot-autoconfigure-processor</artifactId>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

**依赖要点（对应官方原文）**：

- `spring-boot-autoconfigure` 是自动配置模块自身的**必需**依赖，正常 compile；
- 被集成的第三方技术库（`acme-library`、Servlet、WebSocket、AspectJ 等可选能力）才标 `<optional>true</optional>`，缺失即回退；
- 两个注解处理器仅编译期生成元数据，均 `optional`，不向使用方传递。

### 3.4 配置属性类 `AcmeProperties`

> 📖 **官方出处**：[Configuration keys](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.configuration-keys)：使用自己拥有的唯一命名空间（示例 `acme`，不要占用 `spring/server/management`）；**每个字段都要写 Javadoc** 才会生成元数据 description；布尔以 “Whether/Enable” 开头、集合以 “Comma-separated list” 开头、时间优先用 `Duration`、描述里默认不写默认值；record 用类级 `@param`。

```java
package com.acme.autoconfigure;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("acme")
public class AcmeProperties {

    /** Whether to check the location of acme resources. */
    private boolean checkLocation = true;

    /** Timeout for establishing a connection to the acme server. */
    private Duration loginTimeout = Duration.ofSeconds(3);

    public boolean isCheckLocation() {
        return this.checkLocation;
    }

    public void setCheckLocation(boolean checkLocation) {
        this.checkLocation = checkLocation;
    }

    public Duration getLoginTimeout() {
        return this.loginTimeout;
    }

    public void setLoginTimeout(Duration loginTimeout) {
        this.loginTimeout = loginTimeout;
    }
}
```

> 项目里也可用 Lombok `@Getter/@Setter` 替代手写访问器（cb-common 即如此），但必须保证 Lombok 注解处理器先于 `spring-boot-configuration-processor` 运行，见 §3.3 的 `annotationProcessorPaths` 顺序。

### 3.5 被自动配置的库类 `AcmeService`（模拟外部技术库）

> 真实项目中它通常来自被集成的外部 jar；这里放在本模块内，让骨架无需外部坐标即可编译。`AcmeAutoConfiguration` 用 `@ConditionalOnClass` 保护它。

```java
package com.acme.service;

import com.acme.autoconfigure.AcmeProperties;

/**
 * 模拟“被 starter 集成的技术能力”。真实场景可替换为外部库中的客户端 / 服务类。
 */
public class AcmeService {

    private final AcmeProperties properties;

    public AcmeService(AcmeProperties properties) {
        this.properties = properties;
    }

    public boolean isCheckLocation() {
        return properties.isCheckLocation();
    }

    public Duration getLoginTimeout() {
        return properties.getLoginTimeout();
    }
}
```

### 3.6 自动配置类 `AcmeAutoConfiguration`（官方最小骨架的完整形态）

> 📖 **官方出处（最小骨架原文）**：[Class Conditions](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.condition-annotations.class-conditions) 给出了与下面同构的 `@AutoConfiguration` + 静态嵌套 `@Configuration(proxyBeanMethods=false)` + `@ConditionalOnClass` + `@Bean @ConditionalOnMissingBean` 骨架；[Bean Conditions](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.condition-annotations.bean-conditions) 说明 `@ConditionalOnMissingBean` 保证用户 Bean 优先。**为什么必须用嵌套类隔离**：`@Bean` 方法返回类型上的条件在方法条件生效前就会被 JVM 加载，缺类时直接失败；嵌套配置类让 ASM 先读注解元数据、缺类时整个嵌套类不加载。

```java
package com.acme.autoconfigure;

import com.acme.service.AcmeService;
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

    /** 可选能力用独立嵌套配置类 + @ConditionalOnClass 隔离，缺类时整体静默回退。 */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "com.acme.service.AcmeService")
    static class AcmeServiceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        AcmeService acmeService(AcmeProperties properties) {
            return new AcmeService(properties);
        }
    }
}
```

### 3.7 imports 登记文件（4.x 唯一的自动配置注册方式）

> 📖 **官方出处**：[Locating Auto-configuration Candidates](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.locating-auto-configuration-candidates)：Spring Boot 启动时检查发布 jar 内的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，每行一个全限定类名；`#` 可写注释；非顶层类用 `$` 连接外部类。自动配置**只能**通过该文件被加载，必须位于独立包空间、不能成为组件扫描目标，自身也不要开 `@ComponentScan`。旧的 `spring.factories` 键在 4.x 已不再承载自动配置注册。

文件路径：`acme-spring-boot/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

```text
com.acme.autoconfigure.AcmeAutoConfiguration
```

> 若未来改包名 / 用新类替换旧自动配置类，另建同目录 `org.springframework.boot.autoconfigure.AutoConfiguration.replacements`，内容为 `旧类全限定名=新类全限定名`，并把 imports 改为只引用新类。出处：[Deprecating and Replacing](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.locating-auto-configuration-candidates.deprecating)。

### 3.8 Starter 聚合模块 `acme-spring-boot-starter`（官方定义的“空 jar”）

> 📖 **官方出处**：[Starter Module](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter.starter-module) 两句关键原文：①「The starter is really an empty jar. Its only purpose is to provide the necessary dependencies to work with the library.」；②「your starter **must reference the core Spring Boot starter (`spring-boot-starter`) directly or indirectly** … If a project is created with only your custom starter, Spring Boot’s core features will be honoured by the presence of the core starter.」同时 starter 聚合模块不应塞入大量可选依赖，只组合“典型用法”所需依赖。

`acme-spring-boot-starter/pom.xml`（注意它**没有 `src/main/java`**，只做依赖聚合）：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.example</groupId>
        <artifactId>acme-spring-boot-starter-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>acme-spring-boot-starter</artifactId>
    <name>acme-spring-boot-starter</name>
    <description>空聚合 jar：组合 acme-spring-boot 与典型依赖，业务方一键引入</description>

    <dependencies>
        <!-- 官方强制：直接或间接引用核心 spring-boot-starter，保证空项目只引本 starter 也有 SB 核心 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>

        <!-- 自动配置模块。
             写法 A（本节）：显式写 ${project.version}，单看本 POM 即自洽；
             写法 B（落盘项目）：在父 POM dependencyManagement 统一 acme-spring-boot 版本后省略 <version>。
             两种写法等价，落盘可运行项目采用 B。 -->
        <dependency>
            <groupId>com.example</groupId>
            <artifactId>acme-spring-boot</artifactId>
            <version>${project.version}</version>
        </dependency>

        <!-- “典型用法”默认需要的第三方技术库在此以 compile 正常传递；真正可选 / 可替换的能力不要堆进来。
             注意：下面仅为占位示意，com.acme:acme-library-typical 并非真实可解析坐标，直接照抄会导致
             依赖解析失败。可运行落盘项目已将这一段移除——教学用 AcmeService 直接内置于 acme-spring-boot；
             接入真实库时，把下面注释中的 GAV 替换为实际坐标即可。
        <dependency>
            <groupId>com.acme</groupId>
            <artifactId>acme-library-typical</artifactId>
            <version>1.0.0</version>
        </dependency>
        -->
    </dependencies>
</project>
```

> 合并模型（cb-common 当前采用）：不拆 `acme-spring-boot` 与空 starter，而是在**同一个** `cb-common-starter` 模块里既放装配代码又做依赖聚合——此时必需依赖（核心 `spring-boot-starter`、`spring-boot-autoconfigure`、自有 core）用 compile，可选技术依赖（servlet / web / websocket / aspectj）用 `optional`，同样满足官方约束。

### 3.9 自动配置切片测试 `AcmeAutoConfigurationTests`

> 📖 **官方出处**：[Testing your Auto-configuration](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.testing) 推荐用 `ApplicationContextRunner` 构造边界清晰的上下文，覆盖用户配置、条件、环境属性组合；用户 Bean 覆盖回退示例见同节；[Overriding the Classpath](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.testing.overriding-classpath) 用 `FilteredClassLoader` 模拟缺类；Servlet / Reactive Web 上下文分别用 `WebApplicationContextRunner` / `ReactiveWebApplicationContextRunner`（[Simulating a Web Context](https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.testing.simulating-a-web-context)）。注意 `ApplicationContextRunner` 在 native image 测试中不工作。

```java
package com.acme.autoconfigure;

import com.acme.service.AcmeService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class AcmeAutoConfigurationTests {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AcmeAutoConfiguration.class));

    /** 1) 默认装配：条件满足时注册默认 Bean。 */
    @Test
    void defaultServiceIsAutoConfigured() {
        runner.run(context -> assertThat(context).hasSingleBean(AcmeService.class));
    }

    /** 2) 用户自定义同类型 Bean 时，@ConditionalOnMissingBean 让自动配置回退。 */
    @Test
    void serviceBacksOffWhenUserDefinesOwnBean() {
        runner.withUserConfiguration(UserConfiguration.class).run(context -> {
            assertThat(context).hasSingleBean(AcmeService.class);
            assertThat(context).getBean("myService")
                    .isSameAs(context.getBean(AcmeService.class));
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class UserConfiguration {
        @Bean
        AcmeService myService(AcmeProperties properties) {
            return new AcmeService(properties);
        }
    }

    /** 3) 属性绑定：宽松绑定 acme.login-timeout=5s -> Duration。 */
    @Test
    void propertyCanBeBound() {
        runner.withPropertyValues("acme.login-timeout=5s").run(context ->
                assertThat(context.getBean(AcmeProperties.class).getLoginTimeout().getSeconds()).isEqualTo(5));
    }

    /** 4) 总开关关闭：整个自动配置不生效。 */
    @Test
    void backsOffWhenDisabled() {
        runner.withPropertyValues("acme.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(AcmeService.class));
    }

    /** 5) 缺类回退：模拟 AcmeService 不在 classpath，嵌套配置被条件跳过。 */
    @Test
    void serviceIsIgnoredIfLibraryIsNotPresent() {
        runner.withClassLoader(new FilteredClassLoader(AcmeService.class))
                .run(context -> assertThat(context).doesNotHaveBean("acmeService"));
    }
}
```

### 3.10 acme 官方骨架 ↔ cb-common 文件级对照

| 官方骨架文件 / 职责 | cb-common 对应实现 | 对照说明 |
|---|---|---|
| 父 POM `acme-spring-boot-starter-parent` | `cb-common/pom.xml`（`com.cb:cb-common-starter-parent`） | 均继承 `spring-boot-starter-parent:4.1.3`，统一 JDK21 / 插件 / 发布 |
| BOM（官方未强制，项目增强） | `cb-common-dependencies/pom.xml` | 额外抽出的 BOM，import SB BOM 并管理内部 core/starter 版本 |
| 自动配置模块 `acme-spring-boot` | `cb-common-starter`（装配）+ `cb-common-core`（纯 Java 内核） | cb 把容器无关的 trace 内核再独立成 core，属官方允许的合理细化 |
| `AcmeAutoConfiguration` | `com.cb.common.log.autoconfigure.CbCommonLogAutoConfiguration` | `@AutoConfiguration` + 总开关 + 三个嵌套能力配置类 |
| `AcmeProperties`（前缀 `acme`） | `com.cb.common.log.config.CbCommonLogProperties`（前缀 `cb.common.log`） | 自有命名空间，含 trace/http/controller/service/websocket 五组 |
| `AcmeService`（被集成库） | `TraceIdFilter` / `HttpAccessLogFilter` / 两个 Aspect / WS 拦截器与装饰器 | cb 集成的是 Servlet / AOP / WebSocket 能力 |
| imports 登记文件 | `cb-common-starter/src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 已登记，4.x 机制正确 |
| 空聚合 starter `acme-spring-boot-starter` | 合并进 `cb-common-starter`（合并模型） | 必需依赖 compile、可选能力 optional，等价满足聚合职责 |
| `AcmeAutoConfigurationTests` | `cb-common-starter/src/test/.../autoconfigure/CbCommonLogAutoConfigurationTests.java` | 7 个用例覆盖默认 / 覆盖 / 开关 / 绑定 / 三类缺类回退 |
| 配置元数据两个处理器 | starter POM `annotationProcessorPaths`（Lombok 先，随后两个 processor） | 生成 spring-configuration-metadata.json 与 autoconfigure-metadata |

### 3.11 本地验证骨架 / cb-common 的命令

**① acme 最小骨架（已落盘可运行，2026-12-19 实测）**：路径 `02-参考资料/02-spring-boot-starter/acme-spring-boot-starter-parent/`

```powershell
cd "02-参考资料\02-spring-boot-starter\acme-spring-boot-starter-parent"
mvn clean test        # acme-spring-boot：Tests run: 5 全绿；acme-spring-boot-starter 为 No sources to compile 的空 jar
mvn clean install     # 三制品装入 ~/.m2/repository/com/example/acme-spring-boot*
```

> 配套独立消费工程：[`acme-demo/`](../../02-参考资料/02-spring-boot-starter/acme-demo/README.md)（与 starter 源码工程分离，仅以 GAV 引用本地仓库制品；含 Web 端点、`application.yml` 覆盖配置与 2 个端到端测试，`mvn clean package` 与 `java -jar` 实测通过，端口 8081）。

**② cb-common 工程**：

```powershell
# cb-common 工程根目录（含自带 settings.xml）
mvn -s settings.xml clean test
# 期望：cb-common-core 7 个 + cb-common-starter 11 个测试全绿

# 安装到本地仓库，供独立 demo 以坐标引用
mvn -s settings.xml clean install -DskipTests

# 消费端回归（独立工程，不依赖 starter 源码）
cd ..\cb-common-demo
mvn -s settings.xml clean test
# 期望：Tests run: 4, Failures: 0, Errors: 0
```

打包后解包 starter jar，应能看到 imports 与两个元数据文件，且可选依赖未被打进瘦 jar：

```powershell
jar tf "$env:USERPROFILE\.m2\repository\com\cb\cb-common-starter\1.0.0-SNAPSHOT\cb-common-starter-1.0.0-SNAPSHOT.jar" |
  Select-String "AutoConfiguration.imports|metadata"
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
    STAR --> COREST["spring-boot-starter + spring-boot-autoconfigure：compile 必需（#14 已调整）"]
    STAR --> PROC["两个元数据处理器 optional；annotationProcessorPaths 显式排序（#12 已落地）"]
    STAR --> OPT["aspectjweaver / spring-web / servlet-api / spring-websocket / messaging 等可选能力保持 optional"]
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
| 11 | 配置属性字段 Javadoc 生成 description | **已补齐（2026-12-19）**：`CbCommonLogProperties` 全部 20 个字段均有纯文本 Javadoc，并补上自动配置已引用但原缺失的 `controller` 配置组；构建后 `spring-configuration-metadata.json` 20 个键均带 description / defaultValue | ✅ 符合 | 布尔字段以“是否”开头、时间阈值注明毫秒；`logRequest`/`maskSensitive`/`service.logArgs` 等尚未接线的预留开关已在注释中如实标注“预留项”，避免 IDE 提示误导 |
| 12 | Lombok 处理器先于 configuration-processor | **已落地（2026-12-19）**：starter POM 的 `maven-compiler-plugin` 显式配置 `annotationProcessorPaths`，顺序为 `lombok` → `spring-boot-configuration-processor` → `spring-boot-autoconfigure-processor`，`mvn clean test` 通过、元数据正常生成 | ✅ 符合 | 处理器版本由 Spring Boot BOM 托管（`${lombok.version}` / `${spring-boot.version}`） |
| 13 | 官方推荐 `ApplicationContextRunner` 测试 | **已补齐（2026-12-19）**：新增 `CbCommonLogAutoConfigurationTests`，共 7 个用例——默认全量装配、用户自定义 `TraceContextManager` 覆盖回退、总开关关闭、属性绑定并传导到 `TraceConfig`、`FilteredClassLoader` 分别模拟 Servlet/AspectJ/WebSocket 缺类回退 | ✅ 符合 | starter 模块测试由原 4 个增至 11 个（core 另有 7 个），全绿；消费端 `cb-common-demo` 4 个集成测试回归通过 |
| 14 | Starter 直接/间接引用核心 `spring-boot-starter` | **已按官方强制要求改造（2026-12-19）**：新增 `spring-boot-starter`（compile），并把自动配置必需的 `spring-boot-autoconfigure` 由 optional 改为 compile；`aspectjweaver`/`spring-web`/`servlet-api`/`spring-websocket`/`spring-messaging` 等真正可选能力保持 optional。依赖树已确认作用域 | ✅ 符合 | 依据官方 Starter Module 原文“must reference the core Spring Boot starter directly or indirectly”；全新空项目只引本 starter 也具备 SB 核心，宿主为 SB 应用时版本由 BOM 对齐、无冲突 |
| 15 | 模块拆分模型 | 官方二分（autoconfigure + starter）；本项目三分（core 纯 Java 内核 + starter 装配 + dependencies BOM） | 🟢 合理变体 | core 剥离容器无关内核、BOM 统一第三方版本，思路清晰；与官方模型不冲突，只是把「内核」进一步独立 |
| 16 | 命名不以 `spring-boot` 开头 | `cb-common-*` | ✅ 符合 | — |

### 4.3 建议优化项（按优先级）

> **落地状态（2026-12-19 更新）**：下列 P1×2、P2×2 已全部完成并通过 `mvn clean test`（starter 11 测试 + core 7 测试全绿）、本地 `install` 与独立 demo 4 项集成测试回归；P3 经核对当前无需手动元数据文件。改动集中在 `cb-common-two-projects/cb-common/cb-common-starter`。

**P1 — 补齐配置属性 Javadoc（✅ 已完成 2026-12-19）**

为 `CbCommonLogProperties` 每个字段补纯文本 Javadoc，遵循官方描述规范（布尔以 Whether/Enable 开头，时间用 Duration 并说明单位）。示例：

```java
/** Header 中携带 traceId 的请求头名称。 */
private String headerName = "X-Trace-Id";

/** MDC 中存放 traceId 的 key。 */
private String mdcKey = "traceId";
```

**P1 — 显式声明注解处理器顺序（Lombok 先跑）（✅ 已完成 2026-12-19）**

在 compiler 插件 `annotationProcessorPaths` 中按顺序列出 Lombok 与 `configuration-processor`，确保元数据处理器能看到 Lombok 生成的访问器。

落地位置：`cb-common-starter/pom.xml` 的 `maven-compiler-plugin`，顺序为 `lombok` → `spring-boot-configuration-processor` → `spring-boot-autoconfigure-processor`；构建后 `target/classes/META-INF/` 下两个元数据文件均正常生成。

**P2 — 补自动配置条件测试（✅ 已完成 2026-12-19）**

用 `ApplicationContextRunner` 覆盖：
- 默认装配出 `TraceContextManager` 等 Bean；
- 用户自定义同类型 Bean 时自动配置回退；
- `FilteredClassLoader` 模拟 servlet/aspectj/websocket 缺失时对应能力不装配；
- `withPropertyValues` 绑定 `cb.common.log.trace.header-name` 等属性。

落地为 `src/test/java/com/cb/common/log/autoconfigure/CbCommonLogAutoConfigurationTests.java`，共 7 个用例，另含总开关关闭与属性传导到 `TraceConfig` 的断言；`mvn test` 全绿。

**P2 — 评估核心 starter 传递策略（✅ 已按“独立可分发”落地 2026-12-19）**

官方 Starter Module 明确要求 starter 必须直接或间接引用核心 `spring-boot-starter`。本次直接采用更稳妥的“独立可分发”形态：`cb-common-starter` 显式 compile 依赖 `spring-boot-starter`，并把自动配置必需的 `spring-boot-autoconfigure` 改为 compile；web / websocket / aspectj 等可选能力仍保持 `optional`，由宿主按技术栈引入。依赖树已核对，独立 demo 回归通过。

**P3 — 手动元数据与校验（✅ 已核对 2026-12-19）**

- 经核对当前 `CbCommonLogProperties` 无 `List/Map` 集合默认值、无废弃键，处理器自动生成的 `spring-configuration-metadata.json` 已覆盖全部 20 个键，**暂不需要** `additional-spring-configuration-metadata.json`；未来出现集合默认值、废弃替换（`@DeprecatedConfigurationProperty`）或强制提示时再新增该文件。
- 已通过直接检查构建产物 JSON 验证键名（kebab-case）、类型、defaultValue 与中文 description；建议在 IDE 中打开 `application.yml` 输入 `cb.common.log.` 做一次人工补全确认。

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
