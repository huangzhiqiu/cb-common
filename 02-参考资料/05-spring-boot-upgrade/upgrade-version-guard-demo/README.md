# upgrade-version-guard-demo（守卫 starter 独立消费工程）

> 引用 [upgrade-version-guard-starter](../upgrade-version-guard-starter/README.md) 的独立可运行示例：parent 继承版本基座父 POM，仅通过 Maven 坐标引用 starter；启动后由守卫 SPI 自动守护，Web 端点展示当前实际运行的 Spring Boot 版本与兼容矩阵。
>
> 上级资料索引：[../README-资料说明.md](../README-资料说明.md)。

- 坐标：`com.example.upgrade:upgrade-version-guard-demo:1.0.0-SNAPSHOT`
- 父 POM：`com.example.upgrade:upgrade-spring-boot-parent:4.1.3`
- 基线：Spring Boot **4.1.3** / Tomcat 11.0.27 / JDK **21** / Maven 3.9+
- 最近一次实测：2026-12-19，`mvn clean package` 全绿，**2 个端到端测试通过**；`java -jar` 真实启动，端口 **8082**，端点返回 4.1.3 / 4.1.0 / [4.1.3, 4.2.0]。

---

## 1. 工程关系

```mermaid
flowchart LR
    DEMO["upgrade-version-guard-demo<br/>独立消费工程（本目录）"]
    DEMO -->|"&lt;parent&gt; 继承"| BP["upgrade-spring-boot-parent:4.1.3<br/>SB BOM 基线 + 插件 + Enforcer"]
    DEMO -->|"dependency 坐标"| ST["upgrade-version-guard-starter:1.0.0-SNAPSHOT<br/>版本守卫 Guard"]
    ST -.->|"&lt;parent&gt; 继承"| BP
```

> 本工程与 starter 源码工程是两个完全独立的 Maven 项目：不继承其源码目录、不扫描其包，只从本地仓库（或 Nexus）拉取制品。

---

## 2. 目录结构

```text
upgrade-version-guard-demo/
├── pom.xml                                 # parent = 基座父 POM；依赖守卫 starter + web + test
├── README.md
├── .gitignore
└── src/
    ├── main/java/com/example/upgradedemo/
    │   ├── UpgradeVersionDemoApplication.java   # 启动类（包名与守卫包 com.example.upgrade.guard 不同）
    │   └── web/GuardInfoController.java         # /api/upgrade/info：返回运行版本与兼容矩阵
    ├── main/resources/application.yml            # 端口 8082、upgrade.guard.enabled
    └── test/java/com/example/upgradedemo/
        └── UpgradeVersionDemoApplicationTests.java  # 2 个端到端测试（RANDOM_PORT + MockMvc）
```

---

## 3. 构建、测试与运行

需要 JDK 21 与 Maven 3.9+。**先**在 `upgrade-spring-boot-parent` 与 `upgrade-version-guard-starter` 工程各 `mvn clean install` 一次，再构建本工程：

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"
& $mvn -s $settings clean package

# 真实启动
& "C:\Program Files\Amazon Corretto\jdk21.0.12_9\bin\java.exe" -jar target\upgrade-version-guard-demo-1.0.0-SNAPSHOT.jar
```

访问：<http://localhost:8082/api/upgrade/info>

### 3.1 端点返回示例

```json
{
  "springBootVersion": "4.1.3",
  "minimumVersion": "4.1.0",
  "testedVersions": ["4.1.3", "4.2.0"],
  "guardEnabled": true,
  "message": "应用由 upgrade-version-guard-starter 守护启动；业务工程未做任何 @Import / @ComponentScan 引用守卫类"
}
```

---

## 4. 端到端测试覆盖

| # | 用例 | 验证点 |
|---|---|---|
| 1 | `contextLoads` | 上下文正常加载：守卫读取真实版本 4.1.3，在已验证矩阵内，不阻断启动 |
| 2 | `infoEndpointReturnsRuntimeVersionAndMatrix` | 端点 200，`springBootVersion=4.1.3`、`minimumVersion=4.1.0`、`testedVersions[0]=4.1.3`、`guardEnabled=true` |

---

## 5. 与 acme-demo 的区别

| 对比项 | acme-demo | 本 demo |
|---|---|---|
| parent | 直接继承官方 `spring-boot-starter-parent:4.1.3` | 继承自建基座 `upgrade-spring-boot-parent:4.1.3` |
| 引用的 starter | 装配业务能力 `AcmeService` | 运行时版本守卫（无业务 Bean） |
| 验证重点 | 自动配置装配、属性覆盖传导 | 基座 parent 继承、守卫 SPI 自动登记、版本矩阵展示 |
| 端口 | 8081 | 8082 |
