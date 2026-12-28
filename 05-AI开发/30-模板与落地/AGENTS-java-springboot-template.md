# AGENTS.md（Java 21 + Spring Boot 4.x / Maven 多模块通用模板）

> 这是一份**给 AI 编码代理（opencode / Junie / Copilot / Cursor / Claude Code 等）阅读**的项目指令模板，也适合新人快速了解项目。
>
> **怎么用这份文件**
> 1. 复制下方「===== 复制线以下内容 =====」到你的项目根目录，命名为 `AGENTS.md`（opencode、Junie、Codex 等会自动加载）。
> 2. 把所有 `<尖括号占位符>` 替换成真实值；用不到的整节直接删除——**错误或过时的规则比没有规则更糟**，每条规则尽量能指向一个真实文件/命令。
> 3. 保持根文件精简（建议 ≤ 200 行）。更细的专题规则拆到 `docs/ai/*.md` 或 `.opencode/skills/`，在根文件里用路径引用，按需加载。
> 4. 提交到 Git，让团队成员和 AI 共享同一份事实源。个人偏好放全局 `~/.config/opencode/AGENTS.md`，不要塞进项目文件。
> 5. 本模板依据 opencode 官方 Rules/Instructions、GitHub《How to write a great AGENTS.md》（2500+ 仓库经验）、Alibaba P3C、Google Java Style、Spring 官方代码约定与 awesome-copilot 的 Spring Boot 4 规则整理。

---

## ===== 复制线以下内容，另存为项目根目录 AGENTS.md =====

# AGENTS.md

本文件是所有 AI 编码代理与贡献者在本仓库工作时的**最高优先级项目约定**。开始任何任务前先通读本文件；与代码实际情况冲突时，以可执行的构建/测试命令和当前代码为准，并在交付时指出冲突。

## 1. 项目概述

- 项目名称：`<project-name>`，一句话说明业务定位与调用方（例如：面向 CB 各应用的公共基础组件 / 即时通讯服务端）。
- 技术栈：**JDK 21（编译目标与运行时均为 21）、Spring Boot 4.1.x、Spring Framework 7、Maven 多模块、JUnit 5 + AssertJ + Mockito**；持久层 `<MyBatis-Plus / JPA>`，数据库 `<MySQL 8 / PostgreSQL>`，缓存 `<Redis>`，通信包含 HTTP 与 WebSocket。
- 关键基础组件：统一通过 `<cb-common BOM / 父 POM>` 管理依赖版本，公共 starter（日志/traceId、Web、WebSocket、异常、工具）由内部 Nexus 发布，业务工程通过 GAV 引用，**不要在业务模块里重复定义已由 BOM 管理的版本号**。
- 架构与模块地图（一行一个模块/包，说明“放什么、不能做什么”）：
  - `<xxx-bom>`：只做依赖版本与插件版本仲裁，不放代码。
  - `<xxx-common>` / `<xxx-starter-*>`：可复用基础能力（自动配置、切面、过滤器、工具类），不写业务逻辑、不依赖具体业务模块。
  - `<xxx-web>` / `interfaces`：Controller、DTO/VO、参数校验、全局异常处理；只做协议适配，不写业务规则，不直接访问 Mapper/Repository。
  - `<xxx-service>` / `application`：业务编排、事务边界、领域逻辑；可调用 Mapper 与外部客户端。
  - `<xxx-dao>` / `infrastructure`：Mapper/Repository、DO/Entity、外部系统适配；不反向依赖 web 层。
  - `<xxx-websocket>`：连接管理、会话、消息编解码与推送；复用统一 traceId 与日志切面。
  - 模块依赖方向只能是 `web → service → dao → common`；**禁止反向依赖、禁止 web 层直接调 Mapper、禁止 common/starter 依赖业务模块**。跨模块只依赖对方对外暴露的 `api`/接口包，不依赖 `internal`/`impl` 包。

## 2. 构建、测试、运行（命令必须可直接执行，Windows 用 `mvnw.cmd`，类 Unix 用 `./mvnw`）

> 若项目没有 Maven Wrapper，把 `./mvnw` 换成 `mvn`。以下命令在仓库根目录执行。

