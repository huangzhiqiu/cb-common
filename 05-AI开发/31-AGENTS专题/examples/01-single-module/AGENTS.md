# AGENTS.md — order-service

> 面向 AI 编码代理的项目约定。本文件随代码一起评审、提交；命令在仓库根目录执行。

## 1. 项目概述

`order-service` 是订单域的 REST 服务，负责下单、订单状态流转与查询，调用用户中心、库存与支付。

- JDK 21（编译与运行均为 21）、Spring Boot 4.1.x、Spring Framework 7。
- 持久层 MyBatis-Plus + MySQL 8；缓存 Redis；消息使用 RocketMQ；HTTP 对外，内部服务间走 OpenFeign。
- 统一返回 `ApiResponse<T>`、业务异常 `BizException(ErrorCode, args)`、全局异常处理与 MDC `traceId` 由 `cb-common-starter-web` 提供，不要在本服务重复实现。

## 2. 构建与测试

```powershell
# 编译（不跑测试）
./mvnw -q -DskipTests clean compile

# 全量验证（提交前必须通过）
./mvnw clean verify

# 只跑订单域测试类
./mvnw test -Dtest=OrderServiceTest

# 单个测试方法
./mvnw test -Dtest=OrderServiceTest#should_create_order_when_stock_available
```

- 成功标志：`BUILD SUCCESS` 且测试统计无失败/错误。
- 集成测试使用 Testcontainers 拉起 MySQL/Redis/RocketMQ；本机未启动 Docker 时，明确报告“未运行集成测试”，不得声称通过。

## 3. 分层与命名

- 包结构：`controller`（协议适配）→ `service`（编排/事务）→ `mapper`（持久化）→ `domain`（领域模型）。
- Controller 只做 `@Valid` 校验、调用 Service、组装 `ApiResponse`；不直接注入 Mapper、不手写大量 setter。
- 入参 `OrderCreateRequest`、出参 `OrderVO`、持久对象 `OrderEntity` 严格分离，转换用 MapStruct。
- 类名大驼峰、方法/变量小驼峰、常量大写下划线；Controller/Service/Mapper/Entity/DTO/VO 以后缀区分。

## 4. 关键约定

- 事务边界在 Service 的 public 方法：`@Transactional(rollbackFor = Exception.class)`；避免同类自调用导致代理失效；事务内不发 MQ、不做长耗时远程调用。
- MyBatis 参数用 `#{}`；动态表名/排序字段走白名单；禁止 `select *` 与无界分页。
- 日志用占位符，异常对象作为最后一个参数；禁止打印手机号、地址、支付信息等敏感字段；异步/线程池透传 `traceId`。
- 金额用 `BigDecimal`，时间用 `java.time`；线程池显式命名并设置有界队列与拒绝策略。
- 测试 JUnit 5 + AssertJ + Mockito；一个测试只验证一个行为，命名 `should_<期望>_when_<条件>`；不为变绿删测试或加无说明的 `@Disabled`。

## 5. Git 与交付

- 提交信息：`feat(order): 支持超时未支付自动取消` 这类 Conventional Commits；小步提交，不混格式化与依赖升级。
- 不提交 `target/`、`*.iml`、`application-local.yml`、密钥与日志。
- 交付报告：改动文件、核心思路、实际执行的命令与结果、未验证项/风险、建议 review 重点。
- 未经确认不升级 Spring Boot/JDK 主版本、不新增依赖、不执行 `git push --force`。

## 6. 边界

- `target/generated-sources`（MapStruct 等）是生成代码，需要改源头注解/模板后重新生成。
- 已发布的对外接口、MQ 消息体、数据库迁移只能向后兼容；Flyway 脚本只新增不修改。
- 遇到需求歧义、缺环境/凭据或连续两次失败，停止盲试并说明卡点，不编造 API 或测试结果。
