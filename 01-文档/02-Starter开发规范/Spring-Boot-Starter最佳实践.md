# Spring Boot Starter 最佳实践（SB3 / SB4 通用，重点 SB 4.1）

> 版本基准：Spring Boot 4.1.3 / JDK 21（2026-12 整理），兼顾 SB 3.x 差异。
> 适用对象：团队公共基础包 `cb-common-starter` 及后续 CBOL 业务域 starter。
> 资料来源：Spring 官方参考文档《Creating Your Own Auto-configuration》(4.1)、Spring 官方博客《Modularizing Spring Boot》(2025-10)、本项目 `cb-common-demo` 一手实测、21 个 GitHub 参考库实证。

## 0. 一句话结论

一个合格的 starter = **零配置可用的自动配置** + **可被覆盖的默认 Bean** + **带元数据的配置属性** + **干净的依赖边界** + **可验证的测试** + **清晰的文档与版本**。starter 是"有主见的依赖视图 + 自动装配"，**不是**把业务代码和一堆依赖打包成 jar。

---

## 1. 心智模型：Starter 到底是什么

### 1.1 一个典型 starter 的四件套

1. **自动配置代码**：`@AutoConfiguration` + 条件注解 + `@Bean`；
2. **配置属性**：`@ConfigurationProperties` + 配置元数据；
3. **依赖描述符**：`pom.xml` 声明需要哪些库、哪些是 `optional`；
4. **扩展点**（可选）：SPI 接口、自定义注解、回调 / 定制器。

官方推荐的物理拆分：

- `acme-spring-boot`（autoconfigure 模块）：自动配置 + 对外 API + 属性 + 扩展点；
- `acme-spring-boot-starter`（starter 模块）：**空 jar**，只做依赖聚合，是"开箱即用的有主见视图"；
- 若功能简单、没有可选特性，**可以合并为单个 `acme-spring-boot-starter`**。

### 1.2 自动配置加载流程

```mermaid
flowchart TD
    A["应用引入 starter 依赖"] --> B["Spring Boot 启动扫描 classpath"]
    B --> C["读取 META-INF/spring/...AutoConfiguration.imports"]
    C --> D["逐行加载 @AutoConfiguration 类"]
    D --> E{"条件评估<br/>@ConditionalOnClass / Bean / Property / Web"}
    E -->|不匹配| F["跳过该配置或 Bean"]
    E -->|匹配| G["注册 @Bean 与 @EnableConfigurationProperties"]
    G --> H["用户自定义 Bean 优先<br/>@ConditionalOnMissingBean 让位"]
    H --> I["配置属性绑定 + IDE 元数据提示"]
```

### 1.3 命名规范（官方硬性建议）

- 第三方 starter **不要以 `spring-boot` 开头**（即使 `groupId` 不同），避免与官方未来支持冲突。
- 自动配置模块 `acme-spring-boot`（旧文档 / 常见写法为 `acme-spring-boot-autoconfigure`），starter 模块 `acme-spring-boot-starter`；合并单模块时直接命名为 `acme-spring-boot-starter`。
- 测试专用 starter 命名为 `acme-spring-boot-starter-test`。
- 配置 key 必须使用**自己拥有的独立命名空间**（如 `cb.common.*`、`acme.*`），**不要占用** `spring.*`、`server.*`、`management.*` 等官方前缀。
- 命名方向：官方 starter 为 `spring-boot-starter-<技术>`（如 `spring-boot-starter-web`）；第三方为 `<前缀>-spring-boot-starter`（如 `mybatis-spring-boot-starter`）。

---

## 2. 工程结构与命名

### 2.1 推荐的多模块结构（结合 cb-common）

```text
cb-common/
├── pom.xml                         # 父 POM：统一版本、插件、dependencyManagement
├── cb-common-dependencies/         # BOM：import spring-boot-dependencies + 内部制品版本
├── cb-common-core/                 # 纯 Java 核心（零 spring/servlet 依赖，可独立单测）
├── cb-common-spring-boot/          # 自动配置 + 属性 + 适配（对应 acme-spring-boot）
├── cb-common-spring-boot-starter/  # 空 starter：只依赖 core/autoconfigure 与必要库
└── cb-common-sample/               # 可运行示例 + 集成测试（不发布到仓库）
```