- 编译（不跑测试，快速验证能否编译）：`./mvnw -q -DskipTests clean compile`
- 全量验证（提交前必须通过，等价 CI 主流程）：`./mvnw clean verify`
- 只构建某个模块及其依赖：`./mvnw -pl <module-name> -am clean verify`
- 跑单个测试类：`./mvnw -pl <module-name> test -Dtest=<XxxTest>`
- 跑单个测试方法：`./mvnw -pl <module-name> test -Dtest=<XxxTest#methodName>`
- 查看某模块依赖树（排查版本冲突）：`./mvnw -pl <module-name> dependency:tree -Dverbose`
- 打包（跳过测试仅用于本地快速出包，**不得作为最终验证**）：`./mvnw clean package -DskipTests`
- 本地运行：`./mvnw -pl <boot-module> spring-boot:run`，或运行 `<XxxApplication>.main()`。
- 若已接入质量插件（以根 POM 实际配置为准，没有就跳过，不要擅自新增）：
  - 格式化：`./mvnw spotless:apply`（检查用 `spotless:check`）
  - 阿里规约/Checkstyle/PMD/SpotBugs：`./mvnw checkstyle:check pmd:check spotbugs:check`
- 集成测试依赖 `<Docker / Testcontainers / 本地 MySQL+Redis>`；若环境不具备，必须在交付说明中明确“未运行集成测试”，**不得谎称通过**。

## 3. 编码约定

### 3.1 风格基线

- 以《阿里巴巴 Java 开发手册（黄山版）》为强制基线，格式对齐 Spring 官方约定 / Google Java Style；IDEA 导入 `spring-cloud-build-tools/.../intellij/Intellij_Spring_Boot_Java_Conventions.xml`，保存时只对“变更行”执行 Reformat 与 Optimize Imports，避免整文件格式化污染 diff。
- 缩进 4 空格、不用 Tab；行宽建议 120；**禁止通配符 import（`import xxx.*`）**；import 顺序：`java` → `jakarta/javax` → 第三方 → `org.springframework` → 本项目，静态导入放最后并加空行分组。
- 命名：类 `UpperCamelCase`；方法/变量 `lowerCamelCase`；常量 `UPPER_SNAKE_CASE`；包名全小写单数；布尔变量/方法避免 `is` 前缀造成的序列化歧义（POJO 布尔字段尤其注意）；Controller/Service/Mapper/Entity/DTO/VO 以后缀区分。
- 分层模型严格分离：`DO/Entity`（持久化）、`DTO`（跨层/服务间传输）、`VO`（出参）、`Request/Query`（入参）；**禁止把 Entity 直接作为 HTTP 入参/出参**；对象转换统一用 MapStruct 或显式 converter，不要在 Controller 里手写大量 setter。
- Controller 只做：参数校验（`@Valid` + JSR-303 注解）、调用 Service、组装统一返回体；业务异常抛出自定义 `BizException(ErrorCode, args)`，由全局 `@RestControllerAdvice` 转成标准错误结构（含 `code`、`message`、`traceId`），不要在 Controller 里 try-catch 吞异常。
- 事务边界在 Service：`@Transactional(rollbackFor = Exception.class)` 只加在需要原子写库的 public 方法上；避免在同类中自调用导致代理失效；事务内不要做远程调用/发 MQ/长耗时操作。
- 持久层：MyBatis 参数一律使用 `#{}`（**严禁用 `${}` 拼接用户输入**，动态表名/排序字段必须走白名单校验）；JPA 关联默认 `FetchType.LAZY`，用 `@EntityGraph` 或 fetch join 解决 N+1；分页必须限制最大页大小；禁止 `select *`。
- 空值与集合：返回集合用空集合而非 `null`；优先用 `Optional` 表达可能缺失的返回；边界入参做一次校验，内部不再重复防御性判空。
- 日志：统一 SLF4J + Logback，使用占位符 `log.info("order created, orderId={}, userId={}", id, uid)`，禁止字符串拼接；异常日志必须带异常对象（最后一个参数传 `e`，不要只打 `e.getMessage()`）；**禁止打印密码、Token、身份证/手机号全量、银行卡等敏感信息**（脱敏后输出）；链路日志必须携带 MDC 中的 `traceId`，跨线程/异步/WebSocket 推送时要透传 traceId。
- 异常处理：捕获后要么恢复、要么包装成业务异常向上抛并保留 cause，**禁止空 catch、禁止 `catch (Exception e) {}` 后继续返回成功**；不要用异常做正常流程控制。
- 时间与金额：时间统一用 `java.time`（`LocalDateTime`/`Instant`），明确时区（存储 UTC 或统一 GMT+8，按项目约定），不要用 `Date`；金额用 `BigDecimal`，禁止 `double/float` 计算金额，注意 `compareTo` 而非 `equals`。
- 并发：线程池必须显式命名（自定义 `ThreadFactory`）并设置有界队列与拒绝策略，禁止用 `Executors.newCachedThreadPool()` 等无界队列/线程工厂；`SimpleDateFormat` 非线程安全；共享可变状态需明确同步策略。
- Lombok：可用 `@Getter/@Setter/@Builder/@Slf4j`，但实体类慎用 `@Data`（`equals/hashCode/toString` 与懒加载关联可能引发问题）；不要用 `@SneakyThrows` 偷偷吞受检异常。

