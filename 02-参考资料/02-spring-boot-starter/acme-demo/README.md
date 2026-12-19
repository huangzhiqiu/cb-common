# acme-demo

> `acme-spring-boot-starter` 的**独立消费工程**：站在“外部业务项目”的角度，只通过 Maven 坐标引用 starter 制品，真实启动 Web 应用验证自动装配、配置绑定与 HTTP 端点。
>
> - 被引用的 starter 工程：[`../acme-spring-boot-starter-parent/`](../acme-spring-boot-starter-parent/README.md)（官方二分骨架：`acme-spring-boot` + 空聚合 `acme-spring-boot-starter`）
> - 配套解读文档：[Spring-Boot-Starter官方指引解读与cb-common落地对照.md](../../../01-文档/02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md)
> - 上级资料索引：[../README-资料说明.md](../README-资料说明.md)
>
> 基线：Spring Boot **4.1.3** / JDK **21**。最近实测（2026-12-19）：`mvn clean package` 成功，**2 个端到端测试全绿**；`java -jar` 真实启动后 `GET http://localhost:8081/api/acme/info` 返回下方 JSON。

---

## 1. 两个完全独立的 Java Project

`acme-demo` **不继承** `acme-spring-boot-starter-parent`，也不依赖它的源码目录；二者只通过本地仓库（或 Nexus）里的 Maven 制品（GAV）发生关系。这正是 `cb-common` 与 `cb-common-demo` 采用的“库工程 / 消费工程分离”模式。

```mermaid
flowchart LR
    subgraph REPO["本地仓库 ~/.m2 或 Nexus"]
        J1["acme-spring-boot-starter<br/>空聚合 jar"]
        J2["acme-spring-boot<br/>自动配置 jar"]
    end
    D["acme-demo（本工程，独立 parent=SB parent）"] -->|"GAV 引用 1.0.0-SNAPSHOT"| J1
    J1 --> J2
    J1 --> CORE["spring-boot-starter（核心）"]
    D --> WEB["spring-boot-starter-web（使用方按需引入）"]
    J2 --> AC["AcmeAutoConfiguration / AcmeProperties / AcmeService"]
```

> 因此**修改 starter 代码后，必须先对 starter 工程执行一次 `mvn clean install`**，本 demo 才能通过 SNAPSHOT 更新拿到最新制品（必要时 `mvn -U` 强制更新快照）。

---

## 2. 目录结构

```text
acme-demo/                               # 独立 Maven 工程（parent = spring-boot-starter-parent）
├── pom.xml                              # 引用 acme-spring-boot-starter + 按需引入 web + 测试依赖
├── README.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/example/acmedemo/
    │   │   ├── AcmeDemoApplication.java        # @SpringBootApplication 启动类（包名与 com.acme 不同）
    │   │   └── web/AcmeInfoController.java     # 注入 AcmeService，暴露 GET /api/acme/info
    │   └── resources/
    │       └── application.yml                  # acme.check-location=false / login-timeout=8s / port=8081
    └── test/java/com/example/acmedemo/
        └── AcmeDemoApplicationTests.java       # 完整上下文 + MockMvc 的 2 个端到端测试
```

---

## 3. 快速开始

### 3.1 前置：把 starter 安装到本地仓库（仅首次或 starter 变更后）

```powershell
cd "..\acme-spring-boot-starter-parent"
mvn clean install
# 期望：acme-spring-boot 5 个测试通过，三个制品装入 ~/.m2/repository/com/example/
```

### 3.2 构建 + 测试 + 打可执行 jar

```powershell
cd "..\acme-demo"   # 或本目录
mvn clean package
# 期望：Tests run: 2, Failures: 0, Errors: 0；spring-boot-maven-plugin repackage 生成
#       target/acme-demo-1.0.0-SNAPSHOT.jar（可执行 fat jar）与 .jar.original
```

本机若 `mvn` 未加入 PATH，可复用全路径与 cb-common 的阿里云镜像 settings：

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"
& $mvn -s $settings clean package
```

### 3.3 运行并访问

方式一（开发态）：

```powershell
mvn spring-boot:run
```

方式二（运行 fat jar）：

```powershell
java -jar target\acme-demo-1.0.0-SNAPSHOT.jar
```

浏览器或 curl 访问 <http://localhost:8081/api/acme/info>，实测响应（2026-12-19）：

```json
{
  "starter": "com.example:acme-spring-boot-starter:1.0.0-SNAPSHOT",
  "serviceDescribe": "AcmeService[checkLocation=false, loginTimeout=8s]",
  "checkLocation": false,
  "loginTimeoutSeconds": 8,
  "message": "AcmeService 由 acme-spring-boot-starter 自动装配；业务工程未做任何 @Import / @ComponentScan"
}
```

> 返回中的 `checkLocation=false`、`loginTimeout=8s` 来自本工程 `application.yml`，与 starter 内置默认值（`true` / `3s`）不同，直观证明“使用方配置 → 属性绑定 → 自动装配 Bean → HTTP 输出”整条链路贯通。

---

## 4. 验证了什么

### 4.1 自动化测试（`AcmeDemoApplicationTests`）

测试以 `RANDOM_PORT` 启动完整 Spring Boot 应用与 Servlet 容器，并用 MockMvc 发起真实 MVC 调用（SB 4.1 起 `@AutoConfigureMockMvc` 位于 `org.springframework.boot.webmvc.test.autoconfigure`，需 `spring-boot-webmvc-test` 依赖）。

| 测试方法 | 验证点 |
|---|---|
| `acmeServiceIsAutoConfiguredAndDemoPropertiesWin` | 容器中恰好存在 1 个 `AcmeService`（starter 自动装配，业务代码未声明）；demo 的 yml 值覆盖默认值并绑定成功（`checkLocation=false`、`loginTimeout=8s`） |
| `infoEndpointShouldReturnAutoConfiguredServiceState` | `GET /api/acme/info` 返回 200，JSON 各字段与 `AcmeService.describe()` 内容正确 |

### 4.2 一次请求的时序

```mermaid
sequenceDiagram
    participant C as 调用方（浏览器/curl）
    participant T as 内嵌 Tomcat（8081）
    participant CT as AcmeInfoController
    participant S as AcmeService（starter 装配）
    participant AC as AcmeAutoConfiguration
    Note over AC,S: 启动阶段：读取 AutoConfiguration.imports，注册 AcmeService 并绑定 acme.*
    C->>T: GET /api/acme/info
    T->>CT: 路由到 info()
    CT->>S: describe() / isCheckLocation() / getLoginTimeout()
    S-->>CT: checkLocation=false, loginTimeout=8s
    CT-->>T: 返回 Map（Jackson 序列化）
    T-->>C: 200 OK + JSON