> 本项目 demo 目前把 autoconfigure 与 starter 合在 `cb-common-starter` 一个模块（功能简单、无多 flavor），符合官方"简单可合并"的建议；当出现可选特性、或需要同时适配多套 Spring Boot 版本时，再拆出 `cb-common-spring-boot` 与 `cb-common-spring-boot-starter`。参考库 **Archimedes** 就是 `core + boot2-starter + boot3-starter` 双轨的实证。

### 2.2 模块依赖关系

```mermaid
graph TD
    App["宿主应用"] --> Starter["cb-common-spring-boot-starter<br/>空 jar / 依赖聚合"]
    Starter --> Auto["cb-common-spring-boot<br/>自动配置 / 属性 / 适配"]
    Auto --> Core["cb-common-core<br/>纯 Java 逻辑"]
    Auto -. optional .-> Web["spring-web / servlet / websocket / aop"]
    Starter -. "不传递可选依赖" .-> Web
    BOM["cb-common-dependencies<br/>BOM"] -. import .-> Parent["父 POM"]
```

### 2.3 Spring Boot 4 模块化新现实（2025-10 官方博客）

- SB4 把单体 `spring-boot-autoconfigure` 拆成大量聚焦模块：模块 jar 名 `spring-boot-<技术>`（如 `spring-boot-webmvc`、`spring-boot-flyway`），starter 名 `spring-boot-starter-<技术>`，根包 `org.springframework.boot.<技术>`，自动配置类位于 `autoconfigure` 子包。
- 每个技术都有匹配的测试模块 / 测试 starter（如 `spring-boot-webmvc-test`、`spring-boot-starter-webmvc-test`）。
- 官方**强烈不建议在同一制品中同时兼容 SB3 与 SB4**（包名与模块重构幅度大）；确需双轨时用独立分支 / 独立制品（参考 Archimedes 的 boot2 / boot3 双 starter）。
- 过渡期可用 `spring-boot-starter-classic`（捆绑全部模块化自动配置但不传递其依赖）先跑通，再逐步迁移到按需模块。
- 本项目 demo 实测印证：SB 4.1.3 中 `spring-boot-starter-aop` 已移除（停在 `4.0.0-M2`），Web MVC 测试切片独立为 `spring-boot-webmvc-test`，且 `@AutoConfigureMockMvc` 包名迁移到 `org.springframework.boot.webmvc.test.autoconfigure`。


---

## 3. 自动配置编写最佳实践

### 3.1 注册方式：只用 AutoConfiguration.imports

SB3 起，自动配置类通过 jar 内 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册，**每行一个类名**，支持 `#` 注释：

```text
com.cb.common.autoconfigure.CbCommonLogAutoConfiguration
com.cb.common.autoconfigure.CbCommonWebAutoConfiguration
```

- 自动配置类**只能**通过 imports 被加载：放在独立包空间，**永远不要成为组件扫描目标**，也不要在类上写 `@ComponentScan` 去扫额外组件；需要引入其他配置用 `@Import`。
- 非顶层类（嵌套类）在 imports 中用 `$` 分隔，如 `com.example.Outer$NestedAutoConfiguration`。
- `spring.factories` 在 SB3 后**不再用于注册自动配置类**（仅保留给其他扩展点，如 `ApplicationContextInitializer`、`SpringApplicationRunListener`）。
- 类上用 `@AutoConfiguration`（它元注解了 `@Configuration`），不要用普通 `@Configuration` 冒充自动配置。

### 3.2 条件注解：让"默认装配"可被关闭、可被覆盖

```mermaid
flowchart TD
    S["自动配置类 / @Bean"] --> Q1{"classpath 有必需类?<br/>@ConditionalOnClass"}
    Q1 -->|否| X1["不装配（缺类降级）"]
    Q1 -->|是| Q2{"配置开关允许?<br/>@ConditionalOnProperty"}
    Q2 -->|否| X2["不装配"]
    Q2 -->|是| Q3{"Web 环境匹配?<br/>@ConditionalOnWebApplication"}
    Q3 -->|否| X3["不装配"]
    Q3 -->|是| Q4{"用户已定义该 Bean?<br/>@ConditionalOnMissingBean"}
    Q4 -->|已定义| X4["让位给用户 Bean"]
    Q4 -->|未定义| Y["注册默认 Bean"]
```

常用条件注解对照：

