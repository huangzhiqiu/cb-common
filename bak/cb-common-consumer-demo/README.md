# cb-common-consumer-demo

独立消费者示例：演示一个**外部业务项目**如何从本地 Maven 仓库（或团队 Nexus）引用 `com.cb:cb-common-starter`，并自动获得 traceId 透传与 HTTP / Service / WebSocket 日志切面能力。

> 本工程是“引用方”，不是 starter 源码工程。它不继承 `cb-common-demo-parent`、不依赖 `cb-common-demo` 的源码，只通过 Maven 坐标从仓库解析制品，用于模拟真实项目接入。

## 1. 与 cb-common-demo 的区别

| 工程 | 角色 | 依赖方式 |
|---|---|---|
| `cb-common-demo` | starter 源码 / 构建工程（reactor：dependencies、core、starter、sample） | 模块间源码依赖 |
| `cb-common-consumer-demo` | 独立外部消费者（本工程） | 仅通过坐标 `com.cb:cb-common-starter` 从本地仓库 / Nexus 解析 |

## 2. 前置条件

- JDK 21、Maven 3.9+（本工程用 Spring Boot 4.1.3）
- 已在 `../cb-common-demo` 执行过安装，本地仓库存在制品：

```bash
mvn -s settings.xml clean install
# 产物：~/.m2/repository/com/cb/cb-common-starter/1.0.0-SNAPSHOT/cb-common-starter-1.0.0-SNAPSHOT.jar
```

## 3. 引用方式（关键）

`pom.xml` 中先 import 内部 BOM 统一版本，再依赖 starter（**不写版本号**）：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.cb</groupId>
            <artifactId>cb-common-dependencies</artifactId>
            <version>1.0.0-SNAPSHOT</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- 引入即自动装配，无需 @ComponentScan 扫描 com.cb.common -->
    <dependency>
        <groupId>com.cb</groupId>
        <artifactId>cb-common-starter</artifactId>
    </dependency>

    <!-- starter 中 web/aop/websocket 为 optional，消费者按需显式引入 -->
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-websocket</artifactId></dependency>
    <dependency><groupId>org.aspectj</groupId><artifactId>aspectjweaver</artifactId></dependency>
</dependencies>
```

> 为什么还要显式引入 web / websocket / aspectjweaver？因为 starter 把这些框架依赖标记为 `optional`，**不会传递**给宿主，避免强制绑定技术栈；消费者用到哪类能力就引入哪类。

## 4. 构建与测试

```bash
# 跑全部测试（4 个，含“starter 自动配置 Bean 已注册”断言）
mvn -s settings.xml clean test

# 打可执行 jar
mvn -s settings.xml package -DskipTests
```

## 5. 运行与验证

```bash
# 方式一：直接运行 fat jar（端口 8081）
java -jar target/cb-common-consumer-demo-1.0.0-SNAPSHOT.jar

# 方式二：Maven 插件运行
mvn -s settings.xml spring-boot:run
```

HTTP 验证：

```bash
# 1) 不带 traceId：自动生成 32 位 traceId 并回写响应头
curl -i "http://localhost:8081/consumer/hello?name=Benson"

# 2) 带 traceId：原样透传并回写
curl -i -H "X-Trace-Id: consumer-fixed-001" "http://localhost:8081/consumer/hello?name=world"

# 3) POST 回显
curl -i -X POST -H "Content-Type: application/json" -d '{"message":"hi"}' \
  http://localhost:8081/consumer/echo
```

WebSocket 验证（`ws://localhost:8081/ws/consumer`）：握手携带 `X-Trace-Id`，连接 / 每条消息 / 关闭共享连接级 traceId、每条消息独立 spanId。

## 6. 实测结果（2026-12-13，SB 4.1.3 / JDK 21）

- `mvn clean test`：**Tests run: 4, Failures: 0, Errors: 0**。
- 真实启动 HTTP：无 header 自动生成 `d2e121e17214444daa0878bfa66ad098`；带 `consumer-fixed-001` 原样回写；POST 正常。
- WebSocket：握手 `101` 透传 `consumer-ws-002`，回显 `consumer received: hello-ws`，消息级 spanId 独立、连接级 traceId 共享，正常 `1000` 关闭。

## 7. 目录结构

```text
cb-common-consumer-demo/
├── pom.xml                 # 独立 parent=spring-boot-starter-parent 4.1.3，import cb BOM
├── settings.xml            # 本地仓库 + aliyun 镜像（自包含）
├── README.md
└── src/
    ├── main/
    │   ├── java/com/cb/consumer/
    │   │   ├── ConsumerApplication.java
    │   │   ├── controller/DemoController.java
    │   │   ├── service/DemoService.java
    │   │   └── ws/ (DemoWebSocketHandler, WebSocketConfig)
    │   └── resources/ (application.yml, logback-spring.xml)
    └── test/java/com/cb/consumer/DemoHttpIntegrationTest.java
```
