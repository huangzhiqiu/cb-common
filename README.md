# 项目基础包建设

> 团队公共基座 `cb-common` 的工程、方案文档、调研资料与专题学习包。
> 主线目标：一个能持续跟随 Spring Boot 升级的公共基础包，新项目直接引用、旧项目可平滑改造。

## 1. 顶层分区

| 目录 | 角色 | 入口说明 | 状态 |
|---|---|---|---|
| [`06-coding/cb-common-two-projects/`](06-coding/cb-common-two-projects/) | **正式代码工程**：发布工程 + 独立引用 Demo + 单模块版 | [双工程总览 README](06-coding/cb-common-two-projects/README.md) | 主线 |
| [`06-coding/cb-common-parent-projects/`](06-coding/cb-common-parent-projects/) | **独立支线**：parent 方式的版本基座 common 包（`cb-common-starter`，pom 打包，只管 Spring Boot 与常用 common 包版本）+ 引用方 `cb-common-demo` | [版本基座总览 README](06-coding/cb-common-parent-projects/README.md) | 已跑通（4 个测试通过） |
| [`01-文档/`](01-文档/) | 沉淀文档：项目方案、Starter 规范、参考库调研、专题学习 | [文档总索引 README](01-文档/README.md) | 已按主题归类 |
| [`02-参考资料/`](02-参考资料/) | 第三方源码克隆、官方文档归档、调研台账（备查用） | 见 §4 分区说明 | 源码克隆仅本地留存 |
| [`03-A2A协议/`](03-A2A协议/) | **独立支线**：A2A 协议学习资料包（规范 / 教程 / 三个可运行 Demo） | [A2A 资料包 README](03-A2A协议/README.md) | 与 cb-common 基座无关 |
| [`04-OpenAPI/`](04-OpenAPI/) | **独立支线**：OpenAPI 3.x 学习包（入门/规范/集成/最佳实践/工具链 + 手写契约 + Spring Boot 可运行 Demo） | [OpenAPI 资料包 README](04-OpenAPI/README.md) | 与 cb-common 基座无关 |
| [`99-bak/`](99-bak/) | **历史归档**：早期已被取代的过程版本工程，保留备查 | [归档说明](99-bak/README.md) | 勿用于新开发 |

## 2. 主线工程速览

工程位于 [`06-coding/cb-common-two-projects/`](06-coding/cb-common-two-projects/)，由两个完全独立的 Java Project 组成，仅通过 Maven 坐标耦合：

- **发布工程 `cb-common/`**：父聚合 POM + BOM + core + starter，构建并发布主制品；
- **引用 Demo `cb-common-demo/`**：独立 Spring Boot 应用，只从本地仓库 / Nexus 解析 starter 坐标；
- **单模块版 `cb-common-starter-single/`**：把多模块合并为一个 jar，便于快速接入与对比。

### 2.1 制品坐标（`1.0.0-SNAPSHOT`）

| 制品 | 坐标 | 作用 |
|---|---|---|
| 父 POM | `com.cb:cb-common-starter-parent` | 聚合 BOM/core/starter，统一版本、插件与 Nexus 发布 |
| BOM | `com.cb:cb-common-dependencies` | 独立 BOM，import `spring-boot-dependencies`，管理内部版本 |
| 核心 | `com.cb:cb-common-core` | 纯 Java trace 内核，零容器依赖，可独立复用 |
| **Starter** | `com.cb:cb-common-starter` | 自动装配：traceId、HTTP/Service/WebSocket 日志切面（主制品） |
| 单模块版 | `com.cb:cb-common-starter-single` | 多模块合并版，与多模块版并存对比 |
| Demo 应用 | `com.cb:cb-common-demo` | 引用方示例，不发布 Nexus |

### 2.2 环境基线

- JDK 21（Amazon Corretto 21.0.12 验证）
- Spring Boot 4.1.3 / Spring Framework 7 / Tomcat 11 / Jakarta EE 11
- Lombok 1.18.48（仅 starter 模块，`provided` + `optional`，不进产物、不向下游传递）

### 2.3 工程内 README

| README | 内容 |
|---|---|
| [`06-coding/cb-common-two-projects/README.md`](06-coding/cb-common-two-projects/README.md) | 双工程总览、目录结构、依赖边界、构建/发布/引用时序、坐标对照、FAQ |
| [`06-coding/cb-common-two-projects/cb-common/README.md`](06-coding/cb-common-two-projects/cb-common/README.md) | 发布工程：模块坐标、包结构、能力清单、配置项、SB4.1 兼容点 |
| [`06-coding/cb-common-two-projects/cb-common-demo/README.md`](06-coding/cb-common-two-projects/cb-common-demo/README.md) | 引用方 Demo：接入 POM、运行方式、接口清单、自动化测试 |
| [`06-coding/cb-common-two-projects/cb-common-starter-single/README.md`](06-coding/cb-common-two-projects/cb-common-starter-single/README.md) | 单模块版坐标、与多模块版结构映射、取舍说明 |

## 3. 文档体系

`01-文档/` 已按主题分为四类，详见 [`01-文档/README.md`](01-文档/README.md)：