| 注解 | 作用 | 典型用法 / 注意 |
|---|---|---|
| `@ConditionalOnClass` | classpath 存在指定类才装配 | 用 `name` 写类名字符串最安全；组合注解里**必须**用 `name` |
| `@ConditionalOnMissingClass` | 不存在指定类才装配 | 用于兼容多版本 |
| `@ConditionalOnBean` / `@ConditionalOnMissingBean` | 容器中存在 / 不存在某 Bean | **只建议放在自动配置类上**（保证在用户 Bean 定义后评估）；`@Bean` 方法返回类型尽量写具体类 |
| `@ConditionalOnProperty` | 配置项满足条件才装配 | `prefix`+`name`、`havingValue`、`matchIfMissing=true`；默认"存在且不等于 false"即匹配 |
| `@ConditionalOnBooleanProperty` | 布尔属性专用 | SB 新版推荐，语义更清晰 |
| `@ConditionalOnWebApplication` | Servlet / Reactive Web 环境 | 可指定 `type = SERVLET / REACTIVE / ANY` |
| `@ConditionalOnNotWebApplication` | 非 Web 环境 | 纯工具型 starter |
| `@ConditionalOnResource` | 指定资源存在 | 如 `file:/...`、classpath 资源 |
| `@ConditionalOnExpression` | SpEL 表达式 | **慎用**：表达式引用 Bean 会导致其过早初始化、绕过后置处理 |

### 3.3 可选依赖必须用嵌套配置类隔离（关键坑）

`@ConditionalOnClass` 用 ASM 解析注解元数据，类不在 classpath 也能评估；但 **`@Bean` 方法的返回类型 / 方法签名引用的类会在条件评估前被 JVM 加载**，缺类时直接 `NoClassDefFoundError`。官方推荐做法是把依赖可选类的 Bean 放进**独立的嵌套 `@Configuration` 类**，在该嵌套类上标注条件：

```java
@AutoConfiguration
@EnableConfigurationProperties(CbCommonLogProperties.class)
@ConditionalOnProperty(prefix = "cb.common.log", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class CbCommonLogAutoConfiguration {

    // 核心 Bean 不依赖可选框架，直接注册
    @Bean
    @ConditionalOnMissingBean
    public TraceContextManager traceContextManager(TraceConfig config) {
        return new TraceContextManager(config);
    }

    // Servlet 能力隔离：缺 servlet-api 时整个嵌套类不加载
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "jakarta.servlet.Filter")
    static class ServletFilterConfiguration {
        @Bean
        @ConditionalOnProperty(prefix = "cb.common.log.trace", name = "enabled",
                havingValue = "true", matchIfMissing = true)
        public TraceIdFilter traceIdFilter(TraceContextManager manager, TraceConfig config) {
            return new TraceIdFilter(manager, config.responseHeader(), config.headerName());
        }
    }

    // AOP 能力隔离
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
    static class AopLogConfiguration {
        @Bean
        public ControllerLogAspect controllerLogAspect() {
            return new ControllerLogAspect();
        }
    }
}
```

> 本项目 `cb-common-demo` 正是采用这种"主配置 + 嵌套条件配置类"结构，servlet / AOP / WebSocket 缺任一依赖都不会导致启动失败。

### 3.4 让用户能覆盖：@ConditionalOnMissingBean 与扩展点

- 默认实现的 `@Bean` 加 `@ConditionalOnMissingBean`，用户自定义同类型 Bean 时自动让位。
- `@Bean` 方法**返回具体类型**（不要只返回接口），因为 Bean 条件评估只能依赖方法签名上的类型信息。
- 把易变逻辑抽成接口 / SPI（如 `TraceIdGenerator`），默认给 `UuidTraceIdGenerator`，用户可实现自己的生成器并注册为 Bean 覆盖。
- 不要在自动配置类里 `@ComponentScan` 扫业务包；starter 自身的组件也用 `@Bean` 显式注册，避免依赖宿主的扫描范围。

### 3.5 自动配置顺序与废弃替换