### 3.2 Spring Boot 4.x 特别注意

- Spring Boot 4 基于 Spring Framework 7 与 **Jakarta EE 11**：包名是 `jakarta.*`（不是 `javax.*`）；若从 3.x 升级，先升到最新 3.5.x 再迁 4.0，参考本地 `awesome-copilot/skills/spring-boot-4-migration/` 与官方升级指南。
- **Jackson 3** 的包名为 `tools.jackson.*`（不再是 `com.fasterxml.jackson` 的核心 API），自定义序列化/反序列化与 `ObjectMapper` 配置按 Jackson 3 写法；引入 starter 时注意 Boot 4 的模块与自动配置变化，不要凭 Boot 2/3 记忆写配置。
- 配置项变更以官方 [Spring Boot 4.1 Release Notes / 配置变更日志] 为准；`application.yml` 中废弃键要替换，不要保留“能跑就行”的过期配置。
- 新增 starter/依赖前先确认是否已由 `<cb-common-bom>` 或 Spring Boot BOM 仲裁版本；需要覆盖版本时在父 POM 的 `dependencyManagement` 统一处理，并说明原因。

## 4. 测试约定（AI 必须让结果可验证）

- 测试框架：JUnit 5（`org.junit.jupiter.api`）+ AssertJ 断言 + Mockito；**禁止为了让构建变绿而删除/跳过测试、弱化断言、加 `@Disabled` 而不说明原因**。
- 分层测试：
  - Controller：`@WebMvcTest` + MockMvc，校验状态码、返回结构、参数校验与全局异常处理。
  - Service：纯单元测试，Mock Mapper/外部客户端，覆盖正常路径、边界与异常分支。
  - DAO/集成：`@MybatisTest`/`@DataJpaTest` 或 Testcontainers + 真实数据库；外部 HTTP 用 WireMock/MockServer，不要依赖真实第三方。
  - WebSocket：覆盖连接鉴权、订阅/推送、会话关闭与 traceId 透传。
- 命名：`should_<期望>_when_<条件>()` 或 `<方法>_<场景>_<期望>`；一个测试只验证一个行为，Given-When-Then 结构清晰。
- Bug 修复流程：先写一个能复现该缺陷、且**因正确原因失败**的测试，再做最小修复让它通过，最后跑相关模块全量测试。
- 覆盖率不是唯一目标，但新增/修改的核心分支必须有测试；提交前本地至少跑通受影响模块的 `verify`。

## 5. Git 与提交约定

