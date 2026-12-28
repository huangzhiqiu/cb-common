# 04 · OpenAPI 接口规范学习包

> 目标：从零理解 OpenAPI 3.x，能在 Spring Boot 4.1 项目中落地接口文档、统一错误模型与契约治理，并知道如何用工具链做 Mock、Lint、代码生成与 CI 门禁。
> 技术基线：**JDK 21 + Spring Boot 4.1.3 + springdoc-openapi 3.1.1**。

---

## 1. 目录导航

| 路径 | 内容 | 适合时机 |
|---|---|---|
| [`docs/01-OpenAPI入门教程.md`](docs/01-OpenAPI入门教程.md) | 是什么、Swagger 与 OpenAPI 关系、最小示例、两种落地路线、学习路径 | 零基础先读 |
| [`docs/02-规范核心详解.md`](docs/02-规范核心详解.md) | 文档结构、Schema、`$ref`、安全方案、3.0→3.1 差异、评审 checklist | 手写契约 / 评审时 |
| [`docs/03-SpringBoot集成实战.md`](docs/03-SpringBoot集成实战.md) | 版本矩阵、依赖配置、注解对照、统一返回/错误/分页/鉴权/分组/导出、常见坑 | 接入项目时 |
| [`docs/04-最佳实践清单.md`](docs/04-最佳实践清单.md) | URL、版本化、错误模型、分页、幂等、安全、CI 治理、cb-common 沉淀建议 | Code Review / 定规范 |
| [`docs/05-工具生态与代码生成.md`](docs/05-工具生态与代码生成.md) | Swagger UI/Redoc/Scalar、Prism、Spectral、oasdiff、openapi-generator、MCP 趋势 | 搭工具链时 |
| [`spec/openapi-demo.yaml`](spec/openapi-demo.yaml) | 完整手写 OAS 3.1 契约（图书 CRUD + 鉴权 + 错误模型），可贴 Swagger Editor | 契约先行参考 |
| [`demo-springboot/`](demo-springboot/) | **可运行 Demo**：springdoc 自动生成文档 + 统一响应/校验/异常 + 测试 + 契约导出 | 动手跑一遍 |
| [`references/资料清单.md`](references/资料清单.md) | 官方规范、springdoc、大厂指南、工具地址与版本矩阵 | 查权威来源 |

---

## 2. 快速开始（5 分钟）

```powershell
cd 04-OpenAPI/demo-springboot
./run-demo.ps1
```

启动后打开：

- Swagger UI：http://localhost:8081/swagger-ui.html
- OpenAPI JSON：http://localhost:8081/v3/api-docs/v1

在 UI 中先调用 `POST /api/v1/auth/token`（`admin` / `123456`），复制 token，点 **Authorize** 后即可调试全部图书接口。

跑测试并导出契约：

```powershell
mvn test
# 导出的契约：demo-springboot/target/openapi/openapi.json
```

> 若系统未安装 Maven，脚本会自动复用 `03-A2A协议/a2a-demo/tools` 下的 Maven 3.9.9 与阿里云镜像配置。

---

## 3. 推荐学习顺序

```mermaid
flowchart LR
    A[01 入门教程] --> B[把玩 spec YAML<br/>Swagger Editor]
    B --> C[运行 demo-springboot<br/>对照注解与 UI]
    C --> D[02 规范详解]
    D --> E[03 集成实战]
    E --> F[04 最佳实践]
    F --> G[05 工具生态<br/>Mock/Lint/生成]
```

| 阶段 | 时间 | 产出 |
|---|---|---|
| 入门 | 0.5 天 | 能读懂 OpenAPI 文档，理解代码先行/契约先行 |
| 实战 | 1 天 | 跑通 Demo，能在自己的 Spring Boot 工程接入 |
| 规范与实践 | 1 天 | 能评审契约、统一错误模型与分页、制定版本策略 |
| 工具链 | 按需 | 接入 Spectral / Prism / openapi-generator / CI |

---

## 4. 核心结论速记

1. **OpenAPI 是 HTTP API 的机器可读契约**；Swagger 是历史品牌与工具集，springdoc 是 Spring Boot 的运行时生成库。
2. **版本必须对齐**：Boot 4.1.x ↔ springdoc 3.1.x/3.2.x；springdoc 不在 Boot BOM 中，要显式写版本。
3. **文档质量的关键不是注解多，而是错误响应、真实示例、统一模型和鉴权是否完整**。
4. 内部系统适合代码先行（springdoc），对外开放/跨团队协作适合契约先行（YAML + 生成）。
5. 契约应进入 CI：Lint（Spectral）、破坏性 diff（oasdiff）、契约测试、SDK 自动生成。
6. 未来可把统一 `R<T>`/`ApiError`/异常处理/OpenAPI 自动配置沉淀进 `cb-common-starter`（见最佳实践文档第 9 节），但需在 cb-common 工程按 Starter 规范单独立项。

---

## 5. 与仓库其他部分的关系

- 本目录是**独立技术学习支线**，与 `03-A2A协议/` 性质相同，不依赖 cb-common 工程代码；
- Demo 刻意不依赖 `cb-common-starter`，保证最小可运行、可直接复制到任意新项目；
- 若要把 OpenAPI 能力并入公共基座，应在 [`cb-common-two-projects/`](../cb-common-two-projects/) 中按 Starter 自动装配规范开发，并配套独立引用 Demo 与测试。
