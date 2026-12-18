# Spring Boot 官方规范：配置元数据注解处理器（归档整理）

> 本文件为官方 Specification「Generating Your Own Metadata by Using the Annotation Processor」的本地归档整理。

## 来源核对

| 项 | 值 |
|---|---|
| 官方标题 | Generating Your Own Metadata by Using the Annotation Processor :: Spring Boot |
| 官方 URL | https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html |
| 对应版本 | 4.1.x（API 链接指向 4.1.3） |
| 抓取日期 | 2026-12-18 |

## 1. 作用

使用 `spring-boot-configuration-processor` jar，可从标注了 `@ConfigurationProperties` 的项轻松生成自己的配置元数据文件。该 jar 内含一个 Java 注解处理器，在项目编译期被调用。

- 生成产物：`META-INF/spring-configuration-metadata.json`（供 IDE 配置补全、文档提示、校验）。
- 处理器同时拾取标注 `@ConfigurationProperties` 的类与方法，以及标注 `@ConfigurationPropertiesSource` 的类。
- 被这两个注解 meta-annotated 的自定义注解**不被支持**。

## 2. 配置注解处理器

Maven（compiler 插件 3.12.0 或更高），把 `spring-boot-configuration-processor` 加入注解处理器路径：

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
                            <artifactId>spring-boot-configuration-processor</artifactId>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

Gradle：

```groovy
dependencies {
    annotationProcessor "org.springframework.boot:spring-boot-configuration-processor"
}
```

若使用 `additional-spring-configuration-metadata.json`，`compileJava` 任务应依赖 `processResources` 任务，保证附加元数据在处理器运行时可用。

### 2.1 与 Lombok / AspectJ 的顺序

- **Lombok**：若项目使用 Lombok，需确保 Lombok 注解处理器在 `spring-boot-configuration-processor` **之前**运行。Maven 下用 compiler 插件的 `annotationProcessors` 属性按所需顺序列出处理器；Gradle 在 `annotationProcessor` 配置中按顺序声明依赖。
- **AspectJ**：需确保注解处理器只运行一次。可用 `maven-apt-plugin` 显式配置、仅在该处加入处理器；或让 AspectJ 插件运行全部处理，在 `maven-compiler-plugin` 中关闭注解处理：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <proc>none</proc>
    </configuration>
</plugin>
```

## 3. 自动元数据生成

示例：

```java
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("my.server")
public class MyServerProperties {

    /** Name of the server. */
    private String name;

    /** IP address to listen to. */
    private String ip = "127.0.0.1";

    /** Port to listener to. */
    private int port = 9797;

    // getters/setters ...
}
```

暴露三个属性：`my.server.name` 无默认值；`my.server.ip`、`my.server.port` 默认分别为 `"127.0.0.1"`、`9797`。字段上的 Javadoc 用于填充 `description` 属性（如 `my.server.ip` 的描述为 "IP address to listen to."）。

### 3.1 元数据来源规则

- `description` 仅当类型以源码形式参与编译时才可填充；类型来自依赖的已编译类时无法填充，此时需「source the metadata」或提供手动条目。
- 字段 Javadoc 只使用纯文本（写入 JSON 前不处理 Javadoc）。
- record 类：record 组件描述通过类级 Javadoc `@param` 标签提供。
- 默认值只能从源码模型启发式提取；类型来自依赖已编译类时无法提取；默认值必须静态提供，不能引用另一个类中定义的常量；处理器无法自动探测集合的默认值。
- 处理器支持 Lombok 的 `@Data`、`@Value`、`@Getter`、`@Setter`。
- 单参数化构造器：每个构造器参数生成一个属性（除非构造器标注 `@Autowired`）；显式标注 `@ConstructorBinding` 的构造器按其参数生成；否则通过标准 getter/setter 发现属性，集合与 Map 类型做特殊处理（即使只有 getter 也可探测）。

### 3.2 集合默认值需手动补齐

示例中 `addresses`、`containerType` 的默认值无法自动探测，需在模块手动元数据中补充：

```json
{"properties": [
    { "name": "my.messaging.addresses", "defaultValue": ["a", "b"] },
    { "name": "my.messaging.container-type", "defaultValue": "simple" }
]}
```

为已存在属性补充附加元数据时，只有 `name` 是必需的。

## 4. 嵌套属性

处理器自动把内部类视为嵌套属性。也可用 `@NestedConfigurationProperty` 标注字段或 getter 方法，指示普通（非内部）类按嵌套处理。对集合与 Map 无此效果——它们被自动识别，各自生成单个元数据属性。

## 5. 跨模块类型（Configuration Properties Source）

若 `@ConfigurationProperties` 标注类型使用了位于另一模块的类型，部分元数据元素无法自动发现。处理方式：在包含该 `Host` 类型的模块加入注解处理器，并用 `@ConfigurationPropertiesSource` 标注：

```java
import org.springframework.boot.context.properties.ConfigurationPropertiesSource;

@ConfigurationPropertiesSource
public class Host {

    /** IP address to listen to. */
    private String ip = "127.0.0.1";

    /** Port to listen to. */
    private int port = 9797;

    // getters/setters ...
}
```

这会在 `META-INF/spring/configuration-metadata/com.example.Host.json` 生成 `Host` 的元数据，处理器处理该类型时自动复用。也可标注跨模块父类。若需复用无法控制的类型元数据，按上述文件名模式创建文件，只要出现在 classpath 上即会被使用。

## 6. 附加元数据（Additional Metadata）

配置文件处理相当灵活：可能存在未绑定到 `@ConfigurationProperties` Bean 的属性；也可能需要调整已有键的某些属性或直接忽略该键。为此，处理器会自动把 `META-INF/additional-spring-configuration-metadata.json` 中的条目合并进主元数据文件。

- 也可为类型手工编写自定义元数据，路径模式：`META-INF/spring/configuration/metadata/com.example.SomeType.json`。
- 引用已自动探测到的属性时：若指定了 description / defaultValue / deprecation 信息，将被覆盖；若手动属性声明在当前模块未识别到，则作为新属性加入。
- `ignored.properties` 段中的条目会从生成的 `spring-configuration-metadata.json` 的 `properties` 段移除。
- 附加属性文件是可选的；没有附加属性时不要添加该文件。

## 7. 两个处理器的分工（对照官方两篇文档）

| 处理器 | 产物 | 作用 |
|---|---|---|
| `spring-boot-configuration-processor` | `META-INF/spring-configuration-metadata.json` | 从 `@ConfigurationProperties` 生成配置键元数据，IDE 补全/文档/校验 |
| `spring-boot-autoconfigure-processor` | `META-INF/spring-autoconfigure-metadata.properties` | 收集自动配置上的条件，启动期主动过滤不匹配的自动配置，缩短启动时间 |

## 参考链接

- 配置元数据规范总览：https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/index.html
- 元数据格式：https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/format.html
- 手动提示：https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/manual-hints.html