```

---

## 5. 关键理解（教学点）

1. **包名不同为什么也能装配？**
   启动类在 `com.example.acmedemo`，starter 类在 `com.acme.autoconfigure`，默认组件扫描扫不到后者。starter 靠 jar 内
   `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
   登记自动配置类，由 Spring Boot 启动时通过自动装配机制加载，与业务包名、`@ComponentScan` 无关。这也是为什么**不能**用普通 `@Configuration` 组件扫描的方式来做可分发 starter。

2. **为什么引了 starter 还要自己引 `spring-boot-starter-web`？**
   官方二分模型里，空聚合 `acme-spring-boot-starter` 只强制包含核心 `spring-boot-starter` 与自动配置模块，**不替使用方决定 Web 技术栈**（Servlet Web / Reactive Web / 非 Web）。本 demo 是 Servlet Web 应用，因此按需要自行加入 `spring-boot-starter-web`。starter 中真正可选的能力应标记 `optional`，由使用方按需引入。

3. **如何覆盖 starter 的默认 Bean？**
   `AcmeAutoConfiguration` 用了 `@ConditionalOnMissingBean`，业务方声明同类型 Bean 后默认实现会自动回退。例如在本工程新增：

   ```java
   package com.example.acmedemo.config;

   import com.acme.autoconfigure.AcmeProperties;
   import com.acme.service.AcmeService;
   import org.springframework.context.annotation.Bean;
   import org.springframework.context.annotation.Configuration;

   @Configuration
   public class MyAcmeConfig {
       @Bean
       public AcmeService acmeService(AcmeProperties properties) {
           // 换成业务定制子类 / 自定义实现
           return new AcmeService(properties);
       }
   }
   ```

   此时测试中“容器恰好 1 个 AcmeService”仍成立，但实例来自业务配置（starter 默认 Bean 退避）。

4. **如何一键关闭 starter？**
   在 `application.yml` 设置 `acme.enabled=false`，类级 `@ConditionalOnProperty` 会让整个自动配置不生效（此时 Controller 注入 `AcmeService` 会因缺少 Bean 而启动失败——这恰好说明该端点强依赖 starter；若要支持关闭后仍启动，可在 Controller 用 `ObjectProvider<AcmeService>` 做可选注入）。

5. **SNAPSHOT 更新不生效怎么办？**
   两个工程通过本地仓库解耦。重新 `install` starter 后，若 demo 仍用旧快照，执行 `mvn -U clean package` 强制更新，或删除 `~/.m2/repository/com/example/acme-spring-boot*` 后重新安装。

---

## 6. 与 `cb-common-demo` 的对照

| 维度 | acme-demo（本工程，教学最小标本） | cb-common-demo（真实基座消费工程） |
|---|---|---|
| 引用坐标 | `com.example:acme-spring-boot-starter`（直接写版本） | `com.cb:cb-common-starter`（版本由 `cb-common-dependencies` BOM 管理） |
| 验证能力 | 单个自动装配 Bean + 配置绑定 + Web 端点 | traceId Filter、Controller/Service 切面、WebSocket、统一返回、日志等 |
| 按需额外依赖 | `spring-boot-starter-web` | web / websocket / aspectjweaver |
| 测试 | 2 个端到端用例 | 4 个集成测试（含请求头透传断言） |
| 工程关系 | 同为“独立 parent + 仅坐标引用”的消费工程 | 同左，是该模式在真实项目中的落地 |

---

## 7. 常见问题

- **启动报端口 8081 被占用**：修改 `application.yml` 的 `server.port`，或用 `java -jar xxx.jar --server.port=8082` 覆盖。
- **报 `Could not find artifact com.example:acme-spring-boot-starter`**：先按 §3.1 对 starter 工程执行 `mvn clean install`；若要在其他机器复现，需 `mvn deploy` 到 Nexus 并在该机器配置同一仓库与凭据。
- **IDE 里找不到 `com.acme.service.AcmeService`**：确认 Maven 已导入本工程且本地仓库存在该制品；必要时 Reload All Maven Projects。
- **想验证“缺类回退”等 starter 内部行为**：这些属于 starter 自身切片测试，见 `acme-spring-boot` 模块的 `AcmeAutoConfigurationTests`（5 用例，含 `FilteredClassLoader` 模拟缺类），消费 demo 不重复覆盖。

---

## 8. 参考

- starter 工程与完整骨架代码：[`../acme-spring-boot-starter-parent/README.md`](../acme-spring-boot-starter-parent/README.md)
- 官方《Creating Your Own Auto-configuration》（4.1）：<https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>
- 上级资料归档：[../README-资料说明.md](../README-资料说明.md)
