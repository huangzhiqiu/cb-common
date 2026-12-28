# AGENTS.md — acme-platform（精简根，嵌套示例）

> 本根文件只保留**每次任务都需要的跨模块事实**。模块专属约定下沉到各子模块 `AGENTS.md`，长专题放 `docs/ai/`。
> 完整的多模块地图与发布红线见 [`../02-maven-multimodule/AGENTS.md`](../02-maven-multimodule/AGENTS.md)，本文件演示“如何保持精简”。

## 构建

```powershell
./mvnw clean verify
./mvnw -pl acme-order-web -am clean verify
```

## 不可违背的边界

- 依赖方向 `web → service → dao → common/starter`；禁止反向依赖与 web 直连 Mapper。
- 公共 starter 公开 API 向后兼容；已上线数据库迁移只新增不修改；密钥不入库。
- 交付必须给出真实测试结果；未跑集成测试需明说。

## 模块专属规则（按需加载）

- WebSocket 连接、会话、心跳、消息编解码与 traceId 透传：[`acme-starter-websocket/AGENTS.md`](acme-starter-websocket/AGENTS.md)。
- 订单领域与事务：`acme-order-service` 模块的 `AGENTS.md`（新增模块时补充）。

## 详细规范

分层/异常/日志/事务/测试/Git 等完整条款：
[`../../../30-模板与落地/AGENTS-java-springboot-template.md`](../../../30-模板与落地/AGENTS-java-springboot-template.md)。
