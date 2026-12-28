# 07 · OpenAPI 参考仓库（本地克隆）

> 与 [`../../04-OpenAPI/`](../../04-OpenAPI/) 学习包配套的第三方源码克隆区。
> 所有仓库均为 **`--depth 1` 浅克隆**，仅本地研读，已在根 `.gitignore` 忽略 `repos/` 与 `clone-logs/`，不提交 Git。
> 仓库清单与在线链接见 [`../../04-OpenAPI/references/资料清单.md`](../../04-OpenAPI/references/资料清单.md) 第 6 节。

## 1. Top 5 克隆结果（2026-12-28）

按"对 Java/Spring Boot 开发者的落地与最佳实践参考价值"排序。下表体积为**含 `.git` 的目录总大小**；[`clone-result.csv`](clone-result.csv) 记录的是工作区文件口径与耗时；逐仓日志在 `clone-logs/`。

| # | 仓库 | 状态 / 体积 | 看什么 |
|---|---|---|---|
| 1 | `springdoc/springdoc-openapi-demos` | ✅ 约 0.7 MB | **Spring Boot 4 官方示例集**：WebMVC/WebFlux、Scalar UI、函数式端点、HATEOAS、Cloud Gateway、MCP Support。接入时直接对照。 |
| 2 | `OAI/OpenAPI-Specification` | ✅ 约 2.8 MB | 规范源文 `versions/3.1.1.md`、官方 `examples/`、JSON Schema 校验文件。 |
| 3 | `springdoc/springdoc-openapi` | ✅ 约 23.6 MB | springdoc 库本体与集成测试：分组、鉴权、定制器、配置项的权威用法。 |
| 4 | `stripe/openapi` | ✅ 约 420 MB（浅克隆，耗时约 146s） | 生产级真实契约：统一对象结构、错误模型、分页、幂等键、SDK 生成专用变体。 |
| 5 | `APIs-guru/openapi-directory` | ⚠️ 未完成：网络低速超时（`curl 28`，30s < 1KB/s）；zip 通道同样极慢，已清理残文件 | 数千个真实厂商 OpenAPI 描述，按厂商/行业横向对比资源建模、错误与鉴权。**网络好转后按下方命令单独重试。** |

重新克隆 / 续跑（已完整的自动跳过，中断损坏的自动重拉；脚本内置"30s 低于 1KB/s 即放弃"的低速保护）：

```powershell
cd 02-参考资料/07-openapi
./clone-openapi-repos.ps1
```

单独重试第 5 个（放宽低速限制、给足时间）：

```powershell
cd 02-参考资料/07-openapi
git -c http.lowSpeedLimit=0 clone --depth 1 --single-branch `
  https://github.com/APIs-guru/openapi-directory.git repos/openapi-directory
```

> 若仍失败，可改用浏览器下载 zip（默认分支为 `main`）：
> `https://codeload.github.com/APIs-guru/openapi-directory/zip/refs/heads/main`
> 解压到 `repos/openapi-directory/` 即可（zip 不含 `.git`，仅作源码研读）。

## 2. 待克隆清单（介绍 + 一键命令）

以下 12 个本次**未克隆**，按需用 `-Repos` 精确拉取，或用 `-All` 一次拉全。每条都附独立命令，可直接复制。

### 2.1 资料与生态

**`APIs-guru/awesome-openapi3`** — OpenAPI 3 生态 awesome 清单。
适合：想系统找各类语言/工具/服务的轮子时先逛。体积小。

```powershell
git clone --depth 1 https://github.com/APIs-guru/awesome-openapi3.git
```

### 2.2 Java 增强与代码生成

**`xiaoymin/knife4j`** — 国内流行的 Swagger UI 增强方案。
适合：想要中文界面、接口调试、文档离线导出、网关聚合、增强调试体验的团队。注意核对其对 Spring Boot 4 / springdoc 3.x 的兼容版本。