- 遵循 Conventional Commits：`type(scope): 中文简述`，`type` 取 `feat | fix | docs | style | refactor | test | build | ci | perf | chore`；scope 用模块名，如 `fix(websocket): 修复断线重连后 traceId 丢失`。
- 分支命名：`feat/<模块>-<简述>`、`fix/<问题简述>`、`refactor/...`、`docs/...`；分支名小写、用连字符。
- 一个提交只做一件事，保持小步提交；**不要把格式化、依赖升级、业务改动混在同一个提交**。
- 提交前自查：`./mvnw clean verify`（或至少受影响模块）通过；`git diff --check` 无多余空白；不提交 `target/`、`.idea/` 中个人配置、`*.iml`、`.env`、`application-local.yml`、日志文件、上传文件目录。
- 未经明确要求，**不要执行 `git push --force` 到共享分支、不要改写已推送的历史、不要合并/删除他人分支**。

## 6. AI 代理工作守则（重要）

1. **先理解再动手**：接到任务先定位相关代码与现有测试，用 3–6 条要点给出计划与影响面；涉及多模块、表结构、公共 starter、依赖大版本、对外接口变更时，先说明方案与风险，等确认后再改。
2. **小步、可审查**：一次只做满足任务的最小改动；不要顺手重构无关代码、不要擅自新增依赖/插件/模块、不要擅自升级 Spring Boot/JDK/主版本；确需引入时先给出 GAV、用途、体积/许可证与替代方案。
3. **遵守既有模式**：新增类放在对应分层包下，命名、返回体、错误码、日志、注解风格与同模块现有代码保持一致；优先复用 `cb-common` 已有能力（统一返回、异常、traceId、日志切面、WebSocket 封装、工具类），不要重复造轮子。
4. **可验证交付**：改动后运行第 2 节中最相关的构建/测试命令并检查真实输出（“命令存在/未报错”不等于测试通过，必须看到 `BUILD SUCCESS` 与测试统计）。交付时报告：改了哪些文件、核心思路、执行过的验证命令与结果、**未验证项与残留风险**、建议的人工 review 重点。
5. **安全红线**：不读取/输出/提交 `.env`、密钥、证书、生产连接串；不把用户输入拼进 SQL/命令/路径；鉴权与越权（水平/垂直）默认校验；文件上传做类型/大小/路径穿越校验；反序列化、SSRF、XXE、敏感日志按 OWASP 要求处理。
6. **数据库与兼容**：已发布的 Flyway/Liquibase 迁移脚本不可修改，只能新增迁移；对外 HTTP 接口、MQ 消息、序列化结构、Nexus 上已发布 starter 的公开 API 必须向后兼容，破坏性变更需走版本号与变更记录（CHANGELOG/升级指南）。
7. **生成代码勿手改**：`target/generated-sources`、MapStruct/QClass/Protobuf 生成类、前端构建产物均为生成结果，需要改源头（注解/模板/proto）后重新生成。
8. **卡住时**：若需求歧义、缺少环境（数据库/Nexus 凭据/第三方）或连续两次尝试失败，停止盲试，明确说明卡点、已尝试的办法与需要用户提供的信息，不要编造不存在的 API、配置项或测试结果。

## 7. 常用参考（本仓库/本机资料库内路径，按实际裁剪）

- Java 强制规约：`../AI开发/01-通用规范/Java编码规范/p3c/Java开发手册(黄山版).pdf`
- Google Java Style：`../AI开发/01-通用规范/Java编码规范/styleguide/javaguide.md`
- Spring/IDEA 代码风格 XML：`../AI开发/01-通用规范/Spring与框架实践/spring-cloud-build/spring-cloud-build-tools/src/main/resources/intellij/`
- Spring Boot 4 迁移技能：`../AI开发/01-通用规范/AI协作规范/awesome-copilot/skills/spring-boot-4-migration/`
- 可运行的 Spring 范例：`../AI开发/01-通用规范/Spring与框架实践/spring-petclinic/`
- 更细的专题规则（按需在 `docs/ai/` 补充并在此链接）：分层架构、异常与错误码、日志与 traceId、WebSocket、测试策略、发布与 Nexus 流程。

<!-- 若使用 Claude Code，可在 CLAUDE.md 中只写一行：@AGENTS.md ；
     若使用 VS Code Copilot，建议 .github/copilot-instructions.md 内容引用本文件（见 30-模板与落地/三工具共享AGENTS.md方案.md）。 -->
