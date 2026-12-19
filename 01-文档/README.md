# 文档总索引

> 本目录按主题归类存放项目沉淀文档。原始资料、源码克隆与实证产物见同级 `02-参考资料/`。
> 归类日期：2026-12-18。

## 目录结构

```
01-文档/
├── 01-cb-common项目方案/      # 本项目需求、设计、审查、发布、升级
├── 02-Starter开发规范/        # 自定义 Starter / 自动配置的官方规范与最佳实践
├── 03-参考库调研/            # GitHub 优秀 Starter / 组件调研清单与对照
├── 04-技术专题学习/          # 单一技术专题的系统入门到落地
└── README.md                  # 本索引
```

## 01 · cb-common 项目方案

围绕本项目公共基础包 `cb-common` 的需求、落地、审查、发布与升级。

| 文档 | 一句话摘要 | 对应参考资料 |
|---|---|---|
| [cb-common基座架构方案-官方依据与选型对比.md](01-cb-common项目方案/cb-common基座架构方案-官方依据与选型对比.md) | 基座总体架构：官方依据、五种候选路线对比、推荐单基线分层方案，含兼容/回滚/验证设计与分阶段路线 | `02-参考资料/02-spring-boot-starter/` |
| [cb-common目录结构与命名最佳实践对照.md](01-cb-common项目方案/cb-common目录结构与命名最佳实践对照.md) | 目录/模块/坐标/包结构对照最佳实践：已符合项、已整改项、待决策的可选优化与不建议改动项 | — |
| [cb-common-需求整理与图解.md](01-cb-common项目方案/cb-common-需求整理与图解.md) | 把需求截图、对话与技术方案归并成一份需求基线 + 全景图解，便于评审对齐 | `02-参考资料/01-github参考/` |
| [cb-common-starter-参考导读与落地方案.md](01-cb-common项目方案/cb-common-starter-参考导读与落地方案.md) | 第一批参考代码导读与第一步落地（v2，含 eap 深挖、操作日志、WebSocket 官方机制） | `02-参考资料/01-github参考/` |
| [cb-common-starter-代码审查与优化建议.md](01-cb-common项目方案/cb-common-starter-代码审查与优化建议.md) | 全量源码 / POM / 测试 / 依赖树静态审查，按 P0 / P1 / P2 分阶段给出收敛建议 | — |
| [cb-common打包发布与引用指南.md](01-cb-common项目方案/cb-common打包发布与引用指南.md) | 本地 `mvn install`、Nexus `deploy`、坐标外部引用，附实测通过的消费者 demo | — |
| [cb-common-springboot升级与多版本兼容方案.md](01-cb-common项目方案/cb-common-springboot升级与多版本兼容方案.md) | common 包跟随 Spring Boot 升级、下游应用不炸、多版本共存可控的方案 | `02-参考资料/01-github参考/` |
| [cb-common-SpringBoot升级专用Starter方案对比.md](01-cb-common项目方案/cb-common-SpringBoot升级专用Starter方案对比.md) | 回答“能否专门写一个 Starter 做 Spring Boot 版本升级”：Maven 机制、A–F 六类方案对比、反模式与选型建议 | — |
| [cb-common-SpringBoot版本基座实施方案.md](01-cb-common项目方案/cb-common-SpringBoot版本基座实施方案.md) | 推荐组合的落地设计：版本基座父 POM（BOM import + 插件管理）+ Enforcer 守门 + starter 运行时版本守卫，含代码骨架、测试、风险与验收清单 | — |

## 02 · Starter 开发规范

开发自定义 Spring Boot Starter / 自动配置的官方规范与工程实践。

| 文档 | 一句话摘要 | 对应参考资料 |
|---|---|---|
| [Spring-Boot-Starter最佳实践.md](02-Starter开发规范/Spring-Boot-Starter最佳实践.md) | SB3 / SB4 通用、重点 SB 4.1 的最佳实践；综合官方文档、官方博客、本项目实测与参考库实证 | — |
| [Spring-Boot-Starter官方指引解读与cb-common落地对照.md](02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md) | 官方 4.1 指引逐条解读 + 最小骨架模板 + 与 cb-common 16 项逐条对照 + 落地检查清单 | `02-参考资料/02-spring-boot-starter/` |

