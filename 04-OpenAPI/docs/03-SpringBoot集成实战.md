# 03 · Spring Boot 集成 springdoc-openapi 实战

> 环境基线：**JDK 21 + Spring Boot 4.1.3 + springdoc-openapi 3.1.1**（与本机 cb-common 主线一致）。
> 可运行工程：[`../demo-springboot/`](../demo-springboot/)，本文所有片段都来自该工程。

---

## 1. 版本选择（最容易踩的第一个坑）

springdoc 大版本与 Spring Boot 大版本强绑定，且**不在 Spring Boot BOM 中管理，必须显式写版本**。

| Spring Boot | springdoc-openapi | 注解包 |
|---|---|---|
| **4.1.x（本 Demo）** | **3.1.x（固定 3.1.1）** | `io.swagger.v3.oas.annotations.*` |
| 4.0.x | 3.0.x | 同上 |
| 4.2.x | 3.2.1 – 3.3.x | 3.2 起底层迁移 Swagger Core 3.0 + Jackson 3，制品改名 |
| 3.x | 2.x（如 2.8.x/2.9.x） | `io.swagger.v3.oas.annotations.*` |
| 2.x | 1.x，制品名 `springdoc-openapi-ui` | 同上 |

> 版本错配的典型症状：`/swagger-ui.html` 或 `/v3/api-docs` 返回 404；启动期 `NoSuchMethodError`/`ClassNotFoundException`（springdoc 会读取 Spring 内部结构，对框架小版本也敏感）。升级 Boot 时先查 https://springdoc.org/ 的兼容矩阵。

---

## 2. 引入依赖

Maven：

```xml
<properties>
    <java.version>21</java.version>
    <springdoc.version>3.1.1</springdoc.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- OpenAPI 3 + Swagger UI（一个 starter 同时包含文档生成与 UI） -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>${springdoc.version}</version>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- Spring Boot 4 起 MockMvc 测试支持拆分为独立模块，必须显式引入；
         否则 @AutoConfigureMockMvc 编译失败（包也迁移到了
         org.springframework.boot.webmvc.test.autoconfigure） -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

WebFlux 应用把 `webmvc` 换成 `webflux`：`springdoc-openapi-starter-webflux-ui`。
只要原始 JSON、不要 UI 时用 `springdoc-openapi-starter-webmvc-api`。

Gradle：

```kotlin
implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.1.1")
```

---

## 3. 工作原理

```mermaid
sequenceDiagram
    participant Browser as 浏览器/调用方
    participant UI as Swagger UI (/swagger-ui.html)
    participant SD as springdoc 运行时
    participant Ctx as Spring 容器
    participant Ctl as Controller + 注解

    Browser->>UI: 打开文档页
    UI->>SD: GET /v3/api-docs
    SD->>Ctx: 获取所有 RequestMapping
    SD->>Ctl: 读取 @Operation/@Schema 等注解
    SD->>SD: 生成 OpenAPI JSON（内存缓存）
    SD-->>UI: openapi 文档
    UI-->>Browser: 渲染可交互页面
    Browser->>Ctl: "Try it out" 直接发真实请求
