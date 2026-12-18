# Spring Boot 官方指引：Creating Your Own Auto-configuration（归档整理）

> 本文件为 Spring Boot 官方参考文档章节的本地归档整理，保留原文章节结构、结论与官方代码示例。
> 中文解读、流程图与本项目落地对照见主文档：`01-文档/02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md`。

## 来源核对

| 项 | 值 |
|---|---|
| 官方文档标题 | Creating Your Own Auto-configuration :: Spring Boot |
| 官方英文 URL | https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html |
| 对应 API 版本 | 4.1.3（文档内 Javadoc 链接指向 `4.1.3/api/...`） |
| 项目基线 | Spring Boot 4.1.3 / Spring Framework 7 / JDK 21 |
| 抓取日期 | 2026-12-18 |
| 资料性质 | 官方公开文档，本地留存备查；非源码克隆 |
| 最新稳定版提示 | 官方页面标注最新稳定版为 Spring Boot 4.2.0，本归档按项目基线锁定 4.1.x |

## 章节导航

1. Understanding Auto-configured Beans（理解自动配置 Bean）
2. Locating Auto-configuration Candidates（定位自动配置候选）
3. Deprecating and Replacing Auto-configuration Classes（废弃与替换）
4. Condition Annotations（条件注解）
5. Testing your Auto-configuration（测试自动配置）
6. Creating Your Own Starter（创建自定义 Starter）
   - 模块拆分 / Naming / Configuration keys / autoconfigure Module / Starter Module

---

## 1. Understanding Auto-configured Beans

实现自动配置的类标注 `@AutoConfiguration`。该注解本身被 `@Configuration` 元注解标注，因此自动配置类就是标准的 `@Configuration` 类。额外的 `@Conditional` 注解用于约束自动配置何时生效。

通常自动配置类使用 `@ConditionalOnClass` 与 `@ConditionalOnMissingBean`：
- 仅在相关类存在时才生效；
- 且当用户尚未声明自己的 `@Configuration` 时才生效。

可浏览 `spring-boot-autoconfigure` 源码查看 Spring 提供的核心 `@AutoConfiguration` 类，入口登记文件：
`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。

官方源码目录（v4.1.3）：
`https://github.com/spring-projects/spring-boot/tree/v4.1.3/core/spring-boot-autoconfigure/src/main/java/org/springframework/boot/autoconfigure`

---

## 2. Locating Auto-configuration Candidates

Spring Boot 检查发布 jar 内是否存在文件：

```
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

文件每行列出一个配置类，示例：

```
com.mycorp.libx.autoconfigure.LibXAutoConfiguration
com.mycorp.libx.autoconfigure.LibXWebAutoConfiguration
```

- 以 `#` 开头可写注释。
- 若非顶层（嵌套）类，类名用 `$` 与外层类分隔，例如 `com.example.Outer$NestedAutoConfiguration`。
- **自动配置类只能通过在 imports 文件中命名的方式被加载**：应定义在独立的包空间内，绝不能成为组件扫描（component scan）的目标；自动配置类自身也不应开启组件扫描去发现额外组件，需要引入时使用显式的 `@Import`。

### 2.1 排序

若配置需要按特定顺序应用，可在 `@AutoConfiguration` 上使用 `before` / `beforeName` / `after` / `afterName` 属性，或使用专用注解 `@AutoConfigureBefore`、`@AutoConfigureAfter`。例如 Web 相关配置可能需要在 `WebMvcAutoConfiguration` 之后应用。

对彼此没有直接认知、又需要排序的自动配置，可使用 `@AutoConfigureOrder`，语义与普通 `@Order` 相同，但为自动配置类提供专用顺序。

> 与标准 `@Configuration` 一样：自动配置类的应用顺序只影响 Bean 定义的注册顺序；Bean 随后被创建的顺序不受此影响，而由各 Bean 的依赖关系与 `@DependsOn` 决定。

## 3. Deprecating and Replacing Auto-configuration Classes