## 03 · 参考库调研

GitHub 上优秀 Starter / 相关组件的调研清单与对照，服务于本项目设计借鉴。

| 文档 | 一句话摘要 | 对应参考资料 |
|---|---|---|
| [starter-50-参考库清单与详解.md](03-参考库调研/starter-50-参考库清单与详解.md) | 50 个优秀 Spring Boot Starter / 组件调研清单，含分类、元数据与借鉴点 | `02-参考资料/03-starter-50/`（仅本地，已 gitignore） |
| [新增15个GitHub参考库对照说明.md](03-参考库调研/新增15个GitHub参考库对照说明.md) | 第二批新增 15 个（累计 21 个）参考库对照说明，源码离线落盘 | `02-参考资料/01-github参考/` |

## 04 · 技术专题学习

单一技术专题的系统入门到落地文档。

| 文档 | 一句话摘要 | 对应参考资料 |
|---|---|---|
| [WireMock从零开始学习指南.md](04-技术专题学习/WireMock从零开始学习指南.md) | WireMock 入门到落地：Stub、请求匹配、验证、有状态场景、故障注入、模板、代理录制、扩展、Spring Boot 集成，20+ 张 Mermaid 图 | `02-参考资料/04-wiremock/` |

## 建议阅读顺序

1. **需求与定位**：`01/cb-common-需求整理与图解` → `01/cb-common-starter-参考导读与落地方案`
2. **规范与实践**：`02/Spring-Boot-Starter最佳实践` → `02/官方指引解读与落地对照`
3. **对照与改进**：`01/代码审查与优化建议` → `01/打包发布与引用指南` → `01/升级与多版本兼容方案` → `01/升级专用Starter方案对比` → `01/版本基座实施方案`
4. **借鉴素材**：`03/` 两篇调研按需查阅
5. **专题技能**：`04/WireMock` 按需要阅读

## 跨区导航

本目录之外的相关入口（路径相对项目根目录）：

| 位置 | 入口 | 说明 |
|---|---|---|
| 代码工程 | [`../cb-common-two-projects/README.md`](../cb-common-two-projects/README.md) | 双工程总览、坐标、构建/发布/引用时序 |
| 发布工程 | [`../cb-common-two-projects/cb-common/README.md`](../cb-common-two-projects/cb-common/README.md) | 模块坐标、能力清单、配置项、SB4.1 兼容点 |
| 引用 Demo | [`../cb-common-two-projects/cb-common-demo/README.md`](../cb-common-two-projects/cb-common-demo/README.md) | 接入 POM、运行方式、接口与测试 |
| 单模块版 | [`../cb-common-two-projects/cb-common-starter-single/README.md`](../cb-common-two-projects/cb-common-starter-single/README.md) | 多模块合并版坐标与取舍 |
| 参考资料 | [`../02-参考资料/02-spring-boot-starter/README-资料说明.md`](../02-参考资料/02-spring-boot-starter/README-资料说明.md) | 官方 Starter 指引归档与实证 |
| 参考资料 | [`../02-参考资料/04-wiremock/README-资料说明.md`](../02-参考资料/04-wiremock/README-资料说明.md) | WireMock 源码与资料索引 |
| 项目总览 | [`../README.md`](../README.md) | 顶层分区、制品坐标、基线与提交策略 |
| 独立支线 | [`../03-A2A协议/README.md`](../03-A2A协议/README.md) | A2A 协议学习包（与基座无关） |

## 说明

- 文档内引用的 `02-参考资料/...` 路径均相对项目根目录；第三方源码克隆体量较大的目录（如 `03-starter-50/`）仅本地留存，已在根 `.gitignore` 排除，不提交 GitHub。
- 若新增文档，请按主题放入对应子目录，并在本索引表格中登记一行。