```

要点：

- 文档在**运行时**生成，第一次请求 `/v3/api-docs` 时扫描并缓存，改代码必须重启；
- 因此文档与"当前正在运行的代码"天然一致（代码先行路线）；
- 也可以在构建/测试时把 `/v3/api-docs` 导出为静态 YAML 归档（见 §9）。

---

## 4. 最小配置

### 4.1 OpenAPI 元信息 Bean

```java
@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI cbOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OpenAPI 学习 Demo")
                        .description("JDK21 + Spring Boot 4.1 + springdoc 3.1 示例")
                        .version("v1")
                        .contact(new Contact().name("cb-common 学习包")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("本地")))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
        // 不设全局 security；在需要保护的 Controller 上标注
        // @SecurityRequirement(name = "bearerAuth")，公开接口不标注。
    }
}
```

> **为什么不用"全局 security + 登录接口豁免"？**
> 直觉写法是根节点 `.security(...)` 全局加锁，再在登录方法上写
> `@Operation(security = {})` 清空。但 springdoc/Swagger Core 会把**空数组按"未设置"
> 处理并直接省略该字段**，豁免不生效（登录接口仍继承全局鉴权）。
> 更可靠的做法是**不设全局 security，按 Controller/方法用 `@SecurityRequirement`
> 显式标注**；若一定要全局策略，可用 `OpenApiCustomizer` 在生成后对指定 path 补空
> `security: []`。手写 YAML 契约没有这个问题，空数组合法且会被保留
> （见 `spec/openapi-demo.yaml`）。

### 4.2 application.yml

```yaml
server:
  port: 8081

spring:
  application:
    name: openapi-demo

