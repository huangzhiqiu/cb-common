# cb-common 目录结构与命名最佳实践对照

> 对照 Maven 多模块工程规范与 Spring Boot Starter 官方约定，审查 `cb-common-two-projects/` 的目录、模块、坐标与包结构；区分「已符合」「本轮已整改」「可选优化（需决策）」「不建议改动」。
> 审查日期：2026-12-18；基线：SB 4.1.3 / JDK 21。
> 配套文档：[代码审查与优化建议](cb-common-starter-代码审查与优化建议.md)、[基座架构方案](cb-common基座架构方案-官方依据与选型对比.md)、[官方指引落地对照](../02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md)。

## 1. 评估结论

工程骨架**整体符合** Maven 多模块与 Spring Boot Starter 最佳实践：分层清晰、容器依赖隔离、BOM 不循环、自动配置注册规范、starter 不被打成 fat jar。本轮已整改一处工程卫生问题（根 `.gitignore` 与模块规则对齐）。其余为**可选优化或历史遗留**，其中包名上提、目录名对齐属跨模块/公共契约变更，需决策后再动，不宜在一期擅自修改。

## 2. 现状快照

```text
cb-common-two-projects/
├── README.md                          # 双工程总览
├── verify-demo.ps1                    # 端到端验证脚本
├── cb-common/                         # Project 1：发布工程（父聚合 POM）
│   ├── pom.xml                        # 父坐标 com.cb:cb-common-starter-parent:1.0.0-SNAPSHOT
│   ├── settings.xml / settings-nexus.xml
│   ├── cb-common-dependencies/        # 独立 BOM：com.cb:cb-common-dependencies
│   ├── cb-common-core/                # 纯 Java 内核：com.cb.common.log.core（5 主类）
│   └── cb-common-starter/              # 自动装配：com.cb.common.log.*（10 主类）
├── cb-common-demo/                    # Project 2：独立引用应用（parent=SB parent）
└── cb-common-starter-single/         # 单模块对比版：com.cb:cb-common-starter-single
```

| 制品 | 坐标 | 角色 |
|---|---|---|
| 父 POM | `com.cb:cb-common-starter-parent` | 聚合 BOM/core/starter，统一版本与发布 |
| BOM | `com.cb:cb-common-dependencies` | 独立 BOM，import `spring-boot-dependencies`，管内部制品版本 |
| 核心 | `com.cb:cb-common-core` | 纯 Java trace 内核 |
| Starter | `com.cb:cb-common-starter` | 自动装配主制品 |
| 单模块版 | `com.cb:cb-common-starter-single` | 合并对比版 |
| Demo | `com.cb:cb-common-demo` | 引用方示例，不发布 |

## 3. 已符合最佳实践的项（保持现状）

| # | 维度 | 现状证据 | 判定 |
|---|---|---|---|
| 1 | 父 POM 聚合模块 | 父 POM `<modules>` 含 dependencies / core / starter | ✅ |
| 2 | BOM 不循环 | `cb-common-dependencies` 独立 pom，不继承业务父 POM，只 import SB BOM 与内部版本 | ✅ |
| 3 | core 容器隔离 | core 仅依赖 `slf4j-api` + JDK，无 servlet / spring-web / AOP 导入 | ✅ |
| 4 | 容器依赖 optional | starter 的 autoconfigure / aspectjweaver / spring-web / servlet-api / websocket / messaging 全部 `optional` | ✅ |
| 5 | 自动配置注册 | `META-INF/spring/...AutoConfiguration.imports` 登记，未用 `spring.factories` 注册 | ✅ |
| 6 | 配置命名空间 | 前缀 `cb.common.log`，未占用 `spring`/`server`/`management` | ✅ |
| 7 | starter 不打 fat jar | 未配置 `spring-boot-maven-plugin` repackage，产物为普通瘦 jar | ✅ |
| 8 | 可选能力隔离 | servlet/AOP/WS 能力拆嵌套 `@Configuration` + `@ConditionalOnClass(name=...)` | ✅ |
| 9 | 引用方独立 | demo 直接继承 SB parent，仅坐标依赖 starter，不继承内部父 POM、无 reactor 耦合 | ✅ |
| 10 | 模块级忽略规则 | 各模块 `.gitignore` 已忽略 `target/`、`.idea/`、`*.iml`、`*.log` | ✅ |
| 11 | 测试作用域隔离 | 测试 starter / web / websocket / webmvc-test 均为 `test` 作用域，不传递 | ✅ |
| 12 | 编译期工具不传递 | Lombok、两个 annotation-processor 均 `provided/optional`，不进产物 | ✅ |

## 4. 本轮已整改

### 4.1 根 `.gitignore` 与模块规则对齐

