# 更新日志

本项目的所有显著更改都将记录在本文件中。

本文件的格式基于 [Keep a Changelog](https://keepachangelog.com/en/1.0.0/)，
并且本项目遵循 [语义化版本 (Semantic Versioning)](https://semver.org/spec/v2.0.0.html)。

## [1.0.1] - 2026-01-29

### 变更
- **配置管理**：修改TraceConst类，使用initialize方法替代setter方法，增加AtomicBoolean防止重复初始化，提高配置安全性
- **异步追踪优化**：重构所有异步追踪包装器(RunnableTraceWrapper、CallableTraceWrapper、ConsumerTraceWrapper、FunctionTraceWrapper、SupplierTraceWrapper)，优化线程间MDC追踪ID传递逻辑，执行后恢复原MDC状态而非简单清理

### 修复
- **验证逻辑**：修复WebServiceInterceptor中validateTraceIdFormat验证逻辑，确保验证的是截断后的traceId而非原始值
- **RabbitMQ增强**：增强SpringRabbitUtils中afterReceivePostProcessors添加逻辑，增加异常处理和安全检查，避免覆盖现有处理器

## [1.0.0] - 2026-01-25

### 新增
- **核心功能**：支持 `traceId` 生成与跨线程、跨服务的链路串联。
- **Web 支持**：通过拦截器自动在 HTTP 请求中提取和注入 `traceId`。
- **Feign 支持**：提供 `FeignInterceptor` 实现微服务调用间的链路传递。
- **RabbitMQ 增强**：深度集成 Spring RabbitMQ，确保生产者与消费者的日志串联，并解决 SkyWalking 在消息消费端的断链问题。
- **SkyWalking 协同**：原生支持保持 SkyWalking 链路连续性，并支持复用其 `traceId`。
- **异步/线程池支持**：提供 `TracedThreadPoolExecutor` 和 `TracedThreadPoolTaskExecutor`，解决异步任务中的上下文丢失问题。
- **自动配置**：提供 Spring Boot Starter，支持开箱即用。
- **CI/CD**：新增 GitHub Actions 构建工作流及 JitPack 发布配置。
- **项目文档**：完善 README、设计文档、自定义生成器示例等。

[1.0.1]: https://github.com/mr-box/log-tracing/releases/tag/1.0.1
[1.0.0]: https://github.com/mr-box/log-tracing/releases/tag/1.0.0