springdoc:
  api-docs:
    path: /v3/api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    tags-sorter: alpha          # 标签按字母排序
    operations-sorter: method   # 操作按 HTTP 方法排序
    doc-expansion: none         # 默认折叠，避免页面过长
    persist-authorization: true # 刷新页面保留 Authorize 中的 token
  packages-to-scan: com.cb.openapi.demo
  group-configs:
    - group: v1
      display-name: 图书 API v1
      paths-to-match: /api/v1/**
```

配置分组后，文档地址变为：

- 分组 JSON：`/v3/api-docs/v1`
- Swagger UI 顶部下拉切换分组；只有一个分组时体验不变。

---

## 5. 常用注解对照表

注解都在 `io.swagger.v3.oas.annotations.*` 包下。**不加注解也能生成文档**（springdoc 会从方法签名、Spring 映射、校验注解推断），注解主要用于补充描述、示例和错误响应。

| 注解 | 标注位置 | 作用 |
|---|---|---|
| `@Tag(name, description)` | Controller 类 | 文档分组（替代旧 `@Api`） |
| `@Operation(summary, description)` | 方法 | 接口标题与说明（替代 `@ApiOperation`） |
| `@Parameter(...)` | 方法参数 | 路径/查询参数描述、示例、是否必填 |
| `@RequestBody(description, content)` | 参数 | 请求体补充说明（一般可省略） |
| `@ApiResponse(responseCode, description, content)` | 方法 | 单个响应说明，可重复 |
| `@ApiResponses({...})` | 方法 | 响应集合 |
| `@Schema(description, example, requiredMode, ...)` | 类/字段 | 模型描述、示例、枚举、是否必填 |
| `@Hidden` | 类/方法/字段 | 从文档隐藏（如内部调试接口、密码字段） |
| `@SecurityRequirement(name)` | 类/方法 | 覆盖/追加鉴权方案 |
| `@SecurityRequirements` | 类/方法 | 组合多个安全要求；空注解可清空全局鉴权 |
| `@Content` / `@ArraySchema` | 注解属性内 | 指定媒体类型、数组模型等 |

> `@Schema` 上的 `required = true` 在新版推荐用 `requiredMode = Schema.RequiredMode.REQUIRED`；不过 DTO 上已有 Bean Validation 的 `@NotBlank` 等注解时，springdoc 会自动推断必填，不必重复声明。

### Controller 示例（节选）

```java
@Tag(name = "图书管理", description = "图书的增删改查与分页查询")
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    @Operation(summary = "分页查询图书", description = "按关键字模糊匹配书名/作者")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "400", description = "参数非法",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public R<PageResult<BookVO>> page(
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数，最大 100", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "书名/作者关键字") @RequestParam(required = false) String keyword) {
        // ...
    }

    @Operation(summary = "创建图书")
    @ApiResponse(responseCode = "201", description = "创建成功")
    @PostMapping
    public ResponseEntity<R<BookVO>> create(@Valid @RequestBody CreateBookRequest req) {
        BookVO vo = service.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(R.ok(vo));
    }
}
```

### DTO 示例

```java
@Schema(description = "创建图书请求")
public record CreateBookRequest(

        @Schema(description = "书名", example = "深入理解 Java 虚拟机", maxLength = 128)
        @NotBlank(message = "书名不能为空")
        @Size(max = 128, message = "书名最长 128")
        String title,

        @Schema(description = "作者", example = "周志明")
        @NotBlank(message = "作者不能为空")
        String author,

        @Schema(description = "价格（元）", example = "89.00")
        @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal price
) {}
```

---

## 6. 统一返回与错误模型

企业项目通常有统一响应包装 `R<T>`。springdoc 会把泛型展开为 `R_BookVO`、`R_PageResult_BookVO` 等模型，无需手写。

错误响应建议结构稳定（Demo 中为 `ApiError`）：

```java
@Schema(description = "统一错误响应")
public record ApiError(
        @Schema(example = "400") int status,
        @Schema(example = "VALIDATION_FAILED") String code,
        @Schema(example = "参数校验失败") String message,
        @Schema(description = "字段级错误明细") List<FieldError> details,
        @Schema(example = "/api/v1/books") String path,
        @Schema(example = "2026-12-28T13:00:00") String timestamp
) {
    public record FieldError(String field, String message) {}
}
```

用 `@RestControllerAdvice` 把校验异常、业务异常统一转成对应 HTTP 状态码 + `ApiError`。这样在 Swagger UI 上每个接口的 4xx 响应都能展示统一错误模型。

> 更标准的做法是直接实现 RFC 9457 `application/problem+json`（`type/title/status/detail/instance`），见最佳实践文档。两种结构选一种并在全公司统一；cb-common 若未来封装 Web  starter，建议把错误模型与异常处理作为自动配置的一部分。

---

## 7. 鉴权在 Swagger UI 中的使用

1. 配置 `bearerAuth` 安全方案（§4.1）后，页面右上角出现 **Authorize** 按钮；
2. 先调用 `POST /api/v1/auth/token` 拿到 token（Demo 中该 Controller 不标注 `@SecurityRequirement`，因此是公开接口）；
3. 点 Authorize，只填 `<token>` 即可（HTTP bearer scheme 会自动加 `Bearer ` 前缀）；
4. 后续 "Try it out" 请求自动带 `Authorization` 头。Demo 中 `BookController` 类上标注了 `@SecurityRequirement(name = "bearerAuth")`，其接口在文档中带锁标识。

> Demo 的 token 是模拟实现（固定字符串），仅用于演示文档交互；真实项目替换为 Spring Security + JWT 校验。生产环境 Swagger UI 本身必须加访问控制或关闭。

---

## 8. 分组、多版本与环境隔离

### 8.1 分组

```yaml
springdoc:
  group-configs:
    - group: v1
      paths-to-match: /api/v1/**
    - group: admin
      paths-to-match: /api/admin/**
```

也可用代码方式 `GroupedOpenApi.builder().group("v1")...`，适合按条件注册。

### 8.2 生产关闭或加锁

```yaml
# application-prod.yml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

或引入 Spring Security，对 `/swagger-ui/**`、`/v3/api-docs/**` 配置鉴权（内网/管理员角色）。

---

## 9. 导出静态 OpenAPI 文件

### 方式一：启动后下载（最简单）

```powershell
# 启动应用后
Invoke-WebRequest http://localhost:8081/v3/api-docs/v1 -OutFile openapi.json
# YAML 形式
Invoke-WebRequest http://localhost:8081/v3/api-docs/v1.yaml -OutFile openapi.yaml
```

### 方式二：测试中导出（可进 CI，推荐）

Demo 的 `OpenApiExportTest` 演示了在测试上下文启动后把文档写入 `target/openapi/`。这样 CI 可对导出文件做：

- Spectral Lint；
- oasdiff 与上一版本比对破坏性变更；
- openapi-generator 生成客户端 SDK。

### 方式三：构建期生成

使用 `springdoc-openapi-maven-plugin` 或 `openapi-generator-maven-plugin`，在 `integration-test` 阶段启动应用并拉取文档。本学习包以方式二（测试导出）为准，避免额外插件复杂度。

---

## 10. 常见问题排查

| 现象 | 可能原因 | 处理 |
|---|---|---|
| `/swagger-ui.html` 404 | springdoc 版本与 Boot 不匹配；或路径被 Security 拦截 | 对照版本矩阵；放行 `/swagger-ui/**`、`/v3/api-docs/**` |
| `/v3/api-docs` 返回分组列表而非具体接口 | 配置了 `group-configs` | 访问 `/v3/api-docs/{group}`，如 `/v3/api-docs/v1` |
| 模型名变成 `RBookVO`、`PageResultBookVO` | 泛型被正常展开 | 可接受；如需美化用 `@Schema(name=...)` 或 `ModelConverter` |
| 字段必填/长度不生效 | DTO 没加 `@Valid`，或校验注解缺失 | Controller 参数加 `@Valid`；确认 starter-validation 依赖 |
| 时间类型显示为整数时间戳 | Jackson 默认序列化配置 | 配置 `spring.jackson.date-format` 或字段上 `@JsonFormat`；推荐全局 JavaTimeModule + ISO-8601 |
| 接口在 UI 中不显示 | 被 `@Hidden`、`packages-to-scan` 范围不含、或不是 `@RestController` | 逐项排查扫描包与注解 |
| 升级 Boot 4.2 后注解类找不到/方法签名变化 | springdoc 3.2 迁移 Swagger Core 3.0 + Jackson 3，制品与包有调整 | 看 springdoc 3.2 release notes；学习包固定 3.1.1 + Boot 4.1.x |
| 测试编译报 `程序包 ...web.servlet 不存在`、找不到 `AutoConfigureMockMvc` | **Boot 4 把 MockMvc 测试支持拆成独立模块**，且注解包迁移到 `org.springframework.boot.webmvc.test.autoconfigure` | 加 `spring-boot-starter-webmvc-test`（test）依赖并更新 import；`@WebMvcTest` 同理迁移 |
| `@Operation(security={})` 想豁免全局鉴权但生成的文档仍带锁 | Swagger Core 把空 security 数组按未设置处理，字段被省略 | 改为按 Controller/方法显式 `@SecurityRequirement`，或用 `OpenApiCustomizer` 补空数组 |
| 生成文档里响应媒体类型是 `*/*` 而非 `application/json` | springdoc 3.1.x 基于 Jackson 2，对 Boot 4 默认 Jackson 3 的消息转换器推断不完整 | 可在 `@ApiResponse(content=@Content(mediaType="application/json"))` 显式声明；或评估升级 springdoc 3.2+（Jackson 3） |
| 中文乱码 | Windows 控制台编码 | 启动加 `-Dfile.encoding=UTF-8`；HTTP 响应本身是 UTF-8 |

---

## 11. 与 cb-common 基座的结合思路（后续可选）

当前 Demo 是独立工程。若未来把 API 文档能力沉淀进 `cb-common-starter`，可考虑：

1. 自动装配 `OpenAPI` Bean（统一 title/version/contact、默认 Bearer 方案），业务方只需配置 `cb.openapi.*`；
2. 内置统一 `R<T>`、`PageResult<T>`、`ApiError` 与全局异常处理，文档模型自动统一；
3. 通过配置自动注册 v1/v2 分组；
4. 生产环境默认关闭 UI 或接入基座统一鉴权；
5. CI 中提供"导出 openapi.yaml + Spectral 校验"的 reusable workflow / Maven profile。

这些属于基座增强，需在 cb-common 工程中按 Starter 规范单独落地与测试，不在本学习包内直接改动。
