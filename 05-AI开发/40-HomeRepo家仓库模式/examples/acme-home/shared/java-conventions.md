# 跨仓 Java/Spring 增量约定（示例）

> 本文件只放**跨多个仓库一致、且不适合写进某个业务仓 AGENTS** 的组织级增量。
> 完整 Java/Spring 条款（JDK 21、Spring Boot 4.1、Jackson 3、Maven、分层、traceId 日志、
> WebSocket、测试、Git 与安全红线）以团队权威模板为准：
>
> - 参考库内：`AI开发/30-模板与落地/AGENTS-java-springboot-template.md`
> - 独立 Home 仓后：随仓携带的 `shared/java-spring-template.md` 或内部文档固定链接
>
> 不要把整份模板复制到这里形成第二份会漂移的全文；这里只记录“相对权威模板的额外要求/例外”。

## 1. 版本基线（示例，按实际修改）

- JDK：统一 21（Amazon Corretto / Temurin）；禁止在业务仓单独降级编译级别。
- Spring Boot：4.1.x；公共基座 `cb-common` 通过 BOM 与 Enforcer 统一依赖版本。
- 构建：无独立 `mvn` 时使用各仓 `mvnw.cmd`；提交前至少跑受影响模块测试。

## 2. 公共基座变更的额外要求

- `cb-common` 的 starter/BOM 变更必须能被“单模块 demo”和“聚合多模块 demo”同时验证。
- 不允许在业务仓用 `<dependencyManagement>` 覆盖 BOM 已管理的版本来绕过冲突；
  如确需覆盖，在 PR 描述写明原因、影响面与回收计划。
- 自动配置必须提供条件装配与配置元数据；新增默认行为要给出关闭开关。

## 3. 跨仓接口协作

- 后端返回结构、错误码、空值语义变更时，在跨仓任务单中列出前端/其他服务影响。
- 字段命名、时间格式、分页结构遵循统一约定；禁止各服务自创日期格式与错误信封。
- WebSocket 消息类型新增/变更需同步消息契约文档与兼容版本说明。

## 4. 日志与链路

- HTTP、Service、WebSocket 入口保留 traceId；禁止在日志打印令牌、手机号、证件号等敏感信息。
- 跨服务调用透传 trace 上下文；异步线程/线程池需包装 MDC，避免链路断裂。

## 5. 提交与分支

- 分支：`feature/<需求号>-<仓名>`、`fix/<问题号>-<仓名>`；提交信息遵循 Conventional Commits。
- 一个仓一个独立提交序列；跨仓需求在 Home 的变更记录中汇总各仓分支与兼容顺序。