| 分类 | 内容 |
|---|---|
| `01-cb-common项目方案/` | 需求图解、导读落地、代码审查、打包发布、升级兼容、升级专用 Starter 方案对比、版本基座实施方案、基座架构选型 |
| `02-Starter开发规范/` | Starter 最佳实践、官方指引解读与落地对照 |
| `03-参考库调研/` | 50 个优秀 Starter 清单详解、第二批 15 个参考库对照 |
| `04-技术专题学习/` | WireMock 从零开始学习指南（含 Mermaid 图解与实测记录） |

## 4. 参考资料

| 分区 | 内容 | 提交策略 |
|---|---|---|
| [`02-参考资料/01-github参考/`](02-参考资料/01-github参考/) | 21 个公开参考库克隆 + 离线 zip（`_zips/`、`_extract/`） | 精炼文档入库；源码克隆按需留存 |
| [`02-参考资料/03-starter-50/`](02-参考资料/03-starter-50/) | 50 个 Starter 参考库克隆（约 910MB / 6.3 万文件） | **已在 `.gitignore` 排除，仅本地留存**；清单见 `01-文档/03-参考库调研/` |
| [`02-参考资料/02-spring-boot-starter/`](02-参考资料/02-spring-boot-starter/) | 官方 Starter 指引 / 元数据规范归档 + 4.1.3 实证 imports 范例 + acme 最小骨架与消费示例 | [资料说明 README](02-参考资料/02-spring-boot-starter/README-资料说明.md) |
| [`02-参考资料/05-spring-boot-upgrade/`](02-参考资料/05-spring-boot-upgrade/) | Spring Boot 版本升级示例：版本基座父 POM（Enforcer 守门）+ 版本守卫 starter + 独立 demo（parent 方式） | [资料说明 README](02-参考资料/05-spring-boot-upgrade/README-资料说明.md) |
| [`02-参考资料/06-spring-boot-version-refs/`](02-参考资料/06-spring-boot-version-refs/) | Spring Boot 版本管理参考项目：官方 BOM、yudao / eap / opensabre / pig 等 12 个 BOM 与自研 Starter 仓库的源码克隆（约 289MB），含逐项对照说明 | **已在 `.gitignore` 排除，仅本地留存**；清单与对照顺序见 [README](02-参考资料/06-spring-boot-version-refs/README.md) |
| [`02-参考资料/04-wiremock/`](02-参考资料/04-wiremock/) | WireMock 官方源码浅克隆 + 资料说明 | [资料说明 README](02-参考资料/04-wiremock/README-资料说明.md)；源码目录 `wiremock/wiremock/` 仅本地留存 |
| [`02-参考资料/07-openapi/`](02-参考资料/07-openapi/) | OpenAPI 参考仓库克隆区：Top5 中 4 个已浅克隆（springdoc demos / 规范 / springdoc 本体 / Stripe 契约，约 460MB），`openapi-directory` 因网络低速待重试；其余 12 个以介绍+克隆命令保留 | **`repos/`、`clone-logs/` 已在 `.gitignore` 排除，仅本地留存**；清单、续克隆与重试见 [README](02-参考资料/07-openapi/README.md) |

## 5. 其他支线与归档

- **A2A 协议**：独立技术调研支线（Agent2Agent 开放标准），含规范全文、入门教程、三个可运行 Demo，与 cb-common 基座无关；入口 [`03-A2A协议/README.md`](03-A2A协议/README.md)。
- **OpenAPI 学习包**：独立技术调研支线（OpenAPI 3.x 接口契约与 springdoc 落地），含入门/规范/集成/最佳实践/工具链文档、手写 OAS 3.1 契约与 JDK21 + Boot 4.1 + springdoc 3.1 可运行 Demo（9 个测试通过、可导出契约），与 cb-common 基座无关；入口 [`04-OpenAPI/README.md`](04-OpenAPI/README.md)。
- **parent 方式版本基座**：位于 [`06-coding/cb-common-parent-projects/`](06-coding/cb-common-parent-projects/)，与 `06-coding/cb-common-two-projects/` 并行、互不依赖。`cb-common-starter`（`com.cb.parent:cb-common-starter`，`packaging=pom`）只做版本管理（Spring Boot 4.1.4 + 7 个 common 包 + 插件管理 + Enforcer 白名单），`cb-common-demo` 通过 `<parent>` 继承、依赖不写版本，`GET /api/version` 对照声明与实际解析版本；总览见 [`06-coding/cb-common-parent-projects/README.md`](06-coding/cb-common-parent-projects/README.md)。
- **`99-bak/` 历史归档**：早期单 reactor 聚合工程与临时消费者 Demo，已被 `06-coding/cb-common-two-projects/` 取代，仅保留备查；详见 [`99-bak/README.md`](99-bak/README.md)，请勿用于新开发。

## 6. 提交与忽略规则

- 忽略 Maven 构建产物 `target/`、`*.class`；嵌套 `.git.bak/`；`02-参考资料/03-starter-50/`、`02-参考资料/06-spring-boot-version-refs/` 等第三方克隆（见根 `.gitignore`）。
- 第三方源码克隆默认不入库；精炼后的 Markdown 方案 / 调研文档按需要单独提交。
- 提交时只精确 `git add` 目标文档，避免把源码克隆、构建产物或 `99-bak/` 备份推入仓库历史。
