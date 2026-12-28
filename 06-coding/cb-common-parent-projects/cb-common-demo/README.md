# cb-common-demo（引用 cb-common-starter 的示例工程）

> 验证「parent 版本基座」的引用方 Demo：`<parent>` 指向 `cb-common-starter`，Spring Boot 与 7 个 common 包依赖**全部不写版本号**，
> 通过 `/api/version` 与 4 个自动化测试证明父 POM 声明的版本与运行时实际解析的版本一致。
>
> 上级总览：[../README.md](../README.md) · 父 POM 说明：[../cb-common-starter/README.md](../cb-common-starter/README.md)

- 坐标：`com.cb.parent:cb-common-demo:1.0.0-SNAPSHOT`（`packaging=jar`）
- 运行环境：JDK 21 / Spring Boot 4.1.4（继承自父 POM）/ 端口 8080

## 1. 如何引用父 POM

```xml
<parent>
    <groupId>com.cb.parent</groupId>
    <artifactId>cb-common-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <!-- 指向同目录的父工程源码：fresh clone 后无需先 install；基座发布到仓库后可改为 <relativePath/> -->
    <relativePath>../cb-common-starter/pom.xml</relativePath>
</parent>

<artifactId>cb-common-demo</artifactId>

<dependencies>
    <!-- 全部不写 <version> -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-all</artifactId>
    </dependency>
    <!-- 其余 common 包同理：guava / commons-lang3 / fastjson2 / commons-collections4 / commons-io / jsoup -->
</dependencies>

<build>
    <resources>
        <resource>
            <directory>src/main/resources</directory>
            <filtering>true</filtering>   <!-- 让 version.properties 里的 @...@ 被父 POM 的属性替换 -->
        </resource>
    </resources>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>  <!-- 版本与 repackage execution 继承自父 POM -->
        </plugin>
    </plugins>
</build>
```

## 2. 版本对齐是怎么验证的

```mermaid
sequenceDiagram
    participant POM as cb-common-starter/pom.xml
    participant Build as Maven 构建
    participant App as cb-common-demo 运行时
    participant Test as 自动化测试
    POM->>Build: properties（spring-boot.version / 各 common 包版本）
    Build->>App: 资源过滤生成 version.properties（declared）
    Build->>App: dependencyManagement 决定 classpath 上的 jar（resolved）
    App->>Test: GET /api/version 返回 declared 与 resolved
    Test->>Test: 逐项断言 declared == resolved
```

- **declared（声明的版本）**：`src/main/resources/version.properties` 中的 `@spring-boot.version@` 等占位符在构建期被 `maven-resources-plugin` 用父 POM 属性替换。
- **resolved（实际解析的版本）**：
  - Spring Boot：`org.springframework.boot.SpringBootVersion.getVersion()`；
  - common 包：`ArtifactVersionResolver` 从**实际加载锚点类的那个 jar** 读取 `META-INF/maven/<g>/<a>/pom.properties`（读不到则解析 jar 文件名 `<artifactId>-<version>.jar`，兼容 Spring Boot 可执行 jar 的 `jar:nested:` 形式）。

### 2.1 接口示例

```http
GET http://localhost:8080/api/version
```

```json
{
  "springBoot": "4.1.4",
  "javaVersion": "21.0.12.1",
  "declared": {
    "spring-boot": "4.1.4", "guava": "33.8.0-jre", "commons-lang3": "3.22.0",
    "hutool-all": "5.8.48", "fastjson2": "2.0.66", "commons-collections4": "4.6.0",
    "commons-io": "2.22.0", "jsoup": "1.24.1"
  },
  "resolved": {
    "spring-boot": "4.1.4", "guava": "33.8.0-jre", "commons-lang3": "3.22.0",
    "hutool-all": "5.8.48", "fastjson2": "2.0.66", "commons-collections4": "4.6.0",
    "commons-io": "2.22.0", "jsoup": "1.24.1"
  }
}
```

## 3. 源码与测试

| 文件 | 说明 |
|---|---|
| `CbCommonDemoApplication` | 启动类，`main` 方法直接 `SpringApplication.run` |
| `version/VersionController` | `GET /api/version` |
| `version/VersionReportService` | 组装 `VersionReport`（声明版本 vs 运行时版本）；同时作为 7 个 common 包的锚点引用入口 |
| `version/ArtifactVersionResolver` | 从锚点类 CodeSource 所在 jar 解析真实版本（优先级：自身 jar 的 `pom.properties` → jar 文件名 → classpath 资源 → `Implementation-Version`） |
| `CbCommonDemoApplicationTests` | `@SpringBootTest` 上下文启动 |
| `version/VersionAlignmentTest` | 逐项断言 `declared == resolved`、无未替换的 `@`、JDK 21、Spring Boot 4.x |
| `version/VersionEndpointTest` | `RANDOM_PORT` 真实 HTTP 调用 `/api/version`，用 fastjson2 解析并断言声明与解析一致 |
| `version/CommonLibrariesSmokeTest` | 逐个调用 Guava / Commons Lang3 / Hutool / Fastjson2 / Commons Collections4 / Commons IO / Jsoup 的 API |

测试统计（默认基线）：**4 个测试类、4 个测试方法，全部通过**。

## 4. 构建与运行

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"
$dir = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-parent-projects\cb-common-demo"

& $mvn -s $settings -f "$dir\pom.xml" clean test        # 跑测试
& $mvn -s $settings -f "$dir\pom.xml" clean package     # 打可执行 jar（spring-boot repackage）
java -jar "$dir\target\cb-common-demo-1.0.0-SNAPSHOT.jar" --server.port=18080
```

### 4.1 临时升级 Spring Boot / common 包（不改父 POM 文件）

```powershell
# 升级到 Spring Boot 4.2.1（已实测：4 个测试全部通过）
& $mvn -s $settings -f "$dir\pom.xml" clean test "-Dspring-boot.version=4.2.1"

# 单独降级 commons-lang3 到 3.20.0（已实测 dependency:tree 解析为 3.20.0）
& $mvn -s $settings -f "$dir\pom.xml" dependency:tree "-Dincludes=org.apache.commons:commons-lang3" "-Dcommons-lang3.version=3.20.0"

# 非白名单版本会被 Enforcer 拦截（已实测 BUILD FAILURE）
& $mvn -s $settings -f "$dir\pom.xml" validate "-Dspring-boot.version=3.5.16"
```

## 5. 踩坑记录：Surefire 测试 classpath 上的 shaded `pom.properties`

现象：`commons-lang3` 明明解析为 3.22.0（`dependency:tree` 与 `effective-pom` 都正确），但测试里通过
`StringUtils.class.getClassLoader().getResourceAsStream("META-INF/maven/org.apache.commons/commons-lang3/pom.properties")`
读到的却是 **3.20.0**。

原因：Surefire 3.5.6 会把 `surefire-shared-utils-3.5.6.jar` 放到测试 JVM classpath 最前，它内部 shaded 了 commons-lang3 及其 `pom.properties`；`getResourceAsStream` 先命中了这份副本。

解决：`ArtifactVersionResolver` 改为优先从**锚点类自身 CodeSource**（`StringUtils.class.getProtectionDomain().getCodeSource().getLocation()`）定位真实 jar，再读该 jar 内的 `pom.properties` 或解析 jar 文件名，不再依赖 classpath 资源顺序。该问题只影响测试期，生产 `java -jar` 不受影响，但修正后两者行为一致。