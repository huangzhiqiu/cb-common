# cb-common-demo 引用方 Demo（独立 Java Project · Project 2）

> 这是**独立的应用工程**，与同级的 `../cb-common-starter`（发布工程，父坐标 cb-common-starter-parent）没有任何 reactor 聚合或源码依赖关系。
> 它只通过 Maven 坐标 `com.cb:cb-common-starter` 从**本地仓库或 Nexus** 引用公共包，用于证明：公共包 `install/deploy` 之后，外部项目无需拷贝源码即可直接引用并自动装配。

## 1. 与发布工程的区别

| 维度 | `cb-common-starter`（Project 1 工程根，父坐标 cb-common-starter-parent，主制品 `cb-common-starter`） | `cb-common-demo`（Project 2） |
|---|---|---|
| 角色 | 库 / 发布方（父聚合 + BOM/core/starter 三模块） | 应用 / 引用方 |
| 父 POM | `cb-common-starter-parent`（聚合 BOM/core/starter） | `spring-boot-starter-parent`（独立，不继承 cb-common-starter-parent） |
| 对 starter 的依赖 | 自身就是 starter 制品 | 坐标依赖 `com.cb:cb-common-starter`，版本由 BOM 管理 |
| 构建命令 | `mvn install` / `mvn deploy` | `mvn test` / `mvn package` / `spring-boot:run` |
| 产物 | 瘦 jar（约 25KB）+ parent/BOM/core | 可执行 fat jar（约 22MB） |
| 是否启动 | 否 | 是，端口 **8088**（避开本机 8080 上的其他服务） |

## 2. 前置条件

必须先在 `../cb-common-starter` 安装制品到本地仓库（或已从 Nexus 拉取）：

```powershell
cd ../cb-common-starter
mvn -s settings.xml clean install
```

否则本工程解析不到 `com.cb:cb-common-starter:1.0.0-SNAPSHOT`。

## 3. 引用方式（pom 关键片段）

```xml
<!-- 1) 用 cb-common BOM 统一管理内部版本，import 到 dependencyManagement -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.cb</groupId>
            <artifactId>cb-common-dependencies</artifactId>
            <version>${cb-common.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- 2) 只直接依赖 starter 一个坐标，无需写版本号 -->
    <dependency>
        <groupId>com.cb</groupId>
        <artifactId>cb-common-starter</artifactId>
    </dependency>

    <!-- starter 的 web/aop/websocket 能力为 optional，由本应用按需显式引入 -->
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-websocket</artifactId></dependency>
    <dependency><groupId>org.aspectj</groupId><artifactId>aspectjweaver</artifactId></dependency>
</dependencies>
```

> 重构后 starter 的 Java 包统一为 `com.cb.common.log.*`；本 demo 直接引用的类为
> `com.cb.common.log.core.TraceContextManager`、`com.cb.common.log.web.TraceIdFilter`、
> `com.cb.common.log.websocket.WsTraceHandlerDecorator`、`com.cb.common.log.websocket.WsTraceHandshakeInterceptor`。

## 4. 运行

```powershell
cd cb-common-demo

# 方式一：Maven 插件运行
mvn -s settings.xml spring-boot:run

# 方式二：打 fat jar 后运行
mvn -s settings.xml package -DskipTests
java -jar target/cb-common-demo-1.0.0-SNAPSHOT.jar
```

启动后监听 `http://localhost:8088`。

## 5. 接口清单

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/demo/hello?name=Benson` | 不带 `X-Trace-Id` 时自动生成 32 位 traceId 并回写响应头；带该头则原样透传 |
| POST | `/demo/echo` | 请求体 `{"message":"hi"}`，返回 `demo-echo:hi`，演示 Controller/Service 切面与访问日志 |
| WebSocket | `ws://localhost:8088/ws/demo` | 原生 WebSocket，握手透传 traceId，发送任意文本回显 `demo received: <内容>` |

## 6. 自动化测试

```powershell
mvn -s settings.xml clean test
```

`DemoHttpIntegrationTest` 共 4 个用例：starter 自动装配 Bean 注册、`hello`、`echo`、入站 traceId 透传。

## 7. 一键端到端验证脚本

```powershell
# 先打包，再运行脚本：自动启动 8088 → HTTP + WebSocket 断言 → 结束后自动停进程并释放端口
mvn -s settings.xml package -DskipTests
pwsh -ExecutionPolicy Bypass -File ..\verify-demo.ps1
```

脚本只操作自己启动的 java 进程与 8088 端口，不会影响机器上其他服务。

## 8. 实测结果

### 2026-12-13 18:39（包结构重构 + 工程根更名后回归，JDK 21 + SB 4.1.3）

- `mvn clean test`：`Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`，BUILD SUCCESS；日志确认新包名 `com.cb.common.log.web.*` 自动装配生效。
- HTTP 自动生成 traceId：`e649ea1ad7bf40c9937a1cc889e47c47`（32 位十六进制）并通过响应头回写。
- HTTP 透传：请求头 `X-Trace-Id: demo-fixed-001`，响应头原样返回 `demo-fixed-001`。
- POST echo：`{"data":"demo-echo:hi","code":0}`。
- WebSocket：握手 `101`，回显 `demo received: hello-ws`；连接级 traceId=`demo-ws-001`，连接 / 入站 / 关闭各事件拥有独立 spanId。

### 2026-12-13 早前（重构前基线）

- HTTP 自动生成 traceId：`9588181c9ad8467985f3f6e294daea55`；其余透传 / echo / WS 结果一致。