- 顺序用 `@AutoConfiguration(before/after=...)`、`@AutoConfigureBefore/After`、`@AutoConfigureOrder`；例如 Web 相关配置通常要在 `WebMvcAutoConfiguration` 之后。
- 自动配置类被 `before/after/excludes` 引用时，若要改包名 / 类名，需新增 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.replacements`：

```properties
com.cb.common.old.OldAutoConfiguration=com.cb.common.autoconfigure.NewAutoConfiguration
```

  同时 imports 文件只保留新类。

### 3.6 启动加速：自动配置元数据处理器

在 autoconfigure 模块用 Maven compiler 插件（3.12.0+）加入 `spring-boot-autoconfigure-processor`，它会生成 `META-INF/spring-autoconfigure-metadata.properties`，Spring Boot 启动时据此**预过滤不匹配的自动配置**，减少条件评估开销：

```xml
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
```

---

## 4. 配置属性最佳实践

### 4.1 用 @ConfigurationProperties，而不是 @Value

- 复杂配置一律用 `@ConfigurationProperties(prefix = "cb.common.log")`，配合 `@EnableConfigurationProperties` 或 `@ConfigurationPropertiesScan` 注册。
- 推荐**构造器绑定 + 不可变属性**（record 或 final 字段 + 构造器），线程安全、可测试；可变场景用 getter/setter。
- 嵌套对象用静态内部类 / record 表达，集合用 `List<...>` / `Map<String,...>`。
- 加 `@Validated` + JSR-303 校验（`@NotNull`、`@Min`、`@Pattern`），启动即失败（fail-fast）。

```java
@ConfigurationProperties(prefix = "cb.common.log")
@Validated
public class CbCommonLogProperties {

    /** 总开关。 */
    private boolean enabled = true;

    private Trace trace = new Trace();
    private Http http = new Http();