```powershell
git clone --depth 1 https://github.com/xiaoymin/knife4j.git
```

**`OpenAPITools/openapi-generator`** — 主流 OpenAPI 代码生成器（50+ 语言的客户端/服务端 stub/文档）。
适合：契约先行、生成 Java 客户端或 Spring 服务端骨架；想看各语言 mustache 模板与生成选项时读源码。**仓库较大**，仅看模板可浅克隆。

```powershell
git clone --depth 1 https://github.com/OpenAPITools/openapi-generator.git
```

### 2.3 超大规模真实契约

**`github/rest-api-description`** — GitHub 官方 REST API 的 OpenAPI 描述（含 webhooks）。
适合：学习超大 API 面的资源建模、分页与速率限制、条件请求（ETag）、权限模型、webhook 描述与契约治理发布流程。**单 spec 体积大**。

```powershell
git clone --depth 1 https://github.com/github/rest-api-description.git
```

### 2.4 文档渲染与 Mock

**`swagger-api/swagger-ui`** — Swagger UI 前端源码。
适合：需要深度定制文档页（自定义插件、布局、鉴权交互、中文文案）时看实现。

```powershell
git clone --depth 1 https://github.com/swagger-api/swagger-ui.git
```

**`stoplightio/prism`** — 基于 OpenAPI 的 Mock 服务器与请求校验代理。
适合：后端未完成时前端/测试并行开发，或在网关层校验请求是否符合契约。

```powershell
git clone --depth 1 https://github.com/stoplightio/prism.git
```

### 2.5 质量治理与测试

**`stoplightio/spectral`** — OpenAPI/AsyncAPI 规则引擎（Lint）。
适合：把命名、错误响应、鉴权、必填描述等规范做成 CI 门禁；支持自定义规则函数。

```powershell
git clone --depth 1 https://github.com/stoplightio/spectral.git
```

**`schemathesis/schemathesis`** — 基于 OpenAPI 自动生成边界/畸形请求的属性测试工具。
适合：自动探测 5xx、响应结构违规、参数约束绕过等问题。

```powershell
git clone --depth 1 https://github.com/schemathesis/schemathesis.git
```

**`oasdiff/oasdiff`** — 契约破坏性变更比对（Go，提供 GitHub Action）。
适合：PR 流水线中阻断删字段、改类型、收紧约束等不兼容变更。

```powershell
git clone --depth 1 https://github.com/oasdiff/oasdiff.git
```

**`OpenAPITools/openapi-diff`** — Java 实现的 OpenAPI 差异对比。
适合：希望在 Maven/Java 技术栈内做版本 diff、与构建插件集成时参考。

```powershell
git clone --depth 1 https://github.com/OpenAPITools/openapi-diff.git
```

**`daveshanley/vacuum`** — 高性能 OpenAPI Linter（Go）。
适合：超大规格文件下追求快速校验，或对比 Spectral 规则实现。

```powershell
git clone --depth 1 https://github.com/daveshanley/vacuum.git
```

### 2.6 客户端生成器

**`microsoft/kiota`** — 微软出品的 OpenAPI 客户端 SDK 生成器，支持 Java 等多语言。
适合：需要企业级客户端能力（认证、重试、分页、流式、可观测）时与 openapi-generator 对比选型。**仓库较大**。

```powershell
git clone --depth 1 https://github.com/microsoft/kiota.git
```

## 3. 一键续克隆

```powershell
# 精确克隆某几个（逗号分隔）
./clone-openapi-repos.ps1 -Repos xiaoymin/knife4j,stoplightio/spectral

# 克隆全部 17 个（Top5 + 上述 12 个）
./clone-openapi-repos.ps1 -All
```

也可以直接在 `repos/` 下执行上面各条 `git clone` 命令。克隆完成后，结果汇总在 `clone-result.csv`，失败仓库可单独重跑（脚本对残缺目录会自动清理重拉）。
