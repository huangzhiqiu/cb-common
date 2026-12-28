# 01 · OpenAPI 入门教程（零基础）

> 目标读者：会写 Spring Boot 接口、但没系统接触过 OpenAPI 的后端同学。
> 读完你会明白：OpenAPI 到底是什么、和 Swagger 是什么关系、一份描述文件长什么样、它能帮我们自动生成哪些东西，以及学习路径怎么走。

---

## 1. 一句话解释

**OpenAPI Specification（OAS）是一份用 YAML/JSON 描述 HTTP API 的标准格式。** 它用机器可读的方式列出：

- 服务有哪些路径（`/api/v1/books`）和操作（GET/POST/PUT/DELETE）；
- 每个操作接收什么参数、请求体长什么样；
- 可能返回哪些状态码、响应体结构；
- 如何认证（API Key / Bearer JWT / OAuth2）；
- 有哪些可复用的数据模型（Schema）。

它与编程语言无关：Java、Go、Node、Python 写的服务都可以产出同一份描述文件。

> 类比：Java 里的 `interface` 是调用方与实现方之间的契约；OpenAPI 文件就是 **HTTP 服务之间的接口契约**，只不过这个契约能被大量工具直接消费。

---

## 2. Swagger、OpenAPI、springdoc 到底什么关系

这是初学者最容易混淆的三个词。

| 名词 | 是什么 | 关系 |
|---|---|---|
| **Swagger** | 最早（2011 年）由 Wordnik 提出的 API 描述规范与工具集（Swagger UI、Swagger Editor、Swagger Codegen） | 规范后来捐赠给 Linux 基金会下的 OpenAPI Initiative，改名为 OpenAPI |
| **OpenAPI Specification** | 开放治理后的**规范本身**（OAS 2.0 ≈ Swagger 2.0；3.0、3.1 是后续大版本） | Swagger 是历史品牌；现在"Swagger"更多指 SmartBear 公司的那套工具 |
| **Swagger UI** | 把 OpenAPI 文档渲染成可交互网页的工具（"接口文档页面"） | 它只是 OpenAPI 的众多消费者之一 |
| **springdoc-openapi** | Spring Boot 生态的运行时库：扫描 Controller/注解，自动生成 OpenAPI 文档并内嵌 Swagger UI | Java 项目里"接入 OpenAPI"实际引入的是它（替代老的 springfox） |

版本演进：

```mermaid
timeline
    title API 描述规范演进
    2011 : Swagger 规范 1.x/2.0
    2015 : Swagger 捐赠给 OAI
    2016 : OpenAPI 3.0 发布（复用 components、统一请求体等）
    2021 : OpenAPI 3.1 发布（对齐 JSON Schema 2020-12，支持 webhooks）
    2024 : OpenAPI 3.1.1 修订（当前稳定版）
    进行中 : 3.2 修订（Swagger Core 3.0 / 工具链逐步跟进）
```

> 注意：**OAS 3.1 与 3.0 有少量不兼容变化**（例如 `nullable` 被移除、改用 JSON Schema 的类型数组 `type: [string, "null"]`）。但业务开发通常由 springdoc 等库生成文档，手写规范时才需要特别留意。

---

## 3. 一份最小 OpenAPI 文件长什么样

下面是一个"图书查询"接口的最小 OAS 3.1 描述（YAML）：

```yaml
openapi: 3.1.0
info:
  title: 图书服务 API
  version: v1
  description: OpenAPI 入门示例
servers:
  - url: http://localhost:8081
    description: 本地环境

paths:
  /api/v1/books/{id}:
    get:
      tags: [图书管理]
      summary: 根据 ID 查询图书
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: integer
            format: int64
      responses:
        "200":
          description: 查询成功
          content:
            application/json:
              schema:
                $ref: "#/components/schemas/BookResponse"
        "404":
          description: 图书不存在

components:
  schemas:
    BookResponse:
      type: object
      properties:
        code:
          type: integer
          example: 0
        message:
          type: string
          example: success
        data:
          type: object
          properties:
            id: { type: integer, format: int64, example: 1 }
            title: { type: string, example: "深入理解 Java 虚拟机" }
```

把它粘贴到 https://editor.swagger.io/ ，右侧立刻出现可交互文档，这就是"契约"的可视化效果。

完整的图书 CRUD 契约见 [`../spec/openapi-demo.yaml`](../spec/openapi-demo.yaml)。

---

## 4. 有了 OpenAPI 之后能做什么

OpenAPI 的价值不在"文档好看"，而在它是整个 API 工具链的**单一事实源**。

```mermaid
flowchart LR
    OAS[("openapi.yaml<br/>机器可读契约")]

    OAS --> DOC[在线文档<br/>Swagger UI / Redoc / Scalar]
    OAS --> SDK[多语言 SDK<br/>openapi-generator]
    OAS --> MOCK[Mock 服务<br/>Prism / Microcks]
    OAS --> TEST[契约/属性测试<br/>Schemathesis]
    OAS --> LINT[规范检查<br/>Spectral]
    OAS --> GATEWAY[网关/鉴权配置<br/>Kong / APISIX]
    OAS --> POSTMAN[Postman 集合]
    OAS --> MCP[AI Agent / MCP 工具描述]

    DEV[后端代码] -.生成.-> OAS
    OAS -.生成骨架/校验.-> DEV
```

典型收益：