    public static class Trace {
        /** 透传 / 回写的请求头名。 */
        private String headerName = "X-Trace-Id";
        /** traceId 在 MDC 中的 key。 */
        private String mdcKey = "traceId";
        /** 透传 traceId 的最大长度，超长截断。 */
        @Min(16)
        private int maxLength = 256;
        // getters / setters ...
    }
    // getters / setters ...
}
```

### 4.2 命名与默认值规范

- 配置 key 用 **kebab-case**（`max-length`、`slow-threshold-ms`），Spring 松散绑定会兼容驼峰 / 下划线。
- 前缀必须是自己的命名空间（`cb.common.log`），不要占用 `spring` / `server` / `management`。
- 每个属性都要有**合理默认值**，让"零配置可用"成立；默认值写在字段初始化处。
- 时间用 `Duration`（如 `Duration timeout`）而非 `long`，并在 Javadoc 说明默认单位；布尔用 `boolean`。

### 4.3 配置元数据：让 IDE 自动补全与提示

- 引入 `spring-boot-configuration-processor`（`optional=true`），编译期自动生成 `META-INF/spring-configuration-metadata.json`，IDE 据此提供补全、类型校验、默认值提示。
- 对无法绑定到 `@ConfigurationProperties` 的属性、或要补充描述 / 弃用信息 / 枚举候选值，手写 `META-INF/additional-spring-configuration-metadata.json`，构建时自动合并进主元数据：

```json
{
  "properties": [
    {
      "name": "cb.common.log.trace.header-name",
      "type": "java.lang.String",
      "description": "透传与回写 traceId 使用的 HTTP 请求头名。",
      "defaultValue": "X-Trace-Id"
    }
  ],
  "hints": [
    {
      "name": "cb.common.log.trace.header-name",
      "values": [
        { "value": "X-Trace-Id" },
        { "value": "X-Request-Id" },
        { "value": "X-B3-TraceId" }
      ]
    }
  ]
}
```

- 官方 Javadoc 描述规范：用纯文本（不经过处理直接进 JSON）；不要以 "The"/"A" 开头；布尔以 "Whether"/"Enable" 开头；集合以 "Comma-separated list" 开头；描述里不要写默认值（除非运行时才能确定）；record 的描述写在类级 `@param`。
- 发布前在 IDE 里打开自己的 starter 校验元数据质量（补全、悬停说明、枚举提示）。


---

## 5. 依赖与版本管理最佳实践

### 5.1 依赖边界：optional 与空 starter

- **autoconfigure 模块**：被自动配置的第三方库依赖一律标 `<optional>true</optional>`，宿主没引入时 Spring Boot 自动回退（back off）。
- **starter 模块**：定位是"有主见的依赖视图"，只聚合典型用法必需的依赖，**不要把可选依赖塞进 starter**；它本身是个空 jar，必须直接或间接依赖 `spring-boot-starter` 核心。
- **版本不写死**：Spring 相关版本交给 `spring-boot-dependencies` BOM 管理；内部制品版本交给自己的 `cb-common-dependencies` BOM 统一。
- 测试依赖一律 `<scope>test</scope>`，不传递给宿主。

| 依赖类型 | 作用域 | 是否传递 | 示例 |
|---|---|---|---|
| 核心逻辑（core） | compile | 是 | `cb-common-core` |
| 自动配置所需框架 | optional | 否 | `spring-web`、`spring-websocket`、`aspectjweaver`、`jakarta.servlet-api` |
| 日志门面 | optional | 否 | `slf4j-api`（运行时由宿主 logging starter 提供） |
| 测试框架 | test | 否 | `spring-boot-starter-test`、`spring-boot-webmvc-test` |

> 本项目 demo 实测的三个传递性坑：
> 1. `core` 把 `slf4j-api` 设为 optional 后**不传递**，`starter` 编译期仍需要，必须在 starter 再声明一次 optional；
> 2. SB 4.1 中 `spring-boot-starter-aop` 已移除（停在 `4.0.0-M2`），直接引入受 BOM 管理版本的 `org.aspectj:aspectjweaver`，`spring-aop` 由 `spring-context` 传递；
> 3. SB 4.1 的 Web MVC 测试切片独立为 `spring-boot-webmvc-test`，`@AutoConfigureMockMvc` 包名迁移到 `org.springframework.boot.webmvc.test.autoconfigure`。

### 5.2 版本兼容与双轨策略

- starter 版本遵循 **SemVer**（MAJOR.MINOR.PATCH），并在 README 明确声明与 Spring Boot / JDK 的兼容矩阵。
- 推荐**单基线**：新包直接锁定 `Spring Boot 4.1.x + JDK 21`，避免为已 EOL 的 SB2/3 背负双份测试。
- 若确有老应用（SB2/javax、SB3/jakarta）无法升级，参考 **Archimedes** 的双 starter 模式：`core` 纯逻辑 + `archimedes-spring-boot-2-starter`（2.7/javax）+ `archimedes-spring-boot-3-starter`（3.x/jakarta），各 starter 各自 import 对应 BOM、spring/jakarta 依赖全 optional、boot3 用 `AutoConfiguration.imports`。
- 官方明确：**不建议在同一制品中同时兼容 SB3 与 SB4**（包名与模块重构太大），双轨应走独立模块 / 独立分支 / 独立制品。

| Spring Boot | JDK 最低 | 命名空间 | OSS 支持（2026-12 视角） | cb-common 建议 |
|---|---|---|---|---|
| 2.7.x | 8/17 | javax | 已 EOL | 仅老系统维护，独立 starter |
| 3.5.x | 17 | jakarta | OSS 已止，商业支持延续 | 有存量时走独立 boot3 starter |
| 4.0.x | 17（推荐 21） | jakarta / SB4 模块化 | OSS 2026-12-31 止 | 不建议新包锁定 |
| 4.1.x | 17（推荐 21） | jakarta / 模块化 | 当前主线（最新 4.1.3） | **新包默认基线** |
| 4.2.x | 17（推荐 21） | jakarta / 模块化 | 已发布，OSS 到 2027-12 | 可在 CI 矩阵跟进 |

---

## 6. Bean 设计与扩展点最佳实践

1. **默认实现 + 可覆盖**：每个默认 Bean 加 `@ConditionalOnMissingBean`，用户自定义同类型 Bean 即让位；`@Bean` 方法返回具体类型以便条件评估。
2. **面向接口 / SPI 扩展**：把易变策略抽成接口（如 `TraceIdGenerator`、`TraceIdResolver`、`MaskingStrategy`），默认提供实现，用户可注册自己的 Bean 覆盖。
3. **不要在 starter 里组件扫描**：starter 包名通常与宿主不同，`@ComponentScan` 扫不到也不该扫；所有组件用 `@Bean` 在自动配置类显式注册。
4. **避免静态持有 Spring 状态**：不要用静态字段缓存 `ApplicationContext`、`Environment`、Bean；需要时通过构造器注入。
5. **MDC / 线程上下文必须可回滚**：请求结束用"快照 + 恢复"的 `TraceScope`（记录每个 key 旧值，close 时旧值为 null 则 remove、否则恢复），**禁止 `MDC.clear()`**——那会清掉宿主放入的用户身份、租户等无关键。
6. **用自定义注解 + AOP 做横切扩展**：如 `@LogOperation`、`@RateLimit`，切面只负责通用逻辑，业务差异通过注解属性与 SPI 表达。
7. **用事件解耦副作用**：告警、审计、指标等用 `ApplicationEvent` + `@EventListener`（异步用 `@Async` 或独立线程池），避免在主链路里硬编码通知渠道。

---

## 7. 测试最佳实践

### 7.1 测试金字塔

```mermaid
graph TD
    A["少量端到端集成测试<br/>@SpringBootTest + MockMvc / 随机端口"] --> B["自动配置切片测试<br/>ApplicationContextRunner（主力，快而准）"]
    B --> C["大量纯单元测试<br/>core 逻辑 / 切面 / 工具类（不启 Spring）"]
