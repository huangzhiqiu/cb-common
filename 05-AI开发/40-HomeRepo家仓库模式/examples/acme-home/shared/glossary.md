# 跨仓统一术语表（示例）

> 只收录“多个仓库都会用到、且容易各说各话”的术语、缩写、系统边界。
> 每个术语写清：含义、归属仓、不要混淆的近义词。业务仓内部术语留在该仓 `docs/`。

| 术语 | 含义 | 主要归属 | 易混点 / 备注 |
|---|---|---|---|
| **cb-common** | Java 公共基座：BOM、starter、版本守卫、通用日志/响应/异常 | `cb-common` | 不是业务服务，不直接承载需求逻辑 |
| **BOM** | 依赖版本清单（Bill of Materials） | `cb-common` | 区分本地 Maven 仓库与远程 Nexus；BOM 管版本，starter 管自动装配 |
| **Market 适配** | 按不同应用市场/渠道做的差异化接入层 | `messaging-app` | 渠道配置与核心领域逻辑分离，避免 if-else 渗透到 Service |
| **业务域** | 团队内部业务编排/对象模型（按实际定义替换） | `messaging-app` | 不要与第三方同名协议混淆；首次出现写全称 |
| **traceId** | 一次请求/消息跨服务的链路标识 | 所有 Java 服务 | HTTP 与 WebSocket 入口都要生成或透传；异步线程需传递 MDC |
| **消息契约** | WebSocket/接口消息的类型、字段、空值与版本约定 | `messaging-app` + 前端 | 新增字段保持向后兼容；删除/改类型需版本过渡 |
| **引用方** | 依赖 cb-common 的业务服务/demo | `messaging-app`、`order-service`、`acme-demo` | 基座发版后需逐仓回归，不能只验证基座自身 |
| **Home Repo** | 多仓导航与跨仓共享资产中枢（本仓） | `acme-home` | 不是 monorepo，不存放各业务代码与 Git 历史 |

## 命名约定

- 仓库名：`kebab-case`；Java 包名：反向域名 + 模块名单数。
- 配置前缀：`acme.<域>.<模块>`（示例），避免与第三方 `spring.*` 键冲突。