有时需要废弃自动配置类并提供替代（例如变更包名）。由于自动配置类可能被 `before`/`after` 排序和 `excludes` 引用，需要额外一个文件告知 Spring Boot 如何处理替换：

创建 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.replacements`，记录旧类与新类的映射：

```
com.mycorp.libx.autoconfigure.LibXAutoConfiguration=com.mycorp.libx.autoconfigure.core.LibXAutoConfiguration
```

`AutoConfiguration.imports` 文件也应更新为**只**引用替换后的新类。

---

## 4. Condition Annotations

几乎总是要在自动配置类上附加一个或多个 `@Conditional` 注解。`@ConditionalOnMissingBean` 是常见例子：当使用者不满意默认实现时，可覆盖自动配置。

Spring Boot 提供一批可复用条件注解，可标注在 `@Configuration` 类或单个 `@Bean` 方法上：

| 类别 | 注解 | 作用 |
|---|---|---|
| Class Conditions | `@ConditionalOnClass` / `@ConditionalOnMissingClass` | 按特定类是否存在来决定是否包含配置 |
| Bean Conditions | `@ConditionalOnBean` / `@ConditionalOnMissingBean` | 按特定 Bean 是否存在来决定 |
| Property Conditions | `@ConditionalOnProperty` / `@ConditionalOnBooleanProperty` | 按 Environment 中的属性决定 |
| Resource Conditions | `@ConditionalOnResource` | 按特定资源是否存在决定 |
| Web Application Conditions | `@ConditionalOnWebApplication` / `@ConditionalOnNotWebApplication` / `@ConditionalOnWarDeployment` / `@ConditionalOnNotWarDeployment` | 按是否为 Web 应用 / WAR 部署决定 |
| SpEL Expression Conditions | `@ConditionalOnExpression` | 按 SpEL 表达式结果决定 |

### 4.1 Class Conditions

由于注解元数据由 ASM 解析，`@ConditionalOnClass` 的 `value` 属性可引用真实类，即使该类并不实际出现在运行期应用 classpath 上；也可用 `name` 属性以字符串指定类名。

这套机制对 `@Bean` 方法并不完全适用：方法返回类型通常是条件目标——在方法上的条件生效之前，JVM 已加载该类并可能处理方法引用，若类不存在就会失败。

应对方式：用一个独立的 `@Configuration` 类隔离条件，官方示例（Java）：

```java
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AutoConfiguration // Some conditions ...
public final class MyAutoConfiguration {