```

### 7.2 三层测试怎么写

**第一层：纯单元测试（core）**——不启动 Spring，直接 new 对象，覆盖解析、边界、异常、回滚。本项目 `TraceContextManagerTest` 7 个用例即此类。

**第二层：自动配置切片测试（官方首推 `ApplicationContextRunner`）**——不启动完整容器，精准验证"条件装配 / 用户覆盖 / 属性开关 / 缺类降级"：

```java
class CbCommonLogAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CbCommonLogAutoConfiguration.class));

    @Test
    void defaultBeansAreRegistered() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(TraceContextManager.class);
            assertThat(context).hasSingleBean(TraceIdFilter.class);
        });
    }

    @Test
    void userCanOverrideManager() {
        runner.withUserConfiguration(UserConfig.class).run(context ->
                assertThat(context).getBean(TraceContextManager.class)
                        .isSameAs(context.getBean("customManager")));
    }

    @Test
    void disabledByProperty() {
        runner.withPropertyValues("cb.common.log.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(TraceContextManager.class));
    }

    @Test
    void backsOffWhenServletAbsent() {
        runner.withClassLoader(new FilteredClassLoader(jakarta.servlet.Filter.class))
                .run(context -> assertThat(context).doesNotHaveBean(TraceIdFilter.class));
    }

    @Configuration(proxyBeanMethods = false)
    static class UserConfig {
        @Bean
        TraceContextManager customManager() {
            return new TraceContextManager(TraceConfig.builder().build());
        }
    }
}
```

- Web 上下文用 `WebApplicationContextRunner` / `ReactiveWebApplicationContextRunner`；
- 用 `FilteredClassLoader` 模拟"某类不存在"，验证 `@ConditionalOnClass` 降级；
- 用 `ConditionEvaluationReportLoggingListener.forLogLevel(LogLevel.DEBUG)` 打印条件评估报告，排查"为什么没装配"；
- 注意：`ApplicationContextRunner` 在 GraalVM 原生镜像测试中不可用。

**第三层：集成测试**——`@SpringBootTest(webEnvironment = RANDOM_PORT)` 启动完整上下文，验证 Filter 链、AOP 代理、自动配置协同。SB4 起 `@SpringBootTest` **不再自动配置 MockMvc**，必须显式加 `@AutoConfigureMockMvc`，且 SB4.1 需引入 `spring-boot-webmvc-test`、使用新包名 `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`。

### 7.3 自动配置必须覆盖的用例矩阵

| 维度 | 必测场景 |
|---|---|
| 默认装配 | 无任何配置时核心 Bean 与默认值生效 |
| 用户覆盖 | 用户自定义同类型 Bean 后自动配置让位 |
| 属性开关 | `enabled=false`、各子开关、`matchIfMissing` 默认值 |
| 缺类降级 | `FilteredClassLoader` 移除可选依赖后不报错、不装配 |
| 配置绑定 | 松散绑定、嵌套对象、默认值、校验失败 fail-fast |
| 顺序 / 协同 | 与宿主 WebMvc / AOP / 其他 starter 的顺序 |
| 端到端 | HTTP / WS 真实请求下 traceId 与日志行为 |

### 7.4 本项目 demo 的测试结果

`mvn clean test` 全绿：core 7 个 + starter 4 个 + sample 3 个 = **14 个测试，0 失败 0 错误**；并额外用真实启动 + curl / WebSocket 客户端做了端到端验证（详见 demo README）。


---

## 8. 文档、发布与 CI 最佳实践

### 8.1 README 必备章节

1. 一句话简介 + 适用 Spring Boot / JDK 版本；
2. 快速开始（依赖坐标、最小配置、可运行示例）；
3. 配置项表（key、类型、默认值、说明、是否必填）；
4. 核心能力与架构图（Mermaid）；
5. 扩展点 / SPI 说明（如何自定义覆盖）；
6. 兼容矩阵与升级指南；
7. 常见问题 FAQ（含 SB3→SB4 迁移坑）；
8. CHANGELOG 与版本说明；
9. 测试与本地构建命令。

### 8.2 版本与发布

- 遵循 **SemVer**：新增能力 MINOR、破坏性变更 MAJOR、修复 PATCH；starter 与 SB 版本的兼容关系写进 README。
- 内部库发布到团队 Nexus（maven-releases / maven-snapshots 分离）；开源则发布 Maven Central（`central-publishing-maven-plugin` + GPG 签名 + sources/javadoc 包）。
- 每次发布打 Git tag，CHANGELOG 记录破坏性变更与迁移方式；遵循小步提交（一个特性 / 修复一个 commit）。

### 8.3 CI 矩阵与质量门禁

```mermaid
flowchart LR
    PR["Pull Request"] --> Build["mvn verify<br/>编译+单测+集成测试"]
    Build --> Matrix["JDK 21 × SB 4.1/4.2 矩阵"]
    Matrix --> Japicmp["japicmp 二进制兼容性检查"]
    Japicmp --> Dep["依赖漏洞 / 许可证扫描"]
    Dep --> Doc["文档与配置元数据校验"]
    Doc -->|通过| Merge["合并 + 打 tag 发布"]
