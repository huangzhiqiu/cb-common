# openapi-demo

JDK 21 + Spring Boot 4.1.3 + springdoc-openapi 3.1.1 的可运行示例，演示企业项目中最常用的 OpenAPI 落地方式。

## 1. 运行

### 方式一：脚本（Windows PowerShell 7）

```powershell
cd 04-OpenAPI/demo-springboot
./run-demo.ps1
```

脚本优先使用系统 `mvn`；找不到时复用 `03-A2A协议/a2a-demo/tools` 下的 Maven 3.9.9 与阿里云镜像配置。

### 方式二：标准 Maven

```powershell
mvn spring-boot:run
# 或
mvn clean package
java -jar target/openapi-demo-1.0.0-SNAPSHOT.jar
```

启动后：

| 地址 | 内容 |
|---|---|
| http://localhost:8081/swagger-ui.html | Swagger UI 可交互文档 |
| http://localhost:8081/v3/api-docs/v1 | v1 分组 OpenAPI JSON |
| http://localhost:8081/v3/api-docs/v1.yaml | YAML 形式 |

## 2. 接口清单

| 方法 | 路径 | 说明 | 关键状态码 |
|---|---|---|---|
| POST | `/api/v1/auth/token` | 获取模拟 token（免鉴权） | 200 / 400 |
| GET | `/api/v1/books` | 分页 + 关键字查询 | 200 / 400 |
| GET | `/api/v1/books/{id}` | 详情 | 200 / 404 |
| POST | `/api/v1/books` | 创建（Bean Validation） | 201 / 400 / 409 |
| PUT | `/api/v1/books/{id}` | 全量更新 | 200 / 400 / 404 / 409 |
| DELETE | `/api/v1/books/{id}` | 删除 | 204 / 404 |

## 3. Swagger UI 鉴权演示

1. 打开 Swagger UI，调用 `POST /api/v1/auth/token`（请求体任意合法用户名/密码，如 `admin` / `123456`）；
2. 复制响应中的 `data.token`；
3. 点右上角 **Authorize**，粘贴 token（无需手动加 `Bearer ` 前缀，scheme 已配置）；
4. 之后调用图书接口会自动携带 `Authorization: Bearer <token>`。

> 本 Demo **没有引入 Spring Security**，Bearer 仅用于文档交互演示，不会真正拦截请求。

## 4. 代码结构

```
src/main/java/com/cb/openapi/demo/
├── OpenApiDemoApplication.java      # 启动类
├── config/OpenApiConfig.java        # 文档元信息 + Bearer 安全方案定义（按 Controller 标注鉴权）
├── common/                          # 统一响应、分页、错误模型、异常处理
│   ├── R.java
│   ├── PageResult.java
│   ├── ApiError.java
│   ├── ErrorCode.java
│   ├── BusinessException.java
│   └── GlobalExceptionHandler.java
├── auth/                            # 模拟登录（演示 security=[] 豁免）
│   ├── AuthController.java
│   └── dto/
└── book/                            # 图书 CRUD
    ├── BookController.java          # @Tag/@Operation/@ApiResponse/@Parameter
    ├── BookService.java             # 内存存储 + 业务异常
    ├── model/
    └── dto/
```

## 5. 测试

```powershell
mvn test
```

- `BookApiTest`：CRUD 全生命周期、参数校验（400 + 字段明细）、重名冲突（409）、不存在（404）、分页参数校验；
- `OpenApiContractTest`：验证 `/v3/api-docs/v1` 包含关键路径与安全方案、Swagger UI 可访问，并把契约导出到 `target/openapi/openapi.json`。

导出的 JSON 可直接用于 Spectral Lint、oasdiff 破坏性比对或 openapi-generator 生成客户端。

## 6. 与手写契约的关系

[`../spec/openapi-demo.yaml`](../spec/openapi-demo.yaml) 是同一组接口的**契约先行**手写版本（OAS 3.1）。对比阅读：

- 手写 YAML：错误响应、示例、约束最完整，适合跨团队评审与代码生成；
- 本 Demo：代码注解运行时生成（springdoc 3.1.1 实测产出 OAS 3.1.0），适合内部服务快速迭代。

## 7. 常见问题

见 [`../docs/03-SpringBoot集成实战.md`](../docs/03-SpringBoot集成实战.md) 第 10 节。最常见的是 springdoc 与 Spring Boot 版本不匹配导致文档地址 404：本工程固定 Boot 4.1.3 + springdoc 3.1.1，请勿随意只升级其中一个。