    // Auto-configured beans ...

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

> 若把 `@ConditionalOnClass` / `@ConditionalOnMissingClass` 作为组合注解（meta-annotation）的一部分，必须使用 `name` 指定类，此种场景下引用类的方式不被处理。

### 4.2 Bean Conditions

`@ConditionalOnBean` / `@ConditionalOnMissingBean` 按特定 Bean 是否存在来包含配置。`value` 按类型指定，`name` 按名称指定；`search` 可限制搜索所考虑的 ApplicationContext 层级。

标注在 `@Bean` 方法上时，目标类型默认取方法返回类型：

```java
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class MyAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    SomeService someService() {
        return new SomeService();
    }
}
```

上例：当 ApplicationContext 中已不存在 `SomeService` 类型 Bean 时，才创建 `someService`。

**注意事项（官方重点）：**
- 必须非常小心 Bean 定义的添加顺序，这些条件基于“目前已处理到的内容”求值。因此建议：在自动配置类上只使用 `@ConditionalOnBean` / `@ConditionalOnMissingBean`（自动配置保证在所有用户自定义 Bean 定义加入之后才加载）。
- 这两个注解不会阻止 `@Configuration` 类被创建；类级别条件与给每个 `@Bean` 方法加注解的唯一区别是：条件不匹配时，前者会阻止该配置类作为 Bean 被注册。
- 声明 `@Bean` 方法时，方法返回类型要尽量提供充分的类型信息：若具体类实现了接口，返回类型应为具体类而非接口。Bean 条件求值只能依赖方法签名中可见的类型信息。

### 4.3 Property Conditions

`@ConditionalOnProperty` 基于 Spring Environment 属性决定是否包含配置。用 `prefix` 与 `name` 指定要检查的属性。默认情况下，只要属性存在且不等于 `false` 即匹配。另有专用的 `@ConditionalOnBooleanProperty` 针对布尔属性。两者都可用 `havingValue` 与 `matchIfMissing` 做更高级判定。

若 `name` 给定多个属性，全部属性都通过测试，条件才匹配。

### 4.4 Resource Conditions

`@ConditionalOnResource` 仅在特定资源存在时才包含配置，资源按 Spring 惯例指定，例如 `file:/home/user/test.dat`。

### 4.5 Web Application Conditions

`@ConditionalOnWebApplication` / `@ConditionalOnNotWebApplication` 按应用是否为 Web 应用决定：
- Servlet Web 应用：使用 `WebApplicationContext`、定义 `session` 作用域、或拥有 `ConfigurableWebEnvironment`。
- Reactive Web 应用：使用 `ReactiveWebApplicationContext`、或拥有 `ConfigurableReactiveWebEnvironment`。

`@ConditionalOnWarDeployment` / `@ConditionalOnNotWarDeployment` 按是否为传统 WAR 部署到 Servlet 容器的应用决定；内嵌 Web 服务器运行的应用不会匹配此条件。

### 4.6 SpEL Expression Conditions

`@ConditionalOnExpression` 基于 SpEL 表达式结果决定配置是否包含。

> 在表达式中引用 Bean 会导致该 Bean 在上下文刷新过程中过早初始化，结果将不具备被后处理（如配置属性绑定）的资格，状态可能不完整。

---

## 5. Testing your Auto-configuration

自动配置受多种因素影响：用户配置（`@Bean` 定义与 Environment 定制）、条件求值（特定库是否存在）等。每个测试都应创建一个边界清晰的 `ApplicationContext`，代表这些定制的某种组合。`ApplicationContextRunner` 是实现这一点的推荐方式。

> `ApplicationContextRunner` 在原生镜像（native image）中运行测试时不工作。

`ApplicationContextRunner` 通常定义为测试类的字段，收集基础的公共配置。以下示例确保 `MyServiceAutoConfiguration` 总会被调用：

```java
private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(MyServiceAutoConfiguration.class));
```

若需定义多个自动配置，无需排序声明——它们被调用的顺序与真实运行应用时完全一致。

每个测试可用 runner 代表特定用例。下例调用用户配置（`UserConfiguration`）并校验自动配置正确回退（back off）；`run` 提供回调上下文，可配合 AssertJ 使用：

```java
@Test
void defaultServiceBacksOff() {
    this.contextRunner.withUserConfiguration(UserConfiguration.class).run((context) -> {
        assertThat(context).hasSingleBean(MyService.class);
        assertThat(context).getBean("myCustomService").isSameAs(context.getBean(MyService.class));
    });
}

@Configuration(proxyBeanMethods = false)
static class UserConfiguration {

    @Bean
    MyService myCustomService() {
        return new MyService("mine");
    }
}
```

也可方便地定制 Environment：

```java
@Test
void serviceNameCanBeConfigured() {
    this.contextRunner.withPropertyValues("user.name=test123").run((context) -> {
        assertThat(context).hasSingleBean(MyService.class);
        assertThat(context.getBean(MyService.class).getName()).isEqualTo("test123");
    });
}
```

runner 还可输出 `ConditionEvaluationReport`（条件求值报告，INFO 或 DEBUG 级别）：

```java
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.logging.ConditionEvaluationReportLoggingListener;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class MyConditionEvaluationReportingTests {

    @Test
    void autoConfigTest() {
        new ApplicationContextRunner()
            .withInitializer(ConditionEvaluationReportLoggingListener.forLogLevel(LogLevel.INFO))
            .run((context) -> {
                // Test something...
            });
    }
}
```

### 5.1 Simulating a Web Context

若要测试仅在 servlet 或 reactive Web 上下文中运行的自动配置，分别使用 `WebApplicationContextRunner` 或 `ReactiveWebApplicationContextRunner`。

### 5.2 Overriding the Classpath

可测试运行期缺少特定类/包时的行为。Spring Boot 自带 `FilteredClassLoader`，可方便地配合 runner 使用。下例断言：若 `MyService` 不存在，自动配置被正确禁用：

```java
@Test
void serviceIsIgnoredIfLibraryIsNotPresent() {
    this.contextRunner.withClassLoader(new FilteredClassLoader(MyService.class))
        .run((context) -> assertThat(context).doesNotHaveBean("myService"));
}
```

---

## 6. Creating Your Own Starter

一个典型 Spring Boot starter 包含：为某技术（下称 "acme"）自动配置并定制基础设施的代码；在专用命名空间内向环境暴露若干配置键；最后提供一个单一 "starter" 依赖，帮助使用者尽可能轻松上手。

具体而言，自定义 starter 可包含：

- `acme-spring-boot` 模块：包含 "acme" 的自动配置代码以及使用该功能所需的 API。
- `acme-spring-boot-starter` 模块：提供 "acme" 所需的其他 starter、`acme-spring-boot` 以及可能常用的附加依赖。简而言之，引入该 starter 应具备开始使用该库所需的一切。

### 6.1 模块拆分是否必要

这种两模块拆分并非绝对必要：
- 若 "acme" 有多种风格、选项或可选特性，最好把自动配置拆开，从而清晰表达某些特性是可选的；同时能够构建一个对这些可选依赖持有特定主张（opinion）的 starter，其他人也可仅依赖 `acme-spring-boot`，用不同主张打造自己的 starter。
- 若自动配置相对直接、没有可选特性，把两个模块合并到 starter 中完全可行。
- 若 "acme" 有工作所需的基础依赖集，但想表达更有主张的观点，提供独立 starter 是不错的选择。
- 测试 "acme" 功能时可能需要测试专用自动配置（例如用内存替代方案替换外部依赖），可按相同原则创建独立的测试作用域 starter。

### 6.2 Naming（命名）

- 应为 starter 提供恰当的命名空间。**不要**以 `spring-boot` 开头命名模块，即使使用了不同的 Maven `groupId`——Spring 未来可能为你所自动配置的东西提供官方支持。
- 经验法则：合并后的模块按 starter 命名。例如为 "acme" 创建 starter：自动配置模块叫 `acme-spring-boot`，starter 叫 `acme-spring-boot-starter`；若只有一个合并两者的模块，命名为 `acme-spring-boot-starter`。
- 若还有测试作用域 starter，命名为 `acme-spring-boot-starter-test`。

### 6.3 Configuration keys（配置键）

- 提供配置键时使用唯一命名空间。尤其不要占用 Spring Boot 使用的命名空间（如 `server`、`management`、`spring` 等）；若使用相同命名空间，Spring 未来可能以破坏你模块的方式改动它们。经验法则：所有键加上你自己拥有的前缀（如 `acme`）。
- 通过为每个属性添加字段 Javadoc 来记录配置键：

```java
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("acme")
public class AcmeProperties {

    /** Whether to check the location of acme resources. */
    private boolean checkLocation = true;

    /** Timeout for establishing a connection to the acme server. */
    private Duration loginTimeout = Duration.ofSeconds(3);

    // getters/setters ...
    public boolean isCheckLocation() { return this.checkLocation; }
    public void setCheckLocation(boolean checkLocation) { this.checkLocation = checkLocation; }
    public Duration getLoginTimeout() { return this.loginTimeout; }
    public void setLoginTimeout(Duration loginTimeout) { this.loginTimeout = loginTimeout; }
}
```

- `@ConfigurationProperties` 字段 Javadoc 只应使用纯文本（写入 JSON 前不会处理 Javadoc）。
- 配合 record 类使用时，record 组件的描述应通过类级 Javadoc 的 `@param` 标签提供（record 没有显式实例字段可放普通字段 Javadoc）。

官方内部遵循的描述一致性规则：

- 描述不要以 "The" 或 "A" 开头。
- 布尔类型以 "Whether" 或 "Enable" 开头。
- 集合类型以 "Comma-separated list" 开头。
- 用 `Duration` 而非 `long`；若默认单位不是毫秒，需描述默认单位，例如 "If a duration suffix is not specified, seconds will be used"。
- 除非默认值必须在运行期确定，否则不要在描述里给出默认值。

- 务必触发元数据生成（annotation processor），以便 IDE 为你的键提供辅助；可检查生成的元数据 `META-INF/spring-configuration-metadata.json`，确认键被正确记录。在兼容 IDE 中使用自己的 starter 也是校验元数据质量的好办法。

### 6.4 The "autoconfigure" Module（自动配置模块）

`autoconfigure` 模块包含开始使用该库所需的一切：可包含配置键定义（如 `@ConfigurationProperties`），以及可用于进一步定制组件初始化方式的回调接口。

- 应把对该库的依赖标记为 **optional**，以便更容易地在项目中纳入 autoconfigure 模块：库不被提供时，Spring Boot 默认回退（back off）。
- Spring Boot 使用注解处理器把自动配置上的条件收集到元数据文件 `META-INF/spring-autoconfigure-metadata.properties`；该文件存在时，用于主动过滤不匹配的自动配置，缩短启动时间。

Maven 构建时，配置 compiler 插件（3.12.0 或更高）把 `spring-boot-autoconfigure-processor` 加入注解处理器路径：

```xml
<project>
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <annotationProcessorPaths>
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

Gradle：在 `annotationProcessor` 配置中声明依赖：

```groovy
dependencies {
    annotationProcessor "org.springframework.boot:spring-boot-autoconfigure-processor"
}
```

### 6.5 Starter Module（Starter 模块）

starter 实际上是一个**空 jar**，唯一目的是提供与该库配合所需的必要依赖。可把它看作对“上手需要什么”的一种有主张的观点（opinionated view）。

- 不要对“引入你 starter 的项目”做假设。若你自动配置的库通常需要其他 starter，也应一并提及。
- 可选依赖数量较多时，提供一套恰当的默认依赖会很困难：应避免引入对该库典型用法并非必需的依赖。换句话说，**不应包含可选依赖**。
- 无论哪种方式，你的 starter 必须直接或间接引用核心 Spring Boot starter（`spring-boot-starter`）；若你的 starter 依赖另一个 starter，则无需重复添加。若一个项目仅用你的自定义 starter 创建，核心 starter 的存在才能保证 Spring Boot 核心能力生效。

---

## 附：本地核验到的官方 4.1.3 jar 事实

来源：本地 `.m2` 的 `spring-boot-autoconfigure-4.1.3.jar` 解包核对。

- 自动配置登记文件：`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（本 jar 内含 12 条基础上下文自动配置；Web/JDBC 等其余自动配置在各自独立模块 jar 中）。
- 条件预过滤元数据：`META-INF/spring-autoconfigure-metadata.properties`（autoconfigure-processor 生成）。
- 配置键元数据：`META-INF/spring-configuration-metadata.json`（configuration-processor 生成）。
- `META-INF/spring.factories` 在 4.1 中**不再**承载自动配置注册（旧 `EnableAutoConfiguration` 键已移除），仅保留 `ApplicationContextInitializer`、`ApplicationListener`、`AutoConfigurationImportListener`、`AutoConfigurationImportFilter`、`FailureAnalyzer` 等 SPI。
- 真实 imports 范例见同目录 `官方-AutoConfiguration.imports-范例-4.1.3.txt`。
