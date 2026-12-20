# Spring Boot 版本升级示例 — 资料说明（05-spring-boot-upgrade）

## 1. 这份资料是什么

围绕「Spring Boot 版本经常升级，common 包/基座怎么跟」落盘的**三个可运行示例工程**（parent 方式），与 `../02-spring-boot-starter/` 下的 acme 官方最小骨架教学工程相互独立：

| 工程 | 坐标 | 职责 | 实测 |
|---|---|---|---|
| `upgrade-spring-boot-parent/` | `com.example.upgrade:upgrade-spring-boot-parent:4.1.3`（pom） | 版本基座父 POM：import `spring-boot-dependencies:${spring-boot.version}` + `pluginManagement`（compiler / surefire / spring-boot-maven-plugin + repackage / enforcer）+ Enforcer 守门（JDK 21、SB 4.1.x / 4.2.x 白名单） | `mvn install` 成功；临时子工程 `3.5.16` 被拦截、`4.2.0` 放行 |
| `upgrade-version-guard-starter/` | `com.example.upgrade:upgrade-version-guard-starter:1.0.0-SNAPSHOT` | 运行时版本守卫 starter：`UpgradeSpringBootVersionGuard`（ApplicationContextInitializer）+ FailureAnalyzer + 专用异常 + SemVer + `compatibility.properties` + `spring.factories` | `mvn clean install` 成功，**7 个单测全绿** |
| `upgrade-version-guard-demo/` | `com.example.upgrade:upgrade-version-guard-demo:1.0.0-SNAPSHOT` | 独立消费工程：parent 继承基座 POM，仅以 GAV 引用守卫 starter；Web 端点展示运行版本与兼容矩阵（端口 8082） | `mvn clean package` 成功，**2 个端到端测试全绿**；`java -jar` 实测通过 |

## 2. 工程关系

```mermaid
flowchart LR
    subgraph UPGRADE["02-参考资料/05-spring-boot-upgrade（本目录）"]
        BP["upgrade-spring-boot-parent:4.1.3<br/>版本基座父 POM + Enforcer"]
        ST["upgrade-version-guard-starter:1.0.0-SNAPSHOT<br/>运行时版本守卫"]
        DEMO["upgrade-version-guard-demo:1.0.0-SNAPSHOT<br/>独立消费工程"]
    end
    subgraph ACME["02-参考资料/02-spring-boot-starter（官方骨架教学）"]
        A1["acme-spring-boot-starter-parent"]
        A2["acme-demo"]
    end
    ST -->|"&lt;parent&gt; 继承"| BP
    DEMO -->|"&lt;parent&gt; 继承"| BP
    DEMO -->|"dependency 坐标"| ST
```

> 两个目录完全独立：acme 演示「官方二分 Starter 最小骨架」（直接继承官方 `spring-boot-starter-parent`）；本目录演示「版本升级专用基座」（parent 方式升级开关 + 构建期 Enforcer + 运行期守卫）。

## 3. 工程入口

- 版本基座父 POM：[upgrade-spring-boot-parent/README.md](upgrade-spring-boot-parent/README.md)
- 版本守卫 starter：[upgrade-version-guard-starter/README.md](upgrade-version-guard-starter/README.md)
- 独立消费工程：[upgrade-version-guard-demo/README.md](upgrade-version-guard-demo/README.md)

## 4. 构建顺序

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"

# 1) 基座父 POM（必须先 install，starter 与 demo 都是它的子工程）
& $mvn -s $settings -f upgrade-spring-boot-parent\pom.xml clean install
# 2) 守卫 starter
& $mvn -s $settings -f upgrade-version-guard-starter\pom.xml clean install
# 3) 独立 demo
& $mvn -s $settings -f upgrade-version-guard-demo\pom.xml clean package
```

## 5. 关联文档

- 方案对比：[cb-common-SpringBoot升级专用Starter方案对比.md](../../01-文档/01-cb-common项目方案/cb-common-SpringBoot升级专用Starter方案对比.md)
- 实施方案：[cb-common-SpringBoot版本基座实施方案.md](../../01-文档/01-cb-common项目方案/cb-common-SpringBoot版本基座实施方案.md)
- acme 官方骨架教学：[../02-spring-boot-starter/README-资料说明.md](../02-spring-boot-starter/README-资料说明.md)

## 6. 提交策略

- 三个工程均为本地新建的可运行示例源码（纯文本），可随仓库提交；各自的 `target/`、`.idea/`、`*.log` 已被各自 `.gitignore` 与根 `.gitignore` 忽略。