**问题**：根 `.gitignore` 把 `.idea/`、`*.iml`、`*.log`、`.vscode/`、系统临时文件规则注释保留，与模块级 `.gitignore` 不一致；根目录若散落 IDE 文件/日志会漏网。

**整改**：补齐与模块一致的忽略规则——`target/`、`*.class`、`*.iml/ipr/iws`、`.idea/`、`.vscode/`、`*.log`、`logs/`、系统文件、`HELP.md`；保留 `.git.bak/` 与 `02-参考资料/03-starter-50/` 忽略规则。

**验证**：`git check-ignore` 确认 `.idea/workspace.xml`、`.idea/compiler.xml`、`*.log`、`target/classes/*.class`、`*.iml` 六类全部命中忽略。

> 工程磁盘上已有的 7 个历史构建/运行日志（`build-*.log`、`run.out/err.log`）与 `.idea/` 目录保留在本地备查，已被忽略、不会入库；未删除任何文件。

## 5. 可选优化项（需决策，未擅自修改）

### P1 · core 包名上提（跨模块 / 公共契约变更）

| 项 | 内容 |
|---|---|
| 现状 | core 位于 `com.cb.common.log.core`，被挂在 `log` 能力包下 |
| 最佳实践 | 跨能力复用的内核应在能力包之上：`com.cb.common.core`；二期限流/幂等等能力平行用 `com.cb.common.<feature>.*` |
| 影响面 | 29 个文件引用 `com.cb.common.log.core`：core 5 主类 + 1 测试、starter 主源码 5 + 测试 2、single 全套 12、demo 2、4 个 README |
| 代价 | 移动目录 + 改 `package`/`import`/测试包名/文档路径；属于**公共 API 包路径破坏性变更（MAJOR）**，已发布制品需考虑兼容 |
| 触发条件 | 二期新增非日志能力、或对外稳定发布前 |
| 建议 | 一期仅日志能力时可暂缓；上提时连同 demo 引用与 single 版同步调整，先发版本说明 |

### P2 · 补齐 Maven Wrapper（可选增强）

| 项 | 内容 |
|---|---|
| 现状 | 仓库无 `mvnw`/`.mvn`，依赖本机安装的 Maven 3.9.8（绝对路径调用） |
| 最佳实践 | 仓库自带 wrapper，保证所有人用同一 Maven 版本构建，不依赖本机环境 |
| 代价 | 在 `cb-common` 父工程、`cb-common-demo`、`cb-common-starter-single` 各生成一份 wrapper；需联网下载 wrapper 分发 |
| 建议 | 若希望脱离本机 Maven 路径、可复现构建，再补；非强制 |

### P2 · 标注 single 对比版定位

| 项 | 内容 |
|---|---|
| 现状 | `cb-common-starter-single` 与主线多模块并存于交付目录，坐标已区分 |
| 最佳实践 | 实验/对比版应明确「不发布 Nexus」，避免下游误用 |
| 建议 | 在其 README/POM `description` 显式标注「对比实验版，正式发布以多模块 `cb-common-starter` 为准」；必要时可移入归档目录 |

### P3 · 官方二分拆分（暂缓）

| 项 | 内容 |
|---|---|
| 现状 | starter 模块合并了自动配置代码与装配（官方允许的合并模型） |
| 官方模型 | 可选特性增多时可拆为 `xxx-spring-boot`（autoconfigure 模块）+ `xxx-spring-boot-starter`（空聚合 jar） |
| 建议 | 当前功能简单、无可选 flavor，维持合并；出现多版本适配/多主张 starter 时再拆 |

## 6. 不建议改动项及理由

| 项 | 现状 | 不改动理由 |
|---|---|---|
| 父工程目录名 `cb-common` ↔ 坐标 `cb-common-starter-parent`；内层目录 `cb-common-starter` 与坐标同名 | 历史演变遗留，README §5 Q5 已专门解释「目录名与坐标是两套独立命名」 | 目录名已对齐 GitHub 仓库；改名牵动文档路径、验证脚本与本地习惯，收益低，且坐标不变对下游无影响 |
| 01-文档 / 02-参考资料 / 03-A2A协议 目录组织 | 上一轮已按主题归类，链接校验 0 缺失 | 结构合理，保持现状 |

## 7. 复查清单

- [x] 父 POM 模块聚合、BOM 独立不循环
- [x] core 零容器依赖、容器依赖全部 optional
- [x] 自动配置走 imports 注册、配置键自有命名空间
- [x] starter 不 repackage fat jar、测试作用域隔离
- [x] 根 `.gitignore` 与模块规则对齐，IDE/日志/产物忽略生效
- [ ] （待决策）core 包名是否上提 `com.cb.common.core`
- [ ] （待决策）是否补 Maven Wrapper
- [ ] （待决策）single 对比版是否标注实验性 / 归档