```

- **多版本矩阵**：JDK（17/21）× Spring Boot（4.1.x / 4.2.x），用 GitHub Actions 或内部流水线；
- **二进制兼容**：`japicmp` 对比上一版本 API，防止无意的破坏性变更；
- **升级自动化**：用 OpenRewrite（`org.openrewrite.java.spring.boot4`）+ Spring Boot properties migrator 做 SB3→SB4 批量迁移；
- **依赖治理**：定期 `mvn versions:display-dependency-updates`、OWASP dependency-check，BOM 统一收敛版本；
- **覆盖率门禁**：核心模块行 / 分支覆盖率阈值（如 80%+），自动配置类用 `ApplicationContextRunner` 保证条件分支覆盖。

---

## 9. 常见反模式清单（对照自查）

| # | 反模式 | 后果 | 正确做法 |
|---|---|---|---|
| 1 | 用 `spring.factories` 注册自动配置类 | SB3 起不生效 | 改用 `AutoConfiguration.imports` |
| 2 | 自动配置类被组件扫描 / 写 `@ComponentScan` | 重复注册、顺序失控 | 只由 imports 加载，需要引入用 `@Import` |
| 3 | starter 强制传递所有依赖、写死版本 | 宿主依赖冲突、无法升级 | 可选依赖 `optional`，版本交给 BOM |
| 4 | 在 `@Bean` 方法签名直接引用可选类 | 缺类时 `NoClassDefFoundError` | 嵌套 `@Configuration` + `@ConditionalOnClass(name=...)` 隔离 |
| 5 | 组合注解里用 `@ConditionalOnClass(Xxx.class)` | 注解元数据解析失败 | 组合注解中改用 `name` 字符串 |
| 6 | `@ConditionalOnMissingBean` 用在普通 `@Configuration` | 评估时机过早、覆盖失效 | 只放在自动配置类 / 自动配置 `@Bean` 上 |
| 7 | 用 `@Value` 绑定复杂配置、无默认值 | 松散绑定失效、启动失败、无提示 | `@ConfigurationProperties` + 默认值 + 校验 |
| 8 | 配置 key 占用 `spring.*`/`server.*` | 与官方冲突、未来被改坏 | 用自有命名空间如 `cb.common.*` |
| 9 | 不生成配置元数据 | IDE 无补全、易写错 key | 引入 `configuration-processor` + 必要时 additional json |
| 10 | 请求结束 `MDC.clear()` | 清掉宿主用户 / 租户上下文 | `TraceScope` 快照回滚 |
| 11 | starter 里塞业务逻辑 / 业务 starter | 公共包腐化、难以复用 | 通用能力与业务域分离（core / starter / CBOL 分层） |
| 12 | 模块命名 `spring-boot-xxx` | 与官方命名冲突 | 用 `<前缀>-spring-boot-starter` |
| 13 | 只测 happy path、不测条件装配 | 缺类 / 开关 / 覆盖场景线上炸 | `ApplicationContextRunner` 覆盖矩阵 |
| 14 | 同一制品同时兼容 SB3 与 SB4 | 包名 / 模块重构导致大量兼容代码 | 独立模块 / 分支 / 制品（参考 Archimedes） |
| 15 | 不写 README、配置表、CHANGELOG | 接入成本高、升级无依据 | 文档与代码同 PR 交付 |
| 16 | 静态工具类持有 Spring Bean / 上下文 | 测试困难、生命周期错误 | 构造器注入、实例化 Bean |
| 17 | starter 里自带 `@SpringBootApplication` | 宿主启动类冲突 | starter 不提供启动类，sample 模块才提供 |

---

## 10. cb-common 落地清单

### 10.1 推荐结构与 demo 映射

| 推荐模块 | 职责 | 本项目 demo 对应 |
|---|---|---|
| `cb-common-dependencies` | BOM，统一 SB 与内部版本 | `cb-common-dependencies` |
| `cb-common-core` | 纯 Java：trace 上下文、SPI、工具 | `cb-common-core`（TraceContextManager/TraceScope） |
| `cb-common-spring-boot` | 自动配置、Properties、Filter/Aspect/WS 适配 | 当前合并在 `cb-common-starter` |
| `cb-common-spring-boot-starter` | 空 starter，依赖聚合 | 当前 `cb-common-starter`（简单场景可合并） |
| `cb-common-sample` | 可运行示例 + 集成测试，不发布 | `cb-common-sample` |

### 10.2 发布前 Checklist

**自动配置**
- [ ] 自动配置类在 `AutoConfiguration.imports` 注册，且不被组件扫描
- [ ] 可选依赖用嵌套配置类 + `@ConditionalOnClass(name=...)` 隔离
- [ ] 默认 Bean 均有 `@ConditionalOnMissingBean`，返回具体类型
- [ ] 顺序注解合理（Web 相关在 `WebMvcAutoConfiguration` 之后）
- [ ] 生成 `spring-autoconfigure-metadata.properties`

**配置属性**
- [ ] 前缀独立（`cb.common.*`），每个属性有默认值与 Javadoc
- [ ] 关键属性加 JSR-303 校验
- [ ] 生成 `spring-configuration-metadata.json`，必要时补 additional json / hints

**依赖**
- [ ] 框架依赖全部 optional，starter 不塞可选依赖
- [ ] 版本由 BOM 管理，无硬编码版本
- [ ] 明确 SB / JDK 兼容矩阵

**测试**
- [ ] core 纯单测覆盖边界与回滚
- [ ] `ApplicationContextRunner` 覆盖默认 / 覆盖 / 开关 / 缺类
- [ ] 至少一个端到端集成测试（SB4 显式 `@AutoConfigureMockMvc`）
- [ ] `mvn clean verify` 全绿，覆盖率达标

**文档与发布**
- [ ] README 含快速开始、配置表、架构图、兼容矩阵、FAQ
- [ ] CHANGELOG、SemVer、Git tag
- [ ] CI 矩阵 + japicmp + 依赖扫描通过
- [ ] 制品发布到 Nexus / Central，sources/javadoc 齐全

### 10.3 与 21 个参考库的对应

- 自动配置 / 双 starter 结构：**Archimedes**、`eap-common-boot4`
- HTTP 日志与脱敏：**zalando-logbook**、`tosan-httpserver-starter`、`mr-box-api-logging`、`XIAOXUsop-desensitize`、`easy-desensitize`
- 链路透传 / MDC：**log-tracing**、`dromara-TLog`、`Redick01-log-helper`、`lzhpo-logging-tracer`、`Nike-wingtips`
- 方法切面 / 审计：**spring-boot-starter-log**、`methodTraceLog`、`log-record`
- 统一返回 / 防护 / 告警：**graceful-response**、`guardian`、`exception-notify`
- 可观测性演进：**blueswen-observability**
- 完整逐库借鉴点见《新增15个GitHub参考库对照说明.md》与《cb-common-starter-参考导读与落地方案.md》。

---

## 11. 参考资料

**官方文档（权威来源）**

1. Spring Boot 4.1《Creating Your Own Auto-configuration》：<https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>
2. Spring 官方博客《Modularizing Spring Boot》(2025-10-28)：<https://spring.io/blog/2025/10/28/modularizing-spring-boot/>
3. Spring Boot《Configuration Metadata》：<https://docs.spring.io/spring-boot/reference/configuration/metadata.html>
4. Spring Boot 4.1《Testing Spring Boot Applications》：<https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html>
5. Spring Boot 4.1 API：`@AutoConfiguration` / `ApplicationContextRunner` / `FilteredClassLoader`（见官方 Javadoc）

**本项目内部资料**

- 《cb-common-starter-参考导读与落地方案.md》
- 《cb-common-springboot升级与多版本兼容方案.md》
- 《cb-common-需求整理与图解.md》
- 《新增15个GitHub参考库对照说明.md》
- `cb-common-demo/README.md`（可运行范例与 SB4.1 实测踩坑）