1. **联调提前**：后端没写完，前端/测试用 Mock Server 就能并行开发；
2. **SDK 自动生成**：Java/TS/Go 调用方不用手写 DTO 和 Feign/HTTP 客户端；
3. **文档不腐烂**：从代码注解生成（代码先行）或从契约生成代码（契约先行），文档与实现强绑定；
4. **CI 守门**：Spectral 检查命名/错误模型/鉴权是否合规，oasdiff 检查是否有破坏性变更；
5. **AI 可消费**：大模型和 MCP 工具可以直接读取 OpenAPI 理解系统能力。

---

## 5. 两种落地路线：代码先行 vs 契约先行

```mermaid
flowchart TB
    subgraph A[路线一：代码先行（Spring 项目最常见）]
        A1[写 Controller + DTO] --> A2[加 springdoc 注解]
        A2 --> A3[运行时自动产出 /v3/api-docs]
        A3 --> A4[Swagger UI 展示]
    end

    subgraph B[路线二：契约先行（跨团队/对外开放 API）]
        B1[设计 openapi.yaml] --> B2[Spectral 评审/Lint]
        B2 --> B3[openapi-generator 生成服务端接口与 DTO]
        B3 --> B4[实现业务逻辑]
        B1 --> B5[生成客户端 SDK / Mock]
    end
```

| 对比项 | 代码先行 | 契约先行 |
|---|---|---|
| 起点 | Controller 代码 | 独立 YAML 契约 |
| 优点 | 上手快、文档随代码更新、无额外生成步骤 | 跨团队评审友好、前后端并行、破坏性变更可控 |
| 缺点 | 注解有侵入；契约容易被实现"带偏"；生成 SDK 仍需额外步骤 | 初期流程重；生成代码与手写代码的边界要规划好 |
| 适用 | 内部系统、单体/微服务快速迭代（cb-common 这类基座默认适合） | 开放平台、多语言 SDK、强监管/对外合作 API |

> 务实建议：**内部服务用代码先行 + CI 导出 openapi.yaml 归档；对外 API 用契约先行 + 评审。** 两者产出的都是同一份标准文件，工具链完全复用。

---

## 6. 核心概念地图

```mermaid
mindmap
  root((OpenAPI 文档))
    元信息
      openapi 版本
      info 标题/版本/联系人
      servers 环境地址
    功能面
      paths 路径与操作
      parameters 参数
      requestBody 请求体
      responses 响应
      callbacks/webhooks
    复用与组织
      components 模型/参数/响应/安全方案
      $ref 引用
      tags 分组
    横切能力
      securitySchemes 认证方式
      security 全局/操作级鉴权
    数据模型
      Schema Object
      JSON Schema 类型/约束
      example/examples
```

详细字段说明见 [02-规范核心详解.md](02-规范核心详解.md)。

---

## 7. Java 开发者的最小接入步骤（预览）

完整实战见 [03-SpringBoot集成实战.md](03-SpringBoot集成实战.md)，这里先建立整体印象：

1. JDK 21 + Spring Boot 4.1.x 工程引入：

   ```xml
   <dependency>
     <groupId>org.springdoc</groupId>
     <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
     <version>3.1.1</version>
   </dependency>
   ```

2. 写一个 `OpenAPI` 配置 Bean（标题、版本、JWT 认证方案）；
3. 在 Controller/DTO 上加 `@Tag`、`@Operation`、`@Schema` 等注解（不加也能生成，只是描述简陋）；
4. 启动应用，访问：
   - Swagger UI：`http://localhost:8081/swagger-ui.html`
   - 原始 JSON：`http://localhost:8081/v3/api-docs`
5. 跑测试验证契约不被意外破坏（Demo 中已包含）。

可运行工程：[`../demo-springboot/`](../demo-springboot/)。

---

## 8. 推荐学习路径

| 阶段 | 时间 | 动作 |
|---|---|---|
| 入门 | 0.5 天 | 读本文 + 把 [`openapi-demo.yaml`](../spec/openapi-demo.yaml) 贴进 Swagger Editor 把玩 |
| 实战 | 1 天 | 跑通 [`demo-springboot`](../demo-springboot/)，对照 Swagger UI 与注解源码 |
| 规范 | 1 天 | 读 [02-规范核心详解.md](02-规范核心详解.md)，重点看 Schema、`$ref`、安全、错误响应 |
| 最佳实践 | 0.5 天 | 读 [04-最佳实践清单.md](04-最佳实践清单.md)，对照自己项目挑问题 |
| 工具链 | 按需 | 读 [05-工具生态与代码生成.md](05-工具生态与代码生成.md)，接入 Spectral / openapi-generator |
| 深入 | 持续 | 查阅[官方规范原文](https://spec.openapis.org/oas/v3.1.1)与[资料清单](../references/资料清单.md) |

---

## 9. 常见疑问

**Q：OpenAPI 和 Swagger 是两个东西吗？**
A：规范层面是同一个东西的不同时期名称；工具层面 Swagger 特指 SmartBear 那套 UI/Editor 等工具。

**Q：接口文档用 Apifox/YApi 还需要 OpenAPI 吗？**
A：Apifox、Postman 等都支持导入/导出 OpenAPI。把 OpenAPI 作为代码侧的标准交换格式，文档平台作为协作 UI，二者不冲突。

**Q：springdoc 和 springfox 选哪个？**
A：springfox 已停止维护且不兼容 Spring Boot 3/4；新项目一律 springdoc-openapi。

**Q：文档会不会暴露生产接口？**
A：生产环境应通过配置关闭或加鉴权，例如 `springdoc.api-docs.enabled=false` 或引入 Spring Security 限制访问，详见集成实战文档。
