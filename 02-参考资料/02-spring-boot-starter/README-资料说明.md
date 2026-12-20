# Spring Boot Starter 官方指引 — 参考资料说明

## 1. 这份资料是什么

围绕「如何开发自己的 Spring Boot Starter / 自动配置」，从 Spring Boot **官方文档**抓取并归档的原始指引与规范，供本地查阅与对照。中文解读、流程图、与本项目 `cb-common` 的落地对照，见主文档：

- `01-文档/02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md`

## 2. 来源与版本核对

| 项 | 值 |
|---|---|
| 官方主指引 | https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html |
| 配置元数据规范 | https://docs.spring.io/spring-boot/4.1/specification/configuration-metadata/annotation-processor.html |
| 官方源码（v4.1.3） | https://github.com/spring-projects/spring-boot/tree/v4.1.3/core/spring-boot-autoconfigure |
| 锁定版本 | Spring Boot 4.1.3 / Spring Framework 7 / JDK 21（与项目基线一致） |
| 抓取日期 | 2026-12-18 |
| 最新稳定版 | 官方页面标注 4.2.0；本资料按项目基线锁定 4.1.x |

## 3. 文件清单

| 文件 | 内容 | 性质 |
|---|---|---|
| `官方指引-Creating-Your-Own-Auto-configuration.md` | 官方主指引归档：自动配置原理、候选定位、条件注解、测试、Starter 拆分/命名/配置键/模块职责，含官方代码示例 | 官方公开文档整理 |
| `官方配置元数据处理器-annotation-processor.md` | 官方规范归档：`spring-boot-configuration-processor` 生成配置元数据的规则、Lombok/AspectJ 顺序、跨模块类型、附加元数据 | 官方公开文档整理 |
| `官方-AutoConfiguration.imports-范例-4.1.3.txt` | 从本地 `.m2` 的 `spring-boot-autoconfigure-4.1.3.jar` 解包提取的真实自动配置登记文件（12 条基础上下文自动配置） | 官方产物实证 |
| `acme-spring-boot-starter-parent/` | 按解读文档 **§3** 骨架落盘的**可运行 Maven 项目**：父 POM + `acme-spring-boot` 自动配置模块 + 空聚合 `acme-spring-boot-starter`，含 5 个 `ApplicationContextRunner` 切片测试与中文 README；`mvn clean install` 已实测通过（SB 4.1.3 / JDK 21） | 可运行示例（本地新建） |
| `acme-demo/` | 引用上述 starter 的**独立消费工程**（独立 parent、不继承 starter 父 POM，仅以 GAV 引用本地仓库制品）：Web 端点 + `application.yml` 覆盖配置 + 2 个端到端测试；`mvn clean package` 与 `java -jar` 实测通过（端口 8081） | 消费端示例（本地新建） |

> 版本升级专用示例（版本基座父 POM + 版本守卫 starter + 独立 demo）已单独移到 [`../05-spring-boot-upgrade/`](../05-spring-boot-upgrade/README-资料说明.md)，与 acme 官方骨架教学工程分开。

## 4. 官方 jar 内关键文件（4.1.3 实证）

解包 `spring-boot-autoconfigure-4.1.3.jar` 后 `META-INF/` 下与本主题相关的文件：

| 文件 | 生成方 | 用途 |
|---|---|---|
| `spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 手工维护 | 登记自动配置类，每行一个全限定名 |
| `spring-autoconfigure-metadata.properties` | `spring-boot-autoconfigure-processor` | 条件预过滤元数据，启动期跳过不匹配的自动配置 |
| `spring-configuration-metadata.json` | `spring-boot-configuration-processor` | 配置键 IDE 补全/文档/校验元数据 |
| `additional-spring-configuration-metadata.json` | 手工补充并合并 | 覆盖或补充已有属性的描述、默认值、废弃信息 |
| `spring.factories` | 框架内部 SPI | 4.1 已不再承载自动配置注册；仅保留 initializer/listener/filter/failure analyzer 等 SPI |

## 5. 版本演进注意（易踩坑）

- **2.x**：自动配置通过 `META-INF/spring.factories` 的 `org.springframework.boot.autoconfigure.EnableAutoConfiguration` 键注册。
- **2.7 起 / 3.x / 4.x**：改为 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，一行一个全限定类名；`spring.factories` 不再用于自动配置。
- 本项目基线为 4.1.3，**只使用 imports 文件**，不要再写 `spring.factories` 的 `EnableAutoConfiguration` 注册。

## 6. 提交策略

- 本目录为官方公开文档整理 + 本地 jar 实证产物，文本类 Markdown 可随仓库提交；`官方-*.txt` 为官方产物摘录，体量很小，可一并留存。
- `acme-spring-boot-starter-parent/`（starter 二分骨架）与 `acme-demo/`（独立消费工程）均为本地新建的可运行示例源码（纯文本），可随仓库提交；两者的 `target/`、`*.log` 均已被各自 `.gitignore` 与根 `.gitignore` 忽略，无需提交。
- 版本升级示例（`upgrade-*`）已移至 [`../05-spring-boot-upgrade/`](../05-spring-boot-upgrade/README-资料说明.md)，提交策略见该目录说明。
- 本主题未克隆 Spring Boot 整仓源码；如需浏览官方自动配置源码，按上方 GitHub 链接在线查看，或另行浅克隆到本目录并在 `.gitignore` 中排除